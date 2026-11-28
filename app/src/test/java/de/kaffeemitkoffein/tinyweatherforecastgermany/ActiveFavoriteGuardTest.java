/*
 * This file is part of TinyWeatherForecastGermany.
 *
 * Copyright (c) 2026 Pawel Dube
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package de.kaffeemitkoffein.tinyweatherforecastgermany;

import android.content.Context;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * TASK-97: the active favourite must never expose a delete affordance, in the idle,
 * focused/filtered, stale-state and recreated (rotated) states. Uses real Robolectric
 * view inflation so button visibility and click wiring are checked, not just source text.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ActiveFavoriteGuardTest {

    private Context context;
    private Weather.WeatherLocation active;
    private Weather.WeatherLocation other;
    private Weather.WeatherLocation third;
    private ArrayList<Weather.WeatherLocation> favorites;
    private ArrayList<String> stations;
    private final ArrayList<Weather.WeatherLocation> deleted = new ArrayList<Weather.WeatherLocation>();
    private StationPickerAdapter adapter;
    private Weather.WeatherLocation[] current;

    private static Weather.WeatherLocation location(String name, String description, String alternate) {
        Weather.WeatherLocation result = new Weather.WeatherLocation();
        result.setName(name);
        result.setDescription(description);
        result.setDescriptionAlternate(alternate);
        return result;
    }

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        context.setTheme(R.style.AppTheme_Light);
        active = location("AAA01", "ULM", "Stadt Ulm");
        other = location("BBB02", "OSLO", "Oslo");
        third = location("CCC03", "BERLIN", "Berlin-Mitte");
        favorites = new ArrayList<Weather.WeatherLocation>(Arrays.asList(active, other, third));
        stations = new ArrayList<String>(Arrays.asList("ULM", "OSLO", "BERLIN", "AACHEN"));
        deleted.clear();
        current = new Weather.WeatherLocation[]{active};
        adapter = newAdapter(current);
    }

    private StationPickerAdapter newAdapter(final Weather.WeatherLocation[] activeStation) {
        StationPickerAdapter result = new StationPickerAdapter(context, favorites, stations,
                activeStation[0] == null ? null : activeStation[0].getName(),
                new StationPickerAdapter.DeleteRequest() {
                    @Override
                    public void onDeleteFavorite(Weather.WeatherLocation favorite) {
                        deleted.add(favorite);
                    }
                });
        result.setActiveStationProvider(new StationPickerAdapter.ActiveStationProvider() {
            @Override
            public Weather.WeatherLocation getActiveStation() {
                return activeStation[0];
            }
        });
        return result;
    }

    private int positionOf(StationPickerAdapter picker, Weather.WeatherLocation favorite) {
        for (int i = 0; i < picker.getCount(); i++) {
            StationPickerAdapter.Entry entry = picker.getItem(i);
            if ((entry != null) && (entry.favorite == favorite)) {
                return i;
            }
        }
        return -1;
    }

    private View row(StationPickerAdapter picker, Weather.WeatherLocation favorite) {
        int position = positionOf(picker, favorite);
        assertTrue("favourite row must be present", position >= 0);
        return picker.getView(position, null, new LinearLayout(context));
    }

    private ImageButton delete(View row) {
        return row.findViewById(R.id.favorite_delete);
    }

    @Test
    public void activeRowHasNoDeleteButOtherFavouritesDo() {
        ImageButton activeDelete = delete(row(adapter, active));
        assertNotNull(activeDelete);
        assertEquals(View.GONE, activeDelete.getVisibility());
        activeDelete.performClick();
        assertTrue("the active station must not be deletable", deleted.isEmpty());

        for (Weather.WeatherLocation favourite : new Weather.WeatherLocation[]{other, third}) {
            ImageButton button = delete(row(adapter, favourite));
            assertNotNull(button);
            assertEquals(View.VISIBLE, button.getVisibility());
            assertNotNull(button.getContentDescription());
        }
        delete(row(adapter, other)).performClick();
        assertEquals(1, deleted.size());
        assertEquals(other, deleted.get(0));
    }

    @Test
    public void guardSurvivesFilteringAndTypingMode() {
        // Typing narrows both groups; the active favourite is still the active one.
        adapter.applyFilter("ULM");
        assertEquals(View.GONE, delete(row(adapter, active)).getVisibility());

        // With an empty query the full station section follows the pinned favourites.
        adapter.applyFilter("");
        int stationPosition = -1;
        for (int i = 0; i < adapter.getCount(); i++) {
            StationPickerAdapter.Entry entry = adapter.getItem(i);
            if ((entry != null) && entry.section &&
                    entry.description.equals(context.getString(R.string.picker_section_stations))) {
                stationPosition = i;
            }
        }
        assertTrue("station section must follow the pinned favourites", stationPosition > 0);
        assertTrue("empty/all-query keeps the full station list",
                "AACHEN".equals(adapter.getItem(stationPosition + 1).description));

        // A filter that hides the active row must not leak its delete button elsewhere.
        adapter.applyFilter("OSLO");
        assertEquals(-1, positionOf(adapter, active));
        assertEquals(View.VISIBLE, delete(row(adapter, other)).getVisibility());

        // Clearing the field (focus/tap) restores the whole list with the guard intact.
        adapter.applyFilter("");
        assertEquals(View.GONE, delete(row(adapter, active)).getVisibility());
        assertEquals(View.VISIBLE, delete(row(adapter, other)).getVisibility());
    }

    @Test
    public void staleInstanceCannotExposeTheNewlyActiveFavourite() {
        // Simulate a station changed in the background while this adapter instance and
        // its cached name still belong to the previous station.
        current[0] = third;
        adapter.notifyDataSetChanged();
        assertEquals(View.GONE, delete(row(adapter, third)).getVisibility());
        assertEquals(View.VISIBLE, delete(row(adapter, active)).getVisibility());
        assertEquals(View.VISIBLE, delete(row(adapter, other)).getVisibility());

        // Recreating the adapter (rotation) uses the live station as well.
        StationPickerAdapter recreated = newAdapter(current);
        assertEquals(View.GONE, delete(row(recreated, third)).getVisibility());
        assertEquals(View.VISIBLE, delete(row(recreated, active)).getVisibility());
    }

    @Test
    public void nameOrDescriptionMismatchDoesNotHideTheGuard() {
        // A favourite loaded from an older version may carry no station id; the
        // description must then identify the active station.
        Weather.WeatherLocation legacyActive = location("", "ULM", "Stadt Ulm");
        Weather.WeatherLocation[] activeStation = new Weather.WeatherLocation[]{legacyActive};
        favorites.set(0, legacyActive);
        StationPickerAdapter picker = newAdapter(activeStation);
        assertEquals(View.GONE, delete(row(picker, legacyActive)).getVisibility());
        assertEquals(View.VISIBLE, delete(row(picker, other)).getVisibility());

        // The reverse mismatch (active with an id, favourite without one) is covered too.
        favorites.set(0, active);
        Weather.WeatherLocation[] idOnly = new Weather.WeatherLocation[]{
                location("AAA01", "", "Stadt Ulm")};
        StationPickerAdapter picker2 = newAdapter(idOnly);
        assertEquals(View.GONE, delete(row(picker2, active)).getVisibility());
    }

    @Test
    public void emptyQueryShowsAllStationsAndNoMatchShowsExplicitRow() {
        adapter.applyFilter("");
        boolean stationsSection = false;
        boolean hasAachen = false;
        for (int i = 0; i < adapter.getCount(); i++) {
            StationPickerAdapter.Entry entry = adapter.getItem(i);
            assertNotNull(entry);
            if (entry.section && entry.description.equals(context.getString(R.string.picker_section_stations))) {
                stationsSection = true;
            }
            if ("AACHEN".equals(entry.description)) {
                hasAachen = true;
            }
        }
        assertTrue("empty query must populate the all-stations section", stationsSection);
        assertTrue("station descriptions must not be fabricated", hasAachen);

        adapter.applyFilter("NO-SUCH-STATION-ZZ");
        assertEquals(1, adapter.getCount());
        StationPickerAdapter.Entry empty = adapter.getItem(0);
        assertNotNull(empty);
        assertTrue(empty.section);
        assertEquals(context.getString(R.string.picker_no_results), empty.description);
        View emptyRow = adapter.getView(0, null, new LinearLayout(context));
        assertNotNull(emptyRow.findViewById(R.id.section_text));
        assertNull(emptyRow.findViewById(R.id.favorite_delete));
        TextView text = emptyRow.findViewById(R.id.section_text);
        assertEquals(context.getString(R.string.picker_no_results), text.getText().toString());
        assertFalse(text.isClickable());
    }
}
