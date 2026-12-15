package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.service.validation;

/**
 * Fail-fast input validation for the weather catalog requests.
 *
 * <p>Every rule runs <em>before</em> any HTTP call, so an out-of-range coordinate costs nothing and
 * produces a message naming the field, the reason, and an example — rather than a round trip that
 * comes back as an Open-Meteo 400. Each failure throws {@link IllegalArgumentException}, which the
 * area's audited wrapper classifies as an INPUT error.
 *
 * <p>Pure Java with no Krista or HTTP dependency, so it is directly unit-testable.
 */
public final class WeatherValidation {

    /** Open-Meteo's documented latitude range. */
    public static final double MIN_LATITUDE = -90.0d;
    public static final double MAX_LATITUDE = 90.0d;

    /** Open-Meteo's documented longitude range. */
    public static final double MIN_LONGITUDE = -180.0d;
    public static final double MAX_LONGITUDE = 180.0d;

    /**
     * Forecast-length bounds for this extension. The Open-Meteo API itself accepts 1-16, but the
     * requirement for Get Daily Forecast specifies 1-7 with a default of 3, so that is what is
     * enforced and documented here.
     */
    public static final int MIN_FORECAST_DAYS = 1;
    public static final int MAX_FORECAST_DAYS = 7;
    public static final int DEFAULT_FORECAST_DAYS = 3;

    private WeatherValidation() {
    }

    /**
     * Validates the Latitude input and returns it as a primitive.
     *
     * @throws IllegalArgumentException if missing, not a finite number, or outside -90..90
     */
    public static double requireLatitude(Double latitude) {
        return requireCoordinate(latitude, "Latitude", MIN_LATITUDE, MAX_LATITUDE, "52.52");
    }

    /**
     * Validates the Longitude input and returns it as a primitive.
     *
     * @throws IllegalArgumentException if missing, not a finite number, or outside -180..180
     */
    public static double requireLongitude(Double longitude) {
        return requireCoordinate(longitude, "Longitude", MIN_LONGITUDE, MAX_LONGITUDE, "13.41");
    }

    private static double requireCoordinate(Double value, String field, double min, double max, String example) {
        if (value == null) {
            throw new IllegalArgumentException(
                    field + " is required. Provide a value between " + trim(min) + " and " + trim(max)
                            + ". Example: " + example + ".");
        }
        double raw = value;
        if (Double.isNaN(raw) || Double.isInfinite(raw)) {
            throw new IllegalArgumentException(
                    field + " must be a finite number between " + trim(min) + " and " + trim(max)
                            + ". Example: " + example + ".");
        }
        if (raw < min || raw > max) {
            throw new IllegalArgumentException(
                    field + " must be between " + trim(min) + " and " + trim(max) + ". Given: " + raw
                            + ". Example: " + example + ".");
        }
        return raw;
    }

    /**
     * Resolves the optional Number Of Days input.
     *
     * <p>A missing value falls back to {@link #DEFAULT_FORECAST_DAYS}. A supplied value must be a
     * whole number within {@link #MIN_FORECAST_DAYS}..{@link #MAX_FORECAST_DAYS}.
     *
     * @throws IllegalArgumentException if the value is fractional or out of range
     */
    public static int resolveNumberOfDays(Double numberOfDays) {
        if (numberOfDays == null) {
            return DEFAULT_FORECAST_DAYS;
        }
        double raw = numberOfDays;
        if (Double.isNaN(raw) || Double.isInfinite(raw)) {
            throw new IllegalArgumentException(
                    "Number Of Days must be a whole number between " + MIN_FORECAST_DAYS + " and "
                            + MAX_FORECAST_DAYS + ". Example: " + DEFAULT_FORECAST_DAYS + ".");
        }
        if (raw != Math.floor(raw)) {
            throw new IllegalArgumentException(
                    "Number Of Days must be a whole number of days, not " + raw + ". Example: "
                            + DEFAULT_FORECAST_DAYS + ".");
        }
        int days = (int) raw;
        if (days < MIN_FORECAST_DAYS || days > MAX_FORECAST_DAYS) {
            throw new IllegalArgumentException(
                    "Number Of Days must be between " + MIN_FORECAST_DAYS + " and " + MAX_FORECAST_DAYS
                            + ". Given: " + days + ". Example: " + DEFAULT_FORECAST_DAYS + ".");
        }
        return days;
    }

    /** Renders a bound without a trailing ".0" so messages read "-90" rather than "-90.0". */
    private static String trim(double bound) {
        return bound == Math.floor(bound) ? String.valueOf((long) bound) : String.valueOf(bound);
    }
}
