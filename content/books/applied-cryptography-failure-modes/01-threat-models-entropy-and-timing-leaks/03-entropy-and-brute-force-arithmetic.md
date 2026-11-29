---
title: "Entropy and Brute-Force Arithmetic"
questions:
  - id: "exhaust-2-to-80"
    type: "single"
    prompt: "An attacker can test 10^12 keys per second. Roughly how long does it take to try every key in a space of 2^80?"
    explanation: |-
      Divide the work by the rate, then convert seconds to years.

      - 2^80 = 1.209 × 10^24 keys.
      - 1.209 × 10^24 / 10^12 per second = 1.209 × 10^12 seconds.
      - One year is 365.25 × 86,400 = 3.156 × 10^7 seconds, so 1.209 × 10^12 / 3.156 × 10^7 = 38,308 years.

      "About 38 years" is off by a factor of 1,000, the usual slip when converting 10^24 to 10^21.

      "About 14 days" is what a million such machines achieve together (38,308 / 10^6 years = 0.038 years = 14 days). That is the real lesson of 80-bit keys: well-funded attackers parallelize, which is why 80 bits is no longer an acceptable security level.

      "About 1.2 × 10^12 years" forgets to convert seconds to years.
    options:
      - text: "About 38,000 years"
        correct: true
      - text: "About 38 years"
      - text: "About 14 days"
      - text: "About 1.2 × 10^12 years"
  - id: "expected-versus-worst-case"
    type: "single"
    prompt: "A key is drawn uniformly from 2^40 values. On average, how many guesses does exhaustive search need, and how does that change the bit-security figure?"
    explanation: |-
      With the key uniformly placed in a random search order, it is equally likely to be found at any step, so the expected number of guesses is (2^40 + 1) / 2 ≈ 2^39. Halving the work subtracts one bit: log2(2^39) = 39. Bit-security statements usually quote the worst case (2^n) because the factor of two does not matter at these scales.

      "2^20, the square root" is the birthday bound, which applies to finding *collisions*, not to finding one specific key.

      "2^40 on average" is the worst case, not the mean.

      "2^38 by symmetry" invents a shortcut. A good cipher has no symmetry that lets an attacker skip keys; if it did, that would be a cryptanalytic break, not brute force.
    options:
      - text: "2^20, the square root of the key space"
      - text: "2^39 on average, which lowers the figure by just one bit"
        correct: true
      - text: "2^40 on average, the same as the worst case"
      - text: "2^38, because half the keys can be skipped by symmetry"
  - id: "random-password-entropy"
    type: "single"
    prompt: "A password manager generates 10-character passwords, each character drawn uniformly by a CSPRNG from the 62 characters `A-Z`, `a-z` and `0-9`. How much entropy does a password have?"
    explanation: |-
      Each character contributes log2(62) = 5.954 bits, and independent characters add: 10 × 5.954 = 59.54 bits. Equivalently log2(62^10) = log2(8.39 × 10^17) = 59.54.

      "About 5.95 bits" is a single character.

      "About 80 bits" counts 8 bits per character, the storage size of an ASCII byte, not the uncertainty of a character drawn from 62 symbols.

      "About 65.5 bits" uses 11 characters' worth (11 × 5.954) or, equivalently, a 94-symbol alphabet for 10 characters (10 × log2(94) = 65.5); neither matches the stated rule.

      These figures hold only for machine-generated passwords. Human-chosen passwords of the same length have far less entropy, because people pick from a tiny, predictable part of the space.
    options:
      - text: "About 5.95 bits"
      - text: "About 80 bits"
      - text: "About 59.5 bits"
        correct: true
      - text: "About 65.5 bits"
  - id: "pin-derived-aes-key"
    type: "single"
    prompt: "An app encrypts a local file with AES-256 using `key = SHA256(pin)`, where `pin` is the user's 6-digit PIN. What is the flaw?"
    explanation: |-
      A key's strength is the entropy of whatever it was derived from. Hashing a 6-digit PIN produces a 256-bit string, but there are only 10^6 possible strings: log2(10^6) = 19.93 bits. An attacker who copies the file computes SHA-256 for every PIN and tries each key, a few seconds of work.

      "Replace AES-256 with AES-128" changes the cipher but not the 20-bit input; the attack cost is unchanged.

      "SHA-256 can be inverted" is wrong: hashes are not inverted here, they are *enumerated*. The attacker runs SHA-256 forward on every candidate PIN.

      "Hex-encode the key" is an encoding detail with no security effect.

      The fix is a key that does not come from the PIN alone: a random 256-bit key stored in the platform keystore (which can gate use on the PIN with hardware rate limiting), or, when a password must be the source, a memory-hard password KDF (chapter 5), accepting that a short PIN stays weak offline.
    options:
      - text: "SHA-256 is fine, but AES-256 should be replaced with AES-128 for speed"
      - text: "SHA-256 can be inverted for short inputs, so the PIN is decrypted from the key"
      - text: "The key must be hex-encoded before it is passed to AES"
      - text: "The key has only about 20 bits of entropy, so an attacker tries all 10^6 PINs"
        correct: true
  - id: "multi-target-cost"
    type: "single"
    prompt: "An attacker holds known plaintext and ciphertext encrypted under each of 2^20 independent random 128-bit keys and wants to recover any one of the keys. About how much brute-force work is that?"
    explanation: |-
      Each trial key can be checked against all 2^20 targets at once (look up the trial ciphertext in a table of the targets). Each trial then succeeds with probability 2^20 / 2^128 = 2^-108, so about 2^108 trials are needed to hit some key. Security against "break any one of many" degrades by log2(number of targets) bits.

      "About 2^128" is the single-target cost; it ignores that one trial tests every target.

      "About 2^148" multiplies instead of dividing: the attacker wants *any* key, not all of them.

      "About 2^64 by the birthday bound" misapplies collision search; the attacker is not looking for two equal values among their own guesses.

      This is one reason 256-bit keys are used where many keys are in play over a long time: 2^256 / 2^20 still leaves 2^236.
    options:
      - text: "About 2^108 trial encryptions"
        correct: true
      - text: "About 2^128, since every key is independent"
      - text: "About 2^148, since there are more keys to find"
      - text: "About 2^64, by the birthday bound"
  - id: "encoding-versus-entropy"
    type: "single"
    prompt: "A token is 16 bytes from a CSPRNG. Hex encoding gives 32 characters; base64url without padding gives 22 characters. How much entropy does each string carry?"
    explanation: |-
      Encodings are reversible relabelings of the same bytes: no information is added or lost. Sixteen random bytes are 16 × 8 = 128 bits whether written as 32 hex digits (4 bits each, 32 × 4 = 128) or 22 base64url characters (the 22nd character carries only 2 meaningful bits: 21 × 6 + 2 = 128).

      "256 bits in hex" counts characters instead of the underlying bytes.

      "132 bits in base64url" assumes the final character's 6 bit positions are all random, but 4 of them are fixed padding bits.

      "Less than 128 bits" is false for standard encodings; they are lossless and decode to the original bytes.
    options:
      - text: "256 bits in hex, because it has twice as many characters"
      - text: "128 bits in both encodings"
        correct: true
      - text: "128 bits in hex but 132 bits in base64url, at 6 bits per character"
      - text: "Less than 128 bits, because encoding loses some information"
---
## Learning objectives

- Convert a key or password space into bits and bits into attack time.
- Distinguish worst-case, expected and multi-target brute-force cost.
- Explain why derived keys are only as strong as their input.
- Separate entropy from length and encoding.

## The invariant

**Bit security.** A secret drawn uniformly from N values has log2(N) bits of entropy. Exhaustive search needs N guesses in the worst case and about N/2 on average, so a k-bit secret gives roughly k bits of security against brute force. Every added bit doubles the work, which is why a few bits change the answer from "minutes" to "never".

**The weakest input wins.** Derivation does not create entropy. A 256-bit key hashed from a 6-digit PIN has 20 bits; a 64-bit token from a PRNG seeded by the time has 16. The security of a system is the minimum over the secrets an attacker can attack independently: the key, what the key was derived from, and how the key is stored.

**Length is not entropy.** A password's length, a token's character count and a key's byte size describe storage. Entropy describes the size of the space the value was *chosen* from, assuming the attacker knows the generation rule.

**Scale.** Attack costs are compared to physical budgets rather than to one computer. With 10^12 guesses per second (a large GPU cluster on a cheap primitive), 2^80 takes about 38,000 years on one such cluster, and only two weeks on a million. With 10^21 per second, roughly the rate at which the Bitcoin network computes SHA-256, 2^80 takes about 20 minutes, while 2^128 takes about 10^10 years, and 2^256 is 2^128 times harder still. That gap is why 128 bits is the usual floor for symmetric keys and why 80 bits is no longer used.

**Many targets.** When an attacker can test each guess against many keys, the cost to break *some* key drops by log2(number of keys). Systems with millions of keys over decades therefore prefer 256-bit keys, which also keep a large margin against quantum search (chapter 4).

## Worked example

Brute-force time for several spaces, at a fixed attacker rate:

```python
import math

YEAR = 365.25 * 86400
RATE = 1e12  # guesses per second

for label, bits in [("6-digit PIN", math.log2(10**6)),
                    ("10 random alphanumerics", 10 * math.log2(62)),
                    ("80-bit key", 80),
                    ("128-bit key", 128)]:
    seconds = 2**bits / RATE
    print(f"{label:24} {bits:6.1f} bits  {seconds:9.3g} s  {seconds / YEAR:9.3g} years")
```

Output:

```bash
6-digit PIN                19.9 bits      1e-06 s   3.17e-14 years
10 random alphanumerics    59.5 bits   8.39e+05 s     0.0266 years
80-bit key                 80.0 bits   1.21e+12 s   3.83e+04 years
128-bit key               128.0 bits    3.4e+26 s   1.08e+19 years
```

The 10-character random password falls in under ten days to this attacker; the 128-bit key would take about 10^19 years.

## Where this shows up today

As of November 2026, the Bitcoin network computes about 10^21 double-SHA-256 hashes per second (Hashrate Index reported a 30-day average near 1,030 EH/s in mid-November). That is the largest public hashing effort and a useful yardstick: about 2^70 per second, which finishes 2^80 in minutes and leaves 2^128 out of reach.

## Pitfalls checklist

- Quoting key length ("AES-256") while the key is derived from a PIN, passphrase or timestamp.
- Counting password strength by length and character classes instead of by how it was generated.
- Forgetting that attackers parallelize and that budgets grow every year.
- Ignoring multi-target attacks when a system issues millions of keys or tokens.
- Treating hex or base64 length as a measure of strength.

## Key takeaways

- k bits of entropy means about 2^k work; each bit doubles it.
- A derived secret is never stronger than its input.
- Use 128 bits of entropy as the minimum for keys and tokens, and 256-bit keys where many keys live long.
- Encoding changes length, not entropy.
- Use instead: keys and tokens straight from a CSPRNG; when a human secret must be the source, a slow password KDF.

## Sources

- N. Ferguson, B. Schneier, T. Kohno, *Cryptography Engineering*, Wiley, 2010.
- J.-P. Aumasson, *Serious Cryptography*, No Starch Press (chapter on security levels).
- NIST SP 800-57 Part 1 Rev. 5, *Recommendation for Key Management*, 2020.
- Hashrate Index, "Hashrate Index Roundup (November 16, 2026)".
