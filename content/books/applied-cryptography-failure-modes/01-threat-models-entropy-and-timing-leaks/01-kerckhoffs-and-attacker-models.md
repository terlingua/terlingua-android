---
title: "Kerckhoffs's Principle and Attacker Models"
questions:
  - id: "what-must-stay-secret"
    type: "single"
    prompt: "Under Kerckhoffs's principle, what must remain secret for a well-designed encryption system to stay secure?"
    explanation: |-
      Kerckhoffs's principle (1883) says a cipher must remain secure even if everything about the system except the key falls into the enemy's hands. Shannon restated it as "the enemy knows the system". The key is the only secret because it is the only part that is cheap to generate, easy to keep small, and possible to replace after a compromise.

      "The algorithm and the key" treats the algorithm as a second secret. Algorithms ship inside every client and are recovered by reverse engineering, so a design that depends on their secrecy fails for everyone at once.

      "The key and the library's source code" makes the same mistake one level down: source code is copied, leaked and decompiled. Widely used libraries are open source precisely so that they can be reviewed.

      "The key, the algorithm and the ciphertext format" adds a format, which an attacker learns from the first message they capture. None of these extra secrets can be rotated the way a key can.
    options:
      - text: "The algorithm and the key"
      - text: "The key and the library's source code"
      - text: "Only the key"
        correct: true
      - text: "The key, the algorithm and the ciphertext format"
  - id: "diceware-bits"
    type: "single"
    prompt: "A passphrase is four words, each chosen uniformly and independently by a CSPRNG from a published list of 7,776 words. The attacker knows the list and the rule. How much entropy does the passphrase have?"
    explanation: |-
      Entropy counts the attacker's uncertainty given full knowledge of the generation rule (Kerckhoffs again: the list is public). There are 7,776^4 equally likely passphrases.

      - log2(7,776) = 12.925 bits per word.
      - 4 × 12.925 = 51.70 bits; equivalently log2(7,776^4) = log2(3.66 × 10^15) = 51.70.

      "About 12.9 bits" is the entropy of one word only.

      "About 14.9 bits" is log2(7,776 × 4) = log2(31,104): it adds the choices instead of multiplying them.

      "About 192 bits" counts characters as if each letter were random, but the letters are fixed once the words are chosen; character counts measure length, not uncertainty.
    options:
      - text: "About 12.9 bits"
      - text: "About 14.9 bits"
      - text: "About 192 bits, counting 24 letters at 8 bits each"
      - text: "About 51.7 bits"
        correct: true
  - id: "secret-variant-bits"
    type: "single"
    prompt: "A vendor ships one of 1,024 published cipher variants, picked in secret, with a random 128-bit key. Keeping the choice secret adds how much brute-force work at best, and what is left of it once one shipped binary is reverse-engineered?"
    explanation: |-
      Secret choices add log2(number of choices) bits: log2(1,024) = 10. Even in the best case the attacker multiplies the work by 2^10 = 1,024, taking a 2^128 search to 2^138. That is small next to the key, and it is not a key: it is baked into every copy of the software.

      Once anyone extracts the variant from one binary, the 10 bits are gone for every deployment, and unlike a key the variant cannot be rotated without shipping new software.

      "1,024 bits" confuses the number of choices with their logarithm.

      "128 bits, doubling the strength" assumes a secret algorithm is as strong as a second key; it is worth only the log of the number of algorithms.

      "10 bits which remain" ignores that every build ships the algorithm to the attacker; compiling separately does not hide code from a disassembler.
    options:
      - text: "At most 10 bits, and nothing once the binary is reverse-engineered"
        correct: true
      - text: "1,024 bits, which remain after reverse engineering"
      - text: "128 bits, doubling the strength to 256 bits"
      - text: "10 bits, which remain because each build was compiled separately"
  - id: "passive-recording-goal"
    type: "single"
    prompt: "An attacker records every packet between a mobile app and its API but cannot modify, drop or inject packets. Which security goal does this capability threaten directly?"
    explanation: |-
      A passive attacker (an eavesdropper) can only observe. Observation threatens confidentiality: if the traffic is unencrypted or weakly encrypted, the attacker reads it, now or later from the recording.

      "Integrity" is violated by changing messages, which requires an active attacker who can modify packets.

      "Authenticity of the server's responses" is violated by forging or substituting messages, again an active capability (injection or man-in-the-middle).

      "Availability" is attacked by dropping, delaying or flooding traffic, which this attacker cannot do.

      Threat modeling starts by naming such capabilities explicitly, because the defenses differ: encryption answers passive attackers, while MACs, signatures and authenticated key exchange answer active ones.
    options:
      - text: "Integrity"
      - text: "Confidentiality"
        correct: true
      - text: "Authenticity of the server's responses"
      - text: "Availability"
  - id: "padding-error-oracle"
    type: "single"
    prompt: "A server decrypts any ciphertext a client submits and replies either `200 OK` or `400 Bad padding`. In attacker-model terms, what does this behaviour give an attacker?"
    explanation: |-
      In a chosen-ciphertext setting the attacker submits ciphertexts of their choice and learns something about how they decrypt. Here the attacker crafts ciphertexts and learns one bit per query (valid or invalid padding). That bit is a decryption oracle, and chapter 2 shows how such an oracle can recover whole plaintexts from CBC ciphertexts. Security definitions for encryption therefore include chosen-ciphertext attackers (IND-CCA), which authenticated encryption satisfies.

      "Chosen-plaintext" means the attacker gets plaintexts of their choice *encrypted*; here they get ciphertexts *decrypted*.

      "Known-plaintext" means the attacker holds some plaintext-ciphertext pairs; the reply strings are not plaintext of the victim's messages.

      "No capability" is the dangerous misconception: an oracle need not return plaintext. A single bit per query, repeated thousands of times, is enough.
    options:
      - text: "A chosen-plaintext capability, since the attacker picks the request"
      - text: "A known-plaintext capability, since the reply text is known"
      - text: "A decryption oracle: a chosen-ciphertext capability"
        correct: true
      - text: "No capability, because the server never returns any plaintext"
  - id: "secret-cipher-review"
    type: "multiple"
    prompt: "A design document says: \"Our proprietary XOR-and-rotate cipher is safe because the algorithm is a trade secret and the binaries are obfuscated.\" Which criticisms are valid? Select all that apply."
    explanation: |-
      The design violates Kerckhoffs's principle: its security depends on a secret that ships to every user. Three consequences follow.

      - Leaking the algorithm (by a bug report, a former employee or a disassembler) breaks every installation simultaneously, and the fix is a software release, not a key rotation.
      - Without public analysis there is no evidence of strength. XOR-and-rotate designs are typically linear or nearly so and fall to known-plaintext attacks.
      - Binaries are in the attacker's hands; obfuscation slows reading the code, it does not prevent it.

      "Obfuscation guarantees at least 128 bits" is false: obfuscation has no bit-security at all; once the code is understood it contributes nothing.

      "Export rules forbid them" names the wrong problem; the objection is technical, and modern export regimes are not why proprietary ciphers are rejected.

      The fix is to use a published, analyzed construction (for example AES-GCM or ChaCha20-Poly1305 from a maintained library) and keep only the key secret.
    options:
      - text: "Obfuscation guarantees at least 128 bits of security, so the claim is only overstated"
      - text: "Proprietary ciphers are rejected only because export rules forbid them"
      - text: "When the algorithm leaks, every customer is exposed at once and the algorithm cannot be rotated like a key"
        correct: true
      - text: "It has had no public cryptanalysis, so undiscovered structural weaknesses are likely"
        correct: true
      - text: "Anyone holding a shipped binary can recover the algorithm by reverse engineering"
        correct: true
---
## Learning objectives

- State Kerckhoffs's principle and explain why the key is the only secret.
- Classify an attacker as passive or active and by the oracle it can query.
- Map confidentiality, integrity and authenticity to the attacker capability that threatens each.
- Convert a secret choice among N options into bits of work.

## The invariant

Auguste Kerckhoffs's 1883 rules for military ciphers include the one that every modern design follows: the system must not require secrecy, and it must be able to fall into enemy hands without inconvenience. Claude Shannon put it more bluntly in 1949: *the enemy knows the system*. Everything except the key is assumed public: the algorithm, the source code, the message format, the protocol and the deployment.

The reasons are practical rather than philosophical. A key is short, generated at random, cheap to replace and easy to keep in one place. An algorithm is large, ships inside every client, and cannot be changed without a release. Secrecy that cannot be rotated is not a security property. Public algorithms are also the only ones with evidence of strength: AES and SHA-3 were chosen in open competitions, and decades of published cryptanalysis stand behind them.

A **threat model** names what the attacker can do, because each capability breaks a different property:

| Capability | Attacker type | Property at risk |
|---|---|---|
| Read traffic or stored data | Passive (eavesdropper) | Confidentiality |
| Modify, replay or inject messages | Active | Integrity, authenticity |
| Sit between parties and relay | Active (man-in-the-middle) | Every property above, plus key agreement |
| Drop or flood traffic | Active | Availability |

Attack settings are named by what the attacker learns. In a **known-plaintext** attack they hold some plaintext and ciphertext pairs. In a **chosen-plaintext** attack they can get messages of their choice encrypted (a web page that encrypts a cookie together with attacker-controlled text gives exactly that). In a **chosen-ciphertext** attack they can submit ciphertexts and learn something about the result. That "something" is an **oracle**, and it can be as small as one bit: valid or invalid, fast or slow, `200` or `400`. Modern security definitions assume the strongest setting, because real systems leak oracles by accident through error messages, timing and logs.

Strength is measured in **bits of work**: a secret drawn uniformly from N values costs about N guesses in the worst case, which is log2(N) bits. This is the only honest way to compare a key, a password, a PIN and a "secret algorithm".

The consequence for engineers is the theme of this book: do not invent primitives or protocols. Use reviewed constructions from maintained libraries, keep keys secret, and spend your effort on the parts that are yours: key management, nonce handling, verification, and the boundaries between components.

## Worked example

Bits of work for some secrets an attacker might face, computed from the size of each space:

```python
import math

spaces = {
    "secret choice among 1,024 cipher variants": 1024,
    "6-digit PIN": 10**6,
    "8 chars, lowercase letters and digits": 36**8,
    "4 Diceware words (7,776-word list)": 7776**4,
    "AES-128 key": 2**128,
}
for name, n in spaces.items():
    print(f"{math.log2(n):6.1f} bits  {name}")
```

Output:

```bash
  10.0 bits  secret choice among 1,024 cipher variants
  19.9 bits  6-digit PIN
  41.4 bits  8 chars, lowercase letters and digits
  51.7 bits  4 Diceware words (7,776-word list)
 128.0 bits  AES-128 key
```

The secret algorithm adds ten bits at most, and only until someone reads one binary. The AES key provides 2^118 times more work than the secret choice and can be rotated in seconds.

## Where this shows up today

As of November 2026, the algorithms in NIST's current standards were selected in public processes: AES (FIPS 197) through an open competition, and the post-quantum algorithms ML-KEM, ML-DSA and SLH-DSA (FIPS 203, 204 and 205, August 2024) through a multi-round public evaluation that NIST's project page documents. Proprietary "military-grade" ciphers still appear in IoT and point-of-sale products and tend to fail on first public analysis.

## Pitfalls checklist

- Treating an obfuscated binary or private repository as a security boundary.
- Writing threat models that list assets but not attacker capabilities.
- Assuming an attacker who sees no plaintext learns nothing, while error messages form an oracle.
- Counting password or token "strength" by length instead of by the size of the space it was drawn from.
- Hand-rolling a "simple" cipher for a constrained device instead of using a reviewed lightweight construction.

## Key takeaways

- Only the key is secret; assume the algorithm, code and formats are public.
- Name attacker capabilities: passive observation threatens confidentiality, active tampering threatens integrity and authenticity.
- Any distinguishable response to crafted input is an oracle, even one bit wide.
- A secret choice among N options is worth log2(N) bits, and nothing once it leaks.
- Use instead: published constructions from maintained libraries, with random keys you can rotate.

## Sources

- A. Kerckhoffs, "La cryptographie militaire", Journal des sciences militaires, 1883.
- C. E. Shannon, "Communication Theory of Secrecy Systems", Bell System Technical Journal, 1949.
- N. Ferguson, B. Schneier, T. Kohno, *Cryptography Engineering*, Wiley, 2010.
- J.-P. Aumasson, *Serious Cryptography*, No Starch Press.
- NIST, Post-Quantum Cryptography project page (csrc.nist.gov), updated October 27, 2026; FIPS 197; FIPS 203, 204, 205.
