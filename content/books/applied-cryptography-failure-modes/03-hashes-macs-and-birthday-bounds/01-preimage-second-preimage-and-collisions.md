---
title: "Preimage, Second-Preimage and Collision Resistance"
questions:
  - id: "installer-hash-property"
    type: "single"
    prompt: "A vendor builds an installer and publishes its SHA-256 on a signed release page. An attacker who cannot influence the build wants to serve a different file that matches the published hash. Which property of SHA-256 stops them?"
    explanation: |-
      The attacker is given a fixed input (the vendor's installer) and must find a *different* input with the same hash. That is exactly a second preimage, costing about 2^256 for SHA-256.

      "Collision resistance" covers the case where the attacker may choose *both* inputs. It matters when the attacker can influence what gets hashed or signed (for example by submitting a document or a certificate request), which this scenario rules out. Collision resistance implies second-preimage resistance, but it is the stronger property and is not the one being exercised here.

      "Preimage resistance" is about finding *any* input for a given hash value when no input is known; here the attacker already holds one input and needs another.

      "The avalanche effect" (one changed bit flips about half the output bits) is a design heuristic, not a security property, and it does not on its own prevent second preimages.
    options:
      - text: "Collision resistance"
      - text: "Preimage resistance"
      - text: "Second-preimage resistance"
        correct: true
      - text: "The avalanche effect"
  - id: "truncated-collision-cost"
    type: "single"
    prompt: "An API uses the first 64 bits of SHA-256 as an object identifier. With generic attacks only, about how much work does an attacker need to find two different objects with the same identifier?"
    explanation: |-
      Collision search on an n-bit output follows the birthday bound: after about 2^(n/2) random outputs, two are likely to match. Truncating SHA-256 to 64 bits leaves an n = 64 bit function, so collisions cost about 2^32 ≈ 4.3 × 10^9 evaluations, minutes of computing.

      "About 2^64" is the second-preimage cost for a 64-bit output (matching one *given* identifier), not the collision cost.

      "About 2^128" is the collision cost of the full 256-bit SHA-256; truncation throws that away.

      "About 2^16" halves the exponent twice.

      Rule of thumb: an n-bit hash gives n-bit preimage resistance but only n/2-bit collision resistance, so identifiers that must resist deliberate collisions need at least 256-bit outputs.
    options:
      - text: "About 2^64 hash evaluations"
      - text: "About 2^128 hash evaluations"
      - text: "About 2^16 hash evaluations"
      - text: "About 2^32 hash evaluations"
        correct: true
  - id: "hashed-phone-numbers"
    type: "single"
    prompt: "A contact-matching service uploads `SHA-256(phone_number)` instead of phone numbers, calling them anonymized. An attacker can compute 10^9 SHA-256 hashes per second and the numbers come from a space of about 10^10 ten-digit values. How long does reversing every hash in the upload take?"
    explanation: |-
      Preimage resistance protects only inputs drawn from a large space. Here the input space is 10^10 ≈ 2^33.2. The attacker hashes every candidate once, stores or compares the results, and reads off every phone number: 10^10 / 10^9 per second = 10 seconds, regardless of how many hashes were uploaded.

      "2^256" is the generic cost when the input is unknown and unconstrained; it says nothing about a 10-digit number.

      "2^128 because of the birthday bound" mixes up collision search with inversion.

      "Needs a rainbow table" is false: a table is one way to precompute, but brute force over 10^10 values needs no table at all.

      Hashing low-entropy identifiers is pseudonymization, not anonymization. Keyed hashing (HMAC with a secret key) or private set intersection protocols are the tools for matching without disclosure.
    options:
      - text: "About 10 seconds, by hashing every possible number"
        correct: true
      - text: "Effectively forever, because preimage resistance costs 2^256"
      - text: "About 2^128 work, because of the birthday bound"
      - text: "Nothing can be learned without a precomputed rainbow table"
  - id: "md5-dedup-store"
    type: "single"
    prompt: "A multi-tenant file store deduplicates uploads by their MD5 digest: if a digest already exists, it links the new upload to the stored file. What is the security problem?"
    explanation: |-
      MD5 collisions have been practical since 2004 and take seconds on a laptop today; chosen-prefix collisions let both files start with arbitrary meaningful content. An attacker uploads one file of a colliding pair first; when another user (or the attacker's second account) uploads the other, the store links it to the first file. Depending on order, users receive content they did not upload, or a reviewed file is swapped for an unreviewed one.

      "Accidental collisions are likely at scale" is false: with 128 bits, accidental collisions need about 2^64 files. The danger is deliberate collisions.

      "MD5 preimages are cheap" is also false; no practical preimage attack on MD5 is known. The attacker cannot match *another tenant's existing* file, only files they help create.

      "MD5 is slow" is backwards; MD5 is fast.

      Fix: deduplicate by SHA-256 (or BLAKE2/BLAKE3) and, if tenants must not learn about each other's files, scope deduplication per tenant.
    options:
      - text: "MD5's 128-bit output makes accidental collisions likely at scale"
      - text: "Anyone can cheaply craft two files with one MD5"
        correct: true
      - text: "MD5 preimages are cheap, so any stored file can be matched"
      - text: "MD5 is slow, so deduplication becomes a denial-of-service risk"
  - id: "chosen-prefix-rogue-ca"
    type: "single"
    prompt: "In 2008, researchers obtained a rogue CA certificate from a CA that signed MD5 hashes. Why did chosen-prefix MD5 collisions make this possible?"
    explanation: |-
      A signature is computed over a hash of the data. If two documents share a hash, a signature on one is a valid signature on the other. With a chosen-prefix collision, the attacker controls the beginning of both documents: one is an ordinary end-entity certificate the CA will sign, the other is a certificate with CA rights. The CA signs the harmless one; the attacker attaches the signature to the rogue one. (The attack also required predicting the serial number and validity period the CA would use.)

      "Preimage attack produced a private key" confuses hash properties with key recovery; neither MD5 nor its collisions reveal private keys.

      "The RSA key was short enough to factor" names a different weakness; the CA's key was never attacked.

      "Timing side channel" is unrelated; the attack worked through the CA's normal signing service.

      Lesson: anything signed over attacker-influenced content needs a collision-resistant hash, and CAs now must use unpredictable serial numbers as defense in depth.
    options:
      - text: "An MD5 preimage attack produced a private key matching the CA's public key"
      - text: "The CA's RSA key was short enough to factor once MD5 had been broken"
      - text: "One CA signature covered both colliding certificates"
        correct: true
      - text: "The CA's signing key leaked through a timing side channel in MD5"
  - id: "generic-hash-costs"
    type: "single"
    prompt: "For an ideal hash function with a 256-bit output, what are the generic attack costs for finding a preimage, a second preimage and a collision?"
    explanation: |-
      Preimage and second preimage both mean hitting one specific output value. Each random try succeeds with probability 2^-256, so about 2^256 tries are needed. A collision only needs *some* pair of matching outputs among all tries, and the number of pairs grows with the square of the number of tries, so about 2^128 = √(2^256) tries suffice (the birthday bound).

      "2^128 for all three" applies the birthday bound to problems where the target is fixed.

      "2^256, 2^128 and 2^128" wrongly treats second preimages like collisions; in a second preimage the first input is given, so the attacker cannot choose pairs.

      "2^256 for all three" ignores the birthday effect.

      Real hash functions are judged by whether any attack beats these generic costs; MD5 and SHA-1 are broken because collision attacks beat 2^64 and 2^80 respectively.
    options:
      - text: "2^128, 2^128 and 2^128"
      - text: "2^256, 2^128 and 2^128"
      - text: "2^256, 2^256 and 2^256"
      - text: "2^256, 2^256 and 2^128"
        correct: true
---
## Learning objectives

- Define preimage, second-preimage and collision resistance and their generic costs.
- Decide which property a design actually relies on.
- Explain why hashing low-entropy inputs does not hide them.
- Explain how chosen-prefix collisions break signatures over attacker-influenced data.

## The invariant

A cryptographic hash function H maps any input to a fixed-length digest. Three properties matter, each with a generic cost for an ideal n-bit hash:

| Property | Attacker is given | Attacker must find | Generic cost |
|---|---|---|---|
| Preimage resistance | a digest h | any m with H(m) = h | 2^n |
| Second-preimage resistance | a message m1 | m2 ≠ m1 with H(m2) = H(m1) | 2^n |
| Collision resistance | nothing | any m1 ≠ m2 with H(m1) = H(m2) | 2^(n/2) |

Collision resistance is the strongest requirement and the first to fail, because of the birthday effect: among q outputs there are about q²/2 pairs, so matches appear after about 2^(n/2) tries. A 256-bit hash gives 128-bit collision security; truncating it to 64 bits leaves 32.

Which property a design needs depends on who chooses the inputs:

- **Verifying a file someone else built** (published checksum, pinned dependency): second-preimage resistance.
- **Signing or committing to content an attacker can influence** (certificate requests, documents, commits, uploads): collision resistance. The attacker prepares two inputs with the same hash and gets the harmless one approved.
- **Hiding an input** (hashed identifiers, hashed secrets): preimage resistance helps only if the input has high entropy. A hash of a phone number, email address, PIN or date of birth is reversed by enumerating the input space.

**Broken functions.** MD5 (128-bit) has had practical collisions since 2004 and chosen-prefix collisions since 2007; in 2008 researchers used them to create a rogue CA certificate, and the Flame malware (2012) used one to forge a Microsoft code-signing certificate. SHA-1 (160-bit) fell to a practical identical-prefix collision (SHAttered, 2017) and a chosen-prefix collision (2020). Neither has a practical preimage attack, which is why old uses such as HMAC-SHA1 remain unbroken while every signature use is dead. SHA-2 (SHA-256, SHA-512, FIPS 180-4) and SHA-3 (FIPS 202) have no known attacks better than generic.

## Worked example

The SHA-256 test value for `abc` from FIPS 180, then a birthday search on SHA-256 truncated to 32 bits:

```python
import hashlib

print(hashlib.sha256(b"abc").hexdigest())

def h32(data: bytes) -> bytes:
    return hashlib.sha256(data).digest()[:4]      # truncate to 32 bits

seen = {}
i = 0
while True:
    m = f"invoice-{i}".encode()
    t = h32(m)
    if t in seen:
        print(seen[t].decode(), m.decode(), t.hex(), "after", i + 1, "hashes")
        break
    seen[t] = m
    i += 1
```

Output:

```bash
ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad
invoice-70535 invoice-86732 38c845de after 86733 hashes
```

The expected number of tries for a 32-bit output is √(π/2 · 2^32) ≈ 82,000, and this run needed 86,733, a tenth of a second. Each extra output bit multiplies collision work by only √2.

## Where this shows up today

As of November 2026, NIST plans to complete its transition away from SHA-1 for all applications by December 31, 2030 (announced December 2022; SHA-1 signature generation was already disallowed), and SHA-2 (FIPS 180-4) and SHA-3 (FIPS 202) are the approved hash families. Git has long supported SHA-256 repositories as an alternative to its SHA-1 object names.

## Pitfalls checklist

- Calling `SHA-256(email)` or `SHA-256(phone)` anonymization.
- Truncating hashes for short identifiers without redoing the collision arithmetic.
- Keeping MD5 or SHA-1 where attackers can submit content that gets signed, deduplicated or cached.
- Assuming that "MD5 is broken" means it can be inverted; its failure is collisions.
- Using a fast hash where a keyed MAC or a password hash is required.

## Key takeaways

- An n-bit hash offers about 2^n preimage and second-preimage resistance but only 2^(n/2) collision resistance.
- Collision resistance matters whenever an attacker influences what is hashed and later trusted.
- Hashing a small input space hides nothing; enumeration reverses it.
- Use instead: SHA-256, SHA-512 or SHA-3 for integrity and signatures; HMAC for keyed identifiers; a password hash for passwords.

## Sources

- NIST FIPS 180-4, *Secure Hash Standard (SHS)*, 2015; NIST FIPS 202, *SHA-3 Standard*, 2015.
- NIST, "NIST Transitioning Away from SHA-1 for All Applications", December 15, 2022.
- X. Wang, H. Yu, "How to Break MD5 and Other Hash Functions", EUROCRYPT 2005.
- M. Stevens et al., "Short Chosen-Prefix Collisions for MD5 and the Creation of a Rogue CA Certificate", CRYPTO 2009.
- M. Stevens et al., "The First Collision for Full SHA-1", CRYPTO 2017; G. Leurent, T. Peyrin, "SHA-1 is a Shambles", USENIX Security 2020.
