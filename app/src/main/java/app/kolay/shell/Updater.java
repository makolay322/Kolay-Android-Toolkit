package app.kolay.shell;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.json.JSONObject;

/**
 * Self-update from GitHub Releases: manifest.json → Kolay.apk, checked, kept in files/update/ until installed.
 *
 * Trust chain: the manifest names the APK + SHA-256 + ECDSA signature; the signature is checked against the public key
 * compiled into the app, and the archive must be this package, the announced version and signed with this app's own
 * certificate (Android re-checks the certificate itself). A hijacked repository therefore cannot ship code.
 *
 * Installing: one PackageInstaller session asking for no user action (Android 12+ lets an app update itself silently once
 * it is the installer of record; otherwise Android shows its confirmation). With "Otomatik güncelleme" on (default) the
 * background job ({@link UpdateJob}) downloads (by default on Wi-Fi only) and installs while the app is not on screen and
 * nothing would be lost ({@code app.kolay.app.Busy}). An interrupted download resumes (HTTP Range) on the next attempt.
 */
final class Updater {
    private Updater() {}

    static final String ACTION_RESULT = "app.kolay.shell.INSTALL_RESULT";
    static final String EXTRA_BACKGROUND = "background";

    /** Set by the UI; called on the main thread after an update was downloaded. */
    static volatile Runnable onReady;

    static SharedPreferences prefs(Context c) { return c.getApplicationContext().getSharedPreferences("updates", Context.MODE_PRIVATE); }

    static String status(Context c) { return prefs(c).getString("status", "Henüz denetlenmedi"); }
    static void setStatus(Context c, String s) { prefs(c).edit().putString("status", s).apply(); }

    /** "Otomatik güncelleme": download and install by itself. Default on. */
    static boolean auto(Context c) { return prefs(c).getBoolean("auto", true); }
    static void setAuto(Context c, boolean on) { prefs(c).edit().putBoolean("auto", on).apply(); UpdateJob.schedule(c); }
    /** Automatic downloads only on an unmetered network (Wi-Fi). Default on. "Şimdi denetle" downloads anyway. */
    static boolean wifiOnly(Context c) { return prefs(c).getBoolean("wifi_only", true); }
    static void setWifiOnly(Context c, boolean on) { prefs(c).edit().putBoolean("wifi_only", on).apply(); UpdateJob.schedule(c); }

    private static boolean mayDownload(Context c, boolean force) {
        if (force) return true;
        if (!auto(c)) return false;
        if (!wifiOnly(c)) return true;
        android.net.ConnectivityManager cm = c.getSystemService(android.net.ConnectivityManager.class);
        return cm != null && !cm.isActiveNetworkMetered();
    }

    static File staged(Context c) { return new File(new File(c.getFilesDir(), "update"), "Kolay.apk"); }
    static String stagedName(Context c) { return ready(c) ? prefs(c).getString("staged_name", "") : ""; }

    /** A verified newer APK is on disk. Stale ones (already installed) are removed here. */
    static boolean ready(Context c) {
        long vc = prefs(c).getLong("staged_vc", 0);
        if (vc > installedVersion(c) && staged(c).isFile()) return true;
        if (vc != 0 || staged(c).exists()) clearStaged(c);
        return false;
    }

    static void clearStaged(Context c) {
        Host.deleteTree(staged(c).getParentFile());
        prefs(c).edit().remove("staged_vc").remove("staged_name").remove("staged_sha").apply();
    }

    /** Leftovers of the old two-APK design (downloaded modules and their bookkeeping). */
    static void cleanupLegacy(Context c) {
        SharedPreferences p = prefs(c);
        if (p.getBoolean("legacy_cleaned", false)) return;
        Host.deleteTree(new File(c.getFilesDir(), "payloads"));
        c.deleteSharedPreferences("registry");
        new File(c.getCacheDir(), "payload.download").delete();
        new File(c.getCacheDir(), "shell.download").delete();
        p.edit().putBoolean("legacy_cleaned", true).apply();
    }

    static void checkAsync(Context c, boolean force) {
        Thread t = new Thread(() -> check(c, force), "updater");
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    static void checkOnLaunchAsync(Context c) {
        Thread t = new Thread(() -> check(c, false, true), "updater");
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    /** @return a short human-readable result, also stored for the settings screen. */
    static String check(Context ctx, boolean force) {
        return check(ctx, force, false);
    }

    private static synchronized String check(Context ctx, boolean force, boolean onLaunch) {
        SharedPreferences p = prefs(ctx);
        long now = System.currentTimeMillis();
        if (!force) {
            if (onLaunch) {
                if (now - p.getLong("last_check", 0) < Config.LAUNCH_CHECK_INTERVAL_MS) return status(ctx);
            } else if (now < p.getLong("next_check", 0)) {
                return status(ctx);
            }
        }
        String result;
        try {
            boolean[] waiting = {false};   // a newer version is known but was not downloaded (Wi-Fi only / automatic off)
            result = run(ctx, mayDownload(ctx, force), waiting);
            p.edit().putLong("last_check", now)
                .putLong("next_check", now + (waiting[0] ? Config.RETRY_AFTER_FAIL_MS : Config.CHECK_INTERVAL_MS))
                .apply();
        } catch (Exception e) {
            result = "Denetim başarısız: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            p.edit().putLong("last_check", now)
                .putLong("next_check", now + Config.RETRY_AFTER_FAIL_MS)
                .apply();
        }
        setStatus(ctx, result);
        return result;
    }

    private static String run(Context ctx, boolean mayDownload, boolean[] waiting) throws Exception {
        JSONObject mf = new JSONObject(new String(fetch(Config.MANIFEST_URL, 64 << 10), StandardCharsets.UTF_8));
        long vc = mf.getLong("versionCode");
        String name = mf.optString("versionName", String.valueOf(vc));
        String url = mf.getString("url"), sha = mf.getString("sha256").toLowerCase(), sig = mf.getString("signature");
        long size = mf.getLong("size");
        if (!url.startsWith(Config.REPO_BASE + "releases/download/")) throw new SecurityException("beklenmeyen indirme adresi");
        if (size <= 0 || size > Config.MAX_APK_BYTES) throw new IOException("geçersiz boyut");
        if (vc <= installedVersion(ctx)) { clearStaged(ctx); return "Güncel (" + installedName(ctx) + ")"; }
        if (ready(ctx) && prefs(ctx).getLong("staged_vc", 0) == vc) return "Yeni sürüm hazır: " + name;
        if (!mayDownload) {
            waiting[0] = true;
            return "Yeni sürüm var: " + name + (auto(ctx) ? " — Wi-Fi'a bağlanınca indirilir." : " — indirmek için “Şimdi denetle”.");
        }

        // A part left by an interrupted download of the same file is continued; anything else starts over.
        SharedPreferences p = prefs(ctx);
        File tmp = new File(ctx.getCacheDir(), "update.download");
        if (!sha.equals(p.getString("dl_sha", "")) || tmp.length() > size) { tmp.delete(); p.edit().putString("dl_sha", sha).apply(); }
        downloadResumable(url, tmp, size);   // IOException: the part stays for the next attempt
        try {
            if (!Verify.sha256(tmp).equals(sha)) throw new SecurityException("özet (SHA-256) uyuşmuyor");
            if (!Verify.signature(tmp, Base64.getDecoder().decode(sig), Config.UPDATE_PUBLIC_KEYS)) throw new SecurityException("imza doğrulanamadı");
            checkArchive(ctx, tmp, vc);
            clearStaged(ctx);
            File dest = staged(ctx);
            dest.getParentFile().mkdirs();
            if (!tmp.renameTo(dest)) copy(tmp, dest);
            prefs(ctx).edit().putLong("staged_vc", vc).putString("staged_name", name).putString("staged_sha", sha).apply();
            Runnable r = onReady;
            if (r != null) new Handler(Looper.getMainLooper()).post(r);
            if (auto(ctx)) UpdateJob.scheduleInstall(ctx, UpdateJob.INSTALL_DELAY_MS);
            return "Yeni sürüm hazır: " + name;
        } finally { tmp.delete(); p.edit().remove("dl_sha").apply(); }   // checked once: kept as the update, or dropped
    }

    /** The file must be this app: same package, the announced version, same signing certificate. */
    private static void checkArchive(Context ctx, File apk, long vc) {
        PackageManager pm = ctx.getPackageManager();
        PackageInfo n = pm.getPackageArchiveInfo(apk.getAbsolutePath(), PackageManager.GET_SIGNING_CERTIFICATES);
        if (n == null || !ctx.getPackageName().equals(n.packageName)) throw new SecurityException("paket adı uyuşmuyor");
        if (n.getLongVersionCode() != vc) throw new SecurityException("sürüm numarası manifest ile uyuşmuyor");
        PackageInfo mine;
        try { mine = pm.getPackageInfo(ctx.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES); }
        catch (PackageManager.NameNotFoundException e) { throw new SecurityException("kendi imzam okunamadı"); }
        if (n.signingInfo == null || mine.signingInfo == null) throw new SecurityException("APK imzası okunamadı");
        for (Signature a : n.signingInfo.getApkContentsSigners())
            for (Signature b : mine.signingInfo.getApkContentsSigners())
                if (a.equals(b)) return;
        throw new SecurityException("APK imzası bu uygulamayla aynı değil");
    }

    /**
     * Hands the downloaded APK to Android. The result (and a confirmation request, if Android wants one) arrives at
     * {@link InstallResultReceiver}. On success Android replaces the app, which closes it.
     */
    // synchronized (same lock as check): never two installs at once (button + background job), and never while check()
    // is replacing the staged file.
    static synchronized void install(Context ctx, boolean background) throws IOException {
        Context app = ctx.getApplicationContext();
        File apk = staged(app);
        if (!ready(app)) throw new IOException("indirilmiş güncelleme yok");
        // Integrity again right before installing: the stored copy must still be the verified file.
        String want = prefs(app).getString("staged_sha", "");
        if (want.isEmpty() || !Verify.sha256(apk).equals(want)) { clearStaged(app); throw new IOException("indirilen dosya bozulmuş, yeniden indirilecek"); }
        PackageInstaller pi = app.getPackageManager().getPackageInstaller();
        // Leftovers that were never committed (e.g. the app was killed). A committed one may still be installing or awaiting
        // the user's confirmation: it is left alone.
        for (PackageInstaller.SessionInfo si : pi.getMySessions())
            if (!si.isActive() && !si.isCommitted()) try { pi.abandonSession(si.getSessionId()); } catch (RuntimeException ignored) { }
        PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        sp.setAppPackageName(app.getPackageName());
        sp.setSize(apk.length());
        if (Build.VERSION.SDK_INT >= 31) sp.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        int id = pi.createSession(sp);
        try (PackageInstaller.Session s = pi.openSession(id)) {
            try (InputStream in = new FileInputStream(apk); OutputStream o = s.openWrite("kolay", 0, apk.length())) {
                byte[] b = new byte[65536]; int n;
                while ((n = in.read(b)) > 0) o.write(b, 0, n);
                s.fsync(o);
            }
            Intent cb = new Intent(app, InstallResultReceiver.class).setAction(ACTION_RESULT).setPackage(app.getPackageName())
                .putExtra(EXTRA_BACKGROUND, background);
            // Mutable on purpose: the system fills in the status extras.
            PendingIntent pend = PendingIntent.getBroadcast(app, id, cb, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            // Read after the app was replaced (UpdatedReceiver): which version we installed and whether the user started it.
            prefs(app).edit().putLong("installing_vc", prefs(app).getLong("staged_vc", 0)).putBoolean("installing_fg", !background).apply();
            s.commit(pend.getIntentSender());
        } catch (IOException | RuntimeException e) {
            try { pi.abandonSession(id); } catch (Exception ignored) { }
            throw e;
        }
    }

    /** The user was already asked (notification) to confirm / allow the update waiting now: the background job does not ask again. */
    static boolean asked(Context c) { long v = prefs(c).getLong("staged_vc", 0); return v != 0 && prefs(c).getLong("asked_vc", 0) == v; }
    static void markAsked(Context c) { prefs(c).edit().putLong("asked_vc", prefs(c).getLong("staged_vc", 0)).apply(); }
    /** A confirmation the user answers counts as started by the user: after it the "open again" notification appears. */
    static void markInteractive(Context c) { prefs(c).edit().putBoolean("installing_fg", true).apply(); }

    /**
     * MY_PACKAGE_REPLACED. If this replacement is the update Kolay itself installed, the status says so; if the user had
     * started it, a notification offers to open the app again (Android 10+ does not let a background app open its screen).
     */
    static void afterUpdate(Context c) {
        SharedPreferences p = prefs(c);
        long vc = p.getLong("installing_vc", 0);
        boolean user = p.getBoolean("installing_fg", false);
        p.edit().remove("installing_vc").remove("installing_fg").remove("asked_vc").apply();
        ready(c);   // drops the staged copy, now installed
        UpdateJob.schedule(c);
        if (vc == 0 || installedVersion(c) < vc) return;   // installed some other way (e.g. by hand)
        setStatus(c, "Güncellendi: " + installedName(c) + (user ? "" : " (otomatik)"));
        if (user) InstallResultReceiver.notifyUpdated(c);
    }

    static long installedVersion(Context ctx) {
        try { return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).getLongVersionCode(); }
        catch (Exception e) { return Long.MAX_VALUE; }   // unknown: never offer
    }

    static String installedName(Context ctx) {
        try { String n = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName; return n == null ? "" : n; }
        catch (Exception e) { return ""; }
    }

    private static HttpURLConnection open(String u) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "kolay");
        c.setInstanceFollowRedirects(true);
        return c;
    }

    /** After redirects the final endpoint must still be GitHub over HTTPS. */
    private static void requireTrusted(HttpURLConnection c) {
        URL u = c.getURL();
        if (!"https".equals(u.getProtocol()) || !Config.trustedHost(u.getHost())) throw new SecurityException("güvenilmeyen sunucu: " + u.getHost());
    }

    static byte[] fetch(String u, int max) throws IOException {
        HttpURLConnection c = open(u);
        try {
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            requireTrusted(c);
            try (InputStream in = c.getInputStream(); ByteArrayOutputStream o = new ByteArrayOutputStream()) {
                byte[] b = new byte[8192]; int n;
                while ((n = in.read(b)) > 0) { o.write(b, 0, n); if (o.size() > max) throw new IOException("yanıt çok büyük"); }
                return o.toByteArray();
            }
        } finally { c.disconnect(); }
    }

    static void download(String u, File to, long expected) throws IOException { download(u, to, expected, null, null); }

    /** As above; {@code progress} receives the bytes so far, {@code cancelled} is polled between chunks (both may be null). */
    static void download(String u, File to, long expected, java.util.function.LongConsumer progress,
                         java.util.function.BooleanSupplier cancelled) throws IOException {
        HttpURLConnection c = open(u);
        try {
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            requireTrusted(c);
            long total = 0;
            try (InputStream in = c.getInputStream(); OutputStream o = new FileOutputStream(to)) {
                byte[] b = new byte[65536]; int n;
                while ((n = in.read(b)) > 0) {
                    if (cancelled != null && cancelled.getAsBoolean()) throw new InterruptedIOException("iptal");
                    total += n; if (total > expected) throw new IOException("dosya beklenenden büyük"); o.write(b, 0, n);
                    if (progress != null) progress.accept(total);
                }
            }
            if (total != expected) throw new IOException("indirme eksik (" + total + "/" + expected + ")");
        } finally { c.disconnect(); }
    }

    /**
     * Like {@link #download}, but continues {@code to} when it already holds the first bytes (HTTP Range). A server that
     * ignores the range (200) restarts the file; the SHA-256 check afterwards catches any mix-up.
     */
    private static void downloadResumable(String u, File to, long expected) throws IOException {
        long have = to.isFile() ? to.length() : 0;
        if (have == expected) return;
        if (have > expected) { to.delete(); have = 0; }
        HttpURLConnection c = open(u);
        if (have > 0) c.setRequestProperty("Range", "bytes=" + have + "-");
        try {
            int code = c.getResponseCode();
            boolean append = have > 0 && code == 206;
            if (code != 200 && !append) throw new IOException("HTTP " + code);
            requireTrusted(c);
            if (append) {
                String cr = c.getHeaderField("Content-Range");
                if (cr == null || !cr.startsWith("bytes " + have + "-")) { to.delete(); throw new IOException("sunucu kaldığı yerden vermedi, baştan indirilecek"); }
            }
            long total = append ? have : 0;
            try (InputStream in = c.getInputStream(); OutputStream o = new FileOutputStream(to, append)) {
                byte[] b = new byte[65536]; int n;
                while ((n = in.read(b)) > 0) {
                    total += n; if (total > expected) throw new IOException("dosya beklenenden büyük"); o.write(b, 0, n);
                }
            }
            if (total != expected) throw new IOException("indirme yarıda kaldı (" + (total >> 10) + "/" + (expected >> 10) + " KB), kalanı sonra indirilir");
        } finally { c.disconnect(); }
    }

    private static void copy(File a, File b) throws IOException {
        try (InputStream in = new FileInputStream(a); OutputStream o = new FileOutputStream(b)) {
            byte[] buf = new byte[65536]; int n; while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
        }
    }
}
