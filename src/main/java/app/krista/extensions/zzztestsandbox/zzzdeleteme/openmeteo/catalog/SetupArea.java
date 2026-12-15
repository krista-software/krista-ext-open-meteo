package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponseBuilder;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration.OpenMeteoClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Setup area — the standard Test Connection and Health Check requests, so an operator can confirm
 * the appliance actually reaches Open-Meteo.
 *
 * <p>Open-Meteo needs no credentials, so there is nothing here to authenticate: both requests make
 * one real, cheap forecast call and report whether the configured host answered.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "98184694-68e0-45cb-983e-a9546f2de3c0")
public class SetupArea {

    private static final Logger LOG = LoggerFactory.getLogger(SetupArea.class);

    private final OpenMeteoClientFactory clientFactory;
    private final String invokerId;

    @Inject
    public SetupArea(OpenMeteoClientFactory clientFactory, Invoker invoker) {
        this.clientFactory = clientFactory;
        this.invokerId = invoker.getInvokerId();
    }

    @CatalogRequest(
            id = "localDomainRequest_b0d4f7a9-1e63-4c25-8af0-5b9d2c71e634",
            name = "Test Connection",
            description = "Verify that the appliance can reach the configured Open-Meteo host.",
            area = "SetUp",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Success", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Text(name = "Message", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {})
    public ExtensionResponse testConnection() {
        Map<String, Object> out = new LinkedHashMap<>();
        String baseUrl = clientFactory.baseUrl();
        try {
            clientFactory.create().ping();
            out.put("Success", true);
            out.put("Message", "Connected to " + baseUrl + ". The Open-Meteo Forecast API needs no credentials.");
            LOG.info("Test Connection succeeded for invoker {} against {}", invokerId, baseUrl);
        } catch (Exception e) {
            LOG.error("Test Connection failed for invoker {} against {}", invokerId, baseUrl, e);
            out.put("Success", false);
            out.put("Message", "Could not reach " + baseUrl + ": " + e.getMessage());
        }
        return new ExtensionResponseBuilder().success(out).build();
    }

    @CatalogRequest(
            id = "localDomainRequest_2a7c5e81-9f04-4b3d-96e8-c1d7b0a4f352",
            name = "Health Check",
            description = "Report extension memory use and whether the Open-Meteo host is responding.",
            area = "SetUp",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Is Healthy", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field(name = "Heap Used MB", type = "Number", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Text(name = "Details", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {})
    public ExtensionResponse healthCheck() {
        Map<String, Object> out = new LinkedHashMap<>();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long heapUsedMb = memoryBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        String baseUrl = clientFactory.baseUrl();

        boolean healthy;
        String details;
        try {
            clientFactory.create().ping();
            healthy = true;
            details = "Extension is running and " + baseUrl + " is responding.";
        } catch (Exception e) {
            healthy = false;
            details = "Extension is running but " + baseUrl + " is not responding: " + e.getMessage();
            LOG.error("Health Check could not reach {} for invoker {}", baseUrl, invokerId, e);
        }

        out.put("Is Healthy", healthy);
        out.put("Heap Used MB", (double) heapUsedMb);
        out.put("Details", details);
        return new ExtensionResponseBuilder().success(out).build();
    }
}
