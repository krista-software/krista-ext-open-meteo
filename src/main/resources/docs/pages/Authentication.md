# Authentication

**Open-Meteo's Forecast API requires no authentication.** It is a free public service: there is no
account to create, no API key to request, no token to paste, and no sign-in step. This extension is
built accordingly.

## What this means in practice

- The **Setup tab has no credential fields** — no API key, token, client ID, client secret,
  username, or password. See [Configuration](pages/ExtensionConfiguration.md) for the one field it
  does have.
- There is **no Authentication tab**, because there would be nothing for it to collect.
- The extension **sends no `Authorization` header** on any request.
- There is **nothing stored** that would need rotating, expiring, or revoking.

## Obtaining credentials

Nothing to obtain. You can configure the extension and start calling it immediately after install.

## Required scopes / permissions

| Scope / Permission | Why it's needed |
|---|---|
| None | The Open-Meteo Forecast API is unauthenticated; no scope or permission grant applies. |

The only access requirement is a network one: the Krista appliance must be able to reach
`https://api.open-meteo.com` (or whatever host is configured as the Base URL) over HTTPS.

## Verifying

Run **Test Connection** in the Setup area — see [Test Connection](pages/TestConnection.md). Because
there are no credentials to check, it verifies the one thing that can genuinely be wrong: whether
the configured host answers a real forecast call. A failure returns the underlying reason, such as
an unreachable host or a mistyped Base URL.

## If you see an authentication error

A 401 or 403 from the configured host is unexpected for the public Open-Meteo API. If one appears,
the usual cause is that the **Base URL** points at something other than a public Open-Meteo
endpoint — for example a proxy or a paid service that does require credentials. Check the Base URL
in [Configuration](pages/ExtensionConfiguration.md). This extension cannot supply credentials to
such a host.
