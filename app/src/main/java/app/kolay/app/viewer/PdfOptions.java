package app.kolay.app.viewer;

import android.content.res.ColorStateList;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import app.kolay.app.ui.Ctx;
import app.kolay.app.ui.Sheet;
import app.kolay.app.ui.Ui;
import java.util.function.IntConsumer;

/** "Görünüm" sheet of the PDF viewer; every change applies at once and is kept for the next PDF. */
final class PdfOptions {
    private PdfOptions() {}

    /** What changed: the page layout (rebuild), the page colors, or a window setting (brightness, screen, rotation, keys). */
    static final int LAYOUT = 0, COLOR = 1, WINDOW = 2;

    static void show(Ctx c, PdfPrefs.Options o, IntConsumer changed) {
        Sheet s = new Sheet(c, "Görünüm");
        section(c, s, "Okuma");
        seg(c, s, new String[]{"Dikey kaydır", "Sayfa sayfa"}, o.mode, i -> { o.mode = i; changed.accept(LAYOUT); });
        gap(c, s);
        seg(c, s, new String[]{"Genişliğe sığdır", "Sayfaya sığdır"}, o.fit, i -> { o.fit = i; changed.accept(LAYOUT); });
        s.toggle("Yatay ekranda çift sayfa", o.dbl, on -> { o.dbl = on; changed.accept(LAYOUT); });
        section(c, s, "Sayfa boşluğu");
        seg(c, s, new String[]{"Yok", "Dar", "Geniş"}, o.gap, i -> { o.gap = i; changed.accept(LAYOUT); });
        section(c, s, "Renk");
        seg(c, s, new String[]{"Normal", "Sepya", "Gece"}, o.color, i -> { o.color = i; changed.accept(COLOR); });
        section(c, s, "Ekran");
        SeekBar bar = new SeekBar(c.a);
        bar.setMax(100);
        bar.setProgress(Math.round((o.bright < 0 ? 0.5f : o.bright) * 100));
        bar.setEnabled(o.bright >= 0);
        bar.setContentDescription("Parlaklık");
        bar.setProgressTintList(ColorStateList.valueOf(c.p.primary));
        bar.setThumbTintList(ColorStateList.valueOf(c.p.primary));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(c.p.track));
        s.toggle("Parlaklığı elle ayarla", o.bright >= 0, on -> {
            o.bright = on ? bar.getProgress() / 100f : -1f;
            bar.setEnabled(on);
            changed.accept(WINDOW);
        });
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int v, boolean user) { if (user && o.bright >= 0) { o.bright = v / 100f; changed.accept(WINDOW); } }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        s.body.addView(bar, Ui.lp(-1, c.dp(Ui.H_GHOST)));
        s.toggle("Ekranı açık tut", o.keepOn, on -> { o.keepOn = on; changed.accept(WINDOW); });
        s.toggle("Ses tuşlarıyla sayfa çevir", o.vol, on -> { o.vol = on; changed.accept(WINDOW); });
        section(c, s, "Ekran yönü");
        seg(c, s, new String[]{"Otomatik", "Dikey", "Yatay"}, o.orient, i -> { o.orient = i; changed.accept(WINDOW); });
        s.show();
    }

    private static void section(Ctx c, Sheet s, String title) {
        s.body.addView(Ui.label(c, title), Ui.lp(-1, -2, c.dp(4), c.dp(14), 0, c.dp(8)));
    }

    private static void gap(Ctx c, Sheet s) { s.body.addView(new android.view.View(c.a), Ui.lp(-1, c.dp(8))); }

    /** Segmented choice that redraws itself on a pick (Ui.segmented shows a fixed selection). */
    private static void seg(Ctx c, Sheet s, String[] labels, int selected, IntConsumer pick) {
        FrameLayout holder = new FrameLayout(c.a);
        fill(c, holder, labels, selected, pick);
        s.body.addView(holder, Ui.lp(-1, c.dp(Ui.H_GHOST)));
    }

    private static void fill(Ctx c, FrameLayout holder, String[] labels, int selected, IntConsumer pick) {
        holder.removeAllViews();
        holder.addView(Ui.segmented(c, labels, null, selected, i -> { fill(c, holder, labels, i, pick); pick.accept(i); }),
            new FrameLayout.LayoutParams(-1, -1));
    }
}
