# Meridian

**Find the hour that works for everyone, before you send the invite.**

![Meridian](screenshot.png)

Meridian draws a 24-hour grid across the cities in a call: green where that city is at work (9am–5pm), amber for early or late, dark for the middle of the night. Then it tells you the hours where everyone is awake — or, when there are none, the closest thing to it.

## Who it is for

- You work with people in other countries and keep doing the "wait, what time is it there?" arithmetic in your head.
- You are about to book a call and want to avoid waking someone at 3am.
- You want the answer on the phone, offline, without handing your calendar or your contacts to a scheduling service.

## Install

1. Download `meridian-1.0.0.apk` from the [Releases page](../../releases).
2. Open it on the phone and allow installing from that source when Android asks.
3. Install, open, add your cities.

Requires Android 7.0 (API 24) or newer. **No permissions at all** — not even internet.

## What it does

- **14 built-in cities** across the common business zones (Cairo, London, Berlin, Istanbul, Dubai, Mumbai, Singapore, Tokyo, Sydney, New York, Chicago, San Francisco, São Paulo, Lagos). Add up to six to one grid.
- **A 24-column grid**, one row per city, coloured by local hour, with the reference city's hours along the top.
- **A verdict:** "Everyone is at work 4pm–5pm (Cairo time)", or "No hour suits everyone. Closest: 9am–10am with 4 of 5 awake".
- **Real time-zone data:** offsets come from the phone's own tz database, so daylight saving is handled — including half-hour and 45-minute zones (Mumbai, Kathmandu) and DST switch days.

## Privacy

- No permissions in the manifest, no `INTERNET`, no analytics, no third-party libraries.
- Nothing is stored: the city list lives in memory for the session.
- `android:allowBackup="false"`.

## Not in 1.0.0 (honestly)

- No custom date picker: the grid always shows **today**, in the first city's zone.
- No city search: the list is the 14 presets above.
- No calendar integration, no invite links, no saved teams.
- Working hours are fixed at 9am–5pm; no per-person preferences.

## Build it yourself

Requirements: JDK 17, Android SDK with `build-tools;34.0.0` and `platforms;android-34`.

```bash
./build.sh                                                                 # unsigned
KS=/path/to/key.jks ALIAS=alias KS_PASS_FILE=/path/to/password ./build.sh  # signed
```

No Gradle, no AndroidX, no dependency downloads: `aapt2` → `javac` → `d8` → `zipalign` → `apksigner`.

### Tests

All the time-zone maths is plain Java (`src/app/meridian/Zones.java`), tested on a desktop JVM against the real tz database — 27 checks: summer and winter offsets, DST switch on 2026-03-29, half-hour and 45-minute zones, grid shape, the Cairo/London/New York window (4pm–5pm Cairo), the London/Berlin window, a 19-hour Auckland–Los Angeles gap that still leaves three hours, hour/clock labels and empty input:

```bash
javac -d out src/app/meridian/Zones.java tests/ZonesTest.java
java -cp out ZonesTest
```

The screen is tested with Robolectric, which starts the real activity and renders the grid with Android's graphics stack:

```bash
cd uitest && gradle test
```

## What was and was not tested

- **Tested:** 27 JVM checks on the time-zone maths (including DST transitions and fractional-hour zones); Robolectric starts the activity and renders the grid (the screenshot above is that render).
- **Checked statically:** manifest (`app.meridian`, versionCode 1, minSdk 24, targetSdk 34, no permissions), launcher activity, signature (v2 + v3 via `apksigner verify`).
- **Not tested:** installation on a physical device — the build machine has no emulator. Everything the app does is arithmetic plus drawing, so the risk is low, but the first launch is yours.

## License

MIT — see [LICENSE](LICENSE).
