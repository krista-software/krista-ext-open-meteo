# Test Connection

## Overview

Confirms that this Krista appliance can actually reach the configured Open-Meteo host. Because the
API takes no credentials, there is nothing to authenticate — this verifies connectivity and that
the host answers a real forecast call.

## Request Details

- **Area**: Setup
- **Type**: QUERY_SYSTEM
- **External API**: `GET /v1/forecast?latitude=0&longitude=0&current=temperature_2m&timezone=auto`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters

None.

## Output Parameters

| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | `true` when the host answered successfully. |
| Message | Text | A plain-language result naming the host that was contacted, or the reason the call failed. |

## Example

**Input**: none

**Output** (healthy): Success=`true`, Message=`Connected to https://api.open-meteo.com. The
Open-Meteo Forecast API needs no credentials.`

**Output** (host unreachable): Success=`false`, Message=`Could not reach
https://api.open-meteo.com: ...` followed by the underlying error.

## Error Handling

This request does not fail the workflow on a connection problem — it reports it. A failure always
comes back as Success=`false` with the reason in Message, so a workflow can branch on it.

Common causes of Success=`false`:

- The appliance has no outbound network route to the configured host.
- The **Base URL** is mistyped or points somewhere that is not an Open-Meteo endpoint — see
  [Configuration](pages/ExtensionConfiguration.md).
- Open-Meteo is rate limiting or temporarily unavailable.

## Business Rules

1. The probe is deliberately the cheapest real call the API supports — one current-temperature
   reading at coordinate 0,0 — so running it often is harmless.
2. It calls the **same host and the same endpoint** as the business requests, so a pass genuinely
   predicts that [Get Current Weather](pages/GetCurrentWeather.md) and
   [Get Daily Forecast](pages/GetDailyForecast.md) can reach the service.
3. The Setup tab's own **Test Connection** button makes the same call. The difference is that the
   button tests the configuration you are about to save, while this catalog request tests the
   configuration already saved for the invoker.

## Related Requests

- [Health Check](pages/HealthCheck.md) — the same connectivity probe plus extension memory use.
