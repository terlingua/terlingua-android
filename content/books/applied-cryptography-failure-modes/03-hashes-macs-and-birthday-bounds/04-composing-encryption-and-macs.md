---
title: "Composing Encryption and MACs"
questions:
  - id: "generically-secure-order"
    type: "single"
    prompt: "A team combines AES-CBC (random IV) with HMAC-SHA256 under independent keys. Which composition is secure for any secure cipher and MAC of these kinds?"
    explanation: |-
      Bellare and Namprempre (2000) showed that Encrypt-then-MAC, with a strongly unforgeable MAC over the full ciphertext, yields authenticated encryption from any chosen-plaintext-secure cipher: ciphertexts cannot be forged, and chosen-ciphertext attacks fail because altered input is rejected before decryption.

      "MAC-then-encrypt" forces the receiver to decrypt and unpad before it can check the tag. That ordering created padding oracles and the Lucky Thirteen timing attack in TLS. It can be made secure only with specific ciphers and very careful constant-time implementations.

      "Encrypt-and-MAC" sends a MAC of the plaintext in clear. A deterministic MAC reveals when two plaintexts are equal, and MACs in general are not designed to keep their input confidential.

      "Any order" is the misconception the result refutes: the composition, not just the parts, determines security.
    options:
      - text: "MAC-then-encrypt: tag the plaintext, then encrypt plaintext and tag"
      - text: "Encrypt-then-MAC, verifying the tag before decrypting"
        correct: true
      - text: "Encrypt-and-MAC: encrypt the plaintext and tag the plaintext"
      - text: "Any order, as long as both the cipher and the MAC are secure"
  - id: "what-the-mac-covers"
    type: "multiple"
    prompt: "In an Encrypt-then-MAC design with AES-CBC and HMAC-SHA256, what must the MAC input include? Select all that apply."
    explanation: |-
      The MAC must cover every input that affects how the receiver interprets the message. The IV changes P1 (an unauthenticated IV lets an attacker flip bits of the first block), the ciphertext obviously, and any associated data the receiver acts on: protocol version, algorithm identifier, key id, record type, sender or recipient. If a header is not authenticated, an attacker can swap it to make the receiver use the wrong key, algorithm or context. Each field must also be framed unambiguously, for example with length prefixes.

      "Only the plaintext" describes MAC-then-encrypt or Encrypt-and-MAC, not Encrypt-then-MAC, and leaves the IV and ciphertext unauthenticated before decryption.

      "The encryption key" should never be MAC input; keys are inputs to algorithms, not data. Use separate keys for encryption and MAC instead.
    options:
      - text: "The ciphertext"
        correct: true
      - text: "Header fields the receiver relies on, such as version and key id"
        correct: true
      - text: "Only the plaintext, since that is what needs protecting"
      - text: "The encryption key, so the tag proves which key was used"
      - text: "The IV"
        correct: true
  - id: "verify-after-unpad"
    type: "single"
    prompt: "What is wrong with this receiver?\n\n```python\nplaintext = unpad(cbc_decrypt(enc_key, iv, ciphertext))\nif not hmac.compare_digest(hmac_sha256(mac_key, plaintext), tag):\n    raise ValueError(\"bad message\")\n```"
    explanation: |-
      This is MAC-then-encrypt on the receiving side. `unpad` executes on whatever the attacker sent and fails (with an exception or measurably different timing) when the padding is invalid, before the MAC is ever consulted. Those two failure modes are distinguishable, so the receiver is a padding oracle, and the MAC does not prevent the attack. Even making both errors identical leaves timing differences, as Lucky Thirteen showed.

      "`compare_digest` leaks timing" is backwards; it is the constant-time function and `==` is the leaky one.

      "Keys must be the same" is false and dangerous; encryption and MAC keys should be independent.

      "The MAC is checked before the plaintext is returned" is true but irrelevant: the leak happens during unpadding, not when plaintext is returned.

      Fix: compute the MAC over IV and ciphertext, verify it in constant time first, and only then decrypt and unpad; or use an AEAD.
    options:
      - text: "`compare_digest` leaks timing; it should be replaced with `==`"
      - text: "The MAC key and encryption key must be the same key for this to work"
      - text: "Nothing; the MAC is checked before the plaintext is returned"
      - text: "It unpads unauthenticated data, so padding errors form an oracle"
        correct: true
  - id: "encrypt-and-mac-equality"
    type: "single"
    prompt: "A protocol sends `AES-CTR(k1, nonce, m)` together with `HMAC-SHA256(k2, m)` (Encrypt-and-MAC). Unique nonces are used. What does a passive observer learn?"
    explanation: |-
      HMAC is deterministic: the same key and message always give the same tag. The ciphertexts differ (unique nonces), but the tags of equal plaintexts are identical, so an observer sees which messages repeat: the same command, the same keystroke, the same answer. A MAC is also not designed to hide its input at all; equality is just the guaranteed leak.

      "Unique nonces randomize every part" is true only for the encryption; the tag does not use the nonce.

      "HMAC can be inverted" is false; it is a pseudorandom function.

      "The MAC key leaks" is false; tags on known inputs do not reveal the key.

      SSH's original design used Encrypt-and-MAC with a sequence number inside the MAC input, which avoids the equality leak in that protocol, but the generic composition is not safe.
    options:
      - text: "When two messages have equal plaintexts, since their tags match"
        correct: true
      - text: "Nothing, because unique nonces randomize every part of the output"
      - text: "The plaintext, because HMAC can be inverted given enough tags"
      - text: "The MAC key, because the tag is computed over the plaintext"
  - id: "etm-stored-size"
    type: "single"
    prompt: "An Encrypt-then-MAC format stores IV ‖ ciphertext ‖ tag, using AES-CBC with PKCS#7 padding, a 16-byte IV and a full 32-byte HMAC-SHA256 tag. How many bytes does a 100-byte plaintext occupy?"
    explanation: |-
      Add the three parts:

      - Padding: 100 mod 16 = 4, so PKCS#7 adds 12 bytes, giving 112 bytes of ciphertext.
      - IV: 16 bytes.
      - Tag: 32 bytes.
      - Total: 16 + 112 + 32 = 160 bytes.

      "148 bytes" forgets padding (16 + 100 + 32).

      "144 bytes" forgets the IV (112 + 32).

      "176 bytes" pads to 128 as if every message gained an extra full block (16 + 128 + 32); a full padding block is added only when the length is already a multiple of 16.
    options:
      - text: "148 bytes"
      - text: "160 bytes"
        correct: true
      - text: "144 bytes"
      - text: "176 bytes"
  - id: "ambiguous-mac-input"
    type: "single"
    prompt: "A MAC is computed over `header + body` by plain concatenation. Which two (header, body) pairs then receive the same tag?"
    explanation: |-
      Plain concatenation loses the boundary: `ab` + `c` and `a` + `bc` are both the bytes `abc`, so the MAC input is identical and so is the tag. An attacker can move bytes between fields, for example shifting part of a header into the body, without breaking the MAC.

      "(`ab`, `c`) and (`ba`, `c`)" gives `abc` and `bac`, different inputs.

      "(`ab`, `c`) and (`c`, `ab`)" gives `abc` and `cab`, different inputs.

      "HMAC is collision-resistant" is true but beside the point: the *inputs* are equal, so no collision is needed.

      Fix: encode the MAC input unambiguously, for example by prefixing each field with its length (as the worked example does) or by using an AEAD's associated-data parameter, which handles the framing.
    options:
      - text: "(`ab`, `c`) and (`ba`, `c`)"
      - text: "(`ab`, `c`) and (`c`, `ab`)"
      - text: "(`ab`, `c`) and (`a`, `bc`)"
        correct: true
      - text: "No two different pairs, since HMAC is collision-resistant"
---
## Learning objectives

- Compare Encrypt-then-MAC, MAC-then-encrypt and Encrypt-and-MAC.
- Decide what a MAC must cover and how to frame it unambiguously.
- Explain why verification must happen before decryption.
- Compute the size overhead of an Encrypt-then-MAC format.

## The invariant

Confidentiality and integrity come from different primitives, and combining them is where many protocols failed. There are three generic compositions:

| Composition | Sender computes | Receiver | Generic security |
|---|---|---|---|
| Encrypt-then-MAC (EtM) | C = Enc(k1, m); T = MAC(k2, IV ‖ C ‖ AD) | verify T, then decrypt | secure (Bellare–Namprempre) |
| MAC-then-encrypt (MtE) | T = MAC(k2, m); C = Enc(k1, m ‖ T) | decrypt, unpad, then verify | not generically secure; TLS CBC padding oracles, Lucky Thirteen |
| Encrypt-and-MAC (E&M) | C = Enc(k1, m); T = MAC(k2, m) | decrypt, then verify | not generically secure; equal plaintexts give equal tags |

The principle behind EtM is simple: **never process unauthenticated ciphertext**. The receiver computes the MAC over exactly what arrived, compares in constant time, and rejects before any decryption or unpadding. No oracle about decryption can exist because decryption never runs on forged input.

Details that make or break EtM:

- **Coverage.** The MAC covers the IV or nonce, the ciphertext, and every piece of associated data the receiver uses: version, algorithm, key id, record type. Anything outside the MAC can be changed.
- **Framing.** Fields are encoded unambiguously, typically with length prefixes. Plain concatenation lets bytes slide between fields.
- **Key separation.** Encryption and MAC use independent keys (derived from one master key with HKDF and distinct labels, chapter 5). Reusing one key across different primitives voids their security proofs.
- **Full tags, checked first.** Truncating tags shrinks forgery resistance; checking after decryption reintroduces oracles.

**AEAD** (authenticated encryption with associated data) packages all of this into one primitive: `Seal(key, nonce, plaintext, associated_data) → ciphertext ‖ tag` and `Open(...)`, which returns plaintext only if the tag verifies. AES-GCM and ChaCha20-Poly1305 are AEADs; the next section covers their own failure mode. Prefer them to hand-built EtM unless a format requires otherwise.

## Worked example

A correct Encrypt-then-MAC with AES-256-CBC and HMAC-SHA256, independent keys and length-prefixed framing:

```python
import hashlib, hmac, os, struct
from cryptography.hazmat.primitives import padding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

enc_key, mac_key = os.urandom(32), os.urandom(32)     # independent keys

def frame(*parts: bytes) -> bytes:                    # unambiguous: length-prefix each part
    return b"".join(struct.pack(">Q", len(p)) + p for p in parts)

def seal(plaintext: bytes, header: bytes) -> bytes:
    iv = os.urandom(16)
    padder = padding.PKCS7(128).padder()
    padded = padder.update(plaintext) + padder.finalize()
    e = Cipher(algorithms.AES(enc_key), modes.CBC(iv)).encryptor()
    ct = e.update(padded) + e.finalize()
    tag = hmac.new(mac_key, frame(header, iv, ct), hashlib.sha256).digest()
    return iv + ct + tag

def open_(blob: bytes, header: bytes) -> bytes:
    iv, ct, tag = blob[:16], blob[16:-32], blob[-32:]
    expected = hmac.new(mac_key, frame(header, iv, ct), hashlib.sha256).digest()
    if not hmac.compare_digest(expected, tag):        # verify BEFORE decrypting
        raise ValueError("invalid message")
    d = Cipher(algorithms.AES(enc_key), modes.CBC(iv)).decryptor()
    unpadder = padding.PKCS7(128).unpadder()
    return unpadder.update(d.update(ct) + d.finalize()) + unpadder.finalize()

blob = seal(b"x" * 100, b"v1|invoice")
print(len(blob))
print(open_(blob, b"v1|invoice")[:10])

try:
    open_(bytes([blob[0] ^ 1]) + blob[1:], b"v1|invoice")
except ValueError as e:
    print("flipped IV ->", e)

try:
    open_(blob, b"v1|refund")
except ValueError as e:
    print("other header ->", e)
```

Output:

```bash
160
b'xxxxxxxxxx'
flipped IV -> invalid message
other header -> invalid message
```

The 100-byte message costs 16 (IV) + 112 (padded ciphertext) + 32 (tag) = 160 bytes. Both a one-bit IV change and a swapped header are rejected before any decryption happens, and both produce the same error.

## Where this shows up today

As of November 2026, TLS 1.3 (RFC 9846) and QUIC use only AEAD record protection, while TLS 1.2 retains the Encrypt-then-MAC extension (RFC 7366) as the fix for its CBC suites. Fernet in pyca/cryptography is a widely used packaged EtM format (AES-128-CBC plus HMAC-SHA256).

## Pitfalls checklist

- Decrypting or unpadding before verifying the tag.
- Leaving the IV, nonce, version or key id outside the MAC.
- Concatenating fields without lengths or separators that cannot appear in the data.
- Using one key for both encryption and MAC.
- Truncating the tag to save space without computing the forgery probability.

## Key takeaways

- Encrypt-then-MAC is the generically secure composition; verify before decrypting.
- MAC everything the receiver relies on, framed unambiguously.
- MAC-then-encrypt invites padding and timing oracles; Encrypt-and-MAC leaks equality.
- Use instead: an AEAD (AES-GCM, ChaCha20-Poly1305) with associated data, or a vetted EtM format.

## Sources

- M. Bellare, C. Namprempre, "Authenticated Encryption: Relations among Notions and Analysis of the Generic Composition Paradigm", ASIACRYPT 2000.
- H. Krawczyk, "The Order of Encryption and Authentication for Protecting Communications (or: How Secure Is SSL?)", CRYPTO 2001.
- N. AlFardan, K. Paterson, "Lucky Thirteen: Breaking the TLS and DTLS Record Protocols", IEEE S&P 2013.
- RFC 7366, *Encrypt-then-MAC for TLS and DTLS*; RFC 5116, *An Interface and Algorithms for Authenticated Encryption*.
- pyca/cryptography documentation, Fernet specification.
