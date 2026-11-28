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
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * TASK-46 + TASK-62: the header row is now the chart legend button (left) and the
 * last-update block (right). The former Region label, in-page spinner and bulk-delete X
 * were removed. Long localized strings (including pseudo-locales) must not make the two
 * remaining views overlap, in either direction. Start/end anchors keep this mirrored in RTL.
 */
public class MainHeaderOverlapGuardTest {

    private static final String ANDROID = "http://schemas.android.com/apk/res/android";

    private static final String[] MAIN_LAYOUTS = {
            "src/main/res/layout/activity_main.xml",
            "src/main/res/layout-w600dp-land/activity_main.xml"
    };

    private static final String[] REMOVED_IDS = {
            "main_selectstation_text", "main_spinner_linearlayout", "stations_spinner",
            "main_reset_favorites"
    };

    @Test
    public void legendButtonAnchorsHeaderStartAndInfoBlockEndsWhereItStarts() throws Exception {
        for (String path : MAIN_LAYOUTS) {
            Element legend = viewWithId(path, "main_overviewchart_legend");
            assertEquals(path, "48dp", attr(legend, "layout_width"));
            assertEquals(path, "48dp", attr(legend, "layout_height"));
            assertEquals(path, "true", attr(legend, "layout_alignParentStart"));
            assertEquals(path, "@string/legend_open", attr(legend, "contentDescription"));
            Element info = viewWithId(path, "main_infotext_layout");
            assertEquals(path, "@id/main_overviewchart_legend", attr(info, "layout_toEndOf"));
        }
    }

    @Test
    public void infoBlockAndItsTextsAreAnchoredToParentEnd() throws Exception {
        for (String path : MAIN_LAYOUTS) {
            Element info = viewWithId(path, "main_infotext_layout");
            assertEquals(path, "true", attr(info, "layout_alignParentEnd"));
            for (String id : new String[]{"main_update_time", "main_station_geo"}) {
                Element text = viewWithId(path, id);
                assertEquals(path + ": " + id, "true", attr(text, "layout_alignParentEnd"));
                assertFalse(path + ": " + id + " must not use the non-mirrored right anchor",
                        "true".equals(attr(text, "layout_alignParentRight")));
            }
        }
    }

    @Test
    public void headerUsesOnlyDirectionAgnosticAnchors() throws Exception {
        for (String path : MAIN_LAYOUTS) {
            for (String id : new String[]{"main_overviewchart_legend", "main_infotext_layout",
                    "main_update_time", "main_station_geo"}) {
                Element view = viewWithId(path, id);
                assertFalse(path + ": " + id + " must not use alignParentLeft",
                        "true".equals(attr(view, "layout_alignParentLeft")));
                assertFalse(path + ": " + id + " must not use alignParentRight",
                        "true".equals(attr(view, "layout_alignParentRight")));
            }
        }
    }

    @Test
    public void removedPickerViewsAreGoneFromBothLayouts() throws Exception {
        for (String path : MAIN_LAYOUTS) {
            for (String id : REMOVED_IDS) {
                assertNull(path + ": removed view still present: " + id, findView(path, id));
            }
        }
    }

    @Test
    public void chartAnchorsToHeaderRow() throws Exception {
        String[] expected = {"@id/main_infotext_layout", "@id/main_top_container"};
        for (int i = 0; i < MAIN_LAYOUTS.length; i++) {
            Element chart = viewWithId(MAIN_LAYOUTS[i], "main_overview_chart");
            assertEquals(MAIN_LAYOUTS[i], expected[i], attr(chart, "layout_below"));
        }
    }

    private static Element findView(String path, String viewId) throws Exception {
        for (Element view : elements(path)) {
            if (viewId.equals(id(view))) {
                return view;
            }
        }
        return null;
    }

    private static Element viewWithId(String path, String viewId) throws Exception {
        Element view = findView(path, viewId);
        if (view == null) {
            throw new AssertionError(path + ": no view with id " + viewId);
        }
        return view;
    }

    private static List<Element> elements(String path) throws Exception {
        List<Element> result = new ArrayList<Element>();
        NodeList all = parse(path).getElementsByTagName("*");
        for (int i = 0; i < all.getLength(); i++) {
            result.add((Element) all.item(i));
        }
        return result;
    }

    private static Document parse(String path) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        return factory.newDocumentBuilder().parse(new File(path));
    }

    private static String id(Element element) {
        String value = attr(element, "id");
        return value == null ? null : value.replace("@+id/", "").replace("@id/", "");
    }

    private static String attr(Element element, String name) {
        if (!element.hasAttributeNS(ANDROID, name)) {
            return null;
        }
        return element.getAttributeNS(ANDROID, name);
    }
}
