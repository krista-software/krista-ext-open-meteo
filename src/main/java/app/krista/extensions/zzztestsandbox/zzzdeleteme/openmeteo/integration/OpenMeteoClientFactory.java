package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.OpenMeteoAttributes;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;

/**
 * Builds a fresh {@link OpenMeteoClient} per request from the current Setup-tab configuration.
 *
 * <p>This exists so the client itself can stay a plain, framework-free class: HK2 cannot bind a
 * bare {@code String}, so {@code OpenMeteoClient} must never be an injectable service taking the
 * base URL as a constructor parameter. The factory injects the {@code @Service} attributes bean
 * instead and passes the resolved URL through as a plain method-call result.
 */
@Service
public class OpenMeteoClientFactory {

    private final OpenMeteoAttributes attributes;

    @Inject
    public OpenMeteoClientFactory(OpenMeteoAttributes attributes) {
        this.attributes = attributes;
    }

    /** A new client bound to the currently configured Base URL. */
    public OpenMeteoClient create() {
        return new OpenMeteoClient(attributes.getBaseUrl());
    }

    /** The configured host, for log and response messages. */
    public String baseUrl() {
        return attributes.getBaseUrl();
    }
}
