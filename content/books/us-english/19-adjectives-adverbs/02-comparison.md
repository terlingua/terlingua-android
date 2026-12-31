---
title: "Bigger, more careful, best"
questions:
  - id: my-cold-is-than-it-was
    prompt: "Fill the blank.\n\nMy cold is ____ than it was yesterday."
    type: single
    options:
      - text: "better"
      - text: "best"
      - text: "worse"
        correct: true
      - text: "worst"
    explanation: "**worse**: comparing two, bad direction."
  - id: she-is-the-player-in-the
    prompt: "Fill the blank.\n\nShe is the ____ player in the whole league."
    type: single
    options:
      - text: "better"
      - text: "best"
        correct: true
      - text: "worse"
      - text: "worst"
    explanation: "**best**: top of three or more."
  - id: of-the-two-plans-this-one
    prompt: "Fill the blank.\n\nOf the two plans, this one is ____, so let's choose it."
    type: single
    options:
      - text: "better"
        correct: true
      - text: "best"
      - text: "worse"
      - text: "worst"
    explanation: "**better**: comparing two, good direction."
  - id: that-was-the-movie-i-have
    prompt: "Fill the blank.\n\nThat was the ____ movie I have ever seen, a total disaster."
    type: single
    options:
      - text: "better"
      - text: "best"
      - text: "worse"
      - text: "worst"
        correct: true
    explanation: "**worst**: bottom of three or more."
  - id: i-feel-today-thanks
    prompt: "Fill the blank.\n\nI feel ____ today, thanks."
    type: single
    options:
      - text: "better"
        correct: true
      - text: "best"
      - text: "worse"
      - text: "worst"
    explanation: "**better**: comparing two, good direction."
  - id: nothing-is-than-a-toothache
    prompt: "Fill the blank.\n\nNothing is ____ than a toothache."
    type: single
    options:
      - text: "better"
      - text: "best"
      - text: "worse"
        correct: true
      - text: "worst"
    explanation: "**worse**: comparing two, bad direction."
  - id: he-is-my-friend
    prompt: "Fill the blank.\n\nHe is my ____ friend."
    type: single
    options:
      - text: "better"
      - text: "best"
        correct: true
      - text: "worse"
      - text: "worst"
    explanation: "**best**: top of three or more."
  - id: it-was-the-storm-in-fifty
    prompt: "Fill the blank.\n\nIt was the ____ storm in fifty years, and three towns lost power."
    type: single
    options:
      - text: "better"
      - text: "best"
      - text: "worse"
      - text: "worst"
        correct: true
    explanation: "**worst**: bottom of three or more."
  - id: sort-better-of-the-two-plans
    prompt: "Pattern sort: which blanks take **better**?"
    type: multiple
    options:
      - text: "Nothing is ____ than a toothache."
      - text: "I feel ____ today, thanks."
        correct: true
      - text: "Of the two plans, this one is ____, so let's choose it."
        correct: true
      - text: "My cold is ____ than it was yesterday."
      - text: "That was the ____ movie I have ever seen, a total disaster."
    explanation: "Comparing two, good direction. The others: “My cold is worse than it was yesterday.”; “Nothing is worse than a toothache.”; “That was the worst movie I have ever seen, a total disaster.”"
  - id: sort-best-she-is-the-player
    prompt: "Pattern sort: which blanks take **best**?"
    type: multiple
    options:
      - text: "It was the ____ storm in fifty years, and three towns lost power."
      - text: "She is the ____ player in the whole league."
        correct: true
      - text: "He is my ____ friend."
        correct: true
      - text: "Nothing is ____ than a toothache."
      - text: "Of the two plans, this one is ____, so let's choose it."
    explanation: "Top of three or more. The others: “Nothing is worse than a toothache.”; “It was the worst storm in fifty years, and three towns lost power.”; “Of the two plans, this one is better, so let's choose it.”"
  - id: match-my-cold-is-than-it
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. My cold is ____ than it was yesterday.\n2. Nothing is ____ than a toothache."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“My cold is worse than it was yesterday.” and “Nothing is worse than a toothache.”: both take **worse**."
  - id: match-she-is-the-player-in
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. She is the ____ player in the whole league.\n2. That was the ____ movie I have ever seen, a total disaster."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“She is the best player in the whole league.” and “That was the worst movie I have ever seen, a total disaster.”: the first takes **best**, the second **worst**."
  - id: this-box-is-heavier-than-that
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "This box is heavyer than that one."
      - text: "This box is more heavier than that one."
      - text: "This box is heavier than that one."
        correct: true
    explanation: "One signal is enough; *y* becomes *i*."
  - id: she-is-more-careful-than-i
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "She is more carefuller than I am."
      - text: "She is more careful than I am."
        correct: true
      - text: "She is carefuller than I am."
    explanation: "*-ful* words take *more*."
  - id: he-is-the-taller-of-the
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "He is the tallest of the twins."
      - text: "He is the most tall of the twins."
      - text: "He is the taller of the twins."
        correct: true
    explanation: "Only two people, so *-er*."
  - id: its-the-easiest-of-the-three
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "It's the easiest of the three."
        correct: true
      - text: "It's the easier of the three."
      - text: "It's the most easiest of the three."
    explanation: "Three or more, so *-est*."
  - id: this-one-is-more-expensive
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "This one is more expensiver."
      - text: "This one is more expensive."
        correct: true
      - text: "This one is expensiver."
    explanation: "Long words take *more*."
  - id: he-is-as-tall-as-his
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "He is so tall than his father."
      - text: "He is as taller as his father."
      - text: "He is as tall as his father."
        correct: true
    explanation: "*As … as* uses the plain form."
  - id: her-room-is-cleaner-than-mine
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "Her room is more cleaner than mine."
      - text: "Her room is cleaner than me."
      - text: "Her room is cleaner than mine."
        correct: true
    explanation: "Compare room with room."
  - id: texas-is-larger-than-any-other
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "Texas is larger than any other state in the lower 48."
        correct: true
      - text: "Texas is more larger than any other state in the lower 48."
      - text: "Texas is larger than any state in the lower 48."
    explanation: "Texas is itself one of the states, so say *any other*."
  - id: this-is-a-unique-vase
    prompt: "Which comparison is standard?"
    type: single
    options:
      - text: "This is a unique vase."
        correct: true
      - text: "This is a very unique vase."
      - text: "This is the most uniquest vase."
    explanation: "Careful editors treat *unique* as all or nothing."
---
## Learning objectives

- Choose *-er/-est* or *more/most*
- Use the *-er* form for two and *-est* for three or more

## The short version

| Adjective | Compare two | Three or more |
|---|---|---|
| one syllable | taller | tallest |
| two, ending in -y | happier | happiest |
| longer | more careful | most careful |
| good | better | best |
| bad | worse | worst |
| far | farther | farthest |

Never double up: not *more better* or *most biggest*.

> **Regional radar:** Shared everywhere. *Funner* is a playful US form that most editors still change to *more fun*.

> **Cheat code:** Two = **-er** (tw-o, few letters). Crowd = **-est**.
