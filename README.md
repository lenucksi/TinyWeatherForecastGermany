# Tiny Weather Forecast Germany

Weather forecast app for Android 13+ with home-screen widgets, built on open data from the Deutscher Wetterdienst (DWD).

**STATUS:** Actively maintained fork at <https://github.com/lenucksi/TinyWeatherForecastGermany>. Upstream development is paused. No support guarantee.

**Licence:** AGPL-3.0-or-later ([COPYING](COPYING), [NOTICE](NOTICE)). Rationale and third-party terms: [documentation/licensing.md](documentation/licensing.md).

## About this fork

This repository is a maintained fork of [the original project](https://codeberg.org/Starfish/TinyWeatherForecastGermany), written by Pawel Dube (Starfish). Upstream PR [#309](https://codeberg.org/Starfish/TinyWeatherForecastGermany/pulls/309) was closed without being merged, and the upstream README states development will not resume until "Android becomes an open platform again". Maintenance continues here.

`minSdkVersion` is 33; `compileSdkVersion` and `targetSdkVersion` are 36. Android 12 (API 32) and older are not supported — see [RELEASE_NOTES.md](RELEASE_NOTES.md).

The upstream project and its community remain at Codeberg. Credit for the original code, design and translations stays with Pawel Dube and the upstream contributors.

## Why this fork

It keeps the upstream data model and widget behaviour while adding security and compatibility work: HTTPS-only traffic, hardened DWD XML parsing, reliable background sync, in-place database migrations, and a MapLibre map that does not require Vulkan. The change list is in [RELEASE_NOTES.md](RELEASE_NOTES.md).

## Install

No fork-specific F-Droid repository is published. Install a fork build from source:

```sh
git clone https://github.com/lenucksi/TinyWeatherForecastGermany.git
cd TinyWeatherForecastGermany
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Prerequisites: Android SDK platform 36, JDK 21, and `adb` with USB debugging enabled for the install step. The wrapper (Gradle 8.13) and AGP 8.12.1 are pinned; verification commands are in [documentation/building.md](documentation/building.md).

The debug variant is signed with the standard Android debug key. A signed release build needs your own keystore supplied through `RELEASE_KEYSTORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD`; no keystore is stored in this repository.

The listings below are **upstream builds**, built and signed from upstream source. They are not this fork, and their signing keys differ:

- [F-Droid (upstream package)](https://f-droid.org/packages/de.kaffeemitkoffein.tinyweatherforecastgermany/)
- [IzzyOnDroid (upstream package)](https://apt.izzysoft.de/fdroid/index/apk/de.kaffeemitkoffein.tinyweatherforecastgermany)

Uninstall an existing installation before switching between builds with different signing keys. This repository does not publish a signing-certificate fingerprint; obtain one from the source you downloaded from if your client asks for it. Alternative sources and signing notes: [documentation/installation.md](documentation/installation.md).

## Features

- Forecasts up to 10 days for 5,000+ DWD stations worldwide; no API key.
- Weather warnings, pollen count and rain radar for Germany.
- UV hazard index forecast.
- DWD text forecasts and weather maps.
- Multiple home-screen widgets, including warning indicators.
- Optional GadgetBridge support for wearables.
- HTTPS-only traffic, no ads, no tracking; maps use bundled MapLibre Native (BSD-2-Clause).

It does not support Android 12 or older, and it does not show current station readings — every displayed value is a forecast.

Detail: [documentation/features.md](documentation/features.md).

## Data source

Forecasts come from the Deutscher Wetterdienst open-data server: MOSMIX for most stations and a small subset of DMO locations. No account or API key is required. Weather warnings and pollen data are Germany-only; outside Germany, disable those sync categories in the app settings.

DMO locations have a shorter forecast window than MOSMIX stations and are marked "(DMO)" when geographic coordinates are enabled in the app. The selection rules are in [the FAQ](documentation/faq.md).

Maps render OpenStreetMap data through OpenFreeMap and OpenMapTiles with MapLibre Native. The required map attributions stay visible in the app; they are listed in [documentation/credits.md](documentation/credits.md).

## Screenshot

No current fork capture is published. The 2023 upstream captures in [fastlane/metadata/android/en-US/images/phoneScreenshots/](fastlane/metadata/android/en-US/images/phoneScreenshots/) predate Android 13 support and the MapLibre map revamp.

## Documentation

- [Installation](documentation/installation.md) — fork source build, upstream F-Droid/IzzyOnDroid builds, alternative sources and signing keys
- [Features in detail](documentation/features.md) — data source, maps, warnings, radar, UV index and widgets
- [Permissions and privacy](documentation/permissions-privacy.md) — what each permission is used for and the privacy statement
- [FAQ](documentation/faq.md) — time zones, sync, widgets, locations, notifications and units
- [Crash logs](documentation/crash-log.md) — collecting an `adb logcat` report
- [Building and verification](documentation/building.md) — toolchain table, dependency verification and build commands
- [Licensing](documentation/licensing.md) — AGPL choice, vendored components and F-Droid metadata
- [Credits and translators](documentation/credits.md)
- [Contributing](CONTRIBUTING.md) and [Security policy](SECURITY.md)
- [RELEASE_NOTES.md](RELEASE_NOTES.md) (fork changes) and [CHANGELOG.md](CHANGELOG.md) (upstream history)

## Contributing

Fork-specific issues: <https://github.com/lenucksi/TinyWeatherForecastGermany/issues>. Contribution and translation pointers: [CONTRIBUTING.md](CONTRIBUTING.md). Security reports: [SECURITY.md](SECURITY.md).

## Support

There is no support guarantee. Issues are handled on a best-effort basis in the fork's GitHub tracker. Upstream maintainers support the upstream project only; do not file fork-specific reports there.

Useful report contents: app version, Android version, device model and, where relevant, an `adb logcat` excerpt ([crash-log.md](documentation/crash-log.md)).
