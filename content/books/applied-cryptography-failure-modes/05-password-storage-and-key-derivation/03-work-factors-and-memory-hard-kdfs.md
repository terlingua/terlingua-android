---
title: "Work Factors and Memory-Hard KDFs"
questions:
  - id: "bcrypt-cost-step"
    type: "single"
    prompt: "bcrypt's cost parameter is the base-2 logarithm of its iteration count. A login takes 60 ms at cost 10. About how long does it take at cost 12?"
    explanation: |-
      bcrypt performs 2^cost rounds of its expensive key setup. Going from cost 10 to 12 multiplies the work by 2^12 / 2^10 = 2^2 = 4, so 60 ms becomes about 240 ms. The attacker's per-guess cost rises by the same factor of 4.

      "About 72 ms" treats the cost as linear (12/10 = 1.2).

      "About 120 ms" doubles once; that is the step from 10 to 11.

      "About 3.6 seconds" multiplies by 60, the original time, confusing units with factors.

      Because each step doubles the cost, servers tune it by measuring: pick the highest cost that keeps login latency and CPU load acceptable, and revisit it as hardware improves.
    options:
      - text: "About 72 ms"
      - text: "About 240 ms"
        correct: true
      - text: "About 120 ms"
      - text: "About 3.6 seconds"
  - id: "scrypt-memory"
    type: "single"
    prompt: "scrypt uses about 128 · N · r bytes of memory per hash. How much is that for N = 2^17 and r = 8?"
    explanation: |-
      128 × 2^17 × 8 = 2^7 × 2^17 × 2^3 = 2^27 bytes = 134,217,728 bytes = 128 MiB. Every guess must fill and then read back that much memory in a data-dependent order, which is what makes scrypt memory-hard.

      "1 MiB" drops the factor of 128 (2^17 × 8 = 2^20 bytes).

      "16 MiB" drops the factor r = 8 (128 × 2^17 = 2^24 bytes).

      "128 KiB" is 128 × 1,024, confusing N with 2^10.

      The worked example shows a practical consequence: Python's `hashlib.scrypt` refuses these parameters unless `maxmem` is raised above OpenSSL's 32 MiB default.
    options:
      - text: "1 MiB"
      - text: "16 MiB"
      - text: "128 MiB"
        correct: true
      - text: "128 KiB"
  - id: "bcrypt-72-byte-prefix"
    type: "single"
    prompt: "A service builds a cache key as `bcrypt(user_id + username + password)`. Usernames can be up to 64 bytes and user ids are 16 bytes. What goes wrong for users with long usernames?"
    explanation: |-
      bcrypt's key schedule consumes at most 72 bytes of input. Many implementations silently ignore everything after byte 72 (pyca's `bcrypt` 5.0 instead raises an error, as the worked example shows). Here the 16-byte user id plus a username of 56 bytes or more already fills 72 bytes, so the password contributes nothing: any password produces the same key for that user, and an authentication shortcut keyed on it accepts wrong passwords. Real incidents have followed exactly this pattern.

      "Hashes long inputs twice" is invented; bcrypt's cost does not depend on input length.

      "Exceeds 60 characters" is false; bcrypt's encoded output has a fixed length.

      "Makes the salt predictable" confuses input with salt; bcrypt generates its salt separately.

      Fix: never put variable fields before the password in bcrypt input; use a proper keyed construction (HMAC) for cache keys; for passwords, enforce a 72-byte limit or use Argon2id, which accepts long inputs.
    options:
      - text: "bcrypt hashes long inputs twice, doubling the login time"
      - text: "The output exceeds 60 characters and breaks the cache column"
      - text: "Long usernames make the salt predictable for every user"
      - text: "bcrypt reads 72 bytes, so the password may be ignored"
        correct: true
  - id: "gpu-parallel-guesses"
    type: "single"
    prompt: "An attacker's GPU has 24 GiB of memory. Each Argon2id guess with m = 19 MiB needs that memory for its whole duration. At most how many guesses can the GPU run in parallel?"
    explanation: |-
      Memory, not core count, caps parallelism for a memory-hard function: 24 GiB / 19 MiB = (24 × 1,024 MiB) / 19 MiB = 24,576 / 19 ≈ 1,293 guesses at a time. Memory bandwidth limits the rate further. Against a fast hash the same GPU would run tens of thousands of guesses concurrently with almost no memory each.

      "One per GPU core" assumes compute is the bottleneck, which is true for SHA-256 or PBKDF2 but not here.

      "One per GiB" mixes up GiB and MiB.

      "About 1,293,000" divides KiB by MiB (24 × 1,024 × 1,024 / 19 ≈ 1.3 million), a unit error.

      This is the point of memory hardness: memory is expensive in silicon, so dedicated GPUs and ASICs gain far less over a defender's server than they do on fast hashes.
    options:
      - text: "About 1,293"
        correct: true
      - text: "About 16,000, one per GPU core"
      - text: "About 24, one per GiB"
      - text: "About 1,293,000"
  - id: "pbkdf2-long-output"
    type: "single"
    prompt: "A system derives a 64-byte value with PBKDF2-HMAC-SHA256 at 600,000 iterations and stores all 64 bytes as the password verifier. How does the work compare for defender and attacker?"
    explanation: |-
      PBKDF2 produces its output in hash-length blocks, each computed independently with the full iteration count. SHA-256 gives 32 bytes per block, so 64 bytes need two blocks: 2 × 600,000 = 1,200,000 HMAC iterations for the defender. An attacker only needs the first block to check a guess: if its 32 bytes match the first half of the stored value, the guess is right. The defender pays double for no added security.

      "Both pay 1,200,000" assumes the attacker must reproduce all 64 bytes; one block suffices to reject or confirm a guess.

      "Output length does not affect cost" is false for PBKDF2 when the output exceeds the hash length.

      "The attacker pays more" is backwards.

      Fix: request at most the hash's output length (32 bytes for SHA-256), or use Argon2id, whose cost does not split this way.
    options:
      - text: "Both pay 1,200,000 iterations, since the full output is always compared"
      - text: "Defender 1,200,000 iterations, attacker 600,000 per guess"
        correct: true
      - text: "Both pay 600,000 iterations, since output length does not affect cost"
      - text: "The attacker pays 1,200,000 and the defender 600,000, a free advantage"
  - id: "below-owasp-minimum"
    type: "single"
    prompt: "As of November 2026, OWASP's Password Storage Cheat Sheet gives Argon2id minimums of m = 19 MiB, t = 2, p = 1, and lists m = 46 MiB, t = 1 and m = 12 MiB, t = 3 (each p = 1) as equivalent. Which configuration does NOT meet those minimums?"
    explanation: |-
      Argon2id's cost grows with both memory (m) and passes (t). The listed equivalents trade one against the other: 46 MiB × 1 pass, 19 MiB × 2 passes, 12 MiB × 3 passes. A configuration with 4 MiB and a single pass is below every one of them in both dimensions, so it does not meet the minimum.

      "m = 64 MiB, t = 3, p = 4" exceeds the minimums; it is RFC 9106's second recommended configuration.

      "m = 19 MiB, t = 2, p = 1" is the stated minimum itself.

      "m = 46 MiB, t = 1, p = 1" is listed as equivalent.

      The figures are guidance that changes as hardware changes; benchmark on your own servers and choose the highest cost your login latency allows.
    options:
      - text: "m = 64 MiB, t = 3, p = 4"
      - text: "m = 19 MiB, t = 2, p = 1"
      - text: "m = 4 MiB, t = 1, p = 1"
        correct: true
      - text: "m = 46 MiB, t = 1, p = 1"
---
## Learning objectives

- Explain how PBKDF2, bcrypt, scrypt and Argon2id make each guess expensive.
- Compute the effect of cost and memory parameters.
- Explain why memory hardness reduces the advantage of GPUs and ASICs.
- Recognize implementation traps: bcrypt's 72-byte limit and PBKDF2's output blocks.

## The invariant

A password-hashing function has three jobs: mix in a per-user salt, make each evaluation deliberately expensive, and let the defender tune that expense as hardware improves. Its cost parameters are stored with the hash, so old and new settings can coexist.

| Function | Cost knobs | What makes guessing expensive | Notes |
|---|---|---|---|
| PBKDF2 (RFC 8018, NIST SP 800-132) | iterations | repeated HMAC; time only | tiny memory, so GPUs and ASICs parallelize it well; FIPS-approved |
| bcrypt (1999) | cost = log2(rounds) | expensive Blowfish key setup, 4 KiB state | input limit 72 bytes; output 60-character string |
| scrypt (RFC 7914) | N, r, p | about 128 · N · r bytes of memory, accessed unpredictably | first widely used memory-hard design |
| Argon2id (RFC 9106) | m (KiB), t (passes), p (lanes) | memory-hard; data-independent addressing in the first half of the first pass resists side channels | Password Hashing Competition winner; RFC 9106's primary variant |

**Work factor.** Cost should be set by measurement: the highest setting that keeps login latency and server load acceptable. Each bcrypt cost step doubles the work; PBKDF2 iteration counts scale linearly.

**Memory hardness.** A fast hash or PBKDF2 needs almost no memory, so an attacker's GPU runs tens of thousands of guesses in parallel and ASICs pack millions of tiny cores. If each guess must hold m bytes for its whole duration, the number of simultaneous guesses is capped by memory size, and the rate by memory bandwidth, which are expensive in silicon. A defender's server has plenty of memory per login; an attacker's accelerator does not have plenty per guess.

**Traps.**

- bcrypt uses at most 72 bytes of input. Anything placed before the password eats into that budget, and some implementations silently truncate.
- PBKDF2 computes its output in hash-sized blocks, each with the full iteration count. Requesting more than one block multiplies the defender's cost but not the attacker's, who checks the first block only.
- Parameters belong in the stored string (bcrypt's `$2b$12$`, Argon2's PHC format), so they can be raised later.

## Worked example

Memory limits, bcrypt's input limit and an Argon2id hash at OWASP's minimum parameters, with Python's `hashlib`, `bcrypt` 5.0 and `argon2-cffi`:

```python
import hashlib
import bcrypt
from argon2 import PasswordHasher

# scrypt needs about 128 * N * r bytes; OpenSSL's default cap is 32 MiB.
N, r = 2**17, 8
print("scrypt memory:", 128 * N * r // 2**20, "MiB")
try:
    hashlib.scrypt(b"pw", salt=b"0123456789abcdef", n=N, r=r, p=1)
except ValueError:
    print("default maxmem too small")
key = hashlib.scrypt(b"pw", salt=b"0123456789abcdef", n=N, r=r, p=1, maxmem=256 * 2**20)
print("scrypt ok:", len(key), "bytes")

# bcrypt only reads the first 72 bytes of its input (bcrypt 5 refuses longer input).
prefix = b"A" * 72
h = bcrypt.hashpw(prefix, bcrypt.gensalt(rounds=10))
print("72-byte prefix verifies:", bcrypt.checkpw(prefix, h))
try:
    bcrypt.hashpw(prefix + b"different-tail", bcrypt.gensalt(rounds=10))
except ValueError:
    print("longer input rejected")

ph = PasswordHasher(time_cost=2, memory_cost=19456, parallelism=1)
stored = ph.hash("correct horse battery staple")
print(stored.split("$")[1:4])
print("verify:", ph.verify(stored, "correct horse battery staple"))
```

Output:

```bash
scrypt memory: 128 MiB
default maxmem too small
scrypt ok: 64 bytes
72-byte prefix verifies: True
longer input rejected
['argon2id', 'v=19', 'm=19456,t=2,p=1']
verify: True
```

`m=19456` is in KiB: 19,456 / 1,024 = 19 MiB. In .NET, PBKDF2 is built in (`Rfc2898DeriveBytes.Pbkdf2`); Argon2id and bcrypt come from third-party packages.

```csharp
using System.Security.Cryptography;

byte[] salt = RandomNumberGenerator.GetBytes(16);
byte[] verifier = Rfc2898DeriveBytes.Pbkdf2(
    "correct horse battery staple"u8, salt, iterations: 600_000,
    HashAlgorithmName.SHA256, outputLength: 32);
```

## Where this shows up today

As of November 2026, OWASP's Password Storage Cheat Sheet recommends Argon2id with at least m = 19 MiB, t = 2, p = 1 (or listed equivalents), scrypt with N = 2^17, r = 8, p = 1, bcrypt with cost 10 or more for legacy systems, and PBKDF2-HMAC-SHA256 with 600,000 iterations where FIPS-140 compliance is required. RFC 9106's own recommendations are heavier (t = 1, p = 4, m = 2 GiB; or t = 3, p = 4, m = 64 MiB).

## Pitfalls checklist

- Choosing parameters once and never revisiting them.
- Concatenating identifiers, peppers or usernames before the password in bcrypt input.
- Requesting PBKDF2 output longer than the hash length.
- Setting memory cost so high that concurrent logins exhaust server memory, inviting denial of service.
- Writing parameters in code but not in the stored hash, which blocks later upgrades.

## Key takeaways

- Password hashes are slow by design, with tunable cost stored next to each hash.
- Memory hardness caps attacker parallelism by memory, removing most of the GPU and ASIC advantage.
- bcrypt reads 72 bytes at most; PBKDF2 output beyond one hash block only burdens the defender.
- Use instead of fast hashes: Argon2id first; scrypt, bcrypt or PBKDF2 where constraints require.

## Sources

- RFC 9106, *Argon2 Memory-Hard Function for Password Hashing and Proof-of-Work Applications*, 2021 (section 4, parameter choice).
- RFC 7914, *The scrypt Password-Based Key Derivation Function*; RFC 8018, *PKCS #5 v2.1* (PBKDF2); NIST SP 800-132.
- N. Provos, D. Mazières, "A Future-Adaptable Password Scheme" (bcrypt), USENIX 1999.
- OWASP Cheat Sheet Series, *Password Storage Cheat Sheet* (read November 2026).
- pyca/bcrypt and argon2-cffi documentation.
