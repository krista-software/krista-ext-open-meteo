# Entities

Data structures returned by the requests. Request output tables link here instead of repeating the
full field list.

## Current Weather

The weather observed right now at one location. Returned by
[Get Current Weather](pages/GetCurrentWeather.md). Its primary key is **Observation Time** — a
reading is identified by when it was taken at that place.

| Field | Type | Description |
|---|---|---|
| Latitude | Number | Latitude of the grid point the reading came from, as returned by the API. May differ slightly from the requested coordinate. |
| Longitude | Number | Longitude of the grid point the reading came from. |
| Temperature | Number | Air temperature 2 m above ground, in °C. |
| Relative Humidity | Number | Relative humidity 2 m above ground, as a percentage. |
| Wind Speed | Number | Wind speed 10 m above ground, in km/h. |
| Weather Code | Number | Raw WMO weather code reported by Open-Meteo. |
| Weather Description | Text | Plain-language reading of the weather code — see [Weather Codes](pages/weather-codes.md). |
| Observation Time | Text | Local observation time in the location's own timezone, ISO-8601, e.g. `2026-12-15T10:15`. |
| Timezone | Text | IANA timezone resolved for the location, e.g. `Europe/Berlin`. |

## Daily Forecast Day

One day of a daily forecast. Returned as a list by
[Get Daily Forecast](pages/GetDailyForecast.md). Its primary key is **Date**.

| Field | Type | Description |
|---|---|---|
| Date | Text | Forecast date in the location's own timezone, ISO-8601, e.g. `2026-12-15`. |
| Max Temperature | Number | Highest air temperature forecast for the day, in °C. |
| Min Temperature | Number | Lowest air temperature forecast for the day, in °C. |
| Precipitation Sum | Number | Total precipitation forecast for the day, in mm. |
| Weather Code | Number | Raw WMO weather code for the day. |
| Weather Description | Text | Plain-language reading of the day's weather code — see [Weather Codes](pages/weather-codes.md). |

## Why dates and times are Text

Open-Meteo reports times and dates **local to the place you asked about, with no UTC offset
attached** — `2026-12-15T10:15` and `2026-12-15`. Storing those as a Krista Date would mean
converting to a single instant, which requires picking an offset the API did not supply and can
shift the value to the wrong day. The values are therefore passed through exactly as the service
returned them, with the location's **Timezone** alongside so the local reading is unambiguous.

## Units

Units are fixed by this extension and are not configurable:

| Measurement | Unit |
|---|---|
| Temperature (current, max, min) | °C |
| Relative Humidity | % |
| Wind Speed | km/h |
| Precipitation Sum | mm |
