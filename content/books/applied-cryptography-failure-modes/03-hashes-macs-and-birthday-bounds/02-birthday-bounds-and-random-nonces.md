---
title: "Birthday Bounds and Random Nonces"
questions:
  - id: "gcm-2-48-nonces"
    type: "single"
    prompt: "A service encrypts 2^48 messages under one AES-GCM key, each with a uniformly random 96-bit nonce. Using p ≈ 1 − exp(−n²/2N), what is the probability that some nonce repeats?"
    explanation: |-
      With n = 2^48 draws from N = 2^96 values:

      - n² = 2^96, and 2N = 2^97, so n²/2N = 2^96 / 2^97 = 0.5.
      - p ≈ 1 − e^(−0.5) = 1 − 0.6065 = 0.393, about 39%.

      "About 2^-48" is the chance that one *specific* new nonce matches one specific old one, not that any pair matches.

      "About 50%" confuses "half the exponent" with "half the probability". The 50% point is at n ≈ 1.1774 × 2^48.

      "About 1.2 × 10^-10" is the probability at n = 2^32, NIST's limit for random GCM nonces (2^64 / 2^97 = 2^-33).

      A repeated GCM nonce is catastrophic (section 5 of this chapter), which is why the limit sits at 2^32, where the risk is about 10^-10.
    options:
      - text: "About 2^-48"
      - text: "About 50%, since 2^48 is half of 96 bits"
      - text: "About 1.2 × 10^-10"
      - text: "About 39%"
        correct: true
  - id: "fifty-percent-point"
    type: "single"
    prompt: "Request IDs are random 64-bit values. About how many IDs must be generated before the probability of at least one duplicate reaches 50%?"
    explanation: |-
      Setting 1 − exp(−n²/2N) = 0.5 gives n²/2N = ln 2, so n = √(2 ln 2 · N) = 1.1774 · √N.

      - N = 2^64, so √N = 2^32 = 4.295 × 10^9.
      - n = 1.1774 × 4.295 × 10^9 = 5.06 × 10^9.

      "About 9.2 × 10^18" is half the space, the intuition the birthday paradox overturns.

      "Exactly 2^32" is the right order of magnitude but at n = 2^32 the probability is 1 − e^(−0.5) ≈ 39%, not 50%.

      "2^16" is the 50% point for 32-bit IDs.

      Five billion IDs is a modest number for a large system, so 64-bit random IDs need a collision strategy (a uniqueness constraint and retry) or 128 bits.
    options:
      - text: "About 5.1 × 10^9 (1.18 × 2^32)"
        correct: true
      - text: "About 9.2 × 10^18 (2^63)"
      - text: "About 4.3 × 10^9 (exactly 2^32)"
      - text: "About 6.6 × 10^4 (2^16)"
  - id: "sweet32-volume"
    type: "single"
    prompt: "3DES and Blowfish have 64-bit blocks. In CBC mode, ciphertext block collisions leak the XOR of two plaintext blocks. Roughly how much data under one key makes such a collision likely?"
    explanation: |-
      CBC ciphertext blocks behave like random 64-bit values, so collisions appear after about 2^(64/2) = 2^32 blocks. Each block is 8 bytes: 2^32 × 8 = 2^35 bytes = 32 GiB. When Ci = Cj, the decryption equations give P_i ⊕ P_j = C(i−1) ⊕ C(j−1), which leaks plaintext; the Sweet32 attack (2016) used this to recover HTTP cookies from long-lived TLS and OpenVPN connections.

      "2^64 blocks" ignores the birthday bound.

      "2^32 bytes" forgets to multiply by the 8-byte block size.

      "2^56 blocks" mixes up key size and block size; the collision bound depends only on the block.

      AES's 128-bit block moves the bound to 2^64 blocks (256 EiB), which is why 64-bit-block ciphers are retired.
    options:
      - text: "About 2^64 blocks, far beyond any real session"
      - text: "About 2^32 blocks, which is 32 GiB"
        correct: true
      - text: "About 2^32 bytes, which is 4 GiB"
      - text: "About 2^56 blocks, set by the 56-bit DES key"
  - id: "random-64-bit-ids"
    type: "single"
    prompt: "A system issues 10^9 random 64-bit identifiers. What is the approximate probability that two of them are equal?"
    explanation: |-
      Apply p ≈ 1 − exp(−n²/2N) with n = 10^9 and N = 2^64 = 1.845 × 10^19:

      - n² = 10^18; 2N = 3.689 × 10^19.
      - n²/2N = 0.0271, and 1 − e^(−0.0271) = 0.0267.

      "5.4 × 10^-11" is n/N, the chance that one new ID equals one particular old one; it ignores the half-billion-billion pairs.

      "About 50%" would need about 5 × 10^9 IDs.

      "About 10^-10" makes the same mistake as the first distractor in a rounded form.

      Nearly 3% is not negligible for something that must never collide; use 128-bit random IDs (p ≈ 1.5 × 10^-21 at the same count) or enforce uniqueness.
    options:
      - text: "About 5.4 × 10^-11"
      - text: "About 50%"
      - text: "About 2.7%"
        correct: true
      - text: "About 10^-10, since 10^9 is tiny next to 2^64"
  - id: "four-byte-random-nonce"
    type: "single"
    prompt: "A developer fills a 12-byte AES-GCM nonce with 4 random bytes followed by 8 zero bytes, reasoning that randomness makes it unique. What is wrong?"
    explanation: |-
      The randomness lives in only 32 bits, so N = 2^32. The 50% collision point is 1.1774 × √(2^32) = 1.1774 × 65,536 ≈ 77,000 messages; even 10,000 messages carry about a 1.2% chance. A single repeated GCM nonce exposes the XOR of two plaintexts and lets an attacker forge tags.

      "2^32 nonces, far more than needed" counts the space, not the collision bound; the birthday effect brings the danger down to about √(2^32).

      "The zero bytes leak the key" is false: nonces are public and have no effect on key secrecy. The problem is repetition.

      "GCM nonces must be secret" is false; they are sent in clear. They must be unique.

      Fix: use all 96 bits of randomness (and stay well below 2^32 messages per key) or a counter.
    options:
      - text: "Nothing, because 4 random bytes give 2^32 nonces, far more than needed"
      - text: "The zero bytes leak the key, so the nonce must be fully random"
      - text: "GCM nonces must be secret, and zero bytes reveal part of it"
      - text: "Only 2^32 nonces exist, so a repeat is likely after about 77,000 messages"
        correct: true
  - id: "xchacha-random-nonce"
    type: "single"
    prompt: "XChaCha20-Poly1305 uses a 192-bit nonce. Why is choosing that nonce uniformly at random considered safe?"
    explanation: |-
      With n = 2^64 and N = 2^192: n²/2N = 2^128 / 2^193 = 2^-65 ≈ 2.7 × 10^-20. No system sends anywhere near 2^64 messages under one key, so random nonces are safe without coordination between processes or machines. That is the design purpose of the extended nonce.

      "The nonce is secret" is false; nonces are public in every AEAD.

      "The cipher detects reuse" is false: an encryption function has no memory of past nonces. Uniqueness is always the caller's responsibility.

      "No repeat until 2^192 messages" ignores the birthday effect; a repeat is *possible* from the second message, merely astronomically unlikely here.
    options:
      - text: "2^64 messages collide with probability about 2^-65"
        correct: true
      - text: "Its nonce is secret, so a repeated nonce reveals nothing"
      - text: "The cipher detects a reused nonce and refuses to encrypt"
      - text: "No repeat can occur until 2^192 messages have been sent"
---
## Learning objectives

- Compute collision probabilities with p ≈ 1 − exp(−n²/2N).
- Find the 50% point, 1.1774·√N, for any space size.
- Apply the bound to random nonces, random identifiers and 64-bit block ciphers.
- Decide when random nonces are safe and when a counter is required.

## The invariant

Draw n values uniformly at random from N possibilities. There are n(n−1)/2 ≈ n²/2 pairs, and each pair matches with probability 1/N. For n much smaller than N, the probability that at least one pair matches is

**p ≈ 1 − exp(−n² / 2N)**,

which for small values is about n²/2N. This approximation (exact enough for every security calculation here) has three consequences:

1. Collisions become likely around n ≈ √N, not N/2. The 50% point is n = √(2 ln 2 · N) ≈ 1.1774 √N. With N = 365 days, 23 people already give a 50.7% chance of a shared birthday.
2. Collision security is half the bits: an n-bit value resists collisions only up to about 2^(n/2) draws.
3. Keeping p tiny requires n far below √N, because p grows with the square of n: doubling the count quadruples the risk.

Wherever a design assumes random values never repeat, this bound sets its limit:

| Random value | N | n for p ≈ 2^-32 | n for p ≈ 39% |
|---|---|---|---|
| 96-bit GCM nonce | 2^96 | 2^32.5 | 2^48 |
| 64-bit identifier | 2^64 | 2^16.5 | 2^32 |
| 64-bit cipher block (3DES) | 2^64 | 2^16.5 | 2^32 blocks = 32 GiB |
| 128-bit identifier (UUIDv4 has 122 random bits) | 2^128 | 2^48.5 | 2^64 |
| 192-bit XChaCha20 nonce | 2^192 | 2^80.5 | 2^96 |

NIST SP 800-38D therefore limits AES-GCM with random 96-bit nonces to 2^32 encryptions per key, where p ≈ 2^-33. Above that, use a deterministic nonce (a counter in a fixed-length field, unique by construction), rotate keys, or choose a construction with a longer nonce. Counters avoid the birthday bound entirely but must never repeat across restarts or replicas; random nonces need no state but spend half their bits on the bound.

The same arithmetic applies to hash outputs (previous section), session identifiers, salts, and block ciphers in CBC or CTR mode, whose output blocks collide after about 2^(b/2) blocks for a b-bit block.

## Worked example

Collision probability for several designs, using the formula above:

```python
import math

def p_collision(n: float, bits: int) -> float:
    return -math.expm1(-(n * n) / (2.0 * 2.0**bits))   # 1 - exp(-n^2 / 2N)

rows = [("96-bit random nonces", 2**32, 96),
        ("96-bit random nonces", 2**48, 96),
        ("64-bit random IDs", 1e9, 64),
        ("64-bit cipher blocks", 2**32, 64),
        ("192-bit random nonces", 2**64, 192)]
for label, n, bits in rows:
    print(f"{label:22} n = 2^{math.log2(n):5.2f}  p = {p_collision(n, bits):.3g}")

print(f"50% point for 64 bits: {1.1774 * 2**32:.3g} draws")
```

Output:

```bash
96-bit random nonces   n = 2^32.00  p = 1.16e-10
96-bit random nonces   n = 2^48.00  p = 0.393
64-bit random IDs      n = 2^29.90  p = 0.0267
64-bit cipher blocks   n = 2^32.00  p = 0.393
192-bit random nonces  n = 2^64.00  p = 2.71e-20
50% point for 64 bits: 5.06e+09 draws
```

`expm1` keeps precision when the exponent is tiny, where computing `1 - exp(x)` directly would round to zero.

## Where this shows up today

As of November 2026, NIST is revising SP 800-38D (a second pre-draft call for comments closed on July 31, 2026, with no draft text yet), and the random-nonce limit of 2^32 invocations per key is one of the problems the revision targets. Until a revision is published, the 2007 limits stand.

## Pitfalls checklist

- Treating "random" as "unique" without computing the bound for the expected volume.
- Filling only part of a nonce with randomness, or truncating random IDs.
- Sharing one GCM key across many servers that each pick random nonces without counting total use.
- Using 3DES or Blowfish for long-lived connections or bulk data.
- Estimating 1 − exp(x) in floating point without `expm1`, then reporting a probability of zero.

## Key takeaways

- p ≈ 1 − exp(−n²/2N); collisions arrive near √N, with the 50% point at 1.1774·√N.
- An n-bit random value gives only about n/2 bits of collision resistance.
- Random 96-bit nonces are safe up to about 2^32 messages per key; 192-bit nonces are safe at any realistic volume.
- Use instead: counters for nonces where state is reliable, XChaCha20-Poly1305 where it is not, and 128-bit random identifiers.

## Sources

- NIST SP 800-38D, *Galois/Counter Mode (GCM) and GMAC*, 2007, section 8.3 (invocation limits).
- NIST, "Second Pre-Draft Call for Comments: GCM and GMAC Block Cipher Modes of Operation" (SP 800-38D Rev. 1), June 1, 2026.
- K. Bhargavan, G. Leurent, "On the Practical (In-)Security of 64-bit Block Ciphers" (Sweet32), ACM CCS 2016.
- S. Arciszewski, "XChaCha: eXtended-nonce ChaCha and AEAD_XChaCha20_Poly1305", IETF Internet-Draft.
- J.-P. Aumasson, *Serious Cryptography*, No Starch Press.
