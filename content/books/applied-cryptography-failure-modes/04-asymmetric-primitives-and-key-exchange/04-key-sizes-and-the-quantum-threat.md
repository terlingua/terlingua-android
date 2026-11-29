---
title: "Key Sizes and the Quantum Threat"
questions:
  - id: "rsa-2048-strength"
    type: "single"
    prompt: "According to the equivalences in NIST SP 800-57 Part 1, what security strength does RSA-2048 provide, and what modulus size gives 128-bit strength?"
    explanation: |-
      RSA's security is not its modulus length: the best factoring algorithm (the general number field sieve) is subexponential, so a 2048-bit modulus resists about as well as a 112-bit symmetric key. SP 800-57 Part 1 Rev. 5 lists RSA and finite-field DH at 2048 bits for 112-bit strength, 3072 for 128, 7680 for 192 and 15360 for 256.

      "2048 bits" confuses modulus length with security strength.

      "128 bits; 2048 is enough" is a common rounding; 2048 maps to 112, which is why long-lived protection is often specified at 3072.

      "1024 bits; 256-bit modulus" halves things as for elliptic curves or hashes. A 1024-bit RSA modulus offers only about 80 bits and is disallowed; a 256-bit modulus is factored in seconds.

      Elliptic curves scale differently: a 256-bit curve (P-256, Curve25519) gives about 128 bits because the best attacks on the discrete logarithm there cost about the square root of the group size.
    options:
      - text: "2048 bits; any modulus over 128 bits gives 128"
      - text: "128 bits; 2048 bits is already enough"
      - text: "112 bits; a 3072-bit modulus gives 128"
        correct: true
      - text: "1024 bits; a 256-bit modulus gives 128"
  - id: "parallel-grover"
    type: "single"
    prompt: "Grover's algorithm searches N keys in about √N sequential iterations. If an attacker splits an AES-128 key search across 2^20 quantum computers, each searching its own share of the key space, how many iterations does each machine need?"
    explanation: |-
      Each machine searches N/k = 2^128 / 2^20 = 2^108 keys, which takes √(2^108) = 2^54 Grover iterations. Parallelism helps Grover only by the square root of the machine count: 2^20 machines cut the time by 2^10 relative to one machine's 2^64.

      "About 2^44" divides 2^64 by 2^20, assuming linear speedup as in classical brute force.

      "About 2^64" is the single-machine figure.

      "About 2^32" applies the square root twice.

      Each Grover iteration is a full quantum AES evaluation, run sequentially without error, so even 2^54 iterations per machine is far beyond foreseeable hardware. This is why NIST treats AES-128 as the baseline for its lowest post-quantum security category, and AES-256 as a comfortable margin.
    options:
      - text: "About 2^44"
      - text: "About 2^64"
      - text: "About 2^32"
      - text: "About 2^54"
        correct: true
  - id: "what-shor-breaks"
    type: "multiple"
    prompt: "A cryptographically relevant quantum computer running Shor's algorithm would break which of these, at any practical key size? Select all that apply."
    explanation: |-
      Shor's algorithm solves integer factoring and discrete logarithms (in finite fields and on elliptic curves) in polynomial time. RSA rests on factoring; Diffie-Hellman, ECDH, X25519, ECDSA and EdDSA rest on discrete logarithms. Larger keys raise the cost only polynomially, so no classical key size survives.

      "AES-256" is attacked only by Grover's generic square-root search, which leaves about 128 bits of security.

      "HMAC-SHA256" likewise faces only generic quantum speedups; its key and output sizes keep it secure.

      The consequence: symmetric cryptography needs at most larger keys, while all of today's deployed public-key cryptography needs replacing (ML-KEM, ML-DSA, SLH-DSA).
    options:
      - text: "RSA encryption and signatures"
        correct: true
      - text: "ECDH and X25519 key agreement"
        correct: true
      - text: "ECDSA and Ed25519 signatures"
        correct: true
      - text: "AES-256 encryption"
      - text: "HMAC-SHA256 message authentication"
  - id: "harvest-now-triage"
    type: "single"
    prompt: "Under a \"harvest now, decrypt later\" threat model, which system should move to post-quantum (hybrid) key exchange first?"
    explanation: |-
      "Harvest now, decrypt later" means an adversary records encrypted traffic today and decrypts it once a quantum computer can break the key exchange. Data is exposed if its confidentiality lifetime extends past the arrival of such a computer, so key exchange protecting long-lived secrets is the first priority. Hybrid key exchange (for example X25519MLKEM768) protects recorded sessions while keeping classical security in case the new algorithm has flaws.

      "Code signing for nightly builds" uses signatures, which an attacker can only forge *after* a quantum computer exists; short-lived artifacts lose nothing to recording. (Long-lived roots of trust and firmware keys are a different story.)

      "HMAC-SHA256" is symmetric and not threatened by Shor.

      "AES-256-GCM backups" are symmetric too; what matters is how the AES key was distributed or wrapped, not the AES encryption itself.
    options:
      - text: "Code signing for nightly builds kept for 30 days"
      - text: "TLS for data that must stay confidential for 15 years"
        correct: true
      - text: "HMAC-SHA256 signatures on webhook payloads"
      - text: "AES-256-GCM encryption of database backups"
  - id: "p256-versus-rsa3072"
    type: "single"
    prompt: "A reviewer objects that ECDSA P-256 is weaker than RSA-3072 because 256 is much less than 3072. Is the objection right?"
    explanation: |-
      Key length means different things for different problems. The best attacks on elliptic-curve discrete logarithms cost about √(group order) ≈ 2^128 for a 256-bit curve, while factoring a 3072-bit modulus also costs about 2^128 with the number field sieve. SP 800-57 lists both at 128 bits. The curve's public key is 64 bytes (two 32-byte coordinates) versus a 384-byte RSA modulus, and its signatures are 64 bytes versus 384.

      "Strength scales with key length" holds within one algorithm family, not across families.

      "Only for constrained devices" is a misconception; elliptic curves secure most TLS handshakes.

      "P-256 is stronger, at 256 bits" applies the symmetric-key rule to a curve; generic attacks take the square root.
    options:
      - text: "Yes; strength scales with key length, so RSA-3072 is far stronger"
      - text: "Yes; elliptic curves are only for constrained devices"
      - text: "No; both target 128-bit strength, with much smaller curve keys"
        correct: true
      - text: "No; P-256 is stronger, at 256-bit security strength"
  - id: "pq-replacement-mapping"
    type: "single"
    prompt: "A team planning its post-quantum migration asks which new NIST algorithms replace which current ones. Which mapping is correct?"
    explanation: |-
      The names say what they do. ML-KEM is a Module-Lattice-based Key-Encapsulation Mechanism (FIPS 203): it establishes shared secrets, the job of ECDH, DH and RSA key transport. ML-DSA is a Module-Lattice-based Digital Signature Algorithm (FIPS 204): it signs, the job of ECDSA, EdDSA and RSA signatures. SLH-DSA (FIPS 205) is a hash-based signature alternative with different trade-offs (small keys, large signatures, conservative assumptions).

      "ML-DSA replaces ECDH" swaps the roles: a signature scheme cannot establish a shared secret.

      "ML-KEM replaces AES; ML-DSA replaces SHA-256" confuses public-key with symmetric primitives, which Shor does not break.

      "Elliptic-curve schemes are already quantum-safe" is false; Shor breaks elliptic-curve discrete logarithms as well as factoring.
    options:
      - text: "ML-DSA replaces ECDH key agreement; ML-KEM replaces ECDSA and RSA signatures"
      - text: "ML-KEM replaces AES encryption; ML-DSA replaces SHA-256 hashing"
      - text: "Both replace RSA only, since elliptic-curve schemes are already quantum-safe"
      - text: "ML-KEM takes over key exchange; ML-DSA takes over signatures"
        correct: true
---
## Learning objectives

- Read security-strength equivalences for symmetric, RSA/DH and elliptic-curve keys.
- Compute Grover's effect on symmetric keys, including parallel search.
- Explain why Shor's algorithm breaks all deployed public-key cryptography.
- Prioritize migration with the "harvest now, decrypt later" threat model.

## The invariant

**Security strength** is the base-2 logarithm of the work needed to break a primitive with the best known attack. It is the only fair way to compare algorithms, because "key length" measures different things in different families. NIST SP 800-57 Part 1 Rev. 5 gives the standard equivalences:

| Strength | Symmetric | RSA / finite-field DH modulus | Elliptic-curve key | Hash (collision) |
|---|---|---|---|---|
| 112 | (3TDEA, retired) | 2048 | 224–255 bits | SHA-224 |
| 128 | AES-128 | 3072 | 256–383 bits (P-256, Curve25519) | SHA-256 |
| 192 | AES-192 | 7680 | 384–511 bits (P-384) | SHA-384 |
| 256 | AES-256 | 15360 | 512+ bits (P-521) | SHA-512 |

Factoring and finite-field discrete logs fall to subexponential algorithms, so RSA moduli must grow fast; elliptic-curve logs cost about the square root of the group size, so a 256-bit curve gives 128 bits. A system's strength is that of its weakest component: AES-256 data keys wrapped with RSA-2048 are a 112-bit system.

**Quantum computers change two lines of this table differently.**

- **Grover's algorithm** finds a key among N in about √N sequential quantum evaluations. AES-128 drops to about 2^64 iterations, AES-256 to 2^128. Parallelism helps only with the square root of the machine count, and each iteration is a deep fault-tolerant circuit, so symmetric primitives survive with at most a move to 256-bit keys. Hash collision search gains even less in practice.
- **Shor's algorithm** factors integers and computes discrete logarithms in polynomial time. RSA, DH, ECDH, X25519, ECDSA and EdDSA fall at every practical key size. Larger keys do not help.

No cryptographically relevant quantum computer is publicly known. The danger today is **harvest now, decrypt later**: traffic protected by classical key exchange can be recorded now and decrypted when one exists. Data whose confidentiality must outlast that date is already at risk, so key exchange migrates first, usually as a **hybrid** of a classical and a post-quantum algorithm so that a flaw in the new algorithm does not lose classical security. Signatures are less urgent: forging requires the quantum computer to exist at signing time, except for long-lived keys such as roots of trust and firmware-signing keys.

## Worked example

The square-root effect of Grover's algorithm, including parallel search:

```python
import math

def grover_iterations(key_bits: int, machines_log2: int = 0) -> float:
    per_machine = key_bits - machines_log2          # each machine searches N / k keys
    return per_machine / 2                          # sqrt, in log2 terms

for bits in (128, 256):
    print(f"AES-{bits}: classical 2^{bits}, Grover 2^{grover_iterations(bits):.0f}, "
          f"Grover on 2^20 machines 2^{grover_iterations(bits, 20):.0f} each")
```

Output:

```bash
AES-128: classical 2^128, Grover 2^64, Grover on 2^20 machines 2^54 each
AES-256: classical 2^256, Grover 2^128, Grover on 2^20 machines 2^118 each
```

A million quantum machines save only a factor of a thousand against AES-128, and AES-256 stays at 2^118 per machine. Against RSA and elliptic curves there is no such arithmetic: Shor's algorithm needs only a large enough, reliable enough machine.

## Where this shows up today

As of November 2026, NIST has published FIPS 203 (ML-KEM), FIPS 204 (ML-DSA) and FIPS 205 (SLH-DSA) (August 2024), and its final IR 8547 (October 2026) deprecates quantum-vulnerable signatures and key establishment after 2030 and disallows them after 2035. FN-DSA (planned FIPS 206) is not yet final, HQC is being standardized as a second KEM, and RFC 10024 defines hybrid ML-KEM groups for TLS 1.3.

## Pitfalls checklist

- Comparing key lengths across algorithm families ("RSA-2048 beats AES-256").
- Protecting long-lived data with AES-256 keys wrapped or exchanged by RSA-2048 or classical ECDH alone.
- Assuming that larger RSA or elliptic-curve keys defend against quantum attacks.
- Replacing classical key exchange outright with a new algorithm instead of a hybrid.
- Ignoring crypto-agility: algorithm names hard-coded in formats and protocols with no version field.

## Key takeaways

- Compare primitives by security strength, not key length: RSA-2048 ≈ 112 bits, RSA-3072 ≈ P-256 ≈ AES-128 ≈ 128 bits.
- Grover halves symmetric security at most; AES-256 and SHA-256-based MACs remain sound.
- Shor breaks all deployed public-key cryptography; key exchange for long-lived secrets is the first to migrate.
- Use instead: hybrid ML-KEM key exchange now, ML-DSA or SLH-DSA signatures as ecosystems support them, and 256-bit symmetric keys for long-term data.

## Sources

- NIST SP 800-57 Part 1 Rev. 5, *Recommendation for Key Management: Part 1 – General*, 2020 (security-strength tables).
- NIST FIPS 203, 204 and 205, August 2024; NIST IR 8547, *Transition to Post-Quantum Cryptography Standards*, October 2026.
- P. Shor, "Polynomial-Time Algorithms for Prime Factorization and Discrete Logarithms on a Quantum Computer", SIAM Journal on Computing, 1997.
- L. Grover, "A Fast Quantum Mechanical Algorithm for Database Search", STOC 1996.
- RFC 10024, *Post-Quantum Traditional (PQ/T) Hybrid Key Agreement Mechanisms for TLS 1.3*, August 2026.
