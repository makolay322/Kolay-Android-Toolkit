package app.kolay.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import app.kolay.app.doc.PhotoPick;
import app.kolay.app.screens.HomeScreen;
import app.kolay.app.tools.qr.QrTool;
import app.kolay.app.tools.scan.DocsScreen;
import app.kolay.app.tools.youtube.YoutubeTool;
import app.kolay.app.ui.*;
import app.kolay.app.viewer.Viewer;
import app.kolay.shell.Host;

/** UI entry point: sets up theme, navigation and the home screen inside {@code MainActivity}, which forwards its lifecycle here. */
public final class Entry {
    /** Must match PrayerWidget.ACTION_PRAYER in the shell (widget tap). */
    static final String ACTION_PRAYER = "app.kolay.action.PRAYER";
    private Ctx c;

    public void onCreate(Host host, Bundle saved) {
        Palette p = Palette.of(host.activity());
        c = new Ctx(host, p);
        android.app.Activity a = c.a;

        // Share-sheet "YouTube Özet": no app UI at all. The activity is transparent and only shows the summary sheet over the sharing app.
        if (a instanceof app.kolay.shell.YoutubePopup) {
            FrameLayout shell = new FrameLayout(a);
            a.setContentView(shell);
            new Nav(c, shell);
            Intent pin = a.getIntent();
            String text = pin == null ? null : pin.getStringExtra(Intent.EXTRA_TEXT);
            if (saved == null) new YoutubeTool().popup(c, text);
            else a.finish();   // process death restore: nothing to resume
            return;
        }

        // Edge-to-edge: transparent bars, the pages are padded by the insets in Nav (the home hero draws under the status bar).
        android.view.Window w = a.getWindow();
        w.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        w.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        w.setStatusBarContrastEnforced(false);
        w.setNavigationBarContrastEnforced(false);
        w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(p.bg));   // the chosen theme, not the resource default
        if (android.os.Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(false);
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!p.dark) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        w.getDecorView().setSystemUiVisibility(flags);

        FrameLayout root = new FrameLayout(a);
        root.setBackgroundColor(p.bg);
        a.setContentView(root);

        Intent in = a.getIntent();
        // Share-sheet "Kolay'a kaydet": only the save page; leaving it closes the activity (Back / Bitti call finish).
        if (a instanceof app.kolay.shell.SaveShare) {
            new Nav(c, root).push(new app.kolay.app.tools.files.SaveShareScreen(in));
            return;
        }
        // Started by the launcher to set up the widget's look (PrayerWidgetConfig): only that page; leaving it closes the activity.
        if (in != null && android.appwidget.AppWidgetManager.ACTION_APPWIDGET_CONFIGURE.equals(in.getAction())) {
            new Nav(c, root).push(new app.kolay.app.tools.namaz.WidgetStyleScreen(true));
            return;
        }
        new Nav(c, root).push(new HomeScreen());
        // Recreated after a theme change in Ayarlar: back on that page (over home), so the change is seen where it was made.
        if (app.kolay.app.screens.SettingsScreen.reopen) {
            app.kolay.app.screens.SettingsScreen.reopen = false;
            c.nav.push(new app.kolay.app.screens.SettingsScreen());
        }
        // Opened from the quick-settings tile: show the QR reader on top of home (so Back lands on home).
        // Only on a fresh start, and consume the action so a later recreate() does not reopen it.
        if (saved == null && in != null && QrTool.ACTION_QR.equals(in.getAction())) {
            in.setAction(Intent.ACTION_MAIN);
            c.nav.push(new QrTool().open(c));
        }
        // Tapped prayer-time widget: the prayer times on top of home.
        if (saved == null && in != null && ACTION_PRAYER.equals(in.getAction())) {
            in.setAction(Intent.ACTION_MAIN);
            c.nav.push(new app.kolay.app.tools.namaz.NamazTool().open(c));
        }
        // Pictures shared via "Metne çevir": straight to text recognition in the documents flow. Only content:// pictures
        // (the share grant), consumed like the others. Checked before text: a picture share may carry a caption too.
        String type = in == null ? null : in.getType();
        if (saved == null && type != null && type.startsWith("image/")
                && (Intent.ACTION_SEND.equals(in.getAction()) || Intent.ACTION_SEND_MULTIPLE.equals(in.getAction()))) {
            java.util.List<android.net.Uri> uris = new java.util.ArrayList<>();
            for (android.net.Uri u : PhotoPick.uris(in)) if ("content".equals(u.getScheme())) uris.add(u);
            in.setAction(Intent.ACTION_MAIN);
            in.removeExtra(Intent.EXTRA_STREAM);
            in.removeExtra(Intent.EXTRA_TEXT);
            in.setClipData(null);
            if (!uris.isEmpty()) c.nav.push(new DocsScreen(uris));
        }
        // "Birlikte aç" (ACTION_VIEW) for documents: straight to the viewer; Back returns to the opening app. Consumed like the others.
        if (saved == null && in != null && Intent.ACTION_VIEW.equals(in.getAction()) && in.getData() != null) {
            android.net.Uri u = in.getData();
            String t = in.getType();
            in.setAction(Intent.ACTION_MAIN);
            if (!privateFile(u)) c.nav.push(Viewer.external(u, t));
            else Ui.toastLong(c, "Bu dosya açılamadı: bir uygulamanın kendi iç klasöründe. Dosyayı o uygulamadan “Paylaş” ile gönder.");
        }
    }

    /** A file:// link from another app into app-private storage (/data/…): never opened, so no app can make Kolay show its own files. */
    private static boolean privateFile(android.net.Uri u) {
        if (!"file".equalsIgnoreCase(u.getScheme())) return false;
        try { return u.getPath() == null || new java.io.File(u.getPath()).getCanonicalPath().startsWith("/data/"); }
        catch (java.io.IOException e) { return true; }
    }

    public void onResume() {
        app.kolay.app.tools.files.Jobs.resumed(true);
        Screen s = c == null ? null : c.nav.top();
        if (s != null) s.onResume();
    }

    public void onPause() {
        app.kolay.app.tools.files.Jobs.resumed(false);
        Screen s = c == null ? null : c.nav.top();
        if (s != null) s.onPause();
    }

    public void onPermissionResult(int req, String[] perms, int[] results) {
        Screen s = c.nav.top();
        if (s != null) s.onPermission(req, perms, results);
    }

    public void onActivityResult(int req, int res, Intent data) {
        Screen s = c.nav.top();
        if (s != null) s.onActivityResult(req, res, data);
    }

    public boolean onBackPressed() {
        Screen s = c.nav.top();
        if (s != null && s.onBack()) return true;
        return c.nav.pop();
    }

    public void onDestroy() {
        c.host.onUpdateReady(null);
        c.nav.destroyAll();
        c.io.shutdownNow();
    }
}
