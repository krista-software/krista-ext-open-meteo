# Overview

Open-Meteo connects Krista to the [Open-Meteo](https://open-meteo.com) Forecast API, a free public
weather service. Use it to read the weather at any point on Earth — right now, or for the days
ahead — directly from Krista workflows and agents.

## Use cases

- **React to current conditions** — check the temperature, humidity, wind speed and sky conditions
  at a site before dispatching a crew, scheduling an outdoor task, or alerting a customer.
- **Plan against the days ahead** — pull a short daily forecast for a location and branch on the
  high, the low, the rainfall total, or the weather description.

## What you can do

The extension exposes **4 requests across 2 areas** — see
[Supported Requests](pages/supported-requests.md) for the full list, or the sidebar for each
request's detailed page.

| Area | Requests |
|---|---|
| Weather | [Get Current Weather](pages/GetCurrentWeather.md), [Get Daily Forecast](pages/GetDailyForecast.md) |
| Setup | [Test Connection](pages/TestConnection.md), [Health Check](pages/HealthCheck.md) |

Both Weather requests are available to Krista AI agents as tools, so an agent can answer a weather
question without a workflow being built first.

## Locations are coordinates, not place names

Every request takes a **Latitude** and a **Longitude** in decimal degrees. Open-Meteo's Forecast API
does not look up place names, and this extension does not add a geocoding step — so the coordinate
has to come from wherever your workflow already holds the location (a customer record, a site
address that has already been geocoded, a map pin).

Open-Meteo resolves the location's own timezone automatically, so the times and dates that come back
are local to the place you asked about, not to the Krista appliance.

## Before you start

1. There are no credentials to obtain — see [Authentication](pages/Authentication.md).
2. Confirm the Setup tab — see [Configuration](pages/ExtensionConfiguration.md).
3. Run [Test Connection](pages/TestConnection.md) (Setup area) to verify connectivity.
