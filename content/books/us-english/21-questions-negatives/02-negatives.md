---
title: "Negatives and double negatives"
questions:
  - id: i-dont-have-money
    prompt: "Fill the blank in standard English.\n\nI don't have ____ money."
    type: single
    options:
      - text: "any"
        correct: true
      - text: "no"
      - text: "none"
    explanation: "**any**: follows a negative word such as *not* or *never*."
  - id: i-have-money
    prompt: "Fill the blank in standard English.\n\nI have ____ money."
    type: single
    options:
      - text: "any"
      - text: "no"
        correct: true
      - text: "none"
    explanation: "**no**: is itself the negative, before a noun."
  - id: i-looked-for-milk-but-there
    prompt: "Fill the blank in standard English.\n\nI looked for milk, but there was ____."
    type: single
    options:
      - text: "any"
      - text: "no"
      - text: "none"
        correct: true
    explanation: "**none**: is itself the negative and stands alone."
  - id: she-never-eats-meat
    prompt: "Fill the blank in standard English.\n\nShe never eats ____ meat."
    type: single
    options:
      - text: "any"
        correct: true
      - text: "no"
      - text: "none"
    explanation: "**any**: follows a negative word such as *not* or *never*."
  - id: there-is-reason-to-worry
    prompt: "Fill the blank in standard English.\n\nThere is ____ reason to worry."
    type: single
    options:
      - text: "any"
      - text: "no"
        correct: true
      - text: "none"
    explanation: "**no**: is itself the negative, before a noun."
  - id: we-havent-seen-deer
    prompt: "Fill the blank in standard English.\n\nWe haven't seen ____ deer."
    type: single
    options:
      - text: "any"
        correct: true
      - text: "no"
      - text: "none"
    explanation: "**any**: follows a negative word such as *not* or *never*."
  - id: how-many-are-left
    prompt: "Fill the blank in standard English.\n\nHow many are left? ____."
    type: single
    options:
      - text: "any"
      - text: "no"
      - text: "none"
        correct: true
    explanation: "**none**: is itself the negative and stands alone."
  - id: he-has-idea
    prompt: "Fill the blank in standard English.\n\nHe has ____ idea."
    type: single
    options:
      - text: "any"
      - text: "no"
        correct: true
      - text: "none"
    explanation: "**no**: is itself the negative, before a noun."
  - id: they-didnt-make-noise
    prompt: "Fill the blank in standard English.\n\nThey didn't make ____ noise."
    type: single
    options:
      - text: "any"
        correct: true
      - text: "no"
      - text: "none"
    explanation: "**any**: follows a negative word such as *not* or *never*."
  - id: of-the-stores-are-open
    prompt: "Fill the blank in standard English.\n\n____ of the stores are open."
    type: single
    options:
      - text: "any"
      - text: "no"
      - text: "none"
        correct: true
    explanation: "**none**: is itself the negative and stands alone."
  - id: sort-any-i-dont-have-money
    prompt: "Pattern sort: which blanks take **any**?"
    type: multiple
    options:
      - text: "How many are left? ____."
      - text: "I don't have ____ money."
        correct: true
      - text: "We haven't seen ____ deer."
        correct: true
      - text: "He has ____ idea."
      - text: "I have ____ money."
    explanation: "Follows a negative word such as *not* or *never*. The others: “I have no money.”; “How many are left? None.”; “He has no idea.”"
  - id: sort-no-there-is-reason-to
    prompt: "Pattern sort: which blanks take **no**?"
    type: multiple
    options:
      - text: "How many are left? ____."
      - text: "She never eats ____ meat."
      - text: "There is ____ reason to worry."
        correct: true
      - text: "He has ____ idea."
        correct: true
      - text: "We haven't seen ____ deer."
    explanation: "Is itself the negative, before a noun. The others: “How many are left? None.”; “We haven't seen any deer.”; “She never eats any meat.”"
  - id: match-he-has-idea
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. He has ____ idea.\n2. There is ____ reason to worry."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“He has no idea.” and “There is no reason to worry.”: both take **no**."
  - id: match-he-has-idea-2
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. He has ____ idea.\n2. How many are left? ____."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“He has no idea.” and “How many are left? None.”: the first takes **no**, the second **none**."
  - id: neither-rain-snow-stopped-them
    prompt: "Fill the blank.\n\nNeither rain ____ snow stopped them."
    type: single
    options:
      - text: "or"
      - text: "nor"
        correct: true
    explanation: "**nor**: the partner of *neither*."
  - id: either-call-write
    prompt: "Fill the blank.\n\nEither call ____ write."
    type: single
    options:
      - text: "or"
        correct: true
      - text: "nor"
    explanation: "**or**: the partner of *either*."
  - id: its-neither-hot-cold
    prompt: "Fill the blank.\n\nIt's neither hot ____ cold."
    type: single
    options:
      - text: "or"
      - text: "nor"
        correct: true
    explanation: "**nor**: the partner of *neither*."
  - id: you-can-have-either-soup-salad
    prompt: "Fill the blank.\n\nYou can have either soup ____ salad."
    type: single
    options:
      - text: "or"
        correct: true
      - text: "nor"
    explanation: "**or**: the partner of *either*."
  - id: neither-ann-lee-was-there
    prompt: "Fill the blank.\n\nNeither Ann ____ Lee was there."
    type: single
    options:
      - text: "or"
      - text: "nor"
        correct: true
    explanation: "**nor**: the partner of *neither*."
  - id: either-he-leaves-i-do
    prompt: "Fill the blank.\n\nEither he leaves ____ I do."
    type: single
    options:
      - text: "or"
        correct: true
      - text: "nor"
    explanation: "**or**: the partner of *either*."
  - id: i-didnt-do-anything
    prompt: "Which is standard?"
    type: single
    options:
      - text: "I ain't did nothing."
      - text: "I didn't do nothing."
      - text: "I didn't do anything."
        correct: true
    explanation: "One negative."
  - id: nobody-said-anything
    prompt: "Which is standard?"
    type: single
    options:
      - text: "Nobody said nothing."
      - text: "Nobody didn't say anything."
      - text: "Nobody said anything."
        correct: true
    explanation: "*Nobody* is the one negative."
  - id: i-have-never-been-there
    prompt: "Which is standard?"
    type: single
    options:
      - text: "I ain't never been there."
      - text: "I have never been there."
        correct: true
      - text: "I haven't never been there."
    explanation: "*Never* is enough."
  - id: he-isnt-here
    prompt: "Which is standard?"
    type: single
    options:
      - text: "He not here."
      - text: "He ain't here."
      - text: "He isn't here."
        correct: true
    explanation: "*Isn't* is the standard form."
  - id: me-neither
    prompt: "Which is standard?"
    type: single
    options:
      - text: "Me neither."
        correct: true
      - text: "Me either not."
      - text: "Me nor."
    explanation: "Reply to *I don't like it*. *Me either* is also heard in the US; *Nor do I* leans British."
  - id: i-cant-find-it-anywhere
    prompt: "Which is standard?"
    type: single
    options:
      - text: "I can't find it noplace."
      - text: "I can't find it anywhere."
        correct: true
      - text: "I can't find it nowhere."
    explanation: "*Not* + *anywhere*."
---
## Learning objectives

- Use one negative per idea in standard English
- Pair *neither* with *nor*, *not* with *any*

## The short version

Standard English allows **one** negative per idea:

- *I don't have **any** money.* or *I have **no** money.*
- Not *I don't have **no** money.*

Pairs: *either … or*, *neither … nor*, *not … any*, *no one … ever*.

*Ain't* is widespread, old and nonstandard.

> **Regional radar:** Double negatives are a regular rule in many dialects, including Southern US and African American English and parts of London. They are systematic, not careless, but they are not used in standard writing. Note that *not uncommon* is fine: it means *fairly common*.

> **Cheat code:** *Not* wants *any*. *Neither* wants *nor*.
