---
title: "Core Coverage, Term Versus Whole Life, and Estate Basics"
questions:
  - id: "coinsurance-to-the-cap"
    type: "single"
    prompt: "A health plan has a $2,000 deductible, then the patient pays 20% of covered costs, up to an out-of-pocket maximum of $7,000 that includes the deductible. A covered, in-network hospital stay costs $50,000. What does the patient pay?"
    explanation: |-
      - Deductible: $2,000.
      - 20% of the remaining $48,000: $9,600.
      - Sum: $11,600, which is above the maximum.
      - The patient pays $7,000. The plan pays $43,000.

      The maximum is the most important number in a health plan. It turns an unlimited risk into a known one, for covered care within the network.

      "$11,600" stops before applying the maximum.

      "$10,000" takes 20% of the whole bill and forgets both the deductible and the maximum.

      "$2,000" assumes that the plan pays everything after the deductible.
    options:
      - text: "$11,600"
      - text: "$10,000"
      - text: "$7,000"
        correct: true
      - text: "$2,000"
  - id: "umbrella-layer"
    type: "single"
    prompt: "A driver is found liable for $900,000 after an accident. Her car policy covers liability up to $300,000. She also has a $1,000,000 umbrella policy that pays above the car policy. How much does the umbrella pay, and how much does she pay herself?"
    explanation: |-
      Layers pay in order.

      - Car policy: $300,000.
      - Umbrella: $900,000 − $300,000 = $600,000, which is within its limit.
      - Driver: $0.

      Without the umbrella, $600,000 of the judgment would fall on her savings and possibly on future wages. Umbrella policies are usually cheap for the amount they cover, because large judgments are rare. They do require certain minimum limits on the policies underneath.

      "The umbrella pays $900,000; she pays $0" ignores that the car policy pays first.

      "The umbrella pays $1,000,000; she pays $0" confuses a limit with a payment.

      "The umbrella pays $0; she pays $600,000" describes the situation without an umbrella policy.
    options:
      - text: "The umbrella pays $900,000; she pays $0"
      - text: "The umbrella pays $1,000,000; she pays $0"
      - text: "The umbrella pays $0; she pays $600,000"
      - text: "The umbrella pays $600,000; she pays $0"
        correct: true
  - id: "disability-and-human-capital"
    type: "single"
    prompt: "A 30-year-old single engineer with no children has health insurance and is choosing between a life insurance policy and long-term disability insurance. Which is the more important gap to fill, and why?"
    explanation: |-
      Insurance protects an asset. At 30, the largest asset is usually *human capital*, the value of decades of future pay. Disability can destroy that income while the person still has to live on something. Death ends the income too, but life insurance exists for the people who depend on it, and this engineer has no dependents.

      "Life insurance, because premiums are lowest when young" is a common sales argument. A low price for something you do not need is still a cost.

      "Neither, because health insurance replaces lost pay" is false. Health insurance pays providers for treatment.

      "Life insurance, because it also covers disability" is false for a standard life policy, although some offer limited riders.
    options:
      - text: "Disability, because it protects the income she lives on"
        correct: true
      - text: "Life insurance, because premiums are lowest when young"
      - text: "Neither, because health insurance replaces lost pay"
      - text: "Life insurance, because it also covers disability"
  - id: "wasted-premium-pitch"
    type: "single"
    prompt: "An agent says: \"Term insurance is throwing money away. If you outlive it, you get nothing back. Whole life always pays.\" What is the flaw in the argument?"
    explanation: |-
      Outliving a term policy is the good outcome. The policy did its job each year by standing ready to replace an income that others depended on. By the agent's logic, fire insurance is wasted whenever the house does not burn down.

      Whole life pays eventually because the owner pays for it to: premiums are many times higher for the same death benefit, and part of them builds a cash value after sales commissions and charges. There is no free money inside. Some people do have a permanent need, for instance a dependent with a lifelong disability, or certain estate plans, and they are the exception.

      "Term insurance does pay back all premiums at the end" is false for ordinary term policies.

      "Whole life pays only if death occurs within 30 years" describes a term policy.

      "Whole life costs less over a lifetime for the same coverage" is not the flaw, and at the ages when most families need cover it costs far more.
    options:
      - text: "Term insurance does pay back all premiums at the end"
      - text: "It counts protection as worthless unless the disaster happens"
        correct: true
      - text: "Whole life pays only if death occurs within 30 years"
      - text: "Whole life costs less over a lifetime for the same coverage"
  - id: "beneficiary-form"
    type: "multiple"
    prompt: "Which statements about basic estate documents in the US are generally correct? Select all that apply."
    explanation: |-
      Correct:

      - "The beneficiary form on a retirement account or life policy overrides the will": these assets pass by contract, directly to the person named. An outdated form can send the money to a former spouse.
      - "A power of attorney works while you are alive and ends at your death": it lets someone act for you if you cannot, if it is written to be *durable*.

      Wrong:

      - "A will controls everything you own" is false. It does not reach assets with a named beneficiary, joint property with survivorship rights, or property held in a trust.
      - "Someone with power of attorney distributes your estate after your death" confuses the agent with the executor named in the will.
      - "Without a will, the state keeps your property" is false in almost all cases. State law decides which relatives inherit. The result may differ from your wishes, and unmarried partners are usually left out.
    options:
      - text: "The beneficiary form on a retirement account or life policy overrides the will"
        correct: true
      - text: "A power of attorney works while you are alive and ends at your death"
        correct: true
      - text: "A will controls everything you own"
      - text: "Someone with power of attorney distributes your estate after your death"
      - text: "Without a will, the state keeps your property"
  - id: "unbundled-whole-life"
    type: "single"
    prompt: "For the same death benefit, a whole life policy costs $450 a month and a 30-year term policy costs $40. The whole life illustration guarantees a cash value of $210,000 after 30 years. A buyer takes the term policy and invests the difference each month end at an assumed 5% a year (5%/12 a month). How does the side account compare with the guaranteed cash value after 30 years, to the nearest thousand dollars?"
    explanation: |-
      - Difference invested: $450 − $40 = $410 a month.
      - After 360 months: $410 × ((1 + 0.05/12)^360 − 1) ÷ (0.05/12) = $341,000.
      - Ahead by $341,000 − $210,000 = $131,000.

      Reading the same numbers the other way, the $410 a month that goes into the policy earns about 2.2% a year.

      The comparison has conditions. The 5% is an assumption and not a guarantee, the buyer must really invest the difference, and the whole life policy still has a death benefit after year 30. By then a family that has saved this way usually no longer depends on one income.

      "It is $62,000 smaller" compares only the money paid in, $147,600, with the cash value and leaves out growth.

      "It is about the same" assumes that the pricing is neutral. Commissions and charges come out of the cash value.

      "It is $341,000 larger" forgets to subtract the cash value.
    options:
      - text: "It is $62,000 smaller"
      - text: "It is about the same"
      - text: "It is $341,000 larger"
      - text: "It is $131,000 larger"
        correct: true
---

## Learning objectives

- Match each type of policy to the asset it protects.
- Work through a deductible, coinsurance and an out-of-pocket maximum.
- Unbundle whole life into insurance plus savings and compare the parts.
- Know which documents decide what happens if you cannot act or die.

## The invariant

**Layer: universal economics.** Every policy protects some asset. Name the asset first, then ask whether its loss would be ruinous.

| Coverage | Asset protected | Key number |
|---|---|---|
| Health | Savings, from medical bills | Out-of-pocket maximum |
| Long-term disability | Your future pay | Share of pay replaced, and for how long |
| Term life | Your dependents' share of your future pay | Death benefit and years of cover |
| Home or renters | House and belongings | Rebuilding cost, not market price |
| Car and umbrella liability | Savings and wages, from lawsuits | Liability limits |

A product that combines protection with saving should be *unbundled*. Price the protection alone, invest the difference on paper, and compare. If a seller resists that comparison, you have learned something.

**Layer: jurisdiction-specific rule.** Estate documents decide who acts and who inherits when you cannot speak. In the US the basic set is a will (who inherits, who raises minor children, who is executor), a durable power of attorney for finances, a health-care directive, and up-to-date beneficiary forms. Details vary by state. Beneficiary forms usually beat the will, so review them after a marriage, divorce, birth or death.

**Layer: behavioral trade-off.** Some people save only if a contract forces them to, and a whole life premium does that. It is an expensive form of discipline. An automatic transfer costs nothing.

## Worked example

How much term cover does a family need? One parent earns $80,000 and spends about $30,000 of it on taxes and personal costs that would end at death. The other $50,000 supports the household. The youngest child will need support for 18 years.

| Item | Amount |
|---|---|
| Income to replace: 18 × $50,000 | $900,000 |
| Mortgage and education goals | $200,000 |
| Minus savings already available | −$100,000 |
| Rough need | $1,000,000 |

The estimate assumes that investment returns on the payout roughly offset inflation. It ignores survivor benefits and the other parent's pay, which would lower it. The aim is the right order of magnitude. A family that could afford $1,000,000 of term cover and buys $150,000 of whole life for the same premium is left with a serious gap.

The need shrinks every year, as children grow up and savings build. That is why cover for a limited term fits a need for a limited time.

## Where this shows up today

As of December 2026, most US states require life insurance illustrations to show guaranteed values apart from non-guaranteed ones. Read the guaranteed column and the surrender charges first. Online videos that present whole or indexed universal life as "your own bank" or "tax-free retirement" usually show the other column. Many sellers of these policies earn a large part of the first year's premium as commission.

## Pitfalls checklist

- Buying life insurance with no dependents and no disability cover.
- Choosing a death benefit by the premium that feels comfortable and not by the need.
- Insuring a house for its market price instead of its rebuilding cost.
- Forgetting to update beneficiaries after a divorce.
- Cancelling an old policy before the new one is in force.

## Key takeaways

- Name the asset, then insure it if losing it would be ruinous.
- Term life covers a temporary need cheaply. Unbundle anything that mixes insurance with saving.
- Disability is the most neglected risk of people who live on their pay.
- Rule of thumb: check four papers every few years: will, power of attorney, health directive, beneficiary forms.

## Sources

- National Association of Insurance Commissioners. *Life Insurance Buyer's Guide* and Life Insurance Illustrations Model Regulation (#582).
- Consumer Financial Protection Bureau. *Managing Someone Else's Money* guides (powers of attorney).
- US Department of Labor, Employee Benefits Security Administration. Guidance on plan beneficiaries.
- Bodie Z, Merton R, Samuelson W. "Labor Supply Flexibility and Portfolio Choice in a Life Cycle Model." *Journal of Economic Dynamics and Control*, 1992 (human capital).
