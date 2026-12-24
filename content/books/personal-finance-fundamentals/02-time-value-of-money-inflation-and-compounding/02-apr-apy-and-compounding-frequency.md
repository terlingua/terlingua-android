---
title: "APR, APY and Compounding Frequency"
questions:
  - id: "monthly-apy"
    type: "single"
    prompt: "A savings account quotes a 6% annual rate, compounded monthly. What is its APY, to two decimal places?"
    explanation: |-
      APY = `(1 + r/m)^m - 1`, where r is the quoted annual rate and m the number of compounding periods a year.

      - Monthly rate: 6% ÷ 12 = 0.5%.
      - One year: 1.005 multiplied by itself 12 times = 1.061678.
      - APY: 6.17%.

      "6.00%" is the quoted rate. It ignores that each month's interest earns interest in the later months.

      "6.09%" compounds only twice a year: 1.03 × 1.03 = 1.0609.

      "6.50%" adds the monthly rate to the annual one (6% + 0.5%), which is not how compounding works.
    options:
      - text: "6.17%"
        correct: true
      - text: "6.00%"
      - text: "6.09%"
      - text: "6.50%"
  - id: "daily-card-apr"
    type: "single"
    prompt: "A credit card has a 24% APR and compounds daily (365 days). If a balance were left alone for a year, what effective yearly rate would it be charged, to two decimal places?"
    explanation: |-
      - Daily rate: 24% ÷ 365 = 0.065753%.
      - One year: `(1 + 0.24/365)^365 - 1` = 27.11%.

      US card agreements quote the APR, which leaves out compounding, so the effective cost of an untouched balance is about three percentage points higher.

      "24.00%" is the APR itself, which would be the effective rate only with yearly compounding.

      "26.82%" compounds monthly instead of daily.

      "25.44%" compounds only twice a year: 1.12 × 1.12 = 1.2544.
    options:
      - text: "24.00%"
      - text: "27.11%"
        correct: true
      - text: "26.82%"
      - text: "25.44%"
  - id: "continuous-limit"
    type: "single"
    prompt: "A 12% annual rate gives an effective 12.68% with monthly compounding and 12.75% with daily compounding. What happens if interest is compounded every second?"
    explanation: |-
      As compounding becomes more frequent, `(1 + r/m)^m` approaches `e^r`. For r = 12% the limit is `e^0.12 - 1` = 12.75%. Daily compounding is already so close that the difference disappears at two decimals.

      "It grows without limit, because there are more and more periods" is the natural guess. More periods are exactly offset by a smaller rate in each one.

      "It falls back toward 12%, because each period's rate is tiny" has the direction wrong. More frequent compounding never lowers the effective rate.

      "It doubles to about 25.5%" has no mechanism behind it. The whole gain from yearly to continuous compounding is 0.75 of a percentage point here.
    options:
      - text: "It grows without limit, because there are more and more periods"
      - text: "It falls back toward 12%, because each period's rate is tiny"
      - text: "It stays at about 12.75%, because the effective rate has a ceiling"
        correct: true
      - text: "It doubles to about 25.5%"
  - id: "one-point-five-a-month-pitch"
    type: "single"
    prompt: "A lender advertises: \"Just 1.5% a month. That is only 18% a year.\" Interest compounds monthly on whatever is unpaid. What does the claim understate?"
    explanation: |-
      1.5% × 12 = 18% is the nominal annual rate. If nothing is paid for a year, the debt grows by a factor of 1.015 multiplied by itself 12 times, which is 1.1956. The effective rate is 19.56%.

      The word "only" does the work in the advertisement. Small monthly rates sound harmless because people compare them with yearly ones.

      "The monthly rate, which should be 1.8%" invents an arithmetic error. 18% ÷ 12 is 1.5%, so the nominal conversion is right.

      "The nominal annual rate, which is really 15%" divides or drops something; 1.5% × 12 is 18%.

      "Nothing, because rates are always added across months" is wrong when unpaid interest is added to the balance. Adding is right only for simple interest.
    options:
      - text: "The monthly rate, which should be 1.8%"
      - text: "The nominal annual rate, which is really 15%"
      - text: "Nothing, because rates are always added across months"
      - text: "The effective yearly cost, which is 19.56% if nothing is paid"
        correct: true
  - id: "apr-apy-true-statements"
    type: "multiple"
    prompt: "Which statements about APR and APY are true? Select all that apply."
    explanation: |-
      Correct:

      - "At the same quoted annual rate, more frequent compounding gives a higher APY" follows from `(1 + r/m)^m - 1`, which rises with m for any positive r.
      - "With yearly compounding and no fees, APR and APY are equal": with m = 1 the formula returns r.

      Wrong:

      - "The APR on a US mortgage always equals its note rate" is false. The APR also spreads certain upfront finance charges over the loan, so with fees it is higher than the note rate.
      - "A loan's APR can be compared directly with a savings account's APY" is false. One leaves out compounding, the other includes it. Convert one of them first.
      - "Going from monthly to daily compounding roughly doubles the APY" is false. At a 5% rate it moves the APY from 5.12% to 5.13%.
    options:
      - text: "The APR on a US mortgage always equals its note rate"
      - text: "A loan's APR can be compared directly with a savings account's APY"
      - text: "At the same quoted annual rate, more frequent compounding gives a higher APY"
        correct: true
      - text: "With yearly compounding and no fees, APR and APY are equal"
        correct: true
      - text: "Going from monthly to daily compounding roughly doubles the APY"
  - id: "daily-apr-vs-apy-offer"
    type: "single"
    prompt: "Bank A offers a 4.90% annual rate compounded daily (365 days). Bank B offers a 5.00% APY. On a $10,000 deposit held for one year, which pays more?"
    explanation: |-
      Convert Bank A's rate to an APY before comparing.

      - Bank A: `(1 + 0.049/365)^365 - 1` = 5.02%. Interest: $502.17.
      - Bank B: 5.00%. Interest: $500.00.
      - Difference: $2.17 in favor of Bank A.

      The gap is tiny, which is worth knowing too. Convenience, fees and how often the rate changes matter more here.

      "Bank B, by about $10" compares 5.00% with 4.90% as printed, a rate that includes compounding with one that does not.

      "Bank B, by about $2" does the conversion and gets the direction wrong.

      "They pay the same, because both are near 5%" stops before the arithmetic.
    options:
      - text: "Bank B, by about $10"
      - text: "Bank A, by about $2"
        correct: true
      - text: "Bank B, by about $2"
      - text: "They pay the same, because both are near 5%"
---

## Learning objectives

- Convert a nominal annual rate into an effective one for any compounding frequency.
- Explain why more frequent compounding has a ceiling.
- Compare loans with loans and deposits with deposits on the same basis.
- Read what US law requires APR and APY to include.

## The invariant

**Layer: universal math.** A quoted annual rate means nothing until you know how often it is applied. If a nominal annual rate r is split into m periods, then

effective annual rate = `(1 + r/m)^m - 1`

The effective rate is never below r when r is positive, and it equals r only when m = 1. As m grows the result rises toward a limit, `e^r - 1`, and stops there. Moving from yearly to monthly compounding matters. Moving from daily to every second does not.

**Layer: jurisdiction-specific rule.** In the United States two laws fix the labels. The Truth in Lending Act requires lenders to disclose an **APR** (annual percentage rate), a nominal rate that also spreads certain finance charges over the loan. The Truth in Savings Act requires banks to disclose an **APY** (annual percentage yield) on deposits, which is the effective rate, with compounding included. The result is convenient for sellers: borrowing costs are shown without compounding and savings yields are shown with it. Other countries have their own definitions, so check what a printed rate includes.

## Worked example

$1,000 for one year at a nominal 12%:

| Compounding | Effective rate | Balance |
|---|---|---|
| Yearly | 12.00% | $1,120.00 |
| Quarterly | 12.55% | $1,125.51 |
| Monthly | 12.68% | $1,126.83 |
| Daily | 12.75% | $1,127.47 |
| Continuous (the limit) | 12.75% | $1,127.50 |

The step from yearly to monthly is worth $6.83. The step from monthly to continuous is worth $0.67.

Fees are the other reason an APR differs from the rate in the contract. A $200,000 mortgage at 6% for 30 years costs $1,199.10 a month. If the borrower also pays $4,000 of finance charges upfront, the loan really delivers $196,000 for the same payments. The rate that makes those payments worth $196,000 today is 6.19%, and that is the APR. It assumes the loan is kept to the end; a borrower who sells after three years spreads the $4,000 over far less time and pays a higher effective cost.

## Where this shows up today

As of December 2026, comparison sites list savings accounts by APY and cards and loans by APR. Watch for three things: "up to" rates that apply only to part of a balance, introductory rates that expire, and "1% a month" style quotes from lenders that hide the yearly figure. A quote without a compounding period is incomplete.

## Pitfalls checklist

- Comparing an APR with an APY as if they were the same measure.
- Multiplying a monthly rate by 12 and calling it the effective cost.
- Choosing a mortgage by APR alone when you expect to sell or refinance early.
- Paying for "daily compounding" as if it were a large advantage over monthly.
- Ignoring fees on a small deposit that exceed the extra yield.

## Key takeaways

- Effective rate = `(1 + r/m)^m - 1`. Convert before you compare.
- Compounding frequency has a ceiling, `e^r - 1`; beyond monthly, little is left to gain.
- In the US, APR excludes compounding and includes certain fees. APY includes compounding.
- Rule of thumb: compare deposits by APY, loans by APR for the time you will really keep them.

## Sources

- Consumer Financial Protection Bureau. Regulation Z (Truth in Lending), 12 CFR Part 1026, and Regulation DD (Truth in Savings), 12 CFR Part 1030.
- Consumer Financial Protection Bureau. *What is the difference between a mortgage interest rate and an APR?* (Ask CFPB).
- Brealey R, Myers S, Allen F. *Principles of Corporate Finance*. McGraw-Hill (compounding intervals).
