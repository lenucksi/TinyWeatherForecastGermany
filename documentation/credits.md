# Credits

The Material Design icons are Copyright (c) Google Inc., licensed
under the Apache License Version 2.0.

This app uses gradle and the gradle wrapper, Copyright Gradle Inc,
licensed under the Apache 2.0 license.

Data source: Deutscher Wetterdienst, own elements added, some data
averaged over individual values. Weather warnings are abbreviated. Source for geo-data: Deutscher Wetterdienst.

This program uses the WeatherSpec class (v4, kept upstream-verbatim) of
[Gadgetbridge](https://github.com/Freeyourgadget/Gadgetbridge),
Copyright (C) 2016-2024 Andreas Shimokawa, Arjan Schrijver, beardhatcode,
Carsten Pfeiffer, Daniele Gobbetti, Enrico Brambilla, José Rebelo, Taavi Eomäe,
licensed under the GNU Affero General Public License, version 3 or later.

This program uses PNPOLY - Point Inclusion in Polygon Test by W. Randolph Franklin (WRF), Copyright (c) 1970-2003, Wm. Randolph Franklin

This program uses the Astronomy class, Copyright (C) 2010-2012, Helmut Lehmeyer, licensed under the GNU General Public License version 3.

Map used to display the rain radar © OpenStreetMap <https://openstreetmap.org/copyright>.

Maps are rendered with [MapLibre Native Android](https://github.com/maplibre/maplibre-native)
13.8.0 (`org.maplibre.gl:android-sdk-opengl:13.8.0`), Copyright (c) MapLibre
contributors, licensed under the BSD 2-Clause license
(<https://opensource.org/licenses/BSD-2-Clause>). This fork deliberately uses the
OpenGL ES artifact instead of the default `org.maplibre.gl:android-sdk` (Vulkan):
the Vulkan AAR declares `android.hardware.vulkan.version` as a required feature,
which causes F-Droid/IzzyOnDroid to filter the app out on devices without Vulkan.
The OpenGL ES artifact has no such requirement. See
<https://repo1.maven.org/maven2/org/maplibre/gl/android-sdk-opengl/13.8.0/android-sdk-opengl-13.8.0.pom>.

Map data © OpenStreetMap contributors (<https://www.openstreetmap.org/copyright>),
available under the Open Database License (ODbL, <https://opendatacommons.org/licenses/odbl/>).
Vector tiles and style by [OpenMapTiles](https://openmaptiles.org/) (ODbL), served by
[OpenFreeMap](https://openfreemap.org/). These attributions must remain visible
wherever the map is displayed.

Images of the "Lange Anna" (Helgoland) and the Pellworm lighthouse by arwanger.

Calculation of relative humidity from temperature and dew point is done using a simplified formula example from the DWD (Deutscher Wetterdienst), see <https://www.dwd.de/DE/leistungen/met_verfahren_mosmix/faq/faq_mosmix_node.html>.

Uses the Solarized Precision colors for machines and people theme, Copyright (c) 2011 Ethan Schoonover

## Contributors

* Andreas Shimokawa (bugfixes & support for the Gadgetbridge API)
* Izzy (metadata improvements)
* Janis Bitta (new app icon)
* Jonas Lochmann (.gitignore)
* Marc Nause (code improvements, bitmap caching)
* Jean-Luc Tibaux (French translation, bugfixes, javadoc improvements, translations of this README.md file)
* arwanger (README.md)
* maximilianovermeyer (fix of geo-intent-handling)

## Translations

* Chinese: hugoalh, YaronW
* Czech: eUgEntOptIc44, mondstern
* Danish: eUgEntOptIc44, mondstern
* Dutch: Allan Nordhøy, alternative_be, eUgEntOptIc44, Jean-Luc Tibaux, jwildeboer, mondstern, Stephan-P, Vistaus
* English: Allan Nordhøy, nofish
* French: Allan Nordhøy, eUgEntOptIc44, J. Lavoie, Jean-Luc Tibaux, lejun, mondstern
* Finnish: eUgEntOptIc44, mondstern
* German: Aircan, Allan Nordhøy, buhtz, Dirk, eUgEntOptIc44, franconian, Hexagon, Hiajen, jaller94, J. Lavoie, MaxK, mondstern, silmaril, w4ts0n, Dirk
* Hungarian: eUgEntOptIc44, Gőz Barnabás, meskobalazs
* Indonesian: Linerly
* Italian: mondstern, eUgEntOptIc44
* Irish: aindriu80, mondstern
* Norwegian Bokmål: Allan Nordhøy, eUgEntOptIc44, mondstern
* Polish: eUgEntOptIc44, Eryk Michalak, ewm, mondstern
* Russian: Wirdi51
* Spanish: eUgEntOptIc44, gallegonovato, hegondev
* Swedish: tygyh, Umeaman
* Ukrainian: eUgEntOptIc44, Andrij Mizyk, SomeTr

Get involved in *Tiny Weather Forecast Germany* and [help to translate it into more languages or complete existing translations](https://translate.codeberg.org/engage/tiny-weather-forecast-germany/).

[<img src="https://translate.codeberg.org/widgets/tiny-weather-forecast-germany/-/multi-blue.svg" alt="Translation status for Tiny Weather Forecast Germany">](https://translate.codeberg.org/engage/tiny-weather-forecast-germany/)
