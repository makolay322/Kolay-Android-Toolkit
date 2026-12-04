package app.kolay.app.tools.scan;

import app.kolay.app.ui.Ui;
import android.graphics.Bitmap;
import app.kolay.app.doc.Imaging;
import app.kolay.app.doc.QuadDetector;
import app.kolay.app.ui.Ctx;
import app.kolay.app.ui.Screen;
import app.kolay.shell.Host;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * One scanning flow: the pages (original pictures in the app's private cache, never anywhere else until the user exports)
 * and their edit state. Page fields and the list are touched on the main thread only; background work reads copies and
 * posts results back. {@link #destroy} removes every file and bitmap.
 */
public final class ScanSession {
    /** Preview renders (list, strip, filter choice) stay around this size. */
    static final long THUMB_PX = 360_000L;
    /** Outline search size: the detector works on a ~360 px copy; the sides are refined on this (~3 MP). */
    private static final long DETECT_PX = 3_000_000L;
    /** Larger pictures are not copied in (the page is marked unreadable); decoding is sampled down anyway. */
    private static final long MAX_IMPORT_BYTES = 64L << 20;
    /** Pictures taken in at once (gallery pick or share); the rest is dropped with a notice. */
    private static final int MAX_IMPORT = 50;
    /** Cache folders of the flows alive in this process (main thread). A share can open a second activity next to a running flow. */
    private static final java.util.Set<String> LIVE = new java.util.HashSet<>();
    /** The same flows, for {@link #inProgress} (read from the self-update job thread). */
    private static final java.util.Set<ScanSession> OPEN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    static final class Page {
        final File file;                      // the whole original picture; cropping happens on render, the file stays as taken
        float[] quad = QuadDetector.full();   // normalised, upright original; TL, TR, BR, BL
        int rotation;                         // clockwise, applied after straightening
        Imaging.Filter filter;
        Bitmap thumb;                         // processed preview, main thread; never recycled while the flow lives (see render)
        int version;                          // bumped on every edit; stale renders are dropped
        boolean ready;                        // page outline detected (or given up)
        boolean broken;                       // the picture could not be read
        Page(File f, Imaging.Filter filter) { file = f; this.filter = filter; }
    }

    final Ctx c;
    final File dir;
    final List<Page> pages = new ArrayList<>();
    public Imaging.Filter defaultFilter = Imaging.Filter.AUTO;
    /** The screen at the bottom of the flow ({@link DocsScreen}; "Yeni tarama" returns there, "Bitti" leaves it). */
    public Screen root;
    /** Called on the main thread whenever a page's preview or state changed. */
    public Runnable onChange;
    private int seq;
    private volatile boolean destroyed;   // also read by the background writers

    public ScanSession(Ctx c) {
        this.c = c;
        File parent = new File(c.a.getCacheDir(), "scan");
        File[] old = parent.listFiles();   // leftovers of earlier flows (e.g. the app was killed), never a live one
        if (old != null) {
            List<File> stale = new ArrayList<>();
            for (File f : old) if (!LIVE.contains(f.getName())) stale.add(f);
            if (!stale.isEmpty()) new Thread(() -> { for (File f : stale) Host.deleteTree(f); }, "scan-cleanup").start();
        }
        dir = new File(parent, Long.toString(System.nanoTime()));
        dir.mkdirs();
        LIVE.add(dir.getName());
        OPEN.add(this);
    }

    /** A flow holds at least one page: the self-update must not restart the app now (the pages live only in this process). */
    public static boolean inProgress() {
        for (ScanSession s : OPEN) if (!s.destroyed && !s.pages.isEmpty()) return true;
        return false;
    }

    public boolean destroyed() { return destroyed; }

    public int count() { return pages.size(); }

    /** A new file name in this flow's cache folder; any thread. */
    public synchronized File newFile() { return new File(dir, "p" + (++seq) + ".jpg"); }

    /**
     * Main thread: a page from a flatbed / feeder scanner, already written to {@code f} (from {@link #newFile}). The whole
     * picture is the page, so no outline detection; filter = {@link #defaultFilter}.
     */
    public void addScanned(File f) {
        if (destroyed) { c.io.execute(f::delete); return; }
        Page p = new Page(f, defaultFilter);
        p.ready = true;
        pages.add(p);
        changed();
        render(p);
    }

    /** Camera still: written to the cache on a background thread, then outlined. {@code hint} = live outline in the still's coordinates (may be null). */
    void addJpeg(byte[] jpeg, float[] hint) {
        Page p = new Page(newFile(), defaultFilter);
        pages.add(p);
        changed();
        c.io.execute(() -> {
            try (OutputStream o = new FileOutputStream(p.file)) { o.write(jpeg); }
            catch (IOException e) { c.ui.post(() -> markBroken(p)); return; }
            if (gone(p)) return;
            detect(p, hint, false);
        });
    }

    /** Gallery or shared pictures: copied into the cache (the read grant may end), then outlined. */
    void addUris(List<android.net.Uri> uris) {
        if (uris.size() > MAX_IMPORT) {
            Ui.toastLong(c, "En fazla " + MAX_IMPORT + " görüntü alındı, " + (uris.size() - MAX_IMPORT) + " tanesi eklenmedi");
            uris = uris.subList(0, MAX_IMPORT);
        }
        for (android.net.Uri u : uris) {
            Page p = new Page(newFile(), defaultFilter);
            pages.add(p);
            c.io.execute(() -> {
                try (InputStream in = c.a.getContentResolver().openInputStream(u); OutputStream o = new FileOutputStream(p.file)) {
                    if (in == null) throw new IOException("okunamadı");
                    byte[] b = new byte[65536]; int n; long total = 0;
                    while ((n = in.read(b)) > 0) {
                        if ((total += n) > MAX_IMPORT_BYTES) throw new IOException("çok büyük");
                        o.write(b, 0, n);
                    }
                } catch (Exception e) { c.ui.post(() -> markBroken(p)); return; }
                if (gone(p)) return;
                detect(p, null, true);
            });
        }
        changed();
    }

    /** Background, after writing a page file: the flow ended meanwhile, so the file must not outlive the cleanup. */
    private boolean gone(Page p) {
        if (!destroyed) return false;
        p.file.delete();
        dir.delete();   // only succeeds when empty, i.e. the cleanup already ran
        return true;
    }

    private void markBroken(Page p) {
        if (destroyed) return;
        p.broken = true; p.ready = true;
        changed();
    }

    /**
     * Background: find the page outline on a ~3 MP copy, then render the preview. Imported pictures use the stricter
     * {@link QuadDetector#detectImport} (they are often cropped already); camera stills are searched with the live outline
     * as a hint and fall back to it ({@link QuadDetector#detectStill}); with neither, the whole picture stays the page.
     */
    private void detect(Page p, float[] hint, boolean imported) {
        float[] q = null;
        boolean wide = false;
        try {
            Bitmap b = Imaging.decode(p.file, DETECT_PX);
            try {
                QuadDetector d = new QuadDetector(); q = imported ? d.detectImport(b) : d.detectStill(b, hint);
                wide = Imaging.landscape(q != null ? q : p.quad, b.getWidth(), b.getHeight());
            } finally { b.recycle(); }
        } catch (Exception | OutOfMemoryError e) {
            c.ui.post(() -> markBroken(p));
            return;
        }
        final float[] found = q;
        final boolean landscape = wide;
        c.ui.post(() -> {
            if (destroyed) return;
            if (found != null) p.quad = found;
            if (landscape) p.rotation = 90;   // scans always start upright (portrait); turning is the user's call afterwards
            p.ready = true;
            p.version++;
            render(p);
        });
    }

    /**
     * Main thread: (re)renders the preview of {@code p} in the background. A replaced or removed preview is left to the
     * GC instead of being recycled: screens further down the stack (the camera's page strip) may still show it until
     * they rebuild, and drawing a recycled bitmap crashes.
     */
    void render(Page p) { render(p, null); }

    /** As {@link #render(Page)}; {@code then} runs on the main thread once this render is done (also when dropped). */
    private void render(Page p, Runnable then) {
        final int v = p.version;
        final float[] q = p.quad.clone();
        final int rot = p.rotation;
        final Imaging.Filter f = p.filter;
        c.io.execute(() -> {
            Bitmap b = null;
            try { b = Imaging.render(p.file, q, rot, f, THUMB_PX); }
            catch (Exception | OutOfMemoryError ignored) { }
            final Bitmap out = b;
            c.ui.post(() -> {
                if (destroyed || p.version != v || !pages.contains(p)) { if (out != null) out.recycle(); }
                else if (out == null) { p.broken = true; changed(); }
                else { p.thumb = out; changed(); }
                if (then != null) then.run();
            });
        });
    }

    /** Main thread: after an edit of quad / rotation / filter. */
    void edited(Page p) { p.version++; render(p); }

    /**
     * Main thread: filter {@code f} for every page (and for pages added later). The previews re-render one page after
     * another (a single preview in memory at a time); the chain stops when the flow ends, and a page edited meanwhile
     * keeps its own newer render.
     */
    void filterAll(Imaging.Filter f) {
        defaultFilter = f;
        List<Page> todo = new ArrayList<>();
        for (Page p : pages) if (p.filter != f) {
            p.filter = f;
            p.version++;
            if (p.ready && !p.broken) todo.add(p);   // pages still being outlined render with the new filter when done
        }
        changed();
        renderEach(todo, 0);
    }

    private void renderEach(List<Page> todo, int i) {
        if (destroyed || i >= todo.size()) return;
        Page p = todo.get(i);
        if (!pages.contains(p)) { renderEach(todo, i + 1); return; }
        render(p, () -> renderEach(todo, i + 1));
    }

    void remove(Page p) {
        pages.remove(p);
        p.version++;
        changed();
        p.thumb = null;   // not recycled: see render
        File f = p.file;
        c.io.execute(f::delete);
    }

    void move(int from, int to) {
        if (from < 0 || to < 0 || from >= pages.size() || to >= pages.size()) return;
        pages.add(to, pages.remove(from));
        changed();
    }

    public boolean allReady() {
        for (Page p : pages) if (!p.ready) return false;
        return true;
    }

    /** A readable page as it is now, for background rendering while the page itself may change. */
    public static final class Job {
        final File file; final float[] quad; final int rotation; final Imaging.Filter filter;
        Job(Page p) { file = p.file; quad = p.quad.clone(); rotation = p.rotation; filter = p.filter; }
        /** Background: straightened, rotated and filtered, ≤ {@code maxPixels}; a new bitmap owned by the caller. */
        public Bitmap render(long maxPixels) throws IOException { return Imaging.render(file, quad, rotation, filter, maxPixels); }

        /**
         * Background: the whole original picture for text recognition (no crop, no filter), long side ≤ {@code maxSide},
         * turned like the page; a new bitmap owned by the caller.
         */
        public Bitmap whole(int maxSide) throws IOException {
            Bitmap b = Imaging.decode(file, Imaging.FULL);
            int m = Math.max(b.getWidth(), b.getHeight());
            if (m > maxSide) {
                float k = maxSide / (float) m;
                Bitmap s;
                try { s = Bitmap.createScaledBitmap(b, Math.max(1, Math.round(b.getWidth() * k)), Math.max(1, Math.round(b.getHeight() * k)), true); }
                catch (OutOfMemoryError e) { b.recycle(); throw e; }
                if (s != b) { b.recycle(); b = s; }
            }
            Bitmap r;
            try { r = Imaging.rotate(b, rotation); } catch (OutOfMemoryError e) { b.recycle(); throw e; }
            if (r != b) b.recycle();
            return r;
        }
    }

    /** Main thread: the readable pages in order. */
    public List<Job> jobs() {
        List<Job> out = new ArrayList<>();
        for (Page p : pages) if (!p.broken) out.add(new Job(p));
        return out;
    }

    private void changed() { if (!destroyed && onChange != null) onChange.run(); }

    /**
     * Main thread, when the root screen of the flow is destroyed (its view is gone, so the previews can be recycled).
     * Bitmaps and files go; safe to call twice. The files are deleted on a thread of their own: the shared pool may be
     * shut down right after this (activity finishing), which would drop a queued task.
     */
    public void destroy() {
        if (destroyed) return;
        destroyed = true;
        onChange = null;
        for (Page p : pages) if (p.thumb != null) { p.thumb.recycle(); p.thumb = null; }
        pages.clear();
        LIVE.remove(dir.getName());
        OPEN.remove(this);
        File d = dir;
        new Thread(() -> Host.deleteTree(d), "scan-cleanup").start();
    }
}
