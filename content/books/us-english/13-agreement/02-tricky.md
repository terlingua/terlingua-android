---
title: "Everyone, neither, or"
questions:
  - id: everyone-here
    prompt: "Fill the blank.\n\nEveryone ____ here."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here."
  - id: both-here
    prompt: "Fill the blank.\n\nBoth ____ here."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here."
  - id: neither-of-the-answers-right
    prompt: "Fill the blank.\n\nNeither of the answers ____ right."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. *neither* is singular in formal style."
  - id: several-of-the-answers-right
    prompt: "Fill the blank.\n\nSeveral of the answers ____ right."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here."
  - id: nobody-home
    prompt: "Fill the blank.\n\nNobody ____ home."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here."
  - id: some-of-the-cake-left
    prompt: "Fill the blank.\n\nSome of the cake ____ left."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. *cake* is a mass."
  - id: some-of-the-cookies-left
    prompt: "Fill the blank.\n\nSome of the cookies ____ left."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here. *cookies* are counted."
  - id: most-of-the-water-clean
    prompt: "Fill the blank.\n\nMost of the water ____ clean."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here."
  - id: most-of-the-lakes-clean
    prompt: "Fill the blank.\n\nMost of the lakes ____ clean."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here."
  - id: either-the-boys-or-their-mother
    prompt: "Fill the blank.\n\nEither the boys or their mother ____ coming."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. *mother* is nearer."
  - id: either-their-mother-or-the-boys
    prompt: "Fill the blank.\n\nEither their mother or the boys ____ coming."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here. *boys* are nearer."
  - id: a-number-of-seats-empty
    prompt: "Fill the blank.\n\nA number of seats ____ empty."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here. *a number of* means *many*."
  - id: the-number-of-seats-small
    prompt: "Fill the blank.\n\nThe number of seats ____ small."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. One figure."
  - id: every-cup-and-plate-dirty
    prompt: "Fill the blank.\n\nEvery cup and plate ____ dirty."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. *every* keeps it singular."
  - id: half-of-the-class-sick
    prompt: "Fill the blank.\n\nHalf of the class ____ sick."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. One group in US style."
  - id: half-of-the-students-sick
    prompt: "Fill the blank.\n\nHalf of the students ____ sick."
    type: single
    options:
      - text: "is"
      - text: "are"
        correct: true
    explanation: "**are**: the subject counts as plural here."
  - id: each-boy-and-girl-given-a
    prompt: "Fill the blank.\n\nEach boy and girl ____ given a book."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. *each* before the pair."
  - id: all-of-the-furniture-new
    prompt: "Fill the blank.\n\nAll of the furniture ____ new."
    type: single
    options:
      - text: "is"
        correct: true
      - text: "are"
    explanation: "**is**: the subject counts as singular here. A mass noun."
  - id: sort-is-half-of-the-class
    prompt: "Pattern sort: which blanks take **is**?"
    type: multiple
    options:
      - text: "The number of seats ____ small."
        correct: true
      - text: "Half of the students ____ sick."
      - text: "Several of the answers ____ right."
      - text: "Some of the cookies ____ left."
      - text: "Half of the class ____ sick."
        correct: true
    explanation: "The subject counts as singular here. The others: “Some of the cookies are left.”; “Half of the students are sick.”; “Several of the answers are right.”"
  - id: sort-are-some-of-the-cookies
    prompt: "Pattern sort: which blanks take **are**?"
    type: multiple
    options:
      - text: "Everyone ____ here."
      - text: "Neither of the answers ____ right."
      - text: "The number of seats ____ small."
      - text: "Either their mother or the boys ____ coming."
        correct: true
      - text: "Some of the cookies ____ left."
        correct: true
    explanation: "The subject counts as plural here. The others: “Everyone is here.”; “The number of seats is small.”; “Neither of the answers is right.”"
  - id: match-both-here
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. Both ____ here.\n2. Several of the answers ____ right."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“Both are here.” and “Several of the answers are right.”: both take **are**."
  - id: match-half-of-the-class-sick
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. Half of the class ____ sick.\n2. Most of the lakes ____ clean."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“Half of the class is sick.” and “Most of the lakes are clean.”: the first takes **is**, the second **are**."
---
## Learning objectives

- Treat *everyone, each, nobody* as singular
- Match the nearer subject with *or* and *nor*

## The short version

- **Always singular verbs:** *each, every, everyone, someone, nobody, anything, either, neither* (as subjects).
- **Always plural:** *both, few, many, several*.
- **Depends on the noun after *of*:** *some, all, most, none, half*.
- **or / nor:** match the **nearer** subject: *Neither the cats nor the dog **is** fed.*
- **a number of** = many, plural. **the number of** = a figure, singular.

> **Regional radar:** *None* may be singular or plural in both US and British English. The idea that it is always singular is a myth.

> **Cheat code:** *-one, -body, -thing* all hide a singular: every**one**.
