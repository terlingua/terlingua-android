---
title: "Textbook RSA, Signatures and Padding"
questions:
  - id: "toy-rsa-encrypt"
    type: "single"
    prompt: "A toy RSA key has n = 61 × 53 = 3233, e = 17 and d = 2753. What is the textbook RSA encryption of m = 65, that is 65^17 mod 3233?"
    explanation: |-
      Textbook RSA encrypts as c = m^e mod n. Computing 65^17 mod 3233 by square-and-multiply:

      - 65^2 = 4225 ≡ 992; 65^4 ≡ 992^2 ≡ 1232; 65^8 ≡ 1232^2 ≡ 1547; 65^16 ≡ 1547^2 ≡ 789 (all mod 3233).
      - 65^17 = 65^16 × 65 ≡ 789 × 65 = 51,285 ≡ 2790.

      Decryption checks it: 2790^2753 mod 3233 = 65. The key works because e × d = 17 × 2753 = 46,801 = 15 × 3120 + 1, and 3120 = (61 − 1)(53 − 1).

      "1105" is 65 × 17, multiplication instead of exponentiation.

      "65" would mean encryption did nothing; that happens only for special values such as 0 and 1.

      "2753" is the private exponent d, not a ciphertext.
    options:
      - text: "1105"
      - text: "2790"
        correct: true
      - text: "65"
      - text: "2753"
  - id: "rsa-malleability"
    type: "single"
    prompt: "With the same toy key (n = 3233, e = 17), an attacker who never sees the plaintext replaces the ciphertext c = 2790 by c′ = c × 2^17 mod 3233 = 3017. What does c′ decrypt to?"
    explanation: |-
      Textbook RSA is multiplicative: (m1^e)(m2^e) = (m1 × m2)^e mod n. Multiplying the ciphertext by 2^e therefore multiplies the hidden plaintext by 2: c′ = (65 × 2)^17 mod 3233, which decrypts to 130. The attacker needs only the public key.

      - 2^17 mod 3233 = 1752; 2790 × 1752 mod 3233 = 3017; 3017^2753 mod 3233 = 130.

      "67" adds 2, but the homomorphism is multiplicative, not additive.

      "65" assumes tampering is detected or has no effect; textbook RSA has no integrity.

      "992" is 65^2 mod 3233, which would need the attacker to know 65.

      Malleability like this underlies Bleichenbacher's attack on PKCS#1 v1.5 encryption: the attacker multiplies the ciphertext by chosen values and learns from the server whether the result is well-formed.
    options:
      - text: "67"
      - text: "65"
      - text: "130"
        correct: true
      - text: "992"
  - id: "deterministic-ballots"
    type: "single"
    prompt: "A voting app encrypts each ballot, the character `Y` (89) or `N` (78), with textbook RSA under the tally server's public key and posts the ciphertexts publicly. Why can anyone read the votes?"
    explanation: |-
      Textbook RSA has no randomness: the same plaintext always gives the same ciphertext. With only two possible ballots, an observer computes 89^e mod n and 78^e mod n with the public key (99 and 3165 for the toy key) and matches each posted ciphertext. Any encryption scheme for small or guessable message spaces must be randomized; that is a requirement of semantic security (IND-CPA).

      "Small plaintexts let anyone factor n" is false; m^e < n leaks m itself (take the e-th root), but nothing about the factors. Here 89^17 is far larger than 3233 anyway.

      "e = 17 is too small" is not why; small public exponents (3, 65537) are standard with proper padding, and the private key is not revealed.

      "Reveals the private key over time" is false; ciphertexts do not leak d.

      OAEP adds random padding inside every encryption so that equal messages encrypt differently.
    options:
      - text: "Small plaintexts let anyone factor n, because m^e is less than n"
      - text: "The public exponent e = 17 is too small, so the private key leaks"
      - text: "Posting ciphertexts publicly reveals the private key over time"
      - text: "Encryption is deterministic: encrypt both choices and compare"
        correct: true
  - id: "signature-versus-mac"
    type: "multiple"
    prompt: "Which properties do digital signatures provide that a MAC shared between two parties does not? Select all that apply."
    explanation: |-
      A MAC key is shared: whoever can verify a MAC can also create one, so a MAC convinces only the parties who share the key and cannot prove to a third party which of them produced a message. A signature uses a private key for signing and a public key for verification. Anyone can verify, verifiers cannot forge, and a valid signature shows that the private-key holder signed (the basis of non-repudiation, legal questions aside). That is why software updates, certificates, JWTs for third parties and package registries use signatures.

      "Much faster" is backwards; HMAC is orders of magnitude faster than RSA or ECDSA.

      "No key distribution" is false: verifiers need an authentic copy of the public key, which is what certificates, pinning and key registries provide.
    options:
      - text: "Anyone holding the public key can verify, not only the key holders"
        correct: true
      - text: "A third party can check who signed, since only one party could"
        correct: true
      - text: "Verifiers cannot produce valid signatures themselves"
        correct: true
      - text: "Signatures are much faster to compute and verify than MACs"
      - text: "Signatures need no key distribution of any kind"
  - id: "pkcs1v15-oracle"
    type: "single"
    prompt: "A legacy API decrypts RSA ciphertexts with PKCS#1 v1.5 padding and returns `400 Invalid padding` or `401 Bad token` depending on where processing fails. What is the risk, and the fix?"
    explanation: |-
      PKCS#1 v1.5 encryption padding has a recognizable structure (`00 02`, random nonzero bytes, `00`, message). Because RSA is multiplicative, an attacker multiplies a target ciphertext by chosen values s^e and asks whether the result is "PKCS-conforming". Each answer narrows the plaintext range; Bleichenbacher (1998) needed about a million queries, and the ROBOT study (2017) found many TLS servers still vulnerable. Distinct status codes are the oracle.

      "PKCS#1 v1.5 limits messages to 245 bytes" describes a real size limit (k − 11 for RSA-2048) but not a security flaw.

      "Errors leak the public key" is meaningless; public keys are public.

      "One generic message fixes it fully" underestimates the problem: timing and side effects still differ. TLS implementations had to replace the padding error with a random premaster secret and continue, and still leaked through timing.

      Fix: use RSA-OAEP or a KEM for new designs, and treat any decryption failure identically and in constant time where legacy padding cannot be removed.
    options:
      - text: "PKCS#1 v1.5 limits messages to 245 bytes, so longer tokens get cut off"
      - text: "It is a Bleichenbacher oracle; use OAEP or a KEM, failing uniformly"
        correct: true
      - text: "RSA errors leak the public key, which must be kept confidential"
      - text: "Only the error wording leaks; one generic message fixes it fully"
  - id: "textbook-signature-forgery"
    type: "single"
    prompt: "A service signs messages with textbook RSA, s = m^d mod n, without hashing or padding. Why can an attacker forge signatures?"
    explanation: |-
      Because (m1^d)(m2^d) = (m1 m2)^d mod n, the product of two valid signatures is a valid signature on the product of the messages. With the toy key, signatures on 2 and 3 multiply to a signature on 6, which the worked example verifies. Worse, an attacker can pick any s and compute m = s^e mod n, producing a valid (if random-looking) message-signature pair without any signature at all (existential forgery).

      "Reveals d" is false; signatures do not leak the private exponent.

      "Any signature verifies for every message" is false; verification checks s^e = m for a specific m.

      "Factor n from two signatures" is false; nothing in the signatures helps factoring.

      Real signature schemes sign a hash of the message inside structured, randomized padding: RSA-PSS (RFC 8017), or use ECDSA, Ed25519 or ML-DSA, which hash internally.
    options:
      - text: "Signatures reveal d after a few messages, so the key is recovered"
      - text: "Any signature verifies for every message, since e is public"
      - text: "Signatures multiply: s1 × s2 mod n is a valid signature on m1 × m2"
        correct: true
      - text: "The attacker can factor n from two signatures on known messages"
---
## Learning objectives

- Compute textbook RSA encryption, decryption and signing on a toy key.
- Show why textbook RSA is deterministic and malleable.
- Distinguish signatures from MACs by who can verify and who can create.
- Explain what OAEP and PSS add, and why PKCS#1 v1.5 encryption is avoided.

## The invariant

**RSA** is a trapdoor permutation. With n = p × q, a public exponent e and a private exponent d such that e × d ≡ 1 mod (p − 1)(q − 1):

- anyone computes x^e mod n (encryption, signature verification);
- only the holder of d computes y^d mod n (decryption, signing).

Using that permutation directly, "textbook RSA", fails as both encryption and signature scheme:

| Property | Textbook RSA | Consequence |
|---|---|---|
| Deterministic | the same m always gives the same c | small or guessable messages are read by encrypting candidates |
| Multiplicative | (m1 m2)^e = m1^e × m2^e mod n | ciphertexts can be scaled to change plaintexts; signatures multiply into forgeries |
| No structure | every value is a "valid" ciphertext or signature | no integrity; existential forgery by picking s first |

**Padding fixes the scheme, not the permutation.** RSA-OAEP (RFC 8017) wraps the message with random bytes and hash-based masks before exponentiation, making encryption randomized and malleability useless; it is proven secure against chosen-ciphertext attacks in the random-oracle model. RSA-PSS does the same for signatures: hash the message, add a random salt, encode, then exponentiate. The older PKCS#1 v1.5 encryption padding has a fixed, checkable structure, and any observable "padding valid?" signal turns it into a decryption oracle (Bleichenbacher 1998; ROBOT 2017). PKCS#1 v1.5 *signatures* are deterministic but not known to be broken when verified strictly; PSS is preferred for new designs.

**Signatures versus MACs.** A MAC key lets its holders both create and verify, so a MAC authenticates only among those who share it. A signature separates the roles: the private key signs, the public key verifies. Anyone can check a signature and nobody but the signer can produce one, which is why certificates, software updates and tokens for third parties use signatures. Use separate key pairs for encryption and for signing.

## Worked example

Textbook RSA on the classic toy key, showing each failure:

```python
p, q, e = 61, 53, 17
n, phi = p * q, (p - 1) * (q - 1)
d = pow(e, -1, phi)
print("n =", n, " d =", d)

m = 65
c = pow(m, e, n)
print("encrypt 65 ->", c, " decrypt ->", pow(c, d, n))

c2 = (c * pow(2, e, n)) % n            # attacker multiplies by 2^e
print("tampered ciphertext decrypts to", pow(c2, d, n))

yes, no = pow(89, e, n), pow(78, e, n) # deterministic: anyone can check a guess
print("ballot 'Y' encrypts to", yes, " ballot 'N' encrypts to", no)

s2, s3 = pow(2, d, n), pow(3, d, n)    # textbook signatures on 2 and 3
forged = (s2 * s3) % n
print("forged signature valid for 6:", pow(forged, e, n) == 6)
```

Output:

```bash
n = 3233  d = 2753
encrypt 65 -> 2790  decrypt -> 65
tampered ciphertext decrypts to 130
ballot 'Y' encrypts to 99  ballot 'N' encrypts to 3165
forged signature valid for 6: True
```

The correct calls use padded schemes. In .NET:

```csharp
using System.Security.Cryptography;

using RSA rsa = RSA.Create(3072);
byte[] data = "release 4.2.0"u8.ToArray();
byte[] signature = rsa.SignData(data, HashAlgorithmName.SHA256, RSASignaturePadding.Pss);
bool ok = rsa.VerifyData(data, signature, HashAlgorithmName.SHA256, RSASignaturePadding.Pss);

byte[] key = RandomNumberGenerator.GetBytes(32);
byte[] wrapped = rsa.Encrypt(key, RSAEncryptionPadding.OaepSHA256);
```

And in Python, a PSS signature that fails after a one-byte change:

```python
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa
from cryptography.exceptions import InvalidSignature

key = rsa.generate_private_key(public_exponent=65537, key_size=3072)
pss = padding.PSS(mgf=padding.MGF1(hashes.SHA256()), salt_length=padding.PSS.MAX_LENGTH)
sig = key.sign(b"release 4.2.0", pss, hashes.SHA256())
key.public_key().verify(sig, b"release 4.2.0", pss, hashes.SHA256())
print("valid")
try:
    key.public_key().verify(sig, b"release 4.2.1", pss, hashes.SHA256())
except InvalidSignature:
    print("rejected")
```

Output:

```bash
valid
rejected
```

## Where this shows up today

As of November 2026, NIST IR 8547 (final, October 2026) schedules RSA signatures and RSA key establishment, along with elliptic-curve schemes, for deprecation after 2030 and disallowance after 2035, with ML-DSA (FIPS 204) and ML-KEM (FIPS 203) as replacements. PKCS#1 v1.5 encryption remains in legacy protocols and keeps producing padding-oracle findings.

## Pitfalls checklist

- Implementing RSA with `BigInteger.ModPow` or `pow()` instead of a library's padded operations.
- Choosing `RSAEncryptionPadding.Pkcs1` for new encryption code.
- Returning distinguishable errors from RSA decryption.
- Signing a message without hashing, or verifying signatures loosely (accepting trailing garbage).
- Using one RSA key pair for both decryption and signing.

## Key takeaways

- Textbook RSA is deterministic and multiplicative: it is a primitive, not a scheme.
- OAEP makes encryption randomized and non-malleable; PSS does the same for signatures.
- PKCS#1 v1.5 encryption plus any error signal is a Bleichenbacher oracle.
- Signatures let anyone verify and only the signer create; MACs do not.
- Use instead: RSA-OAEP or a KEM for key transport, RSA-PSS, ECDSA or Ed25519 for signatures, via a maintained library.

## Sources

- RFC 8017, *PKCS #1: RSA Cryptography Specifications Version 2.2* (RSAES-OAEP, RSASSA-PSS, PKCS#1 v1.5).
- D. Bleichenbacher, "Chosen Ciphertext Attacks Against Protocols Based on the RSA Encryption Standard PKCS #1", CRYPTO 1998.
- H. Böck, J. Somorovsky, C. Young, "Return Of Bleichenbacher's Oracle Threat (ROBOT)", USENIX Security 2018.
- D. Boneh, "Twenty Years of Attacks on the RSA Cryptosystem", Notices of the AMS, 1999.
- NIST IR 8547, *Transition to Post-Quantum Cryptography Standards*, October 2026.
