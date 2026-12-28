<div align="center">

<img src="banner.png" alt="Meridian: a time-zone overlap planner for Android" width="1200">

<h1>Find the hour that works for everyone.</h1>

<p>
  <a href="https://github.com/mkprimestudio/meridian"><img src="https://img.shields.io/badge/source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source on GitHub"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-22C55E?style=for-the-badge" alt="License: MIT"></a>
  <a href="https://github.com/mkprimestudio/meridian/releases/latest"><img src="https://img.shields.io/badge/APK-v1%2E1%2E0%20%C2%B7%206%2E5%20MB-0F172A?style=for-the-badge&logo=android&logoColor=3DDC84" alt="Android APK, v1.1.0, 6.5 MB"></a>
</p>

</div>

Meridian draws a 24-hour grid across the cities in a call: green where a city is at work (9am to 5pm), amber for early or late, dark for the middle of the night.
Then it names the hours where everyone is awake, or, when there are none, the closest thing to it. It is one small Android app with no permissions at all.

![Meridian](docs/screenshot-1.png)

## Who it's for

- People who work with other countries and keep doing the "wait, what time is it there?" arithmetic in their head.
- Anyone about to book a call who does not want to wake someone at 3am.
- Anyone who wants the answer on the phone, offline, without handing a calendar or a contact list to a scheduling service.

## What it does

- **14 built-in cities** across the common business zones (Cairo, London, Berlin, Istanbul, Dubai, Mumbai, Singapore, Tokyo, Sydney, New York, Chicago, San Francisco, Sao Paulo, Lagos). Add up to six to one grid.
- **A 24-column grid**, one row per city, coloured by local hour, with the reference city's hours along the top.
- **A verdict:** "Everyone is at work 4pm-5pm (Cairo time)", or "No hour suits everyone. Closest: 9am-10am with 4 of 5 awake".
- **Real time-zone data:** offsets come from the phone's own tz database, so daylight saving is handled, including half-hour and 45-minute zones (Mumbai, Kathmandu) and DST switch days.

## Install

1. Download `meridian-1.1.0.apk` (6.5 MB) from [Releases](https://github.com/mkprimestudio/meridian/releases/latest).
2. Open it on the phone and allow installing from that source when Android asks.
3. Install, open, add your cities.

Requires Android 7.0 (API 24) or newer. No permissions at all, not even internet.

## Not in 1.1.0 (honestly)

- No custom date picker: the grid always shows **today**, in the first city's zone.
- No city search: the list is the 14 presets above.
- No calendar integration, no invite links, no saved teams.
- Working hours are fixed at 9am-5pm; no per-person preferences.

## Build it yourself

Requirements: JDK 17, Android SDK with `build-tools;34.0.0` and `platforms;android-34`.

```bash
git clone https://github.com/mkprimestudio/meridian.git
cd meridian
gradle assembleDebug   # Gradle 8.7 + JDK 17
```

Kotlin + Jetpack Compose (Material 3). The time-zone maths stayed plain Java, so it still runs on a desktop JVM.

### Tests

All the time-zone maths is plain Java (`app/src/main/java/app/meridian/Zones.java`), tested on a desktop JVM against the real tz database: summer and winter offsets, half-hour and 45-minute zones, the Cairo/London/New York window, the distant-cities fallback, and the hour labels.

```bash
gradle test
```

The screen is rendered with Robolectric, which draws the Compose tree with Android's graphics stack — both screenshots above are those renders.

## What was and was not tested

- **Tested:** 8 JVM tests on the time-zone maths, and Robolectric renders the grid with three and four cities (both screenshots above are those renders).
- **Checked statically:** manifest (`app.meridian`, versionCode 2, versionName 1.1.0, minSdk 24, targetSdk 34, no permissions) via `aapt2 dump badging`.
- **Not tested:** installation on a physical device, because the build machine has no emulator. Everything the app does is arithmetic plus drawing, so the risk is low, but the first launch is yours.

## Privacy

No permissions in the manifest, no `INTERNET`, no analytics, no network code. The UI uses Jetpack Compose, which ships inside the app; nothing calls out. Nothing is stored: the city list lives in memory for the session, and `android:allowBackup="false"`.

## License

MIT, see [`LICENSE`](LICENSE).
