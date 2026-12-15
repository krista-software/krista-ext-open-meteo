package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities.CurrentWeather;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities.DailyForecastDay;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.extresp.AuditedOperations;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.CurrentWeatherTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.DailyForecastTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers.JsonAccessors;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration.OpenMeteoClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration.OpenMeteoClientFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.service.validation.WeatherValidation;
import com.google.gson.JsonObject;

import javax.inject.Inject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Weather catalog requests — the two capabilities this extension exposes.
 *
 * <p>Both are read-only {@code QUERY_SYSTEM} requests against Open-Meteo's single
 * {@code GET /v1/forecast} endpoint, and both are agent-callable ({@code tool = true}).
 *
 * <p>Each method stays a thin delegator: validate, call, transform, build the response. All of the
 * branchy logic lives in the pure classes (validation, transformers, the client), which is where
 * the unit tests are.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "98184694-68e0-45cb-983e-a9546f2de3c0")
public class WeatherArea {

    private static final String METRIC_PREFIX = "openmeteo";

    private final OpenMeteoClientFactory clientFactory;
    private final AuditedOperations operations;

    @Inject
    public WeatherArea(OpenMeteoClientFactory clientFactory, TelemetryHelper telemetry, Invoker invoker) {
        this.clientFactory = clientFactory;
        this.operations = new AuditedOperations(telemetry, invoker.getInvokerId(), METRIC_PREFIX);
    }

    // ---------------------------------------------------------------------------------------------
    // Get Current Weather
    // ---------------------------------------------------------------------------------------------

    @CatalogRequest(
            id = "localDomainRequest_3f5b94c1-7ad2-4e68-9b10-2c8e47f6a0d3",
            name = "Get Current Weather",
            description = "Current conditions at a latitude/longitude: temperature, relative humidity, "
                    + "wind speed, weather code and description, observation time and timezone.",
            area = "Weather",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Current Weather", type = "Entity(Current Weather)", required = false)
    public ExtensionResponse getCurrentWeather(
            @Field(name = "Latitude", type = "Number", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "S"),
                            @Attribute(name = "toolTip", value = "'Latitude in decimal degrees, -90 to 90. Example: 52.52'")},
                    options = {}) Double latitude,
            @Field(name = "Longitude", type = "Number", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "S"),
                            @Attribute(name = "toolTip", value = "'Longitude in decimal degrees, -180 to 180. Example: 13.41'")},
                    options = {}) Double longitude) {

        return operations.audited("GetCurrentWeather", () -> {
            double validLatitude = WeatherValidation.requireLatitude(latitude);
            double validLongitude = WeatherValidation.requireLongitude(longitude);

            OpenMeteoClient client = clientFactory.create();
            JsonObject payload = client.fetchCurrentWeather(validLatitude, validLongitude);
            CurrentWeather currentWeather = CurrentWeatherTransformer.transform(payload);

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("Current Weather", currentWeather);
            return ExtensionResponseFactory.ok(out);
        });
    }

    // ---------------------------------------------------------------------------------------------
    // Get Daily Forecast
    // ---------------------------------------------------------------------------------------------

    @CatalogRequest(
            id = "localDomainRequest_8c2e10d7-45b9-4f3a-ae61-9d07b5c2e4f8",
            name = "Get Daily Forecast",
            description = "Daily forecast for a latitude/longitude — one row per day with the date, "
                    + "maximum and minimum temperature, precipitation total and weather description.",
            area = "Weather",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Desc(name = "Forecast Days", type = "[ Entity(Daily Forecast Day) ]", required = false)
    @Field(name = "Count", type = "Number", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Text(name = "Timezone", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {})
    public ExtensionResponse getDailyForecast(
            @Field(name = "Latitude", type = "Number", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "S"),
                            @Attribute(name = "toolTip", value = "'Latitude in decimal degrees, -90 to 90. Example: 52.52'")},
                    options = {}) Double latitude,
            @Field(name = "Longitude", type = "Number", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "S"),
                            @Attribute(name = "toolTip", value = "'Longitude in decimal degrees, -180 to 180. Example: 13.41'")},
                    options = {}) Double longitude,
            @Field(name = "Number Of Days", type = "Number", required = false,
                    attributes = {@Attribute(name = "visualWidth", value = "S"),
                            @Attribute(name = "toolTip", value = "'How many days to forecast, 1 to 7. Defaults to 3.'")},
                    options = {}) Double numberOfDays) {

        return operations.audited("GetDailyForecast", () -> {
            double validLatitude = WeatherValidation.requireLatitude(latitude);
            double validLongitude = WeatherValidation.requireLongitude(longitude);
            int forecastDays = WeatherValidation.resolveNumberOfDays(numberOfDays);

            OpenMeteoClient client = clientFactory.create();
            JsonObject payload = client.fetchDailyForecast(validLatitude, validLongitude, forecastDays);
            List<DailyForecastDay> days = DailyForecastTransformer.transform(payload);

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("Forecast Days", days);
            out.put("Count", (double) days.size());
            out.put("Timezone", JsonAccessors.getStringOrNull(payload, "timezone"));
            return ExtensionResponseFactory.ok(out);
        });
    }
}
