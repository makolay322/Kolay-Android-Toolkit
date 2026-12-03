package app.kolay.app.tools.ocr;

import app.kolay.app.screens.SettingsScreen;
import app.kolay.app.tools.Llm;
import app.kolay.app.tools.desk.DeskClient;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.PersistableBundle;
import android.view.*;
import android.widget.*;
import app.kolay.app.doc.LangBar;
import app.kolay.app.doc.Langs;
import app.kolay.app.tools.scan.ScanSession;
import app.kolay.app.ui.*;

/**
 * The text with Copy and Share. Never stored: it only exists in memory while this screen is open. Back returns to the pages
 * (the flow goes on); in general mode other languages can be chosen and the same pages read again.
 */
final class ResultScreen extends Screen {
    private final ScanSession s;
    private final boolean general;
    private final String langs;
    private final String raw;
    private String text;            // what is shown / copied: the local OCR text, or its cleaned version after a polish
    private boolean cleaned, cleaning;
    private TextView out, clean;
    private final long secs;
    private final int pages;
    private final boolean ok;
    private final String marked;   // medical mode: masked, page-marked text still waiting for a polish (null when none)
    private View body, bar;
    private TextView copy, desk;
    private boolean sending;
    private static final String CLEAN_LABEL = "Cilala (maskelenip buluta gider)";

    ResultScreen(ScanSession s, boolean general, String langs, String text, long secs, int pages, boolean ok, String marked) { this.s = s; this.general = general; this.langs = langs; this.marked = marked; this.raw = text; this.text = text; this.secs = secs; this.pages = pages; this.ok = ok; }

    @Override public View create() {
        Palette p = c.p;
        LinearLayout page = new LinearLayout(c.a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(new Header(c, "Sonuç", secs + " sn · " + pages + " sayfa" + (general ? " · " + Langs.names(langs) : ""), this::back).view);

        ScrollView sv = new ScrollView(c.a);
        sv.setVerticalScrollBarEnabled(false);
        TextView t = Ui.text(c, text, 15, ok ? p.ink : p.danger, 400);
        out = t;
        t.setLineSpacing(0, 1.3f);
        // General text: part of it can be selected and copied (a reference number, a date). Not in medical mode, where only
        // the Kopyala button copies, so the clipboard entry stays marked sensitive.
        if (ok && general) t.setTextIsSelectable(true);
        LinearLayout card = new LinearLayout(c.a);
        card.setPadding(c.dp(18), c.dp(18), c.dp(18), c.dp(18));
        Ui.surface(c, card, p.surface, 22, true);
        card.addView(t);
        FrameLayout wrap = new FrameLayout(c.a);
        wrap.setPadding(c.dp(Ui.GUTTER), 0, c.dp(Ui.GUTTER), c.dp(Ui.GUTTER));
        wrap.addView(card);
        sv.addView(wrap);
        body = sv;
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bottom = Ui.bottomBar(c);
        if (general) {   // other languages: read the same pages again
            TextView again = Ui.button(c, "Seçili dillerle yeniden oku", Ui.Style.GHOST, Icon.Kind.REFRESH);
            again.setVisibility(View.GONE);
            again.setOnClickListener(v -> ProgressScreen.open(c, s, true, true));
            LangBar lb = new LangBar(c, langs, v -> { Langs.remember(c.a, "ocr", v); again.setVisibility(v.equals(langs) ? View.GONE : View.VISIBLE); });
            bottom.addView(lb.view, Ui.lp(-1, -2, 0, 0, 0, c.dp(Ui.GAP)));
            bottom.addView(again, Ui.lp(-1, c.dp(Ui.H_GHOST), 0, 0, 0, c.dp(Ui.GAP)));
        }
        if (ok && (general || marked != null)) {   // the text stays on the device unless this button is pressed
            clean = Ui.button(c, CLEAN_LABEL, Ui.Style.TONAL, Icon.Kind.SPARKLE);
            clean.setOnClickListener(v -> cleanUp());
            bottom.addView(clean, Ui.lp(-1, c.dp(Ui.H_GHOST), 0, 0, 0, c.dp(Ui.GAP)));
        }
        if (ok) {   // leaves the device only when pressed
            desk = Ui.button(c, "Desk'e gönder", Ui.Style.GHOST, Icon.Kind.SEND);
            desk.setOnClickListener(v -> sendToDesk());
            bottom.addView(desk, Ui.lp(-1, c.dp(Ui.H_GHOST), 0, 0, 0, c.dp(Ui.GAP)));
        }
        copy = Ui.button(c, "Kopyala", Ui.Style.PRIMARY, Icon.Kind.COPY);
        TextView share = Ui.button(c, "Paylaş", Ui.Style.TONAL, Icon.Kind.SHARE);
        copy.setOnClickListener(v -> copy());
        share.setOnClickListener(v -> {
            Ui.haptic(v, HapticFeedbackConstants.VIRTUAL_KEY);
            c.a.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null));
        });
        if (ok) bottom.addView(Ui.pair(c, copy, share, Ui.H_BAR));
        else {   // nothing worth copying: offer to try again instead
            TextView retry = Ui.button(c, "Sayfalara dön", Ui.Style.PRIMARY, Icon.Kind.LAYERS);
            retry.setOnClickListener(v -> back());
            bottom.addView(retry, Ui.lp(-1, c.dp(Ui.H_BAR)));
        }
        bar = bottom;
        page.addView(bottom);
        body.setAlpha(0f); bar.setAlpha(0f);
        return page;
    }

    @Override public void onShown() {
        Ui.appear(body, 0);
        Ui.appear(bar, Ui.STAGGER * 2);
    }

    /** Sends the local text out for cleanup (loose prompt in general mode, page order + fixes in medical mode); pressing again shows the local text. */
    private void cleanUp() {
        if (cleaning) return;
        if (cleaned) {   // toggle back to the raw text
            cleaned = false; text = raw; out.setText(raw);
            Ui.style(c, clean, Ui.Style.TONAL, Icon.Kind.SPARKLE); clean.setText(CLEAN_LABEL);
            return;
        }
        cleaning = true;
        clean.setText("Cilalanıyor…"); clean.setEnabled(false);
        c.io.execute(() -> {
            String res = null, err = null;
            try { res = general ? Ocr.cleanGeneral(c.host, raw) : Ocr.polish(c.host, marked); if (res.isEmpty()) err = "Boş yanıt"; }
            catch (Exception e) { err = Llm.describe(e); }
            final String r = res, e = err;
            c.ui.post(() -> {
                cleaning = false;
                if (!clean.isAttachedToWindow()) return;
                clean.setEnabled(true);
                if (e != null) { clean.setText(CLEAN_LABEL); Ui.toastLong(c, e); return; }
                cleaned = true; text = r; out.setText(r);
                clean.setText("Yerel metni göster");
                Ui.style(c, clean, Ui.Style.TONAL, Icon.Kind.DOC);
            });
        });
    }

    /** One tap: log in to Desk (if needed) and save the shown text as a note. Wrong password: one attempt, then blocked until it is changed. */
    private void sendToDesk() {
        if (sending) return;
        String pw = c.host.secret(SettingsScreen.DESK_PASS);
        if (pw.isEmpty()) { Ui.toastLong(c, "Önce Ayarlar'dan Desk parolasını gir"); return; }
        String base = DeskClient.normalize(c.host.secret(SettingsScreen.DESK_URL));
        if (base == null) { Ui.toastLong(c, "Desk adresi geçersiz, ayarlardan düzelt"); return; }
        String bad = sha(base + "\n" + pw);
        if (!bad.isEmpty() && bad.equals(c.host.secret(SettingsScreen.DESK_BAD))) { Ui.toastLong(c, "Parola yanlış, ayarlardan düzelt"); return; }
        final String body = text;
        final String title = (general ? "Metin" : "Tıbbi rapor") + " " + new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.US).format(new java.util.Date());
        sending = true; desk.setEnabled(false); desk.setText("Gönderiliyor…");
        c.io.execute(() -> {
            DeskClient.Result r = DeskClient.send(base, pw, title, body, "APK");
            c.ui.post(() -> {
                sending = false;
                if (r.status == DeskClient.Status.BAD_PASSWORD) c.host.setSecret(SettingsScreen.DESK_BAD, bad);
                if (!desk.isAttachedToWindow()) return;
                desk.setEnabled(true); desk.setText("Desk'e gönder");
                if (r.status == DeskClient.Status.OK) { Ui.haptic(desk, HapticFeedbackConstants.CONFIRM); Ui.toast(c, "Desk'e kaydedildi"); }
                else Ui.toastLong(c, deskError(r));
            });
        });
    }

    private static String deskError(DeskClient.Result r) {
        switch (r.status) {
            case BAD_PASSWORD: return "Parola yanlış, ayarlardan düzelt";
            case BLOCKED: return "Çok fazla deneme/ban, bekle";
            case SESSION: return "Oturum açılamadı, tekrar dene";
            case NETWORK: return "Ağ hatası: Desk'e ulaşılamadı";
            case REJECTED: return "Desk metni kabul etmedi";
            case TOO_LARGE: return "Desk not sınırına ulaştı";
            default: return "Desk hatası (HTTP " + r.http + ")";
        }
    }

    private static String sha(String s) {
        try {
            byte[] d = java.security.MessageDigest.getInstance("SHA-256").digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder b = new StringBuilder(); for (byte x : d) b.append(String.format("%02x", x)); return b.toString();
        } catch (Exception e) { return ""; }
    }

    private void copy() {
        ClipData clip = ClipData.newPlainText("OCR", text);
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);  // keeps the text out of the keyboard/clipboard preview
        clip.getDescription().setExtras(extras);
        ((ClipboardManager) c.a.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(clip);
        Ui.flashCopied(c, copy, Ui.Style.PRIMARY);
    }

    private void back() { c.nav.pop(); }

    @Override public boolean onBack() { back(); return true; }
}
