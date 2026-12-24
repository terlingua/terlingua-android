---
title: "Employer Match, Vesting and Limits"
questions:
  - id: "match-dollars"
    type: "single"
    prompt: "An employer matches 50% of employee contributions, up to 6% of pay. An employee earns $90,000 and contributes 4% of pay. How much match does she leave unclaimed each year?"
    explanation: |-
      - Full match: 50% × 6% × $90,000 = 50% × $5,400 = $2,700.
      - Match at 4%: 50% × 4% × $90,000 = 50% × $3,600 = $1,800.
      - Unclaimed: $2,700 − $1,800 = $900.

      To claim it she needs to contribute $1,800 more, and half of that is added on top.

      "$1,800" is the match she does receive, and also the extra contribution she would need.

      "$2,700" is the full match, as if she received none of it now.

      "$450" applies the 50% twice.
    options:
      - text: "$1,800"
      - text: "$2,700"
      - text: "$900"
        correct: true
      - text: "$450"
  - id: "first-year-return-on-match"
    type: "single"
    prompt: "A worker contributes $3,600 and the employer matches it dollar for dollar, fully vested. The investments then fall by 20%. How does the balance compare with what the worker put in?"
    explanation: |-
      - After the match: $3,600 + $3,600 = $7,200.
      - After the fall: $7,200 × 0.80 = $5,760.
      - Compared with $3,600: $5,760 ÷ $3,600 − 1 = 60% more.

      A dollar-for-dollar match is an immediate 100% gain. The market would have to fall by half before the worker was back to the amount contributed. No ordinary investment offers that trade.

      "It is 20% lower" forgets the match.

      "It is 80% higher" subtracts 20 points from 100% instead of applying the fall to the whole balance.

      "It is 100% higher" ignores the fall.
    options:
      - text: "It is 20% lower"
      - text: "It is 80% higher"
      - text: "It is 100% higher"
      - text: "It is 60% higher"
        correct: true
  - id: "vesting"
    type: "single"
    prompt: "A plan vests employer contributions at 0% for less than two years of service, then 20% after two years, 40% after three, 60% after four, 80% after five and 100% after six. An employee leaves after three years. The account holds $15,000 of her own contributions and $9,000 of employer contributions. Ignoring investment gains, how much does she keep?"
    explanation: |-
      - Her own contributions are always hers: $15,000.
      - Vested employer money: 40% × $9,000 = $3,600.
      - Total: $18,600. She forfeits $5,400.

      "$24,000" assumes that everything in the account is vested.

      "$15,000" assumes that nothing from the employer is.

      "$9,600" applies 40% to the whole account. Vesting applies only to the employer's part.
    options:
      - text: "$18,600"
        correct: true
      - text: "$24,000"
      - text: "$15,000"
      - text: "$9,600"
  - id: "front-loading-without-true-up"
    type: "single"
    prompt: "An employee is paid $7,500 on each of 24 paydays. Her employer matches 100% of contributions, up to 4% of pay, *computed separately for each paycheck*, with no correction at year end. A friend advises: \"Contribute half of every paycheck, so you reach your yearly cap early. Your money is in the market longer, so it is always better.\" She would reach the cap with her 7th paycheck. What does the advice cost?"
    explanation: |-
      After the 7th paycheck she contributes nothing, so nothing is matched.

      - Match per paycheck: 4% × $7,500 = $300.
      - Spread over the year: 24 × $300 = $7,200.
      - Front-loaded: 7 × $300 = $2,100.
      - Lost: $7,200 − $2,100 = $5,100.

      A few extra months in the market would not be expected to make up for that. Some plans add a *true-up* at year end that pays the missing match. The plan's summary description says whether yours does.

      "Nothing, because the match is always computed on yearly pay" is true for some plans and false for the one described.

      "$2,100 of match" is the amount she still receives.

      "$300, one paycheck's match" counts a single missed match instead of 17.
    options:
      - text: "Nothing, because the match is always computed on yearly pay"
      - text: "$5,100 of match"
        correct: true
      - text: "$2,100 of match"
      - text: "$300, one paycheck's match"
  - id: "match-true-statements"
    type: "multiple"
    prompt: "Which statements about US workplace retirement plans are correct? Select all that apply."
    explanation: |-
      Correct:

      - "Your own salary deferrals are always 100% vested": federal law requires it. Only employer contributions can be subject to a schedule.
      - "The employer match does not use up your own yearly deferral limit": the limit on employee deferrals counts only your money. A separate, higher limit applies to the total from all sources.

      Wrong:

      - "Contributing beyond the matched percentage raises the match" is false. The match stops at the plan's cap. Further contributions may still be a good idea for other reasons.
      - "Roth 401(k) contributions are not eligible for a match" is false. Employers generally match them on the same terms.
      - "Matching money in a pre-tax account is never taxed" is false. It is taxed as income when withdrawn.
    options:
      - text: "Contributing beyond the matched percentage raises the match"
      - text: "Your own salary deferrals are always 100% vested"
        correct: true
      - text: "The employer match does not use up your own yearly deferral limit"
        correct: true
      - text: "Roth 401(k) contributions are not eligible for a match"
      - text: "Matching money in a pre-tax account is never taxed"
  - id: "two-employers-one-limit"
    type: "single"
    prompt: "Assume the 2026 employee deferral limit of $24,500 for someone under 50. A worker put $15,000 into a 401(k) at one job, then changed jobs in August. What is the most she may still defer into the new employer's 401(k) in 2026?"
    explanation: |-
      The deferral limit belongs to the *person* and covers all 401(k) and 403(b) plans together.

      $24,500 − $15,000 = $9,500.

      The new plan does not know about the old one. Tracking the total is the worker's job, and an excess has to be withdrawn by the tax deadline to avoid being taxed twice.

      "$24,500" assumes a fresh limit for each employer. That is true of the separate limit on *total* contributions, not of employee deferrals.

      "$15,000" repeats the amount already used.

      "$0, because only one 401(k) is allowed per year" invents a rule.
    options:
      - text: "$24,500"
      - text: "$15,000"
      - text: "$0, because only one 401(k) is allowed per year"
      - text: "$9,500"
        correct: true
---

## Learning objectives

- Compute an employer match and what is left unclaimed.
- Read a vesting schedule before a job change.
- See how the timing of contributions can forfeit a match.
- Know which limits apply to you and which to the plan.

## The invariant

**Layer: universal math.** A match of m per dollar is an immediate return of m on the dollars it applies to, before any investment result. A 50% match up to 6% of pay turns each of those dollars into 1.50. Contributions above the matched percentage earn no extra match, so the first dollars and the later dollars are two different decisions.

**Layer: jurisdiction-specific rule.** In US plans such as 401(k)s:

- Your own deferrals are always yours. Employer money may *vest* over time, either all at once (cliff) or in steps (graded). Leaving early forfeits the unvested part.
- The employee deferral limit is per person and per year, across employers.
- The match formula, the timing of the match and any year-end true-up are set by the plan document. Two employers with "a 4% match" can pay very different amounts.

**Layer: behavioral trade-off.** Defaults decide a great deal. When enrollment is automatic, most people stay in, and many stay at the starting rate for years, even if it is below the rate that earns the full match. Check that one number today.

## Worked example

Pay is $90,000. The plan matches 50% of contributions up to 6% of pay.

| You contribute | Your money | Match | Total | Match ÷ your money |
|---|---|---|---|---|
| 0% | $0 | $0 | $0 | none |
| 3% | $2,700 | $1,350 | $4,050 | 50% |
| 6% | $5,400 | $2,700 | $8,100 | 50% |
| 10% | $9,000 | $2,700 | $11,700 | 30% |

From 3% to 6%, each extra dollar brings 50 cents. From 6% to 10%, it brings nothing beyond the ordinary tax advantage. That is why "contribute up to the match" comes near the top of most priority lists, and "contribute more" competes with other goals.

If the match vests over several years, discount it by the chance that you will leave. A match that is 40% vested when you go was worth 40% of its face value. It still beats no match at all.

## Where this shows up today

As of December 2026, IRS limits for employee deferrals and IRAs are:

| Limit | 2026 | 2027 |
|---|---|---|
| 401(k), 403(b), most 457 plans | $24,500 | $25,500 |
| Catch-up, age 50+ | $8,000 | $8,500 |
| Catch-up, ages 60–63 | $11,250 | $11,750 |
| IRA, all types combined | $7,500 | $7,500 |
| IRA catch-up, age 50+ | $1,100 | $1,100 |

Limits change nearly every year, so check IRS.gov.

## Pitfalls checklist

- Staying at a default rate that is below the full match.
- Front-loading contributions in a plan without a true-up.
- Resigning a few weeks before a vesting date without knowing it.
- Exceeding the personal limit after changing jobs mid-year.
- Leaving contributions in the plan's cash default because nobody chose an investment.

## Key takeaways

- A match is an instant return on a limited number of dollars. Claim all of it first.
- Your deferrals are always vested. The employer's part may not be.
- The deferral limit follows you from job to job, and the match does not count toward it.
- Rule of thumb: find three facts in the plan summary: the match formula, the vesting schedule and the true-up policy.

## Sources

- Internal Revenue Service. [IR-2026-136: 401(k) limit increases to $25,500 for 2027](https://irs.gov/newsroom/401k-limit-increases-to-25500-for-2027-ira-limit-remains-7500) and Notice 2026-66.
- Internal Revenue Service. [401(k) limit increases to $24,500 for 2026, IRA limit increases to $7,500](https://www.irs.gov/newsroom/401k-limit-increases-to-24500-for-2026-ira-limit-increases-to-7500).
- US Department of Labor. *What You Should Know About Your Retirement Plan* (vesting).
- Madrian B, Shea D. "The Power of Suggestion: Inertia in 401(k) Participation and Savings Behavior." *Quarterly Journal of Economics*, 2001.
