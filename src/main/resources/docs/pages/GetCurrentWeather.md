# Get Current Weather

## Overview

Returns the weather happening right now at one latitude/longitude — temperature, relative humidity,
wind speed, the numeric WMO weather code and its plain-language description, the observation time,
and the location's timezone. Use this when you need present conditions; for the days ahead, use
[Get Daily Forecast](pages/GetDailyForecast.md).

## Request Details

- **Area**: Weather
- **Type**: QUERY_SYSTEM
- **External API**: `GET /v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| Latitude | Number | Yes | Latitude in decimal degrees, between -90 and 90. Example: `52.52`. |
| Longitude | Number | Yes | Longitude in decimal degrees, between -180 and 180. Example: `13.41`. |

## Output Parameters

| Parameter | Type | Description |
|---|---|---|
| Current Weather | Entity(Current Weather) | The conditions observed at the requested location. |

**Current Weather** contains:

| Field | Type | Description |
|---|---|---|
| Latitude | Number | Latitude of the grid point the reading came from, as returned by the API. It may differ slightly from the value you sent. |
| Longitude | Number | Longitude of the grid point the reading came from. |
| Temperature | Number | Air temperature 2 m above ground, in °C. |
| Relative Humidity | Number | Relative humidity 2 m above ground, as a percentage. |
| Wind Speed | Number | Wind speed 10 m above ground, in km/h. |
| Weather Code | Number | Raw WMO weather code. |
| Weather Description | Text | Plain-language reading of the weather code — see [Weather Codes](pages/weather-codes.md). |
| Observation Time | Text | Local observation time in the location's own timezone, ISO-8601, e.g. `2026-12-15T10:15`. |
| Timezone | Text | IANA timezone resolved for the location, e.g. `Europe/Berlin`. |

See [Entities](pages/entities.md) for the same field list alongside the other entity.

## Example

**Input**: Latitude=`52.52`, Longitude=`13.41`

**Output**: a single **Current Weather** record —

| Field | Value |
|---|---|
| Latitude | 52.512604 |
| Longitude | 13.419517 |
| Temperature | 7.8 |
| Relative Humidity | 97 |
| Wind Speed | 8.2 |
| Weather Code | 61 |
| Weather Description | Slight rain |
| Observation Time | 2026-12-15T10:15 |
| Timezone | Europe/Berlin |

## Validation Rules

| Validation | Error Message | Resolution |
|---|---|---|
| Latitude is present | `Latitude is required. Provide a value between -90 and 90. Example: 52.52.` | Supply a latitude. |
| Latitude is within -90..90 | `Latitude must be between -90 and 90. Given: 999.0. Example: 52.52.` | Correct the coordinate. |
| Longitude is present | `Longitude is required. Provide a value between -180 and 180. Example: 13.41.` | Supply a longitude. |
| Longitude is within -180..180 | `Longitude must be between -180 and 180. Given: -200.0. Example: 13.41.` | Correct the coordinate. |

These run **before** any call is made, so an out-of-range coordinate fails instantly and costs no
network round trip.

## Error Handling

- **Invalid coordinate (HTTP 400)** — if a coordinate somehow reaches Open-Meteo and is rejected,
  the service's own explanation is returned as the error message, word for word. For example:
  `Latitude must be in range of -90 to 90°. Given: 999.0.`
- **Host not found (HTTP 404)** — the configured Base URL has no `/v1/forecast` endpoint. Check
  [Configuration](pages/ExtensionConfiguration.md).
- **Rate limited (HTTP 429)** — Open-Meteo is throttling. The extension retries automatically with
  backoff; if it still fails you are asked to wait and try again.
- **Service unavailable (HTTP 5xx)** — reported as temporarily unavailable. Retried automatically
  before the error surfaces.
- **Unexpected response shape** — if the response arrives without a `current` block, the request
  fails with a message saying so rather than returning an empty record.

## Business Rules

1. The reading is Open-Meteo's nearest grid point to the coordinate you supplied, so the Latitude
   and Longitude in the result may differ slightly from your input. The returned values are the
   ones the reading actually describes.
2. `timezone=auto` is always sent, so Observation Time and Timezone describe the requested
   location, not the Krista appliance.
3. A weather code outside the official WMO table is reported as `Unknown (code N)`, with the raw
   number still available in Weather Code.

## Related Requests

- [Get Daily Forecast](pages/GetDailyForecast.md) — the days ahead at the same location.
- [Test Connection](pages/TestConnection.md) — confirm the appliance can reach Open-Meteo.
