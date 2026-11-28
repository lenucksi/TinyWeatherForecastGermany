# Release notes

This fork is maintained at <https://github.com/lenucksi/TinyWeatherForecastGermany>.
Changes are grouped into two releases: **Release 1** covers the fork baseline and the
fixes made before the map revamp, **Release 2** covers the MapLibre map revamp and the
work that followed it. Numbers in parentheses are the merged pull requests as recorded
in the git history.

---

## Release 1 — fork baseline and pre-map fixes

### Database upgrades now migrate in place

Upgrading from an older app version no longer drops and recreates all seven
database tables. Each schema version is applied as a separate migration: new
columns are added with `ALTER TABLE`, new tables are created, and cached
forecasts, warnings, text forecasts, areas, pollen data and locally stored
values are kept.

Columns introduced by an upgrade are backfilled for existing rows: serialized
forecast fields get the empty value used for "no data", and the area centroid
coordinates added in schema version 6 are recalculated from the polygons
already stored in the database, so `areas.txt` does not have to be downloaded
again. Newly introduced forecast parameters appear empty in cached forecasts
until the next successful data refresh. Database downgrades (installing an
older app version over a newer database) still rebuild the tables from scratch.

### Android 13 (API 33) is now the minimum version

This fork now requires **Android 13 (API 33) or newer**. `minSdkVersion` in
`app/build.gradle` is 33; `targetSdkVersion` and `compileSdkVersion` stay at 36.

**Dropped device support:** phones and tablets running Android 12 (API 32) or
older can no longer install new builds of this fork. This is intentional: the
compatibility code needed for those versions is no longer maintained. Behaviour
for Android 13 and newer is unchanged.

Alongside the SDK change, test-only AndroidX Test dependency pins that existed
solely to keep the unit-test manifest compatible with API 19 were removed.
Robolectric test sources still declare SDK 26/28 variants, but the build now
enables only the API 33 and 36 variants: an app with `minSdkVersion 33` cannot be
loaded by the older Robolectric SDK images. This does not change behaviour on
Android 13+.

### Notable user-visible fixes

- Broadcast receivers no longer crash the app on resume on Android 8–12L (#2).
- Station name mapping for Wiesbaden-Auringen corrected (#3).
- Expired weather alerts no longer reappear after a restart (#4).
- The cleartext TLS downgrade preference and all cleartext HTTP fallback paths
  were removed; all network traffic is HTTPS-only (#8, #41).
- Exported broadcast receivers restricted and the configured weather-data host
  validated (#9, #11).
- Logging is asynchronous and redacted, logs and preferences are excluded from
  device backups, and log sharing was fixed (#10, #35, #42).
- Network requests have timeouts and cancellation, so syncs no longer hang
  (#31).
- DWD XML parsing was hardened against XXE (#30).
- Content descriptions and focus order were added to the main screens, and
  localization gaps including RTL were closed (#34, #36).
- Edge-to-edge insets and orientation changes are handled (#15).
- Forecast refresh was restored; widgets render without weather data, respect
  font scale and show daily values with theme-aware contrast (#47, #48, #56, #295).
- The legend icon is transparent and progress bars overlay correctly (#49).
- Warning downloads use CAP ETags and warning area names are populated (#50).
- Precipitation unit wording was clarified and the overview-chart legend was
  reviewed and verified (#303, #304).

---

## Release 2 — map revamp and follow-ups

### Vector basemap and map layers

- Added MapLibre Native Android 13.8.0 using the OpenGL ES artifact (to avoid
  Vulkan-based device filtering) with dependency-verification metadata, and a
  vector basemap from OpenFreeMap with a static-map fallback (#51, #52).
- Weather warnings are drawn as MapLibre GeoJSON polygon layers (#53).
- Rain radar is rendered as a georeferenced MapLibre `ImageSource` (#54), with
  the vector overlays completed and QA'd (#55).
- Added a legend for the warning and radar layers (#64), a layer selector with
  a camera jump to a warning (#65), zoom and locate controls (#67), and
  balanced reset/legend icon sizes (#69).
- Station pins were scaled, stale radar cache cleared, the radar frame counter
  kept in sync with the timeline, and radar placed above warning fills (#66,
  #87, #91).

### Radar timeline and real-data fixtures

- Radar playback controls and timeline polish (#70).
- Real DWD precipitation fixtures added to the JVM tests (#76).
- A validated atomic frame cache (#88) and a capabilities-driven timeline with
  a lazy frame loader, jump-to-now and 0.5x–3x playback speed (#90).
- Radar network window and playback speed are configurable in settings (#89).
- The legacy bitmap path is guarded and the vector frame time is shown (#85).

### Warnings, UV and widgets

- A selectable UV raster layer was added (#74).
- A `WarningProvider` abstraction with an international MeteoAlarm provider,
  real DWD fixtures and UV raster clipping (#77); real multi-colour CAP warning
  fixtures exercise the warnings UI (#96).
- Security hardening: XXE false-positive resolved, warning `PendingIntent` made
  explicit, and ReDoS removed from geo-intent parsing (#57, #58, #59).
- The overview chart was redrawn and its cumulative top inset fixed (#61).
- Widgets self-heal their no-data state after a station change (#63), and
  weather/warning icons were nudged down (#83).

---

The original application remains Copyright (c) Pawel Dube and contributors;
this fork is AGPL-3.0-or-later (see COPYING and NOTICE).
