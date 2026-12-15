package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The official Open-Meteo WMO {@code weather_code} interpretation table.
 *
 * <p>Every entry below is transcribed verbatim from the table supplied with the requirement
 * (0 clear sky through 99 thunderstorm with heavy hail). Both catalog requests derive their
 * human-readable weather description through {@link #describe(Integer)}.
 *
 * <p>Codes outside this table are not invented or guessed — they are reported as
 * {@code Unknown (code N)} so the raw value stays visible to the caller alongside the numeric
 * Weather Code output field.
 */
public final class WmoWeatherCodes {

    private static final Map<Integer, String> DESCRIPTIONS;

    static {
        Map<Integer, String> m = new LinkedHashMap<>();
        m.put(0, "Clear sky");
        m.put(1, "Mainly clear");
        m.put(2, "Partly cloudy");
        m.put(3, "Overcast");
        m.put(45, "Fog");
        m.put(48, "Depositing rime fog");
        m.put(51, "Light drizzle");
        m.put(53, "Moderate drizzle");
        m.put(55, "Dense drizzle");
        m.put(56, "Light freezing drizzle");
        m.put(57, "Dense freezing drizzle");
        m.put(61, "Slight rain");
        m.put(63, "Moderate rain");
        m.put(65, "Heavy rain");
        m.put(66, "Light freezing rain");
        m.put(67, "Heavy freezing rain");
        m.put(71, "Slight snow fall");
        m.put(73, "Moderate snow fall");
        m.put(75, "Heavy snow fall");
        m.put(77, "Snow grains");
        m.put(80, "Slight rain showers");
        m.put(81, "Moderate rain showers");
        m.put(82, "Violent rain showers");
        m.put(85, "Slight snow showers");
        m.put(86, "Heavy snow showers");
        m.put(95, "Thunderstorm");
        m.put(96, "Thunderstorm with slight hail");
        m.put(99, "Thunderstorm with heavy hail");
        DESCRIPTIONS = Collections.unmodifiableMap(m);
    }

    private WmoWeatherCodes() {
    }

    /**
     * Human-readable description for a WMO weather code.
     *
     * @param code the raw {@code weather_code} from the API; may be {@code null}
     * @return the documented description, {@code Unknown (code N)} for a code outside the official
     *         table, or {@code null} when the API did not report a code at all
     */
    public static String describe(Integer code) {
        if (code == null) {
            return null;
        }
        String description = DESCRIPTIONS.get(code);
        return description != null ? description : "Unknown (code " + code + ")";
    }

    /** The full table, for documentation and tests. Unmodifiable. */
    public static Map<Integer, String> table() {
        return DESCRIPTIONS;
    }
}
