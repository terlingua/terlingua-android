---
title: "CORS: What It Enforces and What It Does Not"
questions:
  - id: "which-requests-preflight"
    type: "multiple"
    prompt: "A page on `https://app.example` calls an API on `https://api.example` with `fetch`. Which of these requests make the browser send an `OPTIONS` preflight first? Select all that apply."
    explanation: |-
      The Fetch standard skips the preflight only for requests a plain HTML page could already send: method `GET`, `HEAD` or `POST`; only CORS-safelisted request headers (such as `Accept`, `Accept-Language`, `Content-Language`, and `Content-Type` limited to `application/x-www-form-urlencoded`, `multipart/form-data` or `text/plain`). Anything else is preflighted, so the server can refuse before the request has side effects.

      - `PUT` is not a safelisted method, whatever the body.
      - `application/json` is not a safelisted content type.
      - `Authorization` is not a safelisted header.

      "A `POST` with form-encoded content" and "a plain `GET`" are simple requests and go straight out; the browser only checks the response afterwards to decide whether the script may read it. That is why simple cross-origin POSTs can still cause CSRF.
    options:
      - text: "A `POST` with `Content-Type: application/json`"
        correct: true
      - text: "A `GET` with an `Authorization: Bearer ...` header"
        correct: true
      - text: "A `POST` with `Content-Type: application/x-www-form-urlencoded`"
      - text: "A plain `GET` with no custom headers"
      - text: "A `PUT` request with a form-encoded body"
        correct: true
  - id: "wildcard-with-credentials"
    type: "single"
    prompt: "A script runs `fetch(\"https://api.example/me\", { credentials: \"include\" })` and the server answers with `Access-Control-Allow-Origin: *` and `Access-Control-Allow-Credentials: true`. What happens?"
    explanation: |-
      For credentialed requests (cookies, HTTP authentication, client certificates), the Fetch standard requires `Access-Control-Allow-Origin` to name the requesting origin exactly; the wildcard `*` is not accepted, and `Access-Control-Allow-Credentials: true` must be present. Here the request is a simple `GET`, so it is sent with cookies; when the response arrives, the CORS check fails and the promise rejects with a network error. The rule exists so that a server cannot accidentally expose every user's authenticated data to every site with one header.

      "`*` allows every origin" is true only for uncredentialed requests.

      "Refuses to send" is wrong for a simple request; the check happens on the response.

      "Strips the cookies and lets the script read it" describes no browser behaviour; credentials mode is decided before sending.

      Trace with the worked example's `can_read`: credentials and `*` give `False`.
    options:
      - text: "The script reads the response, since `*` allows every origin"
      - text: "It is sent with cookies, but the script cannot read the reply"
        correct: true
      - text: "The browser refuses to send the request at all"
      - text: "The browser strips the cookies and then lets the script read it"
  - id: "reflected-origin-credentials"
    type: "single"
    prompt: "An API echoes the request's `Origin` header into `Access-Control-Allow-Origin` and always adds `Access-Control-Allow-Credentials: true`. What can an attacker do?"
    explanation: |-
      Reflecting `Origin` turns the allow-list into "every origin". A victim who is logged in to the API visits `https://evil.example`; the attacker's script sends a credentialed `fetch`, the browser attaches the victim's cookies, the server answers with `Access-Control-Allow-Origin: https://evil.example` and credentials allowed, and the CORS check passes. The script reads the victim's data (profile, tokens, messages) and sends it home. This is strictly worse than `*`, which browsers at least refuse for credentials.

      "Browsers forbid reflecting" is false; the browser cannot tell a reflected value from an intended one.

      "CORS never exposes response bodies" is backwards; exposing bodies is what CORS headers do.

      "Only for users without cookies" reverses the impact: it is the authenticated users whose data leaks.

      Fix: compare `Origin` against an exact server-side allow-list and emit it only on a match (with `Vary: Origin`), or do not allow credentials cross-origin at all.
    options:
      - text: "Nothing, since browsers forbid reflecting the Origin header"
      - text: "Only send requests, as CORS never exposes response bodies"
      - text: "Read logged-in users' API data from any site they visit"
        correct: true
      - text: "Read responses only for users without cookies"
  - id: "cors-is-not-authz"
    type: "single"
    prompt: "An internal admin API answers CORS requests only for `https://admin.example` and calls that its access control. Why is that insufficient?"
    explanation: |-
      CORS is a browser mechanism that lets servers *relax* the same-origin policy for reading. The browser enforces it on behalf of the user, against scripts from other sites. A request from `curl`, a script on a server, or a mobile app carries whatever `Origin` its author wants, or none, and simply reads the response. Even in browsers, CORS does not stop simple requests from being sent. Authentication and authorization must be enforced by the server on every request: who is calling, and are they allowed to do this?

      "Reveals the admin origin" is a minor information leak, not the reason.

      "Preflights are cached" refers to `Access-Control-Max-Age`, which only spares repeated preflights for the same request shape; it does not disable the check.

      "Blocks only GET" is false; CORS read checks apply to every method, and non-simple methods are preflighted.
    options:
      - text: "CORS headers are visible to attackers, which reveals the admin origin"
      - text: "Preflights are cached, so the allow-list stops applying after a minute"
      - text: "CORS blocks only `GET`, so writes are never restricted"
      - text: "CORS only limits browser pages; other clients ignore it"
        correct: true
  - id: "null-origin-allowlist"
    type: "single"
    prompt: "A server's CORS allow-list includes the string `null` so that a local HTML tool opened from disk can call it with credentials. Which attacker page can also send `Origin: null`?"
    explanation: |-
      Browsers send `Origin: null` for opaque origins, which include sandboxed iframes without `allow-same-origin`, `data:` URLs, `file:` pages and some redirects. Any website can create a sandboxed iframe (`<iframe sandbox="allow-scripts" srcdoc="...">`) whose requests carry `Origin: null`. If the server allows `null` with credentials, every website can read authenticated responses.

      "Only files from disk" overlooks the other opaque-origin sources, which attackers control.

      "Only plain `http://`" is false; insecure pages have a normal origin such as `http://site.example`.

      "Only extensions" is false; no special permission is needed.

      Fix: never allow `null`; serve local tools from a real origin such as `http://localhost:port` and list it explicitly.
    options:
      - text: "A page that loads its script in a sandboxed `iframe`"
        correct: true
      - text: "None; `null` is sent only by files opened from disk"
      - text: "Only pages served over plain `http://`"
      - text: "Only browser extensions with special permissions"
  - id: "vary-origin-cache"
    type: "single"
    prompt: "An API returns `Access-Control-Allow-Origin` set to the caller's origin when it is on the allow-list, and a CDN caches the responses. Partner B starts getting CORS errors because responses carry partner A's origin. What is missing?"
    explanation: |-
      When a response depends on a request header, HTTP caches must be told so with `Vary`; otherwise they key the cache only on the URL and serve the first stored response to everyone. With a dynamic `Access-Control-Allow-Origin`, the response depends on `Origin`, so `Vary: Origin` is required. Without it, partner B gets partner A's header and the browser rejects the response; with a more permissive first response, the opposite failure could expose data to the wrong origin.

      "`*` with credentials" is invalid; browsers reject it.

      "`Access-Control-Max-Age: 0`" affects only the browser's preflight cache, not the CDN's response cache.

      "`Cache-Control: private`" tells shared caches not to store the response at all, which avoids the symptom by giving up CDN caching; it does not make caches compare origins.
    options:
      - text: "`Access-Control-Allow-Origin: *` together with credentials"
      - text: "`Vary: Origin`, so caches store a separate response per origin"
        correct: true
      - text: "`Access-Control-Max-Age: 0`, so preflights are never cached"
      - text: "`Cache-Control: private`, which forces CDNs to compare origins"
---
## Learning objectives

- State what CORS relaxes and who enforces it.
- Classify requests as simple or preflighted.
- Trace a credentialed CORS response check, including why `*` is rejected.
- Recognize CORS misconfigurations: reflected origins, `null`, missing `Vary: Origin`, and CORS used as authorization.

## The invariant

**CORS** (Cross-Origin Resource Sharing, defined in the WHATWG Fetch standard) is a way for a server to tell browsers that pages from *other* origins may read its responses. It only ever relaxes the same-origin policy; it never adds protection that was not there. The browser enforces it, on behalf of the user, against scripts running in the user's browser.

The browser distinguishes two kinds of cross-origin requests:

| Kind | Conditions | Browser behaviour |
|---|---|---|
| Simple | `GET`, `HEAD` or `POST`; safelisted headers only; `Content-Type` of `application/x-www-form-urlencoded`, `multipart/form-data` or `text/plain` | sends the request; checks the response before handing it to the script |
| Preflighted | anything else (`PUT`, `DELETE`, JSON bodies, `Authorization` or custom headers) | first sends `OPTIONS` with `Access-Control-Request-Method` and `-Headers`; sends the real request only if the server approves |

The read check on the response:

- Without credentials, `Access-Control-Allow-Origin` must be `*` or the exact requesting origin.
- With credentials (cookies, HTTP auth), it must be the exact origin, never `*`, and `Access-Control-Allow-Credentials: true` must be present.

Three invariants follow:

1. **CORS is not server-side authorization.** Non-browser clients ignore it, and simple requests reach the server regardless. The server must authenticate and authorize every request itself.
2. **A dynamic allow-list must be exact.** Reflecting the `Origin` header, matching by substring or suffix, or allowing `null` (which sandboxed iframes and `data:` URLs produce) with credentials hands every website read access to logged-in users' data.
3. **Responses that vary by origin must say so.** A dynamic `Access-Control-Allow-Origin` requires `Vary: Origin`, or shared caches serve one origin's header to another.

## Worked example

The browser's response check, reduced to its core rules:

```python
def can_read(origin: str, with_credentials: bool, headers: dict[str, str]) -> bool:
    """Simplified browser CORS check on the actual response."""
    allow = headers.get("Access-Control-Allow-Origin")
    if allow is None:
        return False
    if with_credentials:
        return allow == origin and headers.get("Access-Control-Allow-Credentials") == "true"
    return allow in ("*", origin)

cases = [
    ("public data, no credentials", False, {"Access-Control-Allow-Origin": "*"}),
    ("wildcard with credentials", True, {"Access-Control-Allow-Origin": "*",
                                          "Access-Control-Allow-Credentials": "true"}),
    ("exact origin with credentials", True, {"Access-Control-Allow-Origin": "https://app.example",
                                             "Access-Control-Allow-Credentials": "true"}),
    ("no CORS headers", False, {}),
]
for label, creds, hdrs in cases:
    print(f"{label:30} readable: {can_read('https://app.example', creds, hdrs)}")
```

Output:

```bash
public data, no credentials    readable: True
wildcard with credentials      readable: False
exact origin with credentials  readable: True
no CORS headers                readable: False
```

A preflight exchange for a JSON `PUT` with credentials, and the server's correct reply:

```bash
OPTIONS /orders/42 HTTP/1.1
Host: api.example
Origin: https://app.example
Access-Control-Request-Method: PUT
Access-Control-Request-Headers: content-type

HTTP/1.1 204 No Content
Access-Control-Allow-Origin: https://app.example
Access-Control-Allow-Credentials: true
Access-Control-Allow-Methods: PUT
Access-Control-Allow-Headers: content-type
Access-Control-Max-Age: 600
Vary: Origin
```

The client side:

```javascript
const res = await fetch("https://api.example/orders/42", {
  method: "PUT",
  credentials: "include",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ status: "shipped" }),
});
console.log(res.status);
```

## Where this shows up today

As of November 2026, CORS is specified in the WHATWG Fetch Living Standard, which superseded the separate W3C CORS Recommendation, and all major browsers refuse `*` for credentialed responses. Reflected-origin CORS with credentials remains a frequent finding in API security reviews.

## Pitfalls checklist

- Reflecting `Origin` or matching it with `endsWith`, `contains` or unanchored regular expressions.
- Allowing `null`, or allowing every subdomain when one of them may be compromised.
- Relying on CORS or the `Origin` header alone to protect state-changing endpoints.
- Forgetting `Vary: Origin` behind a CDN.
- Adding `Access-Control-Allow-Credentials: true` to public, cookie-free APIs.

## Key takeaways

- CORS relaxes the browser's read restriction; it is not access control.
- Simple requests are sent without a preflight; only the response read is checked.
- Credentialed CORS needs an exact origin; `*` is refused, and reflection is a vulnerability.
- Use instead of loose rules: an exact allow-list, `Vary: Origin`, and server-side authorization on every request.

## Sources

- WHATWG Fetch Living Standard, "CORS protocol" and "CORS-safelisted request-header".
- RFC 6454, *The Web Origin Concept*.
- OWASP Web Security Testing Guide, "Testing Cross Origin Resource Sharing".
- J. Kettle, "Exploiting CORS Misconfigurations for Bitcoins and Bounties", AppSec USA 2016.
- RFC 9111, *HTTP Caching* (Vary).
