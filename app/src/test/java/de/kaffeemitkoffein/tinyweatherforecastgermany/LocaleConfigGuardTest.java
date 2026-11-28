/**
 * This file is part of TinyWeatherForecastGermany.
 *
 * Copyright (c) 2026 Pawel Dube
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package de.kaffeemitkoffein.tinyweatherforecastgermany;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * TASK-44: values-ar exists, but the in-app (per-app) locale picker is driven by
 * android:localeConfig -> @xml/locales_config. A translation that is absent from that file
 * cannot be selected by the user. Guard the config so every shipped locale stays selectable.
 * Pure JUnit: this inspects source resources, it needs no Android runtime.
 */
public class LocaleConfigGuardTest {

    /** Locales already listed before Arabic was added; kept verbatim so none regress. */
    private static final List<String> EXPECTED = Arrays.asList(
            "ar", "cs", "da", "de", "es", "fi", "fr", "ga", "hu", "in", "it",
            "nb-rNO", "nl", "pl", "ru", "sv", "uk", "zh-rTW");

    /** Config locale tag -> resource folder suffix (Indonesian uses the legacy "in" tag). */
    private static final String RESOURCE_SUFFIX = "in";

    private static final Pattern LOCALE_TAG =
            Pattern.compile("<locale\\s+android:name=\"([^\"]+)\"\\s*/>");

    @Test
    public void localeConfigListsArabic() throws IOException {
        assertTrue("Arabic (values-ar) must be selectable in the in-app locale picker",
                localeTags().contains("ar"));
    }

    @Test
    public void localeConfigKeepsEveryExistingLocale() throws IOException {
        List<String> tags = localeTags();
        assertEquals("leave the pre-existing locale list intact (plus the new ar entry)",
                EXPECTED, tags);
        assertEquals("no duplicate locale entries", EXPECTED.size(), new java.util.HashSet<>(tags).size());
    }

    @Test
    public void localeConfigIsAlphabeticallySorted() throws IOException {
        List<String> sorted = new ArrayList<>(localeTags());
        java.util.Collections.sort(sorted);
        assertEquals("keep the locale list alphabetical for reviewability", sorted, localeTags());
    }

    @Test
    public void everyConfiguredLocaleHasStringResources() throws IOException {
        for (String tag : localeTags()) {
            String folder = tag.equals(RESOURCE_SUFFIX) ? "id" : tag;
            assertTrue("missing strings.xml for configured locale " + tag,
                    new File("src/main/res/values-" + folder + "/strings.xml").isFile()
                            || new File("app/src/main/res/values-" + folder + "/strings.xml").isFile());
        }
    }

    @Test
    public void manifestExposesLocaleConfigAndEnablesRtl() throws IOException {
        String manifest = read("src/main/AndroidManifest.xml");
        assertTrue("locale picker must read @xml/locales_config",
                manifest.contains("android:localeConfig=\"@xml/locales_config\""));
        assertTrue("RTL is required for the Arabic layout",
                manifest.contains("android:supportsRtl=\"true\""));
        assertFalse("RTL must not be disabled",
                manifest.contains("android:supportsRtl=\"false\""));
    }

    private static List<String> localeTags() throws IOException {
        Matcher matcher = LOCALE_TAG.matcher(read("src/main/res/xml/locales_config.xml"));
        List<String> tags = new ArrayList<>();
        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
        assertFalse("could not parse any locale from locales_config.xml", tags.isEmpty());
        return tags;
    }

    private static String read(String path) throws IOException {
        for (String candidate : new String[]{path, "app/" + path}) {
            File file = new File(candidate);
            if (file.isFile()) {
                return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            }
        }
        fail("file not found: " + path);
        return null;
    }
}
