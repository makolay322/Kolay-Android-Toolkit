package app.kolay.shell;

/** Everything that identifies this deployment. */
final class Config {
    private Config() {}

    static final String REPO_BASE = "https://github.com/makolay322/Kolay-Android-Toolkit/";
    static final String RELEASES_PAGE = REPO_BASE + "releases/latest";

    /** Hosts a download may be served from (GitHub releases redirect to the second one). */
    static boolean trustedHost(String host) {
        return host != null && (host.equals("github.com") || host.endsWith(".githubusercontent.com"));
    }
}
