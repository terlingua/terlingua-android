---
title: "HKDF and Password-Hash Migration"
questions:
  - id: "hkdf-max-output"
    type: "single"
    prompt: "HKDF-Expand produces output in blocks of the hash length and allows at most 255 blocks. What is the most key material one HKDF-SHA256 call can produce?"
    explanation: |-
      RFC 5869 limits the output length L to 255 × HashLen, because the block counter is a single byte. SHA-256 has HashLen = 32 bytes, so L ≤ 255 × 32 = 8,160 bytes. The worked example shows 8,160 bytes succeed and 8,161 are refused.

      "32 bytes" is one block; HKDF expands beyond the hash length by chaining blocks.

      "8,192 bytes" assumes 256 blocks (a full byte range including zero); the counter runs from 1 to 255.

      "16,320 bytes" is the limit for HKDF-SHA512 (255 × 64).

      In practice HKDF derives a few keys of 16 to 64 bytes each; the limit matters only when it is misused as a stream generator.
    options:
      - text: "32 bytes"
      - text: "8,192 bytes"
      - text: "8,160 bytes"
        correct: true
      - text: "16,320 bytes"
  - id: "hkdf-is-not-password-hash"
    type: "single"
    prompt: "Why is HKDF suitable for turning an ECDH shared secret into AES and MAC keys, but not for deriving a key from a user's password?"
    explanation: |-
      HKDF's extract step concentrates the entropy that is *already in* the input into a uniform pseudorandom key, and its expand step stretches that key into several independent keys. It is designed to be cheap, because a Diffie-Hellman secret or a random master key has plenty of entropy. A password has little, and HKDF adds no cost per guess: an attacker who sees anything derived from the key can test billions of password guesses per second. Passwords need a deliberately slow, salted, preferably memory-hard function (Argon2id, scrypt), whose output can then be fed to HKDF if several keys are needed.

      "Output is not uniform" is false; HKDF outputs are pseudorandom and suitable for any key type.

      "Needs a secret salt" is false; the HKDF salt is optional and not secret.

      "Only accepts inputs as long as the hash" is false; input keying material can have any length.
    options:
      - text: "HKDF output is not uniform, so it is only safe for MAC keys"
      - text: "HKDF needs a secret salt, which a password system cannot keep"
      - text: "HKDF only accepts inputs exactly as long as the hash output"
      - text: "HKDF is fast and expects high entropy; passwords need a slow hash"
        correct: true
  - id: "hkdf-info-separation"
    type: "single"
    prompt: "A service derives its encryption key and its MAC key from one 32-byte master key with HKDF-SHA256. What should differ between the two calls?"
    explanation: |-
      HKDF's `info` parameter binds each output to its purpose. With the same input key and salt, different `info` values give independent keys, so a key derived for MAC use can never collide with or reveal the encryption key. Including a version and the protocol name makes rotation and reuse across contexts safe. The worked example derives both keys and shows they differ.

      "Nothing" is false: HKDF is deterministic, so identical calls return identical output, and the two "keys" would be the same.

      "Different hash functions" happens to give different keys but is an unprincipled hack; it complicates review and misses the point of domain separation.

      "Different lengths" changes only the size: HKDF's output with a shorter length is a prefix of the longer one, so the two keys would overlap in 32 bytes.
    options:
      - text: "The `info` string, for example `app v1 enc` and `app v1 mac`"
        correct: true
      - text: "Nothing; the two outputs are already independent"
      - text: "The hash function: SHA-256 for one key, SHA-512 for the other"
      - text: "The output length, 32 bytes for one key and 33 for the other"
  - id: "legacy-md5-migration"
    type: "multiple"
    prompt: "A site stores unsalted MD5 password hashes and must move to Argon2id without forcing a mass reset. Which steps belong in the migration? Select all that apply."
    explanation: |-
      The goal is to remove weak hashes from storage at once, without waiting for logins.

      - Wrapping protects everyone immediately: each row becomes Argon2id(salt, MD5(password)), verified by computing MD5 then Argon2id. An attacker must now pay Argon2id cost per guess per user.
      - The wrapped form inherits MD5's quirks (for example, collisions between passwords are possible in principle, and the inner hash input is the MD5 value), so at the next login, while the plaintext is in hand, the server rehashes it directly with Argon2id. Inactive accounts can later be expired and forced through reset.
      - Storing the scheme and parameters per row (PHC strings make this natural) lets old and new formats coexist and allows future cost increases.

      "Keep MD5 for inactive users" leaves the weakest hashes exposed for the longest, which is exactly what a breach would harvest.

      "Decrypt the MD5 values" is impossible: hashes are not encrypted. Recovering passwords means cracking them, which a defender should not do and cannot complete.
    options:
      - text: "Immediately replace each MD5 value with Argon2id(MD5 value) under a fresh salt"
        correct: true
      - text: "At each successful login, rehash the plaintext password directly with Argon2id"
        correct: true
      - text: "Record the scheme and parameters with every stored hash"
        correct: true
      - text: "Keep MD5 for inactive users until they next log in"
      - text: "Decrypt the MD5 values to recover passwords and rehash them in one batch"
  - id: "parse-phc-string"
    type: "single"
    prompt: "A stored hash reads `$argon2id$v=19$m=65536,t=3,p=4$c29tZXNhbHQxMjM0NTY3OA$...`. What parameters does it record?"
    explanation: |-
      In the PHC string format used by Argon2, `m` is memory in KiB, `t` the number of passes over memory (time cost) and `p` the parallelism in lanes. m = 65,536 KiB = 65,536 / 1,024 = 64 MiB. This matches RFC 9106's second recommended configuration (t = 3, p = 4, 64 MiB). `v=19` is the Argon2 version (0x13), and the next field is the base64 salt.

      "65,536 MiB" reads the memory field as MiB, a factor of 1,024 too large (64 GiB).

      "4 passes, 3 lanes" swaps t and p.

      "19 MiB" takes the version number `v=19` as a memory size.

      Because every parameter is in the string, a verifier can check old hashes with their original settings and rehash with new ones after a successful login.
    options:
      - text: "65,536 MiB of memory, 3 passes, 4 lanes"
      - text: "64 MiB of memory, 4 passes, 3 lanes"
      - text: "64 MiB of memory, 3 passes, 4 lanes"
        correct: true
      - text: "19 MiB of memory, 3 passes, 4 lanes"
  - id: "hkdf-on-password"
    type: "single"
    prompt: "A backup tool derives its file-encryption key as `HKDF-SHA256(ikm = password, salt = random 16 bytes, info = \"backup v1\")` and stores the salt in the backup header. What is wrong?"
    explanation: |-
      Anyone with the backup file has the salt and the ciphertext. They guess a password, run HKDF (two or three HMAC calls), try to decrypt, and repeat, billions of times per second on GPUs, because HKDF has no work factor. The correct design runs the password through a password-hashing function (Argon2id with a stored salt and parameters) to obtain a key, optionally followed by HKDF to split it into several keys with different `info` labels.

      "The salt must be secret" is false; salts are public, and storing it in the header is correct.

      "Needs at least 64 bytes of input" is false; HKDF accepts input of any length.

      "Info reveals the key" is false; `info` is a public context label.
    options:
      - text: "The salt must be secret, so it cannot be stored in the header"
      - text: "HKDF needs at least 64 bytes of input, so short passwords fail"
      - text: "The info string reveals the key's purpose, which leaks the key"
      - text: "Each password guess costs one fast HKDF call; use Argon2id first"
        correct: true
---
## Learning objectives

- Describe HKDF's extract and expand steps and their limits.
- Use `info` for domain separation when deriving several keys.
- Explain why HKDF must not be applied to passwords directly.
- Migrate legacy password hashes without a mass reset.

## The invariant

Two families of key derivation functions solve different problems:

| | HKDF (RFC 5869) | Password hashing (Argon2id, scrypt, bcrypt, PBKDF2) |
|---|---|---|
| Input | high-entropy secret (DH output, master key) | low-entropy human secret |
| Goal | uniform, independent keys for each purpose | make every guess expensive |
| Cost | a few HMAC calls | tuned to tens or hundreds of milliseconds, memory-hard |
| Salt | optional, public | required, unique per user |

**HKDF** has two steps. *Extract*: PRK = HMAC(salt, IKM) concentrates the input's entropy into a pseudorandom key. *Expand*: OKM = T(1) ‖ T(2) ‖ …, where T(i) = HMAC(PRK, T(i−1) ‖ info ‖ i), up to 255 blocks (8,160 bytes for SHA-256). The `info` string labels the purpose, so one master secret yields independent encryption, MAC and per-tenant keys. TLS 1.3 derives all its traffic keys this way.

HKDF adds no cost per guess, so feeding it a password produces a key that can be brute-forced at hash speed. When a password must yield keys, run a password hash first and, if several keys are needed, expand its output with HKDF.

**Migration.** Weak password hashes cannot be "upgraded" without the passwords, but they can be protected immediately:

1. **Wrap now.** Replace each legacy value v with PasswordHash(salt, v), for example Argon2id over the stored MD5 hex. Verification computes the legacy hash of the submitted password, then the password hash.
2. **Rehash on login.** When a user logs in successfully, hash the plaintext directly with the current scheme and replace the wrapped value.
3. **Expire the rest.** After a deadline, force resets for accounts never migrated.
4. **Record parameters per hash** (PHC string format, `$argon2id$v=19$m=…,t=…,p=…$salt$hash`) so schemes and costs can change again later.

Increasing a work factor follows the same path: verify with the stored parameters, and if they are below the current policy, rehash after successful login.

## Worked example

Domain-separated keys from one master secret, HKDF's output limit, and reading a PHC string:

```python
import os
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.kdf.hkdf import HKDF

master = os.urandom(32)                       # high-entropy input, e.g. a DH secret
salt = os.urandom(32)

def derive(info: bytes, length: int = 32) -> bytes:
    return HKDF(algorithm=hashes.SHA256(), length=length, salt=salt, info=info).derive(master)

enc_key = derive(b"myapp v1 encryption")
mac_key = derive(b"myapp v1 mac")
print("independent keys:", enc_key != mac_key, len(enc_key), len(mac_key))
print("deterministic:", derive(b"myapp v1 mac") == mac_key)

for n in (8160, 8161):
    try:
        print(n, "bytes:", len(derive(b"bulk", n)))
    except ValueError:
        print(n, "bytes: refused, limit is 255 * 32")

phc = "$argon2id$v=19$m=65536,t=3,p=4$c29tZXNhbHQxMjM0NTY3OA$AAAA"
_, alg, version, params, salt_b64, _ = phc.split("$")
p = dict(kv.split("=") for kv in params.split(","))
print(alg, version, int(p["m"]) // 1024, "MiB,", p["t"], "passes,", p["p"], "lanes")
```

Output:

```bash
independent keys: True 32 32
deterministic: True
8160 bytes: 8160
8161 bytes: refused, limit is 255 * 32
argon2id v=19 64 MiB, 3 passes, 4 lanes
```

In .NET, `HKDF.DeriveKey(HashAlgorithmName.SHA256, ikm, outputLength: 32, salt, info)` provides the same function.

## Where this shows up today

As of November 2026, WebAuthn Level 3 is a W3C Recommendation (25 August 2026). Passkeys built on it store only a public key on the server and sign an origin-bound challenge on the user's device, so a server breach leaks no reusable login secret and phishing sites cannot obtain a valid signature; password hashing remains necessary wherever passwords remain.

## Pitfalls checklist

- Deriving keys from passwords with HKDF, a single SHA-256 call, or PBKDF2 with a token iteration count.
- Deriving several keys with identical `info` values, or by slicing one output inconsistently.
- Leaving legacy hashes untouched until each user happens to log in.
- Migrating without storing the scheme and parameters per row.
- Treating passkey adoption as a reason to keep weak hashes for remaining password users.

## Key takeaways

- HKDF turns high-entropy secrets into independent purpose-bound keys; it adds no work factor.
- Passwords go through a password hash first; HKDF may follow.
- Wrap legacy hashes immediately, rehash on login, expire stragglers, and store parameters per hash.
- Use instead of shared secrets where possible: passkeys (WebAuthn), which leave nothing reusable on the server.

## Sources

- RFC 5869, *HMAC-based Extract-and-Expand Key Derivation Function (HKDF)*, 2010; H. Krawczyk, "Cryptographic Extraction and Key Derivation: The HKDF Scheme", CRYPTO 2010.
- NIST SP 800-56C Rev. 2, *Recommendation for Key-Derivation Methods in Key-Establishment Schemes*.
- RFC 9106, *Argon2*; PHC string format specification (Password Hashing Competition).
- OWASP Cheat Sheet Series, *Password Storage Cheat Sheet* (upgrading legacy hashes).
- W3C, *Web Authentication: An API for accessing Public Key Credentials Level 3*, Recommendation, 25 August 2026.
