---
title: "Debt Avalanche Versus Debt Snowball"
questions:
  - id: "avalanche-target"
    type: "single"
    prompt: "A household has three debts: a $12,000 card at 24%, a $1,500 store account at 12% and a $5,000 loan at 8%. It pays every minimum and has money left over. Where does the *avalanche* method send the extra money first?"
    explanation: |-
      The avalanche method ranks debts by interest rate and ignores balances. The card has the highest rate, 24%, so each extra dollar there stops the most interest.

      "To the $1,500 store account, because it will be gone soonest" is the snowball method, which ranks by balance.

      "To the $5,000 loan, because it has the lowest rate" reverses the ranking. This is the debt where an extra dollar saves the least.

      "Equally to all three, to be fair to each lender" spreads the money over cheaper debts, so part of it earns 8% or 12% when it could earn 24%.
    options:
      - text: "To the $1,500 store account, because it will be gone soonest"
      - text: "To the $5,000 loan, because it has the lowest rate"
      - text: "To the $12,000 card, because it has the highest rate"
        correct: true
      - text: "Equally to all three, to be fair to each lender"
  - id: "one-year-of-interest"
    type: "single"
    prompt: "An extra $1,000 can go to a card at 24% or to a loan at 8%. Using simple yearly interest, how much more does the household save over the next year by choosing the card?"
    explanation: |-
      - Card: 24% × $1,000 = $240 of interest avoided.
      - Loan: 8% × $1,000 = $80 of interest avoided.
      - Difference: $240 − $80 = $160.

      The balance of each debt does not enter the calculation. Only the rate decides what the next dollar is worth.

      "$240" is the saving on the card alone, without the $80 given up on the loan.

      "$320" adds the two savings, but the same $1,000 can be used only once.

      "$0, because total debt falls by $1,000 either way" is right about today's total and ignores the interest that follows.
    options:
      - text: "$240"
      - text: "$320"
      - text: "$0, because total debt falls by $1,000 either way"
      - text: "$160"
        correct: true
  - id: "first-month-split"
    type: "single"
    prompt: "Debts: $12,000 at 24% APR, $1,500 at 12% and $5,000 at 8%, all accruing monthly at APR ÷ 12. The household pays $700 in total this month. By how much does its total debt fall, to the nearest dollar?"
    explanation: |-
      Interest for the month:

      - $12,000 × 2% = $240.00.
      - $1,500 × 1% = $15.00.
      - $5,000 × 0.6667% = $33.33.
      - Total: $288.33.

      Debt falls by $700 − $288.33 = $411.67, or $412. This is true whichever debt receives the extra money this month. The choice of target changes the interest from *next* month on.

      "$700" ignores interest.

      "$288" is the interest, not the reduction.

      "$460" counts only the card's interest, $700 − $240.
    options:
      - text: "$412"
        correct: true
      - text: "$700"
      - text: "$288"
      - text: "$460"
  - id: "consolidation-pitch"
    type: "single"
    prompt: "A borrower owes $15,000 at 18%, on track to be repaid in 3 years at $542.29 a month. A lender offers: \"Consolidate at 14% over 7 years and pay just $281.10 a month. You save money!\" What is wrong?"
    explanation: |-
      Compare total interest, not monthly payments.

      - Current loan: 36 × $542.29 − $15,000 = $4,522.
      - Consolidation: 84 × $281.10 − $15,000 = $8,612.
      - Extra cost: $4,090.

      The rate is lower, but the debt lasts more than twice as long. A lower rate helps only if the term does not stretch. Paying $542.29 a month on the 14% loan really would save money.

      "Nothing, because 14% is lower than 18%" looks at one of the two numbers that decide the cost.

      "The new payment does not even cover the interest" is false. First-month interest is $175, well below $281.10.

      "Consolidation always damages a credit score" is a claim about something else, and "always" makes it false.
    options:
      - text: "Nothing, because 14% is lower than 18%"
      - text: "Total interest rises by about $4,090, because the term more than doubles"
        correct: true
      - text: "The new payment does not even cover the interest"
      - text: "Consolidation always damages a credit score"
  - id: "when-orders-coincide"
    type: "single"
    prompt: "In which situation do avalanche and snowball give exactly the same payoff order?"
    explanation: |-
      Avalanche sorts by rate, highest first. Snowball sorts by balance, smallest first. The two lists are identical when the debts with higher rates also have smaller balances, all the way down the list. In that case there is nothing to choose.

      "When all balances are equal" leaves the snowball without a ranking, while the avalanche still has one.

      "When all rates are equal" does the reverse. The avalanche is then indifferent, so the snowball order costs nothing extra, but the avalanche itself gives no order.

      "When the household makes only minimum payments" means there is no extra money to direct, so neither method is being used.
    options:
      - text: "When all balances are equal"
      - text: "When all rates are equal"
      - text: "When a smaller balance always comes with a higher rate"
        correct: true
      - text: "When the household makes only minimum payments"
  - id: "honest-comparison"
    type: "multiple"
    prompt: "Which statements fairly compare the two methods, assuming the same monthly budget and no new debt? Select all that apply."
    explanation: |-
      Correct:

      - "Avalanche never costs more total interest than snowball": sending each extra dollar to the highest rate minimizes the interest that accrues, so the best snowball can do is tie.
      - "Snowball can be the better choice for someone who would otherwise give up": a plan that is finished beats a cheaper plan that is abandoned. This is a judgment about behavior and not a claim about arithmetic.

      Wrong:

      - "Snowball is cheaper, because accounts are closed faster" confuses the number of accounts with the interest rate.
      - "Both cost the same, because the monthly payment is the same" ignores that the payments are split differently between interest and principal.
      - "Avalanche requires a larger monthly budget" is false. Both use the same money in a different order.
    options:
      - text: "Snowball can be the better choice for someone who would otherwise give up"
        correct: true
      - text: "Snowball is cheaper, because accounts are closed faster"
      - text: "Both cost the same, because the monthly payment is the same"
      - text: "Avalanche requires a larger monthly budget"
      - text: "Avalanche never costs more total interest than snowball"
        correct: true
---

## Learning objectives

- Apply the avalanche and snowball orders to the same debts.
- Compute how much interest the choice costs.
- Judge a consolidation offer by total cost.
- Describe the trade-off between arithmetic and motivation without taking sides.

## The invariant

**Layer: universal math.** Suppose a household pays a fixed total each month, covers every minimum and adds no new debt. The next extra dollar stops interest at the rate of the debt it is applied to. Total interest is therefore lowest when extra money always goes to the highest rate. This is the **avalanche** order. Balances do not matter to the ranking.

The **snowball** order sends extra money to the smallest balance first. When a debt is cleared, its whole payment rolls into the next one, in both methods. That roll-over does most of the work, and both share it.

**Layer: behavioral trade-off.** Snowball closes accounts sooner, and studies of repayment behavior find that visible progress, such as closing an account, helps many people keep going. The price of that motivation is a number you can calculate in advance. If the gap is small and early wins matter to you, snowball is a reasonable purchase. If the gap is large, look for motivation somewhere cheaper.

## Worked example

The debts total $18,500. The budget is $700 a month: $460 of minimums and $240 of extra.

| Debt | Balance | APR | Minimum |
|---|---|---|---|
| Card | $12,000 | 24% | $300 |
| Store account | $1,500 | 12% | $40 |
| Loan | $5,000 | 8% | $120 |

Simulating both orders month by month:

| | Avalanche | Snowball |
|---|---|---|
| Order of attack | Card, store, loan | Store, loan, card |
| First account closed | Month 30 | Month 6 |
| Debt-free | Month 34 | Month 36 |
| Total interest | $5,136 | $6,617 |

Snowball costs $1,482 more, about 8.0% of the original debt, and two extra months. In return it closes its first account two years earlier. Both columns are real information. Someone who knows only the interest row, or only the first-account row, is missing half of the decision.

A compromise is possible. Clear a very small debt first if it takes a month or two, then switch to the highest rate.

## Where this shows up today

As of December 2026, many banking and budgeting apps include a payoff planner that offers both orders. Check that it lets you enter each rate and minimum, and that it holds the total payment constant when a debt is cleared. Some "debt relief" advertisements describe something else: settlement firms that ask people to stop paying creditors while fees accumulate. That is not a repayment method.

## Pitfalls checklist

- Choosing a debt because its balance annoys you and never computing what that costs.
- Letting freed-up payments drift back into spending when an account closes.
- Judging a consolidation loan by its monthly payment.
- Consolidating card debt and then running the cards up again.
- Skipping a minimum somewhere to pay extra elsewhere. Late fees and penalty rates undo the gain.

## Key takeaways

- Highest rate first minimizes interest. Smallest balance first closes accounts sooner.
- The difference between them is a number. Compute it before arguing about it.
- Keep the total payment constant until the last debt is gone.
- Rule of thumb: avalanche by default, snowball if it is what keeps you going, and either one over drifting.

## Sources

- Gal D, McShane B. "Can Small Victories Help Win the War? Evidence from Consumer Debt Management." *Journal of Marketing Research*, 2012.
- Amar M, Ariely D, Ayal S, Cryder C, Rick S. "Winning the Battle but Losing the War: The Psychology of Debt Management." *Journal of Marketing Research*, 2011.
- Consumer Financial Protection Bureau. Consumer guides on reducing debt and on debt settlement companies.
