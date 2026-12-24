---
title: "Sequence-of-Returns Risk"
questions:
  - id: "order-without-flows"
    type: "single"
    prompt: "$100,000 is invested for two years with no deposits or withdrawals. In one case the returns are −20% and then +25%. In the other they are +25% and then −20%. What are the two final balances?"
    explanation: |-
      Multiplication does not depend on order.

      - 0.80 × 1.25 = 1.00, so $100,000.
      - 1.25 × 0.80 = 1.00, so $100,000.

      The arithmetic average is +2.5% a year and the compound average is 0%, the volatility drag from chapter 4. Both facts hold for either order.

      "$100,000 and $105,000" adds the average return twice in the second case.

      "$95,000 and $105,000" assumes that an early loss costs something even when no money moves in or out.

      "$105,000 in both cases" compounds nothing: it adds −20% and +25%.
    options:
      - text: "$100,000 and $105,000"
      - text: "$95,000 and $105,000"
      - text: "$100,000 in both cases"
        correct: true
      - text: "$105,000 in both cases"
  - id: "withdrawals-bad-first"
    type: "single"
    prompt: "A retiree starts with $100,000 and withdraws $10,000 at the end of each year. The two yearly returns are −20% and +25%, in one order or the other. How much *less* is left after two years when the bad year comes first?"
    explanation: |-
      Bad year first:

      - $100,000 × 0.80 − $10,000 = $70,000.
      - $70,000 × 1.25 − $10,000 = $77,500.

      Good year first:

      - $100,000 × 1.25 − $10,000 = $115,000.
      - $115,000 × 0.80 − $10,000 = $82,000.

      Difference: $82,000 − $77,500 = $4,500. Returns, average and withdrawals are identical. Only the order changed.

      "$0, because the average return is the same" is right only when no money moves.

      "$45,000" is the gap after the *first* year, $115,000 − $70,000. Most of it closes in the second.

      "$22,500" is the total fall from $100,000 in the bad order.
    options:
      - text: "$0, because the average return is the same"
      - text: "$45,000"
      - text: "$22,500"
      - text: "$4,500"
        correct: true
  - id: "contributions-bad-first"
    type: "single"
    prompt: "A worker starts with $100,000 and *adds* $10,000 at the end of each of two years. Which order of returns, −20% then +25% or the reverse, leaves the larger balance?"
    explanation: |-
      Bad year first:

      - $100,000 × 0.80 + $10,000 = $90,000.
      - $90,000 × 1.25 + $10,000 = $122,500.

      Good year first:

      - $100,000 × 1.25 + $10,000 = $135,000.
      - $135,000 × 0.80 + $10,000 = $118,000.

      The bad year first wins by $4,500. The $10,000 added after the fall then earns 25%. A saver buys at low prices early, which is the mirror image of the retiree, who sells at them.

      "The good year first, by $4,500" has the direction of the withdrawal case.

      "The good year first, by $45,000" compares balances after one year.

      "Neither, because order never matters" is true only without cash flows.
    options:
      - text: "The bad year first, by $4,500"
        correct: true
      - text: "The good year first, by $4,500"
      - text: "The good year first, by $45,000"
      - text: "Neither, because order never matters"
  - id: "average-covers-it-fallacy"
    type: "single"
    prompt: "A planner tells a new retiree: \"Your portfolio averages 7% a year. Withdraw 7% of the starting balance every year, raised with inflation, and you will never touch the principal.\" Which ideas from earlier chapters does this ignore?"
    explanation: |-
      Three things are missing.

      - *Inflation*: withdrawals that rise with prices need a 7% *real* return, and the 7% quoted is presumably nominal.
      - *Volatility drag*: an arithmetic average of 7% compounds at less than 7%.
      - *Sequence risk*: even a true long-run 7% arrives in random order, and poor early years combined with withdrawals can exhaust the money before the good years come.

      "Only fees, because the other effects cancel out" is false. Fees matter as well, and nothing cancels.

      "Only the tax on withdrawals" names a real cost and misses the main problem.

      "None, if the 7% average is accurate" is the fallacy. An accurate average still does not fix the order, the inflation or the compounding.
    options:
      - text: "Only fees, because the other effects cancel out"
      - text: "Inflation, volatility drag and the order of returns"
        correct: true
      - text: "Only the tax on withdrawals"
      - text: "None, if the 7% average is accurate"
  - id: "why-order-matters"
    type: "single"
    prompt: "Why do withdrawals make the order of returns matter?"
    explanation: |-
      A fixed withdrawal sells more shares when prices are low. Shares sold after a fall are not there for the recovery, so the later gain works on a smaller base. If the fall comes late, most withdrawals have already been taken at better prices.

      "Because later returns are always larger than early ones" is no part of the mechanism. The set of returns is the same in both orders.

      "Because withdrawals change the market's returns" is false for an individual.

      "Because the average return is lower when losses come first" is false. The average is the same by construction.
    options:
      - text: "Because later returns are always larger than early ones"
      - text: "Because withdrawals change the market's returns"
      - text: "Shares sold after a fall miss the recovery"
        correct: true
      - text: "Because the average return is lower when losses come first"
  - id: "what-reduces-it"
    type: "multiple"
    prompt: "Which steps reduce sequence-of-returns risk for someone about to retire? Select all that apply."
    explanation: |-
      The risk comes from selling volatile assets at low prices during the first years. A step helps if it reduces the selling or the volatility at that time.

      Correct:

      - "Keeping several years of planned withdrawals in short-term bonds and cash" means that stocks do not have to be sold in a slump.
      - "Being ready to spend less after a bad year" lowers the number of shares sold at the worst time.

      Wrong:

      - "Moving entirely into stocks, because they recover in the long run" raises volatility just when withdrawals begin.
      - "Withdrawing more in the first years, while the balance is large" empties the portfolio sooner and makes an early slump worse.
      - "Choosing the fund with the highest past average return" uses the one number that sequence risk ignores.
    options:
      - text: "Keeping several years of planned withdrawals in short-term bonds and cash"
        correct: true
      - text: "Being ready to spend less after a bad year"
        correct: true
      - text: "Moving entirely into stocks, because they recover in the long run"
      - text: "Withdrawing more in the first years, while the balance is large"
      - text: "Choosing the fund with the highest past average return"
---

## Learning objectives

- Show that order is irrelevant without cash flows and decisive with them.
- Trace the same returns through withdrawals and through contributions.
- Explain why the years around retirement carry the most risk.
- Name steps that reduce the risk, and what they cost.

## The invariant

**Layer: universal math.** Without deposits or withdrawals, the final balance is the start multiplied by all the growth factors, and a product does not depend on order. With cash flows, every flow is multiplied only by the factors that come *after* it. So the order matters, in opposite directions:

- **Withdrawing**, you want the good years first.
- **Contributing**, you want the good years last.

The effect is largest when the balance is largest relative to the flows still to come. For most people that is the decade around retirement, roughly five years on each side. The same crash is an opportunity at 28 and a threat at 63.

**Layer: behavioral trade-off.** Every defense has a price. More bonds and cash lower the expected return. Flexible spending means living with a variable budget. Working another year costs a year. An annuity transfers the risk to an insurer for a fee and gives up access to the money. Choose a mixture on purpose.

## Worked example

Five yearly returns: −30%, −10%, +10%, +20%, +30%. The arithmetic average is 4.0% and the compound average 1.6%. The code runs them forward and backward in three situations: $500,000 left alone, $500,000 with $40,000 withdrawn at each year end, and an empty account that receives $20,000 at each year end.

```python
returns = [-0.30, -0.10, 0.10, 0.20, 0.30]

def run(start, flow, order):
    balance = start
    for r in order:
        balance = balance * (1 + r) + flow
    return balance

for name, start, flow in [("no flows", 500_000, 0),
                          ("withdraw 40,000", 500_000, -40_000),
                          ("contribute 20,000", 0, 20_000)]:
    bad_first = run(start, flow, returns)
    good_first = run(start, flow, returns[::-1])
    print(f"{name:18s} bad first {bad_first:9,.0f}   good first {good_first:9,.0f}")
```

Output:

```bash
no flows           bad first   540,540   good first   540,540
withdraw 40,000    bad first   255,724   good first   386,356
contribute 20,000  bad first   142,408   good first    77,092
```

The first line is a tie, as it must be. The retiree who meets the bad years first ends with $130,632 less, after spending exactly the same $200,000. The saver who meets the bad years first ends with nearly *twice* as much, having paid in the same $100,000.

Look at the retiree's first year. After a 30% fall and one withdrawal, $310,000 is left. The next $40,000 is 12.9% of the portfolio, where the plan had assumed 8%. The plan did not change. The market changed what it meant.

## Where this shows up today

As of December 2026, many retirement tools report one projected balance based on an average return. That number contains no sequence risk at all. Better tools show a range from historical periods or simulations and let you set how spending responds to losses. Ask what happens if the first three years are bad, and look for the answer in the output.

## Pitfalls checklist

- Planning withdrawals from an average return.
- Entering retirement with the same stock share as at 35 because "stocks win in the long run".
- Panicking about a crash early in a career, when new contributions buy at low prices.
- Holding so much cash for safety that inflation becomes the larger risk.
- Treating a target-date fund as a guarantee. It lowers the stock share over time and can still fall.

## Key takeaways

- Order does not matter without cash flows. With withdrawals, early losses do lasting damage.
- For savers the effect is reversed: early losses followed by recovery help.
- The risk peaks in the years around retirement.
- Rule of thumb: before the first withdrawal, know where the next few years of spending will come from if stocks halve.

## Sources

- Bengen W. "Determining Withdrawal Rates Using Historical Data." *Journal of Financial Planning*, 1994.
- Milevsky M. *Are You a Stock or a Bond?* FT Press (human capital and the order of returns).
- US Department of Labor and US Securities and Exchange Commission. Investor bulletin on target date retirement funds, Investor.gov.
