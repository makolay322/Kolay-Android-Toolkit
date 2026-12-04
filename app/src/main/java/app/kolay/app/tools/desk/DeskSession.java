package app.kolay.app.tools.desk;

import app.kolay.shell.Host;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * The user's Desk account on this device: address, password and session cookie, all typed or obtained at run time and kept only in
 * {@link Host#secret} (Keystore-encrypted). Nothing is built in. Call from a background thread.
 * A wrong password is tried once; the same address+password is then not sent again until the user changes it (the server bans an IP
 * after 5 wrong tries). An expired/locked session triggers exactly one fresh login per call.
 */
public final class DeskSession {
    private static final String URL = "desk_url", PASS = "desk_pw", BAD = "desk_bad", COOKIE = "desk_ck";

    private final Host host;

    public DeskSession(Host host) { this.host = host; }

    public boolean configured() { return DeskClient.normalize(host.secret(URL)) != null && !host.secret(PASS).isEmpty(); }

    public String url() { return DeskClient.normalize(host.secret(URL)); }

    /** First-time / explicit login with typed values; stores address, password and cookie only when the server accepted them. */
    public synchronized DeskClient.Result signIn(String rawUrl, String password) {
        String base = DeskClient.normalize(rawUrl);
        if (base == null) return new DeskClient.Result(DeskClient.Status.BAD_URL, 0);
        if (password == null || password.isEmpty()) return new DeskClient.Result(DeskClient.Status.NO_CONFIG, 0);
        DeskClient.Result r = DeskClient.login(base, password);
        if (r.status == DeskClient.Status.OK) {
            host.setSecret(URL, base); host.setSecret(PASS, password); host.setSecret(COOKIE, r.cookie); host.setSecret(BAD, "");
        }
        return r;
    }

    /** Forget address, password and session on this device. */
    public synchronized void signOut() {
        host.setSecret(URL, ""); host.setSecret(PASS, ""); host.setSecret(COOKIE, ""); host.setSecret(BAD, "");
    }

    /** @return a working {@code gd_s=...} cookie (logging in if needed), or null with {@code err[0]} set. */
    public synchronized String cookie(DeskClient.Status[] err) {
        String ck = host.secret(COOKIE);
        if (!ck.isEmpty()) return ck;
        return relogin(err);
    }

    public synchronized DeskClient.Result call(String path, String json) {
        String base = url(), pw = host.secret(PASS);
        if (base == null || pw.isEmpty()) return new DeskClient.Result(DeskClient.Status.NO_CONFIG, 0);
        DeskClient.Status[] err = {null};
        String ck = cookie(err);
        if (ck == null) return new DeskClient.Result(err[0], 0);
        DeskClient.Result r = DeskClient.api(base, ck, path, json);
        if (r.status != DeskClient.Status.SESSION) return r;
        host.setSecret(COOKIE, "");   // expired or locked: one fresh login, one retry
        ck = relogin(err);
        if (ck == null) return new DeskClient.Result(err[0], 0);
        return DeskClient.api(base, ck, path, json);
    }

    public DeskClient.Result add(String title, String text, String source) {
        return call("notes/add", "{\"title\":" + DeskClient.q(title) + ",\"text\":" + DeskClient.q(text) + ",\"source\":" + DeskClient.q(source) + "}");
    }

    public DeskClient.Result list() { return call("notes/list", "{}"); }

    public DeskClient.Result delete(String id) { return call("notes/delete", "{\"id\":" + DeskClient.q(id) + "}"); }

    private String relogin(DeskClient.Status[] err) {
        String base = url(), pw = host.secret(PASS);
        if (base == null || pw.isEmpty()) { err[0] = DeskClient.Status.NO_CONFIG; return null; }
        String bad = sha(base + "\n" + pw);
        if (!bad.isEmpty() && bad.equals(host.secret(BAD))) { err[0] = DeskClient.Status.BAD_PASSWORD; return null; }
        DeskClient.Result r = DeskClient.login(base, pw);
        if (r.status == DeskClient.Status.BAD_PASSWORD) host.setSecret(BAD, bad);
        if (r.status != DeskClient.Status.OK) { err[0] = r.status; return null; }
        host.setSecret(COOKIE, r.cookie);
        return r.cookie;
    }

    private static String sha(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder b = new StringBuilder(); for (byte x : d) b.append(String.format("%02x", x)); return b.toString();
        } catch (Exception e) { return ""; }
    }

    public static String describe(DeskClient.Result r) { return describe(r.status, r.http); }

    public static String describe(DeskClient.Status s, int http) {
        switch (s) {
            case NO_CONFIG: return "Önce Desk karosundan adres ve parola ile giriş yap";
            case BAD_URL: return "Adres geçerli bir https:// adresi olmalı";
            case BAD_PASSWORD: return "Parola yanlış; Desk karosunda çıkış yapıp yeniden gir";
            case BLOCKED: return "Sunucu engelledi (çok fazla deneme); bir süre bekle";
            case SESSION: return "Oturum açılamadı, tekrar dene";
            case NETWORK: return "Ağ hatası: Desk'e ulaşılamadı";
            case REJECTED: return "Desk isteği kabul etmedi";
            case TOO_LARGE: return "Desk not sınırına ulaştı";
            default: return "Desk hatası (HTTP " + http + ")";
        }
    }
}
