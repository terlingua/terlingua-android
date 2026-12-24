---
title: "Taxable Accounts and Asset Location"
questions:
  - id: "holding-period"
    type: "single"
    prompt: "An investor has a $10,000 gain on shares held for 11 months. Short-term gains are taxed at her ordinary rate of 24%, long-term gains (held more than one year) at 15%. If the price stays the same, how much tax does waiting until month 13 save?"
    explanation: |-
      - Sell now: 24% × $10,000 = $2,400.
      - Sell after more than a year: 15% × $10,000 = $1,500.
      - Saving: $900.

      The saving has a price: two more months of market risk. If the shares are a large part of her savings, selling now may still be sensible. A fall of a few percent can cost more than $900.

      "$1,500" is the tax due after waiting, not the saving.

      "$2,400" is the tax due now.

      "$3,900" adds the two taxes. Only one of them is ever paid.
    options:
      - text: "$900"
        correct: true
      - text: "$1,500"
      - text: "$2,400"
      - text: "$3,900"
  - id: "value-of-deferral"
    type: "single"
    prompt: "$10,000 grows at 7% a year for 20 years. Account A pays 15% tax on each year's growth. Account B pays nothing until the end and then 15% on the whole gain. How much more does Account B leave, to the nearest dollar?"
    explanation: |-
      - A: grows at 7% × 0.85 = 5.95% a year, to $31,770.
      - B: grows to $38,697. Tax: 15% × $28,697 = $4,305. Left: $34,392.
      - Difference: $2,622.

      The rate is the same in both cases. Paying later leaves the tax money invested, so it earns a return in the meantime. That is the value of *deferral*, and it is why funds that seldom distribute gains suit a taxable account.

      "$6,927" compares A with B's balance before the final tax.

      "$0, because both pay 15%" looks at rates and ignores timing.

      "$4,305" is the tax that B pays at the end.
    options:
      - text: "$6,927"
      - text: "$2,622"
        correct: true
      - text: "$0, because both pay 15%"
      - text: "$4,305"
  - id: "harvest-net-benefit"
    type: "single"
    prompt: "An investor sells a fund at a $3,000 loss and at once buys a different, not substantially identical fund. The loss is deducted from income taxed at 24%. Years later the replacement is sold, and because its basis is $3,000 lower, an extra $3,000 of long-term gain is taxed at 15%. Ignoring the time value of money, what is the net tax benefit?"
    explanation: |-
      - Now: 24% × $3,000 = $720 less tax.
      - Later: 15% × $3,000 = $450 more tax.
      - Net: $270, plus whatever the $720 earns in the meantime.

      Tax-loss harvesting mostly *postpones* tax. The lasting gain comes from the difference in rates. If both rates were 15%, only the time value would remain.

      "$720" counts the first step and forgets that the lower basis brings part of it back.

      "$1,170" adds both amounts, although the second is a cost.

      "$3,000" confuses the loss with the tax on it.
    options:
      - text: "$720"
      - text: "$1,170"
      - text: "$270"
        correct: true
      - text: "$3,000"
  - id: "municipal-bonds-in-a-roth"
    type: "single"
    prompt: "A salesperson recommends: \"Put tax-free municipal bonds in your Roth IRA. Tax-free bonds in a tax-free account: twice the benefit!\" What is wrong?"
    explanation: |-
      Interest on most municipal bonds is exempt from US federal income tax. Because of that, they pay lower yields than comparable taxable bonds. The buyer gives up yield in exchange for the exemption. Inside a Roth IRA no interest is taxed anyway, so the exemption is worth nothing there and the lower yield remains. A benefit cannot be used twice.

      "Municipal bonds are illegal in an IRA" is false. They are allowed, just a poor fit.

      "Municipal bonds never default" is false, and it would be an argument in favor.

      "The interest becomes taxable when it is withdrawn from the Roth" is false for qualified withdrawals. It *would* be true of a Traditional IRA, where the idea is worse still, because it turns tax-free interest into taxable income.
    options:
      - text: "Municipal bonds are illegal in an IRA"
      - text: "Municipal bonds never default"
      - text: "The interest becomes taxable when it is withdrawn from the Roth"
      - text: "They accept a lower yield for an exemption that the Roth already provides"
        correct: true
  - id: "wash-sale"
    type: "multiple"
    prompt: "An investor sells an index fund at a loss in a taxable account. Which of these actions bring the US wash-sale rule into play? Select all that apply."
    explanation: |-
      The rule disallows the loss for now if you buy the same or a substantially identical security within 30 days *before or after* the sale.

      Correct:

      - "Buying the same fund again 20 days after the sale" is inside the window.
      - "Buying the same fund in her IRA 10 days after the sale" counts too. In this case the loss is worse than postponed, because the IRA's basis is not raised.

      Wrong:

      - "Buying the same fund again 45 days after the sale" is outside the window.
      - "Buying a fund of short-term Treasury bills the next day" is a very different investment.
      - "Selling another fund at a gain on the same day" involves no replacement. The loss can offset that gain.
    options:
      - text: "Buying the same fund again 45 days after the sale"
      - text: "Buying a fund of short-term Treasury bills the next day"
      - text: "Selling another fund at a gain on the same day"
      - text: "Buying the same fund again 20 days after the sale"
        correct: true
      - text: "Buying the same fund in her IRA 10 days after the sale"
        correct: true
  - id: "step-up"
    type: "single"
    prompt: "A parent bought shares for $20,000. They are worth $120,000 when the parent dies, and the heir sells them a few months later for $125,000 in a taxable account. Under the US step-up rule, on what gain is the heir taxed?"
    explanation: |-
      The basis of inherited property is generally its fair market value at the date of death.

      - New basis: $120,000.
      - Taxable gain: $125,000 − $120,000 = $5,000.

      The $100,000 of growth during the parent's life is never subject to income tax. Had the parent *given* the shares away while alive, the original basis would have come with them.

      "$105,000" uses the parent's basis, the rule for gifts.

      "$125,000" taxes the full proceeds, as if the basis were zero.

      "$100,000" is exactly the part that the step-up removes.
    options:
      - text: "$105,000"
      - text: "$5,000"
        correct: true
      - text: "$125,000"
      - text: "$100,000"
---

## Learning objectives

- Distinguish ordinary income, qualified dividends and long-term gains.
- Put a value on deferring tax.
- Harvest a loss without triggering the wash-sale rule, and know what it is worth.
- Decide which assets belong in which account.

## The invariant

**Layer: universal math.** Tax paid later is cheaper than the same tax paid now, because the money stays invested. A growing asset taxed only at sale therefore beats one taxed every year at the same rate, and the advantage grows with time and return.

**Layer: jurisdiction-specific rule.** In a US taxable brokerage account:

- Bond interest, non-qualified dividends and gains on assets held one year or less are taxed as *ordinary income*.
- Gains on assets held longer than a year, and *qualified dividends*, are taxed at lower rates: 0%, 15% or 20% depending on income, with a 3.8% surtax at high incomes.
- Gain = proceeds − *basis*, which is usually what you paid. Assets inherited at death generally get a new basis equal to their value then.
- A realized loss offsets gains, then up to $3,000 of other income a year, and the rest carries forward. The *wash-sale rule* postpones the loss if you replace the asset within 30 days on either side of the sale.

*Asset location* combines the two layers. Hold the same overall mix, and place each asset where its kind of return is taxed least. Taxable bonds and funds with heavy turnover produce ordinary income, so they fit in tax-advantaged accounts. Broad stock index funds produce little taxable income, so they fit in taxable ones.

**Layer: behavioral trade-off.** Location is a refinement. The mix of assets, the savings rate and the costs matter more. An arrangement too complicated to maintain is not worth its savings.

## Worked example

An investor wants $50,000 in bonds and $50,000 in a stock index fund. She has room for one of them in an IRA and must hold the other in a taxable account. Bonds yield 5%, taxed at 24%. The stock fund pays 1.5% in qualified dividends, taxed at 15%.

| Placement | Yearly income in the taxable account | Tax each year |
|---|---|---|
| Bonds taxable, stocks in the IRA | $2,500 | $600.00 |
| Stocks taxable, bonds in the IRA | $750 | $112.50 |

The mix is the same in both rows, and so is the risk before tax. Moving the bonds into the IRA saves $487.50 a year, about 0.5% of the $100,000. It is a gain that needs no forecast.

One refinement: if the IRA is a Traditional one, part of it belongs to the tax authority, so $50,000 there is worth less than $50,000 in the taxable account. A careful comparison uses after-tax values.

## Where this shows up today

As of December 2026, many brokers and automated advisers offer automatic tax-loss harvesting. It works best for people with high rates, new deposits and gains to offset. It works poorly for those in the 0% gains bracket, who may do better realizing *gains*. An automated service sees only the accounts it manages, so a purchase in your IRA elsewhere can still create a wash sale.

## Pitfalls checklist

- Letting tax decide what to own. A bad investment with a tax benefit is a bad investment.
- Refusing to sell a concentrated position for years because of the tax.
- Reinvesting dividends automatically in a fund you are about to sell at a loss.
- Buying a mutual fund in a taxable account just before its yearly distribution.
- Counting the harvested loss as savings without counting the lower basis.

## Key takeaways

- Defer gains, realize losses, and hold for more than a year when the wait costs little risk.
- Harvesting mostly postpones tax. The lasting gain is the difference in rates.
- Put assets that produce ordinary income in tax-advantaged accounts, and broad stock funds in taxable ones.
- Rule of thumb: choose the mix first, the account second.

## Sources

- Internal Revenue Service. Publication 550, *Investment Income and Expenses* (wash sales, qualified dividends), and Publication 551, *Basis of Assets*.
- Internal Revenue Service. Topic No. 409, Capital Gains and Losses.
- Reichenstein W, Horan S, Jennings W. "Two Key Concepts for Wealth Management and Beyond." *Financial Analysts Journal*, 2012 (after-tax asset allocation).
- For reporting on Form 8949 and Schedule D, see the companion book `taxes-for-dummies-2026` in this library.
