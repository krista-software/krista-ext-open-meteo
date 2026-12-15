package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration;

import com.google.gson.JsonObject;
import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Retry policy: only genuinely transient failures are retried. A 400 means the caller sent a bad
 * coordinate and will never succeed on retry, so it must pass straight through on the first try.
 */
class OpenMeteoClientRetryTest {

    private MockWebServer server;
    private OpenMeteoClient client;

    private static final String CURRENT_SAMPLE = """
            {"latitude":1.0,"longitude":2.0,"timezone":"UTC",
             "current":{"time":"2026-12-15T10:15","temperature_2m":7.8,"weather_code":61}}
            """;

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
        OkHttpClient http = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .addInterceptor(new OpenMeteoClient.RetryInterceptor())
                .build();
        client = new OpenMeteoClient(server.url("/").toString(), http);
    }

    @AfterEach
    void stopServer() throws IOException {
        server.shutdown();
    }

    @Test
    void retriesAServerErrorAndSucceedsOnTheFollowingAttempt() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(503).setBody("{}"));
        server.enqueue(new MockResponse().setResponseCode(200).setBody(CURRENT_SAMPLE));

        JsonObject body = client.fetchCurrentWeather(1.0d, 2.0d);

        assertEquals("UTC", body.get("timezone").getAsString());
        assertEquals(2, server.getRequestCount(), "the first attempt failed and was retried once");
    }

    @Test
    void retriesARateLimitResponse() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(429).setBody("{}"));
        server.enqueue(new MockResponse().setResponseCode(200).setBody(CURRENT_SAMPLE));

        client.fetchCurrentWeather(1.0d, 2.0d);

        assertEquals(2, server.getRequestCount());
    }

    @Test
    void doesNotRetryABadRequest() {
        server.enqueue(new MockResponse().setResponseCode(400)
                .setBody("{\"error\":true,\"reason\":\"Latitude must be in range of -90 to 90°. Given: 999.0.\"}"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> client.fetchCurrentWeather(999.0d, 2.0d));

        assertEquals("Latitude must be in range of -90 to 90°. Given: 999.0.", e.getMessage());
        assertEquals(1, server.getRequestCount(), "a 400 is never retried");
    }

    @Test
    void givesUpAfterTheConfiguredNumberOfAttempts() {
        server.enqueue(new MockResponse().setResponseCode(503).setBody("{}"));
        server.enqueue(new MockResponse().setResponseCode(503).setBody("{}"));
        server.enqueue(new MockResponse().setResponseCode(503).setBody("{}"));

        assertThrows(IOException.class, () -> client.fetchCurrentWeather(1.0d, 2.0d));
        assertEquals(3, server.getRequestCount());
    }
}
