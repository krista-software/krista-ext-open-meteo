package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities.DailyForecastDay;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Zipping Open-Meteo's column-oriented daily block back into one row per day — the trickiest part
 * of this integration, and the place a quiet off-by-one would do the most damage.
 */
class DailyForecastTransformerTest {

    /** The success payload exactly as given in the Open-Meteo documentation. */
    private static final String DOCUMENTED_SAMPLE = """
            {"latitude":52.512604,"longitude":13.419517,"timezone":"Europe/Berlin",
             "timezone_abbreviation":"GMT+1","elevation":38.0,
             "daily_units":{"time":"iso8601","weather_code":"wmo code","temperature_2m_max":"°C",
                            "temperature_2m_min":"°C","precipitation_sum":"mm"},
             "daily":{"time":["2026-12-15","2026-12-16","2026-12-17"],
                      "weather_code":[61,3,3],
                      "temperature_2m_max":[10.2,10.1,8.0],
                      "temperature_2m_min":[1.6,4.7,3.9],
                      "precipitation_sum":[5.6,0.0,0.0]}}
            """;

    private static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    @Test
    void zipsTheDocumentedSampleIntoThreeRowsInDateOrder() {
        List<DailyForecastDay> days = DailyForecastTransformer.transform(parse(DOCUMENTED_SAMPLE));

        assertEquals(3, days.size());
        assertEquals("2026-12-15", days.get(0).date);
        assertEquals("2026-12-16", days.get(1).date);
        assertEquals("2026-12-17", days.get(2).date);
    }

    @Test
    void mapsEveryColumnOfTheFirstRow() {
        DailyForecastDay first = DailyForecastTransformer.transform(parse(DOCUMENTED_SAMPLE)).get(0);

        assertEquals("2026-12-15", first.date);
        assertEquals(10.2d, first.maxTemperature);
        assertEquals(1.6d, first.minTemperature);
        assertEquals(5.6d, first.precipitationSum);
        assertEquals(61.0d, first.weatherCode);
        assertEquals("Slight rain", first.weatherDescription);
    }

    @Test
    void mapsTheRemainingRowsAtTheirOwnIndex() {
        List<DailyForecastDay> days = DailyForecastTransformer.transform(parse(DOCUMENTED_SAMPLE));

        assertEquals("Overcast", days.get(1).weatherDescription);
        assertEquals(10.1d, days.get(1).maxTemperature);
        assertEquals(4.7d, days.get(1).minTemperature);
        assertEquals(0.0d, days.get(1).precipitationSum);

        assertEquals("Overcast", days.get(2).weatherDescription);
        assertEquals(8.0d, days.get(2).maxTemperature);
        assertEquals(3.9d, days.get(2).minTemperature);
    }

    @Test
    void reportsAnUnlistedWeatherCodeAsUnknownWithTheRawCode() {
        String payload = """
                {"timezone":"UTC",
                 "daily":{"time":["2026-12-15"],"weather_code":[42],
                          "temperature_2m_max":[5.0],"temperature_2m_min":[1.0],
                          "precipitation_sum":[0.0]}}
                """;
        DailyForecastDay day = DailyForecastTransformer.transform(parse(payload)).get(0);

        assertEquals("Unknown (code 42)", day.weatherDescription);
        assertEquals(42.0d, day.weatherCode);
    }

    @Test
    void handlesASingleDayResponse() {
        String payload = """
                {"timezone":"UTC",
                 "daily":{"time":["2026-12-15"],"weather_code":[0],
                          "temperature_2m_max":[12.0],"temperature_2m_min":[2.0],
                          "precipitation_sum":[0.0]}}
                """;
        List<DailyForecastDay> days = DailyForecastTransformer.transform(parse(payload));

        assertEquals(1, days.size());
        assertEquals("Clear sky", days.get(0).weatherDescription);
    }

    @Test
    void mismatchedColumnLengthsFailLoudlyInsteadOfIndexingOutOfBounds() {
        String payload = """
                {"timezone":"UTC",
                 "daily":{"time":["2026-12-15","2026-12-16","2026-12-17"],
                          "weather_code":[61,3],
                          "temperature_2m_max":[10.2,10.1,8.0],
                          "temperature_2m_min":[1.6,4.7,3.9],
                          "precipitation_sum":[5.6,0.0,0.0]}}
                """;
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> DailyForecastTransformer.transform(parse(payload)));
        assertTrue(e.getMessage().contains("weather_code"), e.getMessage());
        assertTrue(e.getMessage().contains("inconsistent"), e.getMessage());
    }

    @Test
    void missingDailyBlockFailsWithAClearMessage() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> DailyForecastTransformer.transform(parse("{\"timezone\":\"UTC\"}")));
        assertTrue(e.getMessage().contains("daily"), e.getMessage());
    }

    @Test
    void missingTimeColumnFailsWithAClearMessage() {
        String payload = """
                {"timezone":"UTC","daily":{"weather_code":[61]}}
                """;
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> DailyForecastTransformer.transform(parse(payload)));
        assertTrue(e.getMessage().contains("time"), e.getMessage());
    }

    @Test
    void anOmittedColumnLeavesThoseFieldsNullRatherThanFailing() {
        String payload = """
                {"timezone":"UTC",
                 "daily":{"time":["2026-12-15"],"weather_code":[0],"temperature_2m_max":[12.0]}}
                """;
        DailyForecastDay day = DailyForecastTransformer.transform(parse(payload)).get(0);

        assertEquals(12.0d, day.maxTemperature);
        assertNull(day.minTemperature);
        assertNull(day.precipitationSum);
    }

    @Test
    void nullInputYieldsAnEmptyListRatherThanNull() {
        List<DailyForecastDay> days = DailyForecastTransformer.transform(null);
        assertNotNull(days);
        assertTrue(days.isEmpty());
    }

    @Test
    void anEmptyTimeColumnYieldsNoRows() {
        String payload = """
                {"timezone":"UTC","daily":{"time":[],"weather_code":[]}}
                """;
        assertTrue(DailyForecastTransformer.transform(parse(payload)).isEmpty());
    }

    @Test
    void toFieldsKeysMatchTheEntityDisplayNames() {
        DailyForecastDay first = DailyForecastTransformer.transform(parse(DOCUMENTED_SAMPLE)).get(0);
        assertEquals("2026-12-15", first.toFields().get("Date"));
        assertEquals(10.2d, first.toFields().get("Max Temperature"));
        assertEquals(5.6d, first.toFields().get("Precipitation Sum"));
    }
}
