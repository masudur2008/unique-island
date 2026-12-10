# Notice

Unique Island is free software, licensed under the GNU General Public License v3.0 (see [LICENSE](LICENSE)).

## Third-party code

Since version 2.1.0 the app's own screens (home, settings, setup wizard and their shared components) use the
look and theme of **Aether Island** by masudur0411 (<https://github.com/masudur0411/AetherIsland>), which is
based on **Smart Island** by Animesh Gupta (<https://github.com/agupta07505>), licensed under the GNU GPL v3.

Code ported or adapted from Aether Island / Smart Island, with the original notices kept in each file:

- `app/src/main/java/com/masud/uniqueisland/ui/glass/LiquidGlass.kt` — the liquid glass backdrop and glass rim
  (ported; package renamed).
- `app/src/main/java/com/masud/uniqueisland/ui/Theme.kt` — the accent-seeded Material 3 colour scheme and its
  glass variant (adapted to Unique Island's palette).
- `app/src/main/java/com/masud/uniqueisland/ui/screens/AppThemeScreen.kt` — the app theme options: liquid glass,
  Material You, accent swatches and custom hue (adapted).
- `app/src/main/java/com/masud/uniqueisland/ui/Components.kt`, `ui/MainActivity.kt`, `ui/screens/HomeScreen.kt` —
  the studio header and status pill, card, icon tile, category label, segmented selector, master power card and
  bottom navigation patterns (re-implemented after Aether's `SmartIslandHomeScreen`, `CollapsibleCard`,
  `ClickableRowItem` and `GlassComponents`).

Since version 2.2.0, ported from Aether Island (GPL-3.0), with the original notices kept in each file:

- `app/src/main/java/com/masud/uniqueisland/lyrics/LyricsDiskCache.kt` — offline lyrics (Aether Island v1.2
  `util/LyricsDiskCache.kt`; package renamed, adapted to Unique Island's lyric model).
- `app/src/main/java/com/masud/uniqueisland/lyrics/LyricsShare.kt` — the lyrics share card (Aether Island v1.2
  `util/LyricsShare.kt`; package renamed, Unique Island's FileProvider and footer, track accent colour).
- `app/src/main/java/com/masud/uniqueisland/lyrics/TtmlLyrics.kt` — the Apple-Music TTML parser used for
  BiniLyrics / lrc.red (from Aether Island's `util/Lyrics.kt`, itself ported from MH Music; output adapted to
  Unique Island's line model).
- The KuGou lookup in `lyrics/LyricsRepo.kt` follows the approach of Aether Island's `util/Lyrics.kt` (song search →
  lyrics candidates → base64 LRC download, songwriter-credit trimming), re-written for Unique Island.

The island overlay engine and its services are Unique Island's own code and were not taken from Aether Island.

## Lyrics services

Lyrics are fetched at run time from LRCLIB (lrclib.net), BiniLyrics (lrc.red), KuGou (kugou.com) and NetEase
(music.163.com). No lyrics are bundled with the app; each source can be switched off in Settings → Lyrics.

## Fonts

Bundled under the SIL Open Font License 1.1 (full text in [docs/licenses/Inter-OFL.txt](docs/licenses/Inter-OFL.txt)):

- **Inter** — Copyright 2016 The Inter Project Authors (`res/font/inter_*.ttf`).
- **Inter Display** — Copyright 2016-2024 The Inter Project Authors (`res/font/inter_display_*.otf`, taken
  from Aether Island's bundled fonts).

See [THIRD_PARTY_FONTS.md](THIRD_PARTY_FONTS.md).

## Other

- Icons **Ionicons** — MIT.
- **Shizuku** API — Apache License 2.0, for the optional face-only mode.
