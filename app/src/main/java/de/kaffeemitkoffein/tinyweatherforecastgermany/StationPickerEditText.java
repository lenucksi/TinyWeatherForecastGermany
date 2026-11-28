/*
 * This file is part of TinyWeatherForecastGermany.
 *
 * Copyright (c) 2026 Pawel Dube
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package de.kaffeemitkoffein.tinyweatherforecastgermany;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.AutoCompleteTextView;

/**
 * TASK-62: AutoCompleteTextView copies the selected adapter item into the field via
 * convertSelectionToString(). The picker adapter yields Entry objects, so the default
 * implementation would show "StationPickerAdapter$Entry@...". Show the station name.
 */
public class StationPickerEditText extends AutoCompleteTextView {

    public StationPickerEditText(Context context) {
        super(context);
    }

    public StationPickerEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public StationPickerEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public CharSequence convertSelectionToString(Object selectedItem) {
        if (selectedItem instanceof StationPickerAdapter.Entry) {
            return ((StationPickerAdapter.Entry) selectedItem).description;
        }
        return super.convertSelectionToString(selectedItem);
    }
}
