package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.service.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Input validation — everything here runs before any HTTP call is made. */
class WeatherValidationTest {

    // ---- Latitude -------------------------------------------------------------------------------

    @Test
    void acceptsLatitudeInsideTheDocumentedRange() {
        assertEquals(52.52d, WeatherValidation.requireLatitude(52.52d));
        assertEquals(0.0d, WeatherValidation.requireLatitude(0.0d));
        assertEquals(-33.87d, WeatherValidation.requireLatitude(-33.87d));
    }

    @Test
    void acceptsLatitudeBoundaries() {
        assertEquals(-90.0d, WeatherValidation.requireLatitude(-90.0d));
        assertEquals(90.0d, WeatherValidation.requireLatitude(90.0d));
    }

    @Test
    void rejectsLatitudeOutOfRangeBeforeAnyCall() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLatitude(999.0d));
        assertTrue(e.getMessage().contains("Latitude"), e.getMessage());
        assertTrue(e.getMessage().contains("-90"), e.getMessage());
        assertTrue(e.getMessage().contains("90"), e.getMessage());
        assertTrue(e.getMessage().contains("999"), e.getMessage());

        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLatitude(-90.0001d));
        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLatitude(90.0001d));
    }

    @Test
    void rejectsMissingLatitude() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLatitude(null));
        assertTrue(e.getMessage().contains("Latitude is required"), e.getMessage());
    }

    @Test
    void rejectsNonFiniteLatitude() {
        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLatitude(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> WeatherValidation.requireLatitude(Double.POSITIVE_INFINITY));
    }

    // ---- Longitude ------------------------------------------------------------------------------

    @Test
    void acceptsLongitudeInsideTheDocumentedRange() {
        assertEquals(13.41d, WeatherValidation.requireLongitude(13.41d));
        assertEquals(-122.33d, WeatherValidation.requireLongitude(-122.33d));
    }

    @Test
    void acceptsLongitudeBoundaries() {
        assertEquals(-180.0d, WeatherValidation.requireLongitude(-180.0d));
        assertEquals(180.0d, WeatherValidation.requireLongitude(180.0d));
    }

    @Test
    void rejectsLongitudeOutOfRangeBeforeAnyCall() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLongitude(-200.0d));
        assertTrue(e.getMessage().contains("Longitude"), e.getMessage());
        assertTrue(e.getMessage().contains("-180"), e.getMessage());

        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLongitude(180.5d));
    }

    @Test
    void rejectsMissingLongitude() {
        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.requireLongitude(null));
    }

    // ---- Number Of Days -------------------------------------------------------------------------

    @Test
    void numberOfDaysDefaultsToThreeWhenOmitted() {
        assertEquals(3, WeatherValidation.resolveNumberOfDays(null));
    }

    @Test
    void acceptsNumberOfDaysBoundaries() {
        assertEquals(1, WeatherValidation.resolveNumberOfDays(1.0d));
        assertEquals(7, WeatherValidation.resolveNumberOfDays(7.0d));
    }

    @Test
    void rejectsNumberOfDaysOutsideOneToSeven() {
        IllegalArgumentException zero =
                assertThrows(IllegalArgumentException.class, () -> WeatherValidation.resolveNumberOfDays(0.0d));
        assertTrue(zero.getMessage().contains("Number Of Days"), zero.getMessage());
        assertTrue(zero.getMessage().contains("1"), zero.getMessage());
        assertTrue(zero.getMessage().contains("7"), zero.getMessage());

        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.resolveNumberOfDays(8.0d));
        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.resolveNumberOfDays(16.0d));
        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.resolveNumberOfDays(-1.0d));
    }

    @Test
    void rejectsFractionalNumberOfDays() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> WeatherValidation.resolveNumberOfDays(2.5d));
        assertTrue(e.getMessage().contains("whole number"), e.getMessage());
    }

    @Test
    void rejectsNonFiniteNumberOfDays() {
        assertThrows(IllegalArgumentException.class, () -> WeatherValidation.resolveNumberOfDays(Double.NaN));
    }
}
