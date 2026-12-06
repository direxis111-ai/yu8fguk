# Spotify Lyrics HUD 1.1.0 (Fabric 1.21.4) - kod źródłowy

## Budowanie (potrzebny JDK 21 + internet)
1. Zainstaluj Gradle 8.11 (albo otwórz folder w IntelliJ IDEA - sam wszystko pobierze).
2. W tym folderze: `gradle build`  (opcjonalnie najpierw `gradle wrapper`)
3. Gotowy mod: `build/libs/spotify-lyrics-hud-1.1.0.jar` -> do folderu `mods` (+ Fabric API).

## Użycie
- Klawisz **K** = ustawienia (okno na środku ekranu, podgląd HUD na żywo).
- Zakładki: Ogólne (odświeżanie w ms - przyciski -/+ albo ↻ = 10/25/50/100/250/500, korekta synchronizacji),
  Wygląd (motyw, pozycja, szerokość, skala, zaokrąglenie, tło), Kolory (R/G/B/przezroczystość dla każdego koloru),
  Świat (napisy krążące dookoła gracza w grze).
- Okładka przy piosence zawsze; gdy jej brak - pusty zaokrąglony kwadracik.
- Czcionka: zwykła (Liberation Sans), zaokrąglone elementy zamiast stylu Minecrafta.
- Tekst weryfikowany: tytuł/wykonawca/długość z iTunes Search, tekst z LRCLIB wybierany tylko przy zgodności
  tytułu, wykonawcy i długości (próg punktowy). Gdy brak pewnego dopasowania, pokazuje komunikat zamiast złego tekstu.
- Odczyt utworu: Windows = tytuł okna Spotify, Linux = playerctl, macOS = osascript.
