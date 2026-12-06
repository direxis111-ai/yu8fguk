package pl.spotifylyrics;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public static Config I = new Config();

    public boolean enabled = true, showCover = true, showProgress = true, showBackground = true, world = false;
    public int refreshMs = 50, syncOffsetMs = 0, lines = 5;
    public int xPct = 50, yPct = 3, width = 260, scalePct = 100, radius = 8, theme = 0;
    public int worldRadius = 5, worldHeight = 5, worldScalePct = 100, worldLines = 4, worldSpin = 15;
    // kolory ARGB (alfa = przezroczystość)
    public int textColor = 0xB3FFFFFF, activeColor = 0xFF1ED760, titleColor = 0xFFFFFFFF,
               bgColor = 0xC0121212, accentColor = 0xFF1ED760, coverBgColor = 0xFF2A2A2A;

    public static final String[] THEME_NAMES = {"Spotify", "Ciemny", "Jasny", "Neon", "Przezroczysty"};
    // text, active, title, bg, accent, coverBg
    private static final int[][] THEMES = {
        {0xB3FFFFFF, 0xFF1ED760, 0xFFFFFFFF, 0xC0121212, 0xFF1ED760, 0xFF2A2A2A},
        {0xAAAAAAAA, 0xFFFFFFFF, 0xFFFFFFFF, 0xD0000000, 0xFFFFFFFF, 0xFF222222},
        {0xCC444444, 0xFF111111, 0xFF111111, 0xE0F2F2F2, 0xFF1ED760, 0xFFD0D0D0},
        {0xAA9BF6FF, 0xFFFF2EC8, 0xFF00F0FF, 0xB00B0221, 0xFFFF2EC8, 0xFF2A1250},
        {0xCCFFFFFF, 0xFFFFE066, 0xFFFFFFFF, 0x00000000, 0xFFFFE066, 0x55FFFFFF}};

    public void applyTheme(int i) {
        theme = ((i % THEMES.length) + THEMES.length) % THEMES.length;
        int[] t = THEMES[theme];
        textColor = t[0]; activeColor = t[1]; titleColor = t[2]; bgColor = t[3]; accentColor = t[4]; coverBgColor = t[5];
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("spotifylyrics.json"); }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config c = new Gson().fromJson(Files.readString(file()), Config.class);
                if (c != null) I = c;
            }
        } catch (Exception e) { System.err.println("[SpotifyLyrics] config: " + e); }
        save();
    }

    public static void save() {
        try { Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(I)); }
        catch (Exception e) { System.err.println("[SpotifyLyrics] config save: " + e); }
    }
}
