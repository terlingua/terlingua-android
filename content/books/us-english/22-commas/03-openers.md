---
title: "Commas after openers and around extras"
questions:
  - id: when-the-bell-rang-we-left
    prompt: "Comma or not?\n\nWhen the bell rang____ we left."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra."
  - id: we-left-when-the-bell-rang
    prompt: "Comma or not?\n\nWe left____ when the bell rang."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: the parts belong together."
  - id: if-youre-cold-close-the-window
    prompt: "Comma or not?\n\nIf you're cold____ close the window."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra."
  - id: close-the-window-if-youre-cold
    prompt: "Comma or not?\n\nClose the window____ if you're cold."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: the parts belong together."
  - id: because-of-the-snow-school-is
    prompt: "Comma or not?\n\nBecause of the snow____ school is closed."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra."
  - id: school-is-closed-because-of-the
    prompt: "Comma or not?\n\nSchool is closed____ because of the snow."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: the parts belong together."
  - id: yes-im-sure
    prompt: "Comma or not?\n\nYes____ I'm sure."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra."
  - id: thanks-maria
    prompt: "Comma or not?\n\nThanks____ Maria."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra. Direct address."
  - id: my-oldest-son-theo-is-ten
    prompt: "Comma or not?\n\nMy oldest son, Theo____ is ten."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra. The second comma of a pair."
  - id: the-singer-adele-is-british
    prompt: "Comma or not?\n\nThe singer____ Adele is British."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: the parts belong together. The name is needed to identify *the singer*."
  - id: however-we-stayed
    prompt: "Comma or not?\n\nHowever____ we stayed."
    type: single
    options:
      - text: "comma"
        correct: true
      - text: "no comma"
    explanation: "**comma**: it sets off an opener, a name or an extra."
  - id: the-man-who-called-was-polite
    prompt: "Comma or not?\n\nThe man____ who called was polite."
    type: single
    options:
      - text: "comma"
      - text: "no comma"
        correct: true
    explanation: "**no comma**: the parts belong together. Essential clause."
  - id: sort-comma-when-the-bell-rang
    prompt: "Pattern sort: which blanks take **comma**?"
    type: multiple
    options:
      - text: "Close the window____ if you're cold."
      - text: "We left____ when the bell rang."
      - text: "School is closed____ because of the snow."
      - text: "My oldest son, Theo____ is ten."
        correct: true
      - text: "When the bell rang____ we left."
        correct: true
    explanation: "It sets off an opener, a name or an extra. The others: “Close the window if you're cold.”; “We left when the bell rang.”; “School is closed because of the snow.”"
  - id: sort-no-comma-school-is-closed
    prompt: "Pattern sort: which blanks take **no comma**?"
    type: multiple
    options:
      - text: "My oldest son, Theo____ is ten."
      - text: "School is closed____ because of the snow."
        correct: true
      - text: "When the bell rang____ we left."
      - text: "Thanks____ Maria."
      - text: "The man____ who called was polite."
        correct: true
    explanation: "The parts belong together. The others: “Thanks, Maria.”; “My oldest son, Theo, is ten.”; “When the bell rang, we left.”"
  - id: match-my-oldest-son-theo-is
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. My oldest son, Theo____ is ten.\n2. Thanks____ Maria."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“My oldest son, Theo, is ten.” and “Thanks, Maria.”: both take **comma**."
  - id: match-the-man-who-called-was
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. The man____ who called was polite.\n2. When the bell rang____ we left."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“The man who called was polite.” and “When the bell rang, we left.”: the first takes **no comma**, the second **comma**."
  - id: lets-eat-grandma
    prompt: "Which sentence is punctuated correctly?"
    type: single
    options:
      - text: "Let's, eat Grandma."
      - text: "Let's eat, Grandma."
        correct: true
      - text: "Let's eat Grandma."
    explanation: "The comma that saves lives."
  - id: my-car-which-is-old-still
    prompt: "Which sentence is punctuated correctly?"
    type: single
    options:
      - text: "My car which is old, still runs."
      - text: "My car, which is old still runs."
      - text: "My car, which is old, still runs."
        correct: true
    explanation: "Both commas or neither."
  - id: the-bridge-of-course-was-closed
    prompt: "Which sentence is punctuated correctly?"
    type: single
    options:
      - text: "The bridge, of course was closed."
      - text: "The bridge, of course, was closed."
        correct: true
      - text: "The bridge of course, was closed."
    explanation: "An interrupter needs two commas."
  - id: students-who-cheat-will-fail
    prompt: "Which sentence is punctuated correctly?"
    type: single
    options:
      - text: "Students, who cheat, will fail."
      - text: "Students who cheat will fail."
        correct: true
      - text: "Students, who cheat will fail."
    explanation: "Commas would accuse all students."
  - id: the-tall-man-in-the-corner
    prompt: "Which sentence is punctuated correctly?"
    type: single
    options:
      - text: "The tall man in the corner, is my uncle."
      - text: "The tall man, in the corner is my uncle."
      - text: "The tall man in the corner is my uncle."
        correct: true
    explanation: "Never split subject and verb with one comma."
  - id: she-said-that-she-was-tired
    prompt: "Which sentence is punctuated correctly?"
    type: single
    options:
      - text: "She said, that she was tired."
      - text: "She said that, she was tired."
      - text: "She said that she was tired."
        correct: true
    explanation: "No comma around *that*."
---
## Learning objectives

- Set off opening phrases and interrupters
- Remember that a pair of commas works like parentheses

## The short version

- After an opening clause: *When it rains, the roof leaks.*
- Reverse order, no comma: *The roof leaks when it rains.*
- Around extras: *My boss, Dr. Kim, is away.*
- With *however, for example, of course*: commas on both sides mid-sentence.
- With direct address: *Let's eat, Grandma.*
- After *yes, no, well*: *Yes, I can.*

> **Regional radar:** British style is lighter after short openers (*In 2010 we moved*). AP and Chicago also allow that when nothing could be misread.

> **Cheat code:** One comma opens the door. The second closes it. Never leave the door open.
