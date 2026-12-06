package app.kolay.app.tools.desk;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.PersistableBundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.*;
import app.kolay.app.ui.*;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * "Desk": sign in with an address and password typed by the user (nothing is built in), open Desk in the in-app browser, and
 * add / list / copy notes. Tap a note = copy, long press = open.
 */
public final class DeskScreen extends Screen {
    private DeskSession ds;
    private FrameLayout content;
    private Header header;
    private LinearLayout list;
    private TextView status;
    private boolean busy;

    @Override public View create() {
        ds = new DeskSession(c.host);
        LinearLayout page = new LinearLayout(c.a);
        page.setOrientation(LinearLayout.VERTICAL);
        View refresh = Ui.iconButton(c, Icon.Kind.REFRESH, "Yenile", () -> { if (ds.configured() && list != null) load(); });
        header = new Header(c, "Desk", "Notlar ve web arayüzü", () -> c.nav.pop(), refresh);
        page.addView(header.view);
        content = new FrameLayout(c.a);
        page.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        show();
        return page;
    }

    @Override public void onReturn() { if (ds.configured() && list != null) load(); }

    private void show() {
        content.removeAllViews();
        if (ds.configured()) content.addView(notesView(), new FrameLayout.LayoutParams(-1, -1));
        else content.addView(loginView(), new FrameLayout.LayoutParams(-1, -1));
    }

    // ---- sign in -----------------------------------------------------------------------------------

    private View loginView() {
        Palette p = c.p;
        LinearLayout col = new LinearLayout(c.a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(c.dp(Ui.GUTTER), c.dp(4), c.dp(Ui.GUTTER), c.dp(24));
        EditText url = Ui.input(c, "Desk web adresi (https://…)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        EditText pw = Ui.input(c, "Parola", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        col.addView(url, Ui.lp(-1, -2));
        col.addView(pw, Ui.lp(-1, -2, 0, c.dp(10), 0, 0));
        TextView note = Ui.text(c, "Adres ve parolayı sen girersin; uygulamada hazır adres yoktur. Yalnızca HTTPS. İkisi de bu cihazda şifreli saklanır. Yanlış parola otomatik tekrar denenmez (sunucu art arda yanlış denemede IP'yi engeller).", 12, p.muted, 400);
        note.setLineSpacing(0, 1.15f);
        col.addView(note, Ui.lp(-1, -2, 0, c.dp(10), 0, 0));
        status = Ui.text(c, "", 13, p.danger, 500);
        status.setVisibility(View.GONE);
        col.addView(status, Ui.lp(-1, -2, 0, c.dp(10), 0, 0));
        TextView go = Ui.button(c, "Giriş yap", Ui.Style.PRIMARY, Icon.Kind.CHECK);
        col.addView(go, Ui.lp(-1, c.dp(Ui.H_BAR), 0, c.dp(16), 0, 0));
        go.setOnClickListener(v -> {
            if (busy) return;
            String u = url.getText().toString(), w = pw.getText().toString();
            if (DeskClient.normalize(u) == null) { err("Adres geçerli bir https:// adresi olmalı"); return; }
            if (w.isEmpty()) { err("Parolayı gir"); return; }
            busy = true; go.setEnabled(false); go.setText("Giriş yapılıyor…"); status.setVisibility(View.GONE);
            c.io.execute(() -> {
                DeskClient.Result r = ds.signIn(u, w);
                c.ui.post(() -> {
                    busy = false;
                    if (!go.isAttachedToWindow()) return;
                    go.setEnabled(true); go.setText("Giriş yap");
                    if (r.status == DeskClient.Status.OK) { pw.setText(""); Ui.haptic(go, HapticFeedbackConstants.CONFIRM); show(); }
                    else err(r.status == DeskClient.Status.BAD_PASSWORD ? "Parola yanlış" : DeskSession.describe(r));
                });
            });
        });
        ScrollView sv = new ScrollView(c.a);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(col);
        return sv;
    }

    private void err(String m) { status.setText(m); status.setVisibility(View.VISIBLE); }

    // ---- notes ---------------------------------------------------------------------------------------

    private View notesView() {
        Palette p = c.p;
        LinearLayout page = new LinearLayout(c.a);
        page.setOrientation(LinearLayout.VERTICAL);
        LinearLayout col = new LinearLayout(c.a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(c.dp(Ui.GUTTER), c.dp(4), c.dp(Ui.GUTTER), c.dp(24));
        col.addView(Ui.navRow(c, Icon.Kind.LINK, "Desk'i aç", "Web arayüzü, oturum açık gelir", 0, this::openWeb), Ui.lp(-1, c.dp(76), 0, 0, 0, c.dp(12)));
        status = Ui.text(c, "", 13, p.muted, 500);
        col.addView(status, Ui.lp(-1, -2, c.dp(4), c.dp(4), 0, c.dp(8)));
        list = new LinearLayout(c.a);
        list.setOrientation(LinearLayout.VERTICAL);
        col.addView(list, Ui.lp(-1, -2));
        ScrollView sv = new ScrollView(c.a);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout bb = Ui.bottomBar(c);
        TextView add = Ui.button(c, "Not ekle", Ui.Style.PRIMARY, Icon.Kind.PLUS);
        add.setOnClickListener(v -> addNote());
        bb.addView(add, Ui.lp(-1, c.dp(Ui.H_BAR)));
        page.addView(bb, new LinearLayout.LayoutParams(-1, -2));
        load();
        return page;
    }

    private void openWeb() { c.nav.push(new DeskWebScreen(ds)); }

    private void load() {
        if (busy) return;
        busy = true; status.setText("Notlar yükleniyor…");
        c.io.execute(() -> {
            DeskClient.Result r = ds.list();
            List<String[]> notes = new ArrayList<>();
            boolean parsed = r.status == DeskClient.Status.OK;
            if (parsed) try {
                JSONArray a = new JSONObject(r.body).getJSONArray("notes");
                for (int i = 0; i < a.length(); i++) {
                    JSONObject o = a.getJSONObject(i);
                    notes.add(new String[]{o.optString("id"), o.optString("title"), o.optString("text")});
                }
            } catch (Exception e) { parsed = false; }
            final boolean ok = parsed;
            c.ui.post(() -> {
                busy = false;
                if (list == null || !list.isAttachedToWindow()) return;
                list.removeAllViews();
                if (!ok) { status.setText(r.status == DeskClient.Status.OK ? "Yanıt okunamadı" : DeskSession.describe(r)); return; }
                status.setText(notes.isEmpty() ? "Henüz not yok" : notes.size() + " not · dokun: kopyala · ⋮: aç/kopyala");
                for (String[] n : notes) list.addView(noteRow(n), Ui.lp(-1, -2, 0, 0, 0, c.dp(10)));
            });
        });
    }

    private View noteRow(String[] n) {
        Palette p = c.p;
        LinearLayout row = new LinearLayout(c.a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(c.dp(16), c.dp(6), c.dp(4), c.dp(6));
        Ui.surface(c, row, p.surface, 20, true);
        row.setClickable(true);
        LinearLayout tx = new LinearLayout(c.a);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.setPadding(0, c.dp(6), 0, c.dp(6));
        LinearLayout top = row;
        String title = n[1].isEmpty() ? null : n[1];
        if (title != null) {
            TextView t = Ui.text(c, title, 15, p.ink, 700);
            t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tx.addView(t);
        }
        TextView body = Ui.text(c, n[2], Ui.T_SUB, title == null ? p.ink : p.muted, 400);
        body.setMaxLines(3); body.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tx.addView(body, Ui.lp(-1, -2, 0, title == null ? 0 : c.dp(3), 0, 0));
        row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1));
        FrameLayout more = new FrameLayout(c.a);
        more.setBackground(Ui.ripple(c, 24));
        more.setClickable(true);
        more.setContentDescription("Not seçenekleri");
        more.addView(Ui.icon(c, Icon.Kind.MORE, p.muted, 22), new FrameLayout.LayoutParams(c.dp(22), c.dp(22), Gravity.CENTER));
        more.setOnClickListener(v -> { Ui.haptic(v, HapticFeedbackConstants.VIRTUAL_KEY); noteMenu(n); });
        top.addView(more, new LinearLayout.LayoutParams(c.dp(48), c.dp(48)));
        row.setOnClickListener(v -> { Ui.haptic(v, HapticFeedbackConstants.VIRTUAL_KEY); copy(n[2]); });
        row.setOnLongClickListener(v -> { Ui.haptic(v, HapticFeedbackConstants.LONG_PRESS); noteMenu(n); return true; });
        Ui.press(row);
        return row;
    }

    private void copy(String text) {
        ClipData clip = ClipData.newPlainText("Desk", text);
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        clip.getDescription().setExtras(extras);
        ((ClipboardManager) c.a.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(clip);
        Ui.toast(c, "Kopyalandı");
    }

    private void noteMenu(String[] n) {
        Sheet.menu(c, n[1].isEmpty() ? "Not" : n[1], new String[]{"Aç", "Kopyala"}, new Icon.Kind[]{Icon.Kind.DOC, Icon.Kind.COPY},
            k -> { if (k == 0) Sheet.info(c, n[1].isEmpty() ? "Not" : n[1], n[2]); else copy(n[2]); });
    }

    private void addNote() {
        Sheet.input(c, "Yeni not", "Not", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, "Ekle", t -> {
            if (t.isEmpty()) return "Not boş olamaz";
            run(() -> ds.add("", t, "APK"), "Eklendi");
            return null;
        });
    }

    private void run(java.util.function.Supplier<DeskClient.Result> job, String done) {
        c.io.execute(() -> {
            DeskClient.Result r = job.get();
            c.ui.post(() -> {
                if (list == null || !list.isAttachedToWindow()) return;
                if (r.status == DeskClient.Status.OK) { Ui.toast(c, done); load(); }
                else Ui.toastLong(c, DeskSession.describe(r));
            });
        });
    }
}
