---
title: "Diffie-Hellman, Authentication and Forward Secrecy"
questions:
  - id: "toy-dh-secret"
    type: "single"
    prompt: "Alice and Bob use Diffie-Hellman with the public prime p = 23 and generator g = 5. Alice's private exponent is a = 6 and Bob's is b = 15. What shared secret do they compute?"
    explanation: |-
      Each side publishes g raised to its private exponent mod p, then raises the other side's value to its own exponent.

      - Alice sends A = 5^6 mod 23 = 15,625 mod 23 = 8.
      - Bob sends B = 5^15 mod 23 = 19.
      - Alice computes B^a = 19^6 mod 23 = 2; Bob computes A^b = 8^15 mod 23 = 2. Both equal g^(ab) = 5^90 mod 23 = 2.

      "8" is Alice's public value, sent in clear.

      "19" is Bob's public value, also sent in clear.

      "14" is A × B mod 23 = g^(a+b), which an eavesdropper *can* compute from the public values; that is exactly why the protocol uses g^(ab), which is believed hard to compute from g^a and g^b (the computational Diffie-Hellman problem). Real groups use 2048-bit or larger primes, or elliptic curves such as X25519.
    options:
      - text: "2"
        correct: true
      - text: "8"
      - text: "19"
      - text: "14"
  - id: "mitm-two-keys"
    type: "single"
    prompt: "With the same p = 23, g = 5, a = 6 and b = 15, an active attacker Mallory intercepts both public values and substitutes her own, M = 5^13 mod 23 = 21, in each direction. Which keys result?"
    explanation: |-
      Each victim runs Diffie-Hellman with Mallory, believing it is the other.

      - Alice receives M = 21 and computes 21^6 mod 23 = 18. Mallory computes A^13 = 8^13 mod 23 = 18.
      - Bob receives M = 21 and computes 21^15 mod 23 = 7. Mallory computes B^13 = 19^13 mod 23 = 7.

      Mallory decrypts traffic from Alice with 18, reads or alters it, and re-encrypts it to Bob with 7. Neither victim sees anything unusual.

      "Both hold 2" is the outcome without interference; Mallory replaced the values, so the victims never combine a and b.

      "Both hold 21" confuses Mallory's public value with the derived secrets.

      "Mallory knows neither" ignores that Mallory knows her exponent 13 and both victims' public values, which is all she needs.

      Unauthenticated Diffie-Hellman resists only passive attackers.
    options:
      - text: "Both hold 2, which Mallory cannot compute"
      - text: "Alice holds 18 and Bob holds 7, and Mallory knows both"
        correct: true
      - text: "Both hold 21, Mallory's public value"
      - text: "Alice holds 18 and Bob holds 7, and Mallory knows neither"
  - id: "what-authenticates-dh"
    type: "single"
    prompt: "What stops the man-in-the-middle attack on Diffie-Hellman in protocols such as TLS 1.3 and SSH?"
    explanation: |-
      The attack works because nothing ties a public value to an identity. Authenticated key exchange adds that binding: the server (and optionally the client) signs the handshake transcript, including both DH shares, with a long-term private key whose public key the peer already trusts, via a certificate chain (TLS), a known-hosts entry (SSH) or a pinned key. Mallory cannot produce that signature over her substituted values.

      "A larger prime or curve" strengthens the math against passive attackers but does nothing against substitution; Mallory computes her own share in any group.

      "Encrypting the public values with AES" needs a key the parties do not yet share, which is the problem DH is solving.

      "Fresh ephemeral exponents" provide forward secrecy, not authentication; Mallory uses fresh exponents too.
    options:
      - text: "A larger prime or curve, so Mallory cannot compute her own share"
      - text: "Encrypting the public values with AES before sending them"
      - text: "A signature over the handshake by a long-term key the peer trusts"
        correct: true
      - text: "Using fresh ephemeral exponents for every connection"
  - id: "unvalidated-peer-key"
    type: "single"
    prompt: "What is wrong with this finite-field Diffie-Hellman code?\n\n```python\npeer = int.from_bytes(peer_public_bytes, \"big\")\nshared = pow(peer, my_private, p)\nkey = hashlib.sha256(shared.to_bytes(256, \"big\")).digest()\n```"
    explanation: |-
      Diffie-Hellman assumes the peer's value is a proper group element. If an attacker sends 1, the result is 1^x = 1 for any private exponent; p − 1 gives only ±1; values in a small subgroup restrict the secret to a few possibilities, and with a reused private key such answers leak it piece by piece (small-subgroup and, for elliptic curves, invalid-curve attacks). Validation means checking 1 < Y < p − 1 and, for groups with small subgroups, that Y^q mod p = 1 for the prime subgroup order q, or using a group such as X25519 whose design removes invalid-curve inputs (rejecting an all-zero result).

      "Nothing" is the assumption that fails: an active attacker chooses the value.

      "Use the shared value directly" is backwards; hashing it through a KDF is correct practice.

      "Reuse the private exponent" makes small-subgroup leaks accumulate and removes forward secrecy.
    options:
      - text: "Nothing; DH is secure whatever public value the peer happens to send"
      - text: "The shared value must be used directly as the key, without any hashing"
      - text: "The private exponent should be reused across sessions to keep keys stable"
      - text: "A peer value of 1 forces the secret to 1; validate peer values"
        correct: true
  - id: "forward-secrecy-after-theft"
    type: "single"
    prompt: "An attacker recorded a year of traffic from a server using ECDHE key exchange authenticated by ECDSA signatures, then steals the server's ECDSA private key. What can they decrypt?"
    explanation: |-
      With ephemeral Diffie-Hellman, each session's secret comes from key pairs generated for that session and erased afterwards. The long-term ECDSA key only signs the handshake; it never encrypts or derives session keys. Stealing it later gives the attacker nothing to decrypt with. That property is forward secrecy. What the stolen key does allow is impersonating the server in *future* handshakes until it is revoked.

      "All recorded sessions" would be true for RSA key transport or static DH, where the long-term key does take part in key establishment.

      "Sessions in the session cache" confuses the stolen signing key with resumption secrets; caches and session tickets are a separate risk if their keys are stolen too, which is why ticket keys must rotate.

      "Sessions with a client certificate" is irrelevant; client authentication does not change how session keys are derived.
    options:
      - text: "None of the recorded sessions"
        correct: true
      - text: "All recorded sessions, since the key protected every one"
      - text: "Only sessions from the last day, still in the session cache"
      - text: "Only sessions in which the client sent a certificate too"
  - id: "static-dh-costs"
    type: "multiple"
    prompt: "A protocol reuses one long-term Diffie-Hellman key pair on each side for every session (static DH) instead of fresh ephemeral pairs. What does it lose or risk? Select all that apply."
    explanation: |-
      With static keys, g^(ab) is a constant for each pair of parties.

      - Anyone who later steals a or b recomputes it and decrypts every recorded session: no forward secrecy.
      - A reused private key can be probed: each crafted invalid public value leaks a little about it when inputs are not validated, and the leaks accumulate across sessions.
      - Without per-session nonces mixed into the KDF, every session would get the same key.

      "Any ability to compute a shared secret" is false; static DH computes one perfectly well.

      "Protection against a passive attacker" is retained: an eavesdropper still faces the Diffie-Hellman problem. The losses concern later compromise and active probing.
    options:
      - text: "Any ability to compute a shared secret between the two parties"
      - text: "Forward secrecy: a later key theft decrypts recorded sessions"
        correct: true
      - text: "Key recovery through small-subgroup or invalid-curve inputs"
        correct: true
      - text: "The same raw shared secret for every session between the same pair"
        correct: true
      - text: "Protection against a passive attacker who only records traffic"
---
## Learning objectives

- Run Diffie-Hellman by hand in a toy group and say which values are public.
- Trace a man-in-the-middle attack on unauthenticated Diffie-Hellman.
- Explain how signatures authenticate a key exchange.
- Define forward secrecy and explain why ephemeral keys provide it.

## The invariant

**Diffie-Hellman** lets two parties agree on a secret over a public channel. In a group with generator g (integers mod a prime p, or points on an elliptic curve), each party picks a private exponent, publishes g^x, and raises the other's value to its own exponent:

- Alice: a private, A = g^a public. Bob: b private, B = g^b public.
- Shared secret: B^a = A^b = g^(ab).

An eavesdropper sees g, p, A and B. Computing g^(ab) from them is believed infeasible in well-chosen groups (2048-bit or larger finite fields, or curves such as X25519 and P-256). The raw secret is then passed through a KDF (HKDF in TLS 1.3) to produce symmetric keys.

**Diffie-Hellman alone authenticates nobody.** An active attacker who replaces A and B with her own value runs two separate exchanges and relays between them. Each victim shares a perfectly good key, with the attacker. Authentication must come from outside the exchange: the server signs the handshake transcript (containing both shares) with a long-term key that the client trusts through a certificate chain, a pinned key or a known-hosts file. The signature key authenticates; the DH shares establish the secret.

**Inputs must be validated.** If a peer may send any value, an attacker sends 1, p − 1 or an element of a small subgroup and forces the secret into a tiny set; with a reused private key, repeated probes reveal it (small-subgroup attacks; invalid-curve attacks on elliptic curves). X25519 rules out invalid-curve attacks by design (every 32-byte string is a valid input), though protocols should still reject an all-zero shared secret from low-order inputs; finite-field and NIST-curve code must check membership.

**Forward secrecy.** If each session uses fresh ("ephemeral") key pairs that are erased after the handshake (DHE, ECDHE), then stealing a long-term key later does not expose past sessions: the long-term key only signed, and the ephemeral secrets are gone. Static DH and RSA key transport lack this property, which is why TLS 1.3 removed both.

## Worked example

The toy exchange and a man-in-the-middle trace with p = 23 and g = 5:

```python
p, g = 23, 5
a, b, m = 6, 15, 13                     # Alice, Bob, Mallory

A, B, M = pow(g, a, p), pow(g, b, p), pow(g, m, p)
print("public values:", A, B, M)
print("honest secret:", pow(B, a, p), pow(A, b, p))

# Mallory replaces A and B with M in transit.
alice_key, bob_key = pow(M, a, p), pow(M, b, p)
mallory_with_alice, mallory_with_bob = pow(A, m, p), pow(B, m, p)
print("Alice/Mallory:", alice_key, mallory_with_alice)
print("Bob/Mallory:  ", bob_key, mallory_with_bob)
```

Output:

```bash
public values: 8 19 21
honest secret: 2 2
Alice/Mallory: 18 18
Bob/Mallory:   7 7
```

Real code uses an elliptic-curve group and a KDF. With X25519 in pyca/cryptography:

```python
from cryptography.hazmat.primitives.asymmetric.x25519 import X25519PrivateKey
from cryptography.hazmat.primitives.kdf.hkdf import HKDF
from cryptography.hazmat.primitives import hashes

alice, bob = X25519PrivateKey.generate(), X25519PrivateKey.generate()
s1 = alice.exchange(bob.public_key())
s2 = bob.exchange(alice.public_key())
key = HKDF(algorithm=hashes.SHA256(), length=32, salt=None, info=b"demo v1").derive(s1)
print(s1 == s2, len(s1), len(key))
```

Output:

```bash
True 32 32
```

Neither snippet authenticates anyone; in a real protocol the transcript containing both public keys is signed.

## Where this shows up today

As of November 2026, TLS 1.3 offers only ephemeral (EC)DHE key exchange, and RFC 10024 (August 2026) standardizes hybrid groups that pair X25519 or P-256/P-384 with ML-KEM, so the key exchange stays forward-secret and gains post-quantum protection while authentication remains a classical signature.

## Pitfalls checklist

- Running DH or ECDH without authenticating the transcript (custom "secure channels" between services).
- Trusting a peer's public value without validation in finite-field or NIST-curve code.
- Reusing ephemeral keys across sessions for performance.
- Using the raw shared secret as a key instead of passing it through a KDF with context.
- Keeping TLS session-ticket keys for weeks, which undoes forward secrecy for resumed sessions.

## Key takeaways

- Diffie-Hellman gives a shared secret against passive attackers only.
- Authentication (signatures over the transcript by trusted long-term keys) defeats the man in the middle.
- Ephemeral keys give forward secrecy; static keys and RSA key transport do not.
- Validate peer inputs, and derive keys from the shared secret with a KDF.
- Use instead of hand-built exchanges: TLS 1.3, Noise, or HPKE with authenticated keys.

## Sources

- W. Diffie, M. Hellman, "New Directions in Cryptography", IEEE Transactions on Information Theory, 1976.
- NIST SP 800-56A Rev. 3, *Recommendation for Pair-Wise Key-Establishment Schemes Using Discrete Logarithm Cryptography* (public-key validation).
- RFC 7748, *Elliptic Curves for Security* (X25519); RFC 9846, *TLS 1.3*; RFC 10024, *PQ/T Hybrid Key Agreement Mechanisms for TLS 1.3*.
- C. H. Lim, P. J. Lee, "A Key Recovery Attack on Discrete Log-based Schemes Using a Prime Order Subgroup", CRYPTO 1997.
- J.-P. Aumasson, *Serious Cryptography*, No Starch Press.
