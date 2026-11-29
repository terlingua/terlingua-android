---
title: "Why Fast Hashes Fail for Passwords"
questions:
  - id: "fast-hash-crack-time"
    type: "single"
    prompt: "A leaked table stores `SHA-256(salt ‖ password)` with per-user salts. One user's password is 8 characters drawn from lowercase letters and digits. An attacker tests 10^10 SHA-256 guesses per second on one GPU. How long does exhausting that user's space take?"
    explanation: |-
      The space has 36 symbols per position and 8 positions: 36^8 = 2,821,109,907,456 ≈ 2.82 × 10^12 candidates. At 10^10 guesses per second: 2.82 × 10^12 / 10^10 = 282 seconds ≈ 4.7 minutes. The salt is stored next to the hash, so it costs the attacker nothing for a single user.

      "About 3.5 days" uses 10^7 guesses per second, a CPU-scale rate.

      "About 89 years" divides by 1,000 guesses per second (2.82 × 10^9 seconds), a slow-hash rate, not SHA-256 on a GPU.

      "About 0.3 seconds" divides by 10^13, a rate a single GPU does not reach for SHA-256.

      Fast hashes are designed to be fast, which is exactly wrong for passwords: the defender hashes once per login, the attacker billions of times per second.
    options:
      - text: "About 3.5 days"
      - text: "About 89 years"
      - text: "About 0.3 seconds"
      - text: "About 4.7 minutes"
        correct: true
  - id: "slow-hash-crack-time"
    type: "single"
    prompt: "The same 8-character lowercase-and-digits space is now protected by a password hash tuned so that one guess costs 0.1 seconds of a CPU core. The attacker has 1,000 cores. How long does exhausting one user's space take?"
    explanation: |-
      Each core makes 10 guesses per second, so 1,000 cores make 10^4 guesses per second.

      - 2.82 × 10^12 / 10^4 = 2.82 × 10^8 seconds.
      - 2.82 × 10^8 / 3.156 × 10^7 seconds per year = 8.94 years.

      The attacker's rate fell from 10^10 to 10^4 guesses per second, a factor of 10^6, turning minutes into years. A memory-hard hash also stops the attacker from swapping cores for cheap GPU lanes (next sections).

      "About 4.7 minutes" is the fast-hash figure from before.

      "About 33 days" uses 10^6 guesses per second, as if each core made 1,000 guesses per second.

      "About 8,900 years" uses one core's 10 guesses per second and ignores the other 999 cores (2.82 × 10^11 seconds).

      Slow hashing does not save weak passwords forever, and common passwords are guessed first from wordlists, so strong policies and breach checks still matter.
    options:
      - text: "About 9 years"
        correct: true
      - text: "About 4.7 minutes"
      - text: "About 33 days"
      - text: "About 8,900 years"
  - id: "salt-does-not-slow"
    type: "single"
    prompt: "Why does a random per-user salt not slow down an offline attack on one specific user's password?"
    explanation: |-
      A salt is public by design: it is stored with the hash so that the server can recompute H(salt ‖ guess) at login. An attacker who steals the table has it too, and testing one guess for one user costs exactly one hash evaluation, salted or not. What salts do achieve is preventing *shared* work: precomputed tables and one guess testing many users at once (next section). The per-guess cost must come from the hash itself.

      "Too short to add entropy" misunderstands the salt's purpose; it is not meant to add entropy to the password.

      "Recover the salt by brute force" is unnecessary; the salt is in the stolen row.

      "Only works when kept secret" describes a pepper, a different mechanism with its own limits.
    options:
      - text: "Salts are too short to add meaningful entropy to the password"
      - text: "The salt is stored beside the hash, so each guess costs the same"
        correct: true
      - text: "Attackers can recover the salt from the hash by brute force"
      - text: "Salting only works when the salt is kept secret on another server"
  - id: "sha512-salt-password"
    type: "single"
    prompt: "A new service stores `SHA-512(salt + password)` with a 16-byte random salt per user. What is the flaw, and the fix?"
    explanation: |-
      The construction has a proper random salt, so precomputed tables are useless, but each guess is one fast SHA-512 call. GPUs compute billions per second, so after a breach most human-chosen passwords fall quickly. The fix is a password-hashing function with a tunable work factor, ideally memory-hard: Argon2id (RFC 9106), or scrypt or bcrypt where Argon2id is unavailable, or PBKDF2 with a high iteration count where FIPS compliance requires it. These also encode the salt and parameters in the stored string.

      "64-byte salts" changes nothing about speed; 16 random bytes already make salts unique.

      "Password first" changes the order, not the cost.

      "SHA-512 is broken; SHA-3 would fix it" misreads the problem: SHA-512 is not broken, and SHA-3 is equally fast. The issue is speed, not cryptanalysis.
    options:
      - text: "16-byte salts are too short; 64-byte salts would fix the design"
      - text: "The salt should come after the password, as in `password + salt`"
      - text: "SHA-512 is fast, so leaks are guessed at GPU speed; use Argon2id"
        correct: true
      - text: "SHA-512 is broken for passwords; SHA-3-512 would fix the design"
  - id: "reversible-password-storage"
    type: "single"
    prompt: "A support team asks to store passwords AES-encrypted so that agents can read them to users who forget them. Why is this a security failure even with a strong key?"
    explanation: |-
      Verification only needs to check a guess against a stored value; it never needs the original password. Encryption keeps the original recoverable, so the key becomes a single point of total failure: whoever compromises the application server, a backup with the key, or an insider with access recovers every password at once, including passwords reused on other sites. One-way password hashing removes that capability from everyone, including the operator. Recovery flows should reset passwords through verified channels, never reveal them.

      "Easy to reverse without the key" is false; AES with a strong key is not reversible without it.

      "Leaks their lengths" is a minor side issue (hashes have fixed length), not the core problem.

      "AES needs a salt" confuses nonces and IVs with salts; AES-GCM with a random nonce is randomized already.
    options:
      - text: "AES encryption of short strings is easy to reverse without the key"
      - text: "Encrypted passwords are larger, so the database leaks their lengths"
      - text: "AES needs a salt per password, which encryption APIs cannot accept"
      - text: "The key exposes every password, yet login never needs decryption"
        correct: true
  - id: "rate-limit-versus-slow-hash"
    type: "single"
    prompt: "The login endpoint already allows only 10 attempts per minute per account. Why is a slow password hash still required?"
    explanation: |-
      There are two attack settings. Online, the attacker submits guesses to your server, which can count, delay and block them; 10 per minute allows only about 5.3 million guesses per account per year. Offline, the attacker has a copy of the hash table (from a breach, a backup, a log) and guesses on their own hardware with no limits; there, only the cost per guess matters. Slow hashing is the control for the offline setting.

      "Reduce load on the login endpoint" is backwards: slow hashes add server load, which is the price paid.

      "Rate limits provide no protection" is false; they are the main control against online guessing.

      "Stop credential stuffing" is wrong: stuffing submits correct passwords stolen elsewhere, so per-guess cost does not matter; rate limiting, breach checks and MFA address it.
    options:
      - text: "Rate limits cover online guessing; leaked hashes are guessed offline"
        correct: true
      - text: "Slow hashes reduce load on the login endpoint during attacks"
      - text: "Rate limits can always be bypassed, so they provide no protection"
      - text: "Slow hashes stop credential-stuffing attempts from other sites"
---
## Learning objectives

- Compute offline cracking time from password space and guess rate.
- Explain why a salt does not slow a single-user attack.
- Distinguish online guessing (rate limits) from offline guessing (hash cost).
- Explain why passwords are hashed, never encrypted.

## The invariant

A password database is protected against one specific event: **the hashes leak**. Breaches, misconfigured backups, SQL injection and insiders all end with an attacker holding the stored values. From then on the attack is **offline**: no rate limit, no lockout, no logging, only the attacker's hardware against the cost of computing one guess.

That cost is the whole defense, and general-purpose hashes are built to make it tiny. SHA-256 and SHA-512 are designed for throughput; a single modern GPU evaluates them on the order of 10^10 times per second, and attackers rent many. Human-chosen passwords occupy a small, predictable space: an 8-character lowercase-and-digit password is one of 36^8 ≈ 2.8 × 10^12 strings, exhausted in under five minutes at that rate, and real attacks try wordlists, leaked passwords and mangling rules first, which is faster still.

A **salt** (random, per user, stored next to the hash) does not change that per-guess cost. It defeats precomputation and prevents one guess from testing every user at once, which matters a great deal (next section), but the attacker of one account pays the same.

The fix is a **password-hashing function**: deliberately slow and, ideally, memory-hard, with a tunable cost (PBKDF2, bcrypt, scrypt, Argon2id). If one guess costs 0.1 core-seconds instead of 10^-10 GPU-seconds, the same space takes years instead of minutes. Defenders can afford this because they hash once per login; attackers must hash once per guess.

Two related rules:

- **Never store passwords reversibly.** Encryption keeps a key that recovers every password at once; verification never needs the original.
- **Online and offline are different problems.** Rate limits, lockouts and MFA defend the login endpoint; hash cost defends the leaked table. Both are needed.

## Worked example

Time to exhaust three password spaces, with a fast salted hash on one GPU and with a tuned password hash on 1,000 CPU cores:

```python
YEAR, DAY = 365.25 * 86400, 86400

def human(seconds: float) -> str:
    if seconds < DAY:
        return f"{seconds:,.0f} s"
    if seconds < YEAR:
        return f"{seconds / DAY:,.0f} days"
    return f"{seconds / YEAR:,.3g} years"

spaces = {"8 lowercase letters": 26**8,
          "8 lowercase + digits": 36**8,
          "10 mixed case + digits": 62**10}
for name, n in spaces.items():
    fast = human(n / 1e10)     # fast salted hash, one GPU
    slow = human(n / 1e4)      # tuned password hash, 1,000 cores at 10 guesses/s
    print(f"{name:24} {fast:>14} {slow:>16}")
```

Output:

```bash
8 lowercase letters                21 s         242 days
8 lowercase + digits              282 s       8.94 years
10 mixed case + digits       2.66 years   2.66e+06 years
```

These are worst cases for random passwords. Human choices sit near the top of attackers' wordlists, so real cracking is faster, but the ratio between the columns, a factor of a million, holds.

## Where this shows up today

As of November 2026, the OWASP Password Storage Cheat Sheet lists Argon2id first, then scrypt, bcrypt for legacy systems and PBKDF2 where FIPS-140 compliance is required, and fast salted hashes remain a recurring cause of mass password exposure when breached databases are published.

## Pitfalls checklist

- Using SHA-256, SHA-512, MD5 or any general-purpose hash, salted or not, for passwords.
- Treating salt length or secrecy as a substitute for work factor.
- Storing passwords encrypted "for support" or for migration convenience.
- Relying on login rate limits as the only control.
- Logging submitted passwords in request logs, which bypasses hashing entirely.

## Key takeaways

- Password storage defends against offline guessing after a leak.
- Fast hashes let one GPU test billions of guesses per second; salts do not change that per-user cost.
- Never store passwords reversibly.
- Use instead: Argon2id (or scrypt, bcrypt, PBKDF2 where required) with per-user salts and tuned cost.

## Sources

- OWASP Cheat Sheet Series, *Password Storage Cheat Sheet* (read November 2026).
- RFC 9106, *Argon2 Memory-Hard Function for Password Hashing and Proof-of-Work Applications*, 2021.
- NIST SP 800-63B, *Digital Identity Guidelines: Authentication and Lifecycle Management* (memorized secret verifiers).
- N. Provos, D. Mazières, "A Future-Adaptable Password Scheme" (bcrypt), USENIX 1999.
