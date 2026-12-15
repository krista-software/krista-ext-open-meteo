package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Setup-tab configuration. There is exactly one field and it is not a credential — Open-Meteo's
 * free Forecast API takes no key, token, or sign-in.
 */
class OpenMeteoAttributesTest {

    @Test
    void defaultsToThePublicOpenMeteoHostWhenTheFieldIsLeftEmpty() {
        assertEquals("https://api.open-meteo.com", new OpenMeteoAttributes(Map.of()).getBaseUrl());
        assertEquals("https://api.open-meteo.com",
                new OpenMeteoAttributes(Map.of(OpenMeteoAttributes.BASE_URL, "   ")).getBaseUrl());
    }

    @Test
    void defaultsWhenNoAttributeMapIsSuppliedAtAll() {
        assertEquals("https://api.open-meteo.com", new OpenMeteoAttributes((Map<String, Object>) null).getBaseUrl());
    }

    @Test
    void usesAConfiguredHostVerbatimApartFromTrimmingAndTrailingSlashes() {
        assertEquals("https://example.invalid",
                new OpenMeteoAttributes(Map.of(OpenMeteoAttributes.BASE_URL, "  https://example.invalid/ ")).getBaseUrl());
        assertEquals("https://api.open-meteo.com",
                new OpenMeteoAttributes(Map.of(OpenMeteoAttributes.BASE_URL, "https://api.open-meteo.com///")).getBaseUrl());
    }

    @Test
    void updateReplacesThePreviouslyConfiguredHost() {
        Map<String, Object> initial = new HashMap<>();
        initial.put(OpenMeteoAttributes.BASE_URL, "https://first.invalid");
        OpenMeteoAttributes attributes = new OpenMeteoAttributes(initial);
        assertEquals("https://first.invalid", attributes.getBaseUrl());

        Map<String, Object> updated = new HashMap<>();
        updated.put(OpenMeteoAttributes.BASE_URL, "https://second.invalid");
        attributes.update(updated);

        assertEquals("https://second.invalid", attributes.getBaseUrl());
    }

    @Test
    void acceptsABlankBaseUrlOnSaveBecauseTheDefaultApplies() {
        OpenMeteoAttributes.validateBaseUrl(null);
        OpenMeteoAttributes.validateBaseUrl("");
        OpenMeteoAttributes.validateBaseUrl("   ");
    }

    @Test
    void rejectsABaseUrlThatIsNotAnAbsoluteHttpAddress() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> OpenMeteoAttributes.validateBaseUrl("api.open-meteo.com"));
        assertTrue(e.getMessage().contains("http://"), e.getMessage());
        assertTrue(e.getMessage().contains("https://"), e.getMessage());

        assertThrows(IllegalArgumentException.class, () -> OpenMeteoAttributes.validateBaseUrl("ftp://example.invalid"));
    }

    @Test
    void acceptsBothHttpAndHttpsHosts() {
        OpenMeteoAttributes.validateBaseUrl("https://api.open-meteo.com");
        OpenMeteoAttributes.validateBaseUrl("http://localhost:8080");
    }
}
