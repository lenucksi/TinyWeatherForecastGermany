# Building

Build and test with the bundled Gradle wrapper (the same tasks run in CI):
`./gradlew :app:assembleDebug`, `./gradlew :app:lintDebug` and
`./gradlew :app:testDebugUnitTest`. The toolchain versions are pinned as follows:

| Component | Version | Rationale |
| --- | --- | --- |
| Android Gradle plugin (AGP) | 8.12.1 | 8.12 line supports API level 36 (`compileSdk`/`targetSdk` 36). |
| Gradle (wrapper) | 8.13 | Minimum and default Gradle version for AGP 8.12; the previous pairing with Gradle 9.1 was unsupported. |
| Java toolchain, source/target compatibility | 21 | Both compile options now match the toolchain; AGP 8.12 requires JDK 17 or newer to run. |

Sources: [AGP 8.12 release notes](https://developer.android.com/build/releases/agp-8-12-0-release-notes)
and [AGP/Gradle compatibility table](https://developer.android.com/build/releases/about-agp#update-gradle).

Dependency verification is enabled via `gradle/verification-metadata.xml` (SHA-256
checksums). Gradle verifies downloaded artifacts against it on every build; when
dependencies change, regenerate the file with
`./gradlew --write-verification-metadata sha256 :app:assembleDebug` and review the
diff before committing. To make missing checksums a hard failure in CI, pass
`-Dorg.gradle.dependency.verification=strict`.

## Signing

The release variant reads signing material from the environment only:
`RELEASE_KEYSTORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and
`RELEASE_KEY_PASSWORD`. No keystore, alias or password is stored in this repository.
Debug and userdebug variants do not need them; debug uses the standard Android debug key
and userdebug is deliberately unsigned.

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk` and can be
installed with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Prerequisites

Android SDK platform 36 and JDK 21 are required. `adb` with USB debugging enabled is
needed only for the install step.
