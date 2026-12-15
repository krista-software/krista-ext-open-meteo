# Implementation Plan — Open-Meteo Weather Extension

## Extension summary

| Item | Value |
|---|---|
| Title | **Open-Meteo** (verbatim from the wizard) |
| Module / slug | `open-meteo` (Java package segment `openmeteo` — hyphens are illegal in Java packages) |
| Version | `1.0.0` |
| Package | `app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo` |
| Ecosystem | **ZZZ Test Sandbox** |
| Domain | **ZZZ Delete Me** |
| Provider / base URL | Open-Meteo — `https://api.open-meteo.com` |
| Framework | Framework 4 — `implementationModel = Krista_4_O` + `@Containerize(baseImageVersion = "3.6.2-sp3")`, `krista-apis` / `extension-impl-anno-processors` pinned to `1.0.127`, Java 21 |
| Single endpoint | `GET /v1/forecast` — called with two different query shapes |

## Authentication — **Pattern NONE**

You confirmed `none`, and the Open-Meteo free Forecast API genuinely requires no credentials, so the
two agree. Concretely:

- **No secured `@Field`s**, no API key, no token, no username/password, no `Authorization` header.
- No `RequestAuthenticator`, no OAuth, no JAX-RS auth application, no Authentication tab.
- Per your answer, the Setup tab carries **one non-secret field**: an editable **Base URL**
  pre-filled with `https://api.open-meteo.com`. It is configuration, not a credential — it does not
  make this Pattern A.
- `Test Connection` verifies reachability with a lightweight probe call rather than an auth check.

## Areas and requests

### Area: Weather — the two requests you asked for

| Request | Inputs | Output | External endpoint | Reuse |
|---|---|---|---|---|
| **Get Current Weather** | Latitude (Number, required), Longitude (Number, required) | `Entity(Current Weather)` | `GET /v1/forecast?latitude=…&longitude=…&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto` | **New** |
| **Get Daily Forecast** | Latitude (Number, required), Longitude (Number, required), Number Of Days (Number, optional, **1–7, default 3**) | `[ Entity(Daily Forecast Day) ]` + `Count` (Number) + `Timezone` (Text) | `GET /v1/forecast?latitude=…&longitude=…&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum&timezone=auto&forecast_days=…` | **New** |

Both are `QUERY_SYSTEM` (read-only GETs) and both are flagged `tool = true` — agent-callable over
MCP, per your answer.

### Area: Setup — framework-standard housekeeping

| Request | Inputs | Output | External endpoint | Reuse |
|---|---|---|---|---|
| Test Connection | — | Success (Boolean), Message (Text) | `GET /v1/forecast` probe | New |
| Health Check | — | Is Healthy (Boolean), Heap Used MB (Number), Details (Text) | `GET /v1/forecast` probe | New |

> **Flagging this for your call:** you said exactly two requests are in scope, and the two Weather
> requests are exactly those. The builder runbook mandates the standard `SetupArea` (Test Connection
> + Health Check) on every extension so an operator can verify the appliance reaches the external
> system. I have included it as framework scaffolding, not as added weather functionality. Say the
> word at plan approval and I will drop the Setup area entirely.

## Entities

Named vendor-agnostically (not "Open-Meteo Weather") so a future weather extension in this domain
can reuse them.

### `Current Weather`

| Field | Type | Source |
|---|---|---|
| Latitude | Number | `latitude` |
| Longitude | Number | `longitude` |
| Temperature | Number | `current.temperature_2m` (°C) |
| Relative Humidity | Number | `current.relative_humidity_2m` (%) |
| Wind Speed | Number | `current.wind_speed_10m` (km/h) |
| Weather Code | Number | `current.weather_code` |
| Weather Description | Text | derived from the WMO table |
| Observation Time | Text | `current.time` |
| Timezone | Text | `timezone` |

### `Daily Forecast Day`

| Field | Type | Source |
|---|---|---|
| Date | Text | `daily.time[i]` |
| Max Temperature | Number | `daily.temperature_2m_max[i]` (°C) |
| Min Temperature | Number | `daily.temperature_2m_min[i]` (°C) |
| Precipitation Sum | Number | `daily.precipitation_sum[i]` (mm) |
| Weather Code | Number | `daily.weather_code[i]` |
| Weather Description | Text | derived from the WMO table |

**Why Date / Observation Time are `Text`, not `Date`:** Krista's `@Field.Date` carries epoch millis,
but Open-Meteo returns zone-less local strings (`2026-12-15T10:15`, `2026-12-15`). Converting them
would mean inventing an offset and risks showing the wrong day. The strings are passed through exactly
as the API returned them, with the `Timezone` field alongside for context.

## Key implementation notes

- **Column-oriented daily response.** `daily` is parallel arrays, not a list of objects. The
  transformer zips index *i* across `time`, `weather_code`, `temperature_2m_max`,
  `temperature_2m_min`, `precipitation_sum` into one `Daily Forecast Day` per day, and fails cleanly
  if the array lengths disagree rather than indexing out of bounds.
- **WMO code table** — all 28 codes from your requirement, verbatim (0 clear sky … 99 thunderstorm
  with heavy hail), in one shared lookup used by both requests. Per your answer, an unlisted code
  yields `Unknown (code N)` with the raw code preserved in the `Weather Code` field.
- **400 handling** — the API's `reason` string is surfaced as the error message, unaltered.
- **Input validation before the HTTP call** — latitude −90..90, longitude −180..180, Number Of Days
  an integer 1..7 (your stated range, narrower than the API's 1–16; kept as you specified).
- `timezone=auto` on every call, as specified.

## Capabilities

| Capability | Enabled | Why |
|---|---|---|
| MCP (`tool = true`) | **Yes** | Your answer — both weather requests are agent-callable |
| Entity search | No | No searchable object store; weather is fetched by coordinate, not browsed |
| Webhooks / WAIT_FOR_EVENT | No | Open-Meteo pushes nothing |
| Solutions tab | No | Not requested |
| File handling | No | JSON only, no uploads or downloads |

## Domain reuse

`domain-catalog.json` reports **`found: false`** for ZZZ Test Sandbox / ZZZ Delete Me — the domain has
never been through a global-catalog publish, so it contains no areas, entities, or requests. There was
nothing to match against and nothing to confirm with you, so **every item is new**: 4 requests
(2 weather + 2 Setup) and 2 entities. Nothing was excluded from scope. New items are named
generically so the next extension in this domain can reuse them.

## Testing

Pure-Java unit tests (no Krista runtime) over the transformer, validation, and query-building logic —
23 cases in total, including both documented sample payloads mapped field-by-field, the WMO lookup
(known codes plus the unknown-code fallback), every boundary of latitude/longitude/Number Of Days,
mismatched-array defence, and the 400 `reason` passthrough. Full list in `implementation-plan.json`.

## ⚠️ Placeholder IDs — must be replaced before deploy

Because ZZZ Test Sandbox / ZZZ Delete Me is not a registered, published domain, these compile but
**will not bind to the Krista catalog** until swapped for the real registered values:

| Placeholder | Used in | Action |
|---|---|---|
| `{{DOMAIN_ID}}` — generated `catEntryDomain_<uuid>` | `@Domain` on every Area and Entity | Replace with the registered domain id |
| `{{ECOSYSTEM_ID}}` — generated `catEntryEcosystem_<uuid>` | `@Domain` on every Area and Entity | Replace with the registered ecosystem id |
| `{{ECOSYSTEM_VERSION}}` — generated UUID | `@Domain` | Replace with the registered version |

Request ids (`localDomainRequest_<uuid>`) and entity ids (`localDomainEntity_<uuid>`) are **local to
this extension** — generated stably from the extension/area/method name and correct as-is.

**Scope reminder:** the build stops at `build/libs/open-meteo-1.0.0.jar`. Binding the domain and
deploying to a Krista appliance are separate steps needing registered infrastructure.
