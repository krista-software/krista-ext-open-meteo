# Weather Codes

Open-Meteo reports sky conditions as a numeric **WMO weather code**. Both weather requests return
that raw number in **Weather Code** and its plain-language reading in **Weather Description**.

This is the official Open-Meteo interpretation table, used verbatim:

| Code | Description |
|---|---|
| 0 | Clear sky |
| 1 | Mainly clear |
| 2 | Partly cloudy |
| 3 | Overcast |
| 45 | Fog |
| 48 | Depositing rime fog |
| 51 | Light drizzle |
| 53 | Moderate drizzle |
| 55 | Dense drizzle |
| 56 | Light freezing drizzle |
| 57 | Dense freezing drizzle |
| 61 | Slight rain |
| 63 | Moderate rain |
| 65 | Heavy rain |
| 66 | Light freezing rain |
| 67 | Heavy freezing rain |
| 71 | Slight snow fall |
| 73 | Moderate snow fall |
| 75 | Heavy snow fall |
| 77 | Snow grains |
| 80 | Slight rain showers |
| 81 | Moderate rain showers |
| 82 | Violent rain showers |
| 85 | Slight snow showers |
| 86 | Heavy snow showers |
| 95 | Thunderstorm |
| 96 | Thunderstorm with slight hail |
| 99 | Thunderstorm with heavy hail |

## Codes outside this table

The table above is the complete official set — 28 codes. If Open-Meteo ever returns a code that is
not in it, the extension does **not** guess: **Weather Description** reads `Unknown (code N)`, where
`N` is the number the service sent, and **Weather Code** still carries that raw number. Nothing is
lost, and no made-up description is reported.

## Branching on weather in a workflow

Branch on **Weather Code** rather than on the description text when you need precise behaviour —
the numbers are stable, whereas descriptions are wording. The codes group naturally:

| Condition | Codes |
|---|---|
| Clear to cloudy | 0, 1, 2, 3 |
| Fog | 45, 48 |
| Drizzle | 51, 53, 55, 56, 57 |
| Rain | 61, 63, 65, 66, 67 |
| Snow | 71, 73, 75, 77, 85, 86 |
| Showers | 80, 81, 82 |
| Thunderstorm | 95, 96, 99 |

Used by [Get Current Weather](pages/GetCurrentWeather.md) and
[Get Daily Forecast](pages/GetDailyForecast.md); the fields are listed in
[Entities](pages/entities.md).
