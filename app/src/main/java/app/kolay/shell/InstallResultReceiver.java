package app.kolay.shell;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;

/**
 * Installer progress for a self-update. A confirmation request is shown at once when the app is on screen; from the
 * background job it becomes a notification instead (Android does not let a background app open screens): one tap opens
 * Android's own confirmation directly. Not exported.
 */
public class InstallResultReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "updates", CHANNEL_DONE = "update_done";
    private static final int N_READY = 7, N_DONE = 8;

    @Override public void onReceive(Context ctx, Intent i) {
        int status = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = android.os.Build.VERSION.SDK_INT >= 33
                ? i.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class) : i.getParcelableExtra(Intent.EXTRA_INTENT);
            if (i.getBooleanExtra(Updater.EXTRA_BACKGROUND, false) && !MainActivity.foreground) {
                Updater.markAsked(ctx);
                Updater.markInteractive(ctx);   // the user will answer it: offer to reopen the app afterwards
                Updater.setStatus(ctx, "Yeni sürüm hazır: " + Updater.stagedName(ctx) + " — Android onay istiyor (bildirime dokun).");
                notifyReady(ctx, confirm);
                return;
            }
            if (confirm != null) ctx.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else if (status != PackageInstaller.STATUS_SUCCESS) {
            String m = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            Updater.setStatus(ctx, status == PackageInstaller.STATUS_FAILURE_ABORTED ? "Güncelleme iptal edildi; ana sayfadaki banttan tekrar kurabilirsin."
                : "Güncelleme kurulamadı" + (m == null ? "." : ": " + m));
        }
    }

    private static Intent openApp(Context ctx) {
        return new Intent(ctx, MainActivity.class).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /**
     * "Yeni sürüm hazır" notification. With {@code confirm} (Android's confirmation of a pending install session) a tap
     * opens that confirmation directly; without, it opens Kolay, whose home-screen banner installs it.
     */
    static void notifyReady(Context ctx, Intent confirm) {
        try {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm == null) return;
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Uygulama güncellemesi", NotificationManager.IMPORTANCE_DEFAULT));
            Intent target = confirm != null ? confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) : openApp(ctx);
            PendingIntent pi = PendingIntent.getActivity(ctx, N_READY, target, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            String name = Updater.stagedName(ctx);
            nm.notify(N_READY, new Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_mono)
                .setContentTitle("Kolay güncellemesi hazır" + (name.isEmpty() ? "" : " (" + name + ")"))
                .setContentText(confirm != null ? "Kurmak için dokun ve onayla." : "Kurmak için dokun.")
                .setContentIntent(pi).setAutoCancel(true).build());
        } catch (Exception ignored) { }   // notifications off: the banner still shows on the next start
    }

    /**
     * After an update the user started: Kolay would reopen itself, but Android 10+ blocks a background app from opening
     * its screen. It is tried anyway (allowed on some devices; the activity then clears this notification), and a
     * heads-up notification offers the one tap that reopens it. It disappears by itself after 10 minutes.
     */
    static void notifyUpdated(Context ctx) {
        try {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(new NotificationChannel(CHANNEL_DONE, "Güncelleme tamamlandı", NotificationManager.IMPORTANCE_HIGH));
                PendingIntent pi = PendingIntent.getActivity(ctx, N_DONE, openApp(ctx), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                nm.notify(N_DONE, new Notification.Builder(ctx, CHANNEL_DONE)
                    .setSmallIcon(R.drawable.ic_mono)
                    .setContentTitle("Kolay güncellendi (" + Updater.installedName(ctx) + ")")
                    .setContentText("Yeniden açmak için dokun.")
                    .setCategory(Notification.CATEGORY_STATUS)
                    .setTimeoutAfter(10 * 60_000L)
                    .setContentIntent(pi).setAutoCancel(true).build());
            }
        } catch (Exception ignored) { }
        try { ctx.startActivity(openApp(ctx)); } catch (RuntimeException ignored) { }   // usually blocked silently (background start)
    }

    /** The app is open again: the "Kolay güncellendi" notification is no longer needed. */
    static void clearNotifications(Context ctx) {
        try {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm != null) nm.cancel(N_DONE);
        } catch (Exception ignored) { }
    }
}
