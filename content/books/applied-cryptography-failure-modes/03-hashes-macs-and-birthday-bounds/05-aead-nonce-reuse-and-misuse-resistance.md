---
title: "AEAD Nonce Reuse and Misuse Resistance"
questions:
  - id: "gcm-stored-size"
    type: "single"
    prompt: "A file format stores AES-GCM output as nonce ‖ ciphertext ‖ tag, with a 12-byte nonce and a 16-byte tag. How many bytes does a 1,000-byte plaintext occupy?"
    explanation: |-
      GCM encrypts in counter mode, so the ciphertext has exactly the plaintext's length: no padding. The total is 12 (nonce) + 1,000 (ciphertext) + 16 (tag) = 1,028 bytes.

      "1,016 bytes" omits the nonce, which must be stored or transmitted so the receiver can decrypt; it is not secret.

      "1,036 bytes" pads the plaintext to 1,008 as if GCM used PKCS#7 like CBC (12 + 1,008 + 16).

      "1,044 bytes" assumes a 32-byte tag, which is HMAC-SHA256's size; GCM's full tag is 16 bytes.
    options:
      - text: "1,016 bytes"
      - text: "1,036 bytes"
      - text: "1,028 bytes"
        correct: true
      - text: "1,044 bytes"
  - id: "gcm-reuse-consequences"
    type: "multiple"
    prompt: "Two different messages are encrypted with AES-GCM under the same key and the same nonce, and an attacker sees both ciphertexts and tags. What can follow? Select all that apply."
    explanation: |-
      GCM is CTR-mode encryption plus a GHASH authenticator. The tag is T = GHASH_H(A, C) ⊕ E_K(J0), where H = E_K(0^128) and J0 is derived from the nonce. With a repeated nonce:

      - The CTR keystream repeats, so C1 ⊕ C2 = P1 ⊕ P2 over their common length.
      - E_K(J0) repeats, so T1 ⊕ T2 = GHASH_H(A1, C1) ⊕ GHASH_H(A2, C2). GHASH is a polynomial in H over GF(2^128), so this is a polynomial equation with known coefficients whose roots include H (Joux's "forbidden attack"). With H and one known tag, the attacker can compute valid tags for new ciphertexts under that nonce, and anyone who reuses nonces further hands over more.

      "The AES key K can be recovered" is false; AES resists that. H is a derived value, not the key.

      "Nothing if lengths differ" is false: the common prefix is exposed and the GHASH equation still forms.

      "Decrypt messages under every other nonce" overstates it: other nonces have different keystreams. But H is shared by all nonces under the key, so forgery opportunities spread.
    options:
      - text: "The XOR of the two plaintexts, as with any CTR keystream reuse"
        correct: true
      - text: "The GHASH key H, which lets the attacker forge tags"
        correct: true
      - text: "The AES key K can be recovered from the two tags"
      - text: "Nothing, as long as the two messages differ in length"
      - text: "The attacker can decrypt messages sent under every other nonce"
  - id: "gcm-max-plaintext"
    type: "single"
    prompt: "With a 96-bit nonce, AES-GCM counts blocks in a 32-bit counter field, and two counter values per message are not available for plaintext (one masks the tag). What is the largest plaintext one GCM message can carry?"
    explanation: |-
      Each counter value produces one 16-byte keystream block. A 32-bit counter has 2^32 values; the initial value J0 is used to mask the tag and the encryption starts at J0 + 1, leaving 2^32 − 2 blocks: (2^32 − 2) × 16 = 68,719,476,704 bytes, 32 bytes short of 64 GiB. NIST SP 800-38D states the same limit as 2^39 − 256 bits.

      "2^32 bytes" forgets that each counter value yields 16 bytes, not one.

      "2^96 × 16 bytes" counts the nonce bits as counter bits; the nonce is fixed for the whole message.

      "2^64 × 16 bytes" assumes a 64-bit block counter, which GCM with a 96-bit nonce does not have.

      Exceeding the limit would wrap the counter into J0 and reuse keystream; libraries refuse such inputs, so streaming formats split data into chunks with distinct nonces.
    options:
      - text: "(2^32 − 2) × 16 bytes, just under 64 GiB"
        correct: true
      - text: "2^32 bytes, exactly 4 GiB"
      - text: "2^96 × 16 bytes, unlimited in practice"
      - text: "2^64 × 16 bytes, set by a 64-bit counter"
  - id: "associated-data-binding"
    type: "single"
    prompt: "Each user's SSN is encrypted with AES-GCM (unique random nonces) and stored in that user's row. An attacker with write access to the database copies another user's ciphertext into their own row and reads it back through the app. Which change stops this?"
    explanation: |-
      The copied ciphertext is genuine: it was produced under the right key with a valid tag, so it decrypts successfully wherever it is placed. Associated data binds the ciphertext to its context without encrypting that context. If encryption uses AD = "user:1234" and decryption in another row uses AD = "user:5678", the tag check fails. Good AD candidates: table and column name, row id, tenant id, schema version.

      "Fresh random nonces" are already in use and prevent keystream reuse, not relocation.

      "Full 16-byte tags" stop forgery, but this attack forges nothing.

      "AES-256-GCM" changes the key size, not the binding.
    options:
      - text: "Generate a fresh random nonce for each row, as already done"
      - text: "Bind the row's user id as associated data"
        correct: true
      - text: "Use the full 16-byte tag instead of a truncated one"
      - text: "Switch from AES-128-GCM to AES-256-GCM"
  - id: "truncated-gcm-tags"
    type: "single"
    prompt: "To save bandwidth, a device protocol truncates AES-GCM tags to 32 bits. The receiver accepts an unlimited number of messages per key. What is wrong?"
    explanation: |-
      A t-bit tag can be guessed with probability 2^-t per attempt. At t = 32, about 2^32 ≈ 4.3 × 10^9 forged messages yield one acceptance on average; spread over many devices or a long period that is feasible, and an accepted forgery can be a command. GCM is worse than a generic MAC here: Ferguson showed that each successful short-tag forgery reveals information about H, making later forgeries cheaper. NIST decided in 2024 to remove tags shorter than 96 bits in its SP 800-38D revision.

      "Only performance" is the misconception; tag length is the forgery bound.

      "Random nonces" govern keystream uniqueness, not tag guessing.

      "Reveals 4 bytes of the key" is false; tags do not leak key bytes.

      Fix: use 16-byte tags; if bandwidth is critical, limit forgery attempts per key and rekey often.
    options:
      - text: "Nothing; tag length only affects performance, not security"
      - text: "Short tags are fine because the nonces are random"
      - text: "One forgery in about 2^32 tries is accepted"
        correct: true
      - text: "A 4-byte tag reveals 4 bytes of the key with each message"
  - id: "siv-under-reuse"
    type: "single"
    prompt: "AES-GCM-SIV (RFC 8452) is called nonce-misuse-resistant. What does an attacker learn if the same nonce is reused for several messages under one key?"
    explanation: |-
      SIV ("synthetic IV") constructions compute the tag first, from the key, nonce, associated data and plaintext, and then use that tag as the IV for CTR encryption. Two different messages under the same nonce therefore get different IVs and unrelated keystreams. The only leak is determinism: encrypting exactly the same (nonce, AD, plaintext) twice gives the same ciphertext, so repeats are visible. Authenticity is unaffected.

      "The same as with GCM" is what SIV is designed to prevent; the worked example shows no XOR leak.

      "SIV ignores the nonce" is false; with distinct nonces even identical messages encrypt differently, so the nonce still matters.

      "Plaintext XORs" would require a shared keystream, which distinct synthetic IVs prevent.

      The trade-off: SIV makes two passes over the data (it cannot stream encryption), and it is a safety net for mistakes, not a license to reuse nonces.
    options:
      - text: "The same as with GCM: plaintext XORs and the authentication key"
      - text: "Nothing at all, because SIV ignores the nonce entirely"
      - text: "The plaintext XORs, while authenticity is still fully kept"
      - text: "Only whether an identical message and AD were repeated"
        correct: true
---
## Learning objectives

- Describe AES-GCM and ChaCha20-Poly1305 as CTR encryption plus a one-time polynomial MAC.
- Explain why a repeated nonce breaks both confidentiality and authenticity.
- Use associated data to bind ciphertexts to their context.
- Know what nonce-misuse-resistant modes (AES-GCM-SIV) do and do not guarantee.

## The invariant

An AEAD takes a key, a nonce, plaintext and associated data, and returns ciphertext plus a tag. Its contract has one condition: **the nonce must be unique per key**. In return it guarantees confidentiality and integrity of the plaintext and integrity of the associated data.

**AES-GCM** (NIST SP 800-38D) encrypts with AES in counter mode starting from the nonce, and authenticates with GHASH, a polynomial evaluated at the point H = E_K(0^128) over GF(2^128). The tag is GHASH_H(A, C) masked with E_K(J0), a one-time pad derived from the nonce. **ChaCha20-Poly1305** (RFC 8439) is similar: ChaCha20 keystream for encryption, and a Poly1305 key derived from the first keystream block for each nonce.

Both MACs are *one-time* MACs: secure only if each mask or key is used once. A repeated nonce reuses both the keystream and the mask:

- **Confidentiality fails**: C1 ⊕ C2 = P1 ⊕ P2 (chapter 2).
- **Authenticity fails**: two tags under the same mask give an equation in H. Solving it recovers H (or, for Poly1305, the one-time key), after which the attacker can compute tags for chosen ciphertexts. For GCM, H is shared by every nonce under the key.

Further rules that follow from the construction:

- **Length.** A 96-bit-nonce GCM message is at most (2^32 − 2) blocks, just under 64 GiB.
- **Tags.** Use the full 16 bytes. Short tags allow guessing, and GCM leaks information about H with each successful short-tag forgery.
- **Associated data.** Bind context (user, row, file, protocol version) as AD so that valid ciphertexts cannot be moved to a place where they mean something else.

**Misuse resistance.** SIV constructions such as AES-GCM-SIV (RFC 8452) derive the encryption IV from a MAC over the whole input. Reusing a nonce then reveals only whether exactly the same message was encrypted again. They cost a second pass and are a safety margin, not a replacement for correct nonce management. When nonces cannot be managed reliably, use a counter, XChaCha20-Poly1305's 192-bit random nonces, or a fresh key per message.

## Worked example

Reuse one nonce with AES-GCM and with AES-GCM-SIV, and compare what leaks:

```python
import os
from cryptography.hazmat.primitives.ciphers.aead import AESGCM, AESGCMSIV

def xor(a: bytes, b: bytes) -> bytes:
    return bytes(x ^ y for x, y in zip(a, b))

p1, p2 = b"approve invoice 1001", b"reject  invoice 1002"
nonce = os.urandom(12)

gcm = AESGCM(AESGCM.generate_key(bit_length=256))
c1, c2 = gcm.encrypt(nonce, p1, b"user=7"), gcm.encrypt(nonce, p2, b"user=7")
print("GCM:", len(p1), "->", len(c1), "bytes")
print("GCM reuse leaks XOR:", xor(c1[:-16], c2[:-16]) == xor(p1, p2))

siv = AESGCMSIV(AESGCMSIV.generate_key(bit_length=256))
s1, s2, s3 = (siv.encrypt(nonce, p, b"user=7") for p in (p1, p2, p1))
print("SIV reuse leaks XOR:", xor(s1[:-16], s2[:-16]) == xor(p1, p2))
print("SIV same input, same output:", s1 == s3)
```

Output:

```bash
GCM: 20 -> 36 bytes
GCM reuse leaks XOR: True
SIV reuse leaks XOR: False
SIV same input, same output: True
```

The library returns ciphertext ‖ tag, so 20 bytes become 36; with the stored nonce the record is 48 bytes. The correct usage pattern in C# (one key, a fresh nonce per call, full tag, context as AD):

```csharp
using System.Security.Cryptography;
using System.Text;

byte[] key = RandomNumberGenerator.GetBytes(32);
using var aes = new AesGcm(key, tagSizeInBytes: 16);

byte[] plaintext = Encoding.UTF8.GetBytes("123-45-6789");
byte[] aad = Encoding.UTF8.GetBytes("users.ssn:row=1234");
byte[] nonce = RandomNumberGenerator.GetBytes(AesGcm.NonceByteSizes.MaxSize);
byte[] ciphertext = new byte[plaintext.Length];
byte[] tag = new byte[16];
aes.Encrypt(nonce, plaintext, ciphertext, tag, aad);
```

## Where this shows up today

As of November 2026, NIST's planned SP 800-38D revision (decided March 2024) will remove GCM tags shorter than 96 bits, and .NET's `AesGcm` already accepts only 12- to 16-byte tags. AES-GCM-SIV is available in pyca/cryptography as `AESGCMSIV` and in BoringSSL; it is not yet a NIST-approved mode.

## Pitfalls checklist

- Counters reset by restarts, snapshots or failover while the key persists.
- Many servers drawing random 96-bit nonces under one key without bounding total messages.
- Truncating tags, or accepting tags shorter than expected.
- Omitting context as associated data, so valid ciphertexts can be moved.
- Streaming decrypted GCM output before the tag has been verified.

## Key takeaways

- An AEAD's guarantees depend on a unique nonce per key; reuse breaks both confidentiality and authenticity.
- GCM nonce reuse exposes plaintext XORs and the GHASH key H, enabling forgeries.
- Use full 16-byte tags and bind context through associated data.
- Use instead, when nonce management is uncertain: counters, XChaCha20-Poly1305, per-message keys, or AES-GCM-SIV as a safety net.

## Sources

- NIST SP 800-38D, *Galois/Counter Mode (GCM) and GMAC*, 2007; NIST, "NIST to Revise Special Publication 800-38D", March 5, 2024.
- A. Joux, "Authentication Failures in NIST version of GCM", comments to NIST, 2006; N. Ferguson, "Authentication Weaknesses in GCM", 2005.
- H. Böck, A. Zauner, S. Devlin, J. Somorovsky, P. Jovanovic, "Nonce-Disrespecting Adversaries: Practical Forgery Attacks on GCM in TLS", USENIX WOOT 2016.
- RFC 8439, *ChaCha20 and Poly1305 for IETF Protocols*; RFC 8452, *AES-GCM-SIV: Nonce Misuse-Resistant Authenticated Encryption*; RFC 5116.
- Microsoft Learn, `AesGcm` class and SYSLIB0053.
