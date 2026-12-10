# Changelog

## [2.2.0]

New lyrics sources, and lyrics features ported from **Aether Island** (GPL-3.0).

- **KuGou** lyrics source — synced LRC, strong for Hindi / Bollywood and Asian music.
- **BiniLyrics (lrc.red)** lyrics source — Apple Music timings (word-synced where available), shown line by line;
  long instrumental pauses now show "• • •".
- **Settings → Lyrics → Sources**: choose the lookup order (LRCLIB, BiniLyrics, KuGou, NetEase by default) and switch
  each source on or off. Each new source has a short timeout, and the next one is tried when a source fails.
- **Offline lyrics** — lyrics that loaded once are saved on the phone and show again without internet; can be
  switched off, and "Clear saved lyrics" removes them. *Ported from AetherIsland (GPL-3.0).*
- **Lyrics share card** — "Share" under the lyrics line makes a picture of the current lines and opens the share
  sheet. *Ported from AetherIsland (GPL-3.0).*
- TTML lyrics parser *ported from AetherIsland (GPL-3.0)*; KuGou credit trimming follows AetherIsland's approach.

Credits: Aether Island by masudur0411 (<https://github.com/masudur0411/AetherIsland>), based on Smart Island by
Animesh Gupta — GPL-3.0. See NOTICE.md.

## [2.1.1]

- In-app updates and all project links now use the new GitHub account **sxftsumo/unique-island**
  (the old masudur2008 links still redirect). Install 2.1.1 once by hand; later updates arrive in the app.

## [2.1.0]

New look for the app, after **Aether Island**.

- Settings, home and setup screens restyled with Aether Island's theme: an accent-built Material 3 palette,
  liquid glass panels with a lit rim over a soft colour backdrop, solid colour icon tiles, upper-case category
  labels, segmented selectors and a Material 3 bottom navigation bar.
- New studio header on every tab: app icon, name and a status pill (Active / Ready / Setup needed) that opens
  Permissions.
- Home: the island switch is now a master power card that lists missing permissions as chips.
- New **Appearance → App theme**: Light / Dark / System, liquid glass on or off, Material You colours and an
  accent colour (swatches or a custom hue). It changes only the app's screens; the island looks as before.
- Titles use Inter Display.
- The island, its services and every setting work exactly as in 2.0.0.
- License: Unique Island is now GPL-3.0 (Aether-derived code). See NOTICE.md.

## [2.0.0]

First release of **Unique Island**.

- New identity: application ID `com.masud.uniqueisland`, new app name and icon label.
- English-only interface: the old multi-language tables and the language picker were removed.
- Community screen now links to the new Telegram chat.
- In-app updates point at this repository.
- Rebuilt from source with a fresh signing key.

### Upgrading

This is a new application ID, so Android installs it next to any older version. Uninstall the old app
first — otherwise two islands will draw at the same time — then grant Accessibility and notification
access again.
