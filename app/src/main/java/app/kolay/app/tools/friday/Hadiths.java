package app.kolay.app.tools.friday;

import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Hadiths for the Friday card, read once from {@code assets/hadiths.tsv}: one hadith per line, "text<TAB>source".
 *
 * The 250 entries are this project's own machine-assisted Turkish renderings from public-domain classical Arabic
 * collections (Sahih al-Bukhari, Sahih Muslim, and an-Nawawi's Forty Hadith), reviewed for standalone clarity.
 * Only self-contained ethical/advisory statements are included; source labels stay within 36 characters so they
 * fit on a single line in {@link FridayArt}.
 */
final class Hadiths {
    private Hadiths() {}

    private static List<String[]> all;

    static synchronized List<String[]> all(Context ctx) {
        if (all != null) return all;
        List<String[]> out = new ArrayList<>(300);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(ctx.getAssets().open("hadiths.tsv"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab > 0 && tab < line.length() - 1) out.add(new String[]{line.substring(0, tab), line.substring(tab + 1)});
            }
        } catch (Exception ignored) { }
        if (out.isEmpty()) out.add(new String[]{"Ameller niyetlere göredir.", "Buhârî, Bed'ü'l-Vahy 1"});
        return all = out;
    }
}
