package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities.DailyForecastDay;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.WmoWeatherCodes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.elementAsDouble;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.elementAsInt;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.elementAsString;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.getArrayOrNull;
import static app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors.getObjectOrNull;

/**
 * Maps an Open-Meteo forecast response (with the {@code daily} block) to one
 * {@link DailyForecastDay} per forecast day.
 *
 * <p>The {@code daily} block is <strong>column-oriented</strong>: it holds parallel arrays, and
 * index {@code i} of every array belongs to day {@code i}. This transformer zips those columns back
 * into rows, in the order the API returned them (chronological).
 *
 * <p>If the arrays disagree in length the payload is not self-consistent, so the transformer fails
 * with a clear message rather than indexing out of bounds or silently dropping days.
 */
public final class DailyForecastTransformer {

    /** The parallel arrays this extension requests, alongside {@code time}. */
    private static final String[] VALUE_COLUMNS = {
            "weather_code", "temperature_2m_max", "temperature_2m_min", "precipitation_sum"
    };

    private DailyForecastTransformer() {
    }

    /**
     * @param json the full {@code GET /v1/forecast} response body
     * @return one entity per forecast day; never {@code null}, and empty only if the API returned
     *         an empty {@code time} array
     * @throws IllegalStateException if the {@code daily} block is missing, has no {@code time}
     *         column, or its parallel arrays have mismatched lengths
     */
    public static List<DailyForecastDay> transform(JsonObject json) {
        List<DailyForecastDay> days = new ArrayList<>();
        if (json == null) {
            return days;
        }

        JsonObject daily = getObjectOrNull(json, "daily");
        if (daily == null) {
            throw new IllegalStateException(
                    "Open-Meteo returned no 'daily' forecast block for this location. The service may "
                            + "have changed its response shape, or the location has no daily data.");
        }

        JsonArray time = getArrayOrNull(daily, "time");
        if (time == null) {
            throw new IllegalStateException(
                    "Open-Meteo's 'daily' forecast block has no 'time' column, so the forecast days "
                            + "cannot be identified.");
        }

        int dayCount = time.size();
        JsonArray weatherCodes = requireMatchingLength(daily, "weather_code", dayCount);
        JsonArray maxTemperatures = requireMatchingLength(daily, "temperature_2m_max", dayCount);
        JsonArray minTemperatures = requireMatchingLength(daily, "temperature_2m_min", dayCount);
        JsonArray precipitation = requireMatchingLength(daily, "precipitation_sum", dayCount);

        for (int i = 0; i < dayCount; i++) {
            DailyForecastDay day = new DailyForecastDay();
            day.date = elementAsString(time, i);
            day.maxTemperature = elementAsDouble(maxTemperatures, i);
            day.minTemperature = elementAsDouble(minTemperatures, i);
            day.precipitationSum = elementAsDouble(precipitation, i);

            Integer code = elementAsInt(weatherCodes, i);
            day.weatherCode = code == null ? null : code.doubleValue();
            day.weatherDescription = WmoWeatherCodes.describe(code);

            days.add(day);
        }
        return days;
    }

    /**
     * Returns the named column, or {@code null} if the API omitted it entirely (the row fields then
     * come back null). A column that IS present but is the wrong length means the response is
     * internally inconsistent — fail loudly instead of guessing which days it describes.
     */
    private static JsonArray requireMatchingLength(JsonObject daily, String column, int expectedLength) {
        JsonArray array = getArrayOrNull(daily, column);
        if (array == null) {
            return null;
        }
        if (array.size() != expectedLength) {
            throw new IllegalStateException(
                    "Open-Meteo returned an inconsistent daily forecast: '" + column + "' has "
                            + array.size() + " value(s) but 'time' has " + expectedLength
                            + ". The forecast cannot be read reliably.");
        }
        return array;
    }

    /** The column names this transformer reads, for documentation and tests. */
    public static String[] valueColumns() {
        return VALUE_COLUMNS.clone();
    }
}
