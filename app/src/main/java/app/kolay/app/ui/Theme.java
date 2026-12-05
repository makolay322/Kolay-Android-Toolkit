package app.kolay.app.ui;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The app theme the user picked in Ayarlar (ui-kit tema/tema.css, the same three as the portal): "Sıcak gece" (warm dark +
 * orange), "Kağıt atlas" (light paper) and "Takımyıldız" (purple night, the default). Stored in prefs {@code ui}/{@code tema};
 * {@code MainActivity} forces the matching day/night configuration so platform widgets follow it, {@link Palette} reads the colors.
 */
public final class Theme {
    private Theme() {}

    public static final String SICAK = "sicak", ATLAS = "atlas", TAKIM = "takimyildiz";
    public static final String[] IDS = {TAKIM, SICAK, ATLAS};
    public static final String[] LABELS = {"Takımyıldız", "Sıcak gece", "Kağıt atlas"};

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("ui", Context.MODE_PRIVATE); }

    /** The stored theme; anything unknown (or nothing stored) is the default, Takımyıldız. */
    public static String get(Context c) { return norm(prefs(c).getString("tema", null)); }

    public static void set(Context c, String id) { prefs(c).edit().putString("tema", norm(id)).apply(); }

    static String norm(String raw) { return SICAK.equals(raw) ? SICAK : ATLAS.equals(raw) ? ATLAS : TAKIM; }

    /** Only Kağıt atlas is light. */
    public static boolean dark(String id) { return !ATLAS.equals(id); }

    public static boolean isDark(Context c) { return dark(get(c)); }
}
