---
title: "The semicolon"
questions:
  - id: the-roads-were-icy-we-stayed
    prompt: "Which mark fits?\n\nThe roads were icy____ we stayed home."
    type: single
    options:
      - text: "comma"
      - text: "semicolon"
        correct: true
    explanation: "**semicolon**: a full sentence stands on each side and no FANBOYS word joins them."
  - id: the-roads-were-icy-so-we
    prompt: "Which mark fits?\n\nThe roads were icy____ so we stayed home."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "semicolon"
    explanation: "**comma**: one side is not a full sentence, or a FANBOYS word follows."
  - id: because-the-roads-were-icy-we
    prompt: "Which mark fits?\n\nBecause the roads were icy____ we stayed home."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "semicolon"
    explanation: "**comma**: one side is not a full sentence, or a FANBOYS word follows."
  - id: he-loves-dogs-she-prefers-cats
    prompt: "Which mark fits?\n\nHe loves dogs____ she prefers cats."
    type: single
    options:
      - text: "comma"
      - text: "semicolon"
        correct: true
    explanation: "**semicolon**: a full sentence stands on each side and no FANBOYS word joins them."
  - id: he-loves-dogs-but-she-prefers
    prompt: "Which mark fits?\n\nHe loves dogs____ but she prefers cats."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "semicolon"
    explanation: "**comma**: one side is not a full sentence, or a FANBOYS word follows."
  - id: i-was-late-however-no-one
    prompt: "Which mark fits?\n\nI was late____ however, no one noticed."
    type: single
    options:
      - text: "comma"
      - text: "semicolon"
        correct: true
    explanation: "**semicolon**: a full sentence stands on each side and no FANBOYS word joins them."
  - id: although-i-was-late-no-one
    prompt: "Which mark fits?\n\nAlthough I was late____ no one noticed."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "semicolon"
    explanation: "**comma**: one side is not a full sentence, or a FANBOYS word follows."
  - id: the-test-was-hard-nevertheless-she
    prompt: "Which mark fits?\n\nThe test was hard____ nevertheless, she passed."
    type: single
    options:
      - text: "comma"
      - text: "semicolon"
        correct: true
    explanation: "**semicolon**: a full sentence stands on each side and no FANBOYS word joins them."
  - id: the-test-was-hard-yet-she
    prompt: "Which mark fits?\n\nThe test was hard____ yet she passed."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "semicolon"
    explanation: "**comma**: one side is not a full sentence, or a FANBOYS word follows."
  - id: call-me-tomorrow-ill-have-an
    prompt: "Which mark fits?\n\nCall me tomorrow____ I'll have an answer then."
    type: single
    options:
      - text: "comma"
      - text: "semicolon"
        correct: true
    explanation: "**semicolon**: a full sentence stands on each side and no FANBOYS word joins them."
  - id: sort-comma-the-test-was-hard
    prompt: "Pattern sort: which blanks take **comma**?"
    type: multiple
    options:
      - text: "He loves dogs____ she prefers cats."
      - text: "The test was hard____ nevertheless, she passed."
      - text: "Although I was late____ no one noticed."
        correct: true
      - text: "The roads were icy____ we stayed home."
      - text: "The test was hard____ yet she passed."
        correct: true
    explanation: "One side is not a full sentence, or a FANBOYS word follows. The others: “The test was hard; nevertheless, she passed.”; “The roads were icy; we stayed home.”; “He loves dogs; she prefers cats.”"
  - id: sort-semicolon-the-test-was-hard
    prompt: "Pattern sort: which blanks take **semicolon**?"
    type: multiple
    options:
      - text: "I was late____ however, no one noticed."
        correct: true
      - text: "He loves dogs____ but she prefers cats."
      - text: "The test was hard____ nevertheless, she passed."
        correct: true
      - text: "The test was hard____ yet she passed."
      - text: "Although I was late____ no one noticed."
    explanation: "A full sentence stands on each side and no FANBOYS word joins them. The others: “Although I was late, no one noticed.”; “He loves dogs, but she prefers cats.”; “The test was hard, yet she passed.”"
  - id: match-he-loves-dogs-she-prefers
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. He loves dogs____ she prefers cats.\n2. I was late____ however, no one noticed."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“He loves dogs; she prefers cats.” and “I was late; however, no one noticed.”: both take **semicolon**."
  - id: match-he-loves-dogs-but-she
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. He loves dogs____ but she prefers cats.\n2. The test was hard____ nevertheless, she passed."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“He loves dogs, but she prefers cats.” and “The test was hard; nevertheless, she passed.”: the first takes **comma**, the second **semicolon**."
  - id: we-visited-reno-nevada-boise-idaho
    prompt: "Which is punctuated correctly?"
    type: single
    options:
      - text: "We visited Reno, Nevada, Boise, Idaho, and Provo, Utah."
      - text: "We visited Reno, Nevada; Boise, Idaho; and Provo, Utah."
        correct: true
      - text: "We visited Reno; Nevada, Boise; Idaho, and Provo; Utah."
    explanation: "Semicolons sort out a list that already has commas."
  - id: she-was-tired-still-she-smiled
    prompt: "Which is punctuated correctly?"
    type: single
    options:
      - text: "She was tired; Still she, smiled."
      - text: "She was tired; still, she smiled."
        correct: true
      - text: "She was tired, still; she smiled."
    explanation: "No capital after a semicolon."
  - id: i-like-tea
    prompt: "Which is punctuated correctly?"
    type: single
    options:
      - text: "I; like tea."
      - text: "I like; tea."
      - text: "I like tea."
        correct: true
    explanation: "Never split a simple sentence."
  - id: when-it-rains-we-stay-in
    prompt: "Which is punctuated correctly?"
    type: single
    options:
      - text: "When it; rains we stay in."
      - text: "When it rains; we stay in."
      - text: "When it rains, we stay in."
        correct: true
    explanation: "The first half is not a full sentence."
---
## Learning objectives

- Join two related full sentences
- Separate list items that already contain commas

## The short version

1. *Full sentence; full sentence.* No capital after it.
2. *… ; however, …*
3. Big lists: *Austin, Texas; Miami, Florida; and Reno, Nevada.*

> **Regional radar:** Same everywhere.

> **Cheat code:** If a period could stand there, a semicolon can too.
