package app.kolay.app.tools.desk;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import app.kolay.app.ui.*;

/** Desk's web interface inside the app, already signed in via the stored session cookie. Stays on the Desk host; other links open in the browser. */
final class DeskWebScreen extends Screen {
    private final DeskSession ds;
    private WebView web;

    DeskWebScreen(DeskSession ds) { this.ds = ds; }

    @SuppressLint("SetJavaScriptEnabled")
    @Override public View create() {
        LinearLayout page = new LinearLayout(c.a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(new Header(c, "Desk", "", () -> c.nav.pop()).view);
        FrameLayout box = new FrameLayout(c.a);
        page.addView(box, new LinearLayout.LayoutParams(-1, 0, 1));
        final String base = ds.url();
        if (base == null) return page;
        final String host = Uri.parse(base).getHost();
        web = new WebView(c.a);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);   // Desk is a web app
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false);
        s.setSaveFormData(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setBackgroundColor(c.p.bg);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("https".equals(u.getScheme()) && host != null && host.equalsIgnoreCase(u.getHost())) return false;
                if ("https".equals(u.getScheme())) try { c.a.startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }
        });
        box.addView(web, new FrameLayout.LayoutParams(-1, -1));
        c.io.execute(() -> {
            DeskClient.Status[] err = {null};
            String ck = ds.cookie(err);
            c.ui.post(() -> {
                if (web == null) return;
                if (ck == null) { Ui.toastLong(c, DeskSession.describe(err[0], 0)); }
                else {
                    CookieManager cm = CookieManager.getInstance();
                    cm.setAcceptCookie(true);
                    cm.setCookie(base, ck + "; Path=/; Secure; HttpOnly");
                    cm.flush();
                }
                web.loadUrl(base + "/");
            });
        });
        return page;
    }

    @Override public boolean onBack() {
        if (web != null && web.canGoBack()) { web.goBack(); return true; }
        return false;
    }

    @Override public void onDestroy() {
        if (web != null) { web.stopLoading(); web.destroy(); web = null; }
    }
}
