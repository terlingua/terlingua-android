---
title: "Origins and the Same-Origin Policy"
questions:
  - id: "count-same-origin"
    type: "single"
    prompt: "A page is loaded from `https://app.example.com/dashboard`. How many of these URLs are same-origin with it: `https://app.example.com:443/settings`, `https://APP.example.com/a?b=1#top`, `http://app.example.com/dashboard`, `https://example.com/`, `https://app.example.com:8443/admin`?"
    explanation: |-
      An origin is the tuple (scheme, host, port), with the default port filled in when none is written (443 for https, 80 for http) and the host compared case-insensitively. The page's origin is (https, app.example.com, 443).

      - `https://app.example.com:443/settings`: explicit default port, same tuple. Same-origin.
      - `https://APP.example.com/a?b=1#top`: host case does not matter; path, query and fragment are not part of the origin. Same-origin.
      - `http://app.example.com/dashboard`: scheme differs (and the default port becomes 80). Cross-origin.
      - `https://example.com/`: host differs, even though it is the parent domain. Cross-origin.
      - `https://app.example.com:8443/admin`: port differs. Cross-origin.

      That gives 2. "1" usually forgets that an explicit `:443` equals the default. "3" counts the parent domain or the http URL as same-origin. "4" ignores ports.
    options:
      - text: "1"
      - text: "3"
      - text: "4"
      - text: "2"
        correct: true
  - id: "same-site-cross-origin"
    type: "single"
    prompt: "How do `https://shop.example.com` and `https://api.example.com` relate under the browser's definitions?"
    explanation: |-
      Origin compares the full host, so different subdomains are different origins: the same-origin policy separates them, and `fetch` between them is a CORS request. Site is coarser: two URLs are same-site when they share the scheme and the registrable domain (the "eTLD+1" from the Public Suffix List, here `example.com`). Same-site matters for SameSite cookies and some browser partitioning decisions.

      "Same-origin, since both are under example.com" confuses origin with site.

      "Cross-site" would require a different registrable domain or scheme (for example `example.net`, or `http://` versus `https://` under schemeful same-site rules).

      "Same-origin for cookies only" muddles two separate models: cookies are scoped by domain and path rules, not by origin, but that does not make the URLs same-origin.

      Practical consequence: a vulnerable subdomain is same-site with your main site, so SameSite cookies do not protect you from it.
    options:
      - text: "Same-site but cross-origin"
        correct: true
      - text: "Same-origin, since both are under example.com"
      - text: "Cross-site and cross-origin"
      - text: "Same-origin for cookies only, cross-origin for scripts"
  - id: "sop-blocks-reading"
    type: "single"
    prompt: "A page on `https://evil.example` runs `fetch(\"https://bank.example/transfer\", { method: \"POST\", body: form, credentials: \"include\" })`. The bank sends no CORS headers. What does the same-origin policy prevent?"
    explanation: |-
      The same-origin policy is primarily a *read* restriction: scripts may not read responses from other origins unless the server opts in with CORS. Sending is largely allowed, because the web always allowed cross-site form posts, image loads and links. A POST with a form-encoded or multipart body is a "simple" CORS request, so the browser sends it without a preflight, with cookies if their SameSite attributes allow, and then withholds the response from the script.

      "Never sees it" is the misconception behind many CSRF bugs: the side effect happens even though the attacker cannot read the result.

      "Only reading cookies" is wrong; the response body is what CORS withholds. (`document.cookie` of another origin was never readable.)

      "POST requests are exempt" is false; method does not exempt a response from the read restriction.

      This is why CSRF defenses (tokens, SameSite, origin checks) are needed in addition to the same-origin policy.
    options:
      - text: "Sending the request at all, so the bank never sees it"
      - text: "Reading the response; the request itself can still be sent"
        correct: true
      - text: "Only reading cookies; the response body is readable"
      - text: "Nothing, because POST requests are exempt from the policy"
  - id: "cookies-ignore-ports"
    type: "single"
    prompt: "A company runs its public site on `https://example.com` (port 443) and an internal admin tool on `https://example.com:8443`. What isolation do cookies give between them?"
    explanation: |-
      Cookies predate origins and have their own scoping: domain (and host-only flag) plus path, with `Secure` limiting them to secure connections. Port is not part of a cookie's scope. A cookie set by either service is sent to both, and either can overwrite the other's cookies of the same name. The two services are different origins for the same-origin policy, but not for cookies.

      "Full isolation" applies origin rules to cookies.

      "Unless `Domain=example.com` is set" confuses domain scoping with ports; even a host-only cookie for `example.com` goes to both ports.

      "`HttpOnly` cookies are isolated" is false; `HttpOnly` only hides a cookie from JavaScript.

      Fix: put sensitive services on their own hostnames (for example `admin.example.net`) and use `__Host-` cookies, which are host-only and path `/`.
    options:
      - text: "Full isolation, since the ports make them different origins"
      - text: "Isolation unless a cookie sets `Domain=example.com`"
      - text: "None by port; cookies for example.com are shared by both"
        correct: true
      - text: "Isolation for `HttpOnly` cookies, sharing for the rest"
  - id: "postmessage-no-origin-check"
    type: "single"
    prompt: "What is wrong with this handler in a page that embeds a payments widget?\n\n```javascript\nwindow.addEventListener(\"message\", (event) => {\n  if (event.data.type === \"setAmount\") applyAmount(event.data.amount);\n});\n```"
    explanation: |-
      `postMessage` is the sanctioned way for different origins to communicate, so the receiver must decide whom to trust. Any page that can obtain a reference to this window (an opener, a parent, an iframe, a popup it opened) can post a `setAmount` message. The fix is an exact allow-list check before acting, `if (event.origin !== "https://pay.example") return;`, and validation of the message shape. Senders, likewise, should pass an explicit target origin instead of `"*"`.

      "Limited to same-origin frames" is false; cross-origin messaging is its purpose.

      "`preventDefault()`" has no effect on message events' trust.

      "Data is always a string" is outdated; structured clone allows objects.
    options:
      - text: "`postMessage` is limited to same-origin frames, so it never fires"
      - text: "The handler must call `event.preventDefault()` to stop forgery"
      - text: "Message data is always a string, so `event.data.type` is undefined"
      - text: "Any window, of any origin, can send it messages; check `event.origin`"
        correct: true
  - id: "document-domain-relaxation"
    type: "single"
    prompt: "As of November 2026, two pages on `a.example.com` and `b.example.com` both run `document.domain = \"example.com\"` in current Chrome without special headers. What happens?"
    explanation: |-
      Historically, setting `document.domain` to a shared parent domain let same-site pages relax the same-origin policy and script each other synchronously, which weakened isolation for everything on the site. Chrome made the setter a no-op by default starting in Chrome 115 (2023), by placing pages in origin-keyed agent clusters; sites can opt back in only with the `Origin-Agent-Cluster: ?0` header. The section's invariant is the reason: origin, not site, is the isolation boundary.

      "Become same-origin" describes the old behaviour.

      "The setter throws" is false; the assignment silently does nothing.

      "Only the page that set it first" never matched any browser's rule; both pages had to opt in.

      The replacement is `postMessage` with origin checks, or the Channel Messaging API.
    options:
      - text: "The setter has no effect, so the pages stay cross-origin"
        correct: true
      - text: "Both pages become same-origin and can script each other"
      - text: "The setter throws, and the pages fail to load"
      - text: "Only the page that set it first gains access to the other"
---
## Learning objectives

- Compute an origin from a URL, including default ports.
- Distinguish origin from site and explain where each matters.
- Explain that the same-origin policy restricts reading far more than sending.
- Recognize where cookies and `postMessage` do not follow origin boundaries.

## The invariant

The browser's basic security boundary is the **origin**: the tuple (scheme, host, port). Two URLs are same-origin only if all three match after normalization: the scheme and host are compared case-insensitively, and an omitted port means the scheme's default (443 for `https`, 80 for `http`). Path, query and fragment are irrelevant. `https://example.com` and `https://app.example.com` are different origins; so are `https://example.com` and `https://example.com:8443`.

The **same-origin policy** keeps one origin's scripts from reading another origin's data: DOM, `localStorage`, IndexedDB, and responses to `fetch` or `XMLHttpRequest`. It is mainly a *read* restriction. Cross-origin *writes* and *embeds* were part of the web before the policy existed, so a page may still submit forms, load images and scripts, and send many `fetch` requests to other origins; it just cannot read the results without the server's consent through CORS (next section). Every attack that needs only a side effect (CSRF) lives in that gap.

A coarser notion, **site**, is the scheme plus the registrable domain (eTLD+1, from the Public Suffix List): `https://shop.example.com` and `https://api.example.com` are same-site but cross-origin. Site drives SameSite cookies and some partitioning decisions; it is not an isolation boundary between subdomains.

Older mechanisms follow their own rules:

- **Cookies** are scoped by domain and path. They ignore ports, can be set for a parent domain, and historically ignored the scheme (the `Secure` attribute and cookie prefixes, section 4, repair part of this).
- **`postMessage`** deliberately crosses origins, so receivers must check `event.origin` against an exact allow-list and senders must name a target origin.
- **`document.domain`** once let same-site pages merge into one origin. Browsers are removing it.

## Worked example

A small origin calculator that applies default ports and case-insensitive hosts:

```python
from urllib.parse import urlsplit

DEFAULT_PORTS = {"http": 80, "https": 443}

def origin(url: str) -> tuple[str, str, int]:
    u = urlsplit(url)
    return (u.scheme, u.hostname, u.port or DEFAULT_PORTS[u.scheme])

base = origin("https://app.example.com/dashboard")
for url in ["https://app.example.com:443/settings",
            "https://APP.example.com/a?b=1#top",
            "http://app.example.com/dashboard",
            "https://example.com/",
            "https://app.example.com:8443/admin"]:
    print(f"{url:40} same-origin: {origin(url) == base}")
```

Output:

```bash
https://app.example.com:443/settings     same-origin: True
https://APP.example.com/a?b=1#top        same-origin: True
http://app.example.com/dashboard         same-origin: False
https://example.com/                     same-origin: False
https://app.example.com:8443/admin       same-origin: False
```

(`urlsplit` lower-cases `hostname`, which is why the second URL matches.) A correct `postMessage` receiver checks the origin before anything else:

```javascript
const TRUSTED = "https://pay.example";

window.addEventListener("message", (event) => {
  if (event.origin !== TRUSTED) return;
  const msg = event.data;
  if (msg?.type === "setAmount" && Number.isInteger(msg.amount)) {
    applyAmount(msg.amount);
  }
});

function applyAmount(cents) {
  document.querySelector("#amount").textContent = (cents / 100).toFixed(2);
}
```

## Where this shows up today

As of November 2026, Chrome has made the `document.domain` setter a no-op by default since Chrome 115 (opt-out via `Origin-Agent-Cluster: ?0`), and the WHATWG HTML standard defines origin-keyed agent clusters as the mechanism. Origin, not site, is the boundary browsers keep strengthening.

## Pitfalls checklist

- Assuming the same-origin policy stops cross-origin requests from being sent.
- Treating subdomains as isolated from each other for cookies or SameSite.
- Running unrelated services on different ports of one hostname.
- Accepting `postMessage` events without an exact origin check, or sending with target `"*"`.
- Using substring or suffix checks (`origin.endsWith("example.com")`) that `evil-example.com` passes.

## Key takeaways

- An origin is (scheme, host, port) with default ports applied; path and query do not matter.
- The same-origin policy restricts reading; requests and their side effects still happen.
- Same-site is not same-origin; subdomains share a site, not an origin.
- Cookies ignore ports and can span subdomains; `postMessage` needs explicit origin checks.
- Use instead of origin relaxation: separate hostnames per trust level, CORS for reads, `postMessage` with exact origins.

## Sources

- RFC 6454, *The Web Origin Concept*, 2011.
- WHATWG HTML Living Standard, "Origin" and "Origin-keyed agent clusters"; WHATWG URL Standard (default ports).
- RFC 6265, *HTTP State Management Mechanism*, section 8.5 (weak confidentiality: cookies do not isolate by port).
- Chrome for Developers, "Chrome will disable modifying document.domain to relax the same-origin policy" (Chrome 115).
- Public Suffix List (publicsuffix.org).
