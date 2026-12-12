package app.kolay.shell;

import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Pure-Java crypto helpers (no Android types) so they can be tested on a desktop JVM. */
final class Verify {
    private Verify() {}

    static String sha256(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) { return sha256(in); }
    }

    static String sha256(InputStream in) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = new byte[65536]; int n;
            while ((n = in.read(b)) > 0) md.update(b, 0, n);
            StringBuilder sb = new StringBuilder();
            for (byte x : md.digest()) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new IOException(e); }
    }
}
