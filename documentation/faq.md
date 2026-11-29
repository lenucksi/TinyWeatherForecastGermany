# FAQ

## For locations in a different time zone the day/night icons seem incorrect.

The app always displays the date & time of your device (and locale). Example: you are in Berlin and have selected the weather for Cuba. The app shows you the weather in Cuba at the corresponding Berlin time and uses the day/night-icons corresponding to the Berlin time. Once you have travelled to Cuba and your device switched to the local time in Cuba, the app will display the weather in Cuba at the Cuba time.

## How to best use the app outside of Germany?

Despite the name, Tiny Weather Forecast Germany provides weather data for a lot of locations worldwide. You can easily disable the functions specific to Germany:

- under "sync settings", disable *sync warnings* and *sync pollen count*, since both are limited to Germany only.
- under "Weather warnings", disable warnings, since they are limited to Germany as well.

That's all. This way, you have disabled the features that apply to Germany only.

## How to read the widget?

The widget icon, the weather description and the current temperature refer to the weather forecast that can be expected until the next full hour. The low and high temperatures refer to the values that can be expected to occur from now to midnight.

When showing more days, the min and max values and the weather symbol refer to the whole day.

Since version 0.58.0 onward, this app can display weather warnings in widgets. To display weather warnings in widgets, you need to enable this feature in the settings. When a warning is issued for your chosen location, the *Weather in Detail* widget displays a warning symbol. The *Weather and Time* widget and the *Compact Weather* widgets also display a small text indicating the warning category of the *most severe* weather warning issued for your location. When there are multiple warnings issued, this is indicated by three dots ("...") and a plus ("+"). You have to go to the app to see them all. The *Weather Chart* widget displays the time affected by a weather warning with a background color. You have to go to the app to see more details.

## What do the symbols in the main app mean?

Symbols used:
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_precipitation.png" alt="Precipitation symbol" height="16" width="16"/> precipitation
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_cloud_black.png" alt="Clouds symbol" height="16" width="16"/> clouds
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_lightning.png" alt="Thunderstorm symbol" height="16" width="16"/> thunderstorm
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_hail_black.png" alt="Hail symbol" height="16" width="16"/> hail
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_freezing_rain_black.png" alt="Freezing rain symbol" height="16" width="16"/> freezing rain
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_fog_black.png" alt="Fog symbol" height="16" width="16"/> fog
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_drizzle.png" alt="Drizzle symbol" height="16" width="16"/> drizzle
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/arrow_black.png" alt="Wind direction arrow" height="16" width="16"/> wind direction
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_temperature5cm_black.png" alt="Temperature 5 cm above ground symbol" height="16" width="16"/> temperature 5 cm above ground level
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/symbol_rh_black.png" alt="Relative humidity symbol" height="16" width="16"/> relative humidity
<img src="https://codeberg.org/Starfish/TinyWeatherForecastGermany/media/branch/master/app/src/main/res/mipmap-mdpi/biocular_black.png" alt="Visibility symbol" height="16" width="16"/> visibility

## What do the icons shown do?

You may get a hint about their functionality if you just *long-press* them.

## Why are some locations labelled "DMO" and show a forecast for about three days only?

Since version 0.59.4, Tiny Weather Forecast Germany also includes [some of the DMO forecasts available from the Deutscher Wetterdienst (DWD) since 17.01.2023](https://www.dwd.de/DE/fachnutzer/forschung_lehre/meteorologische_fachverfahren/mosmix_aenderungen/downloads/2023_0117_mosmix_aenderung.pdf) in the open data.

*DMO* (Direct Model Output) locations provide forecasts based on the numeric ICON13 and ICON6-NEST weather forecast models. *DMO* locations usually provide a more limited data set with a shorter forecast period than MOSMIX stations. Since the *DMO* data is not post-processed using *MOS (Model Output Statistics)*, MOSMIX stations are preferred over *DMO* locations.

Therefore, Tiny Weather Forecast Germany currently only includes a small subset of available *DMO* locations and limits it to locations not already well-represented by the Mosmix data. In particular, *DMO* locations with the same name already present in the Mosmix data and/or within +/- 0.02 longitude and latitude are ignored.

Currently (since version 0.59.4), Tiny Weather Forecast Germany uses only 195 of the 3541 *DMO* locations in total, since all other locations meet the criteria above having a much better Mosmix forecast point available instead.

Should you have *"Geographic coordinates"* enabled (geographic coordinates of the weather station are displayed in the app), *DMO* stations are indicated by "*(DMO)*" in the app.

Since *DMO* forecasts get updated every 12 hours only, syncs of weather forecast data automatically get postponed should you have set a 6-hourly update cycle and did choose a *DMO* location.

## The weather forecasts do not get updated - what can I do?

Since version 0.62.0, Tiny Weather Forecast Germany mostly abandoned custom update routines and syncs data in the background using a sync adapter, allowing the user to far better customize the app behaviour than before. As a result, less battery is consumed and the updates are better adapted to the availability of a suitable network connection.

The user has multiple possibilities to control the use of resources on the mobile device, which are all respected by Tiny Weather Forecast Germany. However, some of them will by their nature limit background syncs.

First of all, **check in the app settings of Tiny Weather Forecast Germany if you see any of the three warnings**:

<img src="https://blog.sodamail.de/resources/sync_battery_warning.png" height="240" alt="Sync settings: Sync is disabled for Tiny Weather Forecast Germany in your account settings. Click here to enable sync for Tiny Weather Forecast Germany. Battery optimization: Deactivate battery optimization for this app so that weather data can de synchronized reliably. Data saver enabled: Currently, no data can be synced when using metered networks. Consider adding Tiny Weather Forecast Germany to the list of app with unrestricted data."/>

If you see any of them, **click on the respective notice and solve the issue** by following the instructions.

If this does not help, check the following:

1. Check in the settings of Tiny Weather Forecast Germany that you really have ticked e.g. sync weather, sync warnings, and perhaps other categories like pollen count, texts  and maps.
2. For weather warnings, make sure you have **not disabled notifications** for Tiny Weather Forecast Germany and you have **not denied the notification permission**. You can check both in the app info.
3. You may also try interacting with the app by opening it. Should Tiny Weather Forecast Germany have been put into [app hibernation](https://developer.android.com/topic/performance/app-hibernation), this will help to get Tiny Weather Forecast Germany out of it. This may happen if you do not interact with the app for a long time.
4. When you use the Gadgetbridge support and notice that updates only occur rarely, you may, in addition to the points above, put a weather widget on your home screen.

## I deleted my sync account.

Please note that no data sync will take place when the account has been deleted and not yet restored.

<img src="https://blog.sodamail.de/resources/sync_account.png" height="40" alt="Weather: Tiny Weather Forecast Germany"/>

How to restore it:

In Settings -> Passwords & accounts, hit **+** *Add account* and select *"Tiny Weather Forecast Germany"*,

*or*

launch the Tiny Weather Forecast Germany app, or more precisely, the view that displays the weather forecast for the selected station. The app will silently re-create the account, if it is missing.

In either case, you don't need any credentials.

## My widgets don't update (unless I open the app).

Home screen widgets usually get updated every 30 minutes by the system. However, to take into account some manufacturer and/or rom limitations, the sync adapter also updates the widgets.

Should you encounter issues with the widgets not updating, please see the question above ("The weather forecasts do not get updated - what can I do?") for a detailed list of things you can check.

If widget updates do not happen at all or only happen when you open the app, then you likely have a device that prefers battery life over proper functionality. Likely, some so-called *battery saving feature* kills the components of the app and breaks the updates. See [this page](https://dontkillmyapp.com/) to check if you own such a device and what you can do.

## My widgets don't change the station automatically when I am on travel.

In this case, please check the following points:

1. You need to grand the _background location permission_. Please note on some devices you must grant the general location permission before you can grant the background permission. The app asks all of this is the appropriate order. Should you have declined any of the location permissions, you can grant them in the app settings.
2. You also need to enable background location checks in the app settings.
3. To save your battery, the app never starts an active location fix in the background. It only re-uses locations obtained by other apps, e.g. map applications. Simply start the location search in any app on your device or search actively for the closest station within the app. All of this will make the widgets change to the closest station.
4. Please also note that to safe battery the background-checks are only performed when other tasks are due, e.g. when updating widgets or syncing data.
5. Open the app to immediately check for known, passive locations.

Should all of this not help: this functionality may be broken due to battery saving apps or roms breaking expected functionality. See above "weather forecasts do not get updated".

## How often does the app update weather data?

Preface: the Deutscher Wetterdienst updates the forecast data used every 6 hours for *Mosmix* locations (most of the locations available), and every 12 hours for *DMO* locations. Therefore, it does not make sense to pull weather data more frequently than every 6 or 12 hours, depending on your chosen location.

Before getting any data from the internet, the app always tries to reuse the data in place and performs syncs only when necessary.

You can set up the sync options in detail in the app settings. For the most use-cases, you should enable sync for weather and warnings, and keep it disabled for pollen count, texts and maps since the latter information is not displayed on the main screen and in the home screen widgets.

For a scenario with only intermittent and/or limited access to the internet, e.g. when using unmetered networks only or traveling in areas without comprehensive network coverage, you may also consider enabling automatic sync for pollen count, texts and maps.

The sync intervals for weather forcasts may be set to 6, 12, 18 or 24 hours.

The sync intervals for weather warnings may be set to 15 minutes, 30 minutes, 1 hour, 2 hours, 3 hours or 6 hours.

A sane compromise between battery use, network use and up-to-date information is to sync weather forecasts every 24h and warnings every 30 minutes.

The background sync interval for texts, pollen count and maps is every 24 hours, if enabled. You can trigger a forced update of this information from inside the app in the respective views.

To force-update all categories, select *Update everything* in the app.

You see the last update time of the weather forecasts in the main app. *Long pressing* this text makes the app display the time the weather forecast was *issued* by the DWD.

The app uses a sync adapter that runs in the background. This sync adapter is triggered periodically by the system based on your settings (e.g. every 30 minutes to update warnings). The timing is *inexact*, so that the system can combine various sync requests to save your battery.

The system won't call the sync adapter when no suitable network is available and/or other settings prevent background syncs. See "weather forecasts do not get updated" above for a list of things that may affect background syncs. Syncs also will get postponed when the device is idle.

## How often does the GadgetBridge app gets updated (when this feature is enabled)?

When GadgetBridge support is **enabled**, the app will update GadgetBridge approximately once per hour.

If updates do not occur as frequent as expected, see "weather forecasts do not get updated" above for things you should check. Specifically, consider putting a weather widget on your home screen, since the app checks for GadgetBridge updates when widgets get updated.

To force-update GadgetBridge with weather data, e.g. for debugging, you can disable and re-enable the GadgetBridge support. Doing so will immediately send weather data to GadgetBridge.

## Why is precipitation displayed in kg/m² instead of mm?

This unit is more precise regarding solid precipitation (e.g. snow). Assuming rain, after some converting of units you will notice that the value is the same like "mm".

**Probability vs. amount (UI wording):** in the forecast rows a single rain icon is followed by two different numbers. The percentage is the *probability of precipitation* (how likely rain is); the value with `kg/m²` (plus its time interval, e.g. `kg/m²/24h`) is the *amount of precipitation* (how much is expected). The detail view and the overview-chart legend label these explicitly (`percent` / `%` for probability; `kg/m²` in the rows and `mm` in the chart for amount, with `1 kg/m²` = `1 mm` for rain). No forecast values are changed by this wording clarification.

**Localisation:** the clarified strings are maintained in English (`app/src/main/res/values/`) and German (`app/src/main/res/values-de/`). All other locales fall back to the English text in `values/` where they do not define the string themselves — this applies to the legend strings, which are defined only in English, German and Arabic (with English text). Locales that already translate the detail labels or welcome text keep their existing wording.

## Why does the app sometimes not display sunrise und sunset?

Sunrise and sunset cannot be reliably calculated with the formulas used for latitudes < -65° and > 65°. When this is the case, this feature is disabled.

## Why does the app show a particular weather icon (and not an other)?

Icons refer to *significant weather conditions*. The idea is to show you the most important (significant) weather condition that you can expect to occur within the given time period. For example, thunderstorms have a higher priority than rain and rain/fog have a higher priority than clouds. If such a significant weather condition is likely to occur, it will be preferred over others.

Usually, the weather conditions are *calculated by the DWD*. If a weather condition is not available in the forecast data, the app tries to calculate it from other items. If you are interested how this app calculates icons in this case, see [here](https://codeberg.org/Starfish/TinyWeatherForecastGermany/src/branch/master/app/src/main/java/de/kaffeemitkoffein/tinyweatherforecastgermany/WeatherCodeContract.java) in the source code.

Thresholds for significant weather conditions are subjective and perhaps debatable, but weather conditions calculated by the DWD have priority and always remain unmodified (for one single exception, see below), if available. If you are interested in the priorities, see [this DWD document](https://www.dwd.de/DE/leistungen/opendata/help/schluessel_datenformate/kml/mosmix_element_weather_xls.xlsx?__blob=publicationFile&v=6).

However, the official label for thunderstorms (having the highest priority available) is *slight or moderate thunderstorm with rain or snow*; to prevent confusion, Tiny Weather Forecast Germany shows lightning with rain if temperature is above 0° C *or* snowflakes if it is equal or below zero.

## Why does the app give a different value for some parameter (e.g. temperature) than the official station reading?

Tiny Weather Forecast Germany gives *forecasts*, not the current reading at some weather station. If the displayed value in Tiny Weather Forecast Germany differs from an official reading at same spot, the forecast was just off.

## I can't find a suitable location in the text search. What can I do?

Especially when looking for a good forecast location outside of Germany, it is highly recommended tu use the location search provided by your device.

If you do not want to grant any location permissions, you can also enter the geo coordinates manually or share the location from another app (see "*Is there a map available to choose a spot if I don't know the proper names in the vicinity?*" below.)

Some station names are non-intuitive, you might encounter difficulties finding them using the text search.

## Where do the names come from that are offered in searches?

Tiny Weather Forecast Germany uses *WarncellIDs* for the regions offered. These are closely related to the [Amtlicher Gemeindeschlüssel](https://www.destatis.de/DE/Themen/Laender-Regionen/Regionales/Gemeindeverzeichnis/_inhalt.html) (AGS) provided by [destatis](https://www.destatis.de/DE/Home/_inhalt.html). Basically, the WarncellIDs are an extension of the AGS. WarncellIDs also feature human-readable names (e.g. "Landkreis Göttingen"). These names can be used while looking for a weather station. They *do not* refer to the names of weather stations. Once you select a name, depending on your setting, Tiny Weather Forecast Germany will automatically determine the closest weather station or will give you a list of close by stations including their distance to choose from. This distance is derived from the centroid (the center of the area polygon(s)) associated with a given region. It may happen, that a WarncellID has more than one search key associated. E.g. searching for `Insel Helgoland` or `Gemeinde Helgoland` will show a list starting with `Helgoland` at an approximate distance of 0.4 km. Hence the weather station is actually just called `Helgoland`.

*Note*: more than one station will be shown if your search matches a search key. These stations are sorted by increasing distance from the initially searched entity. E.g. searching for `Insel Helgoland` in the above example will also show `Elbmuendung` (a sea area next to Cuxhaven) which is 23.4 km away, `UFS Deutsche Bucht` (an automatized weather station aboard a light vessel in the middle of the German Bight) already 29.3 km away, or `Wangerooge` (one of the East Frisian islands) at a distance of 29.4 km. (And of course many others even further away.) If `Helgoland` is searched however, it matches the station right away, and the app jumps to it immediately without a further selection.

As a rule of thumb, when a name is written in capital letters (e.g. "BERLIN-ALEX."), it is the weather station. All other names help you find the proper weather station.

## Is there a map available to choose a spot if I don't know the proper names in the vicinity?

You can use any application on your device that allows to share coordinates via `geo:`-intents to Tiny Weather Forecast Germany. Most mapping and location applications will allow this.

This also works from a web browser, provided the page in question offers a `geo:` link. [geohack](https://geohack.toolforge.org) is a common service that provides such links as `Geo URI` (e.g. for [Helgoland](https://geohack.toolforge.org/geohack.php?pagename=Helgoland&language=de&params=54.1825_N_7.8852777777778_E_region:DE-SH_type:city(1307))). You may want to note that also Wikipedia links to this service once you click on the geographic coordinates in their web pages. (However, they do not provide a direct `geo:` link, yet.)

## Why does the delete icon next to the location not remove the selected location?

The delete icon works the other way around: it does not remove the currently displayed region but *all other* regions that were selected at some point in the past. The idea of Tiny Weather Forecast Germany is centred around the idea of your usual location and not so much on a list of bookmarks.

It is also implemented this way to quickly delete a presumptive travel history. Think of it as a privacy feature.

## Why aren't all locations in my bookmarks?

When on travel and with the passive location checks in the background enabled, the weather station may switch multiple times before you open the app. To prevent the app from recording a detailed travel history, only locations that applied when you actively opened the app are added to the bookmarks. Please also note that the number of bookmarks is limited to 10.

## How do I delete a location?

Select your new region and hit the clean button next to the regions title. Mind that this will clean *all other* regions, except the one currently displayed.

## Why does the app not update a location? It is in my bookmarks.

Tiny Weather Forecast Germany tries to be very conservative with your download volume. For this reason it only updates the currently displayed region. All other regions in the regions drop down are merely places once visited and do not get any updates.

*Note*: the currently selected region is also the region displayed in any widget added to the home screen.

If you want all regions from the dropdown menu to get updated, select *"Update everything"*.

## How do I set the region to be displayed at the home screen widget?

Just select it as current region in the app. The region displayed in the app and in the widget stay in sync all the time. Any region change in the app is reflected in the widget(s) automatically.

## How can I fetch weather for a different location if I go on travel?

If you want to update a different location e.g. before travelling, select it first and update the data. (If `sync weather` is not set you may do this manually.) You can then revert to your standard location. Tiny Weather Forecast Germany will remove data only once it got invalid over time, but keep all fetched data in it's internal cache.

If you want all regions from the drop down menu to get updated, select *"Update everything"*.

## Why do some coloured polygons show up next to the coasts sometimes?

Those stem from coastal or sea area warnings issued by DWD in their shipping forecasts. The warning areas correspond to the coastal and sea areas in those reports. The definitions of the sea areas can be found in the document "Sturmwarnungen und Seewetterberichte für die Sport- und Küstenschifffahrt" published regularly by DWD or "Wetter- und Warnfunk" updated yearly by the Bundesamt für Seeschifffahrt und Hydrographie (BSH).

*Note* there is a coastal area that stretches along the Elbe from Cuxhaven to Hamburg.

## Which weather model is the app using?

The app uses the *MOSMIX* model provided by Deutscher Wetterdienst (DWD). "The MOSMIX System of Deutscher Wetterdienst optimizes and interprets the computations of the numerical models ICON and IFS (ECMWF) and combines them to statistically optimal weather forecasts." (DWD). This model provides data for almost all common meteorological parameters and uses statistical methods to derive parameters not available in the numerical models. More details can be found at [the MOSMIX page at Deutscher Wetterdienst (DWD)](https://www.dwd.de/EN/research/weatherforecasting/met_applications/nwp_applications/mosmix_application_node.html).

Additionally, Tiny Weather Forecast Germany also includes some of the *DMO* forecast locations available. *DMO* (Direct Model Output) locations provide forecasts based on the numeric ICON13 and ICON6-NEST weather forecast models.

## Can I access textual/specialized weather reports?

Tiny Weather Forecast Germany offers an extensive list of textual weather reports as provided by DWD. Those include short and medium term synoptic reports as well as specialized reports for the coastal regions of Germany, the sea weather bulletin for the North- and Baltic sea and the Mediterranean. Strong wind, gale and storm warnings are available for the German Bight, western and southern Baltic. *Note* Keep in mind that Tiny Weather Forecast Germany uses the data from DWD, so some textual reports are available in German only and the textual reports cover mainly Germany.

*Note* the textual sea and coastal weather reports coincide with those published by DWD via [RTTY radio broadcasts](https://www.dwd.de/EN/specialusers/shipping/broadcast_en/_node.html) but are drawn from the OpenData-server.

## What does wind direction "Beaufort" do? The wind speed still displays in another unit.

Setting the wind direction to Beaufort will display the wind as in a weather map with proper feathering according to the Beaufort scale, but it only affects the symbol used to display the wind direction. To set the unit used for wind speed to Beaufort use the appropriate setting in "Wind speed".

*Hint* setting the wind speed e.g. to knots and the display to `Beaufort` might be a good way to learn the Beaufort scale.

## What does the small arc next to the wind display refer to?

It shows the direction of the wind change during the next `Wind forecast period`. E.g. if the wind comes from the south and there is a quarter of an arc to the right next to it and the `forecast period` is set to 6h the wind will veer from S to E in the next 6 hours.

## When do I get a notification about a weather warning?

First of all, you need to enable this feature in the settings. Second, you need to specify how often the app will sync the weather warnings (see below). Then, you will get notifications about weather warnings issued for the selected location. **The app may not check for warnings when the device is in doze mode, no suitable network is available, you have turned off sync, enabled the battery saver or the data saver**. Also make sure you did not disable/silence the notifications, you can check this in the app info. You will also get no notifications when your device is offline. You may also miss some notifications when you restrict the app to use *un*metered networks only. So do not expect to get woken up in the middle of the night when a weather warning gets issued.

The notifications include weather warnings with a future onset once they get issued and weather warnings that are already ongoing.

You may get weather warnings of a similiar type, e.g. when gusts change into a storm.

Once you have been notified about a warning, you will also get notified about an update regarding this warning. Should the initial warning still be visible in the notification area, it will be canceled in favour of the update. A notification will be also canceled once the warning expires. Already expired weather warnings won't pop up at all.

To remind you about a persistent weather warning, the notification about this weather warning will be repeated after 12 hours.

To be kept aware about current warnings, simply don't swipe them away. They wil automatically get updated and disappear from your notifications drawer once they expire.

## How quickly do I get a weather warning?

In the settings, you can set up how often warnings are synced. The default is every 30 minutes. Please note that the interval specified may have quite an impact on battery drain and data volume use. As a rule of thumb, the warning data that gets downloaded may be about 300 Kb or even more in size when weather conditions are heavy.

To get an immediate and current weather warning status, go to the warnings within the app and hit "update".

## How do I provide a crash log?

The full procedure is in [crash-log.md](crash-log.md). Device logs may include sensitive information; review them before sending.
