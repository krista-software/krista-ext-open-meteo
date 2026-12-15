# Supported Requests

Open-Meteo exposes **4 catalog requests** across **2 areas**. Each links to its detailed page.

## Weather

| Request | Type | Ask Agent | Description |
|---|---|---|---|
| [Get Current Weather](pages/GetCurrentWeather.md) | QUERY_SYSTEM | Yes | Conditions right now at a latitude/longitude — temperature, humidity, wind speed, weather description, observation time and timezone. |
| [Get Daily Forecast](pages/GetDailyForecast.md) | QUERY_SYSTEM | Yes | A 1-7 day forecast (default 3) with one row per day: date, high, low, precipitation total and weather description. |

## Setup

| Request | Type | Ask Agent | Description |
|---|---|---|---|
| [Test Connection](pages/TestConnection.md) | QUERY_SYSTEM | Yes | Verify the appliance can reach the configured Open-Meteo host. |
| [Health Check](pages/HealthCheck.md) | CHANGE_SYSTEM | Yes | Report extension memory use and whether the Open-Meteo host is responding. |

## Choosing between the two weather requests

| If you need… | Use |
|---|---|
| What the weather is doing at this moment | [Get Current Weather](pages/GetCurrentWeather.md) |
| What the weather will do over the next few days | [Get Daily Forecast](pages/GetDailyForecast.md) |
| Today's high and low (rather than the current reading) | [Get Daily Forecast](pages/GetDailyForecast.md) with Number Of Days = 1 |

Both take a coordinate, not a place name — see [Overview](pages/overview.md).

## Returned data

Both weather requests return typed entities, documented in [Entities](pages/entities.md). The
weather descriptions come from the WMO table in [Weather Codes](pages/weather-codes.md).
