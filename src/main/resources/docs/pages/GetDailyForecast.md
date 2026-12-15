# Get Daily Forecast

## Overview

Returns a short daily forecast for one latitude/longitude — one row per day with the date, the
day's high and low temperature, the total precipitation, and a plain-language weather description.
Use this to plan ahead; for conditions right now, use
[Get Current Weather](pages/GetCurrentWeather.md).

## Request Details

- **Area**: Weather
- **Type**: QUERY_SYSTEM
- **External API**: `GET /v1/forecast?latitude={lat}&longitude={lon}&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum&timezone=auto&forecast_days={days}`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| Latitude | Number | Yes | Latitude in decimal degrees, between -90 and 90. Example: `52.52`. |
| Longitude | Number | Yes | Longitude in decimal degrees, between -180 and 180. Example: `13.41`. |
| Number Of Days | Number | No | How many days to forecast, a whole number from 1 to 7. **Defaults to 3** when left empty. |

## Output Parameters

| Parameter | Type | Description |
|---|---|---|
| Forecast Days | [ Entity(Daily Forecast Day) ] | One row per forecast day, in date order starting with today. |
| Count | Number | How many days were returned. |
| Timezone | Text | IANA timezone resolved for the location, e.g. `Europe/Berlin`. The dates are local to it. |

Each item in **Forecast Days** contains:

| Field | Type | Description |
|---|---|---|
| Date | Text | Forecast date in the location's own timezone, ISO-8601, e.g. `2026-12-15`. |
| Max Temperature | Number | Highest air temperature forecast for the day, in °C. |
| Min Temperature | Number | Lowest air temperature forecast for the day, in °C. |
| Precipitation Sum | Number | Total precipitation forecast for the day, in mm. |
| Weather Code | Number | Raw WMO weather code for the day. |
| Weather Description | Text | Plain-language reading of the code — see [Weather Codes](pages/weather-codes.md). |

See [Entities](pages/entities.md) for the same field list alongside the other entity.

## Example

**Input**: Latitude=`52.52`, Longitude=`13.41`, Number Of Days=`3`

**Output**: Count=`3`, Timezone=`Europe/Berlin`, and three **Daily Forecast Day** rows —

| Date | Max Temperature | Min Temperature | Precipitation Sum | Weather Code | Weather Description |
|---|---|---|---|---|---|
| 2026-12-15 | 10.2 | 1.6 | 5.6 | 61 | Slight rain |
| 2026-12-16 | 10.1 | 4.7 | 0.0 | 3 | Overcast |
| 2026-12-17 | 8.0 | 3.9 | 0.0 | 3 | Overcast |

## Validation Rules

| Validation | Error Message | Resolution |
|---|---|---|
| Latitude is present and within -90..90 | `Latitude must be between -90 and 90. Given: 999.0. Example: 52.52.` | Correct the coordinate. |
| Longitude is present and within -180..180 | `Longitude must be between -180 and 180. Given: -200.0. Example: 13.41.` | Correct the coordinate. |
| Number Of Days is a whole number | `Number Of Days must be a whole number of days, not 2.5. Example: 3.` | Supply a whole number. |
| Number Of Days is within 1..7 | `Number Of Days must be between 1 and 7. Given: 8. Example: 3.` | Ask for between 1 and 7 days. |

All of these run **before** any call is made.

## Error Handling

- **Invalid coordinate (HTTP 400)** — Open-Meteo's own explanation is returned as the error
  message, word for word. For example: `Latitude must be in range of -90 to 90°. Given: 999.0.`
- **Host not found (HTTP 404)** — the configured Base URL has no `/v1/forecast` endpoint. Check
  [Configuration](pages/ExtensionConfiguration.md).
- **Rate limited (HTTP 429)** / **Service unavailable (HTTP 5xx)** — retried automatically with
  backoff before the error surfaces.
- **Unexpected response shape** — if the forecast arrives without a `daily` block, or its columns
  disagree in length, the request fails with a message saying so rather than returning a forecast
  that might be misaligned by a day.

## Business Rules

1. **Day 1 is today** at the requested location. Asking for 3 days returns today plus the next two.
2. **Number Of Days is capped at 7** by this extension. The underlying API accepts a longer
   horizon, but this request is specified for 1-7.
3. Open-Meteo returns the forecast column-wise — parallel arrays of dates, codes, highs, lows and
   rainfall. The extension zips those columns back into one row per day, preserving order.
4. If Open-Meteo omits a measurement for a day, that field comes back empty rather than zero — an
   absent rainfall figure is not the same as no rain.
5. A weather code outside the official WMO table is reported as `Unknown (code N)`, with the raw
   number still available in Weather Code.

## Related Requests

- [Get Current Weather](pages/GetCurrentWeather.md) — conditions right now at the same location.
- [Test Connection](pages/TestConnection.md) — confirm the appliance can reach Open-Meteo.
