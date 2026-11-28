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
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

/**
 * TASK-62: adapter behind the single action-bar station control. Favourites are pinned
 * at the top and each carries its own 48dp delete affordance; the remaining rows are the
 * full station/area list supplied by StationSearchEngine. Filtering (search on type)
 * is implemented here so typing narrows both groups without losing the pinned order.
 */
public class StationPickerAdapter extends BaseAdapter implements Filterable {

    /** One row: a section divider, a favourite, or a station/area description. */
    public static class Entry {
        public final String description;
        public final Weather.WeatherLocation favorite;
        public final boolean section;

        public Entry(String description, Weather.WeatherLocation favorite) {
            this(description, favorite, false);
        }

        public Entry(String description, Weather.WeatherLocation favorite, boolean section) {
            this.description = description;
            this.favorite = favorite;
            this.section = section;
        }

        public boolean isFavorite() {
            return favorite != null;
        }
    }

    /** The activity asks for confirmation before a favourite is actually removed. */
    public interface DeleteRequest {
        void onDeleteFavorite(Weather.WeatherLocation favorite);
    }

    /** Explicit row click (the popup's text view does not forward OnItemClick reliably). */
    public interface ItemClick {
        void onStationClick(Entry entry, View view);
    }

    /**
     * TASK-97: the active station must come from the live source on every bind. A cached
     * name goes stale when the station is changed in the background or while the field is
     * in text-entry mode, which used to leave a delete button on the active favourite.
     */
    public interface ActiveStationProvider {
        Weather.WeatherLocation getActiveStation();
    }

    private final Context context;
    private final DeleteRequest deleteRequest;
    private ItemClick itemClick;

    public void setItemClick(ItemClick itemClick) {
        this.itemClick = itemClick;
    }
    private final ArrayList<Entry> favouriteEntries = new ArrayList<Entry>();
    private final ArrayList<Entry> stationEntries = new ArrayList<Entry>();
    private ArrayList<Entry> visibleEntries = new ArrayList<Entry>();
    private String activeStationName;
    private ActiveStationProvider activeStationProvider;

    public StationPickerAdapter(Context context,
                                ArrayList<Weather.WeatherLocation> favorites,
                                ArrayList<String> allEntries,
                                String activeStationName,
                                DeleteRequest deleteRequest) {
        this.context = context;
        this.deleteRequest = deleteRequest;
        this.activeStationName = activeStationName;
        // Resolved lazily at bind time, never cached in a field: rotation, filtering and
        // background station changes must all see the station that is active *now*.
        setActiveStationProvider(new ActiveStationProvider() {
            @Override
            public Weather.WeatherLocation getActiveStation() {
                return WeatherSettings.getSetStationLocation(context);
            }
        });
        rebuild(favorites, allEntries, activeStationName);
    }

    public void setActiveStationProvider(ActiveStationProvider activeStationProvider) {
        this.activeStationProvider = activeStationProvider;
    }

    /** Rebuild from the current favourites/stations and the currently active station. */
    public void setData(ArrayList<Weather.WeatherLocation> favorites,
                        ArrayList<String> allEntries,
                        String activeStationName) {
        rebuild(favorites, allEntries, activeStationName);
        notifyDataSetChanged();
    }

    private void rebuild(ArrayList<Weather.WeatherLocation> favorites,
                         ArrayList<String> allEntries,
                         String activeStationName) {
        this.activeStationName = activeStationName;
        favouriteEntries.clear();
        stationEntries.clear();
        if (favorites != null) {
            for (int i = 0; i < favorites.size(); i++) {
                Weather.WeatherLocation favorite = favorites.get(i);
                if (favorite != null) {
                    favouriteEntries.add(new Entry(favorite.getDescription(context), favorite));
                }
            }
        }
        if (allEntries != null) {
            for (int i = 0; i < allEntries.size(); i++) {
                String description = allEntries.get(i);
                if ((description != null) && (!isFavoriteDescription(description))) {
                    stationEntries.add(new Entry(description, null));
                }
            }
        }
        visibleEntries = filterEntries("");
    }

    private boolean isFavoriteDescription(String description) {
        for (int i = 0; i < favouriteEntries.size(); i++) {
            String favouriteDescription = favouriteEntries.get(i).description;
            if ((favouriteDescription != null) && favouriteDescription.equalsIgnoreCase(description)) {
                return true;
            }
            Weather.WeatherLocation favorite = favouriteEntries.get(i).favorite;
            if ((favorite != null) && (favorite.getOriginalDescription() != null) &&
                    favorite.getOriginalDescription().equalsIgnoreCase(description)) {
                return true;
            }
        }
        return false;
    }

    private ArrayList<Entry> filterEntries(String constraint) {
        String query = constraint == null ? "" : constraint.toString().trim();
        ArrayList<Entry> result = new ArrayList<Entry>();
        ArrayList<Entry> matchingFavourites = new ArrayList<Entry>();
        for (int i = 0; i < favouriteEntries.size(); i++) {
            if (matches(favouriteEntries.get(i).description, query)) {
                matchingFavourites.add(favouriteEntries.get(i));
            }
        }
        ArrayList<Entry> matchingStations = new ArrayList<Entry>();
        for (int i = 0; i < stationEntries.size(); i++) {
            if (matches(stationEntries.get(i).description, query)) {
                matchingStations.add(stationEntries.get(i));
            }
        }
        // TASK-62 feedback: visible divider between pinned favourites and results.
        if (matchingFavourites.size() > 0) {
            result.add(new Entry(context.getString(R.string.picker_section_favourites), null, true));
            result.addAll(matchingFavourites);
        }
        if (matchingStations.size() > 0) {
            result.add(new Entry(context.getString(R.string.picker_section_stations), null, true));
            result.addAll(matchingStations);
        }
        // TASK-97 feedback: a filtered empty list must say so instead of leaving the
        // generic completion hint as the only visible content.
        if ((matchingFavourites.size() == 0) && (matchingStations.size() == 0) && (query.length() > 0)) {
            result.add(new Entry(context.getString(R.string.picker_no_results), null, true));
        }
        return result;
    }

    /** Case-insensitive, with the same umlaut/area fallback the old search used. */
    static boolean matches(String description, String query) {
        if ((query == null) || (query.length() == 0)) {
            return true;
        }
        if (description == null) {
            return false;
        }
        String needle = query.toLowerCase(Locale.GERMANY);
        String haystack = description.toLowerCase(Locale.GERMANY);
        if (haystack.contains(needle)) {
            return true;
        }
        if (StationSearchEngine.toUmlaut(haystack).contains(needle)) {
            return true;
        }
        if (StationSearchEngine.toInternationalUmlaut(haystack).contains(needle)) {
            return true;
        }
        return false;
    }

    private boolean isActive(Weather.WeatherLocation favorite) {
        if (favorite == null) {
            return false;
        }
        Weather.WeatherLocation active = activeStationProvider == null
                ? null : activeStationProvider.getActiveStation();
        if (active != null) {
            return sameStation(active, favorite);
        }
        // Legacy callers may only supply the station id. Never fall back to a stale
        // value when a live station is available: that is the bug TASK-97 fixes.
        return (activeStationName != null) && (activeStationName.length() > 0) &&
                activeStationName.equalsIgnoreCase(favorite.getName());
    }

    /** Station id is authoritative; fall back to the description when an id is missing. */
    private static boolean sameStation(Weather.WeatherLocation active, Weather.WeatherLocation favorite) {
        String activeName = active.getName();
        String favoriteName = favorite.getName();
        if ((activeName != null) && (activeName.length() > 0) &&
                (favoriteName != null) && (favoriteName.length() > 0)) {
            return activeName.equalsIgnoreCase(favoriteName);
        }
        String activeDescription = active.getOriginalDescription();
        String favoriteDescription = favorite.getOriginalDescription();
        return (activeDescription != null) && (activeDescription.length() > 0) &&
                activeDescription.equalsIgnoreCase(favoriteDescription);
    }

    /** Synchronous filter publish, also used by unit tests for the typing/filter state. */
    void applyFilter(CharSequence constraint) {
        visibleEntries = filterEntries(constraint == null ? "" : constraint.toString());
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return visibleEntries.size();
    }

    @Override
    public Entry getItem(int position) {
        if ((position < 0) || (position >= visibleEntries.size())) {
            return null;
        }
        return visibleEntries.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        Entry entry = getItem(position);
        return ((entry != null) && entry.section) ? 1 : 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final Entry entry = getItem(position);
        if ((entry != null) && entry.section) {
            View section = convertView;
            if ((section == null) || (section.findViewById(R.id.section_text) == null)) {
                section = LayoutInflater.from(context).inflate(R.layout.station_picker_section, parent, false);
            }
            TextView sectionText = section.findViewById(R.id.section_text);
            sectionText.setText(entry.description);
            section.setEnabled(false);
            section.setClickable(false);
            return section;
        }
        View view = convertView;
        if ((view == null) || (view.findViewById(R.id.dropdown_textitem) == null)) {
            view = LayoutInflater.from(context).inflate(R.layout.station_picker_item, parent, false);
        }
        TextView textView = view.findViewById(R.id.dropdown_textitem);
        // TASK-62 feedback: a star marks every stored favourite at a glance.
        if ((entry != null) && entry.isFavorite()) {
            textView.setText("★ " + entry.description);
        } else {
            textView.setText(entry == null ? "" : entry.description);
        }
        ImageButton delete = view.findViewById(R.id.favorite_delete);
        // The current station is protected while it is active; after another station is
        // selected the adapter is rebuilt and the old one becomes deletable.
        if ((entry != null) && entry.isFavorite() && !isActive(entry.favorite)) {
            delete.setVisibility(View.VISIBLE);
            delete.setContentDescription(context.getString(R.string.favorites_delete_summary,
                    entry.description));
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (deleteRequest != null) {
                        deleteRequest.onDeleteFavorite(entry.favorite);
                    }
                }
            });
        } else {
            delete.setVisibility(View.GONE);
            delete.setOnClickListener(null);
        }
        // Tapping the row text selects the station; the delete button keeps its own
        // click listener and consumes the tap before this one.
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                if (itemClick!=null){
                    itemClick.onStationClick(entry,clicked);
                }
            }
        });
        return view;
    }

    private final Filter filter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            ArrayList<Entry> filtered = filterEntries(constraint == null ? "" : constraint.toString());
            results.values = filtered;
            results.count = filtered.size();
            return results;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void publishResults(CharSequence constraint, FilterResults results) {
            visibleEntries = (ArrayList<Entry>) results.values;
            notifyDataSetChanged();
        }
    };

    @Override
    public Filter getFilter() {
        return filter;
    }
}
