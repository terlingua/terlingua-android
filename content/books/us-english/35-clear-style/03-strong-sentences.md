---
title: "Strong verbs, near words, plain words"
questions:
  - id: we-will-utilize-the-new-tool
    prompt: "Which plain word replaces the bold one?\n\nWe will **utilize** the new tool."
    type: single
    options:
      - text: "use"
        correct: true
      - text: "help"
      - text: "start"
      - text: "buy"
      - text: "end"
      - text: "show"
    explanation: "**use**: *utilize* rarely adds anything."
  - id: the-guide-will-facilitate-your-visit
    prompt: "Which plain word replaces the bold one?\n\nThe guide will **facilitate** your visit."
    type: single
    options:
      - text: "use"
      - text: "help"
        correct: true
      - text: "start"
      - text: "buy"
      - text: "end"
      - text: "show"
    explanation: "**help**: *facilitate* and *assist* are longer words for it."
  - id: work-will-commence-in-may
    prompt: "Which plain word replaces the bold one?\n\nWork will **commence** in May."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
        correct: true
      - text: "buy"
      - text: "end"
      - text: "show"
    explanation: "**start**: *commence* and *initiate* belong in ceremonies."
  - id: you-may-purchase-tickets-here
    prompt: "Which plain word replaces the bold one?\n\nYou may **purchase** tickets here."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
      - text: "buy"
        correct: true
      - text: "end"
      - text: "show"
    explanation: "**buy**: *purchase* is fine on a receipt."
  - id: they-will-terminate-the-lease
    prompt: "Which plain word replaces the bold one?\n\nThey will **terminate** the lease."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
      - text: "buy"
      - text: "end"
        correct: true
      - text: "show"
    explanation: "**end**: *terminate* and *conclude* are stiffer."
  - id: the-tests-demonstrate-a-problem
    prompt: "Which plain word replaces the bold one?\n\nThe tests **demonstrate** a problem."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
      - text: "buy"
      - text: "end"
      - text: "show"
        correct: true
    explanation: "**show**: *demonstrate* and *indicate* are heavier."
  - id: please-initiate-the-process
    prompt: "Which plain word replaces the bold one?\n\nPlease **initiate** the process."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
        correct: true
      - text: "buy"
      - text: "end"
      - text: "show"
    explanation: "**start**: *commence* and *initiate* belong in ceremonies."
  - id: staff-can-assist-you
    prompt: "Which plain word replaces the bold one?\n\nStaff can **assist** you."
    type: single
    options:
      - text: "use"
      - text: "help"
        correct: true
      - text: "start"
      - text: "buy"
      - text: "end"
      - text: "show"
    explanation: "**help**: *facilitate* and *assist* are longer words for it."
  - id: the-results-indicate-a-drop
    prompt: "Which plain word replaces the bold one?\n\nThe results **indicate** a drop."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
      - text: "buy"
      - text: "end"
      - text: "show"
        correct: true
    explanation: "**show**: *demonstrate* and *indicate* are heavier."
  - id: the-talk-will-conclude-at-noon
    prompt: "Which plain word replaces the bold one?\n\nThe talk will **conclude** at noon."
    type: single
    options:
      - text: "use"
      - text: "help"
      - text: "start"
      - text: "buy"
      - text: "end"
        correct: true
      - text: "show"
    explanation: "**end**: *terminate* and *conclude* are stiffer."
  - id: sort-help-the-guide-will-facilitate
    prompt: "Pattern sort: which of these get the answer **help**?"
    type: multiple
    options:
      - text: "Staff can **assist** you."
        correct: true
      - text: "You may **purchase** tickets here."
      - text: "The talk will **conclude** at noon."
      - text: "We will **utilize** the new tool."
      - text: "The guide will **facilitate** your visit."
        correct: true
    explanation: "*facilitate* and *assist* are longer words for it. The others: You may **purchase** tickets here. → buy; The talk will **conclude** at noon. → end; We will **utilize** the new tool. → use."
  - id: sort-start-work-will-commence-in
    prompt: "Pattern sort: which of these get the answer **start**?"
    type: multiple
    options:
      - text: "Please **initiate** the process."
        correct: true
      - text: "The results **indicate** a drop."
      - text: "They will **terminate** the lease."
      - text: "Work will **commence** in May."
        correct: true
      - text: "The talk will **conclude** at noon."
    explanation: "*commence* and *initiate* belong in ceremonies. The others: The talk will **conclude** at noon. → end; The results **indicate** a drop. → show; They will **terminate** the lease. → end."
  - id: match-the-results-indicate-a-drop
    prompt: "Similar or dissimilar? Would you give the **same answer** for both?\n\n1. The results **indicate** a drop.\n2. The tests **demonstrate** a problem."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“The results **indicate** a drop.” and “The tests **demonstrate** a problem.”: both take **show**."
  - id: match-the-talk-will-conclude-at
    prompt: "Similar or dissimilar? Would you give the **same answer** for both?\n\n1. The talk will **conclude** at noon.\n2. The tests **demonstrate** a problem."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“The talk will **conclude** at noon.” and “The tests **demonstrate** a problem.”: the first takes **end**, the second **show**."
  - id: many-drivers-ignore-the-sign
    prompt: "Which sentence is strongest?"
    type: single
    options:
      - text: "It is the case that many drivers ignore the sign."
      - text: "There are many drivers who ignore the sign."
      - text: "Many drivers ignore the sign."
        correct: true
    explanation: "Drop *there are … who*."
  - id: she-described-the-thief
    prompt: "Which sentence is strongest?"
    type: single
    options:
      - text: "She described the thief."
        correct: true
      - text: "A description of the thief was given by her."
      - text: "She gave a description of the thief."
    explanation: "Free the verb."
  - id: rain-delayed-the-game
    prompt: "Which sentence is strongest?"
    type: single
    options:
      - text: "Rain delayed the game."
        correct: true
      - text: "The reason for the delay of the game was rain."
      - text: "There was a delay of the game due to rain."
    explanation: "Doer, action."
  - id: the-report-which-is-short-explains
    prompt: "Which sentence is strongest?"
    type: single
    options:
      - text: "The report, which is short, explains the plan."
        correct: true
      - text: "The report explains, which is short, the plan."
      - text: "The plan the report, which is short, explains."
    explanation: "Keep describers beside their nouns."
  - id: exercise-improves-sleep
    prompt: "Which sentence is strongest?"
    type: single
    options:
      - text: "Exercise improves sleep."
        correct: true
      - text: "Sleep is a thing that exercise is improving of."
      - text: "Exercise is something that can have an improving effect on sleep."
    explanation: "Three words do it."
---
## Learning objectives

- Replace *there is* and *is a … of* with action
- Prefer the short everyday word

## The short version

- Weak: *There are many people who believe…* Strong: *Many people believe…*
- Weak: *She gave a description of…* Strong: *She described…*
- Prefer *use* to *utilize*, *help* to *facilitate*, *buy* to *purchase*, *start* to *commence*, *about* to *approximately*.
- Put the main point first and keep the subject close to its verb.

US federal agencies must write in plain language under the *Plain Writing Act of 2010*.

> **Regional radar:** Britain's Plain English Campaign makes the same case. The advice travels well, above all for readers whose first language is not English.

> **Cheat code:** Would you say it to a neighbor? If not, shorten it.
