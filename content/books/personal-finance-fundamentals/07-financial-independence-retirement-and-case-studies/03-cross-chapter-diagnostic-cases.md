---
title: "Cross-Chapter Diagnostic Cases"
questions:
  - id: "next-dollar-order"
    type: "single"
    prompt: "Mia earns $80,000 and contributes 3% to a plan that matches 50% of contributions up to 6% of pay. She owes $4,000 on a card at 24%, has a student loan at 5%, and holds one month of expenses in cash. She has $500 a month to assign. Ignoring taxes, what is the best first use?"
    explanation: |-
      Rank the uses by what each dollar earns.

      - Unmatched pay: 6% − 3% = 3% of $80,000 = $2,400 a year, or $200 a month. Each of these dollars brings 50 cents at once, a 50% return.
      - Card: 24% a year, certain.
      - Student loan: 5% a year, certain.

      So $200 goes to the plan and the remaining $300 to the card. When the card is gone, its payment moves to the emergency fund and then to longer-term goals.

      "$500 to the card" gives up $100 a month of match to save 24% a year on the $200, which is $4 in the first month.

      "$500 to the 401(k)" is right for the first $200. The other $300 earns no match and leaves 24% debt standing.

      "$500 to the student loan" picks the lowest rate on the list.
    options:
      - text: "$200 to the 401(k) and $300 to the card"
        correct: true
      - text: "$500 to the card"
      - text: "$500 to the 401(k)"
      - text: "$500 to the student loan"
  - id: "bonus-choices"
    type: "single"
    prompt: "Omar receives $10,000 after tax. He has a $6,000 card balance at 24%, a mortgage at 3% and almost no savings. Plan A pays off the card and puts $4,000 into savings at 4%. Plan B sends all $10,000 to the mortgage. Ignoring tax on interest, how much better off is he after one year with Plan A, using simple interest?"
    explanation: |-
      - Plan A: 24% × $6,000 = $1,440 saved, plus 4% × $4,000 = $160 earned. Total: $1,600.
      - Plan B: 3% × $10,000 = $300 saved.
      - Difference: $1,300.

      Plan A is also better in ways the number leaves out. It creates a cash reserve, while money sent to the mortgage becomes home equity that is hard to reach in an emergency.

      "$1,140" compares the card alone with the mortgage and forgets the interest on the savings.

      "$1,600" is the benefit of Plan A before subtracting what Plan B would have earned.

      "$300" is the benefit of Plan B.
    options:
      - text: "$1,140"
      - text: "$1,300"
        correct: true
      - text: "$1,600"
      - text: "$300"
  - id: "two-fee-layers"
    type: "single"
    prompt: "Priya has $600,000 with an adviser who charges 1.0% of assets and uses funds that cost 0.8%. She could instead pay a planner a flat $3,000 a year and hold index funds at 0.05%. How much less would she pay in the first year?"
    explanation: |-
      - Now: 1.0% × $600,000 + 0.8% × $600,000 = $6,000 + $4,800 = $10,800.
      - Alternative: $3,000 + 0.05% × $600,000 = $3,000 + $300 = $3,300.
      - Difference: $7,500 a year, and it grows with the balance.

      If her expected real return is 4%, the present arrangement takes 45% of it. The point is not that advice is worthless. Its price should be visible and compared with an alternative that also includes advice.

      "$3,000" compares the adviser's fee with the planner's ($6,000 − $3,000) and forgets the funds on both sides.

      "$4,500" compares the funds only: $4,800 − $300.

      "$10,500" compares everything she pays now with the index funds alone, as if the planner were free.
    options:
      - text: "$3,000"
      - text: "$4,500"
      - text: "$7,500"
        correct: true
      - text: "$10,500"
  - id: "condo-for-two-years"
    type: "single"
    prompt: "Leo's job will last two years. A friend says: \"Buy a condo. In two years you will have built equity instead of throwing away rent.\" The price is $300,000 with 10% down, the loan is $270,000 at 6.5% for 30 years, and buying plus selling costs 8% of the price. Suppose he sells at the same price. What happened to his $30,000 down payment?"
    explanation: |-
      - Principal repaid in 24 months: $6,238.
      - Transaction costs: 8% × $300,000 = $24,000.
      - Cash from the sale before other costs: $30,000 + $6,238 − $24,000 = $12,238.

      He put in $36,238 of down payment and principal and gets $12,238 back. The equity he "built" is about a quarter of what the transactions cost, and he also paid interest, taxes and upkeep along the way. A fall in price of just 4% would have removed the rest ($12,000).

      "It grew to $36,238" counts the principal and forgets the transaction costs.

      "It is unchanged, because the price did not move" overlooks both.

      "It fell to $6,000" subtracts the transaction costs and forgets the principal repaid.
    options:
      - text: "It grew to $36,238"
      - text: "It is unchanged, because the price did not move"
      - text: "It fell to $6,000"
      - text: "It shrank to about $12,238, principal payments included"
        correct: true
  - id: "peak-year-roth"
    type: "single"
    prompt: "A couple in the 35% bracket expects their withdrawals to be taxed at 22%. They choose Roth contributions, \"because tax-free growth always wins\". For each $10,000 of pre-tax pay that later triples, how much after-tax money does this choice cost them if they are right about the 22%?"
    explanation: |-
      - Roth: $10,000 × 0.65 × 3 = $19,500.
      - Traditional: $10,000 × 3 × 0.78 = $23,400.
      - Cost of choosing Roth: $3,900.

      The tripling multiplies both sides, so it cannot justify either. Roth would win only if their later rate rose above 35%. Holding some Roth money as a hedge against that is reasonable. Believing that growth decides the matter is not.

      "$1,300" applies the 13-point difference to the $10,000 before growth.

      "$0, because growth is tax-free in a Roth" is the fallacy that led to the choice.

      "$10,500" is the tax that a 35% rate would take from the final $30,000.
    options:
      - text: "$3,900"
        correct: true
      - text: "$1,300"
      - text: "$0, because growth is tax-free in a Roth"
      - text: "$10,500"
  - id: "policy-audit"
    type: "multiple"
    prompt: "A family of four lives on one income of $90,000 and has $60,000 in savings. It holds a $100,000 whole life policy, insurance on four phones, a $250 car deductible and car liability at the state minimum. Nobody has disability cover. Which changes follow from insuring ruinous losses and absorbing small ones? Select all that apply."
    explanation: |-
      Correct:

      - "Add long-term disability cover for the earner": the family's largest asset is that income, and nothing protects it.
      - "Raise the car liability limits and price an umbrella policy": a serious accident could cost far more than $60,000.
      - "Buy enough term life to replace the income for as long as the children need it": $100,000 is little more than one year of pay. The whole life policy should be reviewed, and kept until the new cover is in force.

      Wrong:

      - "Lower the car deductible to $0" insures a loss that the family can easily pay. With $60,000 saved, a *higher* deductible makes sense.
      - "Extend the phone insurance to the tablets" adds more of the least useful cover. The phone policies should go too.
    options:
      - text: "Lower the car deductible to $0"
      - text: "Extend the phone insurance to the tablets"
      - text: "Add long-term disability cover for the earner"
        correct: true
      - text: "Raise the car liability limits and price an umbrella policy"
        correct: true
      - text: "Buy enough term life to replace the income for as long as the children need it"
        correct: true
  - id: "pitch-triage"
    type: "single"
    prompt: "Short-term Treasury bills yield 4%. A friend of a friend offers Ravi a private note: \"9% guaranteed, secured, no risk. We have paid every investor on time for two years. We close to new money on Friday.\" Which reading is best supported?"
    explanation: |-
      If the note were as safe as a Treasury bill, the borrower could raise money at close to 4% and would have no reason to pay 9%. The extra five points are what someone must be offered to accept a risk, so either the risk is real and undisclosed, or there is no investment. Payments on time for two years are what a Ponzi scheme shows until it stops. The Friday deadline discourages checking. It is the same herding and urgency as in chapter 6.

      "It is a good diversifier, because it is not a stock" ignores that a single private borrower is concentrated risk.

      "It is safe, because it is secured" needs an answer to "secured by what, and who has checked?"

      "It is worth it, because the real return is higher than on T-bills" assumes that the promised return will be paid, which is the question.
    options:
      - text: "It is a good diversifier, because it is not a stock"
      - text: "It is safe, because it is secured"
      - text: "The extra 5 points pay for a risk that the seller denies exists"
        correct: true
      - text: "It is worth it, because the real return is higher than on T-bills"
---

## Learning objectives

- Run one diagnostic checklist over a whole household.
- Rank competing uses of a dollar by certain return, risk and liquidity.
- Catch the same error in different settings: ignored fees, flows taken for stocks, averages taken for results.
- Turn a diagnosis into a short, ordered list of actions.

## The invariant

**Layer: universal economics.** Money decisions compete for the same dollars, so they have to be ranked against one another. Three questions settle most cases:

1. **Could something ruin this household?** Close that gap first, with insurance or cash.
2. **What does the next dollar earn, after tax and for certain?** Take the highest certain returns first: an employer match, then high-rate debt.
3. **What is leaking?** Fees, idle cash and forgotten subscriptions need one decision each and pay every year.

A common order that follows from these questions is: a small cash buffer, the full match, high-rate debt, a full emergency fund and missing insurance, then tax-advantaged accounts, then everything else. It is a default and not a law. The numbers of the case decide.

**Layer: behavioral trade-off.** A plan with two changes that happen this week beats a plan with twelve that do not. Automate whatever you can.

## Worked example

Dana and Lee bring home $8,200 a month ($11,000 before tax) and spend $7,700. They have $9,000 in cash, against essential costs of $5,000 a month. They owe $7,000 on a card at 23%. Their 401(k) holds $150,000 in a fund that charges 0.95%, although the plan offers an index fund at 0.05%. Raising contributions by $3,000 a year would bring another $1,500 of match. Neither has disability cover.

| Check | Result | Reading |
|---|---|---|
| Savings rate | $500 ÷ $8,200 = 6.1% | Low |
| Runway | $9,000 ÷ $5,000 = 1.8 months | Thin |
| Debt-to-income | $3,710 ÷ $11,000 = 33.7% | Acceptable to a lender, tight for them |
| Unclaimed match | $1,500 a year | Take it |
| Card interest | 23% × $7,000 = $1,610 a year | Stop it |
| Excess fund cost | 0.90% × $150,000 = $1,350 a year | One form fixes it |
| Disability cover | None | Ruin risk |

Debt payments are $2,900 for housing, $600 for the car and $210 for the card. The three leaks add up to $4,460 a year, about $372 a month, which is most of a second savings budget. None of the fixes needs a forecast of the market.

An order they can carry out: switch the fund today, raise contributions by $250 a month to reach the match, price disability cover, and send everything else to the card. When the card is gone, build the runway to at least three months.

## Where this shows up today

As of December 2026, a household can do this whole review with free documents: pay stubs, the 401(k) fee disclosure, card statements, insurance declaration pages and the free credit reports from AnnualCreditReport.com. Apps can collect the numbers. Those that earn commissions on the products they suggest have a reason to rank the answers differently.

## Pitfalls checklist

- Optimizing investments while a 23% balance is open.
- Doing one thing at a time when two of them are free and instant.
- Following a priority list without checking that its assumptions fit.
- Making a plan that depends on a raise, a bonus or a market forecast.
- Skipping the insurance check because nothing has happened yet.

## Key takeaways

- Remove ruin, collect certain returns, stop leaks. Then invest.
- Put every option in the same units: dollars a year, after tax.
- Most household mistakes are a few familiar errors in new clothes.
- Rule of thumb: review the whole balance sheet once a year and change the one or two items worth the most.

## Sources

- The concepts are those of chapters 1 to 6. See the sources listed there.
- US Department of Labor. *A Look at 401(k) Plan Fees* (fee disclosures).
- Federal Trade Commission. *Free Credit Reports* (AnnualCreditReport.com).
