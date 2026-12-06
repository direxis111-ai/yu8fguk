package pl.spotifylyrics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;

public final class Hud {
    private Hud() {}

    private static final String[] DEMO = {"♪", "To jest podgląd tekstu", "Aktywna linia", "Kolejna linia wygląda tak", "A to następna"};
    private static long lastSample;
    private static int idx = -1;
    private static float progress;

    /** Indeks aktualnej linii, odświeżany co Config.refreshMs. */
    public static int currentIdx() { sample(); return idx; }

    private static void sample() {
        long now = System.currentTimeMillis();
        if (now - lastSample < Math.max(1, Config.I.refreshMs)) return;
        lastSample = now;
        idx = Lyrics.index(SpotifyService.positionMs());
        Lrc l = Lyrics.lrc;
        progress = 0;
        if (l != null && l.size() > 0) {
            long end = l.t[l.size() - 1] + 4000;
            progress = Math.min(1f, Math.max(0f, (SpotifyService.positionMs() + Config.I.syncOffsetMs) / (float) end));
        }
    }

    public static void render(DrawContext c, boolean preview) {
        Config cf = Config.I;
        if (!cf.enabled && !preview) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!preview && mc.options.hudHidden) return;
        boolean demo = !SpotifyService.hasTrack;
        if (demo && !preview) return;
        sample();

        String title = demo ? "Przykładowy utwór" : Lyrics.shownTitle;
        String artist = demo ? "Wykonawca" : Lyrics.shownArtist;
        Lrc l = Lyrics.lrc;
        int n = Math.max(1, cf.lines) | 1, mid = n / 2;
        int count = demo ? DEMO.length : (l == null ? 0 : l.size());
        int cur = demo ? 2 : idx;
        float prog = demo ? 0.4f : progress;

        float s = cf.scalePct / 100f;
        int W = cf.width, lineH = 12, pad = 8, head = cf.showCover ? 36 : 24;
        int H = pad + head + (cf.showProgress ? 9 : 4) + n * lineH + pad;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        int x = Math.max(0, (int) ((sw / s - W) * cf.xPct / 100f));
        int y = Math.max(0, (int) ((sh / s - H) * cf.yPct / 100f));

        c.getMatrices().push();
        c.getMatrices().scale(s, s, 1f);
        if (cf.showBackground) Rounded.fill(c, x, y, W, H, cf.radius, cf.bgColor);

        int tx = x + pad;
        if (cf.showCover) {
            int cs = 36;
            if (Cover.id != null && !demo) {
                c.drawTexture(RenderLayer::getGuiTextured, Cover.id, x + pad, y + pad, 0f, 0f, cs, cs, Cover.SIZE, Cover.SIZE, Cover.SIZE, Cover.SIZE);
            } else {
                Rounded.fill(c, x + pad, y + pad, cs, cs, Math.max(3, cf.radius / 2 + 1), cf.coverBgColor);
            }
            tx = x + pad + cs + 8;
        }
        int tw = x + W - pad - tx;
        Ui.draw(c, Ui.fit(title, tw), tx, y + pad + (cf.showCover ? 6 : 0), cf.titleColor);
        Ui.draw(c, Ui.fit(artist, tw), tx, y + pad + (cf.showCover ? 18 : 12), cf.textColor);

        int ly = y + pad + head + 4;
        if (cf.showProgress) {
            Rounded.fill(c, x + pad, ly, W - pad * 2, 3, 1, Rounded.alpha(cf.textColor, 0.3f));
            Rounded.fill(c, x + pad, ly, Math.max(0, Math.round((W - pad * 2) * prog)), 3, 1, cf.accentColor);
            ly += 5;
        }
        if (count == 0) {
            String st = Lyrics.status;
            if (!st.isEmpty()) Ui.center(c, Ui.fit(st, W - pad * 2), x + W / 2, ly + mid * lineH, cf.textColor);
        } else {
            for (int i = 0; i < n; i++) {
                int li = cur + i - mid;
                if (li < 0 || li >= count) continue;
                String line = demo ? DEMO[li] : l.s[li];
                int col = i == mid ? cf.activeColor : Rounded.alpha(cf.textColor, Math.max(0.25f, 1f - 0.22f * Math.abs(i - mid)));
                Ui.center(c, Ui.fit(line, W - pad * 2), x + W / 2, ly + i * lineH, col);
            }
        }
        c.getMatrices().pop();
    }
}
