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

import android.content.Context;
import android.content.res.Configuration;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** TASK-43: invalid weather host feedback must come from the localized string resource. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class InvalidWeatherHostMessageTest {

    private static final String EN =
            "Invalid weather data host. Only DWD servers are allowed; using the default server.";
    private static final String DE =
            "Ungültiger Wetterdaten-Server. Es sind nur DWD-Server erlaubt; der Standardserver wird verwendet.";

    private static final String[] LOCALES = {
            "values", "values-ar", "values-cs", "values-da", "values-de", "values-es",
            "values-fi", "values-fr", "values-ga", "values-hu", "values-id", "values-it",
            "values-nb-rNO", "values-nl", "values-pl", "values-ru", "values-sv",
            "values-uk", "values-zh-rTW"
    };

    @Test
    public void settingsShowsTheResourceInsteadOfAHardCodedLiteral() throws IOException {
        String settings = read("src/main/java/de/kaffeemitkoffein/tinyweatherforecastgermany/Settings.java");
        assertTrue(settings.contains("Toast.makeText(context,context.getString(R.string.invalid_weather_host_message),Toast.LENGTH_LONG).show();"));
        assertFalse("hard-coded message constant must be removed",
                settings.contains("INVALID_WEATHER_HOST_MESSAGE"));
        assertFalse("English literal must not leak into the UI",
                settings.contains("Invalid weather data host. Only DWD servers"));
    }

    @Test
    public void localizedResourcesResolveToTheExpectedMessages() {
        assertEquals(EN, message(Locale.ENGLISH));
        assertEquals(DE, message(Locale.GERMAN));
    }

    @Test
    public void everyLocaleDefinesTheMessageAndItMatchesTheHostRule() throws IOException {
        for (String locale : LOCALES) {
            assertTrue(locale + " is missing the localized rejection message",
                    read("src/main/res/" + locale + "/strings.xml")
                            .contains("name=\"invalid_weather_host_message\""));
        }
        assertTrue("the message must describe the allowlist", EN.contains("DWD servers"));
        assertTrue("the message must announce the fallback", EN.contains("default server"));
        assertTrue(APIReaders.HttpsUrl.isAllowedHost("opendata.dwd.de"));
        assertTrue(APIReaders.HttpsUrl.isAllowedHost("maps.dwd.de"));
        assertFalse(APIReaders.HttpsUrl.isAllowedHost("http://evil.example"));
        assertFalse(APIReaders.HttpsUrl.isAllowedHost("maps.dwd.de.evil.example"));
    }

    private static String message(Locale locale) {
        Context context = RuntimeEnvironment.getApplication();
        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(locale);
        return context.createConfigurationContext(configuration)
                .getString(R.string.invalid_weather_host_message);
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
