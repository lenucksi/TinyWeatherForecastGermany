/*
 * This file is part of TinyWeatherForecastGermany.
 *
 * Copyright (c) 2026 Pawel Dube
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package de.kaffeemitkoffein.tinyweatherforecastgermany;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * TASK-62 static guards for the unified action-bar station control. Pure JUnit: these
 * checks read the sources so they also cover layouts/qualifiers not exercised on the JVM.
 */
public class UnifiedStationPickerTest {

    private static final String SRC = "src/main/java/de/kaffeemitkoffein/tinyweatherforecastgermany/";

    private static String read(String relativePath) throws IOException {
        File file = new File(relativePath);
        if (!file.isFile()) {
            file = new File("app", relativePath);
        }
        if (!file.isFile()) {
            fail("source file not found: " + relativePath);
        }
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    private static String lineContaining(String source, String token) {
        for (String line : source.split("\\r?\\n")) {
            if (line.contains(token)) {
                return line;
            }
        }
        return "";
    }

    @Test
    public void favouritesHavePerItemRemovalWithCapAndDedup() throws IOException {
        String favorites = read(SRC + "StationFavorites.java");
        assertTrue("per-item removal must exist",
                favorites.contains("public void removeFavorite(Weather.WeatherLocation favorite)"));
        int method = favorites.indexOf("public void removeFavorite(");
        String body = favorites.substring(method, favorites.indexOf("\n    }", method));
        assertTrue("removal must reuse the capped/deduped save path",
                body.contains("saveFavorites(context,newFavorites)"));
        assertTrue("removal must match by station id", body.contains("getName()"));

        String main = read(SRC + "MainActivity.java");
        assertFalse("bulk delete control must be gone", main.contains("R.id.main_reset_favorites"));
        assertFalse("bulk delete handler must be gone", main.contains("clearFavorites()"));
        assertTrue("per-item delete must be wired", main.contains("onDeleteFavorite"));
        assertTrue("per-item delete must ask for confirmation",
                main.contains("R.string.favorites_delete_summary,stationName"));
    }

    @Test
    public void dropdownPinsFavouritesAndProtectsTheActiveOne() throws IOException {
        String adapter = read(SRC + "StationPickerAdapter.java");
        assertTrue("filtering keeps search-on-type", adapter.contains("extends BaseAdapter implements Filterable"));
        int filter = adapter.indexOf("private ArrayList<Entry> filterEntries(");
        int favouriteLoop = adapter.indexOf("favouriteEntries.get(i)", filter);
        int stationLoop = adapter.indexOf("stationEntries.get(i)", filter);
        assertTrue("favourites must be filtered first", favouriteLoop > 0 && stationLoop > favouriteLoop);
        assertTrue("each favourite gets its own delete button",
                adapter.contains("R.id.favorite_delete"));
        assertTrue("delete button is named with the station",
                adapter.contains("getResources().getString") || adapter.contains("context.getString"));
        assertTrue("delete uses the confirmation string",
                adapter.contains("R.string.favorites_delete_summary"));
        assertTrue("currently active station is protected",
                adapter.contains("!isActive(entry.favorite)"));

        String row = read("src/main/res/layout/station_picker_item.xml");
        assertTrue("48dp delete target", row.contains("android:id=\"@+id/favorite_delete\"")
                && row.contains("android:layout_width=\"48dp\"")
                && row.contains("android:minHeight=\"48dp\""));
    }

    @Test
    public void englishAndGermanNameTheStationInTheConfirmation() throws IOException {
        String english = read("src/main/res/values/strings.xml");
        String german = read("src/main/res/values-de/strings.xml");
        for (String source : new String[]{english, german}) {
            String confirmation = lineContaining(source, "name=\"favorites_delete_summary\"");
            assertTrue("per-item confirmation missing", confirmation.contains("%1$s"));
            assertTrue("confirmation must say favourites", confirmation.toLowerCase().contains("favorit"));
        }
        assertFalse("no duplicated Enter-place caption in the field",
                lineContaining(english, "name=\"actionbar_textinput_title\"").contains("Enter place here"));
        assertTrue("field uses a real hint",
                read("src/main/res/layout/actionbar.xml").contains("android:hint="));
        assertTrue("English favourites section", english.contains("name=\"picker_section_favourites\""));
        assertTrue("German favourites section", german.contains("name=\"picker_section_favourites\""));
    }

    @Test
    public void actionBarIsTheSingleStationControl() throws IOException {
        String actionBar = read("src/main/res/layout/actionbar.xml");
        assertFalse("no magnifier icon", actionBar.contains("actionbar_search_icon"));
        assertFalse("no separate caption label", actionBar.contains("@+id/actionbar_text\""));
        assertTrue("AutoCompleteTextView is the control",
                actionBar.contains("StationPickerEditText")
                        && actionBar.contains("@+id/actionbar_textview"));
        assertTrue("chevron shows the dropdown affordance",
                actionBar.contains("?attr/ic_keyboard_arrow_down"));
        String main = read(SRC + "MainActivity.java");
        assertTrue("current station is displayed", main.contains("private void showCurrentStation()"));
        assertTrue("distinct station colour", main.contains("ForegroundColorSpan(color)"));
        assertTrue("selection is by click", main.contains("setOnItemClickListener(clickListener)"));
        assertTrue("row text taps select too",
                read(SRC + "StationPickerAdapter.java").contains("setItemClick(")
                        && main.contains("onStationClick"));
        assertFalse("no magnifier wiring", main.contains("findViewById(R.id.actionbar_search_icon)"));
    }

    @Test
    public void feedbackDetailsArePresent() throws IOException {
        String adapter = read(SRC + "StationPickerAdapter.java");
        assertTrue("favourites need a visible section divider",
                adapter.contains("R.string.picker_section_favourites"));
        assertTrue("results need a visible section divider",
                adapter.contains("R.string.picker_section_stations"));
        assertTrue("favourites need a star prefix", adapter.contains("\"★ \""));
        assertTrue("section rows are not selectable",
                adapter.contains("entry.section") && adapter.contains("getViewTypeCount"));
        String sectionRow = read("src/main/res/layout/station_picker_section.xml");
        assertTrue("section header is a 48dp row", sectionRow.contains("android:minHeight=\"48dp\""));

        String main = read(SRC + "MainActivity.java");
        assertTrue("field text is measured to fit", main.contains("measureText("));
        assertTrue("field text size is fitted and clamped",
                main.contains("paint.measureText(content)<=target") && main.contains("maxSp"));
        for (String layout : new String[]{"src/main/res/layout/activity_main.xml",
                "src/main/res/layout-w600dp-land/activity_main.xml"}) {
            assertTrue(layout + ": header row needs breathing room before the chart",
                    read(layout).contains("android:layout_marginTop=\"8dp\""));
        }
        String styles = read("src/main/res/values/styles.xml");
        assertTrue("compact action buttons keep 48dp targets",
                styles.contains("name=\"CompactActionButton\"")
                        && styles.contains("android:minWidth\">48dp"));
    }

    @Test
    public void selectingARowStillSwitchesAndPrependsAFavourite() throws IOException {
        String main = read(SRC + "MainActivity.java");
        assertTrue("favourite row selection switches station",
                main.contains("newWeatherRegionSelected(entry.favorite)"));
        assertTrue("station/area row selection still works",
                main.contains("selectStationFromDescription(entry.description,view)"));
        assertTrue("selection prepends a favourite", main.contains("stationFavorites.addFavorite(weatherLocation)"));
        assertTrue("programmatic updates cannot select (user_touched_spinner equivalent)",
                main.contains("programmaticPickerUpdate"));
        assertTrue("async suggestions still append", main.contains("public void newEntries(ArrayList<String> newEntries)"));
        assertTrue("old guard class is preserved", main.contains("public static class SpinnerListener"));
    }
}
