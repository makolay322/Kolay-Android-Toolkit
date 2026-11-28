package app.kolay.app;

import app.kolay.app.tools.files.Jobs;
import app.kolay.app.tools.files.ShareProvider;
import app.kolay.app.tools.files.TransferService;
import app.kolay.app.tools.scan.ScanSession;

/**
 * Work that installing an update would break (installing replaces the app and ends its process). Read by the background
 * self-update ({@code app.kolay.shell.UpdateJob}) from its own thread; each check is a cheap, possibly stale read.
 */
public final class Busy {
    private Busy() {}

    /** @return why an update must wait now (shown in Ayarlar), or null when nothing would be lost */
    public static String reason() {
        if (TransferService.running() || Jobs.busy()) return "bir dosya işlemi sürüyor";
        if (ShareProvider.openStreams() > 0) return "bir Samba dosyası açık";
        if (ScanSession.inProgress()) return "bir belge taraması açık";
        return null;
    }
}
