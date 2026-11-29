---
title: "Pipelining, Superscalar Issue and Dependency Chains"
questions:
  - id: "pipeline-fill"
    type: "single"
    prompt: "A core has a 5-stage pipeline that accepts one new instruction per cycle. Assuming no stalls, how many cycles does it take to complete 100 independent instructions?"
    explanation: |-
      A pipeline overlaps instructions: once the first one has passed through all stages, one instruction completes every cycle. The first finishes after 5 cycles (the fill), and each of the remaining 99 finishes one cycle after the previous: 5 + 99 = 104 cycles. Latency per instruction is still 5 cycles; throughput is 1 per cycle.

      "500" assumes no overlap at all (100 × 5), which is how an unpipelined machine behaves.

      "100" ignores the fill time; it is only correct in the limit of very long instruction streams.

      "20" divides by the depth (100 / 5), as if the stages processed five different instructions' worth of work each cycle and each instruction took one cycle.
    options:
      - text: "500"
      - text: "100"
      - text: "20"
      - text: "104"
        correct: true
  - id: "ipc-from-counters"
    type: "single"
    prompt: "A profiler reports 6 × 10^9 instructions retired over 2 × 10^9 core cycles for a hot loop. What does this tell you?"
    explanation: |-
      Instructions per cycle (IPC) = instructions retired / cycles = 6 × 10^9 / 2 × 10^9 = 3.0. A value above 1 is only possible because the core is superscalar: it can fetch, issue, execute and retire several independent instructions per cycle. A high IPC is a sign that the code is compute-bound and well fed.

      "IPC is 0.33" inverts the ratio (cycles per instruction, CPI).

      "Impossible without SIMD" confuses data-level parallelism (one instruction, many lanes) with instruction-level parallelism (many instructions per cycle); scalar code routinely exceeds IPC 1.

      "Bound by DRAM bandwidth" contradicts the number: memory-bound loops spend most cycles waiting and show low IPC, often well under 1.
    options:
      - text: "IPC is 3.0: several independent instructions retire per cycle"
        correct: true
      - text: "IPC is 0.33, so the loop is stalled on memory most of the time"
      - text: "IPC is 3.0, which is impossible without SIMD, so the counters are wrong"
      - text: "IPC is 3.0, so the loop must be bound by DRAM bandwidth"
  - id: "chain-bound"
    type: "single"
    prompt: "A loop computes `s += a[i]` over 1,000 `double` values that are already in L1. On this core a floating-point add has a latency of 4 cycles and the core can start 2 adds per cycle. What is the best-case number of cycles for the loop, ignoring loop overhead?"
    explanation: |-
      Each add needs the previous value of `s`, so the adds form a loop-carried dependency chain. A chain runs at the latency of its operation, not at the machine's throughput: 1,000 adds × 4 cycles = 4,000 cycles. The second add unit sits idle.

      "About 500" is the throughput bound (1,000 adds / 2 per cycle), which only applies to independent adds.

      "About 1,000" assumes one add per cycle, ignoring the 4-cycle latency.

      "About 250" assumes the loop is vectorized four-wide with no dependency, which the compiler may not do for floating point because reordering the adds changes the rounded result.
    options:
      - text: "About 500"
      - text: "About 4,000"
        correct: true
      - text: "About 1,000"
      - text: "About 250"
  - id: "accumulators-needed"
    type: "single"
    prompt: "On a core where a floating-point add has a latency of 4 cycles and 2 adds can start per cycle, how many independent accumulators does a summation loop need, at minimum, to keep both add units busy?"
    explanation: |-
      To keep a unit busy, enough independent operations must be in flight to cover its latency. That is Little's law: in-flight = latency × throughput = 4 cycles × 2 adds per cycle = 8 independent chains. With 8 accumulators, a new add can start on each unit every cycle while the earlier ones are still finishing.

      "2" matches the number of units but leaves each one waiting 3 of every 4 cycles for its own result.

      "4" covers the latency of one unit only; the second unit still idles half the time.

      "16" works but is not the minimum; beyond 8 the add units are already saturated, and extra accumulators only cost registers.
    options:
      - text: "2"
      - text: "4"
      - text: "8"
        correct: true
      - text: "16"
  - id: "unroll-no-speedup"
    type: "single"
    prompt: "A developer unrolls a summation loop to speed it up, but the benchmark does not change:\n\n```csharp\nfor (int i = 0; i < a.Length; i += 4)\n{\n    s += a[i]; s += a[i + 1]; s += a[i + 2]; s += a[i + 3];\n}\n```\n\nWhy not?"
    explanation: |-
      Unrolling removes loop overhead (the compare, branch and increment), but the limit here is the chain through `s`: each `s += ...` must wait for the previous one to finish. With one accumulator the loop still pays one full add latency per element. The fix is several independent accumulators, `s0` to `s3`, combined at the end, which shortens each chain by four.

      "Only helps when the length is a power of two" invents a constraint; unrolling works for any length with a remainder loop.

      "The JIT re-rolls loops" is not something JIT compilers do to hand-unrolled code; the code runs as written.

      "Four adds exceed the number of units" has it backwards: independent adds would queue up and still finish at throughput; it is the dependency, not the count, that serializes them.

      "Bounds checks dominate" mistakes a cheap, well-predicted compare for the bottleneck; even with checks removed, the 4-cycle chain per element remains.
    options:
      - text: "Unrolling only helps when the array length is a power of two"
      - text: "The JIT re-rolls loops automatically, undoing the change"
      - text: "Every add still waits for the previous value of `s`"
        correct: true
      - text: "Four adds per iteration exceed the number of add units, causing structural stalls"
      - text: "Bounds checks on `a[i + 3]` dominate the loop's cost"
  - id: "pipeline-claims"
    type: "multiple"
    prompt: "Which statements about pipelined, superscalar cores are correct? Select all that apply."
    explanation: |-
      Pipelining overlaps the stages of consecutive instructions, so more instructions finish per unit time, but each one still passes through every stage. Superscalar cores add width: several decoders, schedulers and execution units let independent instructions issue and retire in the same cycle, giving IPC above 1.

      "A deeper pipeline makes each instruction complete sooner" is backwards: more stages allow a higher clock, but each instruction still traverses all of them, and deeper pipelines lose more cycles on a misprediction.

      "Unrolling always breaks the dependency" is false: unrolling with one accumulator keeps the same chain; only independent accumulators break it.

      "IPC above 1 is impossible" ignores superscalar issue; IPC of 2 to 4 is common for compute-bound code.
    options:
      - text: "A deeper pipeline makes each individual instruction complete sooner from fetch to retire"
      - text: "Unrolling a loop always breaks its loop-carried dependency"
      - text: "An IPC above 1 is impossible on a single core"
      - text: "Pipelining raises throughput, not single-instruction latency"
        correct: true
      - text: "A superscalar core can retire more than one instruction per cycle when they are independent"
        correct: true
---
## Learning objectives

- Distinguish an instruction's latency from the core's throughput.
- Compute pipeline completion times and IPC from counter values.
- Recognize a loop-carried dependency chain and bound a loop by latency or by throughput.
- Break a chain with multiple accumulators, sized with latency × throughput.

## The invariant

A **pipeline** splits each instruction into stages (fetch, decode, execute, write-back, and in practice many more). Different instructions occupy different stages at the same time, so once the pipeline is full, one instruction can complete per cycle per pipeline even though each one still takes several cycles from start to finish. A **superscalar** core goes further: it has several decoders and execution units and can issue and retire multiple independent instructions per cycle. The figure of merit is **IPC**, instructions retired per cycle.

Width only helps when there is independent work. If instruction B needs A's result, B cannot start until A's result exists, whatever the number of units. A chain of dependent operations therefore runs at **latency** per step, while independent operations run at **throughput**. The two bounds for a loop are:

- **latency bound** = (length of the longest dependency chain) × (latency per step)
- **throughput bound** = (number of operations) / (operations per cycle)

The loop takes at least the larger of the two. To approach the throughput bound you need enough independent operations in flight: **latency × throughput** of them (Little's law applied to execution units).

Compilers can reorder integer adds freely, because integer addition is associative. They do not reorder floating-point adds by default, because rounding makes `(a + b) + c` differ from `a + (b + c)`; the C# and Java JIT compilers keep the order you wrote. Breaking a floating-point chain is your job.

## Worked example

Assume a floating-point add with 4-cycle latency, 2 adds per cycle, and an array of 4,096 doubles (32 KB) already in L1.

```csharp
static double Sum1(double[] a)
{
    double s = 0;
    foreach (double x in a) s += x;      // one chain of 4,096 adds
    return s;
}

static double Sum4(double[] a)
{
    double s0 = 0, s1 = 0, s2 = 0, s3 = 0;   // 4 independent chains
    int i = 0;
    for (; i <= a.Length - 4; i += 4)
    {
        s0 += a[i]; s1 += a[i + 1]; s2 += a[i + 2]; s3 += a[i + 3];
    }
    for (; i < a.Length; i++) s0 += a[i];    // remainder
    return (s0 + s1) + (s2 + s3);
}
```

| Version | Binding limit | Cycles | Time at 3 GHz |
|---|---|---|---|
| `Sum1` | latency: 4,096 × 4 | 16,384 | ≈ 5.5 µs |
| `Sum4` | latency: (4,096 / 4) × 4 | 4,096 | ≈ 1.4 µs |
| 8 accumulators | throughput: 4,096 / 2 | 2,048 | ≈ 0.7 µs |

Four chains give a 4× speedup; eight (latency 4 × throughput 2) reach the throughput bound. In practice loads, loop overhead and the compiler's code generation take some of it back, and the two results may differ in the last bits because the additions are grouped differently.

## Where this shows up today

As of November 2026, many client CPUs and some server CPUs are heterogeneous: Intel's hybrid processors pair performance cores (P-cores) with efficiency cores (E-cores), and Arm-based designs, including Apple's M-series, pair big and little cores. The same instruction stream reaches different IPC and clock rates on each core type, so the operating system scheduler, informed on Intel parts by Thread Director hints, decides how fast a thread runs. Benchmarks on such machines should pin threads or report which core type ran them.

## Pitfalls checklist

- Unrolling a loop but keeping a single accumulator, then concluding that "unrolling does not help".
- Expecting the compiler to reassociate floating-point sums for you.
- Reading low IPC as "the CPU is slow" instead of asking what it is waiting for.
- Comparing benchmark runs on a hybrid CPU without controlling which core type ran them.

## Key takeaways

- Pipelining and superscalar width raise throughput; they never shorten a dependency chain.
- A loop runs at the larger of its latency bound and its throughput bound.
- Keep latency × throughput independent operations in flight to saturate a unit.
- IPC well above 1 means compute-bound and well fed; IPC well below 1 means waiting.

## Sources

- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (pipelining and instruction-level parallelism).
- Intel, *Intel 64 and IA-32 Architectures Optimization Reference Manual* (hybrid architecture, Thread Director).
- Fog, A., *Instruction Tables* (typical latency and throughput figures per microarchitecture).
