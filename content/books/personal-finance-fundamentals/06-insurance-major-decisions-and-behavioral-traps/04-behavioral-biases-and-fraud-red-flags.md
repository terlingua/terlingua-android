---
title: "Behavioral Biases and Fraud Red Flags"
questions:
  - id: "refund-is-a-loan"
    type: "single"
    prompt: "A US employee who claims no refundable credits says: \"I got a $3,000 tax refund this year. Free money! I am spending it.\" What does a refund of that size really mean?"
    explanation: |-
      A refund returns tax that was withheld in excess of what was owed. Withholding was too high by $3,000 ÷ 12 = $250 a month, and the government held the money without paying interest. If the same person carried a card balance during the year, those $250 a month were borrowed back at the card's rate.

      Calling the refund "free" is *mental accounting*: money is treated differently because of the label on it. The refund is ordinary pay that arrived late.

      "The government paid a bonus for filing early" is false. Filing early changes only when the refund arrives.

      "The person's tax rate must have fallen" does not follow. Refunds depend on withholding and can be large at any rate. (Refundable credits, which this person does not claim, are the one part of a refund that can exceed the tax paid.)

      "The refund will be taxed as income next year" is generally false for a federal refund.
    options:
      - text: "About $250 a month of the person's own pay was withheld and lent out at no interest"
        correct: true
      - text: "The government paid a bonus for filing early"
      - text: "The person's tax rate must have fallen"
      - text: "The refund will be taxed as income next year"
  - id: "money-weighted-gap"
    type: "single"
    prompt: "A fund gains 40% in its first year and loses 30% in its second. An investor holds $1,000 in the first year and, excited by the result, adds $9,000 at the start of the second. What is the investor's overall gain or loss on the $10,000 put in?"
    explanation: |-
      - End of year 1: $1,000 × 1.40 = $1,400.
      - After adding: $1,400 + $9,000 = $10,400.
      - End of year 2: $10,400 × 0.70 = $7,280.
      - Result: $7,280 − $10,000 = −$2,720, or −27.2%.

      The fund itself returned 1.40 × 0.70 − 1 = −2.0% over the two years. The gap between fund and investor comes from chasing performance: most of the money arrived just in time for the fall. This is *recency bias* expressed in dollars.

      "A loss of $200, or 2.0%" applies the fund's two-year return to all the money, as if $10,000 had been there from the start.

      "A gain of $1,000, or 10.0%" adds the fund's returns: 40% − 30%.

      "A loss of $3,000, or 30.0%" ignores the $400 gained in the first year.
    options:
      - text: "A loss of $200, or 2.0%"
      - text: "A loss of $2,720, or 27.2%"
        correct: true
      - text: "A gain of $1,000, or 10.0%"
      - text: "A loss of $3,000, or 30.0%"
  - id: "disposition-effect"
    type: "single"
    prompt: "An investor must raise cash. He sells the stock that is up 30% and keeps the one that is down 30%, saying: \"I will sell that one when it gets back to what I paid.\" What is driving the decision?"
    explanation: |-
      The price he paid is an *anchor*. The market does not know it and will not act on it. *Loss aversion* (Kahneman and Tversky, 1979) makes a realized loss hurt more than an equal gain pleases, so people hold losers to avoid making the loss official. Selling winners early and keeping losers is known as the disposition effect.

      The useful question is: "If I had this amount in cash, would I buy this stock today?" In a US taxable account taxes point the other way as well, since realizing a loss reduces tax and realizing a gain creates it.

      "Diversification, because he keeps a stock that is cheap" is wrong. A lower price does not make a stock cheap, and keeping one stock is not diversifying.

      "Tax planning, because gains are better realized early" has it backwards.

      "Sound analysis, because a fallen stock is likely to recover" assumes what it needs to prove. A price that fell 30% is not owed a recovery.
    options:
      - text: "Diversification, because he keeps a stock that is cheap"
      - text: "Tax planning, because gains are better realized early"
      - text: "Loss aversion, with the purchase price as an anchor"
        correct: true
      - text: "Sound analysis, because a fallen stock is likely to recover"
  - id: "two-percent-a-week"
    type: "single"
    prompt: "A messaging group promises \"a guaranteed 2% a week\". If that were true and gains were reinvested for 52 weeks, what would the yearly return be, and what does it tell you?"
    explanation: |-
      `1.02^52 - 1` = 1.80, or 180% a year. $10,000 would become $28,003 after one year and $78,418 after two.

      Nobody with access to such a return needs your money. They could borrow at ordinary rates and own the financial system within a few decades. A high return that is also *guaranteed* is the clearest sign of a Ponzi scheme, in which early investors are paid with the deposits of later ones. Early withdrawals that work smoothly are part of the method and prove nothing.

      "About 104%, which is high but possible" adds the weekly returns without compounding, and draws the wrong conclusion too.

      "About 24%, a good year for stocks" is 2% a *month* without compounding.

      "About 180%, so a small test deposit is a sensible first step" has the right number and walks into the trap. The test payout is the bait.
    options:
      - text: "About 104%, which is high but possible"
      - text: "About 24%, a good year for stocks"
      - text: "About 180%, so a small test deposit is a sensible first step"
      - text: "About 180%, which no honest source can guarantee"
        correct: true
  - id: "red-flags"
    type: "multiple"
    prompt: "Which of these are recognized warning signs of investment fraud? Select all that apply."
    explanation: |-
      Correct:

      - "High returns with little or no risk" contradicts how markets work. Risk and expected return travel together.
      - "Pressure to act before you have time to check" exists because checking would end the sale.
      - "Pay that depends mainly on recruiting others" marks a pyramid scheme. If each member must recruit six, thirteen levels would need more than 13 billion people.

      Wrong:

      - "Returns that go up and down from year to year" is what honest risky investments look like. Perfectly smooth returns are the suspicious pattern.
      - "A fee schedule published in the offering documents" is normal disclosure. Compare the fees; their existence is not a red flag.
    options:
      - text: "Returns that go up and down from year to year"
      - text: "A fee schedule published in the offering documents"
      - text: "High returns with little or no risk"
        correct: true
      - text: "Pressure to act before you have time to check"
        correct: true
      - text: "Pay that depends mainly on recruiting others"
        correct: true
  - id: "brokerage-failure-limits"
    type: "single"
    prompt: "Assume that SIPC protects up to $500,000 per customer at a failed member brokerage, of which at most $250,000 may be for cash. A broker fails, and a customer's account is missing $200,000 of securities and $280,000 of cash. Before the failure her shares had also fallen $90,000 in value. How much can SIPC advance?"
    explanation: |-
      - Securities: $200,000, covered.
      - Cash: $280,000, capped at $250,000.
      - Total: $450,000, within the overall limit of $500,000.
      - Fall in market value: not covered at all.

      SIPC restores *missing* property when a member firm fails. It does not insure anyone against losing money on an investment, a bad recommendation or a worthless security.

      "$480,000" ignores the limit on cash.

      "$500,000" assumes that the overall limit is paid in full.

      "$540,000" adds the market loss to the covered amounts.
    options:
      - text: "$480,000"
      - text: "$450,000"
        correct: true
      - text: "$500,000"
      - text: "$540,000"
---

## Learning objectives

- Name the common biases and the decisions they distort.
- Measure the cost of chasing performance.
- Test a promised return with compound arithmetic.
- Know what SIPC covers and what it does not.

## The invariant

**Layer: empirical evidence.** People depart from careful calculation in predictable ways. Kahneman and Tversky's *prospect theory* (1979) found that we judge outcomes as gains and losses from a reference point, and that losses weigh more than equal gains. Several other patterns are well documented:

| Bias | What it sounds like | Question that helps |
|---|---|---|
| Loss aversion | "It is not a loss until I sell" | Would I buy this today? |
| Mental accounting | "It is only the bonus" | Would I spend this from my salary? |
| Anchoring | "It was twice this price last year" | What is it worth without its history? |
| Recency | "Tech always goes up" | What happened over 30 years, not 3? |
| Herding, fear of missing out | "Everyone at work is in it" | Who buys from them? |

**Layer: universal economics.** Fraud exploits the same patterns, and one piece of economics is enough to stop most of it: *high returns cannot be guaranteed*. If a riskless investment paid far more than Treasury bills, large institutions would pour in until it did not. So "high, safe and available to you today" describes a product that does not exist.

**Layer: behavioral trade-off.** Knowing about a bias does not remove it. Systems work better: automatic investing, written rules, a waiting period before large decisions, and one person you must tell first.

## Worked example

Put a pitch through four tests. The message reads: "Our AI trading bot has averaged 1% a day with zero losing weeks. Minimum $500. The offer closes tonight. Bring two friends and earn 5% of their deposits."

| Test | Result |
|---|---|
| Compound it | 1% per trading day over 250 days is a factor of about 12 a year |
| Ask who pays | No customer, tenant or borrower is named, so new deposits must be paying |
| Check the pattern | No losing weeks means invented numbers or hidden risk |
| Check the pressure | Tonight's deadline and the recruiting bonus both discourage checking |

Any one of these would be enough to walk away. In the US you can look up a person or firm in FINRA BrokerCheck and in the SEC's adviser database in a few minutes. A missing registration settles the matter. A registration that exists proves little, since scammers copy the names of real firms, so call a number that you found yourself.

If you have already sent money, stop sending more. A "recovery service" that asks for a fee upfront is often the second half of the same fraud.

## Where this shows up today

As of December 2026, the Federal Trade Commission's figures for 2025 show $15.9 billion of reported fraud losses, $7.9 billion of it in investment scams. Losses from scams that began on social media reached $2.1 billion. SIPC covers up to $500,000 per customer, including $250,000 for cash, when a member broker fails. It does not cover market losses, bad advice or most crypto assets, whatever an app's logo suggests.

## Pitfalls checklist

- Waiting to "get back to even" before selling something you would not buy.
- Adding money to a fund because of last year's return.
- Treating bonuses, refunds and gifts as outside the budget.
- Trusting a finance influencer who is paid by the product or by your sign-up.
- Believing that a successful small withdrawal proves that a platform is real.

## Key takeaways

- Losses hurt more than gains please. Decide by future value, not by the price you paid.
- Investors who chase returns can earn far less than the fund they own.
- High, guaranteed and urgent do not occur together in honest offers.
- Rule of thumb: never invest on the day you first hear of something.

## Sources

- Kahneman D, Tversky A. "Prospect Theory: An Analysis of Decision under Risk." *Econometrica*, 1979.
- Shefrin H, Statman M. "The Disposition to Sell Winners Too Early and Ride Losers Too Long." *Journal of Finance*, 1985.
- Federal Trade Commission. [Data Spotlight, April 2026: losses to scams on social media](https://www.ftc.gov/news-events/data-visualizations/data-spotlight/2026/04/reported-losses-scams-social-media-eight-times-higher-2020) and testimony of March 25, 2026 (2025 totals).
- Securities Investor Protection Corporation. [What SIPC Protects](https://sipc.org/for-investors/what-sipc-protects).
- US Securities and Exchange Commission, Investor.gov. Ponzi schemes, pyramid schemes and red flags of fraud.
