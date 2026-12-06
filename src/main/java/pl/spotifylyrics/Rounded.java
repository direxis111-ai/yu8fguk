package pl.spotifylyrics;

import net.minecraft.client.gui.DrawContext;

/** Zaokrąglone prostokąty rysowane linia po linii. */
public final class Rounded {
    private Rounded() {}

    public static void fill(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { c.fill(x, y, x + w, y + h, color); return; }
        for (int i = 0; i < h; i++) {
            int j = Math.min(i, h - 1 - i);
            int inset = 0;
            if (j < r) {
                double dy = r - j - 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(r * (double) r - dy * dy));
            }
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
        }
    }

    public static int alpha(int color, float mul) {
        int a = Math.max(0, Math.min(255, Math.round((color >>> 24) * mul)));
        return (a << 24) | (color & 0xFFFFFF);
    }
}
