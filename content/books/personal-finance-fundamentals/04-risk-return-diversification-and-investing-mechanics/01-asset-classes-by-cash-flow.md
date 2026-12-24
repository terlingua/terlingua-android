---
title: "Asset Classes by Cash Flow"
questions:
  - id: "zero-coupon-repricing"
    type: "single"
    prompt: "A bond pays nothing until it returns $1,000 in 10 years. The market yield for such bonds rises from 4% to 5%. By what percentage does its price change, to one decimal place?"
    explanation: |-
      The price is the present value of the only payment.

      - At 4%: $1,000 ÷ `1.04^10` = $675.56.
      - At 5%: $1,000 ÷ `1.05^10` = $613.91.
      - Change: $613.91 ÷ $675.56 − 1 = −9.1%.

      The promised $1,000 has not changed. Someone who holds to maturity still receives it. Someone who sells today must match the new yield, and does that through a lower price.

      "−1.0%" moves the price by the change in the yield. The change applies to every one of the ten years.

      "+9.1%" has the direction reversed. Prices and yields move in opposite directions.

      "0.0%, because the bond is held by the government's promise" confuses safety of repayment with stability of price.
    options:
      - text: "−9.1%"
        correct: true
      - text: "−1.0%"
      - text: "+9.1%"
      - text: "0.0%, because the bond is held by the government's promise"
  - id: "duration-estimate"
    type: "single"
    prompt: "A bond fund has a duration of 6 years. Using the duration rule, estimate the effect on its price if yields rise by 1.5 percentage points."
    explanation: |-
      Price change ≈ −duration × change in yield = −6 × 1.5% = −9%.

      The estimate is a straight line, and the true curve bends slightly in the holder's favor, so the actual loss would be a little smaller. The fund then earns the higher yield on its reinvested money, which makes up for the fall over time.

      "A gain of about 9%" has the sign reversed.

      "A loss of about 1.5%" ignores duration.

      "A loss of about 4%" divides 6 by 1.5 instead of multiplying.
    options:
      - text: "A gain of about 9%"
      - text: "A loss of about 9%"
        correct: true
      - text: "A loss of about 1.5%"
      - text: "A loss of about 4%"
  - id: "residual-claim"
    type: "single"
    prompt: "A company earns $10 million before interest and owes $4 million of interest a year. Earnings before interest then fall by half. By how much does the profit left for shareholders fall? Ignore taxes."
    explanation: |-
      Lenders are paid first. Shareholders own the residual, what is left after everyone else.

      - Before: $10 million − $4 million = $6 million.
      - After: $5 million − $4 million = $1 million.
      - Change: ($6 million − $1 million) ÷ $6 million = 83%.

      The same structure works in good years. If earnings doubled to $20 million, the residual would grow from $6 million to $16 million. This is why shares are riskier than the same company's bonds, and why investors expect more from them.

      "50%" assumes that the loss is shared in proportion with the lenders.

      "40%" is interest divided by the old earnings.

      "100%" would need earnings to fall to $4 million.
    options:
      - text: "50%"
      - text: "40%"
      - text: "83%"
        correct: true
      - text: "100%"
  - id: "dividend-is-not-free"
    type: "single"
    prompt: "An investor owns 100 shares at $50. The company pays a dividend of $1 a share. Ignoring taxes and any other news, what happens to the investor's wealth on the day the shares trade without the dividend?"
    explanation: |-
      The company hands out cash that it owned, so each share is worth about $1 less.

      - Before: 100 × $50 = $5,000.
      - After: 100 × $49 + $100 of cash = $5,000.

      A dividend moves money from the company to your account. It is part of the total return, not an addition to it. In a taxable account it can even cost something, because the tax is due now.

      "It rises by $100, because dividends are extra income" counts the cash and ignores the lower share price.

      "It falls by $100, because the share price drops" counts the lower price and ignores the cash.

      "It rises by 2%, the dividend yield" is the first mistake again, stated as a percentage.
    options:
      - text: "It rises by $100, because dividends are extra income"
      - text: "It falls by $100, because the share price drops"
      - text: "It rises by 2%, the dividend yield"
      - text: "It stays about the same: shares worth $4,900 plus $100 of cash"
        correct: true
  - id: "price-gain-is-not-yield"
    type: "single"
    prompt: "A video says: \"This coin went up 60% last year. That is a 60% yield, far better than any bond.\" What is wrong with the statement?"
    explanation: |-
      A yield is a payment that the asset produces for its holder: interest, rent, or a share of profits. The coin paid nothing. Its holders gained only because the next buyer paid more, and next year's buyer may pay less. The same is true of gold and other commodities. They may have a place in some portfolios, but their return comes entirely from the price.

      "The gain should be stated after inflation" is good practice and does not touch the error. A real price gain is still not a yield.

      "Bonds always return more than coins over one year" is false. In some years they return far less.

      "A 60% gain in one year is impossible" is false. Volatile assets do rise by that much, and fall by as much.
    options:
      - text: "A rise in price is not a payment, and the coin pays its holder nothing"
        correct: true
      - text: "The gain should be stated after inflation"
      - text: "Bonds always return more than coins over one year"
      - text: "A 60% gain in one year is impossible"
  - id: "contractual-cash-flows"
    type: "multiple"
    prompt: "Which of these assets promise their holder specific payments by contract? Select all that apply."
    explanation: |-
      Correct:

      - "A US Treasury note" promises fixed coupons and repayment on a fixed date.
      - "A bank certificate of deposit" promises a stated rate for a stated term.
      - "A corporate bond" promises the same kind of payments as a Treasury note, from a borrower that may default. A promise can be broken; it is still a promise.

      Wrong:

      - "A share of common stock" is a claim on whatever is left after lenders and others are paid. Dividends are decided by the board and can be cut without breaking any contract.
      - "A gold bar" pays nothing. Its owner can only sell it.
    options:
      - text: "A share of common stock"
      - text: "A US Treasury note"
        correct: true
      - text: "A bank certificate of deposit"
        correct: true
      - text: "A corporate bond"
        correct: true
      - text: "A gold bar"
---

## Learning objectives

- Classify assets by who pays the holder and under what conditions.
- Price a simple bond after a change in yields.
- Use duration to estimate interest-rate risk.
- Separate assets that produce cash from assets that only change hands.

## The invariant

**Layer: universal economics.** An asset's long-run return comes from the cash it produces and from the price the next owner will pay. Asking "Who pays me, and why?" sorts the whole market:

| Asset | Source of return | What can go wrong |
|---|---|---|
| Cash and deposits | Interest that resets with market rates | Inflation |
| Bonds | Contractual interest and repayment | Default, rising yields, inflation |
| Stocks | The residual profit of businesses, with no contract | Profits fall, buyers pay less for them |
| Real estate | Rent, minus costs, plus changes in price | Vacancy, repairs, local decline, borrowing |
| Gold, commodities, crypto assets | Only a higher price later | No cash flow to fall back on |

The last row is not a moral judgment. It says that such assets cannot be valued by discounting payments, because there are none. Their price rests on what others will pay.

**Layer: universal math.** A bond's price is the present value of its fixed payments, so when market yields rise, prices of existing bonds fall. *Duration* measures how much:

price change ≈ −duration × change in yield

Longer bonds have higher durations, because more of their value lies far in the future.

## Worked example

Three bonds each pay a 4% yearly coupon and trade at $100 while the market yield is 4%. Then the yield rises to 5%.

| Maturity | Duration | New price | Change |
|---|---|---|---|
| 2 years | 1.9 | $98.14 | −1.9% |
| 10 years | 8.1 | $92.28 | −7.7% |
| 30 years | 17.3 | $84.63 | −15.4% |

All three issuers will make every payment. The loss comes only from the comparison with new bonds that pay 5%. It is also why "bonds are safe" is an incomplete sentence. A Treasury bond is very safe from default and can still lose about 15% of its price when yields jump. Match a bond's duration to the date when you need the money, and most of that risk disappears.

Stocks have no such formula, because no payment is promised. That uncertainty is exactly what investors expect to be paid for.

## Where this shows up today

As of December 2026, broker screens list Treasury bills, bond funds, stock funds and crypto funds side by side with the same one-year return column. The column hides the difference that matters. Look up a bond fund's duration and yield, and a stock fund's holdings. For a token, ask what, if anything, it pays its holder and who funds that payment.

## Pitfalls checklist

- Buying a long-term bond fund as a substitute for savings.
- Choosing stocks for their dividends as if the dividend were free money.
- Reading last year's price gain as a yield.
- Treating "backed by the government" as "cannot fall in price".
- Accepting a "yield" on an asset without asking who pays it.

## Key takeaways

- Ask who pays you and why. Bonds promise, stocks share what is left, gold and coins only change price.
- Bond prices fall when yields rise, by about duration × the change.
- A dividend is a transfer from the company to you, not a bonus.
- Rule of thumb: keep a bond's duration at or below the number of years until you need the money.

## Sources

- Bodie Z, Kane A, Marcus A. *Investments*. McGraw-Hill (bond pricing, duration, equity as a residual claim).
- US Securities and Exchange Commission, Investor.gov. Investor bulletins on interest-rate risk and on asset classes.
- Miller M, Modigliani F. "Dividend Policy, Growth, and the Valuation of Shares." *Journal of Business*, 1961.
