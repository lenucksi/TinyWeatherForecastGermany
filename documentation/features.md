# Features

The app is a small, free and open-source weather forecast client focused on home-screen
widgets. It reads open data from the Deutscher Wetterdienst (DWD) directly over HTTPS;
it needs no account and no API key, and it contains no ads or tracking.

## Forecast data

- Forecasts up to 10 days ahead for more than 5,000 DWD stations in Germany and worldwide.
- Most stations use the DWD MOSMIX model. A small subset of DMO (Direct Model Output) locations is included for areas not already covered by MOSMIX; DMO stations have a shorter forecast window and are labelled "(DMO)" when geographic coordinates are enabled in the app.
- Stations can be searched by name, by geo-coordinates, by device location, or selected by sharing a `geo:` link from another app. Bookmarks are limited to 10.
- Values shown are forecasts, not current station readings. See [the FAQ](faq.md) for unit and symbol details.

## Germany-specific data

- DWD weather warnings for Germany, including coastal and sea areas, with notifications and widget indicators.
- Pollen count forecast for Germany.
- Text forecasts and specialised reports from DWD, including coastal and sea bulletins. Some reports are German-only.

Outside Germany, disable warning sync, pollen sync and the warning display in settings; the remaining forecast, radar and UV features work worldwide.

## Rain radar and maps

The rain radar and weather maps use [MapLibre Native Android](https://github.com/maplibre/maplibre-native)
13.8.0 with OpenStreetMap data. This fork builds against the OpenGL ES artifact
(`org.maplibre.gl:android-sdk-opengl:13.8.0`) rather than the default Vulkan artifact,
because the latter declares `android.hardware.vulkan.version` as a required feature and
is filtered out on devices without Vulkan. Map tiles and style come from OpenFreeMap and
OpenMapTiles. The required OSM/ODbL attributions remain visible in the app; see
[credits.md](credits.md).

## UV index

A UV hazard index forecast is available for the selected location.

## Widgets

Several widget sizes can be placed on the home screen. The icon, description and current
temperature describe the period until the next full hour; low and high values cover the
span from now to midnight. For multi-day widgets the min/max values and symbol refer to
the whole day. Widgets update roughly every 30 minutes and are also refreshed by the app's
sync adapter to work around manufacturer battery restrictions.

Warnings can be shown in widgets once enabled in settings: the *Weather in Detail* widget
shows a warning symbol, the *Weather and Time* and *Compact Weather* widgets show the most
severe warning category, and the *Weather Chart* widget marks the affected time span.

## Wearables

GadgetBridge support can be enabled to send weather data to a paired wearable about once
per hour. The data uses the Gadgetbridge v4 `WeatherSpec` format, vendored verbatim from
upstream; see [licensing.md](licensing.md).

## Platform and network

- Android 13 (API 33) or newer; `compileSdkVersion` and `targetSdkVersion` are 36.
- All network traffic uses HTTPS; cleartext traffic is disabled in the app's network security configuration.
- Background sync uses an Android sync adapter with configurable, inexact intervals. See [FAQ](faq.md) for update frequencies and battery-saving caveats.
