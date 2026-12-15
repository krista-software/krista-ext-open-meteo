package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo;

import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.ChangeLog;
import app.krista.extension.impl.anno.Containerize;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration.OpenMeteoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Map;

/**
 * Open-Meteo extension entry point.
 *
 * <p><strong>Authentication: none.</strong> The Open-Meteo Forecast API is a free public endpoint
 * with no API key, token, or sign-in, so this class declares no secured connection field and the
 * extension ships no Authentication tab — there is nothing to authenticate. The one Setup-tab field
 * is the service address, pre-filled with {@link OpenMeteoAttributes#DEFAULT_BASE_URL}.
 */
@Field.Text(value = OpenMeteoAttributes.BASE_URL, required = false,
        description = "Open-Meteo Forecast API host. Leave as https://api.open-meteo.com unless you "
                + "need to point at a different Open-Meteo endpoint. No credentials are required.")
@Extension(name = "Open-Meteo", version = "1.0.0", logo = "",
        description = "Current weather conditions and daily forecasts for any latitude/longitude, "
                + "from the free Open-Meteo Forecast API.",
        implementationModel = Extension.ImplementationModel.Krista_4_O)
@Containerize(baseImageVersion = "3.6.2-sp3")
@StaticResource(path = "docs", file = "docs")
@ChangeLog(file = "docs/pages/release-notes.md")
@Java(version = Java.Version.JAVA_21)
public final class OpenMeteoExtension {

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenMeteoExtension.class);

    private final Invoker invoker;
    private final OpenMeteoAttributes attributes;

    @Inject
    public OpenMeteoExtension(Invoker invoker, OpenMeteoAttributes attributes) {
        this.invoker = invoker;
        this.attributes = attributes;
    }

    /**
     * Setup-tab tabs. There is no Authentication tab: the API takes no credentials, so an auth tab
     * would have nothing to collect.
     */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of("Documentation", "static/docs");
    }

    /** Validate the Setup-tab configuration before it is saved. Throw to reject. */
    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> connectionAttributes) throws IOException {
        Object configured = connectionAttributes == null ? null : connectionAttributes.get(OpenMeteoAttributes.BASE_URL);
        OpenMeteoAttributes.validateBaseUrl(configured == null ? null : configured.toString());

        OpenMeteoAttributes candidate = OpenMeteoAttributes.create(invoker, connectionAttributes);
        probe(candidate.getBaseUrl());
    }

    /**
     * Setup-tab Test Connection button. With no credentials to check, this proves the one thing
     * that can actually be wrong: whether the configured host answers a real forecast call.
     */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() throws IOException {
        probe(attributes.getBaseUrl());
    }

    /** React to Setup-tab configuration changes. */
    @InvokerRequest(InvokerRequest.Type.INVOKER_UPDATED)
    public void attributesUpdated(Map<String, Object> oldAttributes, Map<String, Object> newAttributes) {
        attributes.update(newAttributes);
    }

    /**
     * One cheap, real call against the configured host. Any failure is logged in full and rethrown
     * with a message the admin can act on.
     */
    private void probe(String baseUrl) throws IOException {
        try {
            new OpenMeteoClient(baseUrl).ping();
            LOGGER.info("Open-Meteo reachable at {} for invoker {}", baseUrl, invoker.getInvokerId());
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Open-Meteo is not reachable at {} for invoker {}", baseUrl, invoker.getInvokerId(), e);
            throw new IOException("Could not reach the Open-Meteo Forecast API at " + baseUrl + ": "
                    + e.getMessage(), e);
        }
    }
}
