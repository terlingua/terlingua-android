---
title: "Analyze and paralyze"
questions:
  - id: analyze
    prompt: "Pick the preferred US spelling.\n\nWe will ____ the data."
    type: single
    options:
      - text: "analize"
      - text: "analyze"
        correct: true
      - text: "analyse"
    explanation: "US **analyze**, British **analyse**. Canada also writes *analyze*."
  - id: paralyze
    prompt: "Pick the preferred US spelling.\n\nFear can ____ you."
    type: single
    options:
      - text: "paralize"
      - text: "paralyze"
        correct: true
      - text: "paralyse"
    explanation: "US **paralyze**, British **paralyse**. Keep the *y*."
  - id: catalyze
    prompt: "Pick the preferred US spelling.\n\nThe talk may ____ change."
    type: single
    options:
      - text: "catalize"
      - text: "catalyze"
        correct: true
      - text: "catalyse"
    explanation: "US **catalyze**, British **catalyse**. From *catalysis*."
  - id: analyzed
    prompt: "Pick the preferred US spelling.\n\nShe ____ the poem."
    type: single
    options:
      - text: "analysed"
      - text: "analized"
      - text: "analyzed"
        correct: true
    explanation: "US **analyzed**, British **analysed**. Verb, so *z*."
  - id: analyzing
    prompt: "Pick the preferred US spelling.\n\nHe is ____ the results."
    type: single
    options:
      - text: "analysing"
      - text: "analizing"
      - text: "analyzing"
        correct: true
    explanation: "US **analyzing**, British **analysing**. Verb, so *z*."
  - id: paralyzed
    prompt: "Pick the preferred US spelling.\n\nSnow ____ the city."
    type: single
    options:
      - text: "paralyzed"
        correct: true
      - text: "paralysed"
      - text: "paralized"
    explanation: "US **paralyzed**, British **paralysed**. Verb, so *z*."
  - id: analyzer
    prompt: "Pick the preferred US spelling.\n\nThe lab bought a new ____."
    type: single
    options:
      - text: "analizer"
      - text: "analyser"
      - text: "analyzer"
        correct: true
    explanation: "US **analyzer**, British **analyser**. From the verb."
  - id: select-us-paralyze
    prompt: "Each item is half of a US/British pair. Select every **US** half."
    type: multiple
    options:
      - text: "paralysed"
      - text: "paralyze"
        correct: true
      - text: "analyse"
      - text: "analysing"
      - text: "analyzer"
        correct: true
    explanation: "The pairs, US first: paralyze / paralyse; analyzer / analyser; analyzing / analysing; analyze / analyse; paralyzed / paralysed."
  - id: select-british-analyzing
    prompt: "Each item is half of a US/British pair. Select every **British** half."
    type: multiple
    options:
      - text: "analyzed"
      - text: "analyser"
        correct: true
      - text: "analyze"
      - text: "paralysed"
        correct: true
      - text: "analysing"
        correct: true
    explanation: "The pairs, US first: analyzing / analysing; paralyzed / paralysed; analyzer / analyser; analyzed / analysed; analyze / analyse."
  - id: her-took-two-weeks
    prompt: "Fill the blank for a US reader.\n\nHer ____ took two weeks."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
      - text: "analysis"
        correct: true
      - text: "analyses"
    explanation: "**analysis**: one study, noun, spelled the same everywhere."
  - id: they-will-the-soil
    prompt: "Fill the blank for a US reader.\n\nThey will ____ the soil."
    type: single
    options:
      - text: "analyze"
        correct: true
      - text: "analyzes"
      - text: "analysis"
      - text: "analyses"
    explanation: "**analyze**: the plain verb, with *z* in the US."
  - id: he-sleep-data-for-a-living
    prompt: "Fill the blank for a US reader.\n\nHe ____ sleep data for a living."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
        correct: true
      - text: "analysis"
      - text: "analyses"
    explanation: "**analyzes**: the verb after *he*, *she* or *it*."
  - id: the-two-disagree
    prompt: "Fill the blank for a US reader.\n\nThe two ____ disagree."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
      - text: "analysis"
      - text: "analyses"
        correct: true
    explanation: "**analyses**: more than one study, said *uh-NAL-uh-seez*."
  - id: did-you-the-blood-sample
    prompt: "Fill the blank for a US reader.\n\nDid you ____ the blood sample?"
    type: single
    options:
      - text: "analyze"
        correct: true
      - text: "analyzes"
      - text: "analysis"
      - text: "analyses"
    explanation: "**analyze**: the plain verb, with *z* in the US."
  - id: this-is-out-of-date
    prompt: "Fill the blank for a US reader.\n\nThis ____ is out of date."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
      - text: "analysis"
        correct: true
      - text: "analyses"
    explanation: "**analysis**: one study, noun, spelled the same everywhere."
  - id: three-separate-found-nothing
    prompt: "Fill the blank for a US reader.\n\nThree separate ____ found nothing."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
      - text: "analysis"
      - text: "analyses"
        correct: true
    explanation: "**analyses**: more than one study, said *uh-NAL-uh-seez*."
  - id: she-every-play
    prompt: "Fill the blank for a US reader.\n\nShe ____ every play."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
        correct: true
      - text: "analysis"
      - text: "analyses"
    explanation: "**analyzes**: the verb after *he*, *she* or *it*."
  - id: in-the-final-it-was-luck
    prompt: "Fill the blank for a US reader.\n\nIn the final ____, it was luck."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
      - text: "analysis"
        correct: true
      - text: "analyses"
    explanation: "**analysis**: one study, noun, spelled the same everywhere. A set phrase."
  - id: several-were-published
    prompt: "Fill the blank for a US reader.\n\nSeveral ____ were published."
    type: single
    options:
      - text: "analyze"
      - text: "analyzes"
      - text: "analysis"
      - text: "analyses"
        correct: true
    explanation: "**analyses**: more than one study, said *uh-NAL-uh-seez*."
  - id: sort-analyze-did-you-the-blood
    prompt: "Pattern sort: which blanks take **analyze**?"
    type: multiple
    options:
      - text: "Did you ____ the blood sample?"
        correct: true
      - text: "Her ____ took two weeks."
      - text: "They will ____ the soil."
        correct: true
      - text: "Three separate ____ found nothing."
      - text: "In the final ____, it was luck."
    explanation: "The plain verb, with *z* in the US. The others: “In the final analysis, it was luck.”; “Her analysis took two weeks.”; “Three separate analyses found nothing.”"
  - id: sort-analyzes-he-sleep-data-for
    prompt: "Pattern sort: which blanks take **analyzes**?"
    type: multiple
    options:
      - text: "Three separate ____ found nothing."
      - text: "Did you ____ the blood sample?"
      - text: "He ____ sleep data for a living."
        correct: true
      - text: "They will ____ the soil."
      - text: "She ____ every play."
        correct: true
    explanation: "The verb after *he*, *she* or *it*. The others: “Three separate analyses found nothing.”; “Did you analyze the blood sample?”; “They will analyze the soil.”"
  - id: match-several-were-published
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. Several ____ were published.\n2. The two ____ disagree."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“Several analyses were published.” and “The two analyses disagree.”: both take **analyses**."
  - id: match-she-every-play
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. She ____ every play.\n2. They will ____ the soil."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“She analyzes every play.” and “They will analyze the soil.”: the first takes **analyzes**, the second **analyze**."
---
## Learning objectives

- Write *-yze* in the US
- Keep the noun *analysis* and the plural *analyses* apart

## The short version

A tiny family: **analyze, paralyze, catalyze, dialyze, hydrolyze, breathalyze**. The US writes *-yze*. Britain writes *-yse* always, even at Oxford.

The noun is *analysis* everywhere. Its plural is *analyses* (uh-NAL-uh-seez) everywhere.

> **Regional radar:** Canada writes *analyze*. In British text *analyses* can be a verb (*she analyses data*) or the plural noun. In US text it is only the noun, because the verb is *analyzes*.

> **Cheat code:** US verb with *z*, noun with *s*.
