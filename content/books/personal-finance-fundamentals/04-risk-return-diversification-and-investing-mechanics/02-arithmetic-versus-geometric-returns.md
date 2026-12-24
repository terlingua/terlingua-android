---
title: "Arithmetic Versus Geometric Returns"
questions:
  - id: "plus-minus-fifty"
    type: "single"
    prompt: "A portfolio gains 50% in one year and loses 50% in the next. What is the total change over the two years?"
    explanation: |-
      Returns multiply: 1.50 × 0.50 = 0.75, so the portfolio ends 25% lower.

      - $100 becomes $150, and then loses half of $150, which is $75.
      - The loss is taken from a larger base than the gain was.

      "No change, because the two cancel" adds the percentages. They have different bases, so they cannot be added.

      "A loss of 50%" ignores the first year.

      "A loss of 13.4%" is the compound rate *per year*: 0.75^(1/2) − 1. The question asks for the total.
    options:
      - text: "No change, because the two cancel"
      - text: "A loss of 25%"
        correct: true
      - text: "A loss of 50%"
      - text: "A loss of 13.4%"
  - id: "loss-recovery"
    type: "single"
    prompt: "A portfolio falls by 40%. What gain is needed to get back to the starting value, to the nearest whole percent?"
    explanation: |-
      After the loss, 60% of the money is left. It must grow by a factor of 1 ÷ 0.60 = 1.667, a gain of 67%.

      "40%" would bring the balance to 0.60 × 1.40 = 0.84 of the start.

      "60%" would bring it to 0.60 × 1.60 = 0.96, still 4% short.

      "100%" is the gain needed after a 50% loss.
    options:
      - text: "40%"
      - text: "60%"
      - text: "67%"
        correct: true
      - text: "100%"
  - id: "cagr-from-endpoints"
    type: "single"
    prompt: "An account grew from $10,000 to $17,000 in 8 years without deposits or withdrawals. What was its compound annual growth rate (CAGR), to one decimal place?"
    explanation: |-
      CAGR = `(end / start)^(1/years) - 1`.

      - $17,000 ÷ $10,000 = 1.70.
      - 1.70 raised to the power 1/8 = 1.0686.
      - CAGR = 6.9%.

      "8.8%" is 70% ÷ 8, which ignores compounding.

      "6.6%" is ln(1.70) ÷ 8, the continuously compounded rate. A yearly rate of 6.6% would give only $16,675.

      "70.0%" is the total gain over all eight years.
    options:
      - text: "8.8%"
      - text: "6.6%"
      - text: "70.0%"
      - text: "6.9%"
        correct: true
  - id: "average-return-advertisement"
    type: "single"
    prompt: "A fund advertises \"an average annual return of 10%\". Its last three years were +60%, −40% and +10%. What did an investor who held $10,000 throughout actually experience?"
    explanation: |-
      The advertisement uses the arithmetic mean: (60% − 40% + 10%) ÷ 3 = 10%. Money compounds, so follow the balance.

      - $10,000 × 1.60 = $16,000.
      - $16,000 × 0.60 = $9,600.
      - $9,600 × 1.10 = $10,560.

      That is a compound rate of 1.8% a year. The 10% is a correct average of three numbers and a poor description of what happened to the money. US rules for fund advertisements require standardized compound returns for this reason; informal pitches often do not follow them.

      "$13,310, a compound rate of 10% a year" is what the advertisement suggests: $10,000 × 1.10 × 1.10 × 1.10.

      "$13,000, or 10% a year without compounding" adds the average three times.

      "$9,600, an overall loss" stops after the second year.
    options:
      - text: "$10,560, a compound rate of about 1.8% a year"
        correct: true
      - text: "$13,310, a compound rate of 10% a year"
      - text: "$13,000, or 10% a year without compounding"
      - text: "$9,600, an overall loss"
  - id: "daily-leverage-round-trip"
    type: "single"
    prompt: "An index rises 10% on one day and falls 9.0909% the next, which returns it exactly to its starting value. A fund delivers twice the index's *daily* return, before costs. Where does the fund end, compared with its start?"
    explanation: |-
      - Index: 1.10 × 0.909091 = 1.0000.
      - Fund, day 1: +20%, factor 1.20.
      - Fund, day 2: −18.1818%, factor 0.818182.
      - Fund total: 1.20 × 0.818182 = 0.9818, a loss of 1.8%.

      Doubling each daily return doubles the volatility, and volatility costs growth. The fund did what it promised on each day. Over longer periods its result depends on the path, which is why such funds do not deliver twice the index's yearly return.

      "Unchanged, like the index" applies the multiple to the two-day return of zero.

      "Up 1.8%" has the sign reversed.

      "Down 9.1%" repeats the index's fall on the second day.
    options:
      - text: "Unchanged, like the index"
      - text: "Down 1.8%"
        correct: true
      - text: "Up 1.8%"
      - text: "Down 9.1%"
  - id: "volatility-drag"
    type: "multiple"
    prompt: "Which statements about arithmetic and geometric average returns are correct? Select all that apply."
    explanation: |-
      Correct:

      - "The geometric average is never above the arithmetic average" is a mathematical inequality. They are equal only if every return is the same.
      - "At the same arithmetic average, a more volatile portfolio grows less": roughly, geometric ≈ arithmetic − variance ÷ 2.

      Wrong:

      - "Volatility drag is a cost charged by fund managers" is false. It is a property of multiplication. Fees come on top of it.
      - "A steady 8% and a volatile average of 8% build the same wealth" contradicts the inequality.
      - "The geometric average is the arithmetic average after inflation" confuses compounding with the difference between real and nominal returns.
    options:
      - text: "Volatility drag is a cost charged by fund managers"
      - text: "A steady 8% and a volatile average of 8% build the same wealth"
      - text: "The geometric average is never above the arithmetic average"
        correct: true
      - text: "At the same arithmetic average, a more volatile portfolio grows less"
        correct: true
      - text: "The geometric average is the arithmetic average after inflation"
---

## Learning objectives

- Compound a series of returns instead of adding them.
- Compute a CAGR and the gain needed to recover from a loss.
- Estimate volatility drag.
- Spot advertisements that quote the wrong average.

## The invariant

**Layer: universal math.** Returns multiply. After returns r₁, r₂, … the money has been multiplied by (1 + r₁) × (1 + r₂) × …, and the constant yearly rate that gives the same result is the *geometric* average, also called the compound annual growth rate:

CAGR = `(end / start)^(1/years) - 1`

The *arithmetic* average adds the returns and divides by their number. It answers a different question: what is the best single guess for one random year? For money that stays invested, the geometric average is the one that matches the account balance.

The geometric average is never larger, and the gap grows with volatility σ:

geometric ≈ arithmetic − σ² ÷ 2

One line of algebra shows why. A gain and a loss of the same size r leave you with (1 + r)(1 − r) = 1 − r², which is always below 1. This is called *volatility drag*. Nobody charges it. It follows from multiplying.

## Worked example

Four portfolios have the same arithmetic average, 8%. Each alternates between a good year (8% plus the swing) and a bad year (8% minus the swing) for 20 years, starting from $10,000.

| Swing | Geometric average | σ² ÷ 2 estimate | After 20 years |
|---|---|---|---|
| 0% | 8.0% | 8.0% | $46,610 |
| 10% | 7.5% | 7.5% | $42,764 |
| 20% | 6.1% | 6.0% | $32,880 |
| 30% | 3.7% | 3.5% | $20,880 |

All four could print "average annual return: 8%" in a brochure. The last one ends with less than half the money of the first.

Large losses hurt for the same reason. A 10% loss needs an 11% gain to recover, a 20% loss needs 25%, a 50% loss needs 100%, and an 80% loss needs 400%. Avoiding ruinous losses is worth more than catching the best years, which is an argument for diversification and against borrowing to invest.

## Where this shows up today

As of December 2026, leveraged and inverse funds that reset daily are available in most US brokerage apps, including funds on single stocks. The SEC and FINRA have warned for years that they are built for one-day holding periods. In a market that moves sideways with large swings, a long-term holder can lose money while the index ends flat, exactly as the arithmetic predicts.

## Pitfalls checklist

- Accepting an "average return" without asking whether it is compound.
- Adding yearly returns to get a total.
- Believing that a 30% gain makes up for a 30% loss.
- Holding a daily-reset leveraged fund for months.
- Comparing two investments by average return and ignoring how much they swing.

## Key takeaways

- Money compounds at the geometric average. The arithmetic average is at least as high and often flattering.
- Volatility costs about σ² ÷ 2 a year in growth.
- The gain needed after a loss L is L ÷ (1 − L).
- Rule of thumb: ask for the starting value, the ending value and the years, and compute the CAGR yourself.

## Sources

- Bodie Z, Kane A, Marcus A. *Investments*. McGraw-Hill (arithmetic and geometric averages).
- Bernstein W. *The Intelligent Asset Allocator*. McGraw-Hill (volatility and compound returns).
- US Securities and Exchange Commission and FINRA. Investor alert on leveraged and inverse ETFs, Investor.gov.
- Securities Act Rule 482, 17 CFR 230.482 (standardized performance in fund advertisements).
