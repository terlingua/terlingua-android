---
title: "Future Value, Present Value and Annuities"
questions:
  - id: "monthly-contribution-fv"
    type: "single"
    prompt: "Someone deposits $500 at the end of every month for 30 years into an account earning 6% a year, compounded monthly (0.5% a month). What is the final balance, to the nearest dollar?"
    explanation: |-
      Use the future value of an ordinary annuity: FV = `C * ((1 + i)^n - 1) / i`.

      - i = 0.005 and n = 360 deposits.
      - 1.005^360 = 6.022575.
      - FV = $500 × (6.022575 − 1) ÷ 0.005 = $502,258.

      Deposits total $180,000, so about $322,258 of the balance is interest.

      "$180,000" adds the deposits and leaves out all growth.

      "$474,349" treats the year's $6,000 as one deposit at year end, compounding yearly. It loses the interest that monthly deposits earn within each year.

      "$1,084,064" grows the whole $180,000 for 30 years, as if every deposit had been made on the first day.
    options:
      - text: "$180,000"
      - text: "$502,258"
        correct: true
      - text: "$474,349"
      - text: "$1,084,064"
  - id: "discount-a-single-sum"
    type: "single"
    prompt: "A payment of $20,000 will arrive in 8 years. If money can earn 5% a year, compounded yearly, what is the payment worth today, to the nearest dollar?"
    explanation: |-
      Discounting is compounding run backwards: PV = `F / (1 + i)^n`.

      - 1.05^8 = 1.477455.
      - PV = $20,000 ÷ 1.477455 = $13,537.

      Check: $13,537 invested at 5% for 8 years grows back to $20,000.

      "$12,000" subtracts eight years of simple interest on the final amount: $20,000 − 8 × $1,000.

      "$14,286" divides by 1.40, which discounts with simple interest instead of compound.

      "$29,549" compounds forward, $20,000 × 1.477455, and moves the money in the wrong direction.
    options:
      - text: "$12,000"
      - text: "$14,286"
      - text: "$13,537"
        correct: true
      - text: "$29,549"
  - id: "required-deposit"
    type: "single"
    prompt: "A parent wants $100,000 in 10 years and expects 5% a year, compounded monthly. What end-of-month deposit reaches the goal, to the nearest dollar?"
    explanation: |-
      Solve the annuity formula for the deposit: C = `F * i / ((1 + i)^n - 1)`.

      - i = 0.05 ÷ 12 = 0.0041667 and n = 120.
      - (1 + i)^120 = 1.647009.
      - C = $100,000 × 0.0041667 ÷ 0.647009 = $644.

      "$833" is $100,000 ÷ 120. It would work with no growth at all.

      "$1,061" is the payment that would repay a $100,000 *loan* over 10 years. That formula starts with the money in hand instead of ending with it.

      "$506" discounts the goal to today and then divides by 120. That credits every deposit with the full 10 years of growth, although the last one earns none.
    options:
      - text: "$833"
      - text: "$1,061"
      - text: "$506"
      - text: "$644"
        correct: true
  - id: "installments-versus-lump-sum"
    type: "single"
    prompt: "A seller offers to buy your business for $6,000 at the end of each year for 10 years and says: \"That is $60,000, so it beats the other buyer's $50,000 in cash today.\" If your money can earn 5% a year, what is wrong with the comparison?"
    explanation: |-
      Dollars at different dates cannot be added as if they were the same thing. Discount each payment to today.

      - PV = `C * (1 - (1 + i)^-n) / i` = $6,000 × (1 − 1.05^-10) ÷ 0.05 = $6,000 × 7.721735 = $46,330.
      - The cash offer is worth $50,000 today, which is $3,670 more.

      The installments also carry the risk that the buyer stops paying, and that makes them worth less still.

      "Nothing, because $60,000 is more than $50,000" is the error itself: a sum of nominal amounts.

      "Installments are always worth less than half of their total" is false. The discount depends on the rate and the dates. Here the installments keep 77% of their face value.

      "The offer should be compared after adding 5% to the $50,000" moves the cash forward one year. A fair comparison would move *every* payment to the same date.
    options:
      - text: "The installments are worth only about $46,330 today"
        correct: true
      - text: "Nothing, because $60,000 is more than $50,000"
      - text: "Installments are always worth less than half of their total"
      - text: "The offer should be compared after adding 5% to the $50,000"
  - id: "what-raises-present-value"
    type: "multiple"
    prompt: "A fixed amount will be paid to you at a future date. Which changes raise its present value? Select all that apply."
    explanation: |-
      PV = `F / (1 + i)^n`. For a fixed F, the present value rises when the denominator shrinks, that is, when i or n falls.

      Correct:

      - "The discount rate falls" makes the denominator smaller.
      - "The payment date moves closer" lowers n.

      Wrong:

      - "Expected inflation rises" has the opposite effect. Investors then demand a higher nominal rate, and each fixed future dollar buys less.
      - "Doubts grow about whether it will be paid" also has the opposite effect. Risk raises the rate that a careful buyer would use.
      - "The same annual rate is compounded more often" raises the effective discount rate slightly, so the present value falls.
    options:
      - text: "Expected inflation rises"
      - text: "Doubts grow about whether it will be paid"
      - text: "The same annual rate is compounded more often"
      - text: "The discount rate falls"
        correct: true
      - text: "The payment date moves closer"
        correct: true
  - id: "start-of-period-deposits"
    type: "single"
    prompt: "Two savers make identical monthly deposits for 30 years at the same monthly rate i. One deposits on the first day of each month, the other on the last day. How do their final balances compare?"
    explanation: |-
      Each deposit made at the start of a month earns interest for exactly one month more than the same deposit made at the end. Every term in the sum is multiplied by (1 + i), so the whole balance is too. With $500 a month and i = 0.5%, the balance rises from $502,258 to $504,769, a difference of $2,511.

      "The first saver ends with twice as much" overstates a shift of one month.

      "The balances are equal, because the deposits are equal" ignores timing, which is the entire subject of time value.

      "The first saver ends ahead by exactly one deposit" is false. Both make the same number of deposits, and the gap is extra interest, not an extra deposit.
    options:
      - text: "The first saver ends with twice as much"
      - text: "The balances are equal, because the deposits are equal"
      - text: "The first saver's balance is larger by a factor of (1 + i)"
        correct: true
      - text: "The first saver ends ahead by exactly one deposit"
---

## Learning objectives

- Move a single amount forward or backward in time.
- Value a stream of equal payments, today or at the end.
- Solve for the deposit that reaches a goal.
- Compare offers with different payment dates on one date.

## The invariant

**Layer: universal math.** Money at different dates is in different units. You can compare or add amounts only after moving them to the same date with an interest rate i per period:

| Question | Formula |
|---|---|
| What does P grow to after n periods? | `P * (1 + i)^n` |
| What is F, due in n periods, worth today? | `F / (1 + i)^n` |
| What do n deposits of C, made at the end of each period, grow to? | `C * ((1 + i)^n - 1) / i` |
| What are n payments of C, starting one period from now, worth today? | `C * (1 - (1 + i)^-n) / i` |

There is only one idea in the table. The last two rows are the first two added up over many payments, using the formula for a geometric series. If deposits come at the *start* of each period, multiply the result by (1 + i).

**Layer: universal economics.** The rate used to look backward is called the *discount rate*. It should reflect what you could earn elsewhere at similar risk. A certain payment deserves a low rate, a doubtful one a high rate. The formula is exact, but the choice of rate is a judgment, and small changes matter over long periods.

The rate and the period must match. Use a monthly rate with a count of months or a yearly rate with a count of years, never one of each.

## Worked example

What is $20,000 worth today if it arrives later?

| Arrives in | at 3% | at 5% | at 8% |
|---|---|---|---|
| 5 years | $17,252 | $15,671 | $13,612 |
| 10 years | $14,882 | $12,278 | $9,264 |
| 20 years | $11,074 | $7,538 | $4,291 |

Time and rate work together. Five years at 3% barely dents the value, and twenty years at 8% removes nearly four-fifths of it.

The next calculation goes forward. It checks the annuity formula against a plain month-by-month loop, for $400 a month at 0.5% a month:

```python
def by_formula(c, i, n):
    return c * ((1 + i) ** n - 1) / i

def by_loop(c, i, n):
    balance = 0.0
    for _ in range(n):
        balance = balance * (1 + i) + c
    return balance

for years in (10, 20, 30):
    n = years * 12
    print(years, f"{by_formula(400, 0.005, n):,.2f}", f"{by_loop(400, 0.005, n):,.2f}", f"paid in {400 * n:,}")
```

Output:

```bash
10 65,551.74 65,551.74 paid in 48,000
20 184,816.36 184,816.36 paid in 96,000
30 401,806.02 401,806.02 paid in 144,000
```

The loop is easier to trust and the formula is easier to invert. Use whichever you can check.

## Where this shows up today

As of December 2026, these formulas sit behind offers people meet every year: a pension that can be taken as a lump sum or as monthly payments, a lottery prize quoted as the sum of decades of installments, and "zero interest" dealer financing in place of a cash discount. The headline number is nearly always the undiscounted total. Ask for the dates and discount them yourself.

## Pitfalls checklist

- Adding payments from different years and comparing the total with cash today.
- Mixing a yearly rate with a monthly number of periods.
- Using an optimistic return to make a savings goal look easy. Test the plan with a lower rate.
- Forgetting that a goal set in today's prices will cost more later (see the section on real returns).
- Choosing a discount rate after seeing which answer it gives.

## Key takeaways

- Compare amounts only at the same date. Discount to today or compound to the end.
- An annuity formula is one compound-interest formula added up over many payments.
- The present value rises when the rate falls or the date moves closer.
- Rule of thumb: when a price is quoted as "a total of" many payments, assume that it is worth noticeably less.

## Sources

- Fisher I. *The Theory of Interest*. Macmillan, 1930 (present value as the basis of comparing dates).
- Brealey R, Myers S, Allen F. *Principles of Corporate Finance*. McGraw-Hill (present value and annuities).
- Consumer Financial Protection Bureau. *Pension lump-sum payouts and your retirement security* (consumer guide).
