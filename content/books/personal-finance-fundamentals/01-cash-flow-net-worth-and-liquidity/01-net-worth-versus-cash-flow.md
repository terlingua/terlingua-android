---
title: "Net Worth Is a Stock, Cash Flow Is a Flow"
questions:
  - id: "net-worth-sum"
    type: "single"
    prompt: "A household owns a home worth $320,000, retirement accounts of $62,000, a car worth $14,000 and $11,000 in cash. It owes $250,000 on the mortgage, $9,000 on the car and $3,000 on a credit card. What is its net worth?"
    explanation: |-
      Net worth is everything owned at today's market value minus everything owed.

      - Assets: $320,000 + $62,000 + $14,000 + $11,000 = $407,000.
      - Liabilities: $250,000 + $9,000 + $3,000 = $262,000.
      - Net worth: $407,000 − $262,000 = $145,000.

      "$407,000" stops after the assets. Gross assets say what the household controls, not what it would keep after paying its debts.

      "$157,000" subtracts only the mortgage. The car loan and the card balance are claims on the household in the same way.

      "$83,000" leaves out the retirement accounts. They are hard to spend early, but they are still owned; liquidity is a separate question from net worth.
    options:
      - text: "$407,000"
      - text: "$157,000"
      - text: "$145,000"
        correct: true
      - text: "$83,000"
  - id: "principal-vs-interest-effect"
    type: "single"
    prompt: "A borrower pays $1,500 on a loan: $1,050 is interest and $450 is principal. Ignoring everything else, how does this payment change the borrower's net worth?"
    explanation: |-
      A payment has two parts with different effects on the balance sheet.

      - Interest, $1,050: cash falls and nothing is received that lasts. Net worth falls by $1,050.
      - Principal, $450: cash falls by $450 and the debt falls by $450. The two changes cancel.

      Total change: −$1,500 of cash + $450 less debt = −$1,050.

      "It falls by $1,500" treats the whole payment as an expense. That is right for the cash-flow statement and wrong for net worth, because $450 of the money still belongs to the borrower as a smaller debt.

      "It does not change" is true only of the principal part.

      "It rises by $450" counts the smaller debt and forgets that cash paid for it.
    options:
      - text: "It falls by $1,500"
      - text: "It does not change"
      - text: "It rises by $450"
      - text: "It falls by $1,050"
        correct: true
  - id: "high-income-is-not-wealth"
    type: "single"
    prompt: "An advertisement says: \"You earn $190,000 a year, so you are already wealthy. You can afford our $90,000 vehicle.\" What is the main error?"
    explanation: |-
      Income is a flow (dollars per year). Wealth is a stock (dollars at a moment). A person who earns $190,000 and spends $190,000 adds nothing to net worth, and may owe more than they own. Affordability depends on what is left after spending and on the balance sheet, and the advertisement mentions neither.

      "It ignores that the vehicle might rise in value" is not the flaw. Ordinary vehicles lose value with age and use, so raising it would make the pitch weaker, not correct it.

      "It should have quoted monthly income instead of yearly income" changes the units of the flow. A monthly flow is still not a stock.

      "It should have compared the price with gross assets" is closer, because it uses the balance sheet, but it ignores debts. Someone with $500,000 of assets and $520,000 of debts has negative net worth.
    options:
      - text: "It uses a flow, income, as if it were a stock, wealth"
        correct: true
      - text: "It ignores that the vehicle might rise in value"
      - text: "It should have quoted monthly income instead of yearly income"
      - text: "It should have compared the price with gross assets"
  - id: "day-one-car-loan"
    type: "single"
    prompt: "A buyer pays $30,000 for a car with $5,000 of cash and a $25,000 loan. An hour later the car could be resold for $26,000. How much has net worth changed because of the purchase?"
    explanation: |-
      Compare the balance sheet before and after.

      - Cash: −$5,000.
      - New asset at resale value: +$26,000.
      - New liability: −$25,000.
      - Change: −$5,000 + $26,000 − $25,000 = −$4,000.

      The loss equals the price minus the resale value, $30,000 − $26,000 = $4,000. How the purchase was financed does not matter on day one; the loan only decides who is owed the money.

      "−$5,000" counts the cash that left and ignores that the car is worth $1,000 more than the loan.

      "−$25,000" counts the loan and ignores the asset it bought.

      "−$30,000" treats the car as worthless the moment it is bought.
    options:
      - text: "−$5,000"
      - text: "−$4,000"
        correct: true
      - text: "−$25,000"
      - text: "−$30,000"
  - id: "which-events-change-net-worth"
    type: "multiple"
    prompt: "Which of these events, taken alone, raise net worth at the moment they happen? Select all that apply."
    explanation: |-
      Net worth rises only when assets grow by more than liabilities.

      Correct:

      - "Index funds held in a retirement account rise in value" raises assets and leaves debts alone.
      - "An employer deposits a vested match into a retirement account" adds an asset that nobody has to repay.

      Wrong:

      - "Savings are used to pay off a credit card" lowers an asset and a liability by the same amount. It stops future interest, which helps later, but nothing changes on the day.
      - "A personal loan is deposited in a checking account" raises an asset and a liability by the same amount.
      - "Cash is used to buy shares worth the same amount" swaps one asset for another.
    options:
      - text: "Savings are used to pay off a credit card"
      - text: "Index funds held in a retirement account rise in value"
        correct: true
      - text: "An employer deposits a vested match into a retirement account"
        correct: true
      - text: "A personal loan is deposited in a checking account"
      - text: "Cash is used to buy shares worth the same amount"
  - id: "identity-versus-rule"
    type: "single"
    prompt: "This book separates mathematical identities, empirical findings, behavioral trade-offs and jurisdiction-specific rules. Which statement is a jurisdiction-specific rule?"
    explanation: |-
      A jurisdiction-specific rule exists because a legislature or agency wrote it. It can change next year and does not apply in other countries. The yearly cap on contributions to a 401(k) plan is exactly that: a US limit, adjusted by the IRS.

      "A loan's monthly interest equals its balance times the monthly rate" is an identity. It follows from the definition of a periodic rate and holds everywhere.

      "Diversified stock portfolios have beaten inflation over most long past periods" is an empirical finding. It describes history and guarantees nothing about the future.

      "Clearing small debts first helps some people stick to a payoff plan" is a behavioral trade-off. It depends on the person, not on a law or on arithmetic.
    options:
      - text: "A loan's monthly interest equals its balance times the monthly rate"
      - text: "Diversified stock portfolios have beaten inflation over most long past periods"
      - text: "Clearing small debts first helps some people stick to a payoff plan"
      - text: "A worker's 401(k) contributions are capped each year"
        correct: true
---

## Learning objectives

- Tell a stock (net worth) from a flow (income, spending, saving).
- Build a balance sheet and compute net worth.
- Trace how income, principal payments, purchases and market moves change net worth.
- Sort any money claim into one of four layers before trusting it.

## The invariant

**Read this first.** This book is educational only. It is not personalized financial, tax, investment or legal advice, and it cannot know your circumstances. For a decision with real money at stake, check current rules at the source and consider a fee-only fiduciary adviser, a tax professional or a lawyer.

**Layer: universal math.** Two statements describe any household, in any country:

- The balance sheet, at one moment: net worth = assets − liabilities.
- The cash-flow statement, over a period: savings = income − spending.

They are linked by an identity:

change in net worth = savings + change in market value of what you own + gifts and other transfers received

Net worth is a *stock*, like the water in a tank. Income and spending are *flows*, like the pipes in and out. A large pipe says nothing about the level in the tank, which is why a high earner can be broke and a modest earner can be wealthy.

Every claim in this book belongs to one of four layers, and each section says which:

| Layer | Example | How it can fail |
|---|---|---|
| Universal math or economics | Interest = balance × periodic rate | It cannot, given its definitions |
| Empirical evidence | Stocks have outpaced inflation over most long periods | The future may differ from the past |
| Behavioral trade-off | Paying small debts first keeps some people motivated | Depends on the person |
| Jurisdiction-specific rule | US retirement accounts have yearly contribution caps | Changes with the law and stops at the border |

Sales pitches often work by blurring the layers: a past average is presented as a certainty, or a tax rule as a law of nature.

## Worked example

A household starts the month with assets of $407,000 and debts of $262,000, so net worth is $145,000. During the month it takes home $5,400 and spends $4,550 on everything except loan principal, so savings are $850. Its loan payments include $350 of principal on top of that spending, and its retirement funds gain $500.

| Event | Assets | Liabilities | Net worth |
|---|---|---|---|
| Savings kept after spending | +$850 | 0 | +$850 |
| Principal, paid out of those savings | −$350 | −$350 | 0 |
| Market gain | +$500 | 0 | +$500 |
| Month's total | +$1,000 | −$350 | +$1,350 |

Net worth ends at $146,350. The principal payment moved $350 from one side of the sheet to the other; it did not create or destroy wealth. The interest part of the loan payment did reduce wealth, and it is already inside the $4,550 of spending.

## Where this shows up today

As of December 2026, budgeting apps and bank dashboards often show a net-worth figure built from linked accounts. The arithmetic is the identity above, but the inputs vary: home values are automated estimates, cars may be missing, and private debts are not linked. Treat the figure as an estimate and watch its direction over months, not its daily value.

## Pitfalls checklist

- Calling a raise "wealth" before any of it has been saved.
- Listing a home at its value without listing the mortgage beside it.
- Valuing possessions at the price paid instead of what they would sell for today.
- Counting loan principal as an expense, or forgetting that loan interest is one.
- Accepting "you can afford the payment" as proof that you can afford the purchase.

## Key takeaways

- Net worth is a stock measured at a moment; savings are a flow measured over a period.
- Net worth changes through savings, market moves and transfers. Moving money between your own accounts, or between cash and debt, changes nothing by itself.
- Interest is a cost. Principal is a transfer to yourself.
- Before believing a claim, ask whether it is math, history, behavior or a local rule.

## Sources

- Board of Governors of the Federal Reserve System. *Survey of Consumer Finances* (definitions of assets, debts and net worth).
- Bodie Z, Kane A, Marcus A. *Investments*. McGraw-Hill (balance sheets, real and financial assets).
- US Securities and Exchange Commission, Investor.gov. *Introduction to Investing* (net worth and budgeting worksheets).
