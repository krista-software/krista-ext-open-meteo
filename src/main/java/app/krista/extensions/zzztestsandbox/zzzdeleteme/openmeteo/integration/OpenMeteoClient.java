package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.integration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.ConnectionPool;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * HTTP connector for the Open-Meteo Forecast API.
 *
 * <p>Deliberately framework-free (no Krista annotations, no DI) so it can be unit-tested against
 * okhttp's MockWebServer. {@link OpenMeteoClientFactory} is the HK2 {@code @Service} that builds
 * one of these per request from the Setup-tab configuration.
 *
 * <p><strong>No authentication.</strong> Open-Meteo's free Forecast API is a public endpoint: no
 * API key, no token, no Authorization header. There is consequently nothing to mask in the logs —
 * the full request URL is safe to log, because it carries only a coordinate and the requested
 * variable names.
 */
public class OpenMeteoClient {

    private static final Logger LOG = LoggerFactory.getLogger(OpenMeteoClient.class);

    /** The single endpoint this extension calls. */
    public static final String FORECAST_PATH = "/v1/forecast";

    /** Variable list for Get Current Weather — exactly as documented by Open-Meteo. */
    public static final String CURRENT_VARIABLES =
            "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m";

    /** Variable list for Get Daily Forecast — exactly as documented by Open-Meteo. */
    public static final String DAILY_VARIABLES =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum";

    /** Open-Meteo resolves the location's own timezone when this is sent. */
    public static final String TIMEZONE_AUTO = "auto";

    private static final int MAX_ATTEMPTS = 3;
    private static final long BASE_BACKOFF_MILLIS = 500L;
    private static final Gson GSON = new GsonBuilder().create();

    private final String baseUrl;
    private final OkHttpClient http;

    public OpenMeteoClient(String baseUrl) {
        this(baseUrl, defaultHttpClient());
    }

    /** Test seam — lets a unit test supply a MockWebServer-friendly client. */
    public OpenMeteoClient(String baseUrl, OkHttpClient http) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException(
                    "Base URL is not configured. Complete the Setup tab before running a request.");
        }
        this.baseUrl = stripTrailingSlashes(baseUrl.trim());
        this.http = http;
    }

    private static OkHttpClient defaultHttpClient() {
        return new OkHttpClient.Builder()
                .connectionPool(new ConnectionPool(10, 5, TimeUnit.MINUTES))
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(new RetryInterceptor())
                .build();
    }

    // ------------------------------------------------------------------------------------------
    // API operations
    // ------------------------------------------------------------------------------------------

    /**
     * {@code GET /v1/forecast} with the {@code current} variable list.
     *
     * @return the parsed JSON body (never {@code null})
     */
    public JsonObject fetchCurrentWeather(double latitude, double longitude) throws IOException {
        HttpUrl url = forecastUrlBuilder(latitude, longitude)
                .addQueryParameter("current", CURRENT_VARIABLES)
                .addQueryParameter("timezone", TIMEZONE_AUTO)
                .build();
        return execute(url);
    }

    /**
     * {@code GET /v1/forecast} with the {@code daily} variable list.
     *
     * @param forecastDays already validated to 1..7 by the caller
     * @return the parsed JSON body (never {@code null})
     */
    public JsonObject fetchDailyForecast(double latitude, double longitude, int forecastDays) throws IOException {
        HttpUrl url = forecastUrlBuilder(latitude, longitude)
                .addQueryParameter("daily", DAILY_VARIABLES)
                .addQueryParameter("timezone", TIMEZONE_AUTO)
                .addQueryParameter("forecast_days", String.valueOf(forecastDays))
                .build();
        return execute(url);
    }

    /**
     * The cheapest real call the API supports — one current-temperature reading at 0,0. Used by
     * Test Connection and Health Check to prove the configured host actually answers, rather than
     * merely that a socket opened.
     */
    public JsonObject ping() throws IOException {
        HttpUrl url = forecastUrlBuilder(0.0d, 0.0d)
                .addQueryParameter("current", "temperature_2m")
                .addQueryParameter("timezone", TIMEZONE_AUTO)
                .build();
        return execute(url);
    }

    /** Exposed so logs and docs can show exactly which host is being called. */
    public String getBaseUrl() {
        return baseUrl;
    }

    // ------------------------------------------------------------------------------------------
    // Plumbing — one URL builder, one execute path, one error-mapping point
    // ------------------------------------------------------------------------------------------

    private HttpUrl.Builder forecastUrlBuilder(double latitude, double longitude) {
        HttpUrl parsed = HttpUrl.parse(baseUrl + FORECAST_PATH);
        if (parsed == null) {
            throw new IllegalStateException(
                    "Base URL '" + baseUrl + "' is not a valid URL. Correct it in the Setup tab. Example: "
                            + "https://api.open-meteo.com.");
        }
        return parsed.newBuilder()
                .addQueryParameter("latitude", formatCoordinate(latitude))
                .addQueryParameter("longitude", formatCoordinate(longitude));
    }

    /** Sends a coordinate the way the Open-Meteo docs show it (plain decimal, no exponent). */
    static String formatCoordinate(double value) {
        if (value == Math.floor(value) && !Double.isInfinite(value)) {
            return String.valueOf((long) value);
        }
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private JsonObject execute(HttpUrl url) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .get()
                .build();
        LOG.info("Open-Meteo API GET {}", url);
        try (Response response = http.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                handleErrorResponse(response.code(), body, url);
            }
            return parseObject(body, url);
        }
    }

    private static JsonObject parseObject(String body, HttpUrl url) throws IOException {
        if (body == null || body.isBlank()) {
            throw new IOException("Open-Meteo returned an empty response for " + url + ".");
        }
        try {
            JsonElement parsed = JsonParser.parseString(body);
            if (!parsed.isJsonObject()) {
                throw new IOException("Open-Meteo returned an unexpected (non-object) response for " + url + ".");
            }
            return parsed.getAsJsonObject();
        } catch (com.google.gson.JsonSyntaxException e) {
            throw new IOException("Open-Meteo returned a response that is not valid JSON for " + url + ".", e);
        }
    }

    /**
     * The single status-to-exception mapping point.
     *
     * <p>Open-Meteo reports a rejected request as {@code 400} with a JSON body of the shape
     * {@code {"error":true,"reason":"..."}}. Per the requirement, that {@code reason} text is what
     * the caller sees, verbatim — it already names the offending parameter and value.
     */
    private void handleErrorResponse(int statusCode, String body, HttpUrl url) throws IOException {
        String reason = extractReason(body);
        LOG.error("Open-Meteo API error: GET {} -> HTTP {} | reason='{}'", url, statusCode, reason);
        switch (statusCode) {
            case 400:
                throw new IllegalArgumentException(
                        reason != null ? reason : "Open-Meteo rejected the request (HTTP 400).");
            case 401:
            case 403:
                throw new SecurityException(withDetail(
                        "Open-Meteo refused the request. The free Forecast API needs no credentials, so check "
                                + "that the Base URL in the Setup tab points at a public Open-Meteo host.", reason));
            case 404:
                throw new IllegalArgumentException(withDetail(
                        "Open-Meteo has no endpoint at " + url.encodedPath()
                                + ". Check the Base URL in the Setup tab.", reason));
            case 429:
                throw new IOException(withDetail(
                        "Open-Meteo rate limit reached. Wait a moment and run the request again.", reason));
            default:
                if (statusCode >= 500) {
                    throw new IOException(withDetail(
                            "Open-Meteo is temporarily unavailable (HTTP " + statusCode + "). Try again shortly.",
                            reason));
                }
                throw new IOException(withDetail("Open-Meteo API error (HTTP " + statusCode + ").", reason));
        }
    }

    /** Reads the {@code reason} field from an Open-Meteo error body; {@code null} if absent. */
    static String extractReason(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            JsonElement parsed = JsonParser.parseString(body);
            if (parsed.isJsonObject()) {
                JsonObject object = parsed.getAsJsonObject();
                if (object.has("reason") && !object.get("reason").isJsonNull()) {
                    String reason = object.get("reason").getAsString();
                    return reason.isBlank() ? null : reason;
                }
            }
        } catch (RuntimeException ignored) {
            // Not JSON — fall through and report the friendly message without a detail suffix.
        }
        return null;
    }

    private static String withDetail(String friendly, String reason) {
        return (reason == null || reason.isBlank()) ? friendly : friendly + " (" + reason + ")";
    }

    private static String stripTrailingSlashes(String value) {
        String result = value;
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    /** Unused today but kept as the single Gson instance, per the house HTTP-client shape. */
    static Gson gson() {
        return GSON;
    }

    /**
     * Retries only genuinely transient failures — HTTP 429, any 5xx, and transport
     * {@link IOException}s. A 400 from Open-Meteo means the caller sent a bad coordinate and will
     * never succeed on retry, so it is passed straight through.
     */
    static final class RetryInterceptor implements Interceptor {

        @Override
        public Response intercept(Chain chain) throws IOException {
            IOException lastFailure = null;
            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                Response response = null;
                try {
                    response = chain.proceed(chain.request());
                    if (!isTransient(response.code()) || attempt == MAX_ATTEMPTS) {
                        return response;
                    }
                    LOG.warn("Open-Meteo returned HTTP {} — retrying (attempt {} of {})",
                            response.code(), attempt, MAX_ATTEMPTS);
                    response.close();
                } catch (IOException e) {
                    lastFailure = e;
                    if (response != null) {
                        response.close();
                    }
                    if (attempt == MAX_ATTEMPTS) {
                        throw e;
                    }
                    LOG.warn("Open-Meteo call failed ({}) — retrying (attempt {} of {})",
                            e.getMessage(), attempt, MAX_ATTEMPTS);
                }
                sleepWithJitter(attempt);
            }
            throw lastFailure != null ? lastFailure : new IOException("Open-Meteo call failed after retries.");
        }

        private static boolean isTransient(int statusCode) {
            return statusCode == 429 || statusCode >= 500;
        }

        private static void sleepWithJitter(int attempt) throws IOException {
            long backoff = BASE_BACKOFF_MILLIS * (1L << (attempt - 1));
            long jitter = ThreadLocalRandom.current().nextLong(BASE_BACKOFF_MILLIS);
            try {
                Thread.sleep(backoff + jitter);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted while waiting to retry the Open-Meteo call.", e);
            }
        }
    }
}
