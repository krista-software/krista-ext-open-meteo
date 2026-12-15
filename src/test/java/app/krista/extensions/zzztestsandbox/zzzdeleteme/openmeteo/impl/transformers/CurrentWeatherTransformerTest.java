package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities.CurrentWeather;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Mapping the documented Open-Meteo current-weather payload onto the Current Weather entity. */
class CurrentWeatherTransformerTest {

    /** The success payload exactly as given in the Open-Meteo documentation. */
    private static final String DOCUMENTED_SAMPLE = """
            {"latitude":52.512604,"longitude":13.419517,"timezone":"Europe/Berlin",
             "timezone_abbreviation":"GMT+1","elevation":38.0,
             "current_units":{"time":"iso8601","temperature_2m":"°C","relative_humidity_2m":"%",
                              "weather_code":"wmo code","wind_speed_10m":"km/h"},
             "current":{"time":"2026-12-15T10:15","interval":900,"temperature_2m":7.8,
                        "relative_humidity_2m":97,"weather_code":61,"wind_speed_10m":8.2}}
            """;

    private static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    @Test
    void mapsTheDocumentedSamplePayload() {
        CurrentWeather weather = CurrentWeatherTransformer.transform(parse(DOCUMENTED_SAMPLE));

        assertEquals(52.512604d, weather.latitude);
        assertEquals(13.419517d, weather.longitude);
        assertEquals(7.8d, weather.temperature);
        assertEquals(97.0d, weather.relativeHumidity);
        assertEquals(8.2d, weather.windSpeed);
        assertEquals(61.0d, weather.weatherCode);
    }

    @Test
    void derivesWeatherDescriptionFromTheWmoCode() {
        CurrentWeather weather = CurrentWeatherTransformer.transform(parse(DOCUMENTED_SAMPLE));
        assertEquals("Slight rain", weather.weatherDescription);
    }

    @Test
    void reportsAnUnlistedWeatherCodeAsUnknownWithTheRawCode() {
        String payload = """
                {"latitude":1.0,"longitude":2.0,"timezone":"UTC",
                 "current":{"time":"2026-12-15T10:15","temperature_2m":5.0,"weather_code":42}}
                """;
        CurrentWeather weather = CurrentWeatherTransformer.transform(parse(payload));

        assertEquals("Unknown (code 42)", weather.weatherDescription);
        assertEquals(42.0d, weather.weatherCode, "the raw code is still returned");
    }

    @Test
    void carriesObservationTimeAndTimezoneThroughVerbatim() {
        CurrentWeather weather = CurrentWeatherTransformer.transform(parse(DOCUMENTED_SAMPLE));
        assertEquals("2026-12-15T10:15", weather.observationTime);
        assertEquals("Europe/Berlin", weather.timezone);
    }

    @Test
    void nullInputMapsToNullOutput() {
        assertNull(CurrentWeatherTransformer.transform(null));
    }

    @Test
    void missingCurrentBlockFailsWithAClearMessageRatherThanANullPointer() {
        String payload = """
                {"latitude":52.52,"longitude":13.41,"timezone":"Europe/Berlin"}
                """;
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> CurrentWeatherTransformer.transform(parse(payload)));
        assertTrue(e.getMessage().contains("current"), e.getMessage());
    }

    @Test
    void missingIndividualReadingsBecomeNullFieldsRatherThanFailing() {
        String payload = """
                {"latitude":52.52,"longitude":13.41,"timezone":"Europe/Berlin",
                 "current":{"time":"2026-12-15T10:15"}}
                """;
        CurrentWeather weather = CurrentWeatherTransformer.transform(parse(payload));

        assertNull(weather.temperature);
        assertNull(weather.relativeHumidity);
        assertNull(weather.windSpeed);
        assertNull(weather.weatherCode);
        assertNull(weather.weatherDescription);
        assertEquals("2026-12-15T10:15", weather.observationTime);
    }

    @Test
    void toFieldsKeysMatchTheEntityDisplayNames() {
        CurrentWeather weather = CurrentWeatherTransformer.transform(parse(DOCUMENTED_SAMPLE));
        assertEquals(7.8d, weather.toFields().get("Temperature"));
        assertEquals("Slight rain", weather.toFields().get("Weather Description"));
        assertEquals("Europe/Berlin", weather.toFields().get("Timezone"));
    }
}
