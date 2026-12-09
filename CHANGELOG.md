# Changelog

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
