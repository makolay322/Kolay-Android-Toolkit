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
 * Sends one note to a Desk server (POST /_/login, POST /_/api/notes/add). HTTPS only, system trust store, short timeouts, no redirects.
 * A wrong password (login 401) is never retried: the server bans an IP after 5 wrong tries. The session cookie lives in memory only.
 * The password and the note text are never logged.
 */
public final class DeskClient {
    public static final String DEFAULT_URL = "https://desk.000329.xyz";

    public enum Status { OK, NO_CONFIG, BAD_URL, BAD_PASSWORD, BLOCKED, SESSION, REJECTED, TOO_LARGE, NETWORK, SERVER }

    public static final class Result {
        public final Status status; public final int http;
        Result(Status s, int http) { this.status = s; this.http = http; }
    }

    private static final int CONNECT_MS = 8000, READ_MS = 12000;
    private static String lastSetCookie;   // gd_s of the latest response (run() is synchronized)
    private static String cookie, cookieKey;   // in memory only; cookieKey ties it to base URL + password

    private DeskClient() {}

    /** @return the cleaned https base URL (no trailing slash), or null when it is not a usable https address. */
    public static String normalize(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) s = DEFAULT_URL;
        else if (!s.contains("://")) s = "https://" + s;
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        try {
            URL u = new URL(s);
            if (!"https".equalsIgnoreCase(u.getProtocol()) || u.getHost() == null || u.getHost().isEmpty()
                || u.getUserInfo() != null || u.getQuery() != null || !(u.getPath().isEmpty())) return null;
            return s;
        } catch (Exception e) { return null; }
    }

    public static Result send(String baseUrl, String password, String title, String text, String source) {
        String base = normalize(baseUrl);
        if (base == null) return new Result(Status.BAD_URL, 0);
        if (password == null || password.isEmpty() || text == null || text.trim().isEmpty()) return new Result(Status.NO_CONFIG, 0);
        return run(base, password, title, text, source);
    }

    /** Package-private so the JVM test can point it at a local fake server; the public entry point enforces https. */
    static synchronized Result run(String base, String password, String title, String text, String source) {
        String key = base + "\n" + password;
        String body = "{\"title\":" + q(title) + ",\"text\":" + q(text) + ",\"source\":" + q(source) + "}";
        try {
            if (cookie != null && key.equals(cookieKey)) {
                int[] code = {0};
                Result r = post(base + "/_/api/notes/add", body, cookie, code);
                if (r != null) return r;
                if (code[0] == 401 || code[0] == 423) cookie = null;   // expired/locked: one fresh login below
                else return new Result(Status.SERVER, code[0]);
            }
            // Single login attempt. Wrong password (401) stops here, never retried.
            HttpURLConnection lc = open(base + "/_/login");
            byte[] lb = ("{\"password\":" + q(password) + ",\"client\":\"apk\"}").getBytes(StandardCharsets.UTF_8);
            int lcode = write(lc, lb);
            if (lcode == 401) return new Result(Status.BAD_PASSWORD, 401);
            if (lcode == 403 || lcode == 429) return new Result(Status.BLOCKED, lcode);
            if (lcode != 200) return new Result(Status.SERVER, lcode);
            String ck = lastSetCookie;
            if (ck == null) return new Result(Status.SERVER, 200);
            cookie = ck; cookieKey = key;
            int[] code = {0};
            Result r = post(base + "/_/api/notes/add", body, cookie, code);
            if (r != null) return r;
            if (code[0] == 401 || code[0] == 423) { cookie = null; return new Result(Status.SESSION, code[0]); }
            return new Result(Status.SERVER, code[0]);
        } catch (java.io.IOException e) {
            return new Result(Status.NETWORK, 0);
        }
    }

    /** @return a final Result for definite outcomes, or null when {@code code[0]} is 401/423 (caller decides) or unknown. */
    private static Result post(String url, String body, String ck, int[] code) throws java.io.IOException {
        HttpURLConnection c = open(url);
        c.setRequestProperty("Cookie", ck);
        int h = write(c, body.getBytes(StandardCharsets.UTF_8));
        code[0] = h;
        switch (h) {
            case 200: return new Result(Status.OK, h);
            case 400: return new Result(Status.REJECTED, h);
            case 403: case 429: return new Result(Status.BLOCKED, h);
            case 507: return new Result(Status.TOO_LARGE, h);
            default: return null;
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

    private static int write(HttpURLConnection c, byte[] b) throws java.io.IOException {
        try {
            c.setFixedLengthStreamingMode(b.length);
            try (OutputStream o = c.getOutputStream()) { o.write(b); }
            int code = c.getResponseCode();
            lastSetCookie = sessionCookie(c);
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            if (in != null) { ByteArrayOutputStream sink = new ByteArrayOutputStream(); byte[] buf = new byte[1024]; int n, tot = 0;
                while ((n = in.read(buf)) > 0 && (tot += n) < 65536) sink.write(buf, 0, n); in.close(); }
            return code;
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
