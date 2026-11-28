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
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package de.kaffeemitkoffein.tinyweatherforecastgermany;

import android.graphics.Bitmap;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * TASK-85: the legacy static-map radar overlay must never be dereferenced while it is null,
 * and the vector-mode compact caption must keep showing the frame time next to the counter.
 * The first three tests exercise the real lazy-initialisation guard with Robolectric bitmaps;
 * the remaining tests pin the UI wiring (no Activity lifecycle is started in either case).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class LegacyRadarBitmapGuardTest {

    private static WeatherWarningActivity activity(){
        // get() only constructs the Activity; no onCreate/onStart side effects.
        return Robolectric.buildActivity(WeatherWarningActivity.class).get();
    }

    @Test
    public void noBaseMapDegradesWithoutCreatingAnOverlay(){
        WeatherWarningActivity activity = activity();
        activity.germanyBitmap = null;
        activity.radarBitmap = null;
        assertFalse("no base map means nothing can be painted",activity.ensureLegacyRadarBitmap());
        assertNull("a failed decode must not leave a half-created overlay",activity.radarBitmap);
    }

    @Test
    public void overlayIsLazilyCreatedFromBaseMapAndReused(){
        WeatherWarningActivity activity = activity();
        Bitmap base = Bitmap.createBitmap(12,9,Bitmap.Config.ARGB_8888);
        activity.germanyBitmap = base;
        activity.radarBitmap = null;
        assertTrue(activity.ensureLegacyRadarBitmap());
        assertNotNull(activity.radarBitmap);
        assertTrue("overlay must be mutable for eraseColor/Canvas",activity.radarBitmap.isMutable());
        assertEquals(12,activity.radarBitmap.getWidth());
        assertEquals(9,activity.radarBitmap.getHeight());
        assertEquals(12f,WeatherWarningActivity.MAP_PIXEL_WIDTH,0f);
        assertEquals(9f,WeatherWarningActivity.MAP_PIXEL_HEIGHT,0f);
        Bitmap created = activity.radarBitmap;
        assertTrue("guard is idempotent",activity.ensureLegacyRadarBitmap());
        assertSame(created,activity.radarBitmap);
    }

    @Test
    public void existingOverlayIsKeptAsIs(){
        WeatherWarningActivity activity = activity();
        Bitmap existing = Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);
        activity.germanyBitmap = null;
        activity.radarBitmap = existing;
        assertTrue(activity.ensureLegacyRadarBitmap());
        assertSame(existing,activity.radarBitmap);
    }

    @Test
    public void drawRadarSlideGuardsBeforeItErasesTheOverlay() throws Exception {
        String draw = between(read("app/src/main/java/de/kaffeemitkoffein/tinyweatherforecastgermany/WeatherWarningActivity.java"),
                "private void drawRadarSlide(final int count){","private void drawMapBitmap()");
        int guard = draw.indexOf("ensureLegacyRadarBitmap()");
        int erase = draw.indexOf("radarBitmap.eraseColor");
        assertTrue("drawRadarSlide must call the guard",guard>=0);
        assertTrue("eraseColor must run only after the guard",erase>guard);
        assertTrue(draw.contains("if (!ensureLegacyRadarBitmap())"));
        assertTrue(draw.contains("updateRainSeekBar(count)"));
        // The caption and counter are still driven by the requested frame on the guarded path.
        assertTrue(draw.contains("updateRainFrameText(count)"));
        assertTrue(draw.contains("updateSlideTimeText(count)"));
        // The legacy drawing path is still intact (vector mode does not use this bitmap).
        assertTrue(draw.contains("Canvas radarCanvas = new Canvas(radarBitmap)"));
    }

    @Test
    public void vectorCaptionShowsTheFrameTimeNextToTheCounter() throws Exception {
        String activitySource = read("app/src/main/java/de/kaffeemitkoffein/tinyweatherforecastgermany/WeatherWarningActivity.java");
        // Direct vector callers sync both captions, so the time can never lag the counter.
        String vector = between(activitySource,"private void applyVectorRadarFrame(final int count){",
                "private void removeVectorRadarLayer()");
        assertTrue(vector.contains("updateRainFrameText(count)"));
        assertTrue(vector.contains("updateSlideTimeText(count)"));
        String caption = between(activitySource,"public void updateSlideTimeText(final int frame){",
                "private int resolveThemeColor(int attribute){");
        assertTrue(caption.contains("SimpleDateFormat(\"HH:mm\""));
        assertTrue(caption.contains("isSameLocalDay"));
        assertTrue(caption.contains("dd.MM. HH:mm"));
        assertTrue(caption.contains("rainSlideTime.setText(radartime)"));
        assertTrue(caption.contains("rainSlideTimelineTime.setText(radartime)"));
        // Vector mode hides only the legacy mapinfo band, not the compact caption row.
        assertTrue(activitySource.contains("setVectorViewVisibility(R.id.warningactivity_mapinfo_container,View.GONE)"));
        for (String path : new String[]{
                "app/src/main/res/layout/activity_weatherwarning.xml",
                "app/src/main/res/layout-w600dp-land/activity_weatherwarning.xml"}){
            String layout = read(path);
            assertTrue(path+" needs the time label",layout.contains("@+id/warningactivity_rainslidetimeline_time"));
            assertTrue(path+" needs the frame counter",layout.contains("@+id/warningactivity_rainslideframe"));
            int row = layout.indexOf("@+id/warningactivity_rainslidecaption");
            int time = layout.indexOf("@+id/warningactivity_rainslidetimeline_time");
            int frame = layout.indexOf("@+id/warningactivity_rainslideframe");
            assertTrue(path+" time and counter must be in the caption row",
                    (row>=0) && (time>row) && (frame>time));
        }
    }

    private static String between(String source, String start, String end){
        int from = source.indexOf(start);
        int to = source.indexOf(end,from);
        assertTrue("missing block "+start+" .. "+end,(from>=0) && (to>from));
        return source.substring(from,to);
    }

    private static String read(String path) throws Exception {
        File file = new File(path);
        if (!file.isFile()){
            // Tests are also run from the primary checkout against a worktree source tree.
            file = new File(path.substring("app/".length()));
        }
        assertTrue("missing source file: "+path,file.isFile());
        return new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8);
    }
}
