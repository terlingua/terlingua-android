---
title: "Hybrid and Envelope Encryption"
questions:
  - id: "why-hybrid"
    type: "single"
    prompt: "Why do systems that encrypt data for a recipient's public key almost always use hybrid encryption?"
    explanation: |-
      Asymmetric encryption solves key distribution (anyone can encrypt to a public key) but is thousands of times slower than AES and can only process inputs smaller than the key modulus; RSA-2048 with OAEP-SHA256 takes at most 190 bytes. Hybrid encryption therefore generates a random symmetric data key, encrypts the data with an AEAD under that key, and encrypts only the data key with the public key. TLS, PGP, S/MIME, HPKE (RFC 9180) and cloud KMS envelope encryption all follow this pattern.

      "Weaker than AES at every key size" is false; properly sized RSA or elliptic-curve keys match AES security levels (see this chapter's section on key sizes). The reasons are speed and size.

      "Symmetric keys never need to be exchanged" is the problem public-key cryptography exists to solve: symmetric keys must be shared somehow.

      "Cannot be stored" is false; public-key ciphertexts are ordinary bytes.
    options:
      - text: "Public-key encryption is weaker than AES at every key size, so it is avoided for data"
      - text: "Symmetric keys never need to be exchanged, so they are simpler to deploy"
      - text: "Public-key ciphertexts cannot be stored, only sent over a live connection"
      - text: "Public-key operations are slow and size-limited, so they protect only a short key"
        correct: true
  - id: "oaep-max-message"
    type: "single"
    prompt: "RSA-OAEP can encrypt at most k − 2·hLen − 2 bytes, where k is the modulus length in bytes and hLen is the hash output length. What is the limit for RSA-2048 with SHA-256?"
    explanation: |-
      For RSA-2048, k = 2048 / 8 = 256 bytes; SHA-256 has hLen = 32. The limit is 256 − 2 × 32 − 2 = 256 − 64 − 2 = 190 bytes. The worked example confirms that 190 bytes encrypt and 191 do not.

      "256 bytes" is the full modulus, which leaves no room for OAEP's randomness and redundancy.

      "222 bytes" subtracts only one hash length (256 − 32 − 2).

      "245 bytes" is the limit for the older PKCS#1 v1.5 padding (k − 11), which should not be used for new encryption.

      190 bytes holds a 32-byte AES key comfortably, which is all hybrid encryption needs.
    options:
      - text: "190 bytes"
        correct: true
      - text: "256 bytes"
      - text: "222 bytes"
      - text: "245 bytes"
  - id: "chunked-rsa-file"
    type: "single"
    prompt: "A service encrypts a 10 MB upload by splitting it into 190-byte chunks and encrypting each chunk with the recipient's RSA-2048 key using OAEP. What is wrong?"
    explanation: |-
      OAEP protects each chunk on its own, but nothing binds the chunks together: an attacker can delete, duplicate or reorder them and the recipient decrypts a different file without noticing. Anyone with the public key can also encrypt replacement chunks, so there is no authenticity either. And 10,000,000 / 190 ≈ 52,632 RSA operations is far slower than one AEAD pass. The fix is hybrid encryption: a random 256-bit data key, AES-GCM over the whole file (with its id as associated data), and one RSA-OAEP encryption of the data key, plus a signature if the sender must be authenticated.

      "Base64-encode first" is wrong; RSA operates on integers derived from bytes.

      "Leaks a bit of the private key" is false; encryption uses only the public key and reveals nothing about the private key.

      "RSA-2048 is stronger than AES-256" is false (about 112 versus 256 bits), and strength was not the problem anyway.
    options:
      - text: "RSA cannot encrypt binary data, so the chunks must be base64-encoded first"
      - text: "Chunks can be dropped or reordered unnoticed, at huge cost; wrap a data key instead"
        correct: true
      - text: "Each OAEP chunk leaks a bit of the private key, so the key is exposed after 2,048 chunks"
      - text: "Nothing; RSA-2048 is stronger than AES-256, so the file is better protected"
  - id: "kek-rotation"
    type: "single"
    prompt: "Objects are encrypted with per-object data keys (DEKs), each stored wrapped by a key-encryption key (KEK) in a KMS. Policy requires rotating the KEK. What is the efficient correct procedure?"
    explanation: |-
      Envelope encryption separates bulk data from key protection. Only the small wrapped DEKs depend on the KEK, so rotation means unwrapping each DEK (32 bytes) with the old KEK and wrapping it with the new one; terabytes of ciphertext stay untouched. Many KMS products keep old KEK versions for decryption and use the newest for wrapping, then rewrap lazily or in a background job.

      "Re-encrypt every object's data" works but defeats the design's purpose; it is needed only if the DEKs themselves may be compromised.

      "Old DEKs open with the new KEK" is false; a different KEK cannot unwrap them.

      "Delete the old KEK at once" destroys access to every object not yet rewrapped: crypto-shredding by accident.
    options:
      - text: "Decrypt and re-encrypt every object's data under the new KEK"
      - text: "Do nothing; DEKs wrapped by the old KEK open with the new one"
      - text: "Unwrap each DEK with the old KEK and rewrap it with the new one"
        correct: true
      - text: "Delete the old KEK at once, so old wrapped DEKs are invalid"
  - id: "kem-who-chooses"
    type: "single"
    prompt: "In a key encapsulation mechanism (KEM), such as RSA-KEM, ECIES-style DH or ML-KEM, how is the shared secret produced?"
    explanation: |-
      A KEM has three operations: KeyGen, Encaps(pk) → (shared secret, ciphertext), and Decaps(sk, ciphertext) → shared secret. The secret comes out of Encaps, uniformly random, so a sender cannot pick a weak or reused key, and implementations avoid the padding-oracle surface of encrypting arbitrary messages. The secret then keys an AEAD (usually after a KDF). HPKE (RFC 9180) and ML-KEM (FIPS 203) are built this way.

      "The sender chooses any key" describes public-key encryption of a chosen message, the older pattern KEMs replace.

      "The recipient chooses it" reverses the roles; the recipient only holds the private key.

      "Each side contributes half" loosely describes key agreement, but concatenating halves would let either party weaken the result; real protocols combine contributions through a hash or DH, not by joining bits.
    options:
      - text: "The sender chooses any key and encrypts it to the recipient"
      - text: "The recipient chooses it and sends it back with a signature"
      - text: "Each side contributes half the bits and the halves are joined"
      - text: "Encapsulation generates it at random along with its ciphertext"
        correct: true
  - id: "envelope-overhead"
    type: "single"
    prompt: "Each stored object carries its 256-bit DEK wrapped with AES Key Wrap (RFC 3394 adds 8 bytes), plus the object's AES-GCM nonce (12 bytes) and tag (16 bytes). How many bytes of overhead does each object add?"
    explanation: |-
      Add the stored pieces:

      - Wrapped DEK: 32 + 8 = 40 bytes.
      - Nonce: 12 bytes.
      - Tag: 16 bytes.
      - Total: 40 + 12 + 16 = 68 bytes.

      "60 bytes" forgets the 8 bytes of key-wrap integrity data (32 + 12 + 16).

      "44 bytes" omits the wrapped key entirely (12 + 16 + 16); without it nobody can decrypt.

      "412 bytes" wraps the DEK with RSA-3072 (384 bytes) instead of AES Key Wrap; that is the overhead when each object is wrapped directly to a public key.
    options:
      - text: "68 bytes"
        correct: true
      - text: "60 bytes"
      - text: "44 bytes"
      - text: "412 bytes"
---
## Learning objectives

- Explain why public-key encryption protects keys, not bulk data.
- Compute the RSA-OAEP message limit.
- Design envelope encryption with data keys and key-encryption keys, including rotation.
- Explain what a KEM is and why modern designs prefer it.

## The invariant

Symmetric and asymmetric primitives solve different problems:

| | Symmetric (AES-GCM, ChaCha20-Poly1305) | Asymmetric (RSA, ECDH, ML-KEM) |
|---|---|---|
| Key | one shared secret | public/private pair |
| Solves | fast bulk encryption and authentication | key distribution, signatures |
| Speed | gigabytes per second | thousands of operations per second |
| Input size | essentially unlimited | below the modulus (RSA-2048/OAEP-SHA256: 190 bytes) |

**Hybrid encryption** uses each for what it is good at: generate a random data key, encrypt the payload with an AEAD under it, and protect only the data key with the recipient's public key. Every serious format works this way: TLS (key exchange then AEAD records), PGP, S/MIME, and HPKE (RFC 9180).

**Envelope encryption** applies the same idea to storage. Each object gets its own **data key (DEK)**; DEKs are stored next to the data, wrapped by a **key-encryption key (KEK)** that never leaves a KMS or HSM. Consequences:

- KEK rotation rewraps small DEKs instead of re-encrypting data.
- Deleting a DEK (or the KEK) renders data unreadable without touching it ("crypto-shredding").
- A per-object key means a nonce never repeats under a key even with a fixed nonce scheme.
- Overhead per object is small: a wrapped DEK (40 bytes with AES Key Wrap), a nonce and a tag.

**KEMs.** Rather than encrypting a chosen message, a key encapsulation mechanism outputs a fresh random secret together with its ciphertext: Encaps(pk) → (secret, ct); Decaps(sk, ct) → secret. Using the secret through a KDF to key an AEAD gives hybrid encryption with fewer ways to go wrong. HPKE is built on KEMs, and the post-quantum ML-KEM (FIPS 203) is a KEM.

Hybrid encryption to a public key gives confidentiality only: anyone can encrypt to the recipient. If the recipient must know who sent the data, the sender also signs (or the protocol authenticates the sender's key).

## Worked example

RSA-OAEP's size limit, then a hybrid encryption of a 10 MB document, then the size of a key-wrapped DEK:

```python
import os
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.keywrap import aes_key_wrap

recipient = rsa.generate_private_key(public_exponent=65537, key_size=2048)
oaep = padding.OAEP(mgf=padding.MGF1(hashes.SHA256()), algorithm=hashes.SHA256(), label=None)

for n in (190, 191):
    try:
        recipient.public_key().encrypt(b"x" * n, oaep)
        print(n, "bytes: ok")
    except ValueError:
        print(n, "bytes: too long for RSA-2048 OAEP-SHA256")

# Hybrid: a random data key protects the payload; RSA protects only the data key.
document = b"quarterly-report " * 600_000                 # about 10 MB
dek = AESGCM.generate_key(bit_length=256)
nonce = os.urandom(12)
body = AESGCM(dek).encrypt(nonce, document, b"doc-42")
wrapped = recipient.public_key().encrypt(dek, oaep)
print(len(document), len(body), len(wrapped))

dek2 = recipient.decrypt(wrapped, oaep)
print(AESGCM(dek2).decrypt(nonce, body, b"doc-42") == document)

kek = os.urandom(32)
print("AES-KW wrapped DEK:", len(aes_key_wrap(kek, dek)), "bytes")
```

Output:

```bash
190 bytes: ok
191 bytes: too long for RSA-2048 OAEP-SHA256
10200000 10200016 256
True
AES-KW wrapped DEK: 40 bytes
```

One RSA operation protects the 32-byte key; the 10.2 MB body costs one AEAD pass and gains a 16-byte tag. The same pattern in .NET wraps the data key with `RSAEncryptionPadding.OaepSHA256`:

```csharp
using System.Security.Cryptography;

static (byte[] Wrapped, byte[] Nonce, byte[] Ciphertext, byte[] Tag) Seal(RSA recipient, byte[] data, byte[] aad)
{
    byte[] dek = RandomNumberGenerator.GetBytes(32);
    byte[] nonce = RandomNumberGenerator.GetBytes(12);
    byte[] ciphertext = new byte[data.Length];
    byte[] tag = new byte[16];
    using (var aes = new AesGcm(dek, 16))
    {
        aes.Encrypt(nonce, data, ciphertext, tag, aad);
    }
    byte[] wrapped = recipient.Encrypt(dek, RSAEncryptionPadding.OaepSHA256);
    CryptographicOperations.ZeroMemory(dek);
    return (wrapped, nonce, ciphertext, tag);
}
```

## Where this shows up today

As of November 2026, HPKE (RFC 9180) is the IETF's standard hybrid public-key encryption, used by Encrypted Client Hello (RFC 9849) and MLS, and the major cloud KMS services document envelope encryption with per-object data keys as their recommended pattern.

## Pitfalls checklist

- Encrypting bulk data directly with RSA, in chunks or otherwise.
- Treating encryption to a public key as sender authentication.
- Reusing one data key for many objects with random 96-bit nonces beyond the safe volume.
- Rotating a KEK by deleting the old version before every DEK is rewrapped.
- Logging or caching unwrapped DEKs.

## Key takeaways

- Public-key primitives distribute and protect keys; AEADs protect data.
- RSA-OAEP-2048-SHA256 encrypts at most 190 bytes, plenty for a 32-byte key.
- Envelope encryption makes KEK rotation and crypto-shredding cheap.
- Use instead of ad-hoc RSA: HPKE or a KEM plus AEAD, and a KMS for KEKs.

## Sources

- RFC 8017, *PKCS #1: RSA Cryptography Specifications Version 2.2* (RSAES-OAEP length limit).
- RFC 9180, *Hybrid Public Key Encryption*; RFC 3394, *AES Key Wrap Algorithm*.
- NIST FIPS 203, *Module-Lattice-Based Key-Encapsulation Mechanism Standard*, 2024.
- NIST SP 800-57 Part 1 Rev. 5, *Recommendation for Key Management*, 2020.
- RFC 9849, *TLS Encrypted Client Hello*.
