# Installation

## This fork

No fork-specific F-Droid repository is published. The previously announced URL
`https://lenucksi.github.io/TinyWeatherForecastGermany/fdroid/repo/` returns HTTP 404;
do not add it to F-Droid.

Install a fork build from source:

```sh
git clone https://github.com/lenucksi/TinyWeatherForecastGermany.git
cd TinyWeatherForecastGermany
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Prerequisites are Android SDK platform 36, JDK 21 and `adb` with USB debugging enabled.
The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk` and is signed
with the standard Android debug key. A signed release build needs a keystore supplied
through `RELEASE_KEYSTORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and
`RELEASE_KEY_PASSWORD`; no keystore is stored in the repository. See
[building.md](building.md) for the pinned toolchain and verification commands.

This fork requires **Android 13 (API 33) or newer**. No signing-certificate fingerprint
is published in this repository; obtain one from the channel you downloaded from if
your client asks for it.

## Upstream builds from F-Droid

The following listings are built and signed from **upstream** source. They are not
builds of this fork and use different signing keys:

[<img src="https://kaffeemitkoffein.de/resources/fdroidButton.png" alt="Get it on F-Droid (upstream build)" height="80px">](https://f-droid.org/packages/de.kaffeemitkoffein.tinyweatherforecastgermany/)

[<img src="https://kaffeemitkoffein.de/resources/IzzyOnDroidButton.png" alt="Get it on IzzyOnDroid (upstream build)" height="80px">](https://apt.izzysoft.de/fdroid/index/apk/de.kaffeemitkoffein.tinyweatherforecastgermany)

Uninstall an existing installation before switching between builds signed with
different keys.

## Alternative upstream sources

Binary builds are hosted at <https://kaffeemitkoffein.de/nextcloud/index.php/s/qqao88LzSQ4rTeg>
and in the developer's own F-Droid repository at <https://kaffeemitkoffein.de/fdroid/repo>.

<img src="https://www.kaffeemitkoffein.de/fdroid/repo/index.png" alt="QR code for the developer's own F-Droid repository" height="120px">

1. Launch the F-Droid app.
2. Select "Settings".
3. Select "Repositories" from the list.
4. Select "+NEW REPOSITORY".
5. Scan the code above or add the repository address `https://kaffeemitkoffein.de/fdroid/repo`.
6. Optional: if your client supports fingerprint verification, obtain the fingerprint from the repository operator; none is reproduced here.
7. Select "Add".

User debug builds for testing: <https://kaffeemitkoffein.de/nextcloud/index.php/s/4SXHaLxLSmFd8Ri>.

The builds linked in this section are not signed with the F-Droid key. Uninstall the
F-Droid version before installing one of them, and vice versa.

## Version history

Fork changes are listed in [RELEASE_NOTES.md](../RELEASE_NOTES.md); the historical
upstream version history is in [CHANGELOG.md](../CHANGELOG.md).
