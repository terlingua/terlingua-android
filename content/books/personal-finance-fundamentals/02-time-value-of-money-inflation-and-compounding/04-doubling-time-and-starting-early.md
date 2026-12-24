---
title: "Doubling Time and Starting Early"
questions:
  - id: "exact-doubling"
    type: "single"
    prompt: "Money grows at 7% a year, compounded yearly. Using the exact formula, how long does it take to double, to one decimal place?"
    explanation: |-
      Solve 1.07^t = 2 with logarithms: t = ln(2) ÷ ln(1.07) = 0.693147 ÷ 0.067659 = 10.2 years.

      The Rule of 72 gives 72 ÷ 7 = 10.3 years, which is close enough for a mental estimate.

      "14.3 years" is 100 ÷ 7. That is the doubling time with *simple* interest.

      "9.9 years" is 69.3 ÷ 7, the shortcut for continuous compounding.

      "7.2 years" swaps the roles of the numbers. It is about how long doubling takes at 10%.
    options:
      - text: "14.3 years"
      - text: "9.9 years"
      - text: "10.2 years"
        correct: true
      - text: "7.2 years"
  - id: "rule-error-at-high-rates"
    type: "single"
    prompt: "Unpaid debt grows at an effective 24% a year. Compare the Rule of 72 with the exact doubling time."
    explanation: |-
      - Rule of 72: 72 ÷ 24 = 3.0 years.
      - Exact: ln(2) ÷ ln(1.24) = 3.22 years.

      The rule says the debt doubles sooner than it really does, by about 0.2 years. The approximation is tuned for rates near 8%. Above that it gives times that are too short, below it times that are slightly too long.

      "The rule says 3.0 years and the exact answer is 2.8 years" has the error in the wrong direction.

      "Both give 3.0 years, because the rule is exact" is false. The rule is an approximation of a logarithm.

      "The rule says 3.0 years and the exact answer is 4.2 years" uses simple interest for the exact figure, 100 ÷ 24.
    options:
      - text: "The rule says 3.0 years and the exact answer is 2.8 years"
      - text: "Both give 3.0 years, because the rule is exact"
      - text: "The rule says 3.0 years and the exact answer is 4.2 years"
      - text: "The rule says 3.0 years and the exact answer is 3.2 years"
        correct: true
  - id: "ten-early-years"
    type: "single"
    prompt: "At 7% a year, Early invests $5,000 at the end of each year for 10 years, then adds nothing for 30 years. Late waits 10 years, then invests $5,000 at the end of each year for 30 years. Both stop at year 40. Who has more?"
    explanation: |-
      - Early, after 10 years: $5,000 × `(1.07^10 - 1) / 0.07` = $69,082.
      - Early, 30 years later: $69,082 × 1.07^30 = $69,082 × 7.612255 = $525,872.
      - Late, after 30 deposits: $5,000 × `(1.07^30 - 1) / 0.07` = $472,304.

      Early paid in $50,000 and Late $150,000, yet Early ends $53,568 ahead, because each early dollar had three to four decades to grow.

      "Late, because $150,000 went in instead of $50,000" compares deposits and ignores the time each one had.

      "They tie, because the rate is the same" ignores both timing and amounts.

      "Late, by about $403,000" compares Late's final balance with Early's balance at year 10, before its 30 years of growth.
    options:
      - text: "Early, by about $54,000"
        correct: true
      - text: "Late, because $150,000 went in instead of $50,000"
      - text: "They tie, because the rate is the same"
      - text: "Late, by about $403,000"
  - id: "doubles-every-three-years-pitch"
    type: "single"
    prompt: "A promoter says: \"Our strategy doubles your money every three years. That is quite normal for a good investor.\" What yearly return is being claimed?"
    explanation: |-
      Solve `(1 + r)^3 = 2`: r = `2^(1/3) - 1` = 0.2599, or about 26% a year.

      Now test the word "normal". At 26% a year, $10,000 would become $10,240,000 after 30 years, which is ten doublings. Broad US stocks have grown by roughly 10% a year over the long run, with severe losses on the way. A claim of steady growth at two to three times that pace needs extraordinary evidence.

      "About 33%, which is 100% divided by three" uses simple interest.

      "About 12%, close to the long-run growth of stocks" is not what the claim says. At 12%, doubling takes about six years.

      "About 6%, close to the yield of a safe bond" is further off still. At 6%, doubling takes about twelve years.
    options:
      - text: "About 33%, which is 100% divided by three"
      - text: "About 26%, far above what broad stock markets have sustained"
        correct: true
      - text: "About 12%, close to the long-run growth of stocks"
      - text: "About 6%, close to the yield of a safe bond"
  - id: "when-early-start-wins"
    type: "multiple"
    prompt: "Early invests $5,000 at the end of each year for 10 years and stops. Late then invests $5,000 a year for the next 30 years. After 40 years Early and Late have $139,129 and $237,877 at a 3% return, and $525,872 and $472,304 at 7%. Which statements are correct? Select all that apply."
    explanation: |-
      Early wins when `((1 + r)^10 - 1) * (1 + r)^30` is larger than `(1 + r)^30 - 1`. The rate decides, and the break-even is about 6.3%.

      Correct:

      - "Which saver ends ahead depends on the rate of return": Late is ahead at 3% and Early at 7%.
      - "The higher the return, the more the ten early deposits are worth relative to the thirty later ones": the ratio rises from 0.58 at 3% to 1.48 at 9%.

      Wrong:

      - "Early ends ahead at any positive return" is the popular version of the story. At 3%, Early has $139,129 and Late $237,877.
      - "Early ends ahead at 7% because Early deposited more money" is false. Early deposited a third as much.
      - "Someone who missed the first ten years gains nothing by starting now" does not follow. Late still turns $150,000 into $472,304 at 7%.
    options:
      - text: "The higher the return, the more the ten early deposits are worth relative to the thirty later ones"
        correct: true
      - text: "Early ends ahead at any positive return"
      - text: "Early ends ahead at 7% because Early deposited more money"
      - text: "Someone who missed the first ten years gains nothing by starting now"
      - text: "Which saver ends ahead depends on the rate of return"
        correct: true
  - id: "count-the-doublings"
    type: "single"
    prompt: "Use the Rule of 72 to estimate what $10,000 becomes after 45 years at 8% a year."
    explanation: |-
      - Doubling time: 72 ÷ 8 = 9 years.
      - Doublings in 45 years: 45 ÷ 9 = 5.
      - Growth: 2 × 2 × 2 × 2 × 2 = 32 times.
      - Estimate: 32 × $10,000 = $320,000.

      The exact value is $10,000 × 1.08^45 = $319,204, so the estimate is off by about 0.2%.

      "About $100,000" adds five doublings as if each were worth 100% of the start and doubles once more: 5 × 2 × $10,000. Doublings multiply; they do not add.

      "About $46,000" uses simple interest: $10,000 × (1 + 45 × 0.08).

      "About $50,000" multiplies by the number of doublings instead of doubling five times.
    options:
      - text: "About $100,000"
      - text: "About $46,000"
      - text: "About $50,000"
      - text: "About $320,000"
        correct: true
---

## Learning objectives

- Compute an exact doubling time and compare it with the Rule of 72.
- Say when the rule overstates and when it understates.
- Turn a claim like "doubles every three years" into a yearly return.
- Compare starting early with saving more later, and know what the result depends on.

## The invariant

**Layer: universal math.** At a constant rate r per year, money doubles after

`t = ln(2) / ln(1 + r)`

years. The starting amount does not matter. The Rule of 72 approximates this as 72 ÷ (rate in percent). It works because 72 has many divisors and because the approximation happens to be accurate around 8%, the range people ask about most.

| Rate | Exact years | Rule of 72 |
|---|---|---|
| 2% | 35.0 | 36.0 |
| 4% | 17.7 | 18.0 |
| 8% | 9.0 | 9.0 |
| 12% | 6.1 | 6.0 |
| 24% | 3.2 | 3.0 |

At high rates the rule is optimistic about speed: it says money, or debt, doubles sooner than it does.

Doublings multiply. Five of them turn 1 into 32, not into 10. The last doubling adds as much as everything before it, so the years at the *end* of a long horizon produce the most money, and an early start is what buys those years.

## Worked example

Early invests $5,000 at the end of each year for 10 years and then stops for good. Late starts where Early stops and invests $5,000 a year for 30 years. Early pays in $50,000, Late $150,000. After 40 years:

| Return | Early | Late | Ahead |
|---|---|---|---|
| 3% | $139,129 | $237,877 | Late |
| 5% | $271,805 | $332,194 | Late |
| 7% | $525,872 | $472,304 | Early |
| 9% | $1,007,875 | $681,538 | Early |

The popular version of this table shows only a high return and concludes that starting early always wins. It does not. Below about 6.3% a year, thirty deposits beat ten. A time advantage is leverage on the rate of return: strong when returns are high, weak when they are low. Since nobody knows the future rate, the safe conclusion is modest. Starting early helps at any positive return, and it does not excuse stopping.

The other conclusion matters more to anyone past 35. Late did well at every rate in the table.

## Where this shows up today

As of December 2026, retirement calculators from plan providers and charts on social media often assume returns of 8% to 12% a year without subtracting inflation. Apply the doubling test to them. At 12%, forty years contain more than six doublings, a factor of about 93. Change the assumption to a lower, inflation-adjusted rate and see whether the plan still works.

## Pitfalls checklist

- Using the Rule of 72 for card debt or other high rates and trusting it to the month.
- Believing that ten early years beat thirty later ones whatever the return.
- Deciding that it is too late to start, when the next decades still count.
- Accepting a claimed doubling time without converting it to a yearly return.
- Projecting a high nominal return and reading the result in today's prices.

## Key takeaways

- Exact doubling time is `ln(2) / ln(1 + r)`. 72 ÷ rate is a good estimate between about 4% and 12%.
- Doublings multiply, so the final years of a long horizon matter most.
- An early start is leverage on the return, not a guarantee.
- Rule of thumb: ask of any claim, "How many doublings is that, and who has ever kept that up?"

## Sources

- Fisher I. *The Theory of Interest*. Macmillan, 1930.
- Malkiel B. *A Random Walk Down Wall Street*. W. W. Norton (time and compounding, long-run market returns).
- Siegel J. *Stocks for the Long Run*. McGraw-Hill (historical returns of US stocks).
