---
title: "Secured Debt, Refinancing and Prepaying"
questions:
  - id: "refi-breakeven"
    type: "single"
    prompt: "Refinancing a mortgage costs $4,200 in fees, paid in cash, and lowers the monthly payment by $140 with the same number of payments left. After how many months do the savings cover the fees?"
    explanation: |-
      Simple break-even = upfront cost ÷ monthly saving = $4,200 ÷ $140 = 30 months.

      If the borrower expects to sell or refinance again within two and a half years, the new loan loses money. If the borrower stays longer, it wins.

      "3 months" is off by a factor of ten.

      "2.5 months" mixes units: 30 months is 2.5 *years*.

      "360 months" confuses the break-even point with the length of a new 30-year loan.
    options:
      - text: "3 months"
      - text: "2.5 months"
      - text: "360 months"
      - text: "30 months"
        correct: true
  - id: "reset-the-clock"
    type: "single"
    prompt: "A borrower owes $240,000 at 6.5% with 25 years left, paying $1,620.50 a month. A broker offers a new 30-year loan at 6% with a payment of $1,438.92 and no fees, and says: \"You save $181.58 a month and lose nothing.\" What does the broker leave out?"
    explanation: |-
      The lower payment comes from two sources: a lower rate, which is a real gain, and five more years of payments, which is not.

      - Old loan: 300 × $1,620.50 = $486,150.
      - New loan: 360 × $1,438.92 = $518,011.
      - Difference: about $31,900 more in total.

      The better comparison keeps the end date. At 6% over the remaining 25 years the payment would be $1,546.32, a true saving of $74.18 a month. Taking the 30-year loan and paying $1,546.32 anyway gives the same result.

      "Refinancing to a lower rate always increases total cost" is false. It lowers the total if the term is not extended and the fees are recovered.

      "The new payment should be higher, because the rate fell" has the relation reversed.

      "The savings are taxable income" is false. Paying less interest is not income.
    options:
      - text: "Five extra years of payments, which raise the total paid by about $31,900"
        correct: true
      - text: "Refinancing to a lower rate always increases total cost"
      - text: "The new payment should be higher, because the rate fell"
      - text: "The savings are taxable income"
  - id: "after-tax-hurdle"
    type: "single"
    prompt: "A borrower has a 6.5% loan whose interest is not deductible, and could instead buy a safe taxable bond yielding 6%. Interest is taxed at 24%. Compared with the bond, what does prepaying the loan earn?"
    explanation: |-
      Prepaying avoids interest with certainty, so it earns the loan's rate, and avoided interest is not taxed.

      - Prepaying: 6.5%, after tax and without risk.
      - Bond: 6% × (1 − 0.24) = 4.56% after tax.
      - Advantage of prepaying: 6.5% − 4.56% = 1.94 percentage points.

      "0.50 points more" compares the rates before tax.

      "1.94 points less" has the direction reversed.

      "Nothing, because paying off debt has no return" misses that a cost avoided is a return earned.
    options:
      - text: "0.50 points more"
      - text: "1.94 percentage points more a year"
        correct: true
      - text: "1.94 points less"
      - text: "Nothing, because paying off debt has no return"
  - id: "mortgage-for-the-deduction"
    type: "single"
    prompt: "Someone in a 22% US bracket says: \"I will not pay off my mortgage. The $10,000 of interest I pay each year is a great tax deduction.\" What is the flaw?"
    explanation: |-
      A deduction returns only the marginal rate times the amount spent.

      - Best case: 22% × $10,000 = $2,200 less tax.
      - Net cost of the interest: $10,000 − $2,200 = $7,800.

      Paying a dollar to get back 22 cents is not a gain. The benefit is often smaller still. Itemizing helps only to the extent that total itemized deductions exceed the standard deduction, and many households take the standard deduction, in which case the interest saves nothing.

      "Mortgage interest is never deductible in the US" is false. It can be itemized, within limits on the size of the loan.

      "The deduction is worth the full $10,000" confuses a deduction, which reduces taxable income, with a credit, which reduces tax.

      "The flaw is the bracket: at 32% the interest would be free" is false. At 32% the borrower still pays $6,800.

      There can be good reasons to keep a mortgage, such as a low rate or a need for liquidity. The deduction by itself is not one.
    options:
      - text: "Mortgage interest is never deductible in the US"
      - text: "The deduction is worth the full $10,000"
      - text: "It spends $10,000 to save at most $2,200"
        correct: true
      - text: "The flaw is the bracket: at 32% the interest would be free"
  - id: "debt-to-income"
    type: "single"
    prompt: "A household has gross income of $7,500 a month and take-home pay of $5,600. Its monthly obligations are a $1,900 housing payment, a $450 car loan and a $150 card minimum. It also spends $900 on groceries. What is the back-end debt-to-income ratio a US mortgage lender would compute?"
    explanation: |-
      Back-end DTI = required monthly debt payments, housing included, ÷ *gross* monthly income.

      - Payments: $1,900 + $450 + $150 = $2,500.
      - DTI: $2,500 ÷ $7,500 = 33.3%.

      Groceries are not debt, so they are left out. That is also the ratio's weakness as a guide for the household: it ignores taxes, food and childcare.

      "25.3%" is the front-end ratio, housing alone: $1,900 ÷ $7,500.

      "45.3%" adds the groceries.

      "44.6%" divides by take-home pay. That figure is more useful to the household, but it is not the one lenders quote.
    options:
      - text: "25.3%"
      - text: "45.3%"
      - text: "44.6%"
      - text: "33.3%"
        correct: true
  - id: "secured-and-variable-debt"
    type: "multiple"
    prompt: "Which statements about types of debt are correct? Select all that apply."
    explanation: |-
      Correct:

      - "Moving card debt to a home-equity loan puts the home behind debts that were unsecured": the rate may fall, but missing payments can now end in foreclosure.
      - "With a variable rate, the borrower carries the risk that market rates rise": the payment or the term changes when the index does.

      Wrong:

      - "An unsecured lender has no legal way to collect" is false. It can sue and, with a judgment, may garnish wages or claim other property, depending on the state.
      - "Secured loans usually cost more, because the lender takes on more risk" is reversed. Collateral lowers the lender's risk and usually the rate.
      - "The payment on a fixed-rate loan rises with inflation" is false. It is fixed in dollars, so inflation makes it lighter in real terms.
    options:
      - text: "Moving card debt to a home-equity loan puts the home behind debts that were unsecured"
        correct: true
      - text: "With a variable rate, the borrower carries the risk that market rates rise"
        correct: true
      - text: "An unsecured lender has no legal way to collect"
      - text: "Secured loans usually cost more, because the lender takes on more risk"
      - text: "The payment on a fixed-rate loan rises with inflation"
---

## Learning objectives

- Compute a refinancing break-even and spot an extended term.
- Treat prepayment as an investment with a known return.
- Compare a debt's after-tax cost with risky and riskless alternatives.
- Weigh collateral and variable rates before moving a debt.

## The invariant

**Layer: universal math.** Paying down a debt earns its interest rate, with certainty. If the interest is deductible, the return is the rate × (1 − marginal tax rate). That makes a fair comparison possible:

- Against a *riskless* alternative, choose the higher after-tax rate. There is nothing else to weigh.
- Against a *risky* alternative, the comparison is between a certain return and an expected one. A portfolio expected to earn 7% is not simply better than prepaying a 6.5% loan. The half point is the pay for taking all of the market's risk.

Refinancing replaces one stream of payments with another. It helps if the present value of the new stream plus the fees is lower than that of the old one. The shortcut, fees ÷ monthly saving, is valid only if both loans end on the same date.

**Layer: universal economics.** Collateral moves risk. A *secured* loan gives the lender a claim on an asset, and the borrower usually gets a lower rate in exchange for the chance of losing that asset. An *unsecured* loan costs more because the lender has less to fall back on. A *variable* rate moves the risk of rising rates from the lender to the borrower.

**Layer: behavioral trade-off.** Being free of debt has value to many people beyond the arithmetic, and so does cash in the bank. Both are legitimate. Know the price of the preference before paying it.

## Worked example

A household has $10,000 to spare and four uses for it. Interest and bond income are taxed at 24%, and none of the loan interest is deductible.

| Use | First-year result | Certain? |
|---|---|---|
| Pay down a card at 24% | $2,400 | Yes |
| Prepay a loan at 6.5% | $650 | Yes |
| Buy a safe taxable bond at 6% | $456 after tax | Yes, if held to maturity |
| Prepay an old mortgage at 3% | $300 | Yes |

Among certain returns the ranking is final: card, loan, bond, old mortgage. The bond beats prepaying the 3% mortgage, so rushing to clear that mortgage has a real cost.

Now add a stock fund with an *expected* return of 7%. It clearly loses to the card. It roughly matches the 6.5% loan on average, with a wide spread of outcomes. It is expected to beat the 3% mortgage, though not every year. A common way to handle this is to set hurdles: pay off anything above about 8%, invest rather than prepay below about 5%, and treat the middle as a matter of preference. The exact cut-offs are a judgment.

## Where this shows up today

As of December 2026, US federal Direct Loans for undergraduates first paid out between July 2026 and June 2027 carry a fixed 6.52% rate for life, which puts them in the middle zone. They also have features that private loans lack, such as income-driven repayment and deferment. Refinancing federal loans with a private lender may lower the rate and gives those protections up for good.

## Pitfalls checklist

- Judging a refinance by the new payment without checking the new end date.
- Rolling closing costs into the balance and calling it free.
- Moving card debt onto the house and then using the cards again.
- Keeping any debt "for the deduction".
- Prepaying a 3% loan while holding no emergency fund. Home equity is hard to spend in a crisis.

## Key takeaways

- Prepaying earns the loan's after-tax rate, without risk.
- Compare refinancing offers on the same end date, fees included.
- Collateral lowers the rate and raises what you can lose.
- Rule of thumb: clear high-rate debt before investing beyond an employer match, and do not hurry to repay cheap fixed debt.

## Sources

- Consumer Financial Protection Bureau. Guides on refinancing, home-equity loans and debt-to-income ratios (Ask CFPB).
- US Department of Education, Federal Student Aid. [GENERAL-26-33: Interest Rates for Direct Loans First Disbursed Between July 1, 2026 and June 30, 2027](https://fsapartners.ed.gov/knowledge-center/library/electronic-announcements/2026-06-04/interest-rates-federal-direct-loans-first-disbursed-between-july-1-2026-and-june-30-2027).
- Internal Revenue Service. Publication 936, *Home Mortgage Interest Deduction*. For how itemizing works on a return, see the companion book `taxes-for-dummies-2026` in this library.
