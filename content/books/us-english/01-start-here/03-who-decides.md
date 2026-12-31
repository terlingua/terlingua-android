---
title: "Who decides? Dictionaries and style guides"
questions:
  - id: a-reporter-files-a-story-for
    prompt: "Which guide fits best?\n\nA reporter files a story for a newspaper and follows ____ style."
    type: single
    options:
      - text: "AP"
        correct: true
      - text: "Chicago"
      - text: "MLA"
      - text: "APA"
    explanation: "**AP**: the Associated Press guide is built for news and press releases."
  - id: a-novelists-us-publisher-copyedits-the
    prompt: "Which guide fits best?\n\nA novelist's US publisher copyedits the book in ____ style."
    type: single
    options:
      - text: "AP"
      - text: "Chicago"
        correct: true
      - text: "MLA"
      - text: "APA"
    explanation: "**Chicago**: the Chicago Manual is the standard for US book publishing and is common in history."
  - id: a-student-writes-about-beloved-for
    prompt: "Which guide fits best?\n\nA student writes about *Beloved* for an English class and uses ____ style."
    type: single
    options:
      - text: "AP"
      - text: "Chicago"
      - text: "MLA"
        correct: true
      - text: "APA"
    explanation: "**MLA**: the Modern Language Association serves literature and language courses."
  - id: a-psychologist-submits-a-lab-study
    prompt: "Which guide fits best?\n\nA psychologist submits a lab study to a journal and uses ____ style."
    type: single
    options:
      - text: "AP"
      - text: "Chicago"
      - text: "MLA"
      - text: "APA"
        correct: true
    explanation: "**APA**: the American Psychological Association guide serves the behavioral and social sciences."
  - id: a-company-writes-a-press-release
    prompt: "Which guide fits best?\n\nA company writes a press release and follows ____ style."
    type: single
    options:
      - text: "AP"
        correct: true
      - text: "Chicago"
      - text: "MLA"
      - text: "APA"
    explanation: "**AP**: the Associated Press guide is built for news and press releases."
  - id: a-historian-adds-footnotes-to-a
    prompt: "Which guide fits best?\n\nA historian adds footnotes to a biography in ____ style."
    type: single
    options:
      - text: "AP"
      - text: "Chicago"
        correct: true
      - text: "MLA"
      - text: "APA"
    explanation: "**Chicago**: the Chicago Manual is the standard for US book publishing and is common in history."
  - id: a-comparative-literature-paper-has-a
    prompt: "Which guide fits best?\n\nA comparative literature paper has a Works Cited page, the sign of ____ style."
    type: single
    options:
      - text: "AP"
      - text: "Chicago"
      - text: "MLA"
        correct: true
      - text: "APA"
    explanation: "**MLA**: the Modern Language Association serves literature and language courses."
  - id: a-nursing-student-cites-lopez-2021
    prompt: "Which guide fits best?\n\nA nursing student cites (Lopez, 2021), with the year up front, in ____ style."
    type: single
    options:
      - text: "AP"
      - text: "Chicago"
      - text: "MLA"
      - text: "APA"
        correct: true
    explanation: "**APA**: the American Psychological Association guide serves the behavioral and social sciences. Author and date matter most where research ages quickly."
  - id: sort-ap-a-company-writes-a
    prompt: "Pattern sort: which blanks take **AP**?"
    type: multiple
    options:
      - text: "A reporter files a story for a newspaper and follows ____ style."
        correct: true
      - text: "A comparative literature paper has a Works Cited page, the sign of ____ style."
      - text: "A novelist's US publisher copyedits the book in ____ style."
      - text: "A historian adds footnotes to a biography in ____ style."
      - text: "A company writes a press release and follows ____ style."
        correct: true
    explanation: "The Associated Press guide is built for news and press releases. The others: “A historian adds footnotes to a biography in Chicago style.”; “A novelist's US publisher copyedits the book in Chicago style.”; “A comparative literature paper has a Works Cited page, the sign of MLA style.”"
  - id: sort-chicago-a-historian-adds-footnotes
    prompt: "Pattern sort: which blanks take **Chicago**?"
    type: multiple
    options:
      - text: "A company writes a press release and follows ____ style."
      - text: "A psychologist submits a lab study to a journal and uses ____ style."
      - text: "A novelist's US publisher copyedits the book in ____ style."
        correct: true
      - text: "A historian adds footnotes to a biography in ____ style."
        correct: true
      - text: "A student writes about *Beloved* for an English class and uses ____ style."
    explanation: "The Chicago Manual is the standard for US book publishing and is common in history. The others: “A company writes a press release and follows AP style.”; “A psychologist submits a lab study to a journal and uses APA style.”; “A student writes about *Beloved* for an English class and uses MLA style.”"
  - id: match-a-historian-adds-footnotes-to
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. A historian adds footnotes to a biography in ____ style.\n2. A novelist's US publisher copyedits the book in ____ style."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“A historian adds footnotes to a biography in Chicago style.” and “A novelist's US publisher copyedits the book in Chicago style.”: both take **Chicago**."
  - id: match-a-historian-adds-footnotes-to-2
    prompt: "Similar or dissimilar? Would the **same answer** fill both blanks?\n\n1. A historian adds footnotes to a biography in ____ style.\n2. A psychologist submits a lab study to a journal and uses ____ style."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“A historian adds footnotes to a biography in Chicago style.” and “A psychologist submits a lab study to a journal and uses APA style.”: the first takes **Chicago**, the second **APA**."
  - id: leaving-out-the-comma-before-and
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nLeaving out the comma before *and* in \"red, white and blue\""
    type: single
    options:
      - text: "Error"
      - text: "Style choice"
        correct: true
    explanation: "**Style choice.** AP usually omits it, Chicago requires it. Neither is wrong."
  - id: writing-should-of-gone-for-should
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"should of gone\" for \"should have gone\""
    type: single
    options:
      - text: "Error"
        correct: true
      - text: "Style choice"
    explanation: "**Error.** *Of* is never a helping verb."
  - id: writing-10-and-not-10-percent
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"10%\" and not \"10 percent\""
    type: single
    options:
      - text: "Error"
      - text: "Style choice"
        correct: true
    explanation: "**Style choice.** AP has preferred the % sign with numerals since 2019. Chicago prefers *percent* in general prose."
  - id: writing-its-for-belonging-to-it
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"it's\" for \"belonging to it\""
    type: single
    options:
      - text: "Error"
        correct: true
      - text: "Style choice"
    explanation: "**Error.** The possessive is always *its*."
  - id: writing-email-or-e-mail
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"email\" or \"e-mail\""
    type: single
    options:
      - text: "Error"
      - text: "Style choice"
        correct: true
    explanation: "**Style choice.** *Email* has won in most US guides, but the hyphen was once standard."
  - id: writing-healthcare-or-health-care
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"healthcare\" or \"health care\""
    type: single
    options:
      - text: "Error"
      - text: "Style choice"
        correct: true
    explanation: "**Style choice.** AP moved to one word in 2026. Many dictionaries and offices still use two."
  - id: writing-she-have-for-she-has
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"she have\" for \"she has\""
    type: single
    options:
      - text: "Error"
        correct: true
      - text: "Style choice"
    explanation: "**Error.** Third person singular needs *has* in every standard variety."
  - id: capitalizing-the-first-word-of-a
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nCapitalizing the first word of a full sentence after a colon"
    type: single
    options:
      - text: "Error"
      - text: "Style choice"
        correct: true
    explanation: "**Style choice.** AP does it, and Chicago switched to it in 2024."
  - id: writing-alot-as-one-word
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting \"alot\" as one word"
    type: single
    options:
      - text: "Error"
        correct: true
      - text: "Style choice"
    explanation: "**Error.** It is always two words: *a lot*. *Allot* means to distribute."
  - id: writing-numbers-under-ten-as-words
    prompt: "Is this a **language error** or only a **style choice** in the US?\n\nWriting numbers under ten as words"
    type: single
    options:
      - text: "Error"
      - text: "Style choice"
        correct: true
    explanation: "**Style choice.** A common house rule with many exceptions."
  - id: merriam-webster-lists-traveled-first-and
    prompt: "Merriam-Webster lists *traveled* first and *travelled* second. What should a US editor do?"
    type: single
    options:
      - text: "Treat *travelled* as nonstandard in every country"
      - text: "Avoid the word"
      - text: "Use each form half the time"
      - text: "Use the first-listed form consistently"
        correct: true
    explanation: "First-listed usually means more common. Consistency matters more than the choice itself, and *travelled* is standard in Britain, Canada and Australia."
  - id: a-style-guide-and-your-teacher
    prompt: "A style guide and your teacher disagree. Which should you follow for the assignment?"
    type: single
    options:
      - text: "The oldest guide"
      - text: "Whichever is shorter"
      - text: "The teacher's instructions"
        correct: true
      - text: "Neither"
    explanation: "House rules outrank general guides. Every publisher and classroom may override the book."
  - id: which-statement-about-dictionaries-is-true
    prompt: "Which statement about dictionaries is true?"
    type: single
    options:
      - text: "They mainly describe how people use words"
        correct: true
      - text: "They never change"
      - text: "They vote words into law"
      - text: "They include only polite words"
    explanation: "Dictionaries follow usage. That is why *literally* carries a note on its emphatic sense and *selfie* got in quickly."
  - id: which-reference-would-a-canadian-editor
    prompt: "Which reference would a Canadian editor most likely open first?"
    type: single
    options:
      - text: "AP Stylebook only"
      - text: "Canadian Oxford Dictionary"
        correct: true
      - text: "Macquarie Dictionary"
      - text: "Any British tabloid"
    explanation: "*Macquarie* is Australian. Canada has its own reference works because its spelling is a blend of its own."
---
## Learning objectives

- Match a style guide to its audience
- Know which US dictionary each guide leans on
- Separate a spelling *rule* from a house *style*

## The short version

A **dictionary** records how words are spelled and used. A **style guide** chooses one option when several are acceptable. Many "errors" are only style choices.

| Guide | Home ground |
|---|---|
| AP Stylebook | News, public relations |
| Chicago Manual of Style (18th ed., 2024) | Books, magazines, history |
| MLA | Literature and languages papers |
| APA (7th ed.) | Psychology and social sciences |

Merriam-Webster is the usual US dictionary for all four worlds.

> **Regional radar:** Britain leans on Oxford and on house guides such as the *Guardian*'s. Canadian editors often use the *Canadian Oxford Dictionary* with *Canadian Press* style. Australia uses the *Macquarie Dictionary* and the government *Style Manual*.

> **Cheat code:** Ask "wrong, or just not our style?" before correcting anyone.
