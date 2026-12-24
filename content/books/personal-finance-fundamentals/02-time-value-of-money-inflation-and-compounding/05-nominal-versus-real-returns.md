---
title: "Nominal Versus Real Returns"
questions:
  - id: "fisher-division"
    type: "single"
    prompt: "A fund returns 9.0% in a year when prices rise 4.0%. Using the exact Fisher equation, what was the real return, to two decimal places?"
    explanation: |-
      The exact relation is (1 + nominal) = (1 + real) × (1 + inflation), so real = (1 + nominal) ÷ (1 + inflation) − 1.

      - 1.09 ÷ 1.04 = 1.048077.
      - Real return: 4.81%.

      Check in goods: something that cost $100 now costs $104. The $109 in the account buys $109 ÷ $104 = 1.048 times as much as before.

      "5.00%" subtracts, 9% − 4%. That is a handy estimate and it is always too high when both rates are positive, because the gain itself has also lost purchasing power.

      "13.36%" multiplies the two growth factors, 1.09 × 1.04, instead of dividing.

      "2.25%" divides one rate by the other, 9 ÷ 4.
    options:
      - text: "5.00%"
      - text: "13.36%"
      - text: "2.25%"
      - text: "4.81%"
        correct: true
  - id: "cash-purchasing-power"
    type: "single"
    prompt: "Someone keeps $100,000 in an account that pays no interest for 20 years while prices rise 2.5% a year. How much will it buy at the end, in today's prices, to the nearest dollar?"
    explanation: |-
      Prices grow by 1.025^20 = 1.638616. Divide the unchanged balance by that factor:

      $100,000 ÷ 1.638616 = $61,027.

      The statement still shows $100,000. Nothing was stolen and no transaction appears, which is why this loss is easy to miss.

      "$50,000" subtracts 20 × 2.5% = 50%. Inflation compounds on a shrinking base, so the loss is smaller than that.

      "$97,500" takes off a single year of inflation.

      "$163,862" multiplies by the price factor instead of dividing. That is how many dollars would be needed in 20 years to match $100,000 today.
    options:
      - text: "$61,027"
        correct: true
      - text: "$50,000"
      - text: "$97,500"
      - text: "$163,862"
  - id: "raise-below-inflation"
    type: "single"
    prompt: "An employee's pay rises 2% in a year when prices rise 5%. What happened to the pay in real terms, to one decimal place?"
    explanation: |-
      Real change = 1.02 ÷ 1.05 − 1 = 0.971429 − 1 = −2.9%.

      The paycheck is larger and buys less. Judging it by the number printed on it is called *money illusion*. People accept a 2% raise under 5% inflation more calmly than a 3% pay cut with stable prices, although the two are close to the same thing.

      "It rose 2.0%" is the nominal change.

      "It fell 3.0%" subtracts the rates. It is a fair estimate, but the exact answer to one decimal is −2.9%.

      "It fell 5.0%" ignores the raise.
    options:
      - text: "It rose 2.0%"
      - text: "It fell 2.9%"
        correct: true
      - text: "It fell 3.0%"
      - text: "It fell 5.0%"
  - id: "after-tax-real-return"
    type: "single"
    prompt: "An advertisement says: \"Inflation is 4%. Our certificate pays 5%, so your purchasing power grows 1% a year.\" A saver pays 22% tax on interest. What is the saver's real return after tax, to one decimal place?"
    explanation: |-
      Tax is due on the whole nominal interest, including the part that only makes up for inflation.

      - After-tax nominal return: 5% × (1 − 0.22) = 3.9%.
      - Real: 1.039 ÷ 1.04 − 1 = −0.1%.

      The certificate roughly keeps pace with prices. It does not grow purchasing power for this saver.

      "1.0%" repeats the advertisement, which subtracts and ignores tax.

      "0.8%" taxes only the 1% difference. Tax law does not work that way for ordinary interest.

      "−1.1%" is 3.9% minus 5%. It takes the certificate's rate for the inflation rate.
    options:
      - text: "1.0%"
      - text: "0.8%"
      - text: "−0.1%"
        correct: true
      - text: "−1.1%"
  - id: "inflation-protection-mechanics"
    type: "multiple"
    prompt: "Which statements about inflation-linked US government debt are correct? Select all that apply."
    explanation: |-
      Correct:

      - "TIPS principal is adjusted by the consumer price index, and the coupon is paid on the adjusted principal" describes the mechanism. The coupon *rate* is fixed and the dollar amount moves.
      - "A TIPS held to maturity repays at least its original principal" is a feature of the security: at maturity it pays the greater of the adjusted and the original principal.

      Wrong:

      - "The market price of a TIPS cannot fall before maturity" is false. When real yields rise, prices of existing TIPS fall, and a holder who sells early can lose money.
      - "An ordinary Treasury bond held to maturity protects purchasing power, because the government stands behind it" confuses two risks. The government promises dollars. It does not promise what they will buy.
      - "I bonds can be sold to another investor when the owner needs cash" is false. They cannot be traded; the owner redeems them with the Treasury, after a minimum holding period.
    options:
      - text: "TIPS principal is adjusted by the consumer price index, and the coupon is paid on the adjusted principal"
        correct: true
      - text: "A TIPS held to maturity repays at least its original principal"
        correct: true
      - text: "The market price of a TIPS cannot fall before maturity"
      - text: "An ordinary Treasury bond held to maturity protects purchasing power, because the government stands behind it"
      - text: "I bonds can be sold to another investor when the owner needs cash"
  - id: "tips-coupon"
    type: "single"
    prompt: "A TIPS has $10,000 of original principal and a fixed 2% yearly coupon rate. The price index has risen 5% since it was issued. Ignoring the split into two half-year payments, how much interest does it pay over a year at that index level?"
    explanation: |-
      - Adjusted principal: $10,000 × 1.05 = $10,500.
      - Interest: 2% × $10,500 = $210.

      Both the coupon and the final repayment follow the index, so the investor's real yield stays what it was at purchase, if the security is held to maturity.

      "$200" applies the coupon to the original principal and misses the adjustment.

      "$700" adds inflation to the coupon rate, 7% × $10,000. The inflation part is added to principal, not paid out as interest.

      "$525" applies the 5% inflation rate to the adjusted principal instead of the 2% coupon.
    options:
      - text: "$210"
        correct: true
      - text: "$200"
      - text: "$700"
      - text: "$525"
  - id: "i-bond-composite"
    type: "single"
    prompt: "The US Treasury computes an I bond's composite rate as fixed rate + 2 × semiannual inflation rate + fixed rate × semiannual inflation rate. For bonds issued from November 2026 through April 2027 the fixed rate is 1.40% and the semiannual inflation rate is 2.04%. What is the composite rate, to two decimal places?"
    explanation: |-
      - Fixed rate: 0.0140.
      - Two half-years of inflation: 2 × 0.0204 = 0.0408.
      - Cross term: 0.0140 × 0.0204 = 0.0002856.
      - Sum: 0.0550856, or 5.51%.

      The cross term is the Fisher equation at work: the real return is earned on a principal that is itself growing with prices.

      "3.44%" adds the half-year inflation rate only once.

      "5.48%" leaves out the cross term.

      "4.08%" is the inflation part alone, without the fixed rate.
    options:
      - text: "3.44%"
      - text: "5.51%"
        correct: true
      - text: "5.48%"
      - text: "4.08%"
---

## Learning objectives

- Convert nominal returns, raises and balances into real terms.
- Use the exact Fisher equation and know when subtraction is good enough.
- Include tax before judging whether savings keep up with prices.
- Explain how inflation-linked bonds work without quoting today's yields.

## The invariant

**Layer: universal math.** A nominal return counts currency. A real return counts what the currency buys. With inflation i over the same period, Irving Fisher's relation is exact:

(1 + nominal) = (1 + real) × (1 + inflation)

so real = `(1 + n) / (1 + i) - 1`. Subtracting inflation from the nominal return is an approximation. It is off by about the size of the real return times inflation, which is negligible at 3% and serious at 30%.

To express a future balance in today's prices, divide it by the price growth factor `(1 + i)^t`. You may do this at the end, or grow the money at the real rate from the start. Both give the same answer. Mixing them, for instance by comparing a nominal balance with a spending goal in today's prices, does not.

**Layer: behavioral trade-off.** People react to the number on the paycheck or statement more than to what it buys. Economists call this *money illusion*. It makes a "safe" account that never shows a loss feel safer than it is, and it makes a raise below inflation feel like progress.

**Layer: jurisdiction-specific rule.** Income tax in the US, as in many countries, generally applies to nominal interest and nominal gains. A saver is taxed on the part of the return that only offsets inflation, so real after-tax returns can be negative while the statement grows.

## Worked example

$10,000 grows at a nominal 8% for 30 years while prices rise 3% a year.

```python
nominal, inflation, years = 0.08, 0.03, 30
real = (1 + nominal) / (1 + inflation) - 1
balance = 10_000 * (1 + nominal) ** years

print(f"nominal balance        {balance:,.0f}")
print(f"in today's prices      {balance / (1 + inflation) ** years:,.0f}")
print(f"grown at the real rate {10_000 * (1 + real) ** years:,.0f}")
print(f"grown at 8% - 3% = 5%  {10_000 * 1.05 ** years:,.0f}")
print(f"exact real rate        {real:.4%}")
```

Output:

```bash
nominal balance        100,627
in today's prices      41,457
grown at the real rate 41,457
grown at 8% - 3% = 5%  43,219
exact real rate        4.8544%
```

The headline balance of $100,627 buys what $41,457 buys today. The purchasing power still quadrupled, which is a good result; it is just not the tenfold result on the statement. The subtraction shortcut overstates it by $1,762.

## Where this shows up today

As of December 2026, the US Treasury sells two inflation-linked products. TIPS trade in the market and adjust their principal with the consumer price index. I bonds do not trade. They combine a fixed rate with an inflation rate that resets every six months: 5.51% composite, with a 1.40% fixed part, for bonds issued November 2026 to April 2027. Purchases are capped at $10,000 of electronic I bonds per person per year.

## Pitfalls checklist

- Celebrating an account balance without asking what it will buy.
- Subtracting inflation when rates are high. Divide instead.
- Comparing a fixed pension or annuity payment 25 years from now with today's prices.
- Calling cash "risk-free". It is free of price swings, not of inflation.
- Assuming an I bond's current composite rate lasts. The inflation part resets every six months.

## Key takeaways

- Real return = `(1 + n) / (1 + i) - 1`.
- At 3% inflation a dollar buys about $0.41 worth of today's goods after 30 years.
- Tax falls on nominal returns, so compute after-tax real returns before calling something safe.
- Rule of thumb: plan long horizons in today's prices with real returns, and never mix the two.

## Sources

- Fisher I. *The Theory of Interest*. Macmillan, 1930.
- Shafir E, Diamond P, Tversky A. "Money Illusion." *Quarterly Journal of Economics*, 1997.
- US Treasury, TreasuryDirect. [I bonds interest rates](https://treasurydirect.gov/savings-bonds/i-bonds/i-bonds-interest-rates/) (composite rate formula) and Treasury Inflation-Protected Securities (TIPS).
- US Bureau of Labor Statistics. Consumer Price Index.
