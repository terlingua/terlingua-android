---
title: "Amortization and Extra Principal"
questions:
  - id: "payment-formula"
    type: "single"
    prompt: "A $300,000 mortgage at a fixed 6% a year is repaid in 360 equal monthly payments. What is the payment for principal and interest, to the nearest dollar?"
    explanation: |-
      The payment is the amount whose present value, over all payments, equals the loan: M = `P * i / (1 - (1 + i)^-n)`.

      - i = 6% ÷ 12 = 0.005 and n = 360.
      - 1.005^-360 = 0.166042.
      - M = $300,000 × 0.005 ÷ (1 − 0.166042) = $1,500 ÷ 0.833958 = $1,799.

      "$833" is $300,000 ÷ 360, a loan with no interest.

      "$1,500" is the first month's interest alone. Paying only that would never reduce the debt.

      "$2,333" adds the first month's interest to $833 of principal. That is the first payment of a loan with equal *principal* payments, whose payment falls over time.
    options:
      - text: "$1,799"
        correct: true
      - text: "$833"
      - text: "$1,500"
      - text: "$2,333"
  - id: "first-payment-split"
    type: "single"
    prompt: "A $300,000 loan at 6% a year (0.5% a month) has a monthly payment of $1,798.65. How much of the *first* payment reduces the debt?"
    explanation: |-
      Each month, interest is charged on the balance first, and the rest of the payment is principal.

      - Interest: 0.5% × $300,000 = $1,500.00.
      - Principal: $1,798.65 − $1,500.00 = $298.65.
      - New balance: $299,701.35.

      Next month's interest is 0.5% of the smaller balance, $1,498.51, so slightly more goes to principal.

      "$1,500.00" is the interest part.

      "$899.33" splits the payment in half, as if interest and principal were equal.

      "$833.33" is $300,000 ÷ 360, the principal payment of a loan without interest.
    options:
      - text: "$1,500.00"
      - text: "$298.65"
        correct: true
      - text: "$899.33"
      - text: "$833.33"
  - id: "why-early-interest-is-heavy"
    type: "single"
    prompt: "Why is most of an early mortgage payment interest, even though the payment never changes?"
    explanation: |-
      Interest each month equals the monthly rate times the balance owed. The balance is largest at the start, so the interest share is too. Principal is whatever is left of a constant payment, and it grows as the balance shrinks. No separate decision by the lender is involved.

      "Lenders arrange the schedule so that they collect their profit first" is a common belief. The rate is the same in every month. A borrower who repays everything after five years has paid interest only on what was owed during those five years.

      "The interest rate is higher in the early years of a fixed-rate loan" contradicts the word fixed.

      "Early payments are applied to interest that will be charged in later years" is false for a standard amortizing loan. Interest is charged month by month and is not prepaid.
    options:
      - text: "Lenders arrange the schedule so that they collect their profit first"
      - text: "The interest rate is higher in the early years of a fixed-rate loan"
      - text: "Interest is the rate times the balance, and the balance starts large"
        correct: true
      - text: "Early payments are applied to interest that will be charged in later years"
  - id: "biweekly-program-pitch"
    type: "single"
    prompt: "A company offers to \"unlock biweekly payments\" on your mortgage for a $400 setup fee. You would pay half the monthly amount every two weeks. It promises large interest savings. What is the pitch hiding?"
    explanation: |-
      There are 52 weeks in a year, so biweekly half-payments come to 26 halves, or 13 full monthly payments instead of 12. The savings come from one extra payment a year going to principal.

      You can do the same thing for free by adding one-twelfth of the payment to principal each month. On a $300,000 loan at 6% over 30 years, $149.89 extra a month saves about $73,665 of interest and ends the loan 65 months early. The savings are real. The fee buys nothing. Ask the servicer to apply extra money to principal and check the next statement.

      "Biweekly payments raise the interest rate slightly" is false. The rate is set by the loan contract.

      "Biweekly payments save nothing at all" goes too far. The 13th payment does save interest.

      "The savings come from the bank compounding interest less often" is not the mechanism. Standard US mortgages compute interest monthly either way.
    options:
      - text: "Biweekly payments raise the interest rate slightly"
      - text: "Biweekly payments save nothing at all"
      - text: "The savings come from the bank compounding interest less often"
      - text: "The savings come from one extra payment a year, which you can make for free"
        correct: true
  - id: "fifteen-versus-thirty"
    type: "single"
    prompt: "A $300,000 loan at 6% costs $1,798.65 a month over 30 years or $2,531.57 a month over 15 years. How much less total interest does the 15-year loan cost, to the nearest thousand dollars?"
    explanation: |-
      Total interest = all payments − the amount borrowed.

      - 30 years: 360 × $1,798.65 − $300,000 = $347,514.
      - 15 years: 180 × $2,531.57 − $300,000 = $155,683.
      - Difference: $191,831, about $192,000.

      The payment rises by $732.92, or 41%, while the interest falls by more than half. In practice a 15-year loan often has a lower rate too, which widens the gap.

      "$348,000" is the interest on the 30-year loan alone.

      "$156,000" is the interest on the 15-year loan alone.

      "$174,000" assumes that half the time means half the interest. The balance also falls faster, so the saving is larger than half.
    options:
      - text: "About $192,000"
        correct: true
      - text: "About $348,000"
      - text: "About $156,000"
      - text: "About $174,000"
  - id: "extra-principal-effects"
    type: "multiple"
    prompt: "A borrower with a fixed-rate amortizing mortgage pays extra principal. Which statements are correct for a standard US loan? Select all that apply."
    explanation: |-
      Correct:

      - "The loan ends sooner, while the required monthly payment stays the same": the extra lowers the balance, so more of every later payment is principal and the last payment comes earlier.
      - "An extra $100 in the first year saves more interest than an extra $100 in year twenty": the early dollar avoids interest for more months.

      Wrong:

      - "Next month's required payment goes down" is false unless the lender agrees to recalculate the payment, which is called recasting.
      - "The interest rate on the remaining balance goes down" is false. The rate is fixed. Less interest is charged because less is owed.
      - "The extra money can be taken back out at any time" is false. It is now home equity, and reaching it takes a sale or a new loan.
    options:
      - text: "Next month's required payment goes down"
      - text: "The interest rate on the remaining balance goes down"
      - text: "The loan ends sooner, while the required monthly payment stays the same"
        correct: true
      - text: "An extra $100 in the first year saves more interest than an extra $100 in year twenty"
        correct: true
      - text: "The extra money can be taken back out at any time"
---

## Learning objectives

- Compute a fixed loan payment from its present value.
- Split any payment into interest and principal.
- Quantify what extra principal and a shorter term save.
- Recognize paid services that sell what a borrower can do for free.

## The invariant

**Layer: universal math.** A fixed-payment loan is the present value of an annuity seen from the lender's side. For principal P, monthly rate i and n payments:

`M = P * i / (1 - (1 + i)^-n)`

Every month follows the same two steps:

1. Interest = i × balance.
2. Principal = M − interest, and the balance falls by that amount.

The whole schedule comes from these two lines. Early payments are mostly interest because the balance is large, late ones mostly principal because it is small. Interest is charged only on what is still owed, never in advance.

It follows that an extra dollar of principal stops i dollars of interest in every remaining month. Prepaying therefore earns a return equal to the loan's rate, compounded, for as long as the loan would have lasted.

## Worked example

A $300,000 loan at 6% for 30 years has a payment of $1,798.65. Four of its years look like this:

| Year | Interest paid | Principal paid | Balance at year end |
|---|---|---|---|
| 1 | $17,900 | $3,684 | $296,316 |
| 10 | $15,270 | $6,313 | $251,057 |
| 20 | $10,097 | $11,486 | $162,011 |
| 30 | $685 | $20,898 | $0 |

Principal does not exceed interest in a monthly payment until month 223, well into year 19. Total interest over the life of the loan is $347,515, more than the amount borrowed.

Now add a fixed extra amount to principal every month:

```python
def schedule(balance, i, payment):
    months = total_interest = 0
    while balance > 0.005:
        interest = balance * i
        balance -= min(balance, payment - interest)
        total_interest += interest
        months += 1
    return months, total_interest

P, i, n = 300_000, 0.06 / 12, 360
M = P * i / (1 - (1 + i) ** -n)
base_months, base_interest = schedule(P, i, M)
for extra in (0, 100, 200, 500):
    months, interest = schedule(P, i, M + extra)
    print(f"extra {extra:3d}: {months} months, interest {interest:,.0f}, saved {base_interest - interest:,.0f}")
```

Output:

```bash
extra   0: 360 months, interest 347,515, saved 0
extra 100: 313 months, interest 294,168, saved 53,346
extra 200: 279 months, interest 256,341, saved 91,173
extra 500: 212 months, interest 187,220, saved 160,295
```

The first $100 saves the most per dollar. Whether prepaying is the *best* use of the money is a separate question, taken up at the end of this chapter.

## Where this shows up today

As of December 2026, mortgage servicers in the US generally accept extra principal through their websites, and most new home loans carry no prepayment penalty. Penalties are still possible on some loans, so read the note. Label the money "apply to principal". Otherwise a servicer may treat it as an early payment of next month's bill, which saves little.

## Pitfalls checklist

- Comparing loans by monthly payment and ignoring the total interest and the term.
- Paying a company for a biweekly plan.
- Sending extra money without saying that it is for principal.
- Prepaying a mortgage while carrying card debt at three times the rate.
- Believing that interest was "paid upfront" and that selling early therefore wastes it.

## Key takeaways

- Payment: `P * i / (1 - (1 + i)^-n)`. Interest first, principal is the rest.
- Early payments are interest-heavy because the balance is high, not because of a trick.
- Extra principal earns the loan's interest rate, and it works best early.
- Rule of thumb: one-twelfth of a payment added each month equals the "biweekly" plan, at no cost.

## Sources

- Consumer Financial Protection Bureau. *How does paying down a mortgage work?* and guidance on extra principal and biweekly payment programs (Ask CFPB).
- Brealey R, Myers S, Allen F. *Principles of Corporate Finance*. McGraw-Hill (annuities and amortizing loans).
