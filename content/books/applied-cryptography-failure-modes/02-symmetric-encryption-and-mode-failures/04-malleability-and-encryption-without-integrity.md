---
title: "Malleability: Encryption Without Integrity"
questions:
  - id: "single-byte-delta"
    type: "single"
    prompt: "In an AES-CTR ciphertext, byte 10 is `0x5a` and the attacker knows the plaintext byte there is the digit `1` (`0x31`). Which value should they write into ciphertext byte 10 so that it decrypts to `9` (`0x39`)?"
    explanation: |-
      CTR decrypts each byte as P = C ⊕ KS. XORing a difference Δ into the ciphertext XORs the same Δ into the plaintext, without touching or knowing KS.

      - Δ = `0x31` ⊕ `0x39` = `0x08`.
      - New ciphertext byte = `0x5a` ⊕ `0x08` = `0x52`.
      - Check: the old plaintext was `0x5a` ⊕ KS = `0x31`, so KS = `0x6b`, and `0x52` ⊕ `0x6b` = `0x39`.

      "`0x62`" adds 8 (`0x5a` + `0x08`) instead of XORing; addition and XOR agree only when no carries occur.

      "`0x39`" writes the desired plaintext into the ciphertext, ignoring the keystream.

      "`0x08`" is the difference itself, not the edited byte.
    options:
      - text: "`0x62`"
      - text: "`0x52`"
        correct: true
      - text: "`0x39`"
      - text: "`0x08`"
  - id: "ctr-role-cookie"
    type: "single"
    prompt: "A site stores `role=user` in a cookie encrypted with AES-CTR, a fresh random nonce per cookie, and no MAC. An attacker turns their own cookie into `role=root` without the key. What is the flaw, and the fix?"
    explanation: |-
      The attacker knows the format and their own plaintext (`role=user`). XORing `user` ⊕ `root` = `07 1c 0a 06` into ciphertext bytes 5 to 8 produces a cookie that decrypts to `role=root`. Encryption provides confidentiality only; with no MAC, the server cannot tell an edited ciphertext from a genuine one.

      "The nonce should be a counter" confuses two rules. Nonce uniqueness prevents keystream reuse; it does nothing against editing one ciphertext.

      "Must have the key" is the core misconception about malleability: no key is needed to make a predictable change.

      "Base64url-encoding" is a reversible encoding; the attacker decodes, edits and re-encodes.

      The fix is authenticated encryption (AES-GCM, ChaCha20-Poly1305), which rejects any modified ciphertext. Even better for sessions: keep the role on the server and give the client only an opaque random session identifier.
    options:
      - text: "The nonce should be a counter; with counters, bit flipping is impossible"
      - text: "The attacker must have the key to produce `root`, so the key leaked"
      - text: "Unauthenticated CTR passes XOR edits through; use an AEAD such as AES-GCM"
        correct: true
      - text: "Base64url-encoding the cookie would stop the attacker from editing its bytes"
  - id: "crc-fixup"
    type: "single"
    prompt: "A protocol appends CRC32(M) to message M and encrypts both with a stream cipher. An attacker XORs a difference Δ into the encrypted message part. What must they XOR into the encrypted CRC field so that the receiver's check passes?"
    explanation: |-
      CRC32 is affine over XOR for equal-length inputs: CRC(M ⊕ Δ) = CRC(M) ⊕ CRC(Δ) ⊕ CRC(0^n), where 0^n is a zero string of the same length. The correction term depends only on Δ, which the attacker chose. Because the stream cipher also passes XOR differences through, XORing that term into the encrypted CRC field adjusts the decrypted CRC exactly. This is how WEP's "integrity check value" was defeated.

      "Any change is caught" assumes a checksum resists deliberate edits. Checksums detect random errors; they have no key, so anyone can compute them.

      "CRC32(Δ) alone" omits the constant term that comes from CRC's initial value and final XOR; it is linear only after that constant is accounted for.

      "It cannot be done" overlooks that neither M nor the key is needed: the attacker works entirely with differences.
    options:
      - text: "Nothing; any change to M is caught when the CRC is recomputed"
      - text: "CRC32(Δ) alone, since CRC is linear over XOR"
      - text: "It cannot be done, because the CRC is encrypted and M is unknown"
      - text: "CRC32(Δ) ⊕ CRC32(0…0) for zeros of Δ's length; no key needed"
        correct: true
  - id: "valid-json-proves-nothing"
    type: "single"
    prompt: "A service decrypts a client-supplied token with AES-CBC (random IV, no MAC) and the result parses as valid JSON with the expected fields. What does that establish?"
    explanation: |-
      Without a MAC, decryption is a public function of the ciphertext in the sense that matters: every ciphertext decrypts to *something*. An attacker who edits known positions (the IV for the first block, or a previous ciphertext block) produces precisely chosen plaintext changes, so validity checks on the output prove nothing.

      "Only the server has the key" confuses confidentiality with authenticity. Producing a ciphertext that decrypts to chosen content does not require the key when the attacker starts from a genuine ciphertext.

      "Random edits rarely give valid JSON" assumes edits are random; malleability attacks make targeted edits.

      "Fresh, since the random IV prevents replay" confuses IV randomness with replay protection; an old token replays perfectly well. Freshness needs timestamps or nonces checked by the server, inside an authenticated token.
    options:
      - text: "Nothing about who produced it or whether it was modified"
        correct: true
      - text: "That the server created it, since only the server has the key"
      - text: "That it is unmodified, since random edits rarely give valid JSON"
      - text: "That it is fresh, since the random IV prevents replay"
  - id: "tamper-detecting-designs"
    type: "multiple"
    prompt: "Which designs detect tampering with the ciphertext before any plaintext is used? Select all that apply."
    explanation: |-
      Integrity requires a keyed check that an attacker cannot recompute and that is verified before plaintext is released. AES-GCM and ChaCha20-Poly1305 are AEAD modes: decryption fails with an error if the tag does not match, and no plaintext is returned. Encrypt-then-MAC with HMAC over the IV and ciphertext gives the same guarantee when the tag is checked first, in constant time, with a separate key.

      "AES-CBC with a fresh random IV" provides confidentiality against chosen-plaintext attackers but no integrity; the IV makes encryption randomized, not tamper-evident.

      "AES-CTR with an encrypted CRC32" fails because CRC is unkeyed and affine; differences can be corrected through the stream cipher.
    options:
      - text: "ChaCha20-Poly1305, with the library verifying the tag on decryption"
        correct: true
      - text: "AES-CBC with a fresh random IV from a CSPRNG for every message"
      - text: "AES-CTR with a CRC32 of the plaintext encrypted alongside the message"
      - text: "AES-GCM, with the library verifying the tag on decryption"
        correct: true
      - text: "AES-CBC plus HMAC-SHA256 over IV and ciphertext, checked first"
        correct: true
---
## Learning objectives

- Show how XOR differences pass through stream-cipher and CBC encryption.
- Compute the ciphertext edit that produces a chosen plaintext change.
- Explain why checksums such as CRC32 do not provide integrity, even when encrypted.
- Choose constructions that detect tampering before plaintext is released.

## The invariant

Encryption protects **confidentiality**. It says nothing about **integrity** (was it changed?) or **authenticity** (who produced it?). A scheme where a predictable edit to the ciphertext causes a predictable change in the plaintext is called **malleable**, and every unauthenticated mode in this chapter is malleable:

| Mode | Edit | Effect on plaintext |
|---|---|---|
| CTR, ChaCha20, any stream cipher | XOR Δ into byte i of C | byte i of P changes by Δ |
| CBC | XOR Δ into the IV | P1 changes by Δ |
| CBC | XOR Δ into block C(i−1) | Pi changes by Δ, P(i−1) is garbled |
| ECB | reorder or splice blocks | blocks move with their content |

The attacker needs no key. They need only the position of the field and the change they want, which a known format usually provides: `amount=0100`, `role=user`, `{"admin":false}`.

Adding a **checksum** does not help. CRC32 has no key, so anyone can compute it, and it is affine over XOR: CRC(M ⊕ Δ) = CRC(M) ⊕ CRC(Δ) ⊕ CRC(0^n). An attacker can therefore fix up even an *encrypted* CRC, because the stream cipher passes the correction through unchanged. WEP's encrypted CRC failed exactly this way.

Nor does "it decrypted to valid data" prove anything: every ciphertext decrypts to something, and targeted edits produce well-formed results.

Integrity requires a **keyed** check, a MAC or the tag of an AEAD mode, verified **before** any decrypted byte is used. The receiver must treat a failed check as "this message does not exist": no partial output, no distinguishable error, no parsing.

## Worked example

A message "protected" by an encrypted CRC32, and an attacker who knows the format but not the key:

```python
import os, struct, zlib
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

key, nonce = os.urandom(32), os.urandom(16)

def ctr(data: bytes) -> bytes:
    c = Cipher(algorithms.AES(key), modes.CTR(nonce)).encryptor()
    return c.update(data) + c.finalize()

def xor(a: bytes, b: bytes) -> bytes:
    return bytes(x ^ y for x, y in zip(a, b))

def seal(msg: bytes) -> bytes:                 # "integrity" via an encrypted CRC32
    return ctr(msg + struct.pack(">I", zlib.crc32(msg)))

def open_(blob: bytes) -> bytes:
    data = ctr(blob)                           # CTR decryption = encryption
    msg, crc = data[:-4], struct.unpack(">I", data[-4:])[0]
    if zlib.crc32(msg) != crc:
        raise ValueError("checksum mismatch")
    return msg

msg = b"pay=0100;to=alice"
blob = seal(msg)

# Attacker: knows the format, not the key.
delta = xor(b"pay=0100;to=alice", b"pay=9100;to=alice")
fix = zlib.crc32(delta) ^ zlib.crc32(bytes(len(delta)))
forged = xor(blob, delta + struct.pack(">I", fix))
print(open_(forged))
```

Output:

```bash
b'pay=9100;to=alice'
```

The forged message passes the checksum. The fix replaces the whole construction with an AEAD, which rejects the same edit:

```python
import os
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.exceptions import InvalidTag

aead = AESGCM(AESGCM.generate_key(bit_length=256))
nonce = os.urandom(12)
blob = bytearray(aead.encrypt(nonce, b"pay=0100;to=alice", None))
blob[4] ^= 0x09                                   # same edit as before
try:
    aead.decrypt(nonce, bytes(blob), None)
except InvalidTag:
    print("rejected")
```

Output:

```bash
rejected
```

## Where this shows up today

As of November 2026, the authenticated modes are the first-class APIs: .NET's `AesGcm` and `ChaCha20Poly1305` classes (with `AesGcm` constructors that omit the tag size obsolete since .NET 8, warning SYSLIB0053), Web Crypto's `AES-GCM`, and pyca/cryptography's `AESGCM` and Fernet recipes. Unauthenticated CTR and CBC remain available for compatibility, which is how they keep reaching new code.

## Pitfalls checklist

- Treating "only the server has the key" as proof that decrypted data is genuine.
- Protecting ciphertext with CRCs, plain hashes or "magic" header bytes.
- Validating structure (JSON, length, field names) after decryption instead of verifying a tag before it.
- Putting authorization data (roles, prices, user ids) in client-held encrypted blobs without authentication.
- Catching an authentication failure and continuing with the decrypted bytes anyway.

## Key takeaways

- Unauthenticated encryption is malleable: XOR differences pass through to the plaintext.
- Attackers need a known format, not the key.
- Checksums are unkeyed and affine; encrypting them adds nothing.
- Use instead: an AEAD mode, or Encrypt-then-MAC verified in constant time before decryption.

## Sources

- N. Borisov, I. Goldberg, D. Wagner, "Intercepting Mobile Communications: The Insecurity of 802.11", MobiCom 2001.
- M. Bellare, C. Namprempre, "Authenticated Encryption: Relations among Notions and Analysis of the Generic Composition Paradigm", ASIACRYPT 2000.
- NIST SP 800-38D, *Galois/Counter Mode (GCM) and GMAC*, 2007.
- Microsoft Learn, "SYSLIB0053: AesGcm should indicate the required tag size".
- pyca/cryptography documentation, `AESGCM` and Fernet.
