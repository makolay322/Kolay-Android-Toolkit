package app.kolay.shell;

import android.app.job.*;
import android.content.ComponentName;
import android.content.Context;
import app.kolay.app.Busy;

/**
 * Background self-update ("Otomatik güncelleme", on by default). Two jobs:
 * <ul>
 * <li>periodic check (6 h, survives a reboot): downloads a new release, by default only on an unmetered network
 *     (Wi-Fi), never with a low battery; then tries to install it;</li>
 * <li>one-off install, a little after the update was downloaded or the user left the app: installs only while the app
 *     is not on screen and nothing would be lost ({@link Busy}); while something is busy it retries with a back-off.</li>
 * </ul>
 * Android 12+ installs without a prompt once Kolay is the installer of record; if Android still wants a confirmation
 * (Android 10/11, or the first update after installing the APK by hand), one notification asks for it (one tap).
 */
public class UpdateJob extends JobService {
    private static final int ID = 4711, INSTALL_ID = 4712;
    /** Grace time after leaving the app (or a download) before installing restarts it. */
    static final long INSTALL_DELAY_MS = 2 * 60_000L;

    static void schedule(Context c) {
        try {
            JobScheduler js = c.getSystemService(JobScheduler.class);
            if (js == null) return;
            if (!Updater.auto(c)) { js.cancel(ID); js.cancel(INSTALL_ID); return; }
            boolean wifi = Updater.wifiOnly(c);
            String cfg = "2:" + wifi;   // job settings; a job from an older version or with other settings is replaced once
            JobInfo cur = js.getPendingJob(ID);
            if (cur != null && cur.isPersisted() && cfg.equals(Updater.prefs(c).getString("job_cfg", ""))) return;
            js.schedule(new JobInfo.Builder(ID, new ComponentName(c, UpdateJob.class))
                .setRequiredNetworkType(wifi ? JobInfo.NETWORK_TYPE_UNMETERED : JobInfo.NETWORK_TYPE_ANY)
                .setRequiresBatteryNotLow(true)
                .setPeriodic(6L * 3600 * 1000, 2L * 3600 * 1000)
                .setPersisted(true).build());   // survives a reboot (RECEIVE_BOOT_COMPLETED is declared)
            Updater.prefs(c).edit().putString("job_cfg", cfg).apply();
        } catch (Throwable ignored) { }
    }

    /** Installs the downloaded update in {@code delayMs} (replaces an earlier request). No-op with automatic updates off. */
    static void scheduleInstall(Context c, long delayMs) {
        if (!Updater.auto(c)) return;
        try {
            JobScheduler js = c.getSystemService(JobScheduler.class);
            if (js == null) return;
            js.schedule(new JobInfo.Builder(INSTALL_ID, new ComponentName(c, UpdateJob.class))
                .setMinimumLatency(delayMs)
                .setBackoffCriteria(10 * 60_000L, JobInfo.BACKOFF_POLICY_LINEAR)
                .setPersisted(true).build());
        } catch (Throwable ignored) { }
    }

    /**
     * Installs the downloaded update if that is fine right now.
     * @return true when it should be tried again later (something is busy)
     */
    static boolean installIfIdle(Context c) {
        if (!Updater.auto(c) || !Updater.ready(c)) return false;
        if (MainActivity.foreground) return false;   // leaving the app schedules the install again
        if (Updater.asked(c)) return false;          // a notification already asks the user for this version
        String busy = Busy.reason();
        if (busy != null) {
            Updater.setStatus(c, "Yeni sürüm hazır: " + Updater.stagedName(c) + " — " + busy + ", bitince kurulur.");
            return true;
        }
        if (!c.getPackageManager().canRequestPackageInstalls()) {   // "install unknown apps" is off: only the user can allow it
            Updater.markAsked(c);
            InstallResultReceiver.notifyReady(c, null);
            return false;
        }
        try { Updater.install(c, true); }
        catch (Exception e) { Updater.setStatus(c, "Güncelleme kurulamadı: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage())); }
        return false;
    }

    @Override public boolean onStartJob(JobParameters p) {
        new Thread(() -> {
            boolean retry = false;
            try {
                Context c = getApplicationContext();
                if (p.getJobId() == ID) Updater.check(c, false);
                boolean busy = installIfIdle(c);
                if (busy && p.getJobId() == INSTALL_ID) retry = true;
                else if (busy) scheduleInstall(c, 15 * 60_000L);
            } catch (Throwable ignored) { }
            jobFinished(p, retry);
        }, "update-job").start();
        return true;
    }

    @Override public boolean onStopJob(JobParameters p) { return false; }
}
