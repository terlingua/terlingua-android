---
title: "CBC Initialization Vectors and Padding Oracles"
questions:
  - id: "cbc-ciphertext-bit-flip"
    type: "single"
    prompt: "A message of three blocks is encrypted with AES-CBC. An attacker flips the lowest bit of byte 3 in ciphertext block C1 and the receiver decrypts. What happens to the plaintext blocks P1, P2 and P3?"
    explanation: |-
      CBC decryption computes Pi = D_K(Ci) ⊕ C(i−1), with C0 = IV. A change in C1 enters two places:

      - P1 = D_K(C1′) ⊕ IV. A block cipher maps a one-bit input change to an unpredictable output, so P1 becomes garbage.
      - P2 = D_K(C2) ⊕ C1′. Here C1 is only XORed in, so the flipped bit flips exactly the same bit of P2: byte 3 changes by `0x01`.
      - P3 = D_K(C3) ⊕ C2 does not involve C1, so it is unchanged.

      "Only P1 changes, only in byte 3" treats the block cipher as if it were XOR.

      "All become unpredictable" assumes errors propagate down the chain; CBC decryption is self-synchronizing after one block.

      "Only P2 changes" ignores that P1 passes C1 through the block cipher.

      The controlled change to P2 is what padding-oracle and bit-flipping attacks exploit.
    options:
      - text: "Only P1 changes, and only in byte 3"
      - text: "P1, P2 and P3 all become unpredictable"
      - text: "Only P2 changes, in byte 3; P1 decrypts normally"
      - text: "P1 is garbled, P2 has byte 3 flipped, P3 is unchanged"
        correct: true
  - id: "cbc-iv-bit-flip"
    type: "single"
    prompt: "A CBC message starts with the block `user=alice;id=42`. The attacker XORs byte 5 of the IV, which travels in clear, with `0x20` and the receiver decrypts. What changes?"
    explanation: |-
      The first block decrypts as P1 = D_K(C1) ⊕ IV. The IV is only XORed into P1, so changing IV byte 5 by `0x20` changes P1 byte 5 by `0x20`: `a` is `0x61`, and `0x61 ⊕ 0x20 = 0x41`, which is `A`. C1 itself is untouched, so later blocks decrypt as before.

      "P1 becomes unpredictable" describes a change to C1, not to the IV.

      "Every block changes" confuses decryption with encryption: in encryption, the IV influences every later ciphertext block; in decryption, each block depends only on its own and the previous ciphertext block.

      "Nothing changes" is the dangerous one: the IV is public but it is an input to decryption. A clear-text IV that is not authenticated lets an attacker edit the first block bit by bit.
    options:
      - text: "Only byte 5 of P1, so the text reads `user=Alice;id=42`"
        correct: true
      - text: "P1 becomes unpredictable and byte 5 of P2 flips"
      - text: "Every block changes, because the IV feeds the whole chain"
      - text: "Nothing, because the IV is public and not used in decryption"
  - id: "static-zero-iv"
    type: "single"
    prompt: "A service encrypts every record with AES-CBC under one key and `aes.IV = new byte[16]` (all zeros). What does this leak?"
    explanation: |-
      With a fixed IV, CBC is deterministic. Two records that share their first k plaintext blocks produce the same first k ciphertext blocks, because C1 = E_K(P1 ⊕ IV) is then a function of P1 alone, and each following block depends only on the previous ciphertext block and the plaintext. An observer learns which records are equal and how long their common prefix is (in whole blocks).

      "Nothing" assumes chaining alone randomizes. Chaining spreads differences forward but does not randomize the starting point; only a random IV does.

      "The key" is not exposed; AES resists key recovery even with known IVs and plaintexts.

      "Turns CBC into ECB" overstates it: after the first differing block, chaining makes later blocks differ, so equal blocks in different positions or after a difference are not revealed.

      Fix: a fresh random IV from a CSPRNG for every encryption (prepended to the ciphertext), or better an AEAD mode with a unique nonce.
    options:
      - text: "Nothing, because CBC chains blocks and hides all equalities"
      - text: "Records with equal leading blocks get equal leading ciphertext blocks"
        correct: true
      - text: "The key, which the zero IV lets an attacker compute"
      - text: "Every block's equality, because a zero IV turns CBC into plain ECB mode"
  - id: "unpredictable-iv"
    type: "single"
    prompt: "TLS 1.0 used the last ciphertext block of the previous record as the next record's CBC IV. Why must a CBC IV be unpredictable, not merely unique?"
    explanation: |-
      Suppose a target block was encrypted as C = E_K(P ⊕ V), with V known (the IV or previous ciphertext block). If the attacker knows the next IV, N, and can get chosen plaintext encrypted (as script in a browser can), they submit X = G ⊕ N ⊕ V for a guess G. The first resulting block is E_K(X ⊕ N) = E_K(G ⊕ V), which equals C exactly when G = P. Each query tests one guess; with mostly known content (for example a cookie with a few unknown bytes per block) this recovers secrets. This is the BEAST attack's core.

      "Unique IVs suffice for CBC" reverses the rules: CTR needs uniqueness, CBC needs unpredictability.

      "Compute the key" is wrong; the attack confirms plaintext guesses, it never touches the key.

      "Only when meant to be secret" misses the point: the IV may be public *after* use, but must not be known *before* the attacker chooses the plaintext.
    options:
      - text: "Unique IVs suffice for CBC; unpredictability matters only for CTR mode nonces"
      - text: "A predictable IV lets the attacker compute the key from two records"
      - text: "A known next IV lets chosen plaintext test a guess about an earlier block"
        correct: true
      - text: "Predictability only matters when the IV is also meant to be kept secret"
  - id: "padding-oracle-conditions"
    type: "multiple"
    prompt: "Which conditions does a CBC padding-oracle attack need? Select all that apply."
    explanation: |-
      The attack modifies the block before a target ciphertext block and submits the pair. Because Pi = D_K(Ci) ⊕ C(i−1), each modification changes the target plaintext in a controlled way, and the receiver's reaction says whether the result ends in valid PKCS#7 padding. Adjusting one byte at a time until the padding is valid reveals D_K(Ci) byte by byte, and from it the plaintext. It needs three things: the receiver decrypts attacker-modified input, the padding check is observable (a distinct error, status code, log message or time difference), and nothing authenticates the ciphertext before unpadding.

      "Knowledge of the IV, which CBC keeps secret" is wrong twice: IVs are sent in clear and the attack works on any block regardless.

      "Make the server encrypt chosen plaintext" is not required; this is a chosen-*ciphertext* attack, using only decryptions.

      Fix: authenticate first (Encrypt-then-MAC verified in constant time before any decryption) or use AEAD, which never releases unauthenticated plaintext.
    options:
      - text: "Knowledge of the IV, which CBC normally keeps secret"
      - text: "The receiver decrypts ciphertexts that the attacker has modified"
        correct: true
      - text: "Valid and invalid padding produce distinguishable responses or timings"
        correct: true
      - text: "No integrity check rejects modified ciphertexts before padding is checked"
        correct: true
      - text: "A way to make the server encrypt any plaintext of the attacker's own choice"
  - id: "padding-oracle-query-count"
    type: "single"
    prompt: "A padding oracle recovers one plaintext byte with at most 256 queries. In the worst case, how many queries recover a 64-byte (four-block) CBC message?"
    explanation: |-
      The attack proceeds byte by byte and block by block, with at most 256 candidate values per byte.

      - Bytes: 4 blocks × 16 bytes = 64 bytes.
      - Worst case: 64 × 256 = 16,384 queries (about half that on average).

      "1,024 queries" counts 256 per block, as if each block fell in one step.

      "4,096 queries" is one block's worth (16 × 256).

      "About 2^128" is the cost of brute-forcing a block without an oracle; the oracle reduces it to linear work in the message length, which is why a single bit of leaked information per query is catastrophic.
    options:
      - text: "16,384 queries"
        correct: true
      - text: "1,024 queries"
      - text: "4,096 queries"
      - text: "About 2^128 queries"
---
## Learning objectives

- Write CBC encryption and decryption equations and trace a bit flip through them.
- Explain why a CBC IV must be random and unpredictable.
- Describe the conditions and cost of a padding-oracle attack, without implementing one.
- Apply the fix: authenticate before decrypting, or use AEAD.

## The invariant

**CBC** (cipher block chaining) XORs each plaintext block with the previous ciphertext block before encrypting:

- Encrypt: Ci = E_K(Pi ⊕ C(i−1)), with C0 = IV.
- Decrypt: Pi = D_K(Ci) ⊕ C(i−1).

The chaining hides repeated blocks, but only if the starting point is random. A fixed or reused IV makes CBC deterministic for equal prefixes. NIST SP 800-38A requires the IV to be **unpredictable** as well as unique: if an attacker knows the next IV before choosing a plaintext, they can test guesses about earlier blocks (the BEAST attack against TLS 1.0, which chained IVs across records).

The decryption equation has a second consequence. The previous ciphertext block (or the IV) is only XORed into the next plaintext. Flipping a bit in C(i−1) garbles Pi−1 but flips the *same* bit in Pi; flipping a bit in the IV flips that bit of P1 and nothing else. CBC ciphertext is therefore malleable in a controlled way.

A **padding oracle** combines that malleability with any observable difference between "padding valid" and "padding invalid". The attacker edits the block before a target block, submits it, and watches whether the padding check passes. Each answer narrows one byte of D_K(Ci); 256 tries per byte suffice, so whole messages fall with linear work. Vaudenay described the attack in 2002; it later broke ASP.NET's encrypted ViewState (2010), and Lucky Thirteen (2013) showed that even a timing difference in TLS's MAC-then-encrypt processing works as the oracle.

The root cause is decrypting and parsing data that has not been authenticated. The fix is structural, not cosmetic: identical error messages do not remove timing differences. Authenticate the ciphertext first and reject anything that fails, before decryption or unpadding, or use an AEAD mode that does this inside the primitive.

## Worked example

Flip one bit in C1, and separately one bit in the IV, of a three-block CBC message (no padding, to keep the blocks aligned):

```python
import os
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

key, iv = os.urandom(16), os.urandom(16)
p = b"user=alice;id=42" b"role=user;team=7" b"lang=en;tz=UTC+0"

def enc(iv, data):
    e = Cipher(algorithms.AES(key), modes.CBC(iv)).encryptor()
    return e.update(data) + e.finalize()

def dec(iv, data):
    d = Cipher(algorithms.AES(key), modes.CBC(iv)).decryptor()
    return d.update(data) + d.finalize()

c = bytearray(enc(iv, p))
c[3] ^= 0x01                      # flip one bit in C1, byte 3
out = dec(iv, bytes(c))
print("P1 intact:", out[:16] == p[:16])
print("P2:", out[16:32])
print("P3:", out[32:48])

iv2 = bytearray(iv)
iv2[5] ^= 0x20                    # flip one bit in the IV, byte 5
print("P1 with flipped IV:", dec(bytes(iv2), enc(iv, p))[:16])
```

Output:

```bash
P1 intact: False
P2: b'rold=user;team=7'
P3: b'lang=en;tz=UTC+0'
P1 with flipped IV: b'user=Alice;id=42'
```

`e` (`0x65`) became `d` (`0x64`) in P2, P1 became random bytes, and P3 survived. The IV flip edited one character of P1 without any garbage at all. Nothing in CBC noticed either change.

## Where this shows up today

As of November 2026, TLS 1.3 (RFC 9846, which obsoleted RFC 8446 in July 2026) allows only AEAD cipher suites, so CBC record protection survives only in TLS 1.2 deployments and in application code. Hand-built "AES-CBC plus custom framing" in storage formats and tokens remains where padding oracles are found.

## Pitfalls checklist

- Using a constant, zero, counter or timestamp IV for CBC.
- Deriving the IV from the key or the message, which makes encryption deterministic.
- Returning different errors, status codes or timings for bad padding and bad data.
- Checking a MAC only after decrypting and unpadding (MAC-then-encrypt).
- Trusting fields in a CBC-encrypted token because "it decrypted fine".

## Key takeaways

- CBC needs a fresh, unpredictable IV per message.
- A change to C(i−1) or the IV flips the same bits in Pi: CBC is malleable.
- Any observable padding check is a decryption oracle that reveals plaintext with about 256 queries per byte.
- Verify integrity before decryption, in constant time, or never handle unauthenticated ciphertext at all.
- Use instead: AES-GCM or ChaCha20-Poly1305.

## Sources

- NIST SP 800-38A, *Recommendation for Block Cipher Modes of Operation: Methods and Techniques*, 2001 (CBC and Appendix C on IV generation).
- S. Vaudenay, "Security Flaws Induced by CBC Padding", EUROCRYPT 2002.
- T. Duong, J. Rizzo, "Here Come The ⊕ Ninjas" (BEAST), 2011; N. AlFardan, K. Paterson, "Lucky Thirteen", IEEE S&P 2013.
- RFC 9846, *The Transport Layer Security (TLS) Protocol Version 1.3*.
- J.-P. Aumasson, *Serious Cryptography*, No Starch Press.
