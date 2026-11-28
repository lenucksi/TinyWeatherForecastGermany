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

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * TASK-94: real DWD warning data, not synthetic patches or invented colours. The 2017 ZIP is
 * an official DWD high-summer CAP snapshot recovered from the Internet Archive; the 2026 JSON
 * and GeoJSON are the BBK/NINA archive of a real DWD orange warning. Expected values below
 * were measured from those unmodified files (see dwd-cap-real-PROVENANCE.txt).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class DwdRealWarningFixtureTest {

    private static final long POLL_TIME = 1503321321000L; // 2017-08-21T15:55:21Z

    private static InputStream resource(String name) throws Exception {
        InputStream in = DwdRealWarningFixtureTest.class.getResourceAsStream("/fixtures/" + name);
        assertNotNull("missing fixture " + name, in);
        return in;
    }

    private static String text(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static ArrayList<WeatherWarning> summerWarnings(Context context) throws Exception {
        ArrayList<WeatherWarning> result = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(resource("dwd-cap-summer-20170821.zip"))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                result.add(APIReaders.WeatherWarningsRunnable.parseWarning(
                        context, text(zip), POLL_TIME));
            }
        }
        for (WeatherWarning warning : result) {
            warning.initPolygons(context);
        }
        return result;
    }

    @Test
    public void realSummerSnapshotHasFifteenWarningsFourEventTypesAnd48Polygons() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        ArrayList<WeatherWarning> warnings = summerWarnings(context);
        assertEquals(15, warnings.size());

        Set<String> events = new HashSet<>();
        int alert = 0;
        int update = 0;
        int polygons = 0;
        for (WeatherWarning warning : warnings) {
            events.add(warning.event);
            if (warning.isUpdate()) update++; else alert++;
            // The 2017 CAP profile used pure yellow; the current DWD palette uses 255 235 59.
            assertEquals("255 255 0", warning.area_color);
            assertEquals(0xffffff00, warning.getWarningColor());
            assertEquals(WarningProvider.ID_DWD, warning.provider_id);
            if (warning.polygons.size() > 0) {
                assertTrue("WINDBÖEN".equals(warning.event) || "GEWITTER".equals(warning.event));
            }
            polygons += warning.polygonlist.size();
        }
        assertEquals(new HashSet<>(Arrays.asList("WINDBÖEN", "STARKWIND", "GEWITTER", "BÖEN")), events);
        assertEquals(8, alert);
        assertEquals(7, update);
        assertEquals(48, polygons);
    }

    @Test
    public void archivedWarningsAreExpiredNowButWereActiveAtIssueTime() throws Exception {
        ArrayList<WeatherWarning> warnings = summerWarnings(RuntimeEnvironment.getApplication());
        long issueTime = 1503324000000L; // 2017-08-21T17:00:00Z, inside the warning window
        assertTrue(warnings.get(0).getApplicableExpires() > issueTime);
        assertFalse(warnings.get(0).isExpired(issueTime));
        long now = 1795872000000L; // 2026-11-28T16:00:00Z
        for (WeatherWarning warning : warnings) {
            assertTrue("archived warning must not be announced again", warning.isExpired(now));
        }
    }

    @Test
    public void realBbkDwdAlertSuppliesADistinctOrangeColour() throws Exception {
        JSONObject alert = new JSONObject(text(resource("dwd-cap-bbk-20260919.json")));
        assertEquals("dwd.2.49.0.0.276.0.DWD.PVW.1789837260000."
                + "f831dd90-b825-45e6-b453-68d2579831c5.MUL", alert.getString("identifier"));
        assertEquals("Actual", alert.getString("status"));
        assertEquals("Alert", alert.getString("msgType"));
        JSONArray infos = alert.getJSONArray("info");
        assertEquals(8, infos.length());
        String color = null;
        String event = null;
        for (int i = 0; i < infos.length(); i++) {
            JSONObject info = infos.getJSONObject(i);
            JSONArray codes = info.getJSONArray("eventCode");
            for (int j = 0; j < codes.length(); j++) {
                JSONObject code = codes.getJSONObject(j);
                if ("AREA_COLOR".equals(code.getString("valueName"))) {
                    color = code.getString("value");
                }
            }
            if ("de-DE".equals(info.getString("language"))) {
                event = info.getString("event");
            }
        }
        assertEquals("251 140 0", color);
        assertEquals("STURMBÖEN", event);

        WeatherWarning orange = new WeatherWarning();
        orange.area_color = color;
        assertEquals(0xfffb8c00, orange.getWarningColor());

        ArrayList<WeatherWarning> summer = summerWarnings(RuntimeEnvironment.getApplication());
        assertFalse("orange must differ from the archived yellow warnings",
                summer.get(0).getWarningColor() == orange.getWarningColor());
    }

    @Test
    public void combinedCameraBoundsCoverEveryRealSummerPolygon() throws Exception {
        ArrayList<WeatherWarning> warnings = summerWarnings(RuntimeEnvironment.getApplication());
        double[] bounds = WeatherWarningActivity.warningsBounds(warnings);
        assertNotNull(bounds);
        assertEquals(8.276653, bounds[0], 0.00001);
        assertEquals(52.932287, bounds[1], 0.00001);
        assertEquals(14.382656, bounds[2], 0.00001);
        assertEquals(55.044381, bounds[3], 0.00001);
        assertFalse(WeatherWarningActivity.boundsAreDegenerate(bounds));
    }

    @Test
    public void geoJsonConversionUsesRealPolygonsAndTheirRealColors() throws Exception {
        ArrayList<WeatherWarning> warnings = summerWarnings(RuntimeEnvironment.getApplication());
        String geoJson = WeatherWarningActivity.WarningGeoJson.featureCollection(warnings, false);
        JSONObject collection = new JSONObject(geoJson);
        assertEquals("FeatureCollection", collection.getString("type"));
        JSONArray features = collection.getJSONArray("features");
        assertEquals(48, features.length());
        Set<String> colors = new HashSet<>();
        for (int i = 0; i < features.length(); i++) {
            JSONObject feature = features.getJSONObject(i);
            assertEquals("Feature", feature.getString("type"));
            assertEquals("Polygon", feature.getJSONObject("geometry").getString("type"));
            colors.add(feature.getJSONObject("properties").getString("color"));
        }
        assertEquals(new HashSet<>(Arrays.asList("#FFFF00")), colors);
    }

    @Test
    public void realBbkGeometryIsAUsablePolygon() throws Exception {
        JSONObject geo = new JSONObject(text(resource("dwd-cap-bbk-20260919.geojson")));
        assertEquals("FeatureCollection", geo.getString("type"));
        JSONArray features = geo.getJSONArray("features");
        assertTrue(features.length() > 0);
        JSONObject first = features.getJSONObject(0);
        assertEquals("Polygon", first.getJSONObject("geometry").getString("type"));
        JSONArray ring = first.getJSONObject("geometry").getJSONArray("coordinates").getJSONArray(0);
        assertTrue("real geometry ring must be closed", ring.length() >= 4);
        JSONArray p0 = ring.getJSONArray(0);
        JSONArray last = ring.getJSONArray(ring.length() - 1);
        assertEquals(p0.getDouble(0), last.getDouble(0), 0.000001);
        assertEquals(p0.getDouble(1), last.getDouble(1), 0.000001);
    }
}
