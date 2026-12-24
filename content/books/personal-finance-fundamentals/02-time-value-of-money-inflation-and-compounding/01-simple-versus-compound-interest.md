---
title: "Simple Versus Compound Interest"
questions:
  - id: "simple-interest"
    type: "single"
    prompt: "A friend borrows $2,000 for 5 years at 6% *simple* interest and repays everything at the end. How much interest is owed?"
    explanation: |-
      Simple interest is always computed on the original principal.

      - Each year: 6% × $2,000 = $120.
      - Five years: 5 × $120 = $600.

      "$676.45" is the compound result: $2,000 × 1.06^5 − $2,000. The extra $76.45 is interest charged on earlier interest, which a simple-interest loan does not have.

      "$120" is a single year of interest.

      "$2,600" is the total repaid, principal included.
    options:
      - text: "$676.45"
      - text: "$120"
      - text: "$2,600"
      - text: "$600"
        correct: true
  - id: "year-three-trace"
    type: "single"
    prompt: "A $10,000 deposit earns 8% a year, compounded yearly, with nothing added or withdrawn. How much interest is credited in the third year?"
    explanation: |-
      Each year's interest is 8% of the balance at the start of that year.

      - Year 1: 8% × $10,000 = $800.00. Balance $10,800.00.
      - Year 2: 8% × $10,800 = $864.00. Balance $11,664.00.
      - Year 3: 8% × $11,664 = $933.12. Balance $12,597.12.

      "$800.00" is the first year's interest, repeated as if nothing had been added.

      "$864.00" is the second year's interest, one step short.

      "$2,597.12" is the total of all three years.
    options:
      - text: "$933.12"
        correct: true
      - text: "$800.00"
      - text: "$864.00"
      - text: "$2,597.12"
  - id: "interest-on-interest"
    type: "single"
    prompt: "Two accounts start with the same principal and the same yearly rate. One pays simple interest, the other compounds yearly. After many years the second is far ahead. Where does the whole difference come from?"
    explanation: |-
      Both accounts pay the same interest on the original principal. The compounding account also pays interest on the interest already credited, and nothing else differs. That second layer starts at zero, so the accounts are equal after one year, and it grows every year after that.

      "The compounding account uses a higher rate each year" is wrong. The rate is constant. The *base* grows.

      "The compounding account receives new deposits" is wrong. Nothing is added from outside.

      "The simple account loses some of its principal" is wrong. Its principal stays intact, and so does the interest already earned.
    options:
      - text: "The compounding account uses a higher rate each year"
      - text: "From interest earned on interest that was credited earlier"
        correct: true
      - text: "The compounding account receives new deposits"
      - text: "The simple account loses some of its principal"
  - id: "doubling-is-not-ten-percent"
    type: "single"
    prompt: "A brochure says: \"Our clients doubled their money in 10 years. That is 100% in 10 years, or 10% a year.\" What was the yearly compound return, to one decimal place?"
    explanation: |-
      A compound return must satisfy `(1 + r)^10 = 2`, so r = `2^(1/10) - 1` = 0.0718, or 7.2%.

      Check: 10% a year for ten years would give 1.10^10 = 2.59 times the money, not 2.

      "10.0%" divides the total gain by the number of years. That would be right for simple interest. For compounding it always overstates the yearly rate of a gain that took more than one year.

      "5.0%" divides by twenty instead of ten, perhaps by averaging the start and the end.

      "26.0%" is the yearly return that doubles money in three years, not ten: 1.26 × 1.26 × 1.26 = 2.
    options:
      - text: "10.0%"
      - text: "5.0%"
      - text: "7.2%"
        correct: true
      - text: "26.0%"
  - id: "what-widens-the-gap"
    type: "multiple"
    prompt: "Compare the ratio of a compound balance to a simple-interest balance on the same principal at the same rate. Which changes make that ratio larger? Select all that apply."
    explanation: |-
      The ratio is (1 + r)^t ÷ (1 + r × t). It depends on the rate r and the time t, and on nothing else.

      Correct:

      - "Leaving the money invested for more years" gives interest on interest more time to build. At 7% the ratio is 1.16 after 10 years and 2.46 after 30.
      - "A higher yearly rate" feeds the second layer faster.

      Wrong:

      - "Doubling the principal" doubles both balances, so the ratio stays the same.
      - "Paying out the interest every year" removes interest on interest and turns the compound account into a simple one.
      - "Quoting the same rate per month instead of per year" changes the label and not the money.
    options:
      - text: "Doubling the principal"
      - text: "Leaving the money invested for more years"
        correct: true
      - text: "A higher yearly rate"
        correct: true
      - text: "Paying out the interest every year"
      - text: "Quoting the same rate per month instead of per year"
  - id: "spend-or-reinvest-coupons"
    type: "single"
    prompt: "An investor puts $50,000 into an account paying 5% a year. Plan A withdraws the interest each year and spends it. Plan B leaves it in, compounded yearly. After 20 years, how much more interest did Plan B earn, to the nearest dollar?"
    explanation: |-
      - Plan A: 5% × $50,000 = $2,500 a year, or $50,000 in total over 20 years.
      - Plan B: $50,000 × 1.05^20 = $132,665, so interest is $132,665 − $50,000 = $82,665.
      - Difference: $82,665 − $50,000 = $32,665.

      Plan A is not a mistake. The interest paid for something. But spending the interest gives up the second layer of growth.

      "$82,665" is Plan B's interest alone. It must be compared with the $50,000 that Plan A earned.

      "$0, because both earn 5%" compares rates and ignores the growing base.

      "$2,500" is one year of Plan A's interest.
    options:
      - text: "$32,665"
        correct: true
      - text: "$82,665"
      - text: "$0, because both earn 5%"
      - text: "$2,500"
---

## Learning objectives

- Compute simple and compound interest by hand and with a formula.
- Trace compound growth one period at a time.
- Say exactly where the extra money comes from.
- Convert a total gain over several years into a yearly compound rate.

## The invariant

**Layer: universal math.** For principal P, a rate r per period and t periods:

- Simple interest: balance = P × (1 + r × t)
- Compound interest: balance = `P * (1 + r)^t`

Simple interest grows along a straight line, because each period adds the same amount. Compound interest grows exponentially, because each period adds the same *percentage* of a growing base.

The two formulas agree at t = 1 and separate afterwards. Their difference is interest on interest and nothing more. Compounding is not a special product or a talent. It is what happens when earnings stay invested. It also has no preference for which side of the loan you are on: a credit-card balance compounds with the same formula.

To reverse the process and find the yearly rate behind a total growth factor G over t years, use r = `G^(1/t) - 1`. Dividing the total percentage gain by the number of years is a common error. It treats compound growth as simple.

## Worked example

$10,000 at 7% a year, with nothing added:

| Years | Simple | Compound | Interest on interest |
|---|---|---|---|
| 1 | $10,700 | $10,700 | $0 |
| 2 | $11,400 | $11,449 | $49 |
| 10 | $17,000 | $19,672 | $2,672 |
| 20 | $24,000 | $38,697 | $14,697 |
| 30 | $31,000 | $76,123 | $45,123 |
| 40 | $38,000 | $149,745 | $111,745 |

Follow the second year. Simple interest pays 7% of $10,000 again, $700. Compound interest pays 7% of $10,700, which is $49 more, because last year's $700 is now earning too.

In the early rows the last column is a footnote. By year 40 it is about 75% of the whole compound balance. This is why compounding feels disappointing for years and then seems sudden. The formula never changed; the base did.

A constant 7% is an assumption that keeps the example readable. Deposits with a fixed rate behave this way for their term. Risky assets do not deliver the same return every year, and chapter 4 deals with what that does to growth.

## Where this shows up today

As of December 2026, savings accounts and credit cards compound, usually daily, while US Treasury notes and bonds pay their coupons out in cash twice a year. A coupon compounds only if you reinvest it. Funds and brokers offer automatic reinvestment of dividends and interest. It is often a setting you have to switch on, and it is the difference between the two middle columns above.

## Pitfalls checklist

- Dividing a multi-year gain by the number of years and calling the result an annual return.
- Judging a savings plan in its first years, when nearly all growth is deposits.
- Assuming a bond's coupon compounds by itself.
- Forgetting that debt compounds against you by the same formula.
- Taking a projection at a constant rate as a forecast for risky assets.

## Key takeaways

- Simple interest works on the principal, compound interest on the principal plus past interest.
- After one period they are equal. After decades, interest on interest is most of the balance.
- Yearly compound rate = `G^(1/t) - 1`, never total gain ÷ years.
- Rule of thumb: to let money compound, keep earnings invested and give it time.

## Sources

- Fisher I. *The Theory of Interest*. Macmillan, 1930.
- Brealey R, Myers S, Allen F. *Principles of Corporate Finance*. McGraw-Hill (present and future values).
- US Securities and Exchange Commission, Investor.gov. Compound interest calculator.
