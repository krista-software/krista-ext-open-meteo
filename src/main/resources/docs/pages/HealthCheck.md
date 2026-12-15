# Health Check

## Overview

Reports whether the extension itself is healthy — how much heap it is using — and whether the
configured Open-Meteo host is responding. Use it for monitoring; use
[Test Connection](pages/TestConnection.md) when you only care about connectivity.

## Request Details

- **Area**: Setup
- **Type**: CHANGE_SYSTEM
- **External API**: `GET /v1/forecast?latitude=0&longitude=0&current=temperature_2m&timezone=auto`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters

None.

## Output Parameters

| Parameter | Type | Description |
|---|---|---|
| Is Healthy | Boolean | `true` when the Open-Meteo host responded to the probe call. |
| Heap Used MB | Number | Heap memory currently used by the extension, in megabytes. |
| Details | Text | A plain-language summary, including the failure reason when the host did not respond. |

## Example

**Input**: none

**Output** (healthy): Is Healthy=`true`, Heap Used MB=`64`, Details=`Extension is running and
https://api.open-meteo.com is responding.`

**Output** (host down): Is Healthy=`false`, Heap Used MB=`64`, Details=`Extension is running but
https://api.open-meteo.com is not responding: ...` followed by the underlying error.

## Error Handling

Like [Test Connection](pages/TestConnection.md), this request reports problems rather than throwing
them: a host that does not answer produces Is Healthy=`false` with the reason in Details, and
Heap Used MB is still reported. That way a monitoring workflow can distinguish "the extension is
down" from "the weather service is down".

## Business Rules

1. Heap Used MB is read from the JVM running the extension, so it is reported even when the
   external host is unreachable.
2. The connectivity probe is the same cheap call [Test Connection](pages/TestConnection.md) makes.
3. This request is typed CHANGE_SYSTEM by Krista convention for health endpoints; it changes
   nothing in Open-Meteo and is safe to call repeatedly.

## Related Requests

- [Test Connection](pages/TestConnection.md) — connectivity only, with a simpler result.
