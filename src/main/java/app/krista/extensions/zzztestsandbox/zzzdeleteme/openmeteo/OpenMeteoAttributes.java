package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo;

import app.krista.extension.executor.Invoker;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Open-Meteo connection configuration.
 *
 * <p>The Open-Meteo Forecast API is a free public endpoint that requires no API key, token, or
 * sign-in, so this extension declares <strong>no credential fields at all</strong> — there is
 * nothing secret to collect or store. The single Setup-tab field is the service address, which is
 * configuration rather than a credential; it is pre-filled with {@link #DEFAULT_BASE_URL} and only
 * needs changing to point at a different Open-Meteo host.
 *
 * <p>HK2 {@code @Service} so it can be injected into the extension class and the client factory.
 * The key constant is referenced by the class-level {@code @Field.Text(value = ...)} on
 * {@link OpenMeteoExtension}. Keep the key string stable — it is the saved-configuration contract.
 */
@Service
public class OpenMeteoAttributes {

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenMeteoAttributes.class);

    /** Setup-tab field key. */
    public static final String BASE_URL = "Base URL";

    /** Pre-filled value for {@link #BASE_URL} — the public Open-Meteo Forecast API host. */
    public static final String DEFAULT_BASE_URL = "https://api.open-meteo.com";

    private String baseUrl;

    @javax.inject.Inject
    public OpenMeteoAttributes(Invoker invoker) {
        this(invoker.getAttributes());
    }

    public OpenMeteoAttributes(Map<String, Object> attributes) {
        update(attributes);
    }

    public static OpenMeteoAttributes create(Invoker invoker, Map<String, Object> attributes) {
        OpenMeteoAttributes result = new OpenMeteoAttributes(invoker);
        result.update(attributes);
        return result;
    }

    public final void update(Map<String, Object> attributes) {
        this.baseUrl = normalizeBaseUrl(getString(attributes, BASE_URL, DEFAULT_BASE_URL));
        LOGGER.info("Open-Meteo attributes updated - Base URL: {}", baseUrl);
    }

    /**
     * Trims the value, strips any trailing slashes, and falls back to {@link #DEFAULT_BASE_URL}
     * when the admin left the field empty. No credential is involved, so nothing here is masked.
     */
    public static String normalizeBaseUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT_BASE_URL;
        }
        String trimmed = raw.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.isEmpty() ? DEFAULT_BASE_URL : trimmed;
    }

    /**
     * Rejects a Base URL that is not an absolute http(s) address. Blank is allowed — the default
     * is used instead.
     */
    public static void validateBaseUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        String trimmed = raw.trim();
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            throw new IllegalArgumentException(
                    BASE_URL + " must be an absolute URL starting with http:// or https://. Example: "
                            + DEFAULT_BASE_URL + ".");
        }
    }

    private String getString(Map<String, Object> attributes, String key, String defaultValue) {
        Object value = attributes == null ? null : attributes.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}
