---
title: "HSA and 529 Accounts"
questions:
  - id: "pre-tax-dollar-for-medical"
    type: "single"
    prompt: "A US employee faces a 22% federal income tax rate and 7.65% payroll tax on the next dollar of pay, and no state tax. A medical bill is $1,000. How much pay does it take to cover the bill from ordinary take-home pay, compared with an HSA funded through payroll?"
    explanation: |-
      HSA contributions made through an employer's payroll plan avoid both income tax and payroll tax, and withdrawals for qualified medical costs are not taxed.

      - HSA: $1,000 of pay covers $1,000 of bill.
      - Taxed pay: each dollar leaves 1 − 0.22 − 0.0765 = 0.7035. $1,000 ÷ 0.7035 = $1,421.

      "$1,297 against $1,000" adds 29.65% to the bill. The tax is taken from the larger, pre-tax amount, so you must divide.

      "$1,282 against $1,000" leaves out payroll tax.

      "$1,000 either way, because medical bills are deductible" is false for most people. An itemized deduction applies only to costs above a share of income.
    options:
      - text: "$1,297 against $1,000"
      - text: "$1,282 against $1,000"
      - text: "$1,000 either way, because medical bills are deductible"
      - text: "$1,421 against $1,000"
        correct: true
  - id: "nonqualified-529"
    type: "single"
    prompt: "A 529 account is worth $40,000, of which $25,000 is contributions and $15,000 is earnings. The owner withdraws $10,000 for something that is not a qualified expense. Earnings are taxed at 22% plus a 10% additional tax. What does the withdrawal cost in federal tax?"
    explanation: |-
      Each withdrawal contains contributions and earnings in the same proportion as the account.

      - Earnings share: $15,000 ÷ $40,000 = 37.5%.
      - Earnings in the withdrawal: 37.5% × $10,000 = $3,750.
      - Tax: (22% + 10%) × $3,750 = $1,200.

      The $6,250 of contributions comes out tax-free, because it was never deducted on the federal return. A state that gave a deduction may take it back.

      "$3,200" applies 32% to the whole withdrawal.

      "$375" charges only the 10% additional tax on the earnings.

      "$0" assumes that contributions come out first. That is the Roth IRA rule, not the 529 rule.
    options:
      - text: "$1,200"
        correct: true
      - text: "$3,200"
      - text: "$375"
      - text: "$0"
  - id: "hsa-is-not-fsa"
    type: "single"
    prompt: "In December a colleague says: \"Spend your HSA before New Year or you lose it.\" What has gone wrong?"
    explanation: |-
      The colleague has mixed up two accounts with similar names. A health *flexible spending arrangement* (FSA) belongs to an employer's plan, and most of what is unused at year end is lost, apart from a limited carryover or a grace period if the plan offers one. A health *savings account* (HSA) belongs to you. Its balance rolls over every year, can be invested, and stays yours when you change jobs.

      "HSAs expire after five years, not one" invents an expiry date.

      "The deadline is real, but it is April 15" confuses spending with contributing. April 15 is the last day to *contribute* for the previous year.

      "HSA money must be spent only by those over 65" is false. Qualified medical withdrawals are tax-free at any age.
    options:
      - text: "HSAs expire after five years, not one"
      - text: "It is the FSA that has a use-it-or-lose-it rule; HSA balances roll over"
        correct: true
      - text: "The deadline is real, but it is April 15"
      - text: "HSA money must be spent only by those over 65"
  - id: "three-tax-advantages"
    type: "single"
    prompt: "Which US account can avoid federal income tax at all three points: on money going in, on growth, and on money coming out for its intended purpose?"
    explanation: |-
      An HSA contribution is deductible (or excluded from pay), growth is not taxed, and withdrawals for qualified medical expenses are not taxed. The other accounts miss at least one of the three.

      "A Traditional IRA" may be deductible going in, but withdrawals are taxed.

      "A Roth IRA" is funded with taxed money and is tax-free afterwards.

      "A 529 plan" works like a Roth for education. There is no federal deduction for contributions, although some states give one.

      The advantage has a condition: the money must go to medical costs. Before age 65, other withdrawals are taxed and carry a 20% additional tax.
    options:
      - text: "A Traditional IRA"
      - text: "A Roth IRA"
      - text: "A health savings account"
        correct: true
      - text: "A 529 plan"
  - id: "hsa-rules"
    type: "multiple"
    prompt: "Which statements about HSAs are correct? Select all that apply."
    explanation: |-
      Correct:

      - "Contributing requires coverage by an eligible high-deductible health plan": eligibility is generally checked month by month.
      - "After 65, withdrawals for non-medical spending are taxed as income without an extra penalty": from that age the account can also serve as something like a Traditional IRA.

      Wrong:

      - "The employer takes back the balance when you change jobs" is false. The account belongs to you, employer contributions included.
      - "The money may only sit in cash" is false. Many custodians allow investing above a small cash balance.
      - "Once you leave the high-deductible plan, you can no longer spend the balance" is false. You cannot add money, but you can still spend it tax-free on qualified costs.
    options:
      - text: "The employer takes back the balance when you change jobs"
      - text: "The money may only sit in cash"
      - text: "Contributing requires coverage by an eligible high-deductible health plan"
        correct: true
      - text: "After 65, withdrawals for non-medical spending are taxed as income without an extra penalty"
        correct: true
      - text: "Once you leave the high-deductible plan, you can no longer spend the balance"
  - id: "five-two-nine-to-roth-years"
    type: "single"
    prompt: "Assume these US rules: unused 529 money may be rolled into the beneficiary's Roth IRA, up to $35,000 in a lifetime, and each year's rollover counts toward the yearly IRA limit, here $7,500. All other conditions are met and the beneficiary makes no other IRA contributions. What is the least number of calendar years needed to move the full $35,000?"
    explanation: |-
      $35,000 ÷ $7,500 = 4.67, so four full years move $30,000 and a fifth moves the remaining $5,000. That makes 5 years.

      The other conditions are guardrails too: the 529 account must have been open for at least 15 years, contributions from the last five years do not qualify, and the beneficiary needs earned income of at least the amount rolled over.

      "1 year" ignores the yearly limit.

      "4 years" rounds down and leaves $5,000 behind.

      "15 years" is the minimum age of the 529 account and not the time the transfer takes.
    options:
      - text: "5 years"
        correct: true
      - text: "1 year"
      - text: "4 years"
      - text: "15 years"
---

## Learning objectives

- Trace an HSA dollar through its three tax advantages.
- Compute the tax on a non-qualified 529 withdrawal.
- Tell an HSA from an FSA.
- Know the guardrails on moving 529 money to a Roth IRA.

## The invariant

**Layer: universal math.** A tax can be charged when money goes in, while it grows, or when it comes out. Avoiding it at one point is a benefit, and avoiding it at all three is worth the most. If t is the rate on contributions, the untaxed route turns 1 of pay into G, while an ordinary account turns it into (1 − t) × G, less any tax on the growth.

**Layer: jurisdiction-specific rule.** Two US accounts apply this idea to a purpose.

| | HSA | 529 plan |
|---|---|---|
| Purpose | Medical costs | Education costs |
| Going in | Deductible or excluded from pay | After federal tax; some states deduct |
| Growth | Not taxed | Not taxed |
| Coming out for the purpose | Not taxed | Not taxed |
| Coming out otherwise | Income tax, plus 20% before 65 | Income tax plus 10%, on the earnings part |
| Who qualifies | People in an eligible high-deductible plan | Anyone may open one for a beneficiary |

A health plan should be chosen as a health plan first. A high deductible is a poor deal for someone who cannot pay it, whatever the account that comes with it. A few states also tax HSA contributions and growth.

**Layer: behavioral trade-off.** An HSA can be spent now or invested and spent decades later. Current rules set no deadline for reimbursing yourself for a medical bill that you paid after opening the account, so some people pay today's bills from other money, keep the receipts and let the HSA grow. This makes sense only after an emergency fund and any employer match are in place.

## Worked example

An employee has $4,000 of pay to set aside for medical costs 20 years from now. Investments earn 6% a year. The tax rates are 22% income tax and 7.65% payroll tax on pay, and 15% on gains in an ordinary account.

| Step | HSA through payroll | Ordinary taxable account |
|---|---|---|
| Pay set aside | $4,000 | $4,000 |
| After tax going in | $4,000 | $2,814 |
| After 20 years | $12,829 | $9,025 |
| After tax coming out, for medical costs | $12,829 | $8,093 |

The HSA leaves about $4,700 more, or 59%. If the money ends up being used for something else after 65, income tax at 22% leaves $10,006, which is still ahead.

The table charges the ordinary account no tax along the way. Dividends would normally be taxed each year, so the real gap is somewhat larger.

## Where this shows up today

As of December 2026, the HSA contribution limit is $4,400 for self-only and $8,750 for family coverage in 2026, rising to $4,500 and $9,000 in 2027, plus $1,000 from age 55. The 529-to-Roth route allows up to $35,000 per beneficiary over a lifetime, from accounts at least 15 years old. Some states tax that transfer or take back earlier deductions, so check the state rules.

## Pitfalls checklist

- Emptying an HSA in December because of a rule that applies to FSAs.
- Choosing a high-deductible plan for the tax account without savings to cover the deductible.
- Leaving a long-term HSA balance in cash by default.
- Overfunding a 529 while retirement saving falls behind. Students can borrow; retirees mostly cannot.
- Treating a non-qualified 529 withdrawal as a disaster. The extra 10% applies to the earnings part only.

## Key takeaways

- An HSA can avoid tax going in, growing and coming out, if the money goes to medical costs.
- A 529 behaves like a Roth for education and has flexible exits.
- HSA balances are yours for good. FSA balances mostly are not.
- Rule of thumb: match first, then an HSA if you have a suitable plan, then other retirement accounts, then a 529.

## Sources

- Internal Revenue Service. [Rev. Proc. 2026-24](https://www.irs.gov/pub/irs-drop/rp-26-24.pdf) (2027 HSA limits) and Publication 969, *Health Savings Accounts and Other Tax-Favored Health Plans*.
- Internal Revenue Service. Publication 970, *Tax Benefits for Education* (529 plans).
- SECURE 2.0 Act of 2022, section 126 (529-to-Roth rollovers).
