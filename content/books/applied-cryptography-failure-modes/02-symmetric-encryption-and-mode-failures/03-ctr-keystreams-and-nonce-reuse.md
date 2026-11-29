---
title: "CTR Keystreams and Nonce Reuse"
questions:
  - id: "two-time-pad-recovery"
    type: "single"
    prompt: "Two 4-byte messages were encrypted with AES-CTR under the same key and the same nonce. The ciphertexts are C1 = `1f 0a 5c 33` and C2 = `1c 00 56 29`. The attacker knows P1 is the ASCII text `meet`. What is P2?"
    explanation: |-
      CTR encrypts as C = P ⊕ KS, where the keystream KS depends only on the key and nonce. With both reused, the keystream cancels: P2 = C2 ⊕ KS = C2 ⊕ (C1 ⊕ P1).

      - `meet` = `6d 65 65 74`.
      - KS = C1 ⊕ P1 = `1f⊕6d 0a⊕65 5c⊕65 33⊕74` = `72 6f 39 47`.
      - P2 = C2 ⊕ KS = `1c⊕72 00⊕6f 56⊕39 29⊕47` = `6e 6f 6f 6e` = `noon`.

      "`meet`" assumes the plaintexts must be equal; only the keystreams are.

      "`qe3]`" is C2 ⊕ P1, which skips the step that recovers the keystream from C1.

      "Cannot be recovered without the key" is the misconception this section exists to correct: the key is never needed when the keystream repeats.
    options:
      - text: "`noon`"
        correct: true
      - text: "`meet`, because equal nonces give equal plaintexts"
      - text: "`qe3]`, from XORing C2 with P1"
      - text: "It cannot be recovered without the key"
  - id: "counter-block-overlap"
    type: "single"
    prompt: "A library treats the whole 16-byte counter block as one big-endian integer. Message 1 (100 blocks long) starts at counter block X; a bug makes message 2 (also 100 blocks) start at X + 1 under the same key. How many keystream blocks are reused?"
    explanation: |-
      Each message consumes consecutive counter values. Message 1 uses X, X + 1, ..., X + 99. Message 2 uses X + 1, ..., X + 100. The overlap is X + 1 through X + 99: 99 blocks. Block j + 1 of message 1 and block j of message 2 share a keystream block, so their XOR equals the XOR of the plaintext blocks, exactly as with a reused nonce.

      "None" looks only at the starting values. In CTR, uniqueness must hold for every counter block ever used under a key, not just for the first one.

      "1 block" counts only where message 2 begins.

      "100 blocks" assumes identical ranges; message 2's last block (X + 100) was never used by message 1.

      This is why designs split the counter block into a nonce part and a block-counter part (for example 96 + 32 bits) and never let one message's counter run into another nonce's range.
    options:
      - text: "None, because the two starting values differ"
      - text: "99 blocks"
        correct: true
      - text: "1 block"
      - text: "100 blocks"
  - id: "static-ctr-nonce"
    type: "single"
    prompt: "What is wrong with this record encryptor?\n\n```python\nfor record in records:\n    enc = Cipher(algorithms.AES(key), modes.CTR(b\"\\x00\" * 16)).encryptor()\n    store(enc.update(record) + enc.finalize())\n```"
    explanation: |-
      The keystream is E_K(counter block), and the counter starts at the same value for every record. All records are therefore encrypted with the same keystream prefix: a many-time pad. C_i ⊕ C_j = P_i ⊕ P_j for any pair, and knowing or guessing one record decrypts the same byte range of all others.

      "Only for records longer than one block" is backwards: even a single block reuses keystream when the nonce repeats.

      "Compute the key after 2^32 records" invents a key-recovery threshold; the key stays safe, but the plaintexts do not, from the second record on.

      "Nothing, since CTR needs no padding" confuses the absence of one attack (padding oracles) with security against another.

      Fix: a unique nonce per record under each key (a durable counter, or random nonces from a large enough space), and use an AEAD mode so tampering is also detected.
    options:
      - text: "CTR needs a random IV only for records longer than one block, so short ones are fine"
      - text: "A zero nonce lets an attacker compute the key after about 2^32 records"
      - text: "Every record reuses one keystream, so ciphertext pairs XOR to plaintext pairs"
        correct: true
      - text: "Nothing, since CTR needs no padding and so has no padding oracle"
  - id: "what-ciphertext-xor-reveals"
    type: "single"
    prompt: "An attacker has two AES-CTR ciphertexts encrypted under the same key and nonce. Which statement about C1 ⊕ C2 is true?"
    explanation: |-
      C1 ⊕ C2 = (P1 ⊕ KS) ⊕ (P2 ⊕ KS) = P1 ⊕ P2, because KS ⊕ KS = 0. Where the plaintexts are equal the XOR is zero; where they differ it is their bitwise difference. With natural-language or structured plaintexts, guessing a likely word in one message and XORing it in reveals the other at the same position ("crib dragging"), and the result usually untangles both messages.

      "Uniformly random" would hold for C1 alone; the XOR of two ciphertexts under the same keystream is not random at all.

      "Equals the keystream" confuses C1 ⊕ C2 with C1 ⊕ P1; the keystream appears only when one plaintext is known.

      "Reveals the key" is false: AES protects the key. The keystream of this nonce is exposed, not keystreams of other nonces.
    options:
      - text: "It is uniformly random and reveals nothing without the key"
      - text: "It equals the keystream, which decrypts every message under that key"
      - text: "It reveals the key once the messages are longer than one block"
      - text: "It equals P1 ⊕ P2 and is zero exactly where the plaintexts match"
        correct: true
  - id: "ctr-length-leak"
    type: "single"
    prompt: "AES-CTR ciphertext is exactly as long as its plaintext. What follows from that?"
    explanation: |-
      CTR (and the AEAD modes built on it, GCM and ChaCha20-Poly1305) encrypts byte for byte, so the ciphertext length equals the plaintext length (plus a fixed tag for AEAD). Encryption hides contents, not size. If sizes are revealing (a yes/no answer, a choice among known documents, a compressed secret), the application must pad to buckets or fixed lengths itself.

      "Weaker than CBC" misreads padding's role: CBC pads to fill blocks, which hides length only to the nearest 16 bytes and creates padding oracles.

      "Derive the key from lengths" has no mechanism behind it.

      "Lengths stay hidden" confuses hiding contents with hiding size; random keystream does not change how many bytes are sent.
    options:
      - text: "Plaintext lengths leak exactly; pad to fixed sizes if that matters"
        correct: true
      - text: "CTR is weaker than CBC because padding is part of CBC's security design"
      - text: "An attacker can derive the key from enough ciphertext lengths"
      - text: "Lengths stay hidden because the keystream bytes are random"
  - id: "safe-ctr-nonce-strategies"
    type: "multiple"
    prompt: "Which nonce strategies prevent keystream reuse for a long-lived key? Select all that apply."
    explanation: |-
      The requirement is that a (key, nonce) pair never encrypts two different messages, including across restarts, replicas and restores.

      - A durable counter is unique by construction, provided it survives crashes and is never restored from an old backup.
      - A per-message key makes every keystream distinct even with a constant nonce (this is what envelope encryption with one data key per object achieves).
      - A random 192-bit nonce has a negligible collision chance at any realistic message count (chapter 3 has the birthday arithmetic), which makes random nonces safe.

      "Unix time in seconds" repeats whenever two messages are encrypted within the same second, or by two servers at once, or after a clock step backwards.

      "The database ID" repeats after the table is recreated or the sequence is reset, while the key often stays the same.
    options:
      - text: "XChaCha20 with a random 192-bit nonce for every message"
        correct: true
      - text: "The current Unix time in seconds as the nonce"
      - text: "The record's database ID, which restarts when the table is recreated"
      - text: "A per-key message counter that is persisted durably and never rolls back"
        correct: true
      - text: "A fresh random key per message, so no key ever sees a nonce twice"
        correct: true
---
## Learning objectives

- Describe CTR mode and ChaCha20 as keystream generators XORed with the plaintext.
- Show with bytes why a reused nonce gives C1 ⊕ C2 = P1 ⊕ P2.
- Count reused keystream blocks when counter ranges overlap.
- Choose nonce strategies that stay unique across restarts and replicas.

## The invariant

**CTR mode** turns a block cipher into a stream cipher. It encrypts successive counter blocks to produce a keystream and XORs it into the plaintext:

- KS_i = E_K(nonce ‖ counter_i)
- C = P ⊕ KS, and decryption is the same operation: P = C ⊕ KS.

ChaCha20 (RFC 8439) works the same way with a different core: a 256-bit key, a 96-bit nonce and a 32-bit block counter produce 64-byte keystream blocks.

The keystream depends only on the key, nonce and counter, never on the plaintext. That gives CTR its strengths: no padding, random access, parallel encryption and decryption. It also gives its one absolute rule: **a (key, counter block) pair must never be used twice.** If it is:

C1 ⊕ C2 = (P1 ⊕ KS) ⊕ (P2 ⊕ KS) = P1 ⊕ P2.

The key is not revealed, but it no longer matters. The XOR of two plaintexts is zero wherever they match, and a known or guessed fragment of either message reveals the other at the same position. The historical name is the two-time pad; Soviet one-time-pad reuse exposed through the VENONA project and the WEP Wi-Fi protocol's 24-bit IVs both failed this way.

Uniqueness applies to every counter block, not just the first. If one message's counter range runs into another's under the same key, the overlapping blocks are reused even though the starting values differ. Standard layouts therefore reserve separate fields: a 96-bit nonce per message and a 32-bit block counter within it.

CTR also hides nothing about length: ciphertext and plaintext have the same size. And it gives no integrity at all, which the next section turns into an attack.

## Worked example

Two payment messages encrypted with AES-256-CTR under the same key and the same initial counter block:

```python
import os
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

key = os.urandom(32)
nonce = os.urandom(16)            # reused below: the bug

def ctr(data: bytes) -> bytes:
    e = Cipher(algorithms.AES(key), modes.CTR(nonce)).encryptor()
    return e.update(data) + e.finalize()

def xor(a: bytes, b: bytes) -> bytes:
    return bytes(x ^ y for x, y in zip(a, b))

p1 = b"Transfer $100 to account 4411"
p2 = b"Transfer $900 to account 7302"
c1, c2 = ctr(p1), ctr(p2)

print(len(p1), len(c1))
print(xor(c1, c2) == xor(p1, p2))
print(xor(c1, c2).hex())
print(xor(xor(c1, c2), p1))
```

Output:

```bash
29 29
True
0000000000000000000008000000000000000000000000000003070103
b'Transfer $900 to account 7302'
```

The XOR of the ciphertexts is all zeros except where the amounts and account numbers differ (`'1' ⊕ '9'` is `0x08`). Knowing the first message decrypts the second, for any key.

## Where this shows up today

As of November 2026, CTR-based AEADs (AES-GCM and ChaCha20-Poly1305) protect most TLS and QUIC traffic, and their libraries require the caller to supply the nonce. Libsodium's `crypto_secretbox` and XChaCha20-Poly1305 APIs use 192-bit nonces so that callers can pick them at random.

## Pitfalls checklist

- Hard-coding a nonce or initial counter, or deriving it from the key.
- Resetting a counter on restart, on deployment, or when restoring a snapshot or VM image.
- Sharing a key across replicas that each count from zero.
- Letting one message's block counter overflow into the next nonce's range.
- Assuming that because the key is safe, the plaintexts are.

## Key takeaways

- CTR and ChaCha20 encrypt by XOR with a keystream determined by key, nonce and counter.
- Reusing a counter block under a key gives C1 ⊕ C2 = P1 ⊕ P2: confidentiality fails without the key.
- Uniqueness must hold for every block, across processes, restarts and restores.
- CTR leaks length and gives no integrity.
- Use instead: an AEAD (AES-GCM, ChaCha20-Poly1305 or XChaCha20-Poly1305) with a counter-based or sufficiently large random nonce.

## Sources

- NIST SP 800-38A, *Recommendation for Block Cipher Modes of Operation: Methods and Techniques*, 2001 (CTR mode and Appendix B on counter blocks).
- RFC 8439, *ChaCha20 and Poly1305 for IETF Protocols*, 2018.
- N. Borisov, I. Goldberg, D. Wagner, "Intercepting Mobile Communications: The Insecurity of 802.11", MobiCom 2001.
- J.-P. Aumasson, *Serious Cryptography*, No Starch Press.
- libsodium documentation, secret-key authenticated encryption.
