---
title: "Human Capital and Equity Compensation"
questions:
  - id: "pv-of-earnings"
    type: "single"
    prompt: "A worker expects to earn $70,000 after tax, in today's prices, at the end of each of the next 30 years. Discounted at a real 4% a year, what is this income worth today, to the nearest thousand dollars?"
    explanation: |-
      Use the present value of an annuity: `C * (1 - (1 + i)^-n) / i`.

      - (1 − 1.04^−30) ÷ 0.04 = 17.292.
      - $70,000 × 17.292 = $1,210,000.

      For many working people this *human capital* is worth more than everything in their accounts. It explains why disability cover matters, why career decisions outweigh fund choices, and why savings should not depend on the same employer.

      "$2,100,000" adds 30 years of pay without discounting.

      "$1,750,000" is $70,000 ÷ 0.04, the value of income that never ends.

      "$3,926,000" compounds the payments forward to year 30 instead of back to today.
    options:
      - text: "$2,100,000"
      - text: "$1,210,000"
        correct: true
      - text: "$1,750,000"
      - text: "$3,926,000"
  - id: "compounding-raise"
    type: "single"
    prompt: "An engineer negotiates a starting salary $5,000 higher than the first offer. All later raises are 3% a year, applied to the current salary. How much more does she earn in total over the first 10 years, before tax, to the nearest dollar?"
    explanation: |-
      The extra amount grows with every raise: $5,000 in year 1, $5,150 in year 2, rising to $6,524 in year 10. This is the future value formula for ten payments growing at 3%:

      $5,000 × `(1.03^10 - 1) / 0.03` = $57,319.

      A single negotiation keeps paying every year. The figure leaves out bonuses and matches that are computed as a percentage of pay.

      "$50,000" forgets that raises apply to the higher base.

      "$6,524" is the extra pay in year 10 alone.

      "$67,196" applies ten years of growth to every one of the ten years.
    options:
      - text: "$50,000"
      - text: "$6,524"
      - text: "$57,319"
        correct: true
      - text: "$67,196"
  - id: "vest-equals-cash-bonus"
    type: "single"
    prompt: "Restricted stock units (RSUs) worth $20,000 vest today. Tax is due on $20,000 of ordinary income whether the shares are kept or sold. What is an employee doing, financially, if she keeps them all?"
    explanation: |-
      At vesting the shares become ordinary property. She could sell them at once with almost no further gain or tax and hold cash. Keeping them is therefore the same decision as receiving a $20,000 cash bonus and buying $20,000 of the employer's stock with it. If she would not do that with a bonus, the reason for doing it with shares is habit.

      "She is avoiding tax until she sells" is false. The value at vesting is taxed now in either case. Only later price changes are taxed at sale.

      "She is keeping a guaranteed bonus" is false. The price can fall from the first minute.

      "She is getting the shares at a discount" is false. After the tax she owns them at their market value, like any other buyer.
    options:
      - text: "She is avoiding tax until she sells"
      - text: "She is keeping a guaranteed bonus"
      - text: "She is getting the shares at a discount"
      - text: "The same as buying the stock today with a cash bonus"
        correct: true
  - id: "double-taxed-basis"
    type: "single"
    prompt: "100 RSUs vested at $80 a share, and $8,000 was reported as wages. A year and a half later the employee sells all 100 shares at $85. Her broker's form shows a cost basis of $0, so she reports a gain of $8,500. What is the mistake?"
    explanation: |-
      The $8,000 was already taxed as wages, so it is her basis.

      - Correct gain: $8,500 − $8,000 = $500.
      - With a basis of $0 she would pay tax on the $8,000 a second time.

      Brokers sometimes report a missing or incomplete basis for shares received as compensation. The correction is made on the tax return. The companion book `taxes-for-dummies-2026` covers the forms.

      "She should report no gain, because RSUs are taxed only once" goes too far. The $500 of growth after vesting has not been taxed yet.

      "She should report the $8,500 as wages" repeats the double taxation in a different place.

      "The gain is right, but the sale came too early" is false. A holding period of a year and a half counts as long-term.
    options:
      - text: "Her basis is the $8,000 already taxed as wages, so the gain is $500"
        correct: true
      - text: "She should report no gain, because RSUs are taxed only once"
      - text: "She should report the $8,500 as wages"
      - text: "The gain is right, but the sale came too early"
  - id: "options-overview"
    type: "multiple"
    prompt: "Which general statements about US employee stock options are correct? Select all that apply."
    explanation: |-
      Correct:

      - "With a non-qualified option (NSO), the spread at exercise is taxed as ordinary income": market price minus exercise price counts as wages.
      - "Exercising an incentive stock option (ISO) creates no regular income tax, but the spread can count toward the alternative minimum tax": the regular tax comes at sale, at long-term rates if holding periods are met.

      Wrong:

      - "Both kinds are normally taxed on the day they are granted" is false. A grant at fair market value is usually not taxed.
      - "An option is worthless whenever the share price is at the exercise price" confuses value today if exercised with value. With time left, the price may still rise.
      - "An option with an exercise price above the market price should be exercised before it expires" is false. That would mean paying more than the shares cost in the market.
    options:
      - text: "Both kinds are normally taxed on the day they are granted"
      - text: "An option is worthless whenever the share price is at the exercise price"
      - text: "An option with an exercise price above the market price should be exercised before it expires"
      - text: "With a non-qualified option (NSO), the spread at exercise is taxed as ordinary income"
        correct: true
      - text: "Exercising an incentive stock option (ISO) creates no regular income tax, but the spread can count toward the alternative minimum tax"
        correct: true
  - id: "withholding-shortfall"
    type: "single"
    prompt: "RSUs worth $8,000 vest. Assume the employer withholds federal income tax at the flat 22% rate allowed for supplemental wages, while the employee's marginal federal rate is 35%. How much additional federal income tax will be due on this vest?"
    explanation: |-
      - Tax owed: 35% × $8,000 = $2,800.
      - Withheld: 22% × $8,000 = $1,760.
      - Shortfall: $1,040, or 13% of the value.

      Withholding is a payment on account and not the final tax. With large vests the shortfall can reach tens of thousands of dollars by April. The usual remedies are to raise withholding on regular pay, make estimated payments, or sell extra shares and set the cash aside.

      "$0, because tax was withheld at vesting" treats withholding as the final tax.

      "$1,760" is the amount already withheld.

      "$2,800" is the whole tax, without credit for what was withheld.
    options:
      - text: "$0, because tax was withheld at vesting"
      - text: "$1,760"
      - text: "$1,040"
        correct: true
      - text: "$2,800"
---

## Learning objectives

- Value future earnings as an asset.
- Show how a small difference in starting pay compounds.
- Treat a vest as a cash bonus with an extra step.
- Read the tax timing of RSUs, NSOs and ISOs in outline.

## The invariant

**Layer: universal math.** *Human capital* is the present value of your future earnings. Early in a career it is large and nearly all of your wealth. It shrinks with each working year while savings grow, so a career is a slow conversion of one into the other. Anything that raises pay early compounds, because later raises are percentages of a higher base.

**Layer: universal economics.** Human capital has its own risk. A civil servant's future pay behaves somewhat like a bond. A startup engineer's behaves more like a stock, and it moves with one company and one industry. A sensible portfolio leans *away* from that risk. Equity pay leans toward it unless you act.

**Layer: jurisdiction-specific rule.** The common US forms differ mainly in *when* tax falls:

| | RSU | NSO | ISO |
|---|---|---|---|
| What you get | Shares at vesting | Right to buy at a fixed price | Right to buy at a fixed price |
| At vesting | Value taxed as wages | Usually nothing | Nothing |
| At exercise | Not applicable | Spread taxed as wages | No regular tax; spread may count for AMT |
| At sale | Gain since vesting | Gain since exercise | Whole gain, long-term if holding periods are met |

This is an outline of general mechanics and not tax advice. Private-company shares, early exercise and AMT planning deserve a professional.

## Worked example

Three employees each hold a grant for 100 shares. The market price is $80 when the RSUs vest or the options are exercised, and $110 when the shares are sold more than a year later. The options have an exercise price of $20. Ordinary income is taxed at 35% and long-term gains at 15%. AMT is ignored.

| | RSU | NSO | ISO, holding periods met |
|---|---|---|---|
| Paid to exercise | $0 | $2,000 | $2,000 |
| Tax at vesting or exercise | 35% × $8,000 = $2,800 | 35% × $6,000 = $2,100 | $0 |
| Tax at sale | 15% × $3,000 = $450 | 15% × $3,000 = $450 | 15% × $9,000 = $1,350 |
| Kept from $11,000 of sale proceeds | $7,750 | $6,450 | $7,650 |

The ISO column looks attractive because of the tax rate. The table hides the risk: its holder paid $2,000 and carried a concentrated position for over a year to get that rate. If the price had fallen to $20, the tax advantage would have been a percentage of nothing.

For RSUs the lesson is simpler. The tax at vesting is the same whether you sell or keep, so the default of selling at vesting and diversifying costs almost nothing in tax.

## Where this shows up today

As of December 2026, US employers may withhold a flat 22% on supplemental wages up to $1,000,000 a year, which includes most RSU income. Many technology employees have marginal rates of 32% to 37%, so a shortfall is common. Offer letters often quote a grant's total value over four years at today's price. Divide by the vesting years and discount for risk before comparing it with salary.

## Pitfalls checklist

- Counting unvested shares as savings.
- Assuming that withholding at vesting covers the tax.
- Holding every vest until most of your net worth is one stock.
- Exercising ISOs late in the year without an AMT estimate.
- Letting options expire, or forgetting the short window to exercise after leaving a job.

## Key takeaways

- Future pay is usually the largest asset of a working household. Insure it, and do not double your exposure to the same employer.
- Early raises compound through every later one.
- Keeping vested RSUs equals buying the stock with a cash bonus.
- Rule of thumb: sell at vesting, set tax money aside, invest the rest broadly, and keep only what you would buy.

## Sources

- Becker G. *Human Capital*. University of Chicago Press, 1964.
- Internal Revenue Service. Topic No. 427, Stock Options; Publication 525, *Taxable and Nontaxable Income*; Publication 15, *Employer's Tax Guide* (supplemental wages).
- Bodie Z, Merton R, Samuelson W. "Labor Supply Flexibility and Portfolio Choice in a Life Cycle Model." *Journal of Economic Dynamics and Control*, 1992.
