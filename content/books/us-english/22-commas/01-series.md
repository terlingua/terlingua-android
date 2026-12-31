---
title: "The serial comma"
questions:
  - id: we-bought-eggs-milk-and-bread
    prompt: "Follow **Chicago** style.\n\nWe bought eggs, milk____ and bread."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it separates items in a list of three or more, or two full sentences."
  - id: we-bought-eggs-and-milk
    prompt: "Follow **Chicago** style.\n\nWe bought eggs____ and milk."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: only two items are joined."
  - id: she-is-smart-funny-and-kind
    prompt: "Follow **Chicago** style.\n\nShe is smart, funny____ and kind."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it separates items in a list of three or more, or two full sentences."
  - id: she-is-smart-and-kind
    prompt: "Follow **Chicago** style.\n\nShe is smart____ and kind."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: only two items are joined."
  - id: he-sings-dances-and-acts
    prompt: "Follow **Chicago** style.\n\nHe sings, dances____ and acts."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it separates items in a list of three or more, or two full sentences."
  - id: he-sings-and-dances
    prompt: "Follow **Chicago** style.\n\nHe sings____ and dances."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: only two items are joined."
  - id: paris-rome-or-berlin-would-be
    prompt: "Follow **Chicago** style.\n\nParis, Rome____ or Berlin would be fun."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it separates items in a list of three or more, or two full sentences."
  - id: paris-or-rome-would-be-fun
    prompt: "Follow **Chicago** style.\n\nParis____ or Rome would be fun."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: only two items are joined."
  - id: i-washed-the-dishes-and-swept
    prompt: "Follow **Chicago** style.\n\nI washed the dishes____ and swept the floor."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: only two items are joined. One subject, two verbs."
  - id: i-washed-dried-and-stacked-the
    prompt: "Follow **Chicago** style.\n\nI washed, dried____ and stacked the dishes."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it separates items in a list of three or more, or two full sentences."
  - id: sort-comma-he-sings-dances-and
    prompt: "Pattern sort: which blanks take **comma**?"
    type: multiple
    options:
      - text: "We bought eggs____ and milk."
      - text: "Paris, Rome____ or Berlin would be fun."
        correct: true
      - text: "He sings, dances____ and acts."
        correct: true
      - text: "Paris____ or Rome would be fun."
      - text: "He sings____ and dances."
    explanation: "It separates items in a list of three or more, or two full sentences. The others: “Paris or Rome would be fun.”; “We bought eggs and milk.”; “He sings and dances.”"
  - id: sort-no-comma-i-washed-the
    prompt: "Pattern sort: which blanks take **no comma**?"
    type: multiple
    options:
      - text: "Paris, Rome____ or Berlin would be fun."
      - text: "We bought eggs, milk____ and bread."
      - text: "She is smart____ and kind."
        correct: true
      - text: "She is smart, funny____ and kind."
      - text: "I washed the dishes____ and swept the floor."
        correct: true
    explanation: "Only two items are joined. The others: “We bought eggs, milk, and bread.”; “Paris, Rome, or Berlin would be fun.”; “She is smart, funny, and kind.”"
  - id: match-he-sings-and-dances
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. He sings____ and dances.\n2. I washed the dishes____ and swept the floor."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“He sings and dances.” and “I washed the dishes and swept the floor.”: both take **no comma**."
  - id: match-paris-rome-or-berlin-would
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. Paris, Rome____ or Berlin would be fun.\n2. She is smart____ and kind."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“Paris, Rome, or Berlin would be fun.” and “She is smart and kind.”: the first takes **comma**, the second **no comma**."
  - id: the-flag-is-red-white-and
    prompt: "Which style is this?\n\nThe flag is red, white and blue."
    type: single
    options:
      - text: "Fits AP"
        correct: true
      - text: "Fits Chicago"
      - text: "Fits neither"
    explanation: "**Fits AP.** No serial comma in a simple list."
  - id: the-flag-is-red-white-and-2
    prompt: "Which style is this?\n\nThe flag is red, white, and blue."
    type: single
    options:
      - text: "Fits AP"
      - text: "Fits Chicago"
        correct: true
      - text: "Fits neither"
    explanation: "**Fits Chicago.** Serial comma."
  - id: the-flag-is-red-and-white
    prompt: "Which style is this?\n\nThe flag is red, and white."
    type: single
    options:
      - text: "Fits AP"
      - text: "Fits Chicago"
      - text: "Fits neither"
        correct: true
    explanation: "**Fits neither.** Two items never need a comma."
  - id: the-flag-is-red-white-and-3
    prompt: "Which style is this?\n\nThe flag is, red, white, and blue."
    type: single
    options:
      - text: "Fits AP"
      - text: "Fits Chicago"
      - text: "Fits neither"
        correct: true
    explanation: "**Fits neither.** No comma between a verb and its list."
  - id: we-saw-lions-tigers-and-bears
    prompt: "Which style is this?\n\nWe saw lions, tigers and bears."
    type: single
    options:
      - text: "Fits AP"
        correct: true
      - text: "Fits Chicago"
      - text: "Fits neither"
    explanation: "**Fits AP.** AP omits it when the meaning is clear."
  - id: we-saw-lions-tigers-and-bears-2
    prompt: "Which style is this?\n\nWe saw lions, tigers, and bears."
    type: single
    options:
      - text: "Fits AP"
      - text: "Fits Chicago"
        correct: true
      - text: "Fits neither"
    explanation: "**Fits Chicago.** Chicago keeps it."
  - id: i-thank-my-parents-beyonc-and
    prompt: "\"I thank my parents, Beyoncé and God.\" What does the missing comma risk?"
    type: single
    options:
      - text: "It makes the sentence a fragment"
      - text: "It turns *thank* into a noun"
      - text: "It looks as if the parents are Beyoncé and God"
        correct: true
      - text: "It breaks a spelling rule"
    explanation: "Even AP adds a comma when the list could mislead."
  - id: which-sentence-clearly-names-four-separate
    prompt: "Which sentence clearly names **four** separate people or groups?"
    type: single
    options:
      - text: "I invited the twins: Al and Bo."
      - text: "I invited the twins, Al, and Bo."
        correct: true
      - text: "I invited the twins Al and Bo."
      - text: "I invited the twins, Al and Bo."
    explanation: "With the serial comma, Al and Bo cannot be the twins."
---
## Learning objectives

- Use the comma before *and* in Chicago, MLA and APA style
- Leave it out in most AP style

## The short version

*red, white, and blue*: the last comma is the **serial** or **Oxford comma**.

| Style | Before *and* in a simple list |
|---|---|
| Chicago, MLA, APA | yes |
| AP | usually no, but yes if needed for clarity |

Both are correct US English. Choose one and stay with it. No comma for just two items: *red and white*.

> **Regional radar:** Despite the name, most British newspapers and schools skip the Oxford comma. The US uses it more than Britain does. Australian and Canadian news styles skip it too.

> **Cheat code:** Three or more, comma before *and*, unless AP is your boss.
