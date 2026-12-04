package app.kolay.app.tools.desk;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Minimal client of a Desk server (POST /_/login, POST /_/api/notes/*). There is no built-in address: the user types it. HTTPS only, system trust store, short timeouts, no redirects.
 * A wrong password (login 401) is never retried here: the server bans an IP after 5 wrong tries. No Origin header is sent.
 * The password, cookie and note text are never logged.
 */
public final class DeskClient {
    public enum Status { OK, NO_CONFIG, BAD_URL, BAD_PASSWORD, BLOCKED, SESSION, REJECTED, TOO_LARGE, NETWORK, SERVER }

    public static final class Result {
        public final Status status; public final int http; public final String body, cookie;
        Result(Status s, int http) { this(s, http, null, null); }
        Result(Status s, int http, String body, String cookie) { this.status = s; this.http = http; this.body = body; this.cookie = cookie; }
    }

    private static final int CONNECT_MS = 8000, READ_MS = 12000, MAX_BODY = 1 << 20;
    private static String lastSetCookie;   // gd_s of the latest response (calls are synchronized)

    private DeskClient() {}

    /** @return the cleaned https base URL (no trailing slash), or null when it is not a usable https address. There is no default address. */
    public static String normalize(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        if (!s.contains("://")) s = "https://" + s;
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        try {
            URL u = new URL(s);
            if (!"https".equalsIgnoreCase(u.getProtocol()) || u.getHost() == null || u.getHost().isEmpty()
                || u.getUserInfo() != null || u.getQuery() != null || !(u.getPath().isEmpty())) return null;
            return s;
        } catch (Exception e) { return null; }
    }

    /** One login attempt (never retried here). OK carries the session cookie {@code gd_s=...}. */
    public static Result login(String baseUrl, String password) {
        String base = normalize(baseUrl);
        if (base == null) return new Result(Status.BAD_URL, 0);
        if (password == null || password.isEmpty()) return new Result(Status.NO_CONFIG, 0);
        return loginAt(base, password);
    }

    /** POST {@code path} (e.g. "notes/add") with a JSON body and the session cookie. 401/423 come back as SESSION: the caller decides on a fresh login. */
    public static Result api(String baseUrl, String cookie, String path, String json) {
        String base = normalize(baseUrl);
        if (base == null) return new Result(Status.BAD_URL, 0);
        if (cookie == null || cookie.isEmpty()) return new Result(Status.SESSION, 401);
        return apiAt(base, cookie, path, json);
    }

    /** Package-private so the JVM test can point it at a local fake server; the public entry points enforce https. */
    static synchronized Result loginAt(String base, String password) {
        try {
            HttpURLConnection lc = open(base + "/_/login");
            byte[] lb = ("{\"password\":" + q(password) + ",\"client\":\"apk\"}").getBytes(StandardCharsets.UTF_8);
            int[] code = {0};
            String body = write(lc, lb, code);
            int h = code[0];
            if (h == 401) return new Result(Status.BAD_PASSWORD, h);
            if (h == 403 || h == 429) return new Result(Status.BLOCKED, h);
            if (h != 200) return new Result(Status.SERVER, h);
            String ck = lastSetCookie;
            if (ck == null) return new Result(Status.SERVER, h);
            return new Result(Status.OK, h, null, ck);
        } catch (java.io.IOException e) {
            return new Result(Status.NETWORK, 0);
        }
    }

    static synchronized Result apiAt(String base, String cookie, String path, String json) {
        try {
            HttpURLConnection c = open(base + "/_/api/" + path);
            c.setRequestProperty("Cookie", cookie);
            int[] code = {0};
            String body = write(c, json.getBytes(StandardCharsets.UTF_8), code);
            int h = code[0];
            switch (h) {
                case 200: return new Result(Status.OK, h, body, null);
                case 400: return new Result(Status.REJECTED, h);
                case 401: case 423: return new Result(Status.SESSION, h);
                case 403: case 429: return new Result(Status.BLOCKED, h);
                case 507: return new Result(Status.TOO_LARGE, h);
                default: return new Result(Status.SERVER, h);
            }
        } catch (java.io.IOException e) {
            return new Result(Status.NETWORK, 0);
        }
    }

    private static HttpURLConnection open(String url) throws java.io.IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(CONNECT_MS); c.setReadTimeout(READ_MS);
        c.setInstanceFollowRedirects(false);
        c.setUseCaches(false);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        c.setRequestProperty("Accept", "application/json");
        return c;
    }

    private static String write(HttpURLConnection c, byte[] b, int[] codeOut) throws java.io.IOException {
        try {
            c.setFixedLengthStreamingMode(b.length);
            try (OutputStream o = c.getOutputStream()) { o.write(b); }
            int code = c.getResponseCode();
            codeOut[0] = code;
            lastSetCookie = sessionCookie(c);
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            ByteArrayOutputStream sink = new ByteArrayOutputStream();
            if (in != null) { byte[] buf = new byte[4096]; int n, tot = 0;
                while ((n = in.read(buf)) > 0 && (tot += n) <= MAX_BODY) sink.write(buf, 0, n); in.close(); }
            return new String(sink.toByteArray(), StandardCharsets.UTF_8);
        } finally { c.disconnect(); }
    }

    private static String sessionCookie(HttpURLConnection c) {
        Map<String, List<String>> h = c.getHeaderFields();
        if (h == null) return null;
        for (Map.Entry<String, List<String>> e : h.entrySet()) {
            if (e.getKey() == null || !e.getKey().equalsIgnoreCase("Set-Cookie")) continue;
            for (String v : e.getValue()) if (v.startsWith("gd_s=")) { int i = v.indexOf(';'); return i < 0 ? v : v.substring(0, i); }
        }
        return null;
    }

    static String q(String s) {
        if (s == null) return "null";
        StringBuilder b = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default: if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch)); else b.append(ch);
            }
        }
        return b.append('"').toString();
    }
}
