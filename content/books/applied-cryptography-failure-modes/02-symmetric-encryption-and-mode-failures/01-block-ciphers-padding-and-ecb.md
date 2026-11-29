---
title: "Block Ciphers, Padding and ECB"
questions:
  - id: "pkcs7-padding-bytes"
    type: "single"
    prompt: "AES uses 16-byte blocks. What does PKCS#7 padding append to a 13-byte plaintext, and to a 16-byte plaintext?"
    explanation: |-
      PKCS#7 appends n bytes, each with value n, where n = 16 − (length mod 16), and n is always between 1 and 16.

      - 13 bytes: n = 16 − 13 = 3, so append `03 03 03`.
      - 16 bytes: 16 mod 16 = 0, so n = 16: a whole extra block of sixteen `0x10` bytes.

      The extra block is required, not wasteful: the receiver strips padding by reading the last byte, so every padded message must end in a valid pad. Otherwise a message that happens to end in `01` would lose its last byte.

      "Nothing for 16 bytes" breaks unpadding for messages whose last byte looks like padding.

      "`00 00 03`" is ANSI X9.23 padding (zeros then a count), a different scheme.

      "`0d 0d 0d`" writes the original length (13 = `0x0d`) instead of the pad length; "sixteen `00` bytes" would be unremovable.
    options:
      - text: "`03 03 03` for 13 bytes; nothing for 16 bytes"
      - text: "`00 00 03` for 13 bytes; nothing for 16 bytes"
      - text: "`03 03 03` for 13 bytes; sixteen `10` bytes for 16 bytes"
        correct: true
      - text: "`0d 0d 0d` for 13 bytes; sixteen `00` bytes for 16 bytes"
  - id: "ecb-repeated-blocks"
    type: "single"
    prompt: "A 64-byte plaintext consists of the blocks `YELLOW SUBMARINE`, `attack at dawn!!`, `YELLOW SUBMARINE` and `attack at dusk!!`. It is encrypted with AES in ECB mode under one key, giving C1 to C4. Which ciphertext blocks are equal?"
    explanation: |-
      ECB applies the block cipher to each block independently: Ci = AES_K(Pi). AES is a deterministic permutation, so equal plaintext blocks give equal ciphertext blocks and different blocks give different ciphertexts.

      - P1 = P3 = `YELLOW SUBMARINE`, so C1 = C3.
      - P2 and P4 differ in three bytes (`dawn` versus `dusk`), so C2 ≠ C4.

      "C2 equals C4" in either form misreads a block cipher: a one-byte difference changes the entire output block (the avalanche effect); there is no partial equality.

      "No pair is equal" assumes encryption hides equality. ECB's output for each block looks random, but the same input always gives the same output, which is exactly the leak.
    options:
      - text: "C1 equals C3, and C2 equals C4"
      - text: "No pair is equal, because AES output looks random"
      - text: "C2 equals C4, because the blocks share 13 bytes"
      - text: "C1 equals C3, and no other pair is equal"
        correct: true
  - id: "ecb-cookie-cut-and-paste"
    type: "single"
    prompt: "A site stores `email=<input>&role=user` in a cookie encrypted with AES-ECB. An attacker registers emails chosen so that one block encrypts `admin` plus valid padding and another layout ends a block right after `role=`. Splicing blocks from the two cookies yields `...&role=admin`. What design flaw makes this work?"
    explanation: |-
      In ECB each ciphertext block decrypts on its own, with no dependency on its neighbours or position. The site acts as an encryption oracle: it encrypts attacker-chosen text in a known layout. The attacker aligns the text so that useful plaintext blocks appear, then rearranges ciphertext blocks. Every spliced block decrypts correctly because nothing binds blocks together or authenticates the whole.

      "AES-256 would prevent the splice" changes the key size; blocks are still independent and still 16 bytes.

      "Must have recovered the key" is the misconception that forging requires the key. Encryption alone gives no integrity; rearranging is enough.

      "Leaks only the length" understates ECB: it leaks equality of blocks and allows rearrangement without any oracle beyond registration.

      Fix: authenticated encryption (AES-GCM, ChaCha20-Poly1305), or better still a random session identifier stored server-side, so the cookie carries no role at all.
    options:
      - text: "ECB encrypts blocks independently, so they can be rearranged"
        correct: true
      - text: "AES-128 is too weak for cookies; AES-256 would prevent the splice"
      - text: "The attacker must have recovered the key to produce `admin` blocks"
      - text: "ECB leaks only the length, so the attack must use a padding oracle"
  - id: "aes256-block-size"
    type: "single"
    prompt: "To stop ECB pattern leakage, a team switches from AES-128 to AES-256 and keeps ECB mode. What changes?"
    explanation: |-
      AES always has a 128-bit block; the "128/192/256" refers only to the key length (and the number of rounds: 10, 12 or 14). A longer key makes brute force harder but does not touch the leak, which comes from the mode: ECB encrypts identical blocks identically under any key.

      "Blocks grow to 256 bits" confuses key size with block size; Rijndael allowed larger blocks, but AES standardizes only 128.

      "Randomizes each block internally" is false: every block cipher is a deterministic permutation for a fixed key.

      "The extra rounds mix blocks together" confuses rounds (which act inside one block) with chaining across blocks, which only a mode provides.

      Fix the mode, not the key: use an AEAD mode such as AES-GCM with a unique nonce.
    options:
      - text: "Blocks grow to 256 bits, so repeated blocks become half as common"
      - text: "Only the key size; blocks are still 128 bits, so patterns remain"
        correct: true
      - text: "AES-256 randomizes each block internally, so patterns disappear"
      - text: "The extra rounds mix blocks together, so patterns disappear"
  - id: "deterministic-encryption-leaks"
    type: "multiple"
    prompt: "A database encrypts each email address with AES-ECB under one key. What can a passive observer of the ciphertext column learn? Select all that apply."
    explanation: |-
      Deterministic encryption maps equal inputs to equal outputs, so equality leaks at every granularity the scheme preserves. ECB preserves equality per 16-byte block and per whole value, so an observer sees which rows are equal, which aligned blocks repeat (for example a common `@example.com` tail that falls into the same block position), and the padded length.

      "The AES key" does not leak from repetitions; AES resists known- and chosen-plaintext key recovery. The problem is what leaks *without* the key.

      "The plaintext of any block" is wrong: inverting AES requires the key. But equality plus outside knowledge (for example, one known address) often reveals a lot.

      If equality search is a requirement, use a keyed hash (HMAC) column for lookup next to randomized encryption, and accept that equality is then deliberately revealed for that column only.
    options:
      - text: "Which rows contain the same email address"
        correct: true
      - text: "Which 16-byte blocks repeat across rows, such as a shared domain"
        correct: true
      - text: "The approximate length of each address, to the nearest block"
        correct: true
      - text: "The AES key, after observing enough repeated blocks"
      - text: "The plaintext of any block, by inverting AES without needing the key"
  - id: "block-cipher-not-scheme"
    type: "single"
    prompt: "Why is a block cipher such as AES not, on its own, an encryption scheme for application messages?"
    explanation: |-
      A block cipher is a family of permutations: for each key, AES maps every 128-bit input to a distinct 128-bit output, and the inverse permutation decrypts. That is a building block (a pseudorandom permutation), not a scheme. A scheme must handle messages of any length, must not reveal when two messages are equal (so it needs a nonce or IV), and in practice must detect tampering. Modes of operation, and AEAD modes in particular, provide those properties.

      "Output is not uniformly random" is false for a secure block cipher; its outputs are indistinguishable from a random permutation's.

      "Can only encrypt text" is false; block ciphers operate on bytes. Encoding is irrelevant to security.

      "Not invertible" is backwards; a block cipher must be invertible to decrypt.
    options:
      - text: "Its output is not uniformly random, so it needs a hash afterwards"
      - text: "It can only encrypt text, so binary data must first be base64-encoded into text"
      - text: "It is not invertible, so a mode is needed for decryption"
      - text: "It permutes one 16-byte block; a mode must handle length and randomization"
        correct: true
---
## Learning objectives

- Describe a block cipher as a keyed permutation on fixed-size blocks.
- Apply and remove PKCS#7 padding correctly.
- Predict which ECB ciphertext blocks repeat and why that leaks.
- Explain why a bigger key does not fix a weak mode.

## The invariant

A **block cipher** is a keyed permutation: for a fixed key, AES maps each 128-bit input block to a unique 128-bit output block, and decryption applies the inverse permutation. Its security goal is to be indistinguishable from a random permutation to anyone without the key. "AES-128/192/256" names the key length; the block is always 128 bits.

A permutation of one block is not an encryption scheme. A **mode of operation** turns it into one, and the choice of mode decides what leaks.

**ECB** (electronic codebook) encrypts each block independently: Ci = E_K(Pi). It is deterministic at block granularity, so:

- equal plaintext blocks give equal ciphertext blocks, within a message and across messages under the same key;
- blocks can be removed, duplicated, reordered or spliced between ciphertexts, and each still decrypts;
- structure survives: the classic illustration is a bitmap of a penguin encrypted with ECB, whose outline is still visible.

No key length fixes this, because the leak is in the mode. A secure scheme must be **randomized** (or stateful): encrypting the same message twice must give different ciphertexts. That is achieved with an IV or nonce (chapter 2's next sections) and, in AEAD modes, combined with authentication.

**Padding.** Modes that process whole blocks (ECB, CBC) need the plaintext to fill the last block. PKCS#7 appends n copies of the byte n, with n from 1 to 16, so 13 bytes get `03 03 03` and an exact multiple of 16 gets a full block of `10` bytes. Unpadding reads the last byte and checks the run. That check is where padding-oracle attacks begin (next section). Stream-like modes (CTR, GCM) need no padding at all.

## Worked example

Encrypt four blocks with ECB and with CBC under the same random key, and compare blocks:

```python
import os
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

key = os.urandom(16)
plaintext = b"YELLOW SUBMARINE" b"attack at dawn!!" b"YELLOW SUBMARINE" b"attack at dusk!!"

def blocks(data: bytes) -> list[bytes]:
    return [data[i:i + 16] for i in range(0, len(data), 16)]

ecb = Cipher(algorithms.AES(key), modes.ECB()).encryptor()
c = blocks(ecb.update(plaintext) + ecb.finalize())
print("ECB C1 == C3:", c[0] == c[2], " C2 == C4:", c[1] == c[3])

cbc = Cipher(algorithms.AES(key), modes.CBC(os.urandom(16))).encryptor()
d = blocks(cbc.update(plaintext) + cbc.finalize())
print("CBC C1 == C3:", d[0] == d[2])
```

Output:

```bash
ECB C1 == C3: True  C2 == C4: False
CBC C1 == C3: False
```

The result is the same for every key: ECB reveals the repeated block, CBC with a random IV does not. (The CBC line could print `True` only with probability 2^-128.) Neither detects tampering; that comes later in the book.

## Where this shows up today

As of November 2026, Web Crypto offers AES only as AES-CBC, AES-CTR, AES-GCM and AES-KW, with no ECB; .NET exposes `Aes.EncryptEcb` (since .NET 6) for interoperability; and the Python `cryptography` package keeps raw modes under its `hazmat` ("hazardous materials") namespace. ECB still appears through defaults such as Java's `Cipher.getInstance("AES")`.

## Pitfalls checklist

- Calling a block cipher directly, or through a library default that silently selects ECB.
- Assuming AES-256 hides patterns that AES-128 leaks.
- Encrypting structured tokens or cookies with ECB and trusting their contents.
- Hand-writing unpadding code that throws distinguishable errors.
- Using deterministic encryption for searchable columns without accepting the equality leak.

## Key takeaways

- A block cipher is a deterministic permutation of one block; a mode makes it a scheme.
- ECB leaks equal blocks and lets ciphertext be cut and pasted.
- Key length affects brute force, not mode leakage.
- PKCS#7 always adds 1 to 16 bytes, including a full block for aligned input.
- Use instead: an AEAD mode (AES-GCM or ChaCha20-Poly1305) with a unique nonce per message.

## Sources

- NIST SP 800-38A, *Recommendation for Block Cipher Modes of Operation: Methods and Techniques*, 2001.
- NIST FIPS 197, *Advanced Encryption Standard (AES)*.
- RFC 5652, *Cryptographic Message Syntax*, section 6.3 (PKCS#7-style content-encryption padding).
- N. Ferguson, B. Schneier, T. Kohno, *Cryptography Engineering*, Wiley, 2010.
- W3C Web Cryptography API; .NET API documentation, `System.Security.Cryptography.Aes`; pyca/cryptography documentation.
