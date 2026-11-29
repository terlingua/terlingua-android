---
title: "Length Extension and HMAC"
questions:
  - id: "why-prefix-mac-fails"
    type: "single"
    prompt: "An API authenticates requests with `tag = SHA256(key ‖ message)`. Why can an attacker who sees one valid (message, tag) pair forge a tag for a longer message without the key?"
    explanation: |-
      SHA-256 is a Merkle–Damgård hash: it pads the input, splits it into 64-byte blocks and updates a 256-bit chaining state with each block; the digest *is* the final state. An attacker who knows H(key ‖ m) and the length of key ‖ m can load that digest as the state and keep hashing more blocks. The result is a valid tag for key ‖ m ‖ pad ‖ extra, where pad is the standard padding the original hash appended (determined by the length alone) and extra is anything the attacker wants. The key never needs to be known.

      "Known collisions" is false for SHA-256, and collisions are not what this attack uses.

      "The key can be read back" is false; preimage resistance protects the key. The attack extends the hash without inverting it.

      "Brute-force the key" is irrelevant for a random 256-bit key; the attack works whatever the key's strength.
    options:
      - text: "The tag is the final internal state, so hashing can resume"
        correct: true
      - text: "SHA-256 has known collisions, so another message shares the tag"
      - text: "The key comes first, so it can be read back out of the digest"
      - text: "SHA-256 is fast enough that the key itself can be brute-forced"
  - id: "sha256-padding-blocks"
    type: "single"
    prompt: "SHA-256 pads a message with one `0x80` byte, then zero bytes, then the 8-byte bit length, up to a multiple of 64 bytes. How many 64-byte blocks are hashed for a 55-byte message and for a 56-byte message?"
    explanation: |-
      The padding needs at least 1 + 8 = 9 bytes (the `0x80` marker and the length).

      - 55 + 9 = 64 bytes: exactly one block, with no zero bytes.
      - 56 + 9 = 65 bytes: more than one block, so zero bytes extend the padding to fill two: 56 + 1 + 63 zero bytes + 8 = 128 bytes.

      In general the block count is ⌈(L + 9) / 64⌉.

      "1 block for both" forgets the 9 bytes of mandatory padding.

      "2 blocks for both" assumes padding always adds a whole block, which is PKCS#7's rule for block ciphers, not SHA-256's.

      "2 from 57 on" places the boundary one byte late.

      This matters for length extension: the "glue" padding an attacker must reproduce depends only on the length of key ‖ message, so knowing (or guessing) the key length is enough.
    options:
      - text: "1 block for both, since both are under 64 bytes"
      - text: "1 block for 55 bytes, 2 blocks for 56 bytes"
        correct: true
      - text: "2 blocks for both, since padding always adds a block"
      - text: "1 block for 55 bytes, 1 block for 56, 2 from 57 on"
  - id: "hmac-long-key"
    type: "single"
    prompt: "HMAC-SHA256 is called with a 100-byte key. What key material actually enters the ipad and opad computations?"
    explanation: |-
      RFC 2104 defines HMAC over a hash with block size B (64 bytes for SHA-256). Keys longer than B are first hashed, giving K′ = SHA-256(K), 32 bytes; keys of B bytes or fewer are used directly. K′ is then padded with zeros to B bytes and XORed with ipad (`0x36` repeated) and opad (`0x5c` repeated). So a 100-byte key K and the 32-byte value SHA-256(K) are interchangeable HMAC keys, which the worked example confirms.

      "First 64 bytes" describes truncation, which HMAC never does; truncating would silently weaken long keys.

      "All 100 bytes unchanged" ignores that the key must fit one block to be XORed with the pads.

      "Padded to 128 bytes" uses SHA-512's block size, not SHA-256's.

      Practical rule: a uniformly random key of 32 bytes (the hash output size) is all HMAC-SHA256 needs; longer keys add nothing.
    options:
      - text: "The first 64 bytes of the key; the remaining 36 bytes are dropped"
      - text: "All 100 bytes, because HMAC accepts any key length unchanged"
      - text: "SHA-256 of the key (32 bytes), zero-padded to the 64-byte block"
        correct: true
      - text: "The key zero-padded to 128 bytes, two SHA-256 blocks"
  - id: "webhook-secret-prefix"
    type: "single"
    prompt: "A webhook sender signs payloads with `hashlib.sha256(secret + body).hexdigest()`. What is the problem, and what is the fix?"
    explanation: |-
      `SHA256(secret ‖ body)` is the secret-prefix MAC, which length extension breaks: from a captured (body, tag) the attacker computes the tag of body ‖ glue padding ‖ extra, for example a body with an appended JSON field or query parameter that a lenient parser accepts. `hmac.new(secret, body, hashlib.sha256)` is the standard fix; HMAC's outer hash hides the inner state.

      "Base64 would hide it" changes the encoding; the decoded bytes are the same internal state.

      "SHA-512 would prevent the extension" is false; SHA-512 is also Merkle–Damgård with the full state as output. (Truncated variants such as SHA-512/256 are not extendable, but HMAC is the right tool.)

      "`body + secret` is fully secure" overstates it: secret-suffix MACs resist length extension but fall to offline collisions, since H(body1) = H(body2) implies equal tags. HMAC needs no such assumption.
    options:
      - text: "Hex output exposes the state; base64 would hide it from attackers"
      - text: "SHA-256 is the weak point; SHA-512 would prevent the extension"
      - text: "Putting `body + secret` instead makes the construction fully secure"
      - text: "Anyone can append data and compute a valid tag; use HMAC-SHA256"
        correct: true
  - id: "no-length-extension"
    type: "multiple"
    prompt: "Which of these keyed constructions are NOT vulnerable to length-extension forgery? Select all that apply."
    explanation: |-
      Length extension needs the digest to reveal the complete internal state of a Merkle–Damgård hash.

      - HMAC hashes the inner result again under a second key-derived block, so the visible tag is not a resumable state of the inner computation.
      - SHA-3 is a sponge: the output is only part of a 1,600-bit state, and the hidden "capacity" part cannot be recovered from it. SHA-3's designers explicitly allow key-prefix MACs; NIST standardizes KMAC (SP 800-185) as the keyed form.
      - SHA-512/256 outputs 256 bits of a 512-bit state, so the attacker lacks the other half and cannot resume.

      "SHA-512(key ‖ message)" outputs the full 512-bit state and is extendable exactly like SHA-256.

      "SHA-1(key ‖ message)" is Merkle–Damgård with a full-state output, so it is extendable (on top of SHA-1's collision weaknesses).
    options:
      - text: "SHA-512(key ‖ message)"
      - text: "HMAC-SHA256(key, message)"
        correct: true
      - text: "SHA3-256(key ‖ message)"
        correct: true
      - text: "SHA-512/256(key ‖ message)"
        correct: true
      - text: "SHA-1(key ‖ message)"
  - id: "why-hmac-nests"
    type: "single"
    prompt: "HMAC computes H((K ⊕ opad) ‖ H((K ⊕ ipad) ‖ m)). What does the outer hash contribute?"
    explanation: |-
      The inner hash alone, H((K ⊕ ipad) ‖ m), is a secret-prefix MAC and would be extendable. The outer hash takes that inner digest as a short fixed-length input under a differently masked key, so the published tag reveals nothing an attacker can resume from. Bellare, Canetti and Krawczyk proved HMAC is a secure MAC assuming the hash's compression function is a pseudorandom function, a weaker requirement than collision resistance, which is why HMAC-MD5 and HMAC-SHA1 were not broken by those hashes' collision attacks (they are still retired for new designs).

      "Doubles the output length" is false; the tag is one hash output (32 bytes for SHA-256).

      "Twice as slow" is a negligible constant and not a security mechanism; a 256-bit key resists brute force on its own.

      "Recover the key" is false; the verifier already has the key and simply recomputes the tag.
    options:
      - text: "It doubles the output length, giving 512-bit tags from SHA-256"
      - text: "Rehashing under a second keyed pad hides the inner state"
        correct: true
      - text: "It makes HMAC twice as slow, which is what defeats brute force"
      - text: "It lets the verifier recover the key and confirm the sender"
---
## Learning objectives

- Explain the Merkle–Damgård structure and SHA-256's padding rule.
- Describe length extension at the level of state and padding, and why `H(key ‖ m)` is not a MAC.
- Use HMAC correctly, including its key-length rules.
- Name constructions that are not extendable.

## The invariant

A **MAC** (message authentication code) gives integrity and authenticity between parties who share a key: without the key, nobody can produce a valid tag for a new message, even after seeing tags for many messages of their choice. A hash function alone is not a MAC, and gluing a key onto a hash does not reliably make one.

**Merkle–Damgård.** MD5, SHA-1, SHA-256 and SHA-512 all pad the input, split it into blocks (64 bytes for SHA-256) and run a compression function that updates a chaining state block by block. The padding is a fixed function of the length: a `0x80` byte, zeros, and the bit length in the last 8 bytes, so a message of L bytes occupies ⌈(L + 9)/64⌉ blocks. The digest is the final chaining state.

**Length extension.** Given H(key ‖ m) and the length of key ‖ m, an attacker sets the chaining state to the digest and keeps compressing additional blocks. The result is a valid H(key ‖ m ‖ glue ‖ extra) for any extra, where glue is the padding of the original input. Nothing about the key is learned or needed. Real attacks used this against API signatures built as `md5(secret + params)`, with the appended parameters overriding earlier ones.

**HMAC** (RFC 2104) avoids the problem by nesting:

HMAC(K, m) = H((K′ ⊕ opad) ‖ H((K′ ⊕ ipad) ‖ m))

where K′ is the key padded with zeros to the block size, or hashed first if longer than a block, ipad is `0x36` repeated and opad is `0x5c` repeated. Its security proof needs only that the compression function behaves like a pseudorandom function. Other non-extendable choices: SHA-3 and its keyed form KMAC (sponge construction, hidden capacity), truncated SHA-2 variants (SHA-512/256), and keyed BLAKE2/BLAKE3.

Verification must use constant-time comparison (chapter 1), and keys should be random and at least as long as the security target (32 bytes for HMAC-SHA256).

## Worked example

The padding an attacker would need to reproduce, the RFC 4231 test vector for HMAC-SHA256, and the long-key rule:

```python
import hashlib, hmac

def md_padding(n: int) -> bytes:
    """SHA-256 padding for an n-byte message: 0x80, zeros, 64-bit bit length."""
    return b"\x80" + b"\x00" * ((55 - n) % 64) + (8 * n).to_bytes(8, "big")

for n in (41, 55, 56):
    total = n + len(md_padding(n))
    print(n, "bytes ->", total // 64, "block(s)")

print(md_padding(41).hex())

tag = hmac.new(b"Jefe", b"what do ya want for nothing?", hashlib.sha256).hexdigest()
print(tag)

long_key = bytes(range(100))
same = hmac.new(long_key, b"m", hashlib.sha256).digest() == \
       hmac.new(hashlib.sha256(long_key).digest(), b"m", hashlib.sha256).digest()
print("100-byte key equivalent to its SHA-256:", same)
```

Output:

```bash
41 bytes -> 1 block(s)
55 bytes -> 1 block(s)
56 bytes -> 2 block(s)
8000000000000000000000000000000000000000000148
5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843
100-byte key equivalent to its SHA-256: True
```

For a 41-byte key ‖ message, the glue is `80`, fourteen zero bytes and the length 41 × 8 = 328 = `0x148` bits. An extended message would contain exactly these bytes before the appended data, which is why extension forgeries carry odd binary in the middle; lenient parsers often ignore it.

## Where this shows up today

As of November 2026, webhook signature schemes from major platforms use HMAC-SHA256 over the raw body (often with a timestamp), and RFC 2104 and FIPS 198-1 still define HMAC. SHA-3's KMAC is specified in NIST SP 800-185. Secret-prefix MACs remain a recurring finding in hand-rolled API signing.

## Pitfalls checklist

- Writing `sha256(secret + data)` or `md5(key + params)` as a signature.
- Switching to SHA-512 and believing extension is fixed.
- Comparing HMAC tags with `==` (chapter 1).
- Using a short or human-chosen string as the HMAC key.
- Signing a parsed, re-serialized form instead of the exact bytes received.

## Key takeaways

- Merkle–Damgård digests are resumable states; `H(key ‖ m)` is forgeable by extension.
- HMAC nests two keyed hashes and is the standard MAC for SHA-2.
- SHA-3/KMAC, truncated SHA-2 and keyed BLAKE2 are not extendable.
- Use instead: HMAC-SHA256 with a random 32-byte key and constant-time verification.

## Sources

- RFC 2104, *HMAC: Keyed-Hashing for Message Authentication*, 1997; NIST FIPS 198-1.
- RFC 4231, *Identifiers and Test Vectors for HMAC-SHA-224, HMAC-SHA-256, HMAC-SHA-384, and HMAC-SHA-512* (test case 2).
- M. Bellare, R. Canetti, H. Krawczyk, "Keying Hash Functions for Message Authentication", CRYPTO 1996.
- NIST FIPS 180-4 (SHA-2 padding); NIST FIPS 202 (SHA-3); NIST SP 800-185 (KMAC).
- T. Duong, J. Rizzo, "Flickr's API Signature Forgery Vulnerability", 2009.
