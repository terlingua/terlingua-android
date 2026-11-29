---
title: "Salts, Peppers and Precomputation"
questions:
  - id: "salted-versus-unsalted-cost"
    type: "single"
    prompt: "A leaked table holds 10^6 users' password hashes. An attacker wants to try a 10^9-word guess list against every user. How many hash computations does that take if the hashes are unsalted, and if each user has a unique random salt?"
    explanation: |-
      Unsalted, every user's hash is H(password), so the attacker hashes each guess once and looks the result up in a hash table of all 10^6 stored values: 10^9 computations test every user. With unique salts, H(salt_i ‖ guess) differs per user, so each guess must be hashed separately for each user: 10^9 × 10^6 = 10^15 computations. The salt multiplies the attacker's total work by the number of users and kills precomputed tables.

      "10^9 in both cases" is right for *one* user (the previous section's point) but wrong for the whole table.

      "10^15 in both cases" ignores the lookup trick that makes unsalted tables cheap.

      "10^12 salted" multiplies by 10^3 instead of 10^6.
    options:
      - text: "10^9 unsalted, but 10^15 salted"
        correct: true
      - text: "10^9 in both cases, since the salt is stored"
      - text: "10^15 in both cases, one per user and guess"
      - text: "10^9 unsalted, but 10^12 salted"
  - id: "salt-secrecy"
    type: "single"
    prompt: "A developer proposes encrypting the salt column so that attackers who steal the database cannot see the salts. What is the right assessment?"
    explanation: |-
      A salt's job is to make each stored hash unique, so that precomputation and one-guess-for-all-users attacks fail. Both effects come from uniqueness and unpredictability, which a 16-byte CSPRNG salt provides whether or not the attacker reads it. Password-hash formats (bcrypt, Argon2's PHC strings) store the salt in clear inside the hash string.

      "Lets the attacker reverse the hash" is false: knowing the salt still leaves the attacker guessing passwords one hash at a time.

      "Rainbow tables work again" is false; tables would have to be built per salt, which is the same as brute-forcing each user.

      "Makes every hash identical" is nonsense; encryption of salts would not change the hashes at all.

      A secret value that does add protection when the database alone leaks is a pepper, which is stored *outside* the database.
    options:
      - text: "Essential; a visible salt lets the attacker reverse the hash"
      - text: "Unnecessary; salts must be unique and random, not secret"
        correct: true
      - text: "Essential; without it, rainbow tables work again"
      - text: "Harmful; encrypted salts make every password hash identical"
  - id: "global-constant-salt"
    type: "single"
    prompt: "A service hashes passwords as `Argon2id(password, salt = \"S3cr3tSalt!\")`, with that one salt in its configuration file for all users. What is the flaw?"
    explanation: |-
      A salt shared by all users is a single, site-wide parameter. Users with the same password have identical hashes, visible at a glance in a leak, and the attacker hashes each guess once and compares it with every row, so the multiplicative benefit of salting is lost. Once the configuration leaks, a table for this site's salt can even be built ahead of time. Argon2id's cost still slows each guess, but the attacker's total work is divided by the number of users.

      "Too short" misses the issue: any constant value fails the same way.

      "Argon2id must not be combined with a salt" is false; Argon2 requires a salt (at least 8 bytes, 16 recommended).

      "Fine because Argon2id is slow" ignores the shared-work problem.

      Fix: a fresh 16-byte random salt per user and per password change, stored with the hash.
    options:
      - text: "The salt is too short; 32 characters would make it safe"
      - text: "Argon2id must not be combined with any salt at all"
      - text: "Equal passwords share hashes; one guess tests every user"
        correct: true
      - text: "Nothing; a constant salt is fine because Argon2id is slow"
  - id: "username-as-salt"
    type: "single"
    prompt: "A legacy system uses each user's username as the salt: `hash = SlowHash(password, salt = username)`. What is the weakness?"
    explanation: |-
      Uniqueness within one database is not enough; salts should be unpredictable and unique across systems and over time. Usernames are known in advance and repeat everywhere: an attacker can precompute hashes of common passwords for `admin`, `root` or a target's known username before any breach, and the same user with the same password has the same hash on every site that uses this scheme and after a password reset to an old password.

      "Salts must be kept secret" is false; secrecy is not the requirement (see the salt-secrecy question).

      "Too long, so the password is truncated" invents a mechanism; salts are a separate input.

      "Usernames are unique, which is all a salt must be" overlooks predictability and cross-system reuse.

      Fix: a random 16-byte salt from a CSPRNG, regenerated whenever the password changes.
    options:
      - text: "Usernames are public, and salts must be kept secret to work"
      - text: "Usernames are too long, so the hash truncates the password"
      - text: "Nothing; usernames are unique, which is all a salt must be"
      - text: "Predictable salts let tables for `admin` be built in advance"
        correct: true
  - id: "pepper-limits"
    type: "multiple"
    prompt: "A service adds a pepper: a secret key held in a secrets vault and applied with HMAC to each stored password hash. What are the pepper's limits? Select all that apply."
    explanation: |-
      A pepper protects against a leak of the database alone: without the pepper, the stolen values cannot be tested at all. Its limits follow from its being one shared secret:

      - An attacker on the application server (or with the vault credentials) has the pepper too, and is back to attacking the salted slow hash.
      - Because the original password is needed to recompute a peppered hash, changing the pepper means rehashing at each user's next login, or forcing resets; versioned peppers ease this.
      - If the pepper is lost, no stored record can ever be verified again.

      "Makes per-user salts unnecessary" is false; a pepper is shared by all users, so without salts equal passwords would still give equal hashes.

      "Makes a fast hash safe" is false; once the pepper leaks with the server, a fast hash offers no per-guess cost. Peppers are added on top of a proper password hash.
    options:
      - text: "Rotating it requires each password, so users rehash at login or reset"
        correct: true
      - text: "Losing it makes every stored password unverifiable"
        correct: true
      - text: "It makes per-user salts unnecessary"
      - text: "It makes a fast hash such as SHA-256 safe to use"
      - text: "It does not help if the application server that uses it is compromised"
        correct: true
  - id: "short-salt-collisions"
    type: "single"
    prompt: "A system gives each of 1,000,000 users a random 32-bit salt. About how many pairs of users share a salt?"
    explanation: |-
      The expected number of colliding pairs is (number of pairs) / (number of salts) = n(n − 1)/2 / N.

      - n(n − 1)/2 = 10^6 × (10^6 − 1) / 2 ≈ 5 × 10^11 pairs.
      - N = 2^32 = 4.295 × 10^9.
      - 5 × 10^11 / 4.295 × 10^9 ≈ 116.

      Users sharing a salt also share a hash for equal passwords, so the birthday effect quietly reopens shared-work attacks. With 128-bit salts the expected count is about 10^-27.

      "None" compares n with N instead of n² with N.

      "About 1 pair" guesses the birthday threshold without computing it.

      "About 500,000 pairs" would mean half the users collide, which needs far more users per salt.
    options:
      - text: "None, since 2^32 salts far exceed a million users"
      - text: "About 116 pairs"
        correct: true
      - text: "About 1 pair"
      - text: "About 500,000 pairs"
---
## Learning objectives

- Quantify what per-user salts do to an attacker's total work.
- Explain why salts must be unique and unpredictable but need not be secret.
- Describe rainbow tables and why salts defeat them.
- Use peppers correctly and know their limits.

## The invariant

Without salts, H(password) is the same for every user and every site that uses H. That enables two kinds of shared work:

- **One guess, all users.** The attacker hashes each candidate once and looks it up among all stolen hashes. Common passwords fall for everyone at once, and identical hashes reveal which users share a password.
- **Precomputation.** Hashes of common passwords can be computed before any breach. **Rainbow tables** are a time-memory trade-off that stores chains of hash computations compactly, letting attackers cover large password spaces with modest storage. Public tables for unsalted MD5, SHA-1 and NTLM have existed for decades.

A **salt** is a random value generated per user (and per password change), stored next to the hash, and mixed into the hash input. It defeats both forms of shared work: each user's hash function is effectively different, so each guess must be hashed per user, and no table can be built before the salt is known. The requirements are:

- **Unique**: 16 random bytes from a CSPRNG make collisions negligible; short salts collide by the birthday bound.
- **Unpredictable**: usernames, emails and user IDs are known in advance and repeat across systems.
- **Not secret**: the salt is stored in clear, often inside the hash string.

A **pepper** is different: one secret key for the whole system, kept outside the database (vault, HSM) and applied before hashing or, more commonly, as an HMAC over the stored hash. It protects against a database-only leak (SQL injection, a stolen backup) because the stolen values cannot be tested without it. It does not help when the application server is compromised, it complicates rotation because recomputation needs each user's password, and losing it locks everyone out. Peppers are an addition to salted slow hashing, never a replacement.

## Worked example

Unsalted equal passwords collide; salted ones do not; a post-hashing pepper adds a vault-held key:

```python
import hashlib, hmac, os

users = {"ana": "summer2026", "ben": "summer2026", "cy": "x7#Lq9!vR2"}

unsalted = {u: hashlib.sha256(p.encode()).hexdigest() for u, p in users.items()}
print("unsalted equal:", unsalted["ana"] == unsalted["ben"])

def scrypt_hash(password: str, salt: bytes) -> bytes:
    return hashlib.scrypt(password.encode(), salt=salt, n=2**14, r=8, p=1, dklen=32)

salted = {u: (s := os.urandom(16), scrypt_hash(p, s)) for u, p in users.items()}
print("salted equal:  ", salted["ana"][1] == salted["ben"][1])

pepper = os.urandom(32)                       # kept in a secrets vault, not in the DB
def peppered(stored: bytes) -> bytes:         # post-hashing pepper: HMAC over the hash
    return hmac.new(pepper, stored, hashlib.sha256).digest()

salt, h = salted["cy"]
record = peppered(h)
print("verify cy:     ", hmac.compare_digest(record, peppered(scrypt_hash("x7#Lq9!vR2", salt))))
```

Output:

```bash
unsalted equal: True
salted equal:   False
verify cy:      True
```

The scrypt cost here (N = 2^14) is kept small so the example runs quickly; production parameters are covered in the next section.

## Where this shows up today

As of November 2026, the OWASP Password Storage Cheat Sheet describes both pre-hashing and post-hashing (HMAC) peppers, recommends storing the pepper in a secrets vault or HSM, and notes that a compromised pepper can only be replaced by having users reset their passwords.

## Pitfalls checklist

- One salt for all users, or a salt hard-coded in configuration.
- Using usernames, emails or user IDs as salts.
- Reusing a user's salt when the password changes.
- Storing the pepper in the same database, or in source control next to the code.
- Treating a pepper as permission to use a fast hash.

## Key takeaways

- Unique random salts multiply an attacker's total work by the number of users and defeat precomputation.
- Salts must be unique and unpredictable; they need not be secret.
- A pepper protects against database-only leaks but not against server compromise, and it is hard to rotate.
- Use instead of ad-hoc schemes: a password-hashing library that generates 16-byte salts and stores them in the hash string.

## Sources

- R. Morris, K. Thompson, "Password Security: A Case History", Communications of the ACM, 1979.
- P. Oechslin, "Making a Faster Cryptanalytic Time-Memory Trade-Off" (rainbow tables), CRYPTO 2003.
- OWASP Cheat Sheet Series, *Password Storage Cheat Sheet* (read November 2026).
- RFC 9106, *Argon2* (salt length recommendations).
