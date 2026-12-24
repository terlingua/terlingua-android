---
title: "Liquidity and Emergency Runway"
questions:
  - id: "net-burn-runway"
    type: "single"
    prompt: "A household has $21,600 in savings and essential expenses of $3,600 a month. If the main earner loses the job, other income of $1,200 a month would continue. How many months of runway does the household have?"
    explanation: |-
      Runway = liquid savings ÷ net burn, where net burn is essential spending minus the income that continues.

      - Net burn: $3,600 − $1,200 = $2,400 a month.
      - Runway: $21,600 ÷ $2,400 = 9 months.

      "6 months" divides by the full $3,600 and ignores the income that continues. It is the right answer to a harsher question, where all income stops.

      "18 months" divides by the $1,200 of income instead of by the gap.

      "4.5 months" adds the income to the spending, $21,600 ÷ $4,800.
    options:
      - text: "6 months"
      - text: "9 months"
        correct: true
      - text: "18 months"
      - text: "4.5 months"
  - id: "early-withdrawal-haircut"
    type: "single"
    prompt: "A US saver aged 40 takes $10,000 out of a Traditional 401(k) to cover an emergency. Assume the whole amount is taxed at 22% federal and 5% state, plus a 10% additional tax for early withdrawal, each applied to the full $10,000. How much is left to spend?"
    explanation: |-
      All three charges apply to the same $10,000, so the rates add up.

      - Total rate: 22% + 5% + 10% = 37%.
      - Taxes: 37% × $10,000 = $3,700.
      - Left to spend: $10,000 − $3,700 = $6,300.

      This is what "illiquid" means in practice: the account shows $10,000, and in an emergency it is worth much less. Some hardships are exempt from the 10% additional tax, but not from ordinary income tax.

      "$9,000" subtracts only the 10% additional tax.

      "$7,300" subtracts only the income taxes.

      "$6,669" applies the charges one after another ($10,000 × 0.78 × 0.95 × 0.90), as if each were computed on what the previous one left.
    options:
      - text: "$9,000"
      - text: "$7,300"
      - text: "$6,300"
        correct: true
      - text: "$6,669"
  - id: "what-makes-an-asset-liquid"
    type: "single"
    prompt: "A homeowner has no savings but has an unused home-equity credit line, and calls it the emergency fund. What is the main weakness of that plan?"
    explanation: |-
      A liquid reserve must be available quickly, at a predictable value, *when it is needed*. A credit line is a lender's promise with conditions. US lenders may freeze or cut a home-equity line if the home's value drops significantly or the borrower's finances deteriorate, and a recession can cause both at the moment the job is lost.

      "Interest on the line is charged even while it is unused" is generally false. Interest accrues on what is borrowed, although some lines have yearly fees.

      "Home-equity lines may be used only for home improvements" confuses a tax rule about deducting interest with a limit on how the money may be spent.

      "Drawing on the line would lower net worth by the amount drawn" is wrong: cash and debt rise together, so net worth does not change on the day of the draw.
    options:
      - text: "Interest on the line is charged even while it is unused"
      - text: "Home-equity lines may be used only for home improvements"
      - text: "Drawing on the line would lower net worth by the amount drawn"
      - text: "The lender can freeze or reduce it in the same downturn that costs the job"
        correct: true
  - id: "money-market-fund-vs-deposit"
    type: "single"
    prompt: "A brokerage advertisement reads: \"Move your savings to our money market fund. Just like a savings account, it is FDIC-insured.\" What is wrong with it?"
    explanation: |-
      A money market *fund* is a mutual fund. It holds short-term debt and issues shares, which are securities. The FDIC insures deposits at insured banks and does not insure mutual funds, even when a bank sells them. The product with the similar name, a money market *deposit account*, is a bank deposit and is insured up to the cap.

      A fund that holds Treasury bills is still a very low-risk place for cash. The error is the claim of deposit insurance, not the choice of product.

      "Money market funds are high-risk funds that should never hold savings" is an exaggeration. These funds are designed for stability, although a loss is possible.

      "The FDIC insures such funds, but only for the first year" invents a rule. There is no such period.

      "Savings accounts are not FDIC-insured either" is false for accounts at FDIC-insured banks.
    options:
      - text: "A fund's shares are securities, not deposits, so the FDIC does not insure them"
        correct: true
      - text: "Money market funds are high-risk funds that should never hold savings"
      - text: "The FDIC insures such funds, but only for the first year"
      - text: "Savings accounts are not FDIC-insured either"
  - id: "what-lengthens-the-runway"
    type: "multiple"
    prompt: "Which facts are reasons to hold a *longer* cash runway than another household with the same monthly expenses? Select all that apply."
    explanation: |-
      The right runway depends on how likely a cash gap is, how long it could last and how large it could be.

      Correct:

      - "The household depends on one income that varies from month to month" makes gaps more likely and leaves no second income to soften them.
      - "The health plan has a high deductible" makes a large bill more likely to land on the household.

      Wrong:

      - "Stocks have returned more than cash in recent years" is a reason to invest money that is not needed soon. It says nothing about how much is needed soon, and stocks can be down in the same recession that causes the layoff.
      - "The household has a large unused credit-card limit" does not add risk that calls for more cash. It is an expensive last resort, not a reason for a bigger reserve.
      - "The employment contract guarantees six months of severance pay" is a reason for a shorter runway, since the first months are already funded.
    options:
      - text: "The health plan has a high deductible"
        correct: true
      - text: "Stocks have returned more than cash in recent years"
      - text: "The household has a large unused credit-card limit"
      - text: "The employment contract guarantees six months of severance pay"
      - text: "The household depends on one income that varies from month to month"
        correct: true
  - id: "deposit-cap-arithmetic"
    type: "single"
    prompt: "Assume the FDIC limit is $250,000 per depositor, per insured bank, per ownership category. One person holds, in her own name only, $190,000 in savings and a $90,000 certificate of deposit at Bank A, and $100,000 in savings at Bank B. How much of her money is uninsured?"
    explanation: |-
      The cap applies to the total of all deposits in the same ownership category at the same bank.

      - Bank A: $190,000 + $90,000 = $280,000. Insured: $250,000. Uninsured: $30,000.
      - Bank B: $100,000, below its own $250,000 cap. Uninsured: $0.
      - Total uninsured: $30,000.

      "$0" gives each *account* its own cap. Two accounts in one name at one bank share one.

      "$130,000" pools both banks, $380,000 − $250,000. The cap applies to each bank separately.

      "$90,000" assumes certificates of deposit are not covered. They are deposits and are covered.
    options:
      - text: "$0"
      - text: "$130,000"
      - text: "$30,000"
        correct: true
      - text: "$90,000"
---

## Learning objectives

- Compute an emergency runway from liquid savings and net burn.
- Judge liquidity by speed, certainty of value and availability in bad times.
- Tell insured deposits, money market funds and Treasury bills apart.
- Size a cash reserve to the risks of a particular household.

## The invariant

**Layer: universal math.** Runway, in months, is a division:

runway = liquid savings ÷ (essential monthly spending − income that would continue)

If the income that continues covers essential spending, the runway has no end. If it does not, every dollar cut from essential spending lengthens the runway twice: it leaves more to save today and slows the burn later.

**Layer: universal economics.** An asset is *liquid* if you can turn it into spendable money quickly, at close to its stated value, at the moment you need it. All three parts matter. A house is valuable but slow to sell. Shares sell in seconds, but at whatever price that day offers. A retirement account may be reachable only after taxes and penalties.

Liquidity has a price. Cash usually earns less than riskier assets over long periods, and that expected difference is what you pay for the ability to act without selling something at a bad time. An emergency fund is insurance that you write yourself, so judge it by the disasters it absorbs and not by its yield.

**Layer: behavioral trade-off.** Three to six months of essential expenses is a convention, not a law. A tenured teacher married to a nurse and a freelance designer with three children should not hold the same number.

## Worked example

A household lists what it owns: $4,000 in checking, $14,000 in savings, $6,000 in Treasury bills, $61,000 in a 401(k) and $90,000 of home equity. Only the first three count as liquid, for a total of $24,000.

It normally spends $5,200 a month, of which $3,000 is essential. A partner's part-time pay of $1,800 would continue after a layoff.

| Assumption | Monthly burn | Runway |
|---|---|---|
| Spending stays as it is and all income stops | $5,200 | 4.6 months |
| Essentials only, all income stops | $3,000 | 8 months |
| Essentials only, the partner's pay continues | $1,200 | 20 months |

The savings are the same in every row. Knowing the essential budget *before* a crisis more than quadruples the time available, which is why the plan matters as much as the balance.

## Where this shows up today

As of December 2026, US deposits are insured up to $250,000 per depositor, per insured bank, per ownership category (FDIC), with the same cap at federally insured credit unions (NCUA). The FDIC does not cover stocks, bonds, mutual funds, crypto assets, annuities or Treasury bills. Treasury bills are instead backed directly by the US government. Money market funds held at a broker count as securities under SIPC rules, which cover missing assets when a broker fails and never a fall in value.

## Pitfalls checklist

- Counting retirement accounts or home equity in the runway.
- Keeping the emergency fund in stocks because "cash is losing to inflation". Its job is to be there on the worst day.
- Confusing a money market *fund* with a money market *deposit account*.
- Holding years of expenses in cash without a reason, and giving up growth for safety you do not need.
- Leaving more than the insured cap in one ownership category at one bank.

## Key takeaways

- Runway = liquid savings ÷ net burn. Write down your essential monthly figure now.
- Liquid means quick, near full value, and available in a bad economy.
- Know what stands behind each dollar: deposit insurance, the Treasury, or only the market.
- Rule of thumb: start with one month, build toward three to six, and go higher for variable income or a single earner.

## Sources

- Federal Deposit Insurance Corporation. [Your Insured Deposits](https://fdic.gov/resources/deposit-insurance/brochures/insured-deposits) and [Deposit Insurance At A Glance](https://fdic.gov/resources/deposit-insurance/brochures/deposits-at-a-glance).
- National Credit Union Administration. Share Insurance Fund overview, MyCreditUnion.gov.
- Securities Investor Protection Corporation. [Investor FAQs](https://www.sipc.org/for-investors/investor-faqs) (money market funds as securities).
- Consumer Financial Protection Bureau. *An essential guide to building an emergency fund*.
- Internal Revenue Service. Topic No. 558, Additional Tax on Early Distributions from Retirement Plans Other Than IRAs.
