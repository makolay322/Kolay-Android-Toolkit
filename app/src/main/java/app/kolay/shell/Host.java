package app.kolay.shell;

import android.app.Activity;
import java.io.File;
import java.io.IOException;
import java.util.function.BooleanSupplier;
import java.util.function.LongConsumer;

/**
 * What the platform layer ({@code app.kolay.shell}: activity, updater, key store, prayer engine) offers the UI and the tools
 * ({@code app.kolay.app}). One APK, one build: this is an ordinary internal interface, free to change.
 */
public interface Host {
    /** The activity the whole UI is built in. */
    Activity activity();

    // ---- secrets (device-specific, encrypted at rest, never part of the repo or the APK) ----

    /** @return the stored secret for {@code name}, or "" when unset. Re-read on every use. */
    String secret(String name);
    /** Stores a secret; a null/blank value deletes it. */
    void setSecret(String name, String value);

    /** Directory whose "tessdata/" subfolder holds the *.traineddata files (what TessBaseAPI.init expects). */
    File tessDataParent();

    // ---- OCR language data (downloaded on demand from a pinned tessdata_fast commit, size + SHA-256 checked) ----

    /** The downloadable OCR languages, Tesseract codes ("deu", "tur", "eng"). */
    String[] tessLanguages();
    boolean tessInstalled(String lang);
    /** Bytes on disk, 0 when not installed. */
    long tessInstalledSize(String lang);
    /** Bytes a download takes, 0 for an unknown language. */
    long tessDownloadSize(String lang);
    /**
     * Blocking: call off the main thread. {@code progress} receives the bytes so far (on the calling thread),
     * {@code cancelled} is polled between chunks. The file is placed only after its size and SHA-256 match.
     */
    void tessDownload(String lang, LongConsumer progress, BooleanSupplier cancelled) throws IOException;
    /** @return false when the file could not be removed (e.g. it is being downloaded). */
    boolean tessDelete(String lang);

    // ---- old-Office plugin (.doc/.xls/.ppt reader, downloaded on demand from a fixed GitHub release, size + SHA-256 pinned) ----

    boolean officePluginInstalled();
    /** Bytes the download takes (= bytes on disk once installed). */
    long officePluginSize();
    /** Blocking, like {@link #tessDownload}. The file is placed (read-only) only after its size and SHA-256 match. */
    void officePluginDownload(LongConsumer progress, BooleanSupplier cancelled) throws IOException;
    /** Blocking: the installed plugin's bytes, size + SHA-256 checked again (a mismatch deletes it and throws SecurityException). */
    java.nio.ByteBuffer officePluginDex() throws IOException;
    /** @return false when the file could not be removed (e.g. it is being downloaded). */
    boolean officePluginDelete();

    /** Installed version name, e.g. "2026.12.01". Updates come from the separate Kolay Hub app, not from Kolay itself. */
    String versionName();

    String releasesUrl();

    // ---- prayer times (engine, widget and alarms live in app.kolay.shell so they work while the UI is closed) ----

    /** @return {latitude, longitude} saved by {@link #prayerSetLocation}, or null when none yet */
    double[] prayerLocation();
    /** Saves the location (kept on the device) and repaints the widget / re-arms the reminder. */
    void prayerSetLocation(double lat, double lon);
    /** @return 6 epoch-ms instants (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha) for the local date (month 1-12), or null without a location */
    long[] prayerTimes(int year, int month, int day);
    /** Which prayers have the reminder on: bit i = prayer i (0 Sabah, 2 Öğle, 3 İkindi, 4 Akşam, 5 Yatsı; bit 1 unused). */
    int prayerReminderMask();
    void prayerSetReminderMask(int mask);
    /** Asks the launcher to add the prayer widget to the home screen; false when the launcher cannot do that. */
    boolean prayerPinWidget();
    /** Widget appearance, the same for all placed widgets: {background colour, or 0 = follow the wallpaper; opacity 0..100;
     *  text colour, or 0 = dark or light by the background}. */
    int[] prayerWidgetStyle();
    /** Saves the widget appearance and repaints every placed widget at once. */
    void prayerSetWidgetStyle(int background, int opacity, int ink);
    /** The widget as it looks at {@code widthDp} x {@code heightDp} with an unsaved appearance (live preview; inflate with {@code apply}/{@code reapply}). */
    android.widget.RemoteViews prayerWidgetPreview(int background, int opacity, int ink, int widthDp, int heightDp);
    /** The wallpaper's main colour (what a transparent widget shows through). */
    int prayerWallpaperColor();

    /** Deletes {@code f} and everything below it; best effort, any thread. */
    static void deleteTree(File f) {
        if (f == null || !f.exists()) return;
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) deleteTree(k);
        f.delete();
    }
}
