package app.kolay.shell;

import android.app.Activity;
import android.app.NotificationManager;
import android.app.job.JobScheduler;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import app.kolay.app.Entry;
import java.io.*;
import java.util.function.BooleanSupplier;
import java.util.function.LongConsumer;

/**
 * The only activity (plus {@link PrayerWidgetConfig}, the same UI opened on the widget appearance page). Prepares the platform pieces (key store, OCR data) and hands the window to the UI
 * ({@link Entry}). The class name stays {@code app.kolay.shell.MainActivity} on purpose: launcher shortcuts point at it.
 */
public class MainActivity extends Activity {
    private static final String TAG = "Kolay";

    private SecretStore secrets;
    private Entry ui;

    /** The layouts use fixed-height rows and buttons: the system font size is honoured up to this factor so text still fits. */
    private static final float MAX_FONT_SCALE = 1.3f;

    @Override protected void attachBaseContext(Context base) {
        android.content.res.Configuration cfg = base.getResources().getConfiguration();
        // The theme picked in Ayarlar decides day/night (not the system setting), so platform widgets match the app's colors.
        int night = app.kolay.app.ui.Theme.isDark(base) ? android.content.res.Configuration.UI_MODE_NIGHT_YES : android.content.res.Configuration.UI_MODE_NIGHT_NO;
        int uiMode = (cfg.uiMode & ~android.content.res.Configuration.UI_MODE_NIGHT_MASK) | night;
        if (cfg.fontScale > MAX_FONT_SCALE || uiMode != cfg.uiMode) {
            cfg = new android.content.res.Configuration(cfg);
            cfg.fontScale = Math.min(cfg.fontScale, MAX_FONT_SCALE);
            cfg.uiMode = uiMode;
            base = base.createConfigurationContext(cfg);
        }
        super.attachBaseContext(base);
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        secrets = new SecretStore(this);
        cleanupLegacy();
        try { ensureTessdata(); } catch (RuntimeException e) { Log.e(TAG, "tessdata", e); }
        ui = new Entry();
        ui.onCreate(new HostImpl(), saved);
        if (this instanceof YoutubePopup || this instanceof SaveShare) return;   // the share pages does none of the app's housekeeping
        Context app = getApplicationContext();   // the widget follows the wallpaper: repaint whenever the app opens
        new Thread(() -> { try { PrayerWidget.updateAll(app); } catch (Throwable ignored) { } }).start();
    }

    /**
     * Leftovers of earlier designs; every step is a no-op once done, so it simply runs on each start: the old two-APK
     * layout (downloaded modules + bookkeeping) and the in-app self-update, removed in 2026.12.01 (updates now come only
     * through the separate Kolay Hub app): its staged APK, partial download, state, scheduled jobs and notification channels.
     */
    private void cleanupLegacy() {
        Host.deleteTree(new File(getFilesDir(), "payloads"));
        deleteSharedPreferences("registry");
        new File(getCacheDir(), "payload.download").delete();
        new File(getCacheDir(), "shell.download").delete();
        Host.deleteTree(new File(getFilesDir(), "update"));
        new File(getCacheDir(), "update.download").delete();
        deleteSharedPreferences("updates");
        try {
            JobScheduler js = getSystemService(JobScheduler.class);
            if (js != null) { js.cancel(4711); js.cancel(4712); }   // the old UpdateJob's periodic check and install
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) { nm.deleteNotificationChannel("updates"); nm.deleteNotificationChannel("update_done"); }
        } catch (RuntimeException e) { Log.e(TAG, "legacy cleanup", e); }
    }

    /**
     * OCR language data is downloaded on demand ({@link TessData}). Until 1.028 deu.traineddata was copied here from the APK;
     * that copy is the same file and stays (it counts as installed). Only certainly incomplete leftovers are removed.
     */
    private void ensureTessdata() {
        TessData.cleanup(this);
        deleteSharedPreferences("tessdata");   // bookkeeping of the old copy step
    }

    private final class HostImpl implements Host {
        @Override public Activity activity() { return MainActivity.this; }
        @Override public String secret(String n) { return secrets.get(n); }
        @Override public void setSecret(String n, String v) { secrets.set(n, v); }
        @Override public File tessDataParent() { return getFilesDir(); }
        @Override public String[] tessLanguages() { return TessData.LANGS.clone(); }
        @Override public boolean tessInstalled(String l) { return TessData.installed(MainActivity.this, l); }
        @Override public long tessInstalledSize(String l) { return TessData.installedSize(MainActivity.this, l); }
        @Override public long tessDownloadSize(String l) { return TessData.downloadSize(l); }
        @Override public void tessDownload(String l, LongConsumer progress, BooleanSupplier cancelled) throws IOException {
            TessData.download(getApplicationContext(), l, progress, cancelled);
        }
        @Override public boolean tessDelete(String l) { return TessData.delete(MainActivity.this, l); }
        @Override public boolean officePluginInstalled() { return OfficePlugin.installed(MainActivity.this); }
        @Override public long officePluginSize() { return OfficePlugin.SIZE; }
        @Override public void officePluginDownload(LongConsumer progress, BooleanSupplier cancelled) throws IOException {
            OfficePlugin.download(getApplicationContext(), progress, cancelled);
        }
        @Override public java.nio.ByteBuffer officePluginDex() throws IOException { return OfficePlugin.dex(getApplicationContext()); }
        @Override public boolean officePluginDelete() { return OfficePlugin.delete(MainActivity.this); }
        @Override public String versionName() {
            try { String n = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; return n == null ? "" : n; }
            catch (Exception e) { return ""; }
        }
        @Override public String releasesUrl() { return Config.RELEASES_PAGE; }
        @Override public double[] prayerLocation() { return Prayer.location(MainActivity.this); }
        @Override public void prayerSetLocation(double lat, double lon) { Prayer.setLocation(MainActivity.this, lat, lon); }
        @Override public long[] prayerTimes(int y, int m, int d) { return Prayer.times(MainActivity.this, y, m, d); }
        @Override public int prayerReminderMask() { return Prayer.reminderMask(MainActivity.this); }
        @Override public void prayerSetReminderMask(int mask) { Prayer.setReminderMask(MainActivity.this, mask); }
        @Override public boolean prayerPinWidget() { return Prayer.pinWidget(MainActivity.this); }
        @Override public int[] prayerWidgetStyle() { return PrayerWidget.style(MainActivity.this); }
        @Override public void prayerSetWidgetStyle(int bg, int opacity, int ink) { PrayerWidget.setStyle(MainActivity.this, bg, opacity, ink); }
        @Override public android.widget.RemoteViews prayerWidgetPreview(int bg, int opacity, int ink, int w, int h) { return PrayerWidget.preview(MainActivity.this, bg, opacity, ink, w, h); }
        @Override public int prayerWallpaperColor() { return PrayerWidget.wallpaperColor(MainActivity.this); }
    }

    // ---- lifecycle forwarding ------------------------------------------------------------------

    @Override protected void onResume() { super.onResume(); ui.onResume(); }

    @Override protected void onPause() { ui.onPause(); super.onPause(); }

    @Override public void onRequestPermissionsResult(int req, String[] p, int[] r) {
        super.onRequestPermissionsResult(req, p, r);
        ui.onPermissionResult(req, p, r);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        ui.onActivityResult(req, res, data);
    }

    @Override public void onBackPressed() { if (!ui.onBackPressed()) super.onBackPressed(); }

    @Override protected void onDestroy() {
        ui.onDestroy();
        super.onDestroy();
    }
}
