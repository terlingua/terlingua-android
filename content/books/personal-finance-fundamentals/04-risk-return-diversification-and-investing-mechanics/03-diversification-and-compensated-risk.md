---
title: "Diversification and Compensated Risk"
questions:
  - id: "two-asset-volatility"
    type: "single"
    prompt: "Two stock funds each have a volatility of 20% a year, and their correlation is 0.25. What is the volatility of a portfolio split equally between them, to one decimal place?"
    explanation: |-
      Portfolio variance = w₁²σ₁² + w₂²σ₂² + 2 × w₁ × w₂ × ρ × σ₁ × σ₂.

      - Own terms: 0.25 × 0.04 + 0.25 × 0.04 = 0.0200.
      - Cross term: 2 × 0.5 × 0.5 × 0.25 × 0.04 = 0.0050.
      - Variance: 0.0250. Volatility: √0.0250 = 15.8%.

      The expected return of the mix is still the average of the two. Risk fell and expected return did not, which is why diversification is called the only free lunch in finance.

      "20.0%" would need a correlation of 1.

      "14.1%" would need a correlation of 0, leaving out the cross term.

      "5.0%" multiplies the volatility by the correlation.
    options:
      - text: "20.0%"
      - text: "14.1%"
      - text: "15.8%"
        correct: true
      - text: "5.0%"
  - id: "independent-assets"
    type: "single"
    prompt: "Suppose 25 investments each have a volatility of 30% and are completely independent of one another. What is the volatility of an equal split among all 25?"
    explanation: |-
      For independent assets with equal volatility σ, the portfolio's volatility is σ ÷ √N.

      30% ÷ √25 = 30% ÷ 5 = 6%.

      Real stocks are positively correlated, so this is a best case that actual stock portfolios do not reach.

      "30%" would be right if all 25 moved in lockstep.

      "1.2%" divides by N instead of by the square root of N.

      "0%" would need infinitely many independent assets.
    options:
      - text: "30%"
      - text: "1.2%"
      - text: "0%"
      - text: "6%"
        correct: true
  - id: "correlation-floor"
    type: "single"
    prompt: "Stocks have a volatility of 30% each and an average correlation of 0.2 with one another. As an equal-weight portfolio adds more and more of them, its volatility approaches σ × √ρ. What level is that?"
    explanation: |-
      30% × √0.2 = 30% × 0.4472 = 13.4%.

      The part of risk that is specific to each company averages out. The part that all of them share remains, however many stocks are added. That shared part is *systematic* risk. With 30 such stocks the volatility is already 14.3%, close to the floor.

      "About 0%" is the result for independent assets. A positive average correlation rules it out.

      "About 6%" multiplies 30% by 0.2 without the square root.

      "About 30%" would mean that diversification does nothing, which needs a correlation of 1.
    options:
      - text: "About 13%"
        correct: true
      - text: "About 0%"
      - text: "About 6%"
      - text: "About 30%"
  - id: "five-tech-funds"
    type: "single"
    prompt: "An investor says: \"I am well diversified. I own five different technology funds from five different companies.\" What is the problem?"
    explanation: |-
      Diversification depends on how differently the holdings behave and not on how many there are. Five funds from one sector probably own many of the same large companies, and they respond to the same news. Their correlation is close to 1, so splitting money among them hardly lowers risk.

      "Five funds is too few; twenty technology funds would fix it" repeats the mistake with more statements to read. A single broad index fund can hold thousands of companies in every sector.

      "Funds from different companies cannot hold the same stocks" is false. Nothing prevents it, and the largest companies appear in most of them.

      "Nothing, because the number of funds is what matters" is the misconception itself.
    options:
      - text: "Five funds is too few; twenty technology funds would fix it"
      - text: "The funds hold similar companies and will tend to fall together"
        correct: true
      - text: "Funds from different companies cannot hold the same stocks"
      - text: "Nothing, because the number of funds is what matters"
  - id: "employer-stock"
    type: "single"
    prompt: "An engineer has $220,000 in investments, of which $180,000 is stock of her own employer. She argues that the company is excellent. What is the strongest reason to diversify anyway?"
    explanation: |-
      Two separate risks are stacked. First, 82% of the portfolio depends on one company, and the risk specific to a single company is not one that investors are paid to bear on average, since anybody can remove it cheaply. Second, her salary depends on the same company. An event that sinks the stock is also the kind of event that causes layoffs, so she could lose income and savings together.

      The quality of the company is not the issue. Excellent companies have surprises too, and the current price already reflects what the market knows about them.

      "Good companies always have lower returns than bad ones" is false as a general statement, and not the reason.

      "Employer stock is taxed at a higher rate than other stock" is false. Once the shares are owned, gains are taxed like those of other shares.

      "Concentrated positions cannot produce high returns" is false. They can, and they can also produce ruin. That spread is the problem.
    options:
      - text: "Good companies always have lower returns than bad ones"
      - text: "Employer stock is taxed at a higher rate than other stock"
      - text: "Her job and most of her savings can fail in the same event"
        correct: true
      - text: "Concentrated positions cannot produce high returns"
  - id: "what-diversification-does"
    type: "multiple"
    prompt: "What does holding a broad mix of stocks do? Select all that apply."
    explanation: |-
      Correct:

      - "It removes most of the risk that is specific to single companies": bad news at one firm barely moves the whole.
      - "It leaves the risk of market-wide declines in place": in a recession most stocks fall, and a broad stock portfolio falls with them.

      Wrong:

      - "It raises the expected return of each stock held" is false. The expected return of the mix is the weighted average of its parts. What improves is the return *per unit of risk*.
      - "It guarantees a gain over any ten-year period" is false. Broad stock markets have had decades with negative real returns.
      - "It works best when the holdings move closely together" is reversed. It works because they do not.
    options:
      - text: "It raises the expected return of each stock held"
      - text: "It guarantees a gain over any ten-year period"
      - text: "It works best when the holdings move closely together"
      - text: "It removes most of the risk that is specific to single companies"
        correct: true
      - text: "It leaves the risk of market-wide declines in place"
        correct: true
---

## Learning objectives

- Compute the volatility of a two-asset portfolio.
- Explain why adding stocks lowers risk only down to a floor.
- Tell compensated risk from uncompensated risk.
- Recognize portfolios that look diversified and are not.

## The invariant

**Layer: universal math.** Harry Markowitz (1952) showed that a portfolio's risk is not the average of its parts. For two assets with weights w, volatilities σ and correlation ρ:

variance = w₁²σ₁² + w₂²σ₂² + 2 w₁ w₂ ρ σ₁ σ₂

The expected return is the weighted average whatever ρ is. The volatility is *below* the weighted average whenever ρ is below 1. With many equal holdings of volatility σ and average correlation ρ, the variance is

σ² × (1/N + (1 − 1/N) × ρ)

As N grows, the first part vanishes and the second stays. This splits risk in two:

- **Unsystematic risk** belongs to one company or sector: a failed product, a lawsuit, a fraud. It averages out.
- **Systematic risk** is shared: recessions, interest rates, wars. It does not.

**Layer: universal economics.** In competitive markets only systematic risk should earn a premium. If a risk can be removed at almost no cost, nobody needs to pay you to carry it. Holding one stock instead of the whole market therefore adds risk without adding *expected* return. This is what "uncompensated" means. It does not mean that single stocks never do well.

**Layer: empirical evidence.** Correlations are estimates, they change, and they tend to rise in a crisis, when diversification is needed most. It still helps, less than the calm years suggest.

## Worked example

Stocks with a volatility of 30% each, held in equal amounts:

| Number of stocks | Correlation 0 | Average correlation 0.2 |
|---|---|---|
| 1 | 30.0% | 30.0% |
| 2 | 21.2% | 23.2% |
| 10 | 9.5% | 15.9% |
| 30 | 5.5% | 14.3% |
| 100 | 3.0% | 13.7% |
| 1,000 | 0.9% | 13.4% |

Two lessons follow. The first few additions do most of the work: ten stocks remove nearly half of the volatility. And in the realistic column the thousandth stock changes almost nothing, because what is left is the market itself.

Volatility is not the whole story, though. A portfolio of 30 stocks has low company risk on average and may still miss the few companies that produce most of a market's long-run gains. Owning the whole market costs about the same as owning 30 stocks and removes that worry.

## Where this shows up today

As of December 2026, broad US index funds weight companies by market value, so the largest technology firms make up a large share of them. That is diversification across companies, with noticeable weight in one theme. International funds and bonds diversify further. Look at a fund's top ten holdings and their combined weight before deciding that two funds are different.

## Pitfalls checklist

- Counting funds instead of comparing what they hold.
- Keeping most savings in employer stock out of loyalty or familiarity.
- Expecting diversification to prevent losses in a market-wide fall.
- Dropping the part of the portfolio that lagged. In a diversified portfolio something always lags.
- Assuming that past correlations will hold in a crisis.

## Key takeaways

- Risk falls when holdings differ. Correlation matters, and the number of names does not.
- Company risk can be diversified away, so it earns no expected premium. Market risk cannot.
- Diversification lowers risk without lowering expected return, down to a floor.
- Rule of thumb: keep any single stock, including your employer's, to a small share of your savings.

## Sources

- Markowitz H. "Portfolio Selection." *Journal of Finance*, 1952.
- Sharpe W. "Capital Asset Prices: A Theory of Market Equilibrium under Conditions of Risk." *Journal of Finance*, 1964.
- Bessembinder H. "Do Stocks Outperform Treasury Bills?" *Journal of Financial Economics*, 2018 (concentration of long-run gains in few stocks).
- US Securities and Exchange Commission, Investor.gov. *Beginners' Guide to Asset Allocation, Diversification, and Rebalancing*.
