---
title: "CSRF and SameSite Cookies"
questions:
  - id: "cross-site-post-cookies"
    type: "single"
    prompt: "`bank.example` sets three cookies: `sid` (`SameSite=Lax`), `pref` (`SameSite=None; Secure`) and `track` (`SameSite=Strict`). A page on `evil.example` auto-submits a `POST` form to `https://bank.example/transfer`. Ignoring third-party-cookie blocking, which cookies does the browser attach?"
    explanation: |-
      The request is cross-site (initiated by `evil.example`), even though it is a top-level navigation.

      - `Strict` cookies are sent only on same-site requests: `track` is withheld.
      - `Lax` cookies are sent cross-site only on top-level navigations with safe methods (`GET`, `HEAD`); this is a `POST`, so `sid` is withheld.
      - `None` cookies are sent on all requests (they must be `Secure`): `pref` is sent.

      "`sid` and `pref`" forgets that Lax excludes cross-site `POST`, the protection Lax was designed for.

      "All three" describes cookies before SameSite existed.

      "None of them" overlooks `SameSite=None`, which opts back into cross-site sending.

      Because the session cookie `sid` is withheld, this particular form post arrives unauthenticated.
    options:
      - text: "`sid` and `pref`"
      - text: "Only `pref`"
        correct: true
      - text: "All three"
      - text: "None of them"
  - id: "cross-site-link-cookies"
    type: "single"
    prompt: "With the same three cookies, a user on `evil.example` clicks an ordinary link to `https://bank.example/account` (a top-level `GET` navigation). Which cookies are attached?"
    explanation: |-
      This request is still cross-site, but now it is a top-level navigation with a safe method.

      - `Lax` permits exactly this case, so `sid` is sent: users arriving from a link stay logged in.
      - `None` is always sent, so `pref` is sent.
      - `Strict` never goes on cross-site requests, so `track` is withheld; a site using only Strict session cookies shows a logged-out page to users who arrive from external links until they navigate again.

      "Only `pref`" applies the POST rule to a GET navigation.

      "All three" ignores Strict.

      "Only `track`" reverses Strict's meaning.

      The consequence: any state-changing endpoint reachable by a top-level `GET` is still exposed to cross-site requests carrying a Lax session cookie.
    options:
      - text: "Only `pref`"
      - text: "All three"
      - text: "`sid` and `pref`"
        correct: true
      - text: "Only `track`"
  - id: "state-changing-get"
    type: "single"
    prompt: "A site's session cookie is `SameSite=Lax`. Its transfer endpoint is `GET /transfer?to=...&amount=...`, with no CSRF token. What is the flaw?"
    explanation: |-
      Lax sends cookies on cross-site top-level navigations with safe methods, on the assumption that `GET` does not change state. An attacker who gets the victim to follow a link, or who redirects or navigates the top-level window to `/transfer?to=attacker&amount=5000`, triggers the transfer with the victim's session. HTTP semantics (RFC 9110) define `GET` as safe; violating that turns Lax's exception into a CSRF hole.

      "Lax blocks every cross-site request" is false; top-level `GET` navigations are allowed.

      "GET requests cannot carry cookies" is false.

      "Only that the amount appears in logs" is a real but secondary issue.

      Fix: make state changes `POST` (or `PUT`/`DELETE`), require a CSRF token, and check `Origin` or `Sec-Fetch-Site`.
    options:
      - text: "Lax blocks every cross-site request, so this endpoint is safe"
      - text: "GET requests cannot carry cookies, so the transfer always fails"
      - text: "The flaw is only that the amount appears in server logs"
      - text: "A cross-site link carries the Lax cookie, so the transfer runs"
        correct: true
  - id: "token-against-subdomain"
    type: "single"
    prompt: "An attacker controls `blog.example.com` and can set cookies for `.example.com`. Which CSRF defense for `app.example.com` still holds?"
    explanation: |-
      A token is only as good as the attacker's inability to know or set it. A synchronizer token stored in the server-side session, or a token computed as HMAC(server key, session id), cannot be forged by an attacker who lacks the key or the victim's session.

      "Unsigned double-submit" compares a cookie with a form field. The attacker on a sibling subdomain can set (toss) that cookie for `.example.com` to a value they choose and submit the same value in the form, so the check passes.

      "SameSite=Strict blocks sibling hosts" is false: `blog.example.com` and `app.example.com` are same-site, so SameSite offers no protection against a compromised subdomain.

      "Referer contains `example.com`" is a substring check that `blog.example.com`, or `example.com.evil.example`, satisfies; and Referer may be stripped.
    options:
      - text: "A token bound to the session server-side, such as an HMAC of the session id"
        correct: true
      - text: "A double-submit cookie compared with a form field, without signing"
      - text: "A `SameSite=Strict` session cookie, which blocks requests from sibling hosts"
      - text: "Checking that the `Referer` header contains `example.com`"
  - id: "samesite-and-subdomains"
    type: "single"
    prompt: "A team argues that `SameSite=Lax` alone makes CSRF tokens unnecessary for `app.example.com`. Which scenario still allows a forged state-changing `POST` with the session cookie?"
    explanation: |-
      SameSite classifies requests by *site* (scheme plus registrable domain). A request from `forum.example.com` to `app.example.com` is same-site, so even Strict cookies are attached. Any XSS, subdomain takeover (a dangling DNS record pointing at a released cloud resource) or user-content host under the same registrable domain can forge requests with full cookies. Tokens or origin checks still catch it, because they distinguish origins, not sites.

      "A hidden `POST` form on `evil.example`" is cross-site; Lax withholds the cookie.

      "An `img` tag" is a cross-site subresource `GET`; Lax withholds the cookie.

      "A credentialed `fetch` from `evil.example`" is cross-site and not a top-level navigation; Lax withholds the cookie.

      SameSite is a valuable default layer, not a complete CSRF defense.
    options:
      - text: "A page on `evil.example` submits a hidden `POST` form"
      - text: "An XSS or takeover on `forum.example.com` submits the form"
        correct: true
      - text: "An `img` tag on `evil.example` points at the endpoint"
      - text: "A `fetch` from `evil.example` with `credentials: \"include\"`"
  - id: "default-samesite-browsers"
    type: "single"
    prompt: "As of November 2026, a site sets its session cookie with no `SameSite` attribute. How do current browsers treat it?"
    explanation: |-
      Chrome began treating cookies without a `SameSite` attribute as `Lax` in Chrome 80 (February 2020). Firefox tested the same default but, according to MDN/caniuse compatibility data, still ships it disabled by default, and Safari has not adopted it. A missing attribute therefore gives different CSRF exposure in different browsers, and the published cookie RFC (6265) predates SameSite entirely; the 6265bis draft adds the attribute.

      "Every browser treats it as Lax, per the RFC" is false on both counts.

      "Every browser treats it as Strict" has never been a default anywhere.

      "Browsers reject cookies that omit the attribute" is false; only `SameSite=None` without `Secure` is rejected.

      Set the attribute explicitly, and keep tokens or origin checks, so behaviour does not depend on the browser.
    options:
      - text: "Every major browser treats it as Lax, per the cookie RFC"
      - text: "Every major browser treats it as Strict"
      - text: "Chrome treats it as Lax; Firefox and Safari do not by default"
        correct: true
      - text: "Browsers reject cookies that omit the attribute"
---
## Learning objectives

- Explain CSRF as ambient authority attached to cross-site requests.
- Predict which cookies `Strict`, `Lax` and `None` attach in a given request.
- Choose CSRF defenses that survive subdomain compromise.
- Explain why `GET` must stay safe when cookies are `Lax`.

## The invariant

Browsers attach cookies to requests automatically, based on where the request goes, not on which page caused it. A session cookie is therefore **ambient authority**: a request that a hostile page triggers to your site (a form post, a link, an image) arrives with the user's credentials. **Cross-site request forgery (CSRF)** exploits exactly that. The attacker cannot read the response (same-origin policy), but the side effect happens.

Defenses work by making the server able to tell an intended request from a forged one:

- **Synchronizer token.** A random value stored in the session and embedded in each form; the server compares the submitted value, in constant time. An attacker on another origin cannot read it.
- **Signed double-submit.** A token equal to HMAC(server key, session id) placed in a cookie and in the request; unsigned double-submit fails against anyone who can set cookies for the domain.
- **Origin checks.** Verify the `Origin` header (or the `Sec-Fetch-Site` fetch-metadata header) against your own origin on state-changing requests.
- **SameSite cookies.** The `SameSite` attribute limits when the browser attaches a cookie:

| Attribute | Same-site requests | Cross-site top-level GET navigation | Other cross-site requests (POST forms, fetch, img, iframes) |
|---|---|---|---|
| `Strict` | sent | not sent | not sent |
| `Lax` | sent | sent | not sent |
| `None` (requires `Secure`) | sent | sent | sent (subject to third-party-cookie blocking) |

Two invariants limit SameSite:

1. **It is about sites, not origins.** Every subdomain of the registrable domain is same-site. A compromised or user-controlled subdomain sends fully credentialed requests.
2. **Lax trusts `GET`.** It lets top-level `GET` navigations carry cookies, so a state-changing `GET` endpoint is still forgeable. HTTP defines `GET` as safe; keep it that way.

Hence the layered rule: state changes only on non-`GET` methods, a token or origin check on every state-changing request, and `SameSite=Lax` or `Strict` on session cookies as defense in depth.

## Worked example

A simplified model of the SameSite rules applied to the three cookies from the questions:

```python
def sends(samesite: str, same_site: bool, top_level_nav: bool, method: str) -> bool:
    if same_site or samesite == "None":
        return True
    if samesite == "Lax":
        return top_level_nav and method in ("GET", "HEAD")
    return False                                   # Strict

cookies = {"sid": "Lax", "pref": "None", "track": "Strict"}
scenarios = [
    ("evil.example auto-submits POST form", False, True, "POST"),
    ("user clicks link from evil.example", False, True, "GET"),
    ("evil.example loads <img src=bank>", False, False, "GET"),
    ("bank.example's own fetch", True, False, "POST"),
]
for label, same, nav, method in scenarios:
    sent = [name for name, attr in cookies.items() if sends(attr, same, nav, method)]
    print(f"{label:38} {sent}")
```

Output:

```bash
evil.example auto-submits POST form    ['pref']
user clicks link from evil.example     ['sid', 'pref']
evil.example loads <img src=bank>      ['pref']
bank.example's own fetch               ['sid', 'pref', 'track']
```

The model ignores third-party-cookie blocking, which may additionally withhold `pref` in embedded contexts. In ASP.NET Core, antiforgery tokens and cookie attributes are configured together:

```csharp
var builder = WebApplication.CreateBuilder(args);
builder.Services.AddAntiforgery();
builder.Services.ConfigureApplicationCookie(o =>
{
    o.Cookie.Name = "__Host-sid";
    o.Cookie.SameSite = SameSiteMode.Lax;
    o.Cookie.SecurePolicy = CookieSecurePolicy.Always;
    o.Cookie.HttpOnly = true;
});
var app = builder.Build();
app.UseAntiforgery();
```

## Where this shows up today

As of November 2026, Chrome treats cookies without a `SameSite` attribute as `Lax` (since Chrome 80), while compatibility data show the default disabled in Firefox and absent in Safari; the cookie specification update that defines SameSite (draft-ietf-httpbis-rfc6265bis) remains an Internet-Draft, with RFC 6265 still the published standard.

## Pitfalls checklist

- State-changing `GET` endpoints, including "unsubscribe" or "approve" links.
- Relying on SameSite alone while other subdomains host user content or third-party services.
- Unsigned double-submit cookies, or tokens not bound to the session.
- `Referer` or `Origin` checks done with substring matching.
- Leaving `SameSite` unset and inheriting browser-specific defaults.

## Key takeaways

- Cookies are ambient authority; CSRF rides on them without reading responses.
- `Lax` blocks cross-site POSTs and subresources but allows top-level `GET` navigations.
- SameSite works at site level, so it does not stop attacks from sibling subdomains.
- Use instead of any single mechanism: safe `GET`, session-bound tokens or origin checks, plus explicit `SameSite` on session cookies.

## Sources

- RFC 6265, *HTTP State Management Mechanism*; draft-ietf-httpbis-rfc6265bis, *Cookies: HTTP State Management Mechanism* (Internet-Draft, revision published 17 November 2026).
- OWASP Cheat Sheet Series, *Cross-Site Request Forgery Prevention Cheat Sheet*.
- W3C, *Fetch Metadata Request Headers* (`Sec-Fetch-Site`).
- Chromium Blog, "SameSite Cookie Changes in February" (Chrome 80), 2020; caniuse.com/MDN compatibility data for "SameSite defaults to Lax".
- RFC 9110, *HTTP Semantics*, safe methods.
