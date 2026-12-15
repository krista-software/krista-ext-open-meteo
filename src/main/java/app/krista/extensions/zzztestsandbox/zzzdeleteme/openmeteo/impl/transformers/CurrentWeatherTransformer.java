package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities.CurrentWeather;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.WmoWeatherCodes;
import com.google.gson.JsonObject;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.getDoubleOrNull;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.getIntOrNull;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.getObjectOrNull;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.getStringOrNull;

/**
 * Maps an Open-Meteo forecast response (with the {@code current} block) to a
 * {@link CurrentWeather} entity.
 *
 * <p>Stateless and static; null-in produces null-out. Every read goes through the null-safe
 * accessors so a partially-populated payload yields null fields rather than an exception.
 */
public final class CurrentWeatherTransformer {

    private CurrentWeatherTransformer() {
    }

    /**
     * @param json the full {@code GET /v1/forecast} response body
     * @return the mapped entity, or {@code null} when {@code json} is {@code null}
     * @throws IllegalStateException if the response carries no {@code current} block at all —
     *         a clear message beats a null-pointer failure further downstream
     */
    public static CurrentWeather transform(JsonObject json) {
        if (json == null) {
            return null;
        }
        JsonObject current = getObjectOrNull(json, "current");
        if (current == null) {
            throw new IllegalStateException(
                    "Open-Meteo returned no 'current' weather block for this location. The service may "
                            + "have changed its response shape, or the location has no current data.");
        }

        CurrentWeather entity = new CurrentWeather();
        entity.latitude = getDoubleOrNull(json, "latitude");
        entity.longitude = getDoubleOrNull(json, "longitude");
        entity.timezone = getStringOrNull(json, "timezone");

        entity.temperature = getDoubleOrNull(current, "temperature_2m");
        entity.relativeHumidity = getDoubleOrNull(current, "relative_humidity_2m");
        entity.windSpeed = getDoubleOrNull(current, "wind_speed_10m");
        entity.observationTime = getStringOrNull(current, "time");

        Integer code = getIntOrNull(current, "weather_code");
        entity.weatherCode = code == null ? null : code.doubleValue();
        entity.weatherDescription = WmoWeatherCodes.describe(code);

        return entity;
    }
}
