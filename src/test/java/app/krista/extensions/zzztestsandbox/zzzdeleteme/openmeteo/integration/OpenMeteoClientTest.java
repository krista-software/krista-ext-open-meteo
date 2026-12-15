package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration;

import com.google.gson.JsonObject;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The HTTP connector, exercised against a local MockWebServer — never the real Open-Meteo API. */
class OpenMeteoClientTest {

    private MockWebServer server;
    private OpenMeteoClient client;

    private static final String CURRENT_SAMPLE = """
            {"latitude":52.512604,"longitude":13.419517,"timezone":"Europe/Berlin",
             "current":{"time":"2026-12-15T10:15","temperature_2m":7.8,
                        "relative_humidity_2m":97,"weather_code":61,"wind_speed_10m":8.2}}
            """;

    private static final String DAILY_SAMPLE = """
            {"latitude":52.512604,"longitude":13.419517,"timezone":"Europe/Berlin",
             "daily":{"time":["2026-12-15"],"weather_code":[61],
                      "temperature_2m_max":[10.2],"temperature_2m_min":[1.6],
                      "precipitation_sum":[5.6]}}
            """;

    /** The 400 body exactly as documented by Open-Meteo. */
    private static final String ERROR_SAMPLE =
            "{\"error\":true,\"reason\":\"Latitude must be in range of -90 to 90°. Given: 999.0.\"}";

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
        // No retry interceptor here: these tests assert the first response verbatim, and a retrying
        // client would consume extra queued responses.
        OkHttpClient http = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build();
        client = new OpenMeteoClient(server.url("/").toString(), http);
    }

    @AfterEach
    void stopServer() throws IOException {
        server.shutdown();
    }

    private static MockResponse json(int code, String body) {
        return new MockResponse()
                .setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body);
    }

    // ---- query building -------------------------------------------------------------------------

    @Test
    void currentWeatherRequestSendsTheDocumentedQueryParameters() throws Exception {
        server.enqueue(json(200, CURRENT_SAMPLE));

        client.fetchCurrentWeather(52.52d, 13.41d);

        RecordedRequest recorded = server.takeRequest();
        HttpUrl url = recorded.getRequestUrl();
        assertNotNull(url);
        assertEquals("GET", recorded.getMethod());
        assertEquals("/v1/forecast", url.encodedPath());
        assertEquals("52.52", url.queryParameter("latitude"));
        assertEquals("13.41", url.queryParameter("longitude"));
        assertEquals("temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
                url.queryParameter("current"));
        assertEquals("auto", url.queryParameter("timezone"));
        assertEquals("application/json", recorded.getHeader("Accept"));
    }

    @Test
    void dailyForecastRequestSendsTheDocumentedQueryParameters() throws Exception {
        server.enqueue(json(200, DAILY_SAMPLE));

        client.fetchDailyForecast(52.52d, 13.41d, 3);

        HttpUrl url = server.takeRequest().getRequestUrl();
        assertNotNull(url);
        assertEquals("/v1/forecast", url.encodedPath());
        assertEquals("weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum",
                url.queryParameter("daily"));
        assertEquals("auto", url.queryParameter("timezone"));
        assertEquals("3", url.queryParameter("forecast_days"));
    }

    @Test
    void sendsNoAuthorizationHeaderBecauseTheApiNeedsNone() throws Exception {
        server.enqueue(json(200, CURRENT_SAMPLE));

        client.fetchCurrentWeather(1.0d, 2.0d);

        assertEquals(null, server.takeRequest().getHeader("Authorization"));
    }

    @Test
    void formatsCoordinatesAsPlainDecimals() {
        assertEquals("52.52", OpenMeteoClient.formatCoordinate(52.52d));
        assertEquals("0", OpenMeteoClient.formatCoordinate(0.0d));
        assertEquals("-33.87", OpenMeteoClient.formatCoordinate(-33.87d));
        assertEquals("90", OpenMeteoClient.formatCoordinate(90.0d));
    }

    @Test
    void stripsATrailingSlashFromTheConfiguredBaseUrl() {
        OpenMeteoClient trailing = new OpenMeteoClient("https://api.open-meteo.com///");
        assertEquals("https://api.open-meteo.com", trailing.getBaseUrl());
    }

    // ---- success parsing ------------------------------------------------------------------------

    @Test
    void parsesASuccessfulCurrentWeatherBody() throws Exception {
        server.enqueue(json(200, CURRENT_SAMPLE));

        JsonObject body = client.fetchCurrentWeather(52.52d, 13.41d);

        assertEquals("Europe/Berlin", body.get("timezone").getAsString());
        assertEquals(7.8d, body.getAsJsonObject("current").get("temperature_2m").getAsDouble());
    }

    @Test
    void pingIssuesOneCheapRealCall() throws Exception {
        server.enqueue(json(200, CURRENT_SAMPLE));

        client.ping();

        HttpUrl url = server.takeRequest().getRequestUrl();
        assertNotNull(url);
        assertEquals("/v1/forecast", url.encodedPath());
        assertEquals("temperature_2m", url.queryParameter("current"));
    }

    // ---- error mapping --------------------------------------------------------------------------

    @Test
    void aBadRequestSurfacesTheApiReasonTextVerbatim() {
        server.enqueue(json(400, ERROR_SAMPLE));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> client.fetchCurrentWeather(999.0d, 13.41d));

        assertEquals("Latitude must be in range of -90 to 90°. Given: 999.0.", e.getMessage());
    }

    @Test
    void aBadRequestWithNoReasonStillProducesAMessage() {
        server.enqueue(json(400, "{\"error\":true}"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> client.fetchCurrentWeather(10.0d, 10.0d));

        assertTrue(e.getMessage().contains("400"), e.getMessage());
    }

    @Test
    void aNotFoundSuggestsCheckingTheBaseUrl() {
        server.enqueue(json(404, "{}"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> client.fetchCurrentWeather(10.0d, 10.0d));

        assertTrue(e.getMessage().contains("Base URL"), e.getMessage());
    }

    @Test
    void aForbiddenResponseIsClassifiedAsAnAuthFailure() {
        server.enqueue(json(403, "{}"));

        assertThrows(SecurityException.class, () -> client.fetchCurrentWeather(10.0d, 10.0d));
    }

    @Test
    void aRateLimitIsReportedAsARetryableTransportError() {
        server.enqueue(json(429, "{}"));

        IOException e = assertThrows(IOException.class, () -> client.fetchCurrentWeather(10.0d, 10.0d));
        assertTrue(e.getMessage().contains("rate limit"), e.getMessage());
    }

    @Test
    void aServerErrorIsReportedAsTemporarilyUnavailable() {
        server.enqueue(json(503, "{}"));

        IOException e = assertThrows(IOException.class, () -> client.fetchCurrentWeather(10.0d, 10.0d));
        assertTrue(e.getMessage().contains("temporarily unavailable"), e.getMessage());
    }

    @Test
    void anEmptyBodyIsReportedRatherThanParsedIntoNull() {
        server.enqueue(json(200, ""));

        IOException e = assertThrows(IOException.class, () -> client.fetchCurrentWeather(10.0d, 10.0d));
        assertTrue(e.getMessage().contains("empty"), e.getMessage());
    }

    @Test
    void aNonJsonBodyIsReportedClearly() {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("<html>not json</html>"));

        IOException e = assertThrows(IOException.class, () -> client.fetchCurrentWeather(10.0d, 10.0d));
        assertTrue(e.getMessage().contains("not valid JSON") || e.getMessage().contains("non-object"),
                e.getMessage());
    }

    @Test
    void extractsTheReasonFieldFromAnErrorBody() {
        assertEquals("Latitude must be in range of -90 to 90°. Given: 999.0.",
                OpenMeteoClient.extractReason(ERROR_SAMPLE));
        assertEquals(null, OpenMeteoClient.extractReason("{\"error\":true}"));
        assertEquals(null, OpenMeteoClient.extractReason("not json at all"));
        assertEquals(null, OpenMeteoClient.extractReason(""));
        assertEquals(null, OpenMeteoClient.extractReason(null));
    }

    @Test
    void refusesToBuildWithNoConfiguredBaseUrl() {
        assertThrows(IllegalStateException.class, () -> new OpenMeteoClient(""));
        assertThrows(IllegalStateException.class, () -> new OpenMeteoClient(null));
    }
}
