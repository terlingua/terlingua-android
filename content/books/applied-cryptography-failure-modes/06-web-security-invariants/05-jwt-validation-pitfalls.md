---
title: "JWT Validation Pitfalls"
questions:
  - id: "decode-jwt-payload"
    type: "single"
    prompt: "A JWT's middle segment is `eyJzdWIiOiI0MiIsInJvbGUiOiJ1c2VyIiwiYXVkIjoib3JkZXJzLWFwaSIsImV4cCI6MTc2NDIwMTYwMH0`. What does it contain, and who can read it?"
    explanation: |-
      A JWS-signed JWT is three base64url segments: header, payload, signature. The payload is JSON encoded with base64url (no padding), not encrypted. Decoding this segment gives `{"sub":"42","role":"user","aud":"orders-api","exp":1764201600}`. Anyone who sees the token (the browser, a proxy, logs, browser extensions) can read it.

      "Ciphertext only the key holder can decrypt" confuses signing with encryption; only JWE encrypts.

      "The signature" is the third segment, and a signature does not reveal the key.

      "`role` admin, only the issuer can read it" misreads both the content and who can decode it.

      Never put secrets in a signed JWT's payload; it gives integrity, not confidentiality.
    options:
      - text: "Ciphertext that only the holder of the HS256 key can decrypt"
      - text: "The signature, from which the signing key can be derived"
      - text: "`sub` 42, `role` admin; only the API that issued it"
      - text: "`sub` 42, `role` user; anyone holding the token"
        correct: true
  - id: "alg-none-acceptance"
    type: "single"
    prompt: "A verifier reads the `alg` field from the token header and dispatches to the matching algorithm, and its library still implements `none`. What can an attacker do?"
    explanation: |-
      The `none` algorithm means "unsecured JWT": no signature at all. If the verifier lets the token choose its algorithm and `none` is available, the attacker edits the payload (`"role":"admin"`, a different `sub`, a later `exp`), sets `alg` to `none`, leaves the signature empty, and the verifier accepts it. RFC 8725 tells verifiers to allow only the algorithms they expect for each key.

      "Not base64url-encoded" is false; `none` tokens are well-formed.

      "Disables encryption" confuses JWS with JWE; signed JWTs are not encrypted in the first place.

      "Only extend expiry" understates it: with no signature, every claim is attacker-controlled.

      The worked example's verifier pins `HS256` and rejects `none`.
    options:
      - text: "Forge any claims with `\"alg\":\"none\"` and an empty signature"
        correct: true
      - text: "Nothing; `none` tokens are rejected because they are not base64url-encoded"
      - text: "Only read existing tokens, since `none` disables encryption rather than signing"
      - text: "Only extend a valid token's expiry, since the original signature must stay"
  - id: "rs256-hs256-confusion"
    type: "single"
    prompt: "An API verifies tokens with `jwt.verify(token, publicKeyPem)` and lets the token's header choose between `RS256` and `HS256`. What is the attack, and the fix?"
    explanation: |-
      With algorithm confusion, the same key bytes are interpreted differently depending on `alg`. For `RS256` the verifier treats `publicKeyPem` as an RSA public key; for `HS256` it treats the same bytes as an HMAC secret. The public key is public, so the attacker computes HMAC-SHA256 with those bytes over a forged header and payload, sets `alg` to `HS256`, and the verifier accepts it. The fix is to fix the algorithm per key on the verifier side (`algorithms=["RS256"]`, or a key object typed as RSA) and never let the token choose.

      "Factor the RSA key" is infeasible and unrelated.

      "Brute-force the HMAC secret" misses that the "secret" is the public key, already known.

      "Replay an old token" is a separate issue; `jti` checks do not stop forgery.
    options:
      - text: "Factor the RSA public key from many tokens; rotate keys every day"
      - text: "HMAC-sign with the public key as secret; pin RS256"
        correct: true
      - text: "Brute-force the HMAC secret offline; use a longer HMAC secret"
      - text: "Replay an old token after logout; add a `jti` replay check"
  - id: "exp-with-leeway"
    type: "single"
    prompt: "A token has `exp` = 1764201600. The server's clock reads 1764203000 and it allows 60 seconds of clock-skew leeway. What should validation conclude?"
    explanation: |-
      `exp` is a NumericDate: seconds since the Unix epoch after which the token must not be accepted. Now − exp = 1,764,203,000 − 1,764,201,600 = 1,400 seconds, so the token expired about 23 minutes ago. Leeway exists to absorb small clock differences between issuer and verifier; 60 seconds cannot cover 1,400.

      "Expires 1,400 seconds from now" reverses the subtraction.

      "Within a normal leeway of one hour" treats leeway as an extension of the token's life; large leeways quietly lengthen every token's validity.

      "Not valid for another 60 seconds" confuses `exp` with `nbf` (not before).
    options:
      - text: "Accept it: it expires 1,400 seconds from now"
      - text: "Accept it: 1,400 seconds is within a normal leeway of one hour"
      - text: "Reject it: it expired 1,400 s ago, past the 60 s leeway"
        correct: true
      - text: "Reject it: it will not be valid for another 60 seconds"
  - id: "claims-to-validate"
    type: "multiple"
    prompt: "After verifying a JWT's signature with the expected algorithm and key, which claim checks should a resource server perform? Select all that apply."
    explanation: |-
      A valid signature proves the issuer produced the token, not that it is meant for you or still current.

      - `exp`/`nbf` bound the token's lifetime.
      - `aud` stops a token issued for another service (with the same issuer and keys) from being replayed against yours.
      - `iss` ties the token to the issuer whose key you used, which matters when one verifier trusts several issuers.

      "`iat` equals the current time" would reject every token after its first second; `iat` records issue time and may be checked for plausibility, not equality.

      "`jti` on every token" is not required by RFC 7519. A `jti` helps detect replay of one-time tokens, which needs server-side state; it is a design choice, not a general validation rule.
    options:
      - text: "`iat` equals the current time to the second"
      - text: "`exp` (and `nbf`, if present) against the current time with small leeway"
        correct: true
      - text: "`aud` contains this API's identifier"
        correct: true
      - text: "`iss` equals the issuer this key belongs to"
        correct: true
      - text: "`jti` is present on every token, or the token is rejected"
  - id: "secrets-in-signed-jwt"
    type: "single"
    prompt: "A team puts customers' tax ID numbers into the payload of RS256-signed JWTs that the browser stores, arguing the tokens are \"cryptographically protected\". What is wrong?"
    explanation: |-
      A JWS signature lets anyone with the public key check that the token is unmodified; it does nothing to hide the payload, which is plain base64url-encoded JSON. The browser, extensions, logs, proxies, error trackers and anyone who receives a leaked token can read the tax IDs.

      "ES256 would encrypt the payload" is false; ES256 is another signature algorithm.

      "Encrypted, but the public key decrypts them" describes no real JWS behaviour; there is no encryption step.

      "Only the server holds the private key" protects against forgery, not against reading.

      Keep sensitive data server-side and put only an identifier in the token, or use JWE (encryption) if the data must travel.
    options:
      - text: "Signing gives integrity only; any holder can read the IDs"
        correct: true
      - text: "RS256 is weak; ES256 would encrypt the payload properly"
      - text: "Signed payloads are encrypted, but the public key decrypts them"
      - text: "Nothing, since only the server holds the RSA private key"
---
## Learning objectives

- Decode a JWT and explain what signing does and does not protect.
- Explain `alg: none` and algorithm-confusion attacks.
- Validate signature, algorithm, issuer, audience and lifetime correctly.
- Decide where tokens may be stored given XSS and CSRF.

## The invariant

A **JSON Web Token** (RFC 7519) is a set of claims, usually carried as a **JWS** (RFC 7515): `base64url(header).base64url(payload).base64url(signature)`. The header names the algorithm (`HS256` for HMAC-SHA256, `RS256` for RSA PKCS#1 v1.5 with SHA-256, `ES256`, `EdDSA`); the signature covers the first two segments. Three facts follow:

1. **Signed is not encrypted.** The payload is encoded, not hidden. Anyone with the token reads every claim.
2. **The token must not choose how it is verified.** The `alg` header is attacker-controlled input. If a verifier dispatches on it, the attacker picks `none` (no signature) or switches `RS256` to `HS256` so that the verifier uses the RSA *public* key as an HMAC secret, which the attacker also knows. The verifier must decide the algorithm from its own configuration, per key, and use key objects typed for that algorithm. The same applies to header fields that locate keys (`kid`, `jku`, `x5u`): treat them as lookups into your own trusted key set, never as URLs or file paths to fetch.
3. **A valid signature is necessary, not sufficient.** Check `exp` and `nbf` with small leeway, `iss` against the key's issuer, and `aud` against your own identifier, so that a token minted for one service cannot be replayed against another.

RFC 8725 (JWT Best Current Practices) codifies these rules: allow-list algorithms, validate all cryptographic operations, validate issuer and audience, use explicit typing (`typ`) to prevent one kind of JWT being accepted as another, and do not trust received claims.

**Storage.** A JWT is a bearer token: whoever holds it is the user until it expires. In `localStorage`, any XSS can copy it (previous section); in a cookie, it rides along on cross-site requests unless SameSite and CSRF defenses apply. Short lifetimes, refresh tokens held server-side or in `__Host-` `HttpOnly` cookies, and revocation for sensitive actions limit the blast radius.

## Worked example

Issue an HS256 token, decode its payload without any key, and verify it with the algorithm pinned:

```python
import base64, hashlib, hmac, json

def b64url(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode()

def b64url_decode(s: str) -> bytes:
    return base64.urlsafe_b64decode(s + "=" * (-len(s) % 4))

KEY = b"0123456789abcdef0123456789abcdef"            # demo key; use 32 random bytes

def sign_hs256(claims: dict) -> str:
    header = b64url(json.dumps({"alg": "HS256", "typ": "JWT"}, separators=(",", ":")).encode())
    payload = b64url(json.dumps(claims, separators=(",", ":")).encode())
    sig = hmac.new(KEY, f"{header}.{payload}".encode(), hashlib.sha256).digest()
    return f"{header}.{payload}.{b64url(sig)}"

def verify(token: str, now: int, audience: str) -> dict:
    header_b64, payload_b64, sig_b64 = token.split(".")
    header = json.loads(b64url_decode(header_b64))
    if header.get("alg") != "HS256":                  # pinned by the verifier, not the token
        raise ValueError("unexpected alg " + repr(header.get("alg")))
    expected = hmac.new(KEY, f"{header_b64}.{payload_b64}".encode(), hashlib.sha256).digest()
    if not hmac.compare_digest(expected, b64url_decode(sig_b64)):
        raise ValueError("bad signature")
    claims = json.loads(b64url_decode(payload_b64))
    if claims["exp"] + 60 < now:                       # 60 s leeway
        raise ValueError("expired")
    if claims["aud"] != audience:
        raise ValueError("wrong audience")
    return claims

token = sign_hs256({"sub": "42", "role": "user", "aud": "orders-api", "exp": 1764201600})
print(token.split(".")[1])
print(json.loads(b64url_decode(token.split(".")[1])))        # readable without any key
print(verify(token, now=1764201000, audience="orders-api")["sub"])

forged = b64url(b'{"alg":"none","typ":"JWT"}') + "." + token.split(".")[1] + "."
for label, t, now in [("alg none", forged, 1764201000), ("expired", token, 1764203000)]:
    try:
        verify(t, now, "orders-api")
    except ValueError as e:
        print(label, "->", e)
```

Output:

```bash
eyJzdWIiOiI0MiIsInJvbGUiOiJ1c2VyIiwiYXVkIjoib3JkZXJzLWFwaSIsImV4cCI6MTc2NDIwMTYwMH0
{'sub': '42', 'role': 'user', 'aud': 'orders-api', 'exp': 1764201600}
42
alg none -> unexpected alg 'none'
expired -> expired
```

This code shows the checks; production code should use a maintained JWT library configured with an explicit algorithm list. In ASP.NET Core:

```csharp
builder.Services.AddAuthentication().AddJwtBearer(o =>
{
    o.Authority = "https://login.example";
    o.Audience = "orders-api";
    o.TokenValidationParameters.ValidAlgorithms = ["RS256"];
    o.TokenValidationParameters.ClockSkew = TimeSpan.FromSeconds(60);
});
```

## Where this shows up today

As of November 2026, RFC 8725 is still the published JWT Best Current Practice; its successor, draft-ietf-oauth-rfc8725bis, which would obsolete RFC 8725 and update RFC 7519 with guidance on attacks found since 2020, remains an Internet-Draft.

## Pitfalls checklist

- Letting the token's `alg` select the verification algorithm, or leaving `none` enabled.
- Passing a PEM string where the library expects a typed key, enabling RS/HS confusion.
- Verifying the signature but not `aud`, `iss` or `exp`.
- Putting personal or secret data in signed-only tokens.
- Long-lived bearer tokens in `localStorage`, with no revocation path.

## Key takeaways

- A signed JWT is readable by anyone holding it.
- The verifier, not the token, chooses the algorithm and the key.
- Validate issuer, audience and lifetime after the signature.
- Use instead of hand-rolled parsing: a maintained library with an explicit algorithm allow-list, short-lived tokens, and server-side session state for sensitive data.

## Sources

- RFC 7519, *JSON Web Token (JWT)*; RFC 7515, *JSON Web Signature (JWS)*; RFC 7516, *JSON Web Encryption (JWE)*.
- RFC 8725, *JSON Web Token Best Current Practices*, 2020; draft-ietf-oauth-rfc8725bis (Internet-Draft, 2026).
- T. McLean, "Critical vulnerabilities in JSON Web Token libraries", 2015.
- OWASP Cheat Sheet Series, *JSON Web Token for Java Cheat Sheet*; OWASP *HTML5 Security Cheat Sheet* (local storage).
