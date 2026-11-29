---
title: "Timing Leaks and Constant-Time Comparison"
questions:
  - id: "per-byte-leak-cost"
    type: "single"
    prompt: "A webhook endpoint compares a 16-byte HMAC tag with an early-exit loop, and an attacker can measure which byte position the comparison stopped at. In the worst case, how many forged tags must they try to find the valid tag for a chosen message?"
    explanation: |-
      The early exit turns one 128-bit guessing problem into sixteen independent 8-bit problems. For each position the attacker tries up to 256 values and keeps the one whose comparison runs one byte longer, then moves on: 16 × 256 = 4,096 = 2^12 attempts in the worst case (2,048 on average), instead of about 2^128. In practice each attempt is repeated many times to average out network noise, but the work stays tiny.

      "256 tags" would only find the first byte; the remaining fifteen still have to be found the same way.

      "2^64, the square root" is the birthday bound for collisions, unrelated to forging one specific tag.

      "2^128 / 16" divides instead of decomposing: the leak does not save a constant factor, it changes the exponent.
    options:
      - text: "256 tags, since only the first byte matters"
      - text: "4,096 tags, guessing one byte at a time"
        correct: true
      - text: "2^64 tags, the square root of the tag space"
      - text: "2^128 / 16 tags, one sixteenth of a full search"
  - id: "webhook-equality-check"
    type: "single"
    prompt: "What is wrong with this webhook verifier, and what is the fix?\n\n```python\nexpected = hmac.new(secret, body, hashlib.sha256).digest()\nif expected == request_signature:\n    process(body)\n```"
    explanation: |-
      Byte-string equality stops at the first mismatch, so its running time reveals how many leading bytes of a forged signature are correct. That is a timing oracle that lets an attacker build a valid signature byte by byte. `hmac.compare_digest(expected, request_signature)` examines every byte regardless of where they differ, so its time depends only on the length, which is public.

      "Switch to HMAC-SHA512" lengthens the tag, but an early-exit comparison still leaks it byte by byte; the work grows linearly with length, not exponentially.

      "Decode both sides to hex first" changes the representation, not the comparison; hex strings compared with `==` leak the same way.

      "Process first and verify afterwards" makes things worse: unauthenticated input would be acted on before it is checked. Verify, then process.
    options:
      - text: "HMAC-SHA256 is too short a tag; switch to HMAC-SHA512"
      - text: "`==` compares text, not bytes; decode both sides to hex first"
      - text: "`==` returns at the first differing byte; use `hmac.compare_digest`"
        correct: true
      - text: "The body should be processed first and verified afterwards"
  - id: "fixed-time-equals-lengths"
    type: "single"
    prompt: "What does .NET's `CryptographicOperations.FixedTimeEquals(left, right)` do when the two spans have different lengths?"
    explanation: |-
      `FixedTimeEquals` returns `false` immediately when the lengths differ; otherwise its running time depends only on the length, never on the contents. That is the correct contract: the length of an HMAC tag or token is part of the public format, so revealing "wrong length" leaks nothing secret.

      "Pads the shorter span with zeros" would let a short input equal a longer one ending in zero bytes, which would be a bug, and it is not what the method does.

      "Throws an exception" describes Node's `crypto.timingSafeEqual`, whose behaviour differs; .NET returns `false`. Knowing the difference matters when porting code: in Node, check lengths first.

      "Compares only the common prefix" would accept truncated tags, a classic forgery vector; the method requires equal lengths.
    options:
      - text: "Pads the shorter span with zeros, then compares in constant time"
      - text: "Throws an exception, as Node's `crypto.timingSafeEqual` does"
      - text: "Compares only the common prefix, so a truncated tag can match"
      - text: "Returns `false` at once, which is safe because the length is public"
        correct: true
  - id: "jitter-sample-cost"
    type: "single"
    prompt: "A server adds random delay to every response so that the noise in timing measurements grows tenfold (its standard deviation is multiplied by 10). If the number of samples needed to detect a fixed timing difference scales with (σ/δ)², what happens to the attack?"
    explanation: |-
      Averaging n measurements shrinks the noise by a factor of √n, so to see a difference δ through noise σ an attacker needs n on the order of (σ/δ)². Multiplying σ by 10 multiplies n by 10² = 100. The secret-dependent difference δ is still there, so the attack still works; it just costs more requests.

      "About 10 times more" forgets that the noise shrinks with the square root of the sample count.

      "Impossible" is the misconception that random noise hides a systematic signal. Averaging defeats random noise.

      "Averages to zero in one sample" confuses the mean of the jitter with a single draw: one sample is fully noisy; only many samples average out.

      Fix the cause instead: make the operation's time independent of secrets with constant-time comparison.
    options:
      - text: "It needs about 100 times more samples, and the leak remains"
        correct: true
      - text: "It needs about 10 times more samples, and the leak remains"
      - text: "It becomes impossible, because each response time is now random"
      - text: "Nothing changes, because the jitter averages to zero in one sample"
  - id: "where-constant-time-needed"
    type: "multiple"
    prompt: "Which comparisons should use a constant-time function? Select all that apply."
    explanation: |-
      Constant-time comparison matters when one side is a secret the attacker is trying to learn or forge, and the attacker controls the other side and can measure the result. A webhook tag, a reset token and a CSRF token all fit: each is a secret (or a value derived from one) that an attacker would like to guess byte by byte.

      "Sorting usernames" handles public data; timing reveals nothing the attacker cannot already see.

      "Comparing a file's SHA-256 with a published checksum" compares two public values; there is no secret for timing to expose.

      A useful rule: if a value would be a disaster to log, compare it in constant time.
    options:
      - text: "Checking a submitted password-reset token against the stored one"
        correct: true
      - text: "Comparing the CSRF token in a form with the copy in the session"
        correct: true
      - text: "Sorting usernames alphabetically for an admin listing"
      - text: "Comparing a file's SHA-256 with the checksum on a public download page"
      - text: "Verifying the HMAC tag on an incoming webhook"
        correct: true
  - id: "token-lookup-timing"
    type: "single"
    prompt: "A reset endpoint runs `SELECT user_id FROM resets WHERE token = @token`. The database's index search takes time that depends on how the submitted token compares with stored tokens. Which redesign removes the dependency on the secret?"
    explanation: |-
      Split the token into two random parts: a selector (an identifier, not secret) and a verifier (the secret). Store the selector in clear and a hash of the verifier. The query looks up the row by selector, so its timing depends only on non-secret data; the application then hashes the submitted verifier and compares it with `FixedTimeEquals`. Storing only a hash also means a database leak does not reveal usable tokens.

      "`ORDER BY RANDOM()`" adds noise, which more requests average away; it also forces sorting work on every call.

      "Case-insensitive collation" changes which strings are equal, weakening the token, and the comparison still exits early.

      "Encrypt the token column" with deterministic encryption keeps the same index-search behaviour on ciphertext, and with randomized encryption the lookup stops working; neither fixes the leak.
    options:
      - text: "Add `ORDER BY RANDOM()` so every query takes an unpredictable time"
      - text: "Use a case-insensitive collation so that string comparisons take equal time"
      - text: "Look up by a non-secret selector, then compare a hashed verifier in constant time"
        correct: true
      - text: "Encrypt the token column so the database compares ciphertext instead"
---
## Learning objectives

- Explain how an early-exit comparison leaks the length of the matching prefix.
- Compute how a per-byte leak reduces forgery cost from 2^128 to 2^12.
- Use `FixedTimeEquals`, `compare_digest` and `subtle.verify` correctly.
- Explain why random delays do not fix timing leaks.

## The invariant

An operation leaks through timing whenever its running time depends on secret data. The textbook case is equality: `a == b` on strings or byte arrays returns as soon as it finds a difference, so a guess whose first k bytes are right runs measurably longer than one whose first byte is wrong.

That turns guessing a 16-byte MAC tag from a 2^128 problem into sixteen 2^8 problems. The attacker submits tags for a message of their choice, varies the first byte until the response is slowest, fixes it, and moves to the next: at most 16 × 256 = 4,096 attempts, each repeated enough times to average out noise. Remote timing attacks of this kind have been demonstrated across LANs and the internet; differences of tens of nanoseconds become visible with enough samples.

**Constant-time comparison** removes the dependency. It examines every byte, accumulates differences with XOR and OR, and decides only at the end. Its time depends on the length, which is public, never on the contents:

| Platform | Function | Unequal lengths |
|---|---|---|
| .NET | `CryptographicOperations.FixedTimeEquals` | returns `false` |
| Python | `hmac.compare_digest` | returns `false` |
| Node.js | `crypto.timingSafeEqual` | throws; check lengths first |
| Web Crypto | `crypto.subtle.verify("HMAC", ...)` | returns `false` |

**Noise does not help.** Averaging n samples shrinks random noise by √n, so added jitter only raises the sample count, by the square of the noise increase. The signal remains. Likewise, double-HMAC comparison (comparing HMAC(k, a) with HMAC(k, b) under a fresh key) works because it makes the compared values unpredictable to the attacker, not because it hides time.

Timing is one of several **side channels**: cache access patterns, branch behaviour and power use leak the same way. Library implementations of AES, GHASH and elliptic-curve arithmetic are written to avoid secret-dependent branches and table lookups. Your code's job is to not reintroduce them around those primitives.

## Worked example

Counting bytes examined by an early-exit comparison makes the leak visible without a stopwatch:

```python
def leaky_equal(a: bytes, b: bytes) -> tuple[bool, int]:
    steps = 0
    if len(a) != len(b):
        return False, steps
    for x, y in zip(a, b):
        steps += 1
        if x != y:
            return False, steps
    return True, steps

secret_tag = bytes.fromhex("5bdcc146bf60754e6a042426089575c7")
for guess_hex in ["00" * 16, "5b" + "00" * 15, "5bdc" + "00" * 14, "5bdcc146" + "00" * 12]:
    ok, steps = leaky_equal(secret_tag, bytes.fromhex(guess_hex))
    print(guess_hex[:10], ok, "bytes examined:", steps)
```

Output:

```bash
0000000000 False bytes examined: 1
5b00000000 False bytes examined: 2
5bdc000000 False bytes examined: 3
5bdcc14600 False bytes examined: 5
```

Each correct leading byte adds one step, which shows up as time. The fixes:

```python
import hashlib, hmac

def verify(secret: bytes, body: bytes, signature: bytes) -> bool:
    expected = hmac.new(secret, body, hashlib.sha256).digest()
    return hmac.compare_digest(expected, signature)
```

```csharp
using System.Security.Cryptography;

static bool Verify(byte[] secret, byte[] body, byte[] signature)
{
    byte[] expected = HMACSHA256.HashData(secret, body);
    return CryptographicOperations.FixedTimeEquals(expected, signature);
}
```

In the browser, let Web Crypto verify the tag; this uses RFC 4231 test case 2 as data:

```javascript
const enc = new TextEncoder();
const hex = bytes => Array.from(bytes, b => b.toString(16).padStart(2, "0")).join("");
const key = await crypto.subtle.importKey(
  "raw", enc.encode("Jefe"), { name: "HMAC", hash: "SHA-256" }, false, ["sign", "verify"]);
const body = enc.encode("what do ya want for nothing?");
const tag = new Uint8Array(await crypto.subtle.sign("HMAC", key, body));
console.log(hex(tag));
console.log(await crypto.subtle.verify("HMAC", key, tag, body));
tag[31] ^= 1;
console.log(await crypto.subtle.verify("HMAC", key, tag, body));
```

Output:

```bash
5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843
true
false
```

## Where this shows up today

As of November 2026, every mainstream platform ships a constant-time comparison (`FixedTimeEquals` in .NET, `compare_digest` in Python, `timingSafeEqual` in Node.js) and Web Crypto's `subtle.verify` for HMAC, yet webhook and API-key verifiers using plain `==` remain a common code-review finding.

## Pitfalls checklist

- Comparing MACs, API keys or tokens with `==`, `Equals`, `SequenceEqual` or `strcmp`.
- Comparing hex or base64 encodings with `==` and assuming encoding hides timing.
- Calling Node's `timingSafeEqual` without a length check and crashing on bad input.
- Looking up secrets with an indexed `WHERE token = ...` instead of a selector plus verifier.
- Adding random sleeps instead of removing the secret-dependent branch.

## Key takeaways

- Early-exit equality leaks the matching prefix; a 2^128 forgery becomes about 2^12.
- Compare secrets with `FixedTimeEquals`, `compare_digest`, `timingSafeEqual` or `subtle.verify`.
- Length may leak; contents must not.
- Noise raises the sample count but never removes a timing signal.

## Sources

- P. Kocher, "Timing Attacks on Implementations of Diffie-Hellman, RSA, DSS, and Other Systems", CRYPTO 1996.
- S. A. Crosby, D. S. Wallach, R. H. Riedi, "Opportunities and Limits of Remote Timing Attacks", ACM TISSEC, 2009.
- RFC 4231, *Identifiers and Test Vectors for HMAC-SHA-224, HMAC-SHA-256, HMAC-SHA-384, and HMAC-SHA-512* (test case 2).
- .NET API documentation, `CryptographicOperations.FixedTimeEquals`; Python `hmac.compare_digest`; Node.js `crypto.timingSafeEqual`.
- W3C Web Cryptography API, `SubtleCrypto.verify()`.
