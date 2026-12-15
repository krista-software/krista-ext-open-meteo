# Configuration

The extension is configured through the **Setup** tab in Krista. Configuration is stored
per-invoker — each invoker keeps its own independent connection and settings.

There is very little to configure: Open-Meteo's Forecast API takes no credentials, so the Setup tab
carries a single, optional field.

## Setup tab fields

| Field | Required | Default | Description |
|-------|----------|---------|-------------|
| Base URL | No | `https://api.open-meteo.com` | The Open-Meteo Forecast API host. Not a secret and not sent as a credential. Leave it at the default unless you need to point the extension at a different Open-Meteo endpoint. |

That is the complete list — there is no API key, token, client ID, client secret, username, or
password field, because the service does not use any.

## Required vs optional

The extension validates the configuration when you save it:

1. **Base URL** — if you supply a value, it must be an absolute address starting with `http://` or
   `https://`. A value like `api.open-meteo.com` is rejected with a message naming the problem.
   Leaving the field empty is allowed and falls back to the default.
2. **Reachability** — saving also makes one real, lightweight forecast call to the configured host.
   If the host cannot be reached, the save is rejected with the underlying error, so a typo in the
   Base URL is caught immediately rather than at the first business request.

Trailing slashes are trimmed automatically, so `https://api.open-meteo.com/` and
`https://api.open-meteo.com` behave identically.

## Notes

- **Per-invoker configuration.** If you run several invokers, each can point at a different host.
- **Changing the Base URL takes effect immediately** — the extension rebuilds its HTTP client from
  the current configuration on every request, so there is nothing to restart.
- **Verify with Test Connection.** After saving, run [Test Connection](pages/TestConnection.md) in
  the Setup area, or use the Setup tab's own Test Connection button — both make the same real call.
