---
title: "XSS, HttpOnly and Cookie Prefixes"
questions:
  - id: "xss-defeats-csrf-tokens"
    type: "single"
    prompt: "A site has correct, session-bound CSRF tokens on every form. An attacker finds a stored XSS bug on the same origin. Why do the tokens no longer help?"
    explanation: |-
      CSRF defenses distinguish requests caused by *other* origins from those caused by the site itself. Script injected by XSS executes in the site's origin, so the same-origin policy grants it everything the site's own code has: it can load a form, read the token from the DOM, and submit a request with the token and the user's cookies. No CSRF control can tell that request apart from a legitimate one.

      "Forge the token's HMAC" is unnecessary; the script reads a valid token instead of forging one.

      "Tokens only stop GET requests" is backwards; tokens protect state-changing requests, typically POSTs.

      "XSS disables SameSite" is wrong: same-origin script sends same-site requests, which SameSite always allows. Nothing was disabled; the request simply is not cross-site.

      XSS must be prevented at its source: contextual output encoding, safe templating, Content Security Policy, and treating all user input as data.
    options:
      - text: "XSS lets the attacker forge the token's HMAC without the server key"
      - text: "Tokens only stop GET requests, and XSS sends POST requests"
      - text: "Injected script runs as the site, reads the token and submits it"
        correct: true
      - text: "XSS disables SameSite, which the tokens depend on to work"
  - id: "httponly-limits"
    type: "single"
    prompt: "A session cookie is `HttpOnly; Secure; SameSite=Lax`. An attacker gets script execution on the site through XSS. What can the script do?"
    explanation: |-
      `HttpOnly` hides the cookie from `document.cookie` and other script APIs. That stops one thing: exfiltrating the session identifier for use from the attacker's own machine. It does not stop the browser from attaching the cookie to requests, so the injected script can call any API as the user, read the responses (they are same-origin) and act within the page's lifetime: change the email address, read messages, make purchases.

      "Nothing that needs the session" overstates `HttpOnly`; it controls script *access* to the value, not use of the session.

      "Read the cookie through `document.cookie`" is exactly what `HttpOnly` prevents.

      "SameSite blocks the script's POSTs" is false; the script's requests are same-site.

      `HttpOnly` is still worth setting: it limits the attack to the victim's browser and session lifetime, instead of a stolen credential usable anywhere.
    options:
      - text: "Nothing that needs the session, since `HttpOnly` blocks scripts"
      - text: "Read the cookie through `document.cookie` and send it elsewhere"
      - text: "Only read pages, because `SameSite` blocks the script's POSTs"
      - text: "Act as the user from the page, without reading the cookie"
        correct: true
  - id: "host-prefix-acceptance"
    type: "single"
    prompt: "`https://app.example.com` sends one of these headers. Which one does the browser accept?"
    explanation: |-
      A cookie whose name starts with `__Host-` is accepted only if it has the `Secure` attribute, was set from a secure origin, has `Path=/`, and has no `Domain` attribute. Together these make it host-only, HTTPS-only and site-wide, so no other host (including sibling subdomains) can set or shadow it.

      - With `Domain=app.example.com`: rejected, because any `Domain` attribute is forbidden, even one naming the same host.
      - Without `Secure`: rejected.
      - With `Path=/app`: rejected, because the path must be `/`.

      Only the first header satisfies all four rules, as the worked example's checker confirms. The weaker `__Secure-` prefix requires only `Secure` and a secure origin.
    options:
      - text: "`Set-Cookie: __Host-sid=1; Secure; Path=/`"
        correct: true
      - text: "`Set-Cookie: __Host-sid=1; Secure; Path=/; Domain=app.example.com`"
      - text: "`Set-Cookie: __Host-sid=1; Path=/`"
      - text: "`Set-Cookie: __Host-sid=1; Secure; Path=/app`"
  - id: "jwt-in-localstorage"
    type: "single"
    prompt: "A single-page app stores a 24-hour access JWT in `localStorage` and sends it as a bearer token. An XSS bug is found. What makes this worse than an `HttpOnly` session cookie?"
    explanation: |-
      Anything JavaScript can read, injected JavaScript can read. With the token in `localStorage`, the attack script sends it to the attacker, who then uses it from their own machine, for as long as the token is valid (24 hours here), even after the victim closes the tab. With an `HttpOnly` cookie, the attacker can act only through the victim's live browser session.

      "Shared with all other origins" is false; `localStorage` is per-origin.

      "Bearer tokens cause CSRF" is backwards: tokens attached by script are *not* sent automatically, which is why bearer-token APIs are naturally resistant to CSRF.

      "Same impact" ignores exfiltration and lifetime.

      Mitigations: keep long-lived credentials in `HttpOnly; Secure` cookies (or a backend-for-frontend), keep access tokens short-lived, bind tokens to the client where possible, and use a strict Content Security Policy.
    options:
      - text: "`localStorage` is shared with all other origins in the browser"
      - text: "Script can copy it and reuse it anywhere until it expires"
        correct: true
      - text: "Bearer tokens are sent on cross-site requests, causing CSRF"
      - text: "Nothing; XSS has the same impact for either storage choice"
  - id: "cookie-attribute-effects"
    type: "multiple"
    prompt: "Which statements about cookie attributes are true? Select all that apply."
    explanation: |-
      - `Secure` restricts sending to secure channels, and the current cookie rules also stop non-secure origins from setting or overwriting `Secure` cookies.
      - `Domain=example.com` widens scope to the domain and all its subdomains; it never narrows it.
      - Without `Domain`, the cookie is host-only: sent back only to the exact host that set it. This is the safer default.

      "`Path=/admin` stops scripts on other paths" is false: `Path` controls which request URLs the cookie is attached to, but pages on other paths are the same origin and can read it, for example by opening `/admin` in an iframe. Path is not a security boundary.

      "`Secure` encrypts the value in storage" is false; `Secure` concerns transport only. The value is stored as set; sensitive values should be opaque identifiers.
    options:
      - text: "`Secure` cookies are sent only over HTTPS and cannot be set by `http://` pages"
        correct: true
      - text: "`Domain=example.com` sends the cookie to every subdomain of example.com"
        correct: true
      - text: "Omitting `Domain` makes the cookie host-only, for the exact host"
        correct: true
      - text: "`Path=/admin` stops scripts on other paths of the site from reading it"
      - text: "`Secure` encrypts the cookie's value in the browser's storage"
  - id: "cookie-tossing-order"
    type: "single"
    prompt: "A browser holds `sid=victim` (host-only for `app.example.com`, `Path=/`) and `sid=attacker`, which a compromised `blog.example.com` set with `Domain=example.com; Path=/account`. What `Cookie` header goes with a request to `https://app.example.com/account/settings`?"
    explanation: |-
      Both cookies match: the host-only cookie because the host is `app.example.com` and the path starts with `/`, the domain cookie because `app.example.com` is under `example.com` and the path starts with `/account`. They are different cookies (different domain and path), so neither replaces the other. RFC 6265 section 5.4 says cookies with longer paths are listed first, so the header is `sid=attacker; sid=victim`. Many frameworks read the first value, so the victim is silently placed into the attacker's session ("cookie tossing", enabling session fixation or login CSRF).

      "`sid=victim; sid=attacker`" ignores the path-length ordering.

      "Host-only cookies take priority" is not a rule; both are sent.

      "It replaced the victim's cookie" is false; replacement requires the same name, domain and path.

      Fix: name the session cookie `__Host-sid`; a sibling host cannot set a `__Host-` cookie, because the prefix forbids `Domain`.
    options:
      - text: "`sid=victim; sid=attacker`"
      - text: "`sid=victim` only, since host-only cookies take priority"
      - text: "`sid=attacker` only, since it replaced the victim's cookie"
      - text: "`sid=attacker; sid=victim`"
        correct: true
---
## Learning objectives

- Explain why XSS defeats CSRF defenses and what remains to protect.
- State exactly what `HttpOnly`, `Secure`, `Domain` and `Path` do.
- Apply the `__Host-` and `__Secure-` prefix rules.
- Explain cookie tossing from sibling subdomains and how prefixes prevent it.

## The invariant

**Cross-site scripting (XSS)** runs attacker-chosen script inside your origin. The same-origin policy then works *for* the attacker: the script can read the DOM, call your APIs with the user's cookies, read the responses, and obtain any token a legitimate page could. Every defense that distinguishes "requests from our pages" from "requests from elsewhere" (CSRF tokens, SameSite, origin checks) is bypassed, because the requests *are* from your pages. XSS is prevented at its source: contextual output encoding, frameworks that encode by default, sanitization of HTML input, and a strict **Content Security Policy** that blocks inline and unexpected scripts.

Cookie attributes limit the damage and close neighbouring holes, but each does one specific thing:

| Attribute | Effect | Does not |
|---|---|---|
| `HttpOnly` | hides the cookie from `document.cookie` and other script APIs | stop script from making requests that carry it |
| `Secure` | sent only over HTTPS; non-secure origins cannot set or overwrite it | encrypt the value at rest |
| `Domain=d` | sends to d and all its subdomains | restrict anything; omitting it gives a host-only cookie |
| `Path=/p` | attaches only to requests under /p | isolate it from same-origin pages on other paths |
| `SameSite` | limits cross-site attachment (previous section) | protect against same-site attackers |

**Cookies from siblings.** Any host under a registrable domain can set cookies for the parent domain. A compromised or user-controlled subdomain can therefore plant a cookie with your session cookie's name, scoped to the parent domain and a long path. Both cookies then reach your app, ordered with the longer path first, and code that reads the first value uses the attacker's.

**Prefixes** repair this by encoding rules in the name, which browsers enforce at set time:

- `__Secure-`: must be set with `Secure` from a secure origin.
- `__Host-`: must be set with `Secure` from a secure origin, with `Path=/` and no `Domain`. It is host-only and cannot be set by any other host.

Session cookies should be `__Host-` cookies with `HttpOnly`, `Secure` and an explicit `SameSite`. Tokens that script must read (bearer tokens in SPAs) are exposed to any XSS; keep them short-lived and keep long-lived credentials out of script reach.

## Worked example

A checker for the `__Host-` rules, and the cookie ordering that makes tossing work:

```python
def host_prefix_ok(attrs: dict[str, str | bool], secure_origin: bool) -> bool:
    """__Host- rules: Secure, set from a secure origin, Path=/, no Domain."""
    return (secure_origin and attrs.get("Secure") is True
            and attrs.get("Path") == "/" and "Domain" not in attrs)

candidates = {
    "__Host-sid=1; Secure; Path=/": {"Secure": True, "Path": "/"},
    "__Host-sid=1; Secure; Path=/; Domain=app.example.com": {"Secure": True, "Path": "/", "Domain": "app.example.com"},
    "__Host-sid=1; Path=/": {"Path": "/"},
    "__Host-sid=1; Secure; Path=/app": {"Secure": True, "Path": "/app"},
}
for header, attrs in candidates.items():
    print(f"{header:55} accepted: {host_prefix_ok(attrs, secure_origin=True)}")

# Cookies with longer paths are listed first (RFC 6265, section 5.4).
jar = [("sid", "victim", "/"), ("sid", "attacker", "/account")]
matching = [c for c in jar if "/account/settings".startswith(c[2])]
matching.sort(key=lambda c: len(c[2]), reverse=True)
print("Cookie:", "; ".join(f"{n}={v}" for n, v, _ in matching))
```

Output:

```bash
__Host-sid=1; Secure; Path=/                            accepted: True
__Host-sid=1; Secure; Path=/; Domain=app.example.com    accepted: False
__Host-sid=1; Path=/                                    accepted: False
__Host-sid=1; Secure; Path=/app                         accepted: False
Cookie: sid=attacker; sid=victim
```

The headers a hardened application sends with its session cookie and pages:

```bash
Set-Cookie: __Host-sid=4f9c2e7a1b8d4c03; Path=/; Secure; HttpOnly; SameSite=Lax
Content-Security-Policy: default-src 'self'; script-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'
```

## Where this shows up today

As of November 2026, cookie prefixes are specified in draft-ietf-httpbis-rfc6265bis (still an Internet-Draft) and supported by all major browsers, and the W3C Trusted Types API, which lets a CSP reject string-based DOM injection sinks, has shipped in Chromium-based browsers; CSP and output encoding remain the primary XSS controls everywhere.

## Pitfalls checklist

- Believing `HttpOnly` stops XSS from acting as the user.
- Storing long-lived tokens in `localStorage` or readable cookies.
- Setting `Domain=example.com` on session cookies "for convenience".
- Treating `Path` as an isolation boundary between applications on one host.
- Reading the first of several same-named cookies without using a `__Host-` name.

## Key takeaways

- XSS runs as your origin and defeats CSRF tokens, SameSite and origin checks.
- `HttpOnly` prevents cookie theft, not cookie use; `Secure` is about transport; `Domain` widens scope; `Path` isolates nothing.
- `__Host-` cookies are host-only, HTTPS-only and immune to tossing from sibling subdomains.
- Use instead of storage tricks: prevent XSS at the source (encoding, CSP), and keep session credentials in `__Host-` `HttpOnly` cookies.

## Sources

- RFC 6265, *HTTP State Management Mechanism*, sections 4.1.2 and 5.4; draft-ietf-httpbis-rfc6265bis, section 4.1.3 (cookie prefixes).
- OWASP Cheat Sheet Series, *Cross Site Scripting Prevention Cheat Sheet* and *Session Management Cheat Sheet*.
- W3C, *Content Security Policy Level 3*; W3C, *Trusted Types*.
- M. Squarcina et al., "Cookie Crumbles: Breaking and Fixing Web Session Integrity", USENIX Security 2023.
