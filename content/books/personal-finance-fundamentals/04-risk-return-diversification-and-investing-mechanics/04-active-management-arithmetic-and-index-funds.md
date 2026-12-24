---
title: "Active Management Arithmetic and Index Funds"
questions:
  - id: "average-active-dollar"
    type: "single"
    prompt: "A stock market returns 8.00% in a year before costs. Index investors hold the whole market at a cost of 0.05%. All other investors, the active ones, pay 1.00% on average. What do the average index dollar and the average active dollar earn after costs?"
    explanation: |-
      Together, all investors own the market. If index investors hold it in market proportions, what remains, held by active investors, is the market in the same proportions. Both groups therefore earn 8.00% *before* costs.

      - Index: 8.00% − 0.05% = 7.95%.
      - Active: 8.00% − 1.00% = 7.00%.

      This is William Sharpe's "arithmetic of active management". It uses addition and no assumption about skill.

      "Index 7.95%, active 9.00%" adds the active cost as if paying more produced it.

      "Index 7.95%, active 8.00%" forgets that active investors also pay their costs.

      "Index 7.00%, active 7.95%" swaps the two groups.
    options:
      - text: "Index 7.95%, active 9.00%"
      - text: "Index 7.95%, active 8.00%"
      - text: "Index 7.00%, active 7.95%"
      - text: "Index 7.95%, active 7.00%"
        correct: true
  - id: "identity-not-efficiency"
    type: "single"
    prompt: "Someone objects: \"The average active dollar trails the index only if markets are efficient. Mine is inefficient, so active managers win there.\" What is wrong with the objection?"
    explanation: |-
      Sharpe's result follows from adding up holdings. In any market, efficient or not, active investors as a group hold the market before costs. If one of them beats it, others must trail by the same dollar amount. Inefficiency may make the winners' gains larger, and then the losers' losses are larger too.

      "It is right for small-company stocks, where research pays" applies the same error to one market. Within small stocks, the active investors as a group still hold the small-stock market.

      "It is right as long as managers are highly skilled" fails because skill decides *who* wins, not the group's average.

      "The result applies only after the index has fallen" is unrelated. The identity holds in every period.
    options:
      - text: "The result is an identity: active investors as a group hold the market, whatever its efficiency"
        correct: true
      - text: "It is right for small-company stocks, where research pays"
      - text: "It is right as long as managers are highly skilled"
      - text: "The result applies only after the index has fallen"
  - id: "persistence-by-luck"
    type: "single"
    prompt: "Suppose fund rankings were pure luck, so each year every fund has a 50% chance of landing in the top half. Of the funds in the top half this year, what share would also be there in each of the next four years?"
    explanation: |-
      Independent chances multiply: 0.5 × 0.5 × 0.5 × 0.5 = 0.0625, or 6.25%.

      Out of 1,000 funds, 500 are in the top half this year, and about 31 of them stay there for four more years by luck alone. Each will have a five-year record that looks like skill. A useful test of skill is whether *more* funds persist than luck predicts.

      "50%" is the chance for a single year.

      "12.5%" multiplies only three times. It is the chance for the next three years.

      "0%" is wrong because luck does produce streaks when many people play.
    options:
      - text: "50%"
      - text: "6.25%"
        correct: true
      - text: "12.5%"
      - text: "0%"
  - id: "surviving-funds-advertisement"
    type: "single"
    prompt: "A fund company's advertisement reads: \"Every one of our 8 stock funds has beaten its benchmark over 10 years.\" Ten years ago the company ran 20 stock funds. What should a reader ask?"
    explanation: |-
      Companies often close or merge funds that do badly, and their records disappear from view. If 12 of the 20 were closed after poor results, the family's true record is 8 winners out of 20, or 40%, and the advertisement shows 8 out of 8. This is *survivorship bias*. Careful studies count the vanished funds.

      "Whether the 8 funds are available in an app" is about convenience.

      "Whether the benchmark itself charges a fee" is a fair technical point, since an index has no costs, but it cannot explain a record of 8 out of 8.

      "Whether next year's returns will also be above average" cannot be answered by anyone, and it does not test the claim about the past.
    options:
      - text: "Whether the 8 funds are available in an app"
      - text: "Whether the benchmark itself charges a fee"
      - text: "What happened to the other 12 funds"
        correct: true
      - text: "Whether next year's returns will also be above average"
  - id: "reading-spiva"
    type: "single"
    prompt: "S&P's SPIVA scorecard reports that 90.49% of actively managed US large-cap funds trailed the S&P 500 over the 15 years to June 30, 2026, after fees, counting funds that closed. Which conclusion does this support?"
    explanation: |-
      The figure is a historical count. It says that fewer than one fund in ten was ahead after 15 years, so an investor who picked one in advance, without knowing which would win, faced long odds. It agrees with the cost arithmetic, and it remains evidence about one period and one market.

      "About 90% of fund managers have no skill" does not follow. A fund can be run with skill and still trail after fees.

      "An index fund is certain to beat any active fund next year" is false. In most years a sizable minority of active funds are ahead.

      "Active funds lost money in 90% of cases" confuses trailing a benchmark with losing money. Most of these funds gained; they gained less than the index.
    options:
      - text: "About 90% of fund managers have no skill"
      - text: "An index fund is certain to beat any active fund next year"
      - text: "Active funds lost money in 90% of cases"
      - text: "Picking a winning fund 15 years ahead was unlikely to succeed in this period"
        correct: true
  - id: "fund-structure"
    type: "multiple"
    prompt: "Which statements about US index funds, mutual funds and ETFs are correct? Select all that apply."
    explanation: |-
      Correct:

      - "ETF shares trade during the day at market prices, while mutual fund orders are filled at the price computed after the close": that is the basic structural difference.
      - "Many stock ETFs avoid distributing capital gains by handing over shares in kind": large traders exchange ETF shares for the underlying stocks, so the fund rarely needs to sell at a gain.

      Wrong:

      - "An ETF is by definition an index fund" is false. ETF describes a wrapper. Some ETFs are actively managed, and many index funds are mutual funds.
      - "The expense ratio arrives as a separate bill once a year" is false. It is taken out of the fund's assets a little each day, which is why investors rarely notice it.
      - "Two funds that track the same index must have the same return" is false. Costs, sampling and cash holdings differ. The gap between a fund and its index is called the tracking difference.
    options:
      - text: "Many stock ETFs avoid distributing capital gains by handing over shares in kind"
        correct: true
      - text: "An ETF is by definition an index fund"
      - text: "The expense ratio arrives as a separate bill once a year"
      - text: "Two funds that track the same index must have the same return"
      - text: "ETF shares trade during the day at market prices, while mutual fund orders are filled at the price computed after the close"
        correct: true
---

## Learning objectives

- Derive why the average active dollar trails the average index dollar.
- Separate that identity from claims about market efficiency.
- Read performance studies for luck, survivorship and persistence.
- Compare index funds, mutual funds and ETFs by structure and cost.

## The invariant

**Layer: universal math.** William Sharpe (1991) showed that you can judge active investing as a whole without knowing anything about any manager. Count all the money in a market. Ahead of costs, a typical active dollar must do just as well as a typical index dollar. Once costs are paid, it must do worse.

The proof is addition. The market's return is the weighted average of everybody's return. Passive investors, who hold everything in proportion, get the market's return. The rest of the money must therefore also average the market's return. So active investing is a zero-sum game relative to the market before costs, and a negative-sum game after them. One investor's win is another investor's shortfall. (Real index funds must trade a little when companies enter or leave the index, so the equality is very close rather than perfect.)

**Layer: universal economics.** The *efficient market hypothesis* (Fama, 1970) is a different idea. It says that prices already reflect available information, so beating the market consistently is hard. It is debated, and Sharpe's arithmetic does not need it.

**Layer: empirical evidence.** Studies ask whether some managers win reliably enough to be identified in advance. The record is poor, as the figures below show. Past results do not guarantee future ones, in either direction.

## Worked example

Suppose the whole market is worth $100. Index investors hold $30 of it and active investors $70. The market returns 8.00%.

| Group | Holds | Gain before costs | Costs | Gain after costs | Return |
|---|---|---|---|---|---|
| Index | $30 | $2.40 | $0.015 (0.05%) | $2.385 | 7.95% |
| Active | $70 | $5.60 | $0.70 (1.00%) | $4.90 | 7.00% |
| All | $100 | $8.00 | | | |

The active group's $5.60 is not an estimate. It is the market's $8.00 minus the $2.40 that index investors earned.

Now let some active investors be brilliant. Say $42 of the $70 earns 11%, or $4.62. The other $28 must then earn $5.60 − $4.62 = $0.98, which is 3.5%. The winners exist, the losers paid for them, and the group's average has not moved. The practical question is never "Can the market be beaten?" but "Can I tell in advance who will do it, for less than it costs?"

## Where this shows up today

As of December 2026, the latest SPIVA US Scorecard (Mid-Year 2026, data to June 30, 2026) shows 78.69% of active large-cap funds behind the S&P 500 over 1 year, 90.49% over 15 years and 92.61% over 20 years, net of fees and counting closed funds. In S&P's year-end 2025 persistence report, 4.5% of large-cap funds in the top half in 2021 stayed there in each of the next four years. Pure chance predicts 6.25%.

## Pitfalls checklist

- Choosing a fund by its five-star or five-year record.
- Reading "beat its benchmark" without checking the benchmark, the fees and the closed funds.
- Assuming that every index fund is cheap or broad. Some track narrow themes at high cost.
- Trading an ETF often because it can be traded often.
- Concluding that indexing removes market risk. It removes the risk of picking badly.

## Key takeaways

- Before costs, active investors as a group earn the market return. After costs, they earn less.
- This holds in every market and does not depend on efficiency.
- Good records are partly luck, and closed funds hide the bad ones.
- Rule of thumb: own the broad market at the lowest cost you can find, and ask for evidence before paying more.

## Sources

- Sharpe W. "The Arithmetic of Active Management." *Financial Analysts Journal*, 1991.
- Fama E. "Efficient Capital Markets: A Review of Theory and Empirical Work." *Journal of Finance*, 1970.
- S&P Dow Jones Indices. [SPIVA US Scorecard, Mid-Year 2026](https://www.spglobal.com/spdji/en/documents/spiva/spiva-us-mid-year-2026.pdf) (Report 1a) and [US Persistence Scorecard, Year-End 2025](https://www.spglobal.com/spdji/en/documents/spiva/persistence-scorecard-year-end-2025.pdf).
- Bogle J. *The Little Book of Common Sense Investing*. Wiley, 2017.
- Malkiel B. *A Random Walk Down Wall Street*. W. W. Norton.
