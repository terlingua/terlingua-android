---
title: "Tags and short answers"
questions:
  - id: its-hot
    prompt: "Add the tag.\n\nIt's hot, ____?"
    type: single
    options:
      - text: "isn't it"
        correct: true
      - text: "is it"
      - text: "don't you"
      - text: "do you"
    explanation: "**isn't it**: positive statement with *it is*."
  - id: it-isnt-far
    prompt: "Add the tag.\n\nIt isn't far, ____?"
    type: single
    options:
      - text: "isn't it"
      - text: "is it"
        correct: true
      - text: "don't you"
      - text: "do you"
    explanation: "**is it**: negative statement with *it isn't*."
  - id: you-know-ben
    prompt: "Add the tag.\n\nYou know Ben, ____?"
    type: single
    options:
      - text: "isn't it"
      - text: "is it"
      - text: "don't you"
        correct: true
      - text: "do you"
    explanation: "**don't you**: positive statement with *you* and an action verb."
  - id: you-dont-smoke
    prompt: "Add the tag.\n\nYou don't smoke, ____?"
    type: single
    options:
      - text: "isn't it"
      - text: "is it"
      - text: "don't you"
      - text: "do you"
        correct: true
    explanation: "**do you**: negative statement with *you don't*."
  - id: thats-your-car
    prompt: "Add the tag.\n\nThat's your car, ____?"
    type: single
    options:
      - text: "isn't it"
        correct: true
      - text: "is it"
      - text: "don't you"
      - text: "do you"
    explanation: "**isn't it**: positive statement with *it is*."
  - id: you-like-jazz
    prompt: "Add the tag.\n\nYou like jazz, ____?"
    type: single
    options:
      - text: "isn't it"
      - text: "is it"
      - text: "don't you"
        correct: true
      - text: "do you"
    explanation: "**don't you**: positive statement with *you* and an action verb."
  - id: its-not-ready-yet
    prompt: "Add the tag.\n\nIt's not ready yet, ____?"
    type: single
    options:
      - text: "isn't it"
      - text: "is it"
        correct: true
      - text: "don't you"
      - text: "do you"
    explanation: "**is it**: negative statement with *it isn't*."
  - id: you-never-eat-meat
    prompt: "Add the tag.\n\nYou never eat meat, ____?"
    type: single
    options:
      - text: "isn't it"
      - text: "is it"
      - text: "don't you"
      - text: "do you"
        correct: true
    explanation: "**do you**: negative statement with *you don't*. *never* counts as negative."
  - id: sort-isnt-it-its-hot
    prompt: "Pattern sort: which blanks take **isn't it**?"
    type: multiple
    options:
      - text: "It isn't far, ____?"
      - text: "You never eat meat, ____?"
      - text: "It's hot, ____?"
        correct: true
      - text: "You like jazz, ____?"
      - text: "That's your car, ____?"
        correct: true
    explanation: "Positive statement with *it is*. The others: “It isn't far, is it?”; “You never eat meat, do you?”; “You like jazz, don't you?”"
  - id: sort-is-it-its-not-ready
    prompt: "Pattern sort: which blanks take **is it**?"
    type: multiple
    options:
      - text: "It isn't far, ____?"
        correct: true
      - text: "That's your car, ____?"
      - text: "You know Ben, ____?"
      - text: "It's not ready yet, ____?"
        correct: true
      - text: "It's hot, ____?"
    explanation: "Negative statement with *it isn't*. The others: “That's your car, isn't it?”; “It's hot, isn't it?”; “You know Ben, don't you?”"
  - id: match-its-hot
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. It's hot, ____?\n2. That's your car, ____?"
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“It's hot, isn't it?” and “That's your car, isn't it?”: both take **isn't it**."
  - id: match-it-isnt-far
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. It isn't far, ____?\n2. That's your car, ____?"
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“It isn't far, is it?” and “That's your car, isn't it?”: the first takes **is it**, the second **isn't it**."
  - id: she-can-swim-cant-she
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "She can swim, doesn't she?"
      - text: "She can swim, can't she?"
        correct: true
      - text: "She can swim, can she not she?"
    explanation: "Copy *can*."
  - id: they-left-didnt-they
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "They left, haven't they?"
      - text: "They left, didn't they?"
        correct: true
      - text: "They left, weren't they?"
    explanation: "Past verb with no helper takes *did*."
  - id: hes-been-here-before-hasnt-he
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "He's been here before, hasn't he?"
        correct: true
      - text: "He's been here before, doesn't he?"
      - text: "He's been here before, isn't he?"
    explanation: "Here *he's* means *he has*."
  - id: im-late-arent-i
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "I'm late, aren't I?"
        correct: true
      - text: "I'm late, isn't I?"
      - text: "I'm late, amn't I?"
    explanation: "*Amn't* exists in Scotland and Ireland."
  - id: lets-go-shall-we
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "Let's go, do we?"
      - text: "Let's go, let us?"
      - text: "Let's go, shall we?"
        correct: true
    explanation: "The one common US use of *shall*."
  - id: you-wouldnt-lie-would-you
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "You wouldn't lie, do you?"
      - text: "You wouldn't lie, would you?"
        correct: true
      - text: "You wouldn't lie, wouldn't you?"
    explanation: "Negative, so positive tag."
  - id: nobody-called-did-they
    prompt: "Which tag matches?"
    type: single
    options:
      - text: "Nobody called, did they?"
        correct: true
      - text: "Nobody called, did nobody?"
      - text: "Nobody called, didn't they?"
    explanation: "*Nobody* is negative and takes *they*."
---
## Learning objectives

- Flip the tag: positive statement, negative tag
- Match the helper verb

## The short version

- Positive + negative tag: *It's cold, **isn't it**?*
- Negative + positive tag: *You aren't leaving, **are you**?*
- No helper? Use *do*: *You like it, **don't you**?*
- *I am* → *aren't I*. *Let's* → *shall we*.

> **Regional radar:** Britain uses far more tags. Americans often just say *right?* or *huh?*; many Canadians say *eh?* Fixed *isn't it?* (*You're coming, isn't it?*) belongs to Indian and some British varieties, not to the US.

> **Cheat code:** Copy the helper, flip the *not*, swap in the pronoun.
