---
title: "Fixed Costs, Opportunity Cost and Sunk Cost"
questions:
  - id: "fixed-cost-leverage"
    type: "single"
    prompt: "A household takes home $5,000 a month and has fixed costs of $3,400. Its take-home pay falls by 20%. By how much does the money left after fixed costs fall?"
    explanation: |-
      Fixed costs do not shrink with income, so the whole loss lands on what remains.

      - Before: $5,000 − $3,400 = $1,600.
      - New pay: $5,000 × 0.80 = $4,000.
      - After: $4,000 − $3,400 = $600.
      - Change: ($1,600 − $600) ÷ $1,600 = 62.5%.

      A 20% cut in pay became a 62.5% cut in flexible money. The higher the fixed share, the stronger this effect.

      "20%" assumes every category shrinks in step with income. Rent and loan payments do not.

      "37.5%" is the share that is left, $600 ÷ $1,600, not the share that was lost.

      "68%" is the fixed-cost share of the old pay, $3,400 ÷ $5,000.
    options:
      - text: "62.5%"
        correct: true
      - text: "20%"
      - text: "37.5%"
      - text: "68%"
  - id: "forgone-growth"
    type: "single"
    prompt: "A buyer spends $12,000 more than planned on a car, in cash. The alternative was an investment earning 5% a year, compounded yearly. After 10 years, how much larger would the alternative be than the $12,000, rounded to the nearest dollar?"
    explanation: |-
      The opportunity cost of spending money is what the best alternative would have produced.

      - Future value: $12,000 × 1.05^10 = $12,000 × 1.628895 = $19,547.
      - Growth given up: $19,547 − $12,000 = $7,547.

      "$6,000" uses simple interest: 10 × 5% × $12,000. It leaves out interest earned on earlier interest.

      "$19,547" is the whole future value. The question asks how much more than $12,000 that is.

      "$600" is one year of interest, 5% × $12,000.
    options:
      - text: "$6,000"
      - text: "$7,547"
        correct: true
      - text: "$19,547"
      - text: "$600"
  - id: "repair-or-sell"
    type: "single"
    prompt: "An owner wants to sell an old car. As it stands it would fetch $2,500. A $1,800 repair would raise the price to $4,000. Last year the owner spent $3,200 on other repairs. What should the owner do, looking at money alone?"
    explanation: |-
      Only future costs and benefits can differ between the choices.

      - Sell now: $2,500.
      - Repair, then sell: $4,000 − $1,800 = $2,200.

      Selling as it stands leaves the owner $300 better off, because the repair costs $1,800 and adds only $1,500 of price.

      "Repair it, because the $3,200 already spent would be wasted" is the sunk-cost fallacy. That money is gone under both choices, so it cannot favor either.

      "Repair it, because $4,000 is more than $2,500" compares selling prices and forgets the cost of getting the higher one.

      "Sell it only for at least $5,700" adds the old repairs to today's price ($3,200 + $2,500). Buyers pay for the car, not for its history.
    options:
      - text: "Repair it, because the $3,200 already spent would be wasted"
      - text: "Repair it, because $4,000 is more than $2,500"
      - text: "Sell it as it is and end up $300 better off than after the repair"
        correct: true
      - text: "Sell it only for at least $5,700"
  - id: "paid-off-is-not-free"
    type: "single"
    prompt: "An owner says: \"My boat is paid off, so it costs me nothing.\" The boat would sell for $25,000 and loses about $2,000 of value a year. Mooring and insurance cost $1,800 a year. The owner's next-best use of the money earns 4%. What does another year of ownership cost?"
    explanation: |-
      Owning something ties up money that could be doing something else.

      - Loss of value: $2,000.
      - Mooring and insurance: $1,800.
      - Opportunity cost of the $25,000: 4% × $25,000 = $1,000.
      - Total: $2,000 + $1,800 + $1,000 = $4,800.

      The mistake in "it costs me nothing" is to count only loan payments as costs. The boat may still be worth $4,800 a year in enjoyment; that is a fair choice once the price is known.

      "$1,800" counts only the bills that arrive in the mail.

      "$3,800" adds the loss of value but still treats the tied-up $25,000 as free.

      "$26,800" counts the whole value of the boat as this year's cost. The owner still has a boat worth about $23,000 at the end of the year.
    options:
      - text: "$1,800"
      - text: "$3,800"
      - text: "$26,800"
      - text: "$4,800"
        correct: true
  - id: "relevant-costs"
    type: "multiple"
    prompt: "A family is deciding whether to keep its second car for one more year or sell it today. Which items belong in the decision? Select all that apply."
    explanation: |-
      An item matters only if it lies in the future and differs between keeping and selling.

      Correct:

      - "Next year's insurance premium" is paid if the car stays and avoided if it goes.
      - "The drop in resale value expected over the next year" is lost if the car stays and avoided if it goes.

      Wrong:

      - "The price paid for the car three years ago" is the same in both cases. It is sunk.
      - "The transmission repair paid for last month" is sunk too, however recent and painful. If it raised what the car would sell for, that already shows in today's resale value.
      - "The loan interest paid so far" cannot be recovered by either choice. Only interest still to come would count.
    options:
      - text: "The price paid for the car three years ago"
      - text: "The transmission repair paid for last month"
      - text: "The loan interest paid so far"
      - text: "Next year's insurance premium"
        correct: true
      - text: "The drop in resale value expected over the next year"
        correct: true
  - id: "break-even-income"
    type: "single"
    prompt: "A household needs $2,900 a month for fixed costs and at least $1,100 for groceries and other variable needs. It moves to an apartment that is $350 cheaper but adds $120 a month of commuting. What is its new break-even monthly income?"
    explanation: |-
      Break-even income is the take-home pay that covers fixed costs plus the minimum variable costs.

      - Before the move: $2,900 + $1,100 = $4,000.
      - Net change: −$350 + $120 = −$230.
      - After: $4,000 − $230 = $3,770.

      Every dollar cut from a recurring cost lowers the income the household needs, every month, without another decision.

      "$3,650" subtracts the cheaper rent and forgets the commuting it causes.

      "$4,000" is the old figure.

      "$2,670" adjusts the fixed costs ($2,900 − $230) and leaves out groceries.
    options:
      - text: "$3,650"
      - text: "$3,770"
        correct: true
      - text: "$4,000"
      - text: "$2,670"
---

## Learning objectives

- Separate fixed from variable costs and see how fixed costs magnify a loss of income.
- Put a number on opportunity cost, including the cost of things you already own.
- Recognize a sunk cost and leave it out of a decision.
- Compute a household's break-even income.

## The invariant

**Layer: universal economics.** Three definitions do most of the work in everyday money decisions.

- A **fixed cost** stays the same when activity or income changes within the period: rent, loan payments, insurance, subscriptions. A **variable cost** moves with use: groceries, fuel, restaurants. "Fixed" is about time. Over a year or two almost everything can be renegotiated.
- **Opportunity cost** is the value of the best alternative you give up. Every dollar and hour has one, whether or not a bill arrives.
- A **sunk cost** is already spent and cannot be recovered. Since it is identical under every remaining choice, it cannot be a reason to prefer one.

Together they give a rule for decisions: compare only the *future* costs and benefits that *differ* between the options.

**Layer: behavioral trade-off.** The rule is simple and people break it constantly. Finishing a bad course because it was expensive, or holding on to a failing project because of the money already in it, feels responsible. Psychologists call it the sunk-cost effect, and it is a well-replicated finding. A useful test is to ask: "If someone gave me this item, membership or project for free today, would I keep going?"

## Worked example

Two households each take home $4,800 a month. Household A has fixed costs of $2,400. Household B has fixed costs of $3,600. Both lose a quarter of their income, which leaves $3,600.

| | Household A | Household B |
|---|---|---|
| Fixed costs as a share of the old income | 50% | 75% |
| Left after fixed costs, before | $2,400 | $1,200 |
| Left after fixed costs, after | $1,200 | $0 |
| Share of the new income still flexible | 33.3% | 0% |

The same shock halves A's flexible money and wipes out B's. Nothing about groceries or coffee explains the gap. It was decided when the lease and the car loans were signed.

This is why small recurring charges deserve more attention than small one-off purchases. A $15 subscription is $180 a year until someone acts to stop it, and it raises the income the household needs in a bad month as well as in a good one.

## Where this shows up today

As of December 2026, more of ordinary spending arrives as a subscription: software, media, vehicle features, deliveries. Each one converts a choice made once into a fixed cost. Installment offers at checkout do the same for single purchases. Twice a year, list every recurring charge from three months of statements and decide on each as if signing up today.

## Pitfalls checklist

- Judging a big commitment by whether this month's budget can carry it, not by what happens if income falls.
- Treating a paid-off asset as free to own.
- Saying "I have already put so much into it" as a reason to put in more.
- Ignoring the cost of your own time when it has a real alternative use.
- Pricing a recurring charge per day ("less than a coffee") instead of per year.

## Key takeaways

- Fixed costs turn a small fall in income into a large fall in flexible money.
- Opportunity cost is real even when no money changes hands.
- Sunk costs are the same whatever you choose next, so ignore them.
- Rule of thumb: write recurring costs as yearly amounts, and decide each one as if you were starting fresh.

## Sources

- Arkes H, Blumer C. "The Psychology of Sunk Cost." *Organizational Behavior and Human Decision Processes*, 1985.
- Thaler R. "Toward a Positive Theory of Consumer Choice." *Journal of Economic Behavior and Organization*, 1980 (opportunity cost and sunk cost).
- Mankiw N G. *Principles of Economics*. Cengage (opportunity cost, fixed and variable cost).
