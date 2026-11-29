---
title: "Branch Prediction and the Cost of Mispredictions"
questions:
  - id: "mispredict-cost"
    type: "single"
    prompt: "A loop runs 10 million iterations on a 3 GHz core. Its one data-dependent branch is mispredicted 25% of the time, and each misprediction costs about 20 cycles. How much time do the mispredictions add?"
    explanation: |-
      Each misprediction flushes the wrongly fetched instructions and restarts fetch at the correct target, wasting roughly the depth of the front end. Expected extra cycles = iterations × misprediction rate × penalty = 10^7 × 0.25 × 20 = 5 × 10^7 cycles. At 3 GHz that is 5 × 10^7 / 3 × 10^9 ≈ 0.0167 s ≈ 17 ms.

      "About 67 ms" charges the penalty on every iteration (10^7 × 20 / 3 × 10^9), as if every branch mispredicted.

      "About 1.7 ms" slips a factor of ten.

      "About 50 ms" treats each of the 5 × 10^7 cycles as 1 ns, which would be a 1 GHz clock; at 3 GHz a cycle is a third of that.
    options:
      - text: "About 67 ms"
      - text: "About 17 ms"
        correct: true
      - text: "About 1.7 ms"
      - text: "About 50 ms"
  - id: "sorted-faster"
    type: "single"
    prompt: "This filter runs about four times faster when `data` (random bytes) is sorted first, even though it does the same additions:\n\n```csharp\nforeach (byte b in data)\n    if (b >= 128) sum += b;\n```\n\nWhat explains the difference?"
    explanation: |-
      The branch predictor learns from history. On sorted bytes the condition is false for the first half and true for the second, so the predictor is wrong only around the switch point. On random bytes the outcome is a coin flip, and no predictor can do better than about 50% wrong. Each miss costs a pipeline refill of roughly 15 to 20 cycles (typical), which dwarfs the one-cycle add.

      "Fewer cache misses" is wrong because both versions scan the same array sequentially; the access pattern and cache behavior are identical.

      "The JIT removes the branch for sorted input" cannot happen: the code is compiled once and does not inspect the data's order.

      "Skip the elements below 128" is not what the loop does; it still visits every element.
    options:
      - text: "Sorted data is laid out contiguously, so the loop causes far fewer cache misses and TLB misses"
      - text: "The JIT removes the branch entirely when it detects sorted input"
      - text: "Sorted input makes the branch predictable; random input mispredicts about half the time"
        correct: true
      - text: "Sorted input lets the CPU skip the elements below 128"
  - id: "branchless-tradeoff"
    type: "single"
    prompt: "A team rewrote every `if` in a hot path into branchless arithmetic (masks and conditional moves). One loop got slower. Its condition is true for 99.9% of elements. What is the most likely reason?"
    explanation: |-
      A correctly predicted branch is almost free: the front end follows the predicted path and the condition is checked off the critical path. A branchless version must compute the condition and both candidate results every time and then select, which adds instructions and turns the selection into a data dependency that later work must wait for. Branchless code wins when mispredictions are frequent (data-dependent, near 50/50 conditions) and loses when the branch is predictable.

      "Conditional moves are always slower" overgeneralizes; on unpredictable data they are usually faster.

      "Branchless code cannot be pipelined" is false: it is ordinary arithmetic and pipelines like any other instructions.

      "Masks force data out of the cache" confuses register arithmetic with memory traffic; a mask is computed in registers.
    options:
      - text: "Conditional moves are always slower than branches on modern out-of-order cores"
      - text: "Branchless code cannot be pipelined"
      - text: "Masks force the data out of the cache"
      - text: "The branch was predictable; branchless code adds work to every element"
        correct: true
  - id: "loop-exit-rate"
    type: "single"
    prompt: "An inner loop always runs exactly 1,000 iterations, and the outer loop runs it many times. With a simple predictor that predicts \"taken\" for the loop-back branch, what fraction of executions of that branch are mispredicted?"
    explanation: |-
      The loop-back branch is taken 999 times and falls through once per run of the inner loop. Predicting "taken" is wrong only on the final iteration: 1 / 1,000 = 0.1%. Many real predictors also learn the trip count and get even that one right, which is why counted loops are among the cheapest branches.

      "About 50%" treats the loop branch like a random condition.

      "About 10%" would need the loop to exit every 10 iterations.

      "0%" ignores the exit: a predictor that always says "taken" must miss when the loop ends.
    options:
      - text: "About 0.1%"
        correct: true
      - text: "About 50%"
      - text: "About 10%"
      - text: "0%"
  - id: "wrong-path-effects"
    type: "single"
    prompt: "A core predicts a branch, executes 30 instructions down the predicted path, then discovers the prediction was wrong. What happens to the effects of those 30 instructions?"
    explanation: |-
      Speculative instructions write only renamed registers and the store buffer, and they never retire, so the core can squash them and restart fetch on the correct path; architectural state (registers and memory) looks as if they never ran. Microarchitectural side effects are a different matter: a speculative load may have filled a cache line, and that line stays. Measuring which lines are cached is the side channel behind the Spectre class of attacks.

      "Committed, then the correct path runs too" would corrupt program state; wrong-path work never retires.

      "Never executed before the branch resolves" describes a core without speculation; modern cores execute far ahead of unresolved branches.

      "Everything is undone, including caches" is the assumption Spectre disproved; caches are not rolled back.
    options:
      - text: "Their results are committed, and the core then runs the correct path as well"
      - text: "Their register and memory results are discarded, but cache lines they loaded can remain"
        correct: true
      - text: "Nothing is discarded, because instructions are never executed before the branch resolves"
      - text: "Everything is undone, including any change to the caches"
  - id: "speculation-mitigations"
    type: "single"
    prompt: "After the Spectre and Meltdown disclosures, operating systems and runtimes added mitigations such as kernel page-table isolation, retpolines or hardware indirect-branch restrictions, and predictor barriers on context switches. Which workloads typically pay the most for them?"
    explanation: |-
      The mitigations act where untrusted code could steer or observe privileged speculation: entering and leaving the kernel (page-table switches, buffer clearing), switching between processes (flushing or partitioning branch predictors), and indirect calls and jumps (retpolines or restricted indirect-branch speculation). Their cost therefore scales with the number of boundary crossings, so system-call-heavy and context-switch-heavy services see the largest overheads, while compute loops that stay in user mode see little. As of November 2026, Linux reports the active mitigation for each issue under `/sys/devices/system/cpu/vulnerabilities/`, and newer CPUs reduce the cost with hardware fixes.

      "Tight numeric loops in user mode" rarely cross a boundary, so they pay least.

      "Data that fits in L1" describes cache behavior, which these mitigations do not target.

      "Ahead-of-time versus just-in-time" is irrelevant to the boundary-crossing cost.
    options:
      - text: "Tight numeric loops that stay in user mode and touch only their own arrays in cache"
      - text: "Workloads whose data fits entirely in the L1 cache"
      - text: "Workloads that cross privilege boundaries often (system calls, switches)"
        correct: true
      - text: "Programs compiled ahead of time rather than just-in-time"
---
## Learning objectives

- Explain why a pipelined, speculative core must predict branches before they resolve.
- Compute the time cost of mispredictions from rate, penalty and clock.
- Predict which branch patterns are cheap and which are expensive.
- Decide between predictable branches and branchless code, and connect speculation to Spectre-class side channels.

## The invariant

A pipelined core fetches instructions many cycles before earlier ones finish executing. At a conditional branch it cannot wait for the condition, so the **branch predictor** guesses the direction (and, for indirect branches, the target) from the history of previous outcomes, and the core **speculatively** executes down the guessed path. If the guess was right, no time is lost. If it was wrong, everything fetched after the branch is squashed and fetch restarts at the correct address. The penalty is roughly the depth of the front end, typically 15 to 20 cycles on current high-performance cores (hardware-dependent).

The cost model is simple:

**extra cycles = executions × misprediction rate × penalty**

Predictors are very good at patterns: loop branches, branches that are almost always one way, and short repeating sequences. They cannot predict data that is random. A filter on random input with a 50/50 condition mispredicts about half the time, whatever the predictor.

Two remedies exist. **Make the branch predictable**, for example by sorting or partitioning data so outcomes come in long runs. Or **remove the branch**: compute the result arithmetically (masks, conditional moves, min/max), trading a possible misprediction for extra work on every element. Branchless code wins only when mispredictions are frequent.

Speculation leaves traces. Squashed instructions never change registers or memory, but their loads can bring lines into caches. Spectre-class attacks (documented in the Linux kernel's hardware-vulnerabilities guide) recover secrets by timing those lines.

## Worked example

Sum the bytes ≥ 128 in an array of one million random bytes on a 3 GHz core, assuming a 15-cycle penalty:

```csharp
long Branchy(byte[] data)
{
    long sum = 0;
    foreach (byte b in data)
        if (b >= 128) sum += b;      // 50% taken on random data
    return sum;
}

long Branchless(byte[] data)
{
    long sum = 0;
    foreach (byte b in data)
    {
        int mask = -(b >> 7);        // b >= 128 -> b >> 7 == 1 -> mask = all ones; else 0
        sum += b & mask;
    }
    return sum;
}
```

| Input | Misprediction rate | Extra cycles | Extra time |
|---|---|---|---|
| Random, branchy | ≈ 50% | 10^6 × 0.5 × 15 = 7.5 × 10^6 | ≈ 2.5 ms |
| Sorted, branchy | ≈ 0% | ≈ 0 | ≈ 0 |
| Any order, branchless | none | 0, plus a few instructions per element | small, constant |

The size of the real-world gap depends on the core and on what the compiler emits; compilers sometimes turn the branchy version into a conditional move themselves.

## Where this shows up today

As of November 2026, every mainstream kernel ships Spectre-class mitigations, and Linux lists the state of each one under `/sys/devices/system/cpu/vulnerabilities/` (also summarized by `lscpu`). Their cost lands at privilege and context boundaries and on indirect branches, which is why system-call-heavy services noticed them most and why newer CPUs move the fixes into hardware.

```bash
grep . /sys/devices/system/cpu/vulnerabilities/spectre_v*
```

## Pitfalls checklist

- Benchmarking a filter on sorted or constant test data and shipping it for random production data.
- Converting predictable branches to branchless code and making the common case slower.
- Assuming a misprediction is "just one cycle".
- Forgetting that speculative loads change cache state, which matters for code that handles secrets.

## Key takeaways

- Cores guess branch directions and execute speculatively; a wrong guess costs a pipeline refill.
- Cost = executions × misprediction rate × penalty; random 50/50 conditions are the worst case.
- Make branches predictable or remove them, depending on how often they miss.
- Squashed speculation leaves cache footprints, the root of Spectre-class side channels.

## Sources

- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (branch prediction, speculation).
- Kocher, P., et al., "Spectre Attacks: Exploiting Speculative Execution" (IEEE S&P 2019).
- Linux kernel documentation, *Hardware vulnerabilities* (admin-guide/hw-vuln, Spectre side channels).
- Intel, *Intel 64 and IA-32 Architectures Optimization Reference Manual* (branch prediction).
