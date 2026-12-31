---
title: "Match the level"
questions:
  - id: whats-up
    prompt: "How formal is it?\n\nWhat's up?"
    type: single
    options:
      - text: "casual"
        correct: true
      - text: "neutral"
      - text: "formal"
    explanation: "**casual**: fine with friends."
  - id: how-are-you
    prompt: "How formal is it?\n\nHow are you?"
    type: single
    options:
      - text: "casual"
      - text: "neutral"
        correct: true
      - text: "formal"
    explanation: "**neutral**: safe almost anywhere."
  - id: how-do-you-do
    prompt: "How formal is it?\n\nHow do you do?"
    type: single
    options:
      - text: "casual"
      - text: "neutral"
      - text: "formal"
        correct: true
    explanation: "**formal**: for law, ceremony or official papers. Rare in the US today."
  - id: the-kids-are-beat
    prompt: "How formal is it?\n\nThe kids are beat."
    type: single
    options:
      - text: "casual"
        correct: true
      - text: "neutral"
      - text: "formal"
    explanation: "**casual**: fine with friends."
  - id: the-children-are-tired
    prompt: "How formal is it?\n\nThe children are tired."
    type: single
    options:
      - text: "casual"
      - text: "neutral"
        correct: true
      - text: "formal"
    explanation: "**neutral**: safe almost anywhere."
  - id: we-regret-to-inform-you
    prompt: "How formal is it?\n\nWe regret to inform you."
    type: single
    options:
      - text: "casual"
      - text: "neutral"
      - text: "formal"
        correct: true
    explanation: "**formal**: for law, ceremony or official papers."
  - id: sorry-no-can-do
    prompt: "How formal is it?\n\nSorry, no can do."
    type: single
    options:
      - text: "casual"
        correct: true
      - text: "neutral"
      - text: "formal"
    explanation: "**casual**: fine with friends."
  - id: im-sorry-but-we-cant
    prompt: "How formal is it?\n\nI'm sorry, but we can't."
    type: single
    options:
      - text: "casual"
      - text: "neutral"
        correct: true
      - text: "formal"
    explanation: "**neutral**: safe almost anywhere."
  - id: he-was-apprehended
    prompt: "How formal is it?\n\nHe was apprehended."
    type: single
    options:
      - text: "casual"
      - text: "neutral"
      - text: "formal"
        correct: true
    explanation: "**formal**: for law, ceremony or official papers."
  - id: he-was-arrested
    prompt: "How formal is it?\n\nHe was arrested."
    type: single
    options:
      - text: "casual"
      - text: "neutral"
        correct: true
      - text: "formal"
    explanation: "**neutral**: safe almost anywhere."
  - id: he-got-busted
    prompt: "How formal is it?\n\nHe got busted."
    type: single
    options:
      - text: "casual"
        correct: true
      - text: "neutral"
      - text: "formal"
    explanation: "**casual**: fine with friends."
  - id: please-be-advised-that
    prompt: "How formal is it?\n\nPlease be advised that…"
    type: single
    options:
      - text: "casual"
      - text: "neutral"
      - text: "formal"
        correct: true
    explanation: "**formal**: for law, ceremony or official papers."
  - id: sort-casual-the-kids-are-beat
    prompt: "Pattern sort: which of these get the answer **casual**?"
    type: multiple
    options:
      - text: "What's up?"
        correct: true
      - text: "The kids are beat."
        correct: true
      - text: "The children are tired."
      - text: "He was arrested."
      - text: "He was apprehended."
    explanation: "Fine with friends. The others: He was apprehended. → formal; The children are tired. → neutral; He was arrested. → neutral."
  - id: sort-neutral-im-sorry-but-we
    prompt: "Pattern sort: which of these get the answer **neutral**?"
    type: multiple
    options:
      - text: "He got busted."
      - text: "We regret to inform you."
      - text: "The kids are beat."
      - text: "How are you?"
        correct: true
      - text: "I'm sorry, but we can't."
        correct: true
    explanation: "Safe almost anywhere. The others: He got busted. → casual; We regret to inform you. → formal; The kids are beat. → casual."
  - id: match-im-sorry-but-we-cant
    prompt: "Similar or dissimilar? Would you give the **same answer** for both?\n\n1. I'm sorry, but we can't.\n2. The children are tired."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“I'm sorry, but we can't.” and “The children are tired.”: both take **neutral**."
  - id: match-he-got-busted
    prompt: "Similar or dissimilar? Would you give the **same answer** for both?\n\n1. He got busted.\n2. He was apprehended."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“He got busted.” and “He was apprehended.”: the first takes **casual**, the second **formal**."
  - id: the-committee-deliberated-and-then-bounced
    prompt: "Does the sentence keep one level?\n\nThe committee deliberated and then bounced."
    type: single
    options:
      - text: "Steady"
      - text: "Clashes"
        correct: true
    explanation: "**Clashes.** *Bounced* is slang for left."
  - id: the-committee-deliberated-and-then-adjourned
    prompt: "Does the sentence keep one level?\n\nThe committee deliberated and then adjourned."
    type: single
    options:
      - text: "Steady"
        correct: true
      - text: "Clashes"
    explanation: "**Steady.** Both formal."
  - id: we-hung-out-and-grabbed-some
    prompt: "Does the sentence keep one level?\n\nWe hung out and grabbed some food."
    type: single
    options:
      - text: "Steady"
        correct: true
      - text: "Clashes"
    explanation: "**Steady.** Both casual."
  - id: we-hung-out-and-procured-sustenance
    prompt: "Does the sentence keep one level?\n\nWe hung out and procured sustenance."
    type: single
    options:
      - text: "Steady"
      - text: "Clashes"
        correct: true
    explanation: "**Clashes.** Fine only as a joke."
  - id: please-submit-the-form-or-whatever
    prompt: "Does the sentence keep one level?\n\nPlease submit the form, or whatever."
    type: single
    options:
      - text: "Steady"
      - text: "Clashes"
        correct: true
    explanation: "**Clashes.** The ending cancels the opening."
  - id: please-submit-the-form-by-monday
    prompt: "Does the sentence keep one level?\n\nPlease submit the form by Monday."
    type: single
    options:
      - text: "Steady"
        correct: true
      - text: "Clashes"
    explanation: "**Steady.** Neutral throughout."
---
## Learning objectives

- Rank words from casual to formal
- Keep one level throughout

## The short version

| Casual | Neutral | Formal |
|---|---|---|
| kids | children | minors (legal) |
| get | receive, buy | obtain |
| a lot of | many, much | numerous |
| find out | learn | ascertain |
| boss | manager | supervisor |

Most US writing lives in the **middle** column. A sudden jump sounds like a joke: *The defendant was super mad.*

> **Regional radar:** *Cheers* means thanks in Britain and only a toast in the US. Australians use casual forms at work that US offices may find surprising.

> **Cheat code:** Dress the sentence for the room.
