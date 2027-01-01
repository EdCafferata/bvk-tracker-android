# BVK Tracker (Android)

🔒 Laatste security check: 2027-01-01 13:18 CET

[![Get it on Google Play](https://img.shields.io/badge/Google%20Play-live%20🟢-brightgreen)](https://play.google.com/store/apps/details?id=info.cafferata.bvktracker)

Android port of [BVK GPX Tracker](https://github.com/EdCafferata/BVK-GpxTracker), a free GPX tracker originally built for the Blocq van Kuffeler (WSV Blocq Kuffeler).

🟢 **Live on Google Play** since 29 November 2026 (1.1.0, vc6): https://play.google.com/store/apps/details?id=info.cafferata.bvktracker

Native Kotlin + Jetpack Compose. It covers the core of the iOS app: map, GPS recording and GPX export, plus wind, temperature, water level and optional live sharing. The OpenWeatherMap overlays, scale bar, full preferences screen and Watch companion app are not ported yet.

## Status

**Working:**
- Map view (osmdroid) with switchable base layers: OpenStreetMap, Carto DB, Carto DB Retina, OpenTopoMap, Carto DB Dark Matter — the free/open-source equivalent of the iOS app's `GPXTileServer` list (Apple Maps/Apple Satellite have no Android equivalent and are dropped; OSM is the default base layer instead)
- OpenSeaMap sea-marks overlay toggle
- Live GPS tracking via a foreground service (works in the background, matching the iOS app's `allowsBackgroundLocationUpdates`) — uses the plain platform `LocationManager`, not the Play Services fused location client, so it works on every Android device without a Google Play Services dependency
- Start/stop recording, live distance + speed readout, "follow my location" toggle
- Save the recorded track as a standard `.gpx` file, share via the system share sheet
- Saved-tracks list with delete
- Verified end-to-end on the emulator with simulated GPS movement: map loads real tiles at the Blocq van Kuffeler coordinates, tracking records points, saved GPX file is valid, share sheet and delete both work

**New in 1.1.0:**
- Wind, temperature and water level (Open-Meteo and Rijkswaterstaat) for a fixed point at the Markermeer; your own location is not sent for this. Missing values show as "—"
- Recovery copy of the running recording, put back as a normal file if Android closed the app
- Optional live sharing on [alltrexx.live](https://alltrexx.live) (info menu), off by default, at most one position every 15 seconds

**Not yet ported:**
- Waves, air pressure, rain and visibility from the iOS info bar
- Translations (the app is Dutch only, iOS has 11 languages)
- OpenWeatherMap tile overlays + legend
- Custom scale bar
- Full preferences screen (imperial units, track interval, charger mode, activity type, ...)
- Speed-based GPS accuracy profiles / GPS watchdog
- Wear OS companion (the iOS app has a watchOS companion; no Android equivalent planned unless requested)

## Requirements

- JDK 17+ (project built and tested with Homebrew's `openjdk@21`)
- Android SDK, compileSdk 36, minSdk 26
- Gradle 9.6.1+ (via the included wrapper)

## Build

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools   # or your own SDK path
./gradlew assembleDebug
```

The debug APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

## Licence

GPL-3.0 — see [LICENSE](LICENSE), same as the iOS app.
