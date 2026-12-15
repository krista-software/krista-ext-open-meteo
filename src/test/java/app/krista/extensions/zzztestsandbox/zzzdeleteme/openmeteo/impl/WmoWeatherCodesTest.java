package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The WMO lookup table, including the behaviour for codes the official table does not list. */
class WmoWeatherCodesTest {

    @Test
    void describesEveryDocumentedCode() {
        assertEquals("Clear sky", WmoWeatherCodes.describe(0));
        assertEquals("Mainly clear", WmoWeatherCodes.describe(1));
        assertEquals("Partly cloudy", WmoWeatherCodes.describe(2));
        assertEquals("Overcast", WmoWeatherCodes.describe(3));
        assertEquals("Fog", WmoWeatherCodes.describe(45));
        assertEquals("Depositing rime fog", WmoWeatherCodes.describe(48));
        assertEquals("Light drizzle", WmoWeatherCodes.describe(51));
        assertEquals("Moderate drizzle", WmoWeatherCodes.describe(53));
        assertEquals("Dense drizzle", WmoWeatherCodes.describe(55));
        assertEquals("Light freezing drizzle", WmoWeatherCodes.describe(56));
        assertEquals("Dense freezing drizzle", WmoWeatherCodes.describe(57));
        assertEquals("Slight rain", WmoWeatherCodes.describe(61));
        assertEquals("Moderate rain", WmoWeatherCodes.describe(63));
        assertEquals("Heavy rain", WmoWeatherCodes.describe(65));
        assertEquals("Light freezing rain", WmoWeatherCodes.describe(66));
        assertEquals("Heavy freezing rain", WmoWeatherCodes.describe(67));
        assertEquals("Slight snow fall", WmoWeatherCodes.describe(71));
        assertEquals("Moderate snow fall", WmoWeatherCodes.describe(73));
        assertEquals("Heavy snow fall", WmoWeatherCodes.describe(75));
        assertEquals("Snow grains", WmoWeatherCodes.describe(77));
        assertEquals("Slight rain showers", WmoWeatherCodes.describe(80));
        assertEquals("Moderate rain showers", WmoWeatherCodes.describe(81));
        assertEquals("Violent rain showers", WmoWeatherCodes.describe(82));
        assertEquals("Slight snow showers", WmoWeatherCodes.describe(85));
        assertEquals("Heavy snow showers", WmoWeatherCodes.describe(86));
        assertEquals("Thunderstorm", WmoWeatherCodes.describe(95));
        assertEquals("Thunderstorm with slight hail", WmoWeatherCodes.describe(96));
        assertEquals("Thunderstorm with heavy hail", WmoWeatherCodes.describe(99));
    }

    @Test
    void tableHoldsExactlyTheTwentyEightOfficialCodes() {
        assertEquals(28, WmoWeatherCodes.table().size());
    }

    @Test
    void unlistedCodeFallsBackToUnknownWithTheRawCode() {
        assertEquals("Unknown (code 42)", WmoWeatherCodes.describe(42));
        assertEquals("Unknown (code -1)", WmoWeatherCodes.describe(-1));
        assertEquals("Unknown (code 100)", WmoWeatherCodes.describe(100));
    }

    @Test
    void missingCodeDescribesAsNull() {
        assertNull(WmoWeatherCodes.describe(null));
    }

    @Test
    void tableIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> WmoWeatherCodes.table().put(1, "changed"));
    }
}
