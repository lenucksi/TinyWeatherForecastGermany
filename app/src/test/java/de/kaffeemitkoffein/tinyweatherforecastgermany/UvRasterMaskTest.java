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

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** TASK-93: real DWD UV frames plus the real DWD Germany mask, no synthetic patches. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class UvRasterMaskTest {

    private static Bitmap bitmap(String name) throws Exception {
        try (InputStream in = UvRasterMaskTest.class.getResourceAsStream("/fixtures/" + name)) {
            assertNotNull("missing fixture " + name, in);
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            assertNotNull("cannot decode " + name, bitmap);
            return bitmap;
        }
    }

    private static int[] pixels(Bitmap bitmap) {
        int[] result = new int[bitmap.getWidth() * bitmap.getHeight()];
        bitmap.getPixels(result, 0, bitmap.getWidth(), 0, 0,
                bitmap.getWidth(), bitmap.getHeight());
        return result;
    }

    @Test
    public void germanyMaskMarksExactlyTheOutsidePixels() throws Exception {
        Bitmap mask = bitmap("warngebiete_de_mask.png");
        assertEquals(622, mask.getWidth());
        assertEquals(844, mask.getHeight());
        boolean[] outside = UvRasterMask.outsideGermany(pixels(mask), 622, 844);
        int outsideCount = 0;
        for (boolean value : outside) {
            if (value) outsideCount++;
        }
        assertEquals(177825, outsideCount);
        assertTrue("border is outside", outside[0]);
        assertTrue("Hamburg is inside Germany", !outside[163 * 622 + 279]);
    }

    @Test
    public void blackZeroStepStaysOpaqueWhileOutsideAndWhiteNoDataBecomeTransparent() throws Exception {
        Bitmap uv = bitmap("uvi-cl-real-20261128.png");
        Bitmap mask = bitmap("warngebiete_de_mask.png");
        boolean[] outside = UvRasterMask.outsideGermany(pixels(mask), 622, 844);
        int[] prepared = UvRasterMask.apply(pixels(uv), outside, 622, 844, null);

        assertEquals(0xff000000, prepared[163 * 622 + 279]);   // Hamburg, valid UV 0
        assertEquals(0xff4eb400, prepared[275 * 622 + 510]);   // Berlin, valid UV 1
        assertEquals(UvRasterMask.TRANSPARENT, prepared[0]);    // outside Germany
    }

    @Test
    public void realAllWhiteNoDataFrameIsFullyTransparent() throws Exception {
        Bitmap uv = bitmap("uvi-cl-real-20261201.png");
        int[] prepared = UvRasterMask.apply(pixels(uv), null, 622, 844, null);
        for (int argb : prepared) {
            assertEquals(UvRasterMask.TRANSPARENT, argb);
        }
    }

    @Test
    public void blackIsNotMistakenForNoData() throws Exception {
        Bitmap uv = bitmap("uvi-cl-real-20261130.png");
        int[] prepared = UvRasterMask.apply(pixels(uv), null, 622, 844, null);
        int black = 0;
        for (int argb : prepared) {
            if (argb == 0xff000000) black++;
        }
        assertEquals(313574, black);
    }
}
