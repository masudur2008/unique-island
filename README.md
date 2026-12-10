# 🏝️ Unique Island

**A capsule around the camera of any Android phone** — notifications with reply, music with synced lyrics,
timers, calls, download progress, payments, navigation, charging and system events.

[![Version 2.0.0](https://img.shields.io/badge/version-2.0.0-6C5CE7?style=for-the-badge&labelColor=1C1B22)](https://github.com/sxftsumo/unique-island/releases/latest)
![Signed release](https://img.shields.io/badge/release-signed-2ea44f?style=flat-square)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![No ads](https://img.shields.io/badge/ads-0-black?style=flat-square)

## Features

| Card | In the capsule | On tap |
|---|---|---|
| 🎵 **Music** | Artwork, sound wave, synced lyrics, seeking, ⏪ ⏸ ⏩, audio output | Full player with the Waves style |
| ⏱️ **Timer & stopwatch** | Remaining time ring, pause, alarm | Round dial to set a timer |
| 🔔 **Notifications** | App icon, title, quick reply right inside the capsule | Open the app or reply |
| 📞 **Calls** | Number, contact name, answer and decline | Back to the call |
| 💳 **Payments** | “Hold near reader”, then the paid amount | — |
| 🧭 **Navigation** | Distance to the next turn, street, arrival time | — |
| ⬇️ **Downloads** | Icon and progress ring | — |
| 🔦 **Flashlight · charging · weather** | Brightness slider, charge state, current weather | — |

Also: internet speed, screen recording, hotspot, Bluetooth/headset/USB/airplane events, and a second
activity that collapses into a floating bubble next to the island.

## Install

1. Download `UniqueIsland.apk` from [Releases](https://github.com/sxftsumo/unique-island/releases/latest).
2. Open it on the phone. Android may ask you to allow installing from this source — allow it.
3. **Allow restricted settings** when the system offers it (Settings → Apps → Unique Island → ⋮).
4. Turn on **Accessibility → Unique Island** so the capsule can be drawn, and **Notification access**
   so music, timers and downloads appear.
5. Grant the remaining permissions the setup wizard asks for.

> Play Protect may warn about any app installed outside Google Play that uses accessibility.
> That is expected — the source is here for you to check.

## Requirements

- Android 8.0 (API 26) or newer
- No root required. Optional **Shizuku** unlocks the face-only mode.

## Build from source

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease      # unsigned release APK
```

## How releases are made

The signing key is **never** stored in this repository.

1. Every push to `main` runs **Build unsigned release APK**: CI builds `assembleRelease`, zip-aligns it
   and puts `app-release-aligned.apk` on the `unsigned` branch.
2. The APK is signed outside GitHub with `apksigner` (key alias `uniqueisland`).
3. The signed `UniqueIsland.apk` is pushed to the `signed` branch together with `TAG` and `NOTES.md`,
   and **Publish signed release** turns it into a GitHub release.

Release certificate SHA-256:

```text
29978d6d43570e3547d4cd398d4ffb48721421da562177d65b8ed965603204f2
```

Every future update must be signed with this same key, otherwise Android refuses to install it over
the old version. See [docs/SIGNING.md](docs/SIGNING.md) for how to back the key up.

## Project layout

```
app/src/main/java/com/masud/uniqueisland/
├── island/     capsule UI: overlay, compact and expanded states, animations
├── service/    accessibility service, media, calls, notifications, clock screens
├── ui/         app screens, setup wizard, shared components
├── data/       settings, repositories, feature discovery
├── core/       system helpers, language, geometry
├── face/       camera-area face mode (Shizuku)
├── lyrics/     synced lyrics providers (LRCLIB, lrc.red, KuGou, NetEase), offline cache, share card
└── update/     in-app update checker
```

## Community

News, help and builds: **https://t.me/aether_family**

## Credits

- App screens styled after **Aether Island** by masudur0411 (<https://github.com/masudur0411/AetherIsland>),
  based on **Smart Island** by Animesh Gupta — GPL-3.0. Offline lyrics, the lyrics share card and the TTML
  lyrics parser (2.2.0) are ported from Aether Island too. See [NOTICE.md](NOTICE.md)
- Lyrics from **LRCLIB**, **BiniLyrics (lrc.red)**, **KuGou** and **NetEase** — order and on/off in Settings → Lyrics
- Fonts **Inter** and **Inter Display** — SIL OFL 1.1
- Icons **Ionicons** — MIT
- **Shizuku** API — for the optional face-only mode
- Idea and behaviour inspired by the PC version
  [Dynamic Island for Windows](https://github.com/mihailkotovski/DynamicIsland)

## License

Unique Island is free software: you can redistribute it and/or modify it under the terms of the
**GNU General Public License v3.0** — see [LICENSE](LICENSE).

Since 2.1.0 the app's screens use code adapted from Aether Island (masudur0411), which is based on
Smart Island by Animesh Gupta, both under the GPL v3. Credits and the bundled fonts' licences (SIL OFL 1.1)
are listed in [NOTICE.md](NOTICE.md) and [THIRD_PARTY_FONTS.md](THIRD_PARTY_FONTS.md).
