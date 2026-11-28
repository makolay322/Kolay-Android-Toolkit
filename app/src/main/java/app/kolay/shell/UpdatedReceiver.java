package app.kolay.shell;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** MY_PACKAGE_REPLACED: finishes a self-update ({@link Updater#afterUpdate}). The class name is frozen once shipped. */
public class UpdatedReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (i != null && Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) Updater.afterUpdate(c);
    }
}
