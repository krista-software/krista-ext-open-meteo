package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.catalog.extresp;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponse.Error.ExceptionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * The uniform catalog-request boundary: timing, logging, telemetry, and the one try/catch that
 * classifies a failure as AUTH / INPUT / SYSTEM. Each {@code @CatalogRequest} method then holds
 * only its own business logic.
 *
 * <p>Deliberately a plain class built with {@code new} by each area — it takes the invoker id as a
 * constructor argument, and HK2 cannot bind a bare {@code String} in any context.
 */
public final class AuditedOperations {

    private static final Logger LOG = LoggerFactory.getLogger(AuditedOperations.class);

    private final TelemetryHelper telemetry;
    private final String invokerId;
    private final String metricPrefix;

    public AuditedOperations(TelemetryHelper telemetry, String invokerId, String metricPrefix) {
        this.telemetry = telemetry;
        this.invokerId = invokerId;
        this.metricPrefix = metricPrefix;
    }

    @FunctionalInterface
    public interface CheckedSupplier<T> {
        T get() throws Exception;
    }

    /**
     * Runs {@code action}, converting any failure into a classified {@link ExtensionResponse}.
     *
     * <ul>
     *   <li>{@link SecurityException} → AUTHENTICATION_ERROR</li>
     *   <li>{@link IllegalArgumentException} → INPUT_ERROR (this is where an Open-Meteo 400's
     *       {@code reason} text surfaces, unaltered, as the user-facing message)</li>
     *   <li>anything else → SYSTEM_ERROR</li>
     * </ul>
     */
    public ExtensionResponse audited(String operationName, CheckedSupplier<ExtensionResponse> action) {
        String metric = metricPrefix + "." + operationName;
        long startedAt = telemetry.start(metric);
        LOG.info("Catalog '{}' started for invoker {}", operationName, invokerId);
        try {
            ExtensionResponse response = action.get();
            LOG.info("Catalog '{}' ok in {}ms for invoker {}",
                    operationName, System.currentTimeMillis() - startedAt, invokerId);
            telemetry.recordSuccess(metric, startedAt, Map.of());
            return response;
        } catch (SecurityException e) {
            LOG.error("Catalog '{}' AUTH failure for invoker {}: {}", operationName, invokerId, e.getMessage());
            telemetry.recordError(metric, startedAt, e, Map.of());
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.AUTHENTICATION_ERROR);
        } catch (IllegalArgumentException e) {
            LOG.warn("Catalog '{}' INPUT failure for invoker {}: {}", operationName, invokerId, e.getMessage());
            telemetry.recordError(metric, startedAt, e, Map.of());
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.INPUT_ERROR);
        } catch (Exception e) {
            LOG.error("Catalog '{}' SYSTEM failure for invoker {}: {}", operationName, invokerId, e.getMessage(), e);
            telemetry.recordError(metric, startedAt, e, Map.of());
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.SYSTEM_ERROR);
        }
    }
}
