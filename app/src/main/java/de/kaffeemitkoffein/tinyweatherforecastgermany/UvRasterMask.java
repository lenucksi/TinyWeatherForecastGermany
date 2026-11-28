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

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * TASK-93/92: pure-Java raster helpers for the UV overlay.
 *
 * The DWD legend establishes that 0xff000000 is a valid UV index 0 step, so it must stay
 * opaque. Real no-data frames from the same WMS deliver plain white pixels (0xffffffff).
 * The Germany mask is DWD's Warngebiete_Bundeslaender PNG: white inside and outside the
 * country, separated by grey borders. Flooding from all four edges therefore marks the
 * outside; the interior remains available for the UV raster.
 */
public final class UvRasterMask {

    public static final int TRANSPARENT = 0x00000000;
    public static final int WHITE = 0xffffffff;

    private UvRasterMask() {
    }

    private static boolean whiteish(int argb) {
        if (((argb >> 24) & 0xff) < 250) {
            return false;
        }
        return (argb & 0xff) >= 250 && ((argb >> 8) & 0xff) >= 250
                && ((argb >> 16) & 0xff) >= 250;
    }

    /** True for each mask pixel reachable from the image border through white-ish pixels. */
    public static boolean[] outsideGermany(int[] maskArgb, int width, int height) {
        boolean[] outside = new boolean[width * height];
        if (maskArgb == null || width <= 0 || height <= 0 || maskArgb.length < width * height) {
            return outside;
        }
        Deque<Integer> queue = new ArrayDeque<>();
        for (int x = 0; x < width; x++) {
            enqueue(maskArgb, width, height, outside, queue, x, 0);
            enqueue(maskArgb, width, height, outside, queue, x, height - 1);
        }
        for (int y = 0; y < height; y++) {
            enqueue(maskArgb, width, height, outside, queue, 0, y);
            enqueue(maskArgb, width, height, outside, queue, width - 1, y);
        }
        while (!queue.isEmpty()) {
            int index = queue.removeFirst();
            int x = index % width;
            int y = index / width;
            enqueue(maskArgb, width, height, outside, queue, x + 1, y);
            enqueue(maskArgb, width, height, outside, queue, x - 1, y);
            enqueue(maskArgb, width, height, outside, queue, x, y + 1);
            enqueue(maskArgb, width, height, outside, queue, x, y - 1);
        }
        return outside;
    }

    private static void enqueue(int[] maskArgb, int width, int height,
                                boolean[] outside, Deque<Integer> queue, int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }
        int index = y * width + x;
        if (!outside[index] && whiteish(maskArgb[index])) {
            outside[index] = true;
            queue.addLast(index);
        }
    }

    /**
     * Returns a new ARGB array: no-data colours and pixels outside Germany become transparent,
     * everything else (including the legitimate black UV 0 step) is copied verbatim.
     */
    public static int[] apply(int[] uvArgb, boolean[] outside, int width, int height,
                              Set<Integer> noDataColors) {
        int[] result = new int[width * height];
        if (uvArgb == null || uvArgb.length < result.length) {
            return result;
        }
        Set<Integer> noData = noDataColors == null
                ? new HashSet<>(Arrays.asList(WHITE)) : noDataColors;
        for (int i = 0; i < result.length; i++) {
            result[i] = ((outside != null && i < outside.length && outside[i])
                    || noData.contains(uvArgb[i])) ? TRANSPARENT : uvArgb[i];
        }
        return result;
    }
}
