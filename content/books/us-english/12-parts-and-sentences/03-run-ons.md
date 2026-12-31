---
title: "Run-ons and comma splices"
questions:
  - id: its-late-lets-go
    prompt: "What is it?\n\nIt's late, let's go."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
      - text: "Comma splice"
        correct: true
    explanation: "**Comma splice.** Two full sentences with only a comma."
  - id: its-late-lets-go-2
    prompt: "What is it?\n\nIt's late. Let's go."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** Two sentences, one period each."
  - id: its-late-lets-go-3
    prompt: "What is it?\n\nIt's late let's go."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
        correct: true
      - text: "Comma splice"
    explanation: "**Run-on.** Nothing between two sentences."
  - id: its-late-so-lets-go
    prompt: "What is it?\n\nIt's late, so let's go."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** Comma + *so*."
  - id: i-called-she-didnt-answer
    prompt: "What is it?\n\nI called, she didn't answer."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
      - text: "Comma splice"
        correct: true
    explanation: "**Comma splice.** Add *but* or use a period."
  - id: i-called-but-she-didnt-answer
    prompt: "What is it?\n\nI called, but she didn't answer."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** Comma + *but*."
  - id: i-called-she-didnt-answer-2
    prompt: "What is it?\n\nI called she didn't answer."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
        correct: true
      - text: "Comma splice"
    explanation: "**Run-on.** No punctuation at all."
  - id: the-food-was-cold-however-we
    prompt: "What is it?\n\nThe food was cold, however, we ate it."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
      - text: "Comma splice"
        correct: true
    explanation: "**Comma splice.** *However* cannot join sentences. Write *cold; however, we ate it*."
  - id: the-food-was-cold-however-we-2
    prompt: "What is it?\n\nThe food was cold; however, we ate it."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** Semicolon before, comma after."
  - id: after-the-food-got-cold-we
    prompt: "What is it?\n\nAfter the food got cold, we ate it."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** An opener plus one main clause."
  - id: we-ran-jumped-and-swam
    prompt: "What is it?\n\nWe ran, jumped and swam."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** One subject with three verbs."
  - id: she-loves-tea-he-loves-coffee
    prompt: "What is it?\n\nShe loves tea, he loves coffee."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
      - text: "Comma splice"
        correct: true
    explanation: "**Comma splice.** Use *but* or a semicolon."
  - id: she-loves-tea-he-loves-coffee-2
    prompt: "What is it?\n\nShe loves tea; he loves coffee."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** A neat balanced semicolon."
  - id: the-bus-left-we-missed-it
    prompt: "What is it?\n\nThe bus left we missed it."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
        correct: true
      - text: "Comma splice"
    explanation: "**Run-on.** Two subjects and two verbs with no join."
  - id: he-packed-then-he-left
    prompt: "What is it?\n\nHe packed, then he left."
    type: single
    options:
      - text: "Correct"
      - text: "Run-on"
      - text: "Comma splice"
        correct: true
    explanation: "**Comma splice.** *Then* is not one of the seven. Write *and then*."
  - id: he-packed-and-then-left
    prompt: "What is it?\n\nHe packed and then left."
    type: single
    options:
      - text: "Correct"
        correct: true
      - text: "Run-on"
      - text: "Comma splice"
    explanation: "**Correct.** One subject, two verbs, no comma needed."
  - id: i-was-hungry-so-i-made
    prompt: "Which one is a correct fix of \"I was hungry I made toast\"?"
    type: single
    options:
      - text: "I was hungry so, I made toast."
      - text: "I was hungry, so I made toast."
        correct: true
      - text: "I was hungry, I made toast."
      - text: "I was hungry, therefore I made toast."
    explanation: "Comma + joining word. The comma goes *before* *so*."
  - id: because-i-was-hungry-i-made
    prompt: "Which one is a correct fix of \"I was hungry I made toast\"?"
    type: single
    options:
      - text: "Because I was hungry; I made toast."
      - text: "I was hungry, because, I made toast."
      - text: "Because I was hungry, I made toast."
        correct: true
      - text: "Because I was hungry. I made toast."
    explanation: "An opener plus a comma. A semicolon needs a full sentence on both sides."
  - id: i-was-hungry-i-made-toast
    prompt: "Which one is a correct fix of \"I was hungry I made toast\"?"
    type: single
    options:
      - text: "I was; hungry I made toast."
      - text: "I was hungry: so I made; toast."
      - text: "I was hungry; and made toast."
      - text: "I was hungry; I made toast."
        correct: true
    explanation: "Full sentence on each side of the semicolon."
  - id: i-was-hungry-therefore-i-made
    prompt: "Which one is a correct fix of \"I was hungry I made toast\"?"
    type: single
    options:
      - text: "I was hungry therefore I made toast."
      - text: "I was hungry, therefore; I made toast."
      - text: "I was hungry; therefore, I made toast."
        correct: true
      - text: "I was hungry, therefore, I made toast."
    explanation: "Words such as *therefore* take a semicolon before and a comma after."
---
## Learning objectives

- See two sentences crashed together
- Fix them four ways

## The short version

- **Run-on:** *I was tired I went home.* Nothing joins the two.
- **Comma splice:** *I was tired, I went home.* A comma alone is too weak.

Four fixes:

1. Period: *I was tired. I went home.*
2. Semicolon: *I was tired; I went home.*
3. Comma + *and, but, or, so, yet, for, nor*: *I was tired, so I went home.*
4. Dependent opener: *Because I was tired, I went home.*

*However, therefore, then* and *also* are **not** in the group of seven. They need a period or semicolon before them.

> **Regional radar:** British fiction tolerates the comma splice a little more. US teachers and editors mark it as an error.

> **Cheat code:** The seven joiners spell FANBOYS: **f**or, **a**nd, **n**or, **b**ut, **o**r, **y**et, **s**o.
