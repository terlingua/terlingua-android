---
title: "Words or figures?"
questions:
  - id: she-has-three-brothers
    prompt: "How would **AP** write it in ordinary text?\n\nShe has (three) brothers."
    type: single
    options:
      - text: "word"
        correct: true
      - text: "figure"
    explanation: "**word**: AP spells out one through nine in most uses."
  - id: we-counted-14-geese
    prompt: "How would **AP** write it in ordinary text?\n\nWe counted (14) geese."
    type: single
    options:
      - text: "word"
      - text: "figure"
        correct: true
    explanation: "**figure**: AP uses figures from 10 up, and always for ages, money, percentages and dimensions."
  - id: the-baby-is-5-months-old
    prompt: "How would **AP** write it in ordinary text?\n\nThe baby is (5) months old."
    type: single
    options:
      - text: "word"
      - text: "figure"
        correct: true
    explanation: "**figure**: AP uses figures from 10 up, and always for ages, money, percentages and dimensions. Ages always take figures."
  - id: he-bought-seven-books
    prompt: "How would **AP** write it in ordinary text?\n\nHe bought (seven) books."
    type: single
    options:
      - text: "word"
        correct: true
      - text: "figure"
    explanation: "**word**: AP spells out one through nine in most uses."
  - id: it-costs-6-dollars-or-6
    prompt: "How would **AP** write it in ordinary text?\n\nIt costs (6) dollars, or \\$6."
    type: single
    options:
      - text: "word"
      - text: "figure"
        correct: true
    explanation: "**figure**: AP uses figures from 10 up, and always for ages, money, percentages and dimensions. Money."
  - id: about-4-agreed
    prompt: "How would **AP** write it in ordinary text?\n\nAbout (4)% agreed."
    type: single
    options:
      - text: "word"
      - text: "figure"
        correct: true
    explanation: "**figure**: AP uses figures from 10 up, and always for ages, money, percentages and dimensions. Percentages."
  - id: two-dogs-barked
    prompt: "How would **AP** write it in ordinary text?\n\n(Two) dogs barked."
    type: single
    options:
      - text: "word"
        correct: true
      - text: "figure"
    explanation: "**word**: AP spells out one through nine in most uses."
  - id: the-board-is-8-feet-long
    prompt: "How would **AP** write it in ordinary text?\n\nThe board is (8) feet long."
    type: single
    options:
      - text: "word"
      - text: "figure"
        correct: true
    explanation: "**figure**: AP uses figures from 10 up, and always for ages, money, percentages and dimensions. Dimensions."
  - id: there-were-100-guests
    prompt: "How would **AP** write it in ordinary text?\n\nThere were (100) guests."
    type: single
    options:
      - text: "word"
      - text: "figure"
        correct: true
    explanation: "**figure**: AP uses figures from 10 up, and always for ages, money, percentages and dimensions."
  - id: they-made-nine-trips
    prompt: "How would **AP** write it in ordinary text?\n\nThey made (nine) trips."
    type: single
    options:
      - text: "word"
        correct: true
      - text: "figure"
    explanation: "**word**: AP spells out one through nine in most uses."
  - id: sort-word-he-bought-seven-books
    prompt: "Pattern sort: which of these get the answer **word**?"
    type: multiple
    options:
      - text: "The board is (8) feet long."
      - text: "The baby is (5) months old."
      - text: "There were (100) guests."
      - text: "(Two) dogs barked."
        correct: true
      - text: "He bought (seven) books."
        correct: true
    explanation: "AP spells out one through nine in most uses. The others: The baby is (5) months old. → figure; There were (100) guests. → figure; The board is (8) feet long. → figure."
  - id: sort-figure-the-board-is-8
    prompt: "Pattern sort: which of these get the answer **figure**?"
    type: multiple
    options:
      - text: "He bought (seven) books."
      - text: "She has (three) brothers."
      - text: "There were (100) guests."
        correct: true
      - text: "The board is (8) feet long."
        correct: true
      - text: "They made (nine) trips."
    explanation: "AP uses figures from 10 up, and always for ages, money, percentages and dimensions. The others: She has (three) brothers. → word; They made (nine) trips. → word; He bought (seven) books. → word."
  - id: match-it-costs-6-dollars-or
    prompt: "Similar or dissimilar? Would you give the **same answer** for both?\n\n1. It costs (6) dollars, or \\$6.\n2. There were (100) guests."
    type: single
    options:
      - text: "Similar: same answer"
        correct: true
      - text: "Dissimilar: different answers"
    explanation: "“It costs (6) dollars, or \\$6.” and “There were (100) guests.”: both take **figure**."
  - id: match-about-4-agreed
    prompt: "Similar or dissimilar? Would you give the **same answer** for both?\n\n1. About (4)% agreed.\n2. He bought (seven) books."
    type: single
    options:
      - text: "Similar: same answer"
      - text: "Dissimilar: different answers"
        correct: true
    explanation: "“About (4)% agreed.” and “He bought (seven) books.”: the first takes **figure**, the second **word**."
  - id: forty-two-people-came
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "Forty-two people came."
        correct: true
      - text: "42 people came."
      - text: "Fourty-two people came."
    explanation: "Spell out a number that opens a sentence. *Forty* has no *u*."
  - id: the-population-is-8-250
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "The population is 8.250."
      - text: "The population is 8,250."
        correct: true
      - text: "The population is 82,50."
    explanation: "The US comma marks thousands."
  - id: the-price-rose-3-5
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "The price rose 3,5%."
      - text: "The price rose 3.5%."
        correct: true
      - text: "The price rose 3.5 %."
    explanation: "The US point marks decimals, with no space before %."
  - id: three-million-people
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "three million of people"
      - text: "three millions people"
      - text: "three million people"
        correct: true
    explanation: "*Million* stays singular after a number."
  - id: millions-of-people
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "million of people"
      - text: "millions people"
      - text: "millions of people"
        correct: true
    explanation: "Without a number: *millions of*."
  - id: she-lives-on-5th-avenue
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "She lives on 5th Avenue."
        correct: true
      - text: "She lives on 5rd Avenue."
      - text: "She lives on 5nd Avenue."
    explanation: "First, second, third: *1st, 2nd, 3rd*. The rest mostly take *th*."
  - id: the-22nd-of-june
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "the 22rd of June"
      - text: "the 22th of June"
      - text: "the 22nd of June"
        correct: true
    explanation: "It ends in *two*, so *nd*."
  - id: the-11th-hour
    prompt: "Which is standard in US writing?"
    type: single
    options:
      - text: "the 11th hour"
        correct: true
      - text: "the 11st hour"
      - text: "the 11nd hour"
    explanation: "11, 12 and 13 all take *th*."
---
## Learning objectives

- Apply the AP and Chicago cutoffs
- Avoid opening a sentence with a figure

## The short version

| Style | Spell out | Use figures |
|---|---|---|
| AP | one to nine | 10 and up; also ages, money, percentages, dimensions |
| Chicago (general) | one to one hundred, round hundreds and thousands | the rest |
| APA | zero to nine | 10 and up; units and statistics |

Do not start a sentence with a figure in AP, except a year. Rewrite: *The company hired 412 people*.

US speech drops *and* in whole numbers: *two hundred five*.

> **Regional radar:** Britain says *two hundred **and** five*. A US *billion* is a thousand million everywhere today, though older British texts meant a million million. India counts in *lakh* (100,000) and *crore* (10,000,000).

> **Cheat code:** AP: single digits in words.
