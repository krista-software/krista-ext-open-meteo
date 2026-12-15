package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.entities;

import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.Searchable;
import app.krista.extension.impl.anno.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One day of a daily weather forecast.
 *
 * <p>Open-Meteo returns the daily block column-oriented — parallel arrays where index {@code i} of
 * every array belongs to day {@code i}. One instance of this entity is the row at a single index.
 *
 * <p>Date is Text rather than a Krista Date because Open-Meteo returns a zone-less calendar day
 * ({@code 2026-12-15}) in the location's own timezone; converting it to epoch milliseconds would
 * mean inventing an offset and could shift the day.
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "98184694-68e0-45cb-983e-a9546f2de3c0")
@Entity(name = "Daily Forecast Day",
        id = "localDomainEntity_c47a9e30-2b85-4f16-9a0c-7d5e3b1f8042",
        primaryKey = "Date",
        supportStore = false,
        description = "One forecast day: the calendar date, maximum and minimum temperature, total "
                + "precipitation, and the WMO weather code with its description.")
public class DailyForecastDay {

    @Searchable
    @ToString
    @Field.Text(name = "Date", required = false,
            description = "Forecast date in the location's own timezone, ISO-8601 as returned by the "
                    + "API, e.g. '2026-12-15'.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public String date;

    @Searchable
    @Field(name = "Max Temperature", type = "Number", required = false,
            description = "Highest air temperature forecast for the day, in degrees Celsius.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double maxTemperature;

    @Searchable
    @Field(name = "Min Temperature", type = "Number", required = false,
            description = "Lowest air temperature forecast for the day, in degrees Celsius.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double minTemperature;

    @Field(name = "Precipitation Sum", type = "Number", required = false,
            description = "Total precipitation forecast for the day, in millimetres.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double precipitationSum;

    @Searchable
    @Field(name = "Weather Code", type = "Number", required = false,
            description = "Raw WMO weather code reported by Open-Meteo for the day.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double weatherCode;

    @Searchable
    @Field.Text(name = "Weather Description", required = false,
            description = "Plain-language reading of the day's WMO weather code, e.g. 'Overcast'. A "
                    + "code outside the official table is reported as 'Unknown (code N)'.",
            attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {})
    public String weatherDescription;

    /** Insertion-ordered field map, keyed by the @Field display names. For the entity store only. */
    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Date", date);
        fieldMap.put("Max Temperature", maxTemperature);
        fieldMap.put("Min Temperature", minTemperature);
        fieldMap.put("Precipitation Sum", precipitationSum);
        fieldMap.put("Weather Code", weatherCode);
        fieldMap.put("Weather Description", weatherDescription);
        return fieldMap;
    }

    @Override
    public String toString() {
        return "DailyForecastDay{" + date + ": " + weatherDescription + "}";
    }
}
