# Licensing

**SPDX-License-Identifier: AGPL-3.0-or-later**

Copyright (c) 2020-2025 Pawel Dube and the Tiny Weather Forecast Germany contributors.
Fork modifications: Copyright (c) 2026 lenucksi and contributors.

This program is free software: you can redistribute it and/or modify it
under the terms of the GNU Affero General Public License as published by the
Free Software Foundation, either version 3 of the License, or (at
your option) any later version.

Tiny Weather Forecast Germany is distributed in the hope that it will be useful, but
WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
Affero General Public License for more details.

You should have received a copy of the GNU Affero General Public License
along with Tiny Weather Forecast Germany. If not, see <https://www.gnu.org/licenses/>.
The full license text is in [COPYING](../COPYING); vendored components are listed in
[NOTICE](../NOTICE).

## Why AGPLv3-or-later

This fork uses AGPLv3-or-later consistently because the vendored Gadgetbridge
`WeatherSpec` class is AGPLv3-or-later and is kept upstream-verbatim. No clean-room
replacement of that class is planned: keeping the verbatim copy preserves the required
upstream copyright/authorship notices, avoids field-level drift in the Gadgetbridge v4
weather format, and costs less than maintaining a divergent implementation.

## F-Droid metadata

The license of this fork's source is AGPL-3.0-or-later, as recorded in `COPYING` and
`NOTICE`. The [live F-Droid listing](https://f-droid.org/packages/de.kaffeemitkoffein.tinyweatherforecastgermany/)
for the upstream package currently shows "GNU General Public License v3.0 or later".
That value belongs to the upstream build metadata, not to this fork; do not treat it as
this fork's license. IzzyOnDroid carries the same upstream package.

## Third-party components

The app bundles MapLibre Native Android 13.8.0 (BSD-2-Clause, OpenGL ES artifact) for
maps and radar. Other vendored items and their licenses — Gadgetbridge `WeatherSpec`
(AGPLv3-or-later), PNPOLY, the Astronomy class (GPLv3-or-later), Material Design icons
(Apache-2.0), the Gradle wrapper (Apache-2.0) and the Solarized colors theme — are
listed in [NOTICE](../NOTICE) and [credits.md](credits.md).
