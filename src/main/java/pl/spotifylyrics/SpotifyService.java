package pl.spotifylyrics;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

/** Odczyt aktualnego utworu: Windows = tytuł okna Spotify, Linux = playerctl, macOS = osascript. */
public final class SpotifyService {
    private SpotifyService() {}

    public static volatile String artist = "", title = "";
    public static volatile boolean playing, hasTrack;
    public static volatile int generation;
    private static volatile long baseMs, baseAt;

    public static long positionMs() { return playing ? baseMs + (System.currentTimeMillis() - baseAt) : baseMs; }

    public static void start() {
        ScheduledExecutorService ex = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r, "SpotifyLyrics-poll"); t.setDaemon(true); return t; });
        ex.scheduleWithFixedDelay(() -> { try { poll(); } catch (Throwable t) { /* ignoruj */ } }, 1, 1500, TimeUnit.MILLISECONDS);
    }

    private static void poll() throws Exception {
        String os = System.getProperty("os.name", "").toLowerCase();
        String a = null, t = null; long pos = -1; boolean play = true;
        if (os.contains("win")) {
            String w = run("powershell", "-NoProfile", "-Command",
                "[Console]::OutputEncoding=[Text.Encoding]::UTF8;(Get-Process Spotify -ErrorAction SilentlyContinue | Where-Object {$_.MainWindowTitle} | Select-Object -First 1).MainWindowTitle");
            w = w == null ? "" : w.trim();
            int i = w.indexOf(" - ");
            if (i > 0) { a = w.substring(0, i).trim(); t = w.substring(i + 3).trim(); }
            else if (!w.isEmpty()) play = false; // "Spotify Free/Premium" = pauza
            else play = false;
        } else if (os.contains("mac")) {
            String o = run("osascript", "-e", "tell application \"Spotify\" to (artist of current track) & \"|\" & (name of current track) & \"|\" & (player position * 1000 as integer) & \"|\" & (player state as string)");
            if (o != null && o.contains("|")) { String[] p = o.trim().split("\\|"); if (p.length >= 4) { a = p[0]; t = p[1]; pos = Long.parseLong(p[2].replaceAll("\\D", "")); play = p[3].contains("playing"); } }
        } else {
            String o = run("playerctl", "-p", "spotify", "metadata", "--format", "{{artist}}|{{title}}|{{position}}|{{status}}");
            if (o != null && o.contains("|")) { String[] p = o.trim().split("\\|"); if (p.length >= 4) { a = p[0]; t = p[1]; pos = Long.parseLong(p[2]) / 1000; play = p[3].equalsIgnoreCase("Playing"); } }
        }
        long now = System.currentTimeMillis();
        if (t != null && !t.isEmpty() && (!t.equals(title) || !a.equals(artist))) {
            artist = a; title = t; hasTrack = true;
            baseMs = Math.max(0, pos); baseAt = now; playing = play;
            int g = ++generation;
            Lyrics.load(a, t, g);
            return;
        }
        if (!hasTrack) return;
        if (pos >= 0 && Math.abs(positionMs() - pos) > 1500) { baseMs = pos; baseAt = now; }
        if (play != playing) { if (playing) { baseMs = positionMs(); } baseAt = now; playing = play; }
    }

    private static String run(String... cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            p.waitFor(5, TimeUnit.SECONDS);
            return out;
        } catch (Exception e) { return null; }
    }
}
