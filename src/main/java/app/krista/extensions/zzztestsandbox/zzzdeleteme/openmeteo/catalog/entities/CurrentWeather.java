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
 * The weather conditions observed right now at one location.
 *
 * <p>Named generically rather than after the provider, so another weather integration in this
 * domain can reuse it.
 *
 * <p>Observation Time is Text rather than a Krista Date because Open-Meteo reports a zone-less
 * local timestamp ({@code 2026-12-15T10:15}). Converting it to epoch milliseconds would mean
 * inventing an offset; the value is passed through exactly as returned, with Timezone alongside.
 */
@Searchable
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "98184694-68e0-45cb-983e-a9546f2de3c0")
@Entity(name = "Current Weather",
        id = "localDomainEntity_6f1c0a52-9d4e-4a77-bd3b-1f0a6e5c8d41",
        primaryKey = "Observation Time",
        supportStore = false,
        description = "Current weather conditions at a latitude/longitude: temperature, relative "
                + "humidity, wind speed, WMO weather code and its description, the observation time "
                + "and the location's timezone.")
public class CurrentWeather {

    @Searchable
    @Field(name = "Latitude", type = "Number", required = false,
            description = "Latitude of the grid point the reading came from, as returned by the API.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double latitude;

    @Searchable
    @Field(name = "Longitude", type = "Number", required = false,
            description = "Longitude of the grid point the reading came from, as returned by the API.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double longitude;

    @Searchable
    @Field(name = "Temperature", type = "Number", required = false,
            description = "Air temperature 2 m above ground, in degrees Celsius.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double temperature;

    @Field(name = "Relative Humidity", type = "Number", required = false,
            description = "Relative humidity 2 m above ground, as a percentage.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double relativeHumidity;

    @Field(name = "Wind Speed", type = "Number", required = false,
            description = "Wind speed 10 m above ground, in kilometres per hour.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double windSpeed;

    @Searchable
    @Field(name = "Weather Code", type = "Number", required = false,
            description = "Raw WMO weather code reported by Open-Meteo.",
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Double weatherCode;

    @Searchable
    @ToString
    @Field.Text(name = "Weather Description", required = false,
            description = "Plain-language reading of the WMO weather code, e.g. 'Slight rain'. A code "
                    + "outside the official table is reported as 'Unknown (code N)'.",
            attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {})
    public String weatherDescription;

    @Searchable
    @Field.Text(name = "Observation Time", required = false,
            description = "Local observation time in the location's own timezone, ISO-8601 as returned "
                    + "by the API, e.g. '2026-12-15T10:15'.",
            attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {})
    public String observationTime;

    @Searchable
    @Field.Text(name = "Timezone", required = false,
            description = "IANA timezone resolved for the location, e.g. 'Europe/Berlin'.",
            attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {})
    public String timezone;

    /** Insertion-ordered field map, keyed by the @Field display names. For the entity store only. */
    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Latitude", latitude);
        fieldMap.put("Longitude", longitude);
        fieldMap.put("Temperature", temperature);
        fieldMap.put("Relative Humidity", relativeHumidity);
        fieldMap.put("Wind Speed", windSpeed);
        fieldMap.put("Weather Code", weatherCode);
        fieldMap.put("Weather Description", weatherDescription);
        fieldMap.put("Observation Time", observationTime);
        fieldMap.put("Timezone", timezone);
        return fieldMap;
    }

    @Override
    public String toString() {
        return "CurrentWeather{" + weatherDescription + " at " + observationTime + " (" + timezone + ")}";
    }
}
