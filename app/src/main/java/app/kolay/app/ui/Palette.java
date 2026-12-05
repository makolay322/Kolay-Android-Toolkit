package app.kolay.app.ui;

import android.content.Context;

/**
 * Color tokens. Every screen reads colors from here; nothing hard-codes a hex value.
 * The neutrals and the accent come from the theme picked in Ayarlar ({@link Theme}: Takımyıldız, Sıcak gece, Kağıt atlas).
 * {@link #tone}/{@link #softBg}/{@link #softFg} give a small fixed set of category hues (blue, violet, green, amber…) so
 * rows of icon tiles are lively but stable; the accent ({@link #primary}) is the theme's.
 */
public final class Palette {
    public final boolean dark;
    /** Kağıt atlas sets headings in the system serif (ui-kit --font-head: Georgia) instead of Sora. */
    public final boolean serifHeads;
    public final int bg, surface, surface2, ink, muted, line, primary, onPrimary, primarySoft, onPrimarySoft, danger,
        ok, okSoft, warn, warnSoft, dangerSoft, track, thumb, scrim, ripple;
    /** Home hero gradient (accent → its tertiary partner) and the text on it. */
    public final int heroA, heroMid, heroB, onHero;
    /** Inverse surface (snackbars) and its text. */
    public final int inverse, onInverse;
    /** Tint of the soft shadows under raised surfaces (light theme). */
    public final int shadow;
    /** Video player: the page behind the picture and the controls/text drawn over it (the same in both themes). */
    public final int video, onVideo;
    /** Named category tones: the home groups and the file types use these so the same thing always has the same color. */
    public final Tone blue, violet, green, amber, rose, sky, teal, red;
    private final Tone[] cycle;
    private final int[] softBg, softFg;

    private Palette(String theme) {
        this.dark = Theme.dark(theme);
        this.serifHeads = Theme.ATLAS.equals(theme);
        // Semantic colors stay fixed: red/green/amber must keep their meaning whatever the theme is.
        if (dark) {
            danger = 0xFFFF8A80; ok = 0xFF6EE79A; okSoft = 0xFF173B25; warn = 0xFFFFC857; warnSoft = 0xFF3F3012; dangerSoft = 0xFF4A1F1C;
        } else {
            danger = 0xFFB3261E; ok = 0xFF1B7F3B; okSoft = 0xFFDDF3E4; warn = 0xFF9A5B00; warnSoft = 0xFFFFEBC8; dangerSoft = 0xFFFADAD7;
        }
        scrim = 0x99000000;
        // Values from ui-kit tema/tema.css; its translucent lines/soft fills are flattened onto the surface here.
        switch (theme) {
            case Theme.SICAK:   // warm dark + Claude orange
                bg = 0xFF191512; surface = 0xFF221D19; surface2 = 0xFF2B2520; ink = 0xFFF3EDE7; muted = 0xFFC2B7AB;
                line = mix(surface, 0xFFF0E1D2, 0.12f); primary = 0xFFD97757; onPrimary = 0xFF1D0F08;
                primarySoft = 0xFF4A2A1D; onPrimarySoft = 0xFFF0B49C; track = 0xFF4A4038; thumb = 0xFFF3EDE7;
                heroA = 0xFF7A3418; heroMid = 0xFFA84A28; heroB = 0xFF4B2F8A;   // white text on the hero: every stop >= 4.5:1
                break;
            case Theme.ATLAS:   // light cream paper, ink text, rust accent
                bg = 0xFFF6F1E8; surface = 0xFFFFFDF8; surface2 = 0xFFEFE8DC; ink = 0xFF2A2119; muted = 0xFF5A4F46;
                line = mix(surface, 0xFF3C2819, 0.14f); primary = 0xFFA8481F; onPrimary = 0xFFFFFFFF;
                primarySoft = mix(surface, 0xFFB9532F, 0.14f); onPrimarySoft = 0xFF8F3B1C; track = 0xFFD9CFC5; thumb = 0xFFFFFFFF;
                heroA = 0xFFA8481F; heroMid = 0xFFB5532C; heroB = 0xFF7F55D6;
                break;
            default:            // Takımyıldız: purple night
                bg = 0xFF100E1A; surface = 0xFF1C1930; surface2 = 0xFF28233F; ink = 0xFFECE9FF; muted = 0xFFB7B1D9;
                line = mix(surface, 0xFFC8BEFF, 0.14f); primary = 0xFFB6A4FF; onPrimary = 0xFF17132B;
                primarySoft = mix(surface, 0xFFB6A4FF, 0.22f); onPrimarySoft = 0xFFDDD5FF; track = mix(surface2, 0xFFECE9FF, 0.15f); thumb = 0xFFECE9FF;
                heroA = 0xFF2B2470; heroMid = 0xFF4A3AB0; heroB = 0xFF6A4FD0;
                break;
        }
        ripple = dark ? 0x22FFFFFF : (primary & 0x00FFFFFF) | 0x1E000000;
        inverse = dark ? ink : mix(ink, 0xFF000000, 0.1f);
        onInverse = dark ? bg : surface;
        shadow = dark ? 0xFF000000 : mix(primary, 0xFF0B1220, 0.7f);
        onHero = 0xFFFFFFFF;
        video = 0xFF000000; onVideo = 0xFFFFFFFF;
        // Gradient ends are the same in both themes (white icons sit on them); only the soft tile tones change.
        blue   = new Tone(dark, 0xFF5B7CFA, 0xFF7C5CF6, 0xFFE4E9FF, 0xFF3446C2, 0xFF242C52, 0xFFBAC6FF);
        violet = new Tone(dark, 0xFFA855F7, 0xFFE0569E, 0xFFF3E5FF, 0xFF8028BF, 0xFF35214D, 0xFFE3BCFF);
        green  = new Tone(dark, 0xFF12B886, 0xFF0D9AA6, 0xFFDBF4EA, 0xFF0A7350, 0xFF12362C, 0xFF8EE2C3);
        amber  = new Tone(dark, 0xFFF7A21B, 0xFFF46B55, 0xFFFFEFD6, 0xFF9A5200, 0xFF3E2D14, 0xFFFFD08C);
        rose   = new Tone(dark, 0xFFF4517A, 0xFFFF8A65, 0xFFFFE3E9, 0xFFBE1E48, 0xFF46202B, 0xFFFFB5C3);
        sky    = new Tone(dark, 0xFF22A7F0, 0xFF4F7DF7, 0xFFDCF0FC, 0xFF0A6A9E, 0xFF13324A, 0xFF9FD7F8);
        teal   = new Tone(dark, 0xFF14B8A6, 0xFF22A2E0, 0xFFD7F5F1, 0xFF0B6E63, 0xFF0F3735, 0xFF8BE6DA);
        red    = new Tone(dark, 0xFFEF4B4B, 0xFFF6803A, 0xFFFFE2DE, 0xFFB42318, 0xFF48201D, 0xFFFFB4AB);
        cycle = new Tone[]{blue, violet, green, amber, rose, sky, teal};
        softBg = new int[cycle.length]; softFg = new int[cycle.length];
        for (int i = 0; i < cycle.length; i++) { softBg[i] = cycle[i].soft; softFg[i] = cycle[i].onSoft; }
    }

    /** One hue in two forms: a vivid gradient ({@link #a} → {@link #b}, white content) and a soft tile ({@link #soft} + {@link #onSoft}). */
    public static final class Tone {
        public final int a, b, soft, onSoft;
        Tone(boolean dark, int a, int b, int softL, int onSoftL, int softD, int onSoftD) {
            // In the dark theme the gradient is a little deeper so it does not glare against the near-black page.
            this.a = dark ? mix(a, 0xFF000000, 0.12f) : a; this.b = dark ? mix(b, 0xFF000000, 0.12f) : b;
            soft = dark ? softD : softL; onSoft = dark ? onSoftD : onSoftL;
        }
    }

    /** The i-th tone of the cycle (neighbouring indexes differ in hue). */
    public Tone tone(int i) { return cycle[Math.floorMod(i, cycle.length)]; }

    /** Background of the i-th tonal tile (icon boxes in lists); cycles through close variants of the accent. */
    public int softBg(int i) { return softBg[Math.floorMod(i, softBg.length)]; }
    /** Icon/text color matching {@link #softBg(int)}. */
    public int softFg(int i) { return softFg[Math.floorMod(i, softFg.length)]; }

    /** The palette of the theme chosen in Ayarlar ({@link Theme}). */
    public static Palette of(Context c) { return new Palette(Theme.get(c)); }

    /** The palette of a given theme id (Ayarlar draws a small preview of each). */
    public static Palette forTheme(String id) { return new Palette(Theme.norm(id)); }

    /** Linear blend of two opaque colors, t = 0 → a, 1 → b. */
    public static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
