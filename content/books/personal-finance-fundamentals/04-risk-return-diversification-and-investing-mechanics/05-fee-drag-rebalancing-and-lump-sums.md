---
title: "Fee Drag, Rebalancing and Lump Sums"
questions:
  - id: "thirty-year-fee-gap"
    type: "single"
    prompt: "$100,000 is invested for 30 years and earns 7% a year before fees. Fund A charges 0.03% of assets a year and Fund B 1.00%. If the yearly growth factor is 1.07 × (1 − fee), how much less does Fund B end with, to the nearest thousand dollars?"
    explanation: |-
      - Fund A: $100,000 × (1.07 × 0.9997) compounded 30 times = $754,404.
      - Fund B: $100,000 × (1.07 × 0.9900) compounded 30 times = $563,079.
      - Difference: $191,325, about $191,000.

      Fund B's owner gives up about 25% of the final balance, and nearly twice the amount originally invested.

      "$29,000" multiplies the fee gap by the starting amount and by 30 years: 0.97% × $100,000 × 30. It ignores that fees are charged on a growing balance and that the money taken would have grown too.

      "$970" is the gap for the first year only.

      "$563,000" is Fund B's final balance, not the shortfall.
    options:
      - text: "About $191,000"
        correct: true
      - text: "About $29,000"
      - text: "About $970"
      - text: "About $563,000"
  - id: "fee-share-of-real-return"
    type: "single"
    prompt: "A salesperson says: \"Our fee is only 1%. You will hardly notice it.\" The portfolio's expected return is 4% a year after inflation, before the fee. How should a careful investor restate the fee?"
    explanation: |-
      The fee is quoted as a share of the *assets*. The investor cares about the *return*, and that is much smaller.

      1% ÷ 4% = 25% of the expected real return, every year, whether or not the return shows up.

      "As 1% of the return, because fees are paid out of gains" is what the word "only" suggests. The fee is charged on the whole balance, in losing years too.

      "As 4% of the portfolio, because fees compound" multiplies when it should divide.

      "As zero, if the fund beats its benchmark" assumes the result that the fee is supposed to buy.
    options:
      - text: "As 1% of the return, because fees are paid out of gains"
      - text: "As a quarter of the expected real return"
        correct: true
      - text: "As 4% of the portfolio, because fees compound"
      - text: "As zero, if the fund beats its benchmark"
  - id: "stacked-fees"
    type: "single"
    prompt: "An investor has $500,000 with an adviser who charges 1.0% of assets a year and uses funds that cost 0.5%. Investments earn 6% a year before all costs. The yearly growth factor is 1.06 × 0.99 × 0.995. What is the balance after 20 years, to the nearest thousand dollars?"
    explanation: |-
      - Net growth factor: 1.06 × 0.99 × 0.995 = 1.044153, or 4.4% a year.
      - After 20 years: $500,000 × 2.372918 = $1,186,000.

      With a 0.03% index fund and no adviser the same market would give $1,594,000. The two layers cost about $408,000 over 20 years. Advice can be worth paying for. This is the price to compare it with.

      "$1,604,000" leaves out both fees.

      "$1,312,000" counts the adviser's fee and forgets the funds' own costs, which never appear on the adviser's bill.

      "$1,451,000" counts the funds' costs and forgets the adviser.
    options:
      - text: "$1,604,000"
      - text: "$1,312,000"
      - text: "$1,186,000"
        correct: true
      - text: "$1,451,000"
  - id: "rebalance-trade"
    type: "single"
    prompt: "A $100,000 portfolio starts at 60% stocks and 40% bonds. Over a year stocks gain 25% and bonds are unchanged. How much stock must be sold, and moved into bonds, to return to 60/40?"
    explanation: |-
      - Stocks: $60,000 × 1.25 = $75,000. Bonds: $40,000. Total: $115,000.
      - Stock share now: $75,000 ÷ $115,000 = 65.2%.
      - Target stock amount: 60% × $115,000 = $69,000.
      - Sell: $75,000 − $69,000 = $6,000.

      Check the other side: $40,000 + $6,000 = $46,000, which is 40% of $115,000.

      "$15,000" sells the whole gain, which would leave stocks at 52%.

      "$9,000" sells 60% of the gain.

      "$5,217" applies the 5.2-point drift to the original $100,000 instead of the current total.
    options:
      - text: "$15,000"
      - text: "$9,000"
      - text: "$5,217"
      - text: "$6,000"
        correct: true
  - id: "purpose-of-rebalancing"
    type: "multiple"
    prompt: "What does a rule for rebalancing accomplish? Select all that apply."
    explanation: |-
      Correct:

      - "It keeps the portfolio's risk near the level that was chosen": without it, the asset that grows fastest takes over. For most stock-and-bond portfolios that means drifting toward more stock risk.
      - "It makes you trim what has risen and add to what has lagged without a forecast": the rule decides, not the news.

      Wrong:

      - "It guarantees a higher return than leaving the portfolio alone" is false. Over long periods, not rebalancing often ends with more money *and* more risk, because stocks have usually outgrown bonds.
      - "It works only if done at least weekly" is false. Once a year, or when an asset drifts several points from its target, is common. Frequent trades add costs and taxes.
      - "It protects the portfolio from losing value in a crash" is false. A 60/40 portfolio still falls when stocks fall. It falls less than one that has drifted to 80/20.
    options:
      - text: "It makes you trim what has risen and add to what has lagged without a forecast"
        correct: true
      - text: "It guarantees a higher return than leaving the portfolio alone"
      - text: "It works only if done at least weekly"
      - text: "It protects the portfolio from losing value in a crash"
      - text: "It keeps the portfolio's risk near the level that was chosen"
        correct: true
  - id: "lump-sum-versus-dca"
    type: "single"
    prompt: "Someone inherits $120,000 and must choose between investing it in a diversified portfolio today and spreading it over 12 months. Which statement describes the trade-off correctly?"
    explanation: |-
      Money waiting in cash earns the cash rate. If the portfolio's *expected* return is higher than that, each month of waiting has an expected cost, so investing at once has the higher expected value. Spreading the purchases narrows the range of outcomes in the first year and reduces the regret of having bought just before a fall. It is a form of insurance against regret, with an expected price.

      "Spreading has the higher expected return, because it buys at a lower average price" is a common claim. Buying more shares when prices are low makes the average *cost per share* lower than the average price; it does not make up for being out of the market.

      "Investing at once always turns out better" is false. It turns out worse whenever prices fall during the year.

      "The two are identical after one year" is false. The money has been in the market for different lengths of time.

      This is a choice about a sum already in hand. Investing part of every paycheck is not spreading by choice. It is investing at once, each time money arrives.
    options:
      - text: "Spreading has the higher expected return, because it buys at a lower average price"
      - text: "Investing at once has the higher expected value, and spreading lowers the risk of regret"
        correct: true
      - text: "Investing at once always turns out better"
      - text: "The two are identical after one year"
---

## Learning objectives

- Compound a yearly fee over decades and express it as money.
- Restate a fee as a share of the expected real return.
- Compute the trade that restores a target allocation.
- Weigh investing a windfall at once against spreading it.

## The invariant

**Layer: universal math.** A yearly fee f on assets multiplies the balance by (1 − f) every year, exactly as a return multiplies it by (1 + r). After t years the balance is

`start * ((1 + r) * (1 - f))^t`

so a constant fee leaves you with a share (1 − f) to the power t of what you would have had. This share does not depend on the return. With a 1% fee it is about 74% after 30 years, in good markets and in bad. Fees are the one part of future performance that you know in advance.

Rebalancing is arithmetic too. Compute the new total, multiply it by the target weights, and trade the difference.

**Layer: behavioral trade-off.** Two choices in this section have no single right answer. *Rebalancing* controls risk, and it may cost some return. *Lump sum or spreading* (often called dollar-cost averaging) trades expected value against regret. In both cases a rule fixed in advance does more good than a perfect rule applied when you feel like it.

## Worked example

$100,000 earns 7% a year before costs. The first investor uses index funds at 0.03%. The second uses funds at 1.00%. The third uses 1.00% funds *and* pays an adviser 1.0% of assets.

| After | 0.03% fund | 1.00% fund | 1.00% fund + 1.0% adviser | Third investor's shortfall |
|---|---|---|---|---|
| 20 years | $384,653 | $316,504 | $258,871 | 33% |
| 30 years | $754,404 | $563,079 | $416,510 | 45% |
| 40 years | $1,479,581 | $1,001,749 | $670,142 | 55% |

The third investor took the same market risk as the first, supplied all the money, and after 40 years holds less than half as much.

Now the windfall. Someone with $120,000 expects 7% from the portfolio and 3% from cash. Investing $10,000 at the start of each month leaves $55,000 waiting in cash on average during the year. The expected cost of waiting is about $55,000 × (7% − 3%) = $2,200, or 1.8% of the sum. That is the price of the insurance against regret. For someone who would otherwise sell in a panic, or never invest at all, it may be money well spent.

## Where this shows up today

As of December 2026, several large US fund companies offer broad index funds and ETFs with expense ratios below 0.10%, and automated advisers charge a fraction of the traditional 1%. Commission-free trading apps removed one cost and added a temptation: alerts, streaks and options trading earn the firms money when customers trade often. A low price per trade does not make many trades cheap.

## Pitfalls checklist

- Judging a fee against the balance and not against the return.
- Missing the second layer: adviser fee *plus* fund expenses, and sometimes trading or wrap fees.
- Rebalancing in a taxable account by selling at a gain when new contributions could do the job.
- Calling it caution when a windfall has been sitting in cash for three years.
- Checking the portfolio daily and trading on what you see.

## Key takeaways

- A fee of f leaves (1 − f) to the power t of your wealth. At 1% for 30 years, a quarter is gone.
- Compare fees with expected *real* returns. 1% is often 20% to 25% of them.
- Rebalance by rule to control risk, and use new money first.
- Rule of thumb: invest a windfall at once if you can live with a bad first year. Otherwise spread it over a fixed, short schedule and keep to it.

## Sources

- US Securities and Exchange Commission, Investor.gov. Investor Bulletin: *How Fees and Expenses Affect Your Investment Portfolio*.
- Bogle J. "The Arithmetic of 'All-In' Investment Expenses." *Financial Analysts Journal*, 2014.
- Constantinides G. "A Note on the Suboptimality of Dollar-Cost Averaging as an Investment Policy." *Journal of Financial and Quantitative Analysis*, 1979.
- Barber B, Odean T. "Trading Is Hazardous to Your Wealth." *Journal of Finance*, 2000.
