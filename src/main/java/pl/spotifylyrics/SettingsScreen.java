package pl.spotifylyrics;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.*;
import java.util.function.*;

/** Wyśrodkowane, zaokrąglone okno ustawień (klawisz K). */
public class SettingsScreen extends Screen {
    private static final int PW = 380, PH = 262;
    private static final String[] TABS = {"Ogólne", "Wygląd", "Kolory", "Świat"};
    private static final int BG = 0xF0161616, CARD = 0xFF262626, ACC = 0xFF1ED760;

    private int tab = 0, px, py;
    private final List<List<Row>> pages = new ArrayList<>();
    private ColorRow dragRow; private int dragCh = -1;

    public SettingsScreen() { super(Text.literal("Spotify Lyrics")); build(); }

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { Config.save(); }

    // ---------- wiersze ----------
    abstract static class Row {
        int x, y, w, h = 22;
        String label;
        abstract void draw(DrawContext c);
        boolean click(double mx, double my) { return false; }
        void drag(double mx) {}
        boolean in(double mx, double my, int rx, int ry, int rw, int rh) { return mx >= rx && mx < rx + rw && my >= ry && my < ry + rh; }
        void base(DrawContext c) { Rounded.fill(c, x, y, w, h, 5, CARD); Ui.draw(c, label, x + 8, y + (h - 8) / 2, 0xFFFFFFFF); }
    }

    static class Toggle extends Row {
        final BooleanSupplier g; final Consumer<Boolean> s;
        Toggle(String l, BooleanSupplier g, Consumer<Boolean> s) { label = l; this.g = g; this.s = s; }
        void draw(DrawContext c) {
            base(c); boolean on = g.getAsBoolean();
            int bx = x + w - 38, by = y + 4;
            Rounded.fill(c, bx, by, 30, 14, 7, on ? ACC : 0xFF555555);
            Rounded.fill(c, on ? bx + 17 : bx + 2, by + 2, 11, 10, 5, 0xFFFFFFFF);
        }
        boolean click(double mx, double my) { if (in(mx, my, x + w - 40, y, 40, h)) { s.accept(!g.getAsBoolean()); return true; } return false; }
    }

    static class Step extends Row {
        final int min, max, step; final IntSupplier g; final IntConsumer s; final String unit; final int[] presets;
        Step(String l, int min, int max, int step, String unit, int[] presets, IntSupplier g, IntConsumer s) {
            label = l; this.min = min; this.max = max; this.step = step; this.unit = unit; this.presets = presets; this.g = g; this.s = s;
        }
        void draw(DrawContext c) {
            base(c);
            int r = x + w - 8;
            if (presets != null) { r -= 22; Rounded.fill(c, r + 2, y + 4, 20, 14, 4, 0xFF3A3A3A); Ui.center(c, "↻", r + 12, y + 7, 0xFFFFFFFF); r -= 4; }
            r -= 16; Rounded.fill(c, r, y + 4, 16, 14, 4, 0xFF3A3A3A); Ui.center(c, "+", r + 8, y + 7, 0xFFFFFFFF);
            String v = g.getAsInt() + unit;
            r -= 58; Ui.center(c, v, r + 29, y + 7, ACC);
            r -= 16; Rounded.fill(c, r, y + 4, 16, 14, 4, 0xFF3A3A3A); Ui.center(c, "-", r + 8, y + 7, 0xFFFFFFFF);
        }
        boolean click(double mx, double my) {
            int r = x + w - 8, mult = net.minecraft.client.gui.screen.Screen.hasShiftDown() ? 5 : 1;
            if (presets != null) {
                r -= 22;
                if (in(mx, my, r + 2, y + 4, 20, 14)) { int cur = g.getAsInt(), nx = presets[0]; for (int p : presets) if (p > cur) { nx = p; break; } s.accept(nx); return true; }
                r -= 4;
            }
            r -= 16; if (in(mx, my, r, y + 4, 16, 14)) { s.accept(Math.min(max, g.getAsInt() + step * mult)); return true; }
            r -= 58; r -= 16; if (in(mx, my, r, y + 4, 16, 14)) { s.accept(Math.max(min, g.getAsInt() - step * mult)); return true; }
            return false;
        }
    }

    static class Choice extends Row {
        final String[] opts; final IntSupplier g; final IntConsumer s;
        Choice(String l, String[] o, IntSupplier g, IntConsumer s) { label = l; opts = o; this.g = g; this.s = s; }
        void draw(DrawContext c) {
            base(c); Rounded.fill(c, x + w - 118, y + 4, 110, 14, 4, 0xFF3A3A3A);
            Ui.center(c, "‹  " + opts[g.getAsInt() % opts.length] + "  ›", x + w - 63, y + 7, ACC);
        }
        boolean click(double mx, double my) { if (in(mx, my, x + w - 118, y, 118, h)) { s.accept(g.getAsInt() + 1); return true; } return false; }
    }

    static class ColorRow extends Row {
        final IntSupplier g; final IntConsumer s;
        static final int[] SHIFT = {16, 8, 0, 24}; static final int[] TINT = {0xFFFF5555, 0xFF55FF55, 0xFF5599FF, 0xFFDDDDDD};
        ColorRow(String l, IntSupplier g, IntConsumer s) { label = l; this.g = g; this.s = s; }
        int sx(int i) { return x + w - 24 - 4 * 50 + i * 50; }
        void draw(DrawContext c) {
            base(c); int col = g.getAsInt();
            for (int i = 0; i < 4; i++) {
                int v = (col >>> SHIFT[i]) & 255, bx = sx(i);
                Rounded.fill(c, bx, y + 8, 44, 6, 3, 0xFF444444);
                Rounded.fill(c, bx, y + 8, Math.max(4, v * 44 / 255), 6, 3, TINT[i]);
            }
            Rounded.fill(c, x + w - 20, y + 4, 14, 14, 4, 0xFF888888);
            Rounded.fill(c, x + w - 19, y + 5, 12, 12, 3, (col & 0xFFFFFF) | 0xFF000000);
        }
        int channelAt(double mx, double my) { for (int i = 0; i < 4; i++) if (in(mx, my, sx(i) - 2, y, 48, h)) return i; return -1; }
        void setFrom(int ch, double mx) {
            int v = (int) Math.round(Math.max(0, Math.min(1, (mx - sx(ch)) / 44.0)) * 255);
            s.accept((g.getAsInt() & ~(255 << SHIFT[ch])) | (v << SHIFT[ch]));
        }
    }

    private void build() {
        Config c = Config.I;
        pages.add(List.of(
            new Toggle("Mod włączony", () -> c.enabled, v -> c.enabled = v),
            new Toggle("Okładka utworu", () -> c.showCover, v -> c.showCover = v),
            new Toggle("Pasek postępu", () -> c.showProgress, v -> c.showProgress = v),
            new Step("Odświeżanie tekstu", 10, 1000, 10, " ms", new int[]{10, 25, 50, 100, 250, 500}, () -> c.refreshMs, v -> c.refreshMs = v),
            new Step("Korekta synchronizacji", -3000, 3000, 50, " ms", null, () -> c.syncOffsetMs, v -> c.syncOffsetMs = v),
            new Step("Linie tekstu w HUD", 1, 9, 2, "", null, () -> c.lines, v -> c.lines = v)));
        pages.add(List.of(
            new Choice("Motyw kolorów", Config.THEME_NAMES, () -> c.theme, v -> c.applyTheme(v)),
            new Toggle("Tło okienka", () -> c.showBackground, v -> c.showBackground = v),
            new Step("Pozycja X", 0, 100, 5, " %", null, () -> c.xPct, v -> c.xPct = v),
            new Step("Pozycja Y", 0, 100, 5, " %", null, () -> c.yPct, v -> c.yPct = v),
            new Step("Szerokość", 160, 400, 10, " px", null, () -> c.width, v -> c.width = v),
            new Step("Skala", 50, 200, 10, " %", null, () -> c.scalePct, v -> c.scalePct = v),
            new Step("Zaokrąglenie", 0, 16, 1, " px", null, () -> c.radius, v -> c.radius = v)));
        pages.add(List.of(
            new ColorRow("Tekst (nieaktywny)", () -> c.textColor, v -> c.textColor = v),
            new ColorRow("Aktywna linia", () -> c.activeColor, v -> c.activeColor = v),
            new ColorRow("Tytuł utworu", () -> c.titleColor, v -> c.titleColor = v),
            new ColorRow("Tło okienka", () -> c.bgColor, v -> c.bgColor = v),
            new ColorRow("Pasek / akcent", () -> c.accentColor, v -> c.accentColor = v),
            new ColorRow("Tło okładki (brak)", () -> c.coverBgColor, v -> c.coverBgColor = v)));
        pages.add(List.of(
            new Toggle("Napisy dookoła gracza", () -> c.world, v -> c.world = v),
            new Step("Odległość od gracza", 2, 12, 1, " bl.", null, () -> c.worldRadius, v -> c.worldRadius = v),
            new Step("Wysokość (×0,1 bloku)", -20, 30, 1, "", null, () -> c.worldHeight, v -> c.worldHeight = v),
            new Step("Rozmiar napisów", 50, 300, 10, " %", null, () -> c.worldScalePct, v -> c.worldScalePct = v),
            new Step("Liczba napisów", 2, 8, 1, "", null, () -> c.worldLines, v -> c.worldLines = v),
            new Step("Obrót", 0, 90, 5, " °/s", null, () -> c.worldSpin, v -> c.worldSpin = v)));
    }

    private void layout() {
        px = (width - PW) / 2; py = (height - PH) / 2;
        int yy = py + 40;
        for (Row r : pages.get(tab)) { r.x = px + 12; r.w = PW - 24; r.y = yy; yy += r.h + 3; }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        layout();
        c.fill(0, 0, width, height, 0x88000000);
        Rounded.fill(c, px, py, PW, PH, 12, BG);
        for (int i = 0; i < TABS.length; i++) {
            int tx = px + 12 + i * 90;
            Rounded.fill(c, tx, py + 12, 84, 18, 9, i == tab ? ACC : CARD);
            Ui.center(c, TABS[i], tx + 42, py + 17, i == tab ? 0xFF000000 : 0xFFFFFFFF);
        }
        for (Row r : pages.get(tab)) r.draw(c);
        Rounded.fill(c, px + PW - 92, py + PH - 30, 80, 20, 10, ACC);
        Ui.center(c, "Gotowe", px + PW - 52, py + PH - 24, 0xFF000000);
        Rounded.fill(c, px + 12, py + PH - 30, 110, 20, 10, CARD);
        Ui.center(c, "Przywróć domyślne", px + 67, py + PH - 24, 0xFFFFFFFF);
        Ui.draw(c, "Shift = szybsza zmiana  •  K = otwórz to okno", px + 132, py + PH - 24, 0xFF888888);
        Hud.render(c, true); // podgląd na żywo
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        layout();
        for (int i = 0; i < TABS.length; i++) if (mx >= px + 12 + i * 90 && mx < px + 96 + i * 90 && my >= py + 12 && my < py + 30) { tab = i; return true; }
        if (mx >= px + PW - 92 && mx < px + PW - 12 && my >= py + PH - 30 && my < py + PH - 10) { close(); return true; }
        if (mx >= px + 12 && mx < px + 122 && my >= py + PH - 30 && my < py + PH - 10) { Config.I = new Config(); pages.clear(); build(); return true; }
        for (Row r : pages.get(tab)) {
            if (r instanceof ColorRow cr) { int ch = cr.channelAt(mx, my); if (ch >= 0) { dragRow = cr; dragCh = ch; cr.setFrom(ch, mx); return true; } }
            else if (r.click(mx, my)) return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragRow != null) { dragRow.setFrom(dragCh, mx); return true; }
        return super.mouseDragged(mx, my, b, dx, dy);
    }
    @Override public boolean mouseReleased(double mx, double my, int b) { dragRow = null; dragCh = -1; return super.mouseReleased(mx, my, b); }
}
