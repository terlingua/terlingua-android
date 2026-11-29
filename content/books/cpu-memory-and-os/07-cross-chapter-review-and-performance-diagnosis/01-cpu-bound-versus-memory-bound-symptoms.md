---
title: "Diagnosing CPU-Bound Versus Memory-Bound Code"
questions:
  - id: "high-ipc-hot-loop"
    type: "single"
    prompt: "A pricing service is slow. `perf stat` on the hot path shows IPC of 3.1, a last-level-cache miss rate under 0.5% of loads, branch mispredictions under 0.5% of branches, and one core at 100%. What kind of bottleneck is this, and what is the right first step?"
    explanation: |-
      An IPC around 3 means the core retires several instructions per cycle, so it is rarely stalled (Chapter 1). Few cache misses and few mispredictions rule out memory latency and bad speculation. The remaining explanation is simply too much work: the right next step is a sampling profile (`perf record`, `dotnet-trace`) of the hot functions, then a better algorithm, less work per item, SIMD, or more cores.

      "Memory-bound, switch to SoA" contradicts the low miss rate; layout changes target memory traffic.

      "Branch-bound" contradicts the sub-0.5% misprediction rate.

      "TLB-bound" would show low IPC and many page-walk cycles, not IPC 3.1.
    options:
      - text: "Memory-bound; switch the data to a struct-of-arrays layout"
      - text: "Branch-bound; rewrite the conditionals as branchless code"
      - text: "Compute-bound; profile and cut the work done"
        correct: true
      - text: "TLB-bound; enable transparent huge pages"
  - id: "miss-time-share"
    type: "single"
    prompt: "A batch job runs for 10 × 10^9 cycles on a 3 GHz core and retires 2 × 10^9 instructions. It incurs 30 million last-level-cache misses, each costing about 100 ns, and its accesses follow pointers through a large object graph. What do these numbers suggest?"
    explanation: |-
      IPC = 2 × 10^9 / 10 × 10^9 = 0.2, five cycles per instruction. Run time = 10 × 10^9 / 3 × 10^9 ≈ 3.33 s. If the misses are serial, as pointer chasing makes them (Chapters 1 and 2), they cost 30 × 10^6 × 100 ns = 3.0 s, about 90% of the run. The fix is structural: fewer dependent misses (contiguous arrays, wider nodes, batched lookups), not faster arithmetic.

      "IPC is 5" inverts the ratio.

      "Only 3 ms" uses 100 ps per miss.

      "Prefetching overlaps the misses" does not apply to pointer chasing, which prefetchers cannot follow.
    options:
      - text: "IPC is 5, so the job is compute-bound and the misses are irrelevant"
      - text: "IPC is 0.2, but 30 million misses cost only 3 ms, so memory is not the issue"
      - text: "IPC is 0.2 because of branch mispredictions, since misses are overlapped by prefetching"
      - text: "IPC 0.2; serial misses explain about 3 of 3.3 s"
        correct: true
  - id: "tlb-or-cache"
    type: "single"
    prompt: "A random-access workload over a 200 GB in-memory table has low IPC. You suspect either data-cache misses or page walks. Which measurement separates the two?"
    explanation: |-
      Both problems lower IPC, but they are counted by different hardware events. Page walks are performed by the MMU after a TLB miss (Chapter 4), and CPUs expose counters such as dTLB load misses and the cycles a page walker is active; data misses appear as last-level-cache misses. If walk cycles are a large fraction of the total, huge pages will help; if they are small and LLC misses dominate, the fix is in the access pattern and layout.

      "`strace -c`" counts system calls; neither TLB misses nor cache misses enter the kernel.

      "Voluntary context switches" measure blocking, which a memory-bound loop does not do.

      "Clock frequency" affects everything equally and identifies neither mechanism.
    options:
      - text: "Count page-walk cycles alongside LLC misses"
        correct: true
      - text: "Count system calls with `strace -c`"
      - text: "Measure voluntary context switches in `/proc/<pid>/status`"
      - text: "Check whether the CPU is running at its maximum clock frequency"
  - id: "bandwidth-ceiling"
    type: "single"
    prompt: "A streaming aggregation reads data sequentially at about 8 GB/s per core, and the socket's memory system delivers about 40 GB/s in total. Throughput rises from 1 to 5 threads and then stays flat up to 32 threads. What is the limit, and what helps beyond it?"
    explanation: |-
      Each thread consumes about 8 GB/s, so 40 / 8 = 5 threads saturate the socket's bandwidth (Chapter 1's SIMD section showed the same bound for a single core). After that, more threads only queue for the same memory channels. Beyond the ceiling, the only levers are moving fewer bytes (narrower types, columnar layout touching only needed fields, compression), reusing data while cached, or adding bandwidth (another socket's memory, with NUMA-aware placement).

      "Lock contention" is unlikely in a streaming aggregation with per-thread partial results, and it would usually make throughput fall, not plateau exactly at the bandwidth limit.

      "L1 size, smaller tiles" helps reuse, but a single sequential pass has no reuse to exploit.

      "Mispredictions grow with threads" has no mechanism; each core predicts its own branches.
    options:
      - text: "Lock contention after 5 threads; shard the locks"
      - text: "Memory bandwidth (40 / 8 = 5); read fewer bytes"
        correct: true
      - text: "The L1 cache size; use smaller tiles"
      - text: "Branch mispredictions that grow with thread count; sort the data"
  - id: "branch-misses-filter"
    type: "single"
    prompt: "A log-filtering job shows IPC of 0.9, a cache miss rate under 1%, and branch mispredictions at 22% of all branches. The hot loop tests `if (record.Level >= threshold)` on records whose levels are essentially random. What is the most likely fix?"
    explanation: |-
      With caches hitting, the evidence points to bad speculation (Chapter 1): a data-dependent branch on random input mispredicts often, and each misprediction discards around 15 to 20 cycles of work (typical). 22% of branches mispredicting is enough to cap IPC near 1. A branchless formulation (computing a mask or using a conditional move) or grouping records so that the outcome comes in long runs removes most of the penalty.

      "SoA to cut cache misses" targets a problem the counters say is absent.

      "Huge pages" target TLB misses, also not indicated.

      "Add threads because the loop waits on memory" misreads the profile; the loop is losing work to mispredictions, not waiting for data.
    options:
      - text: "Convert the records to a struct-of-arrays layout to cut cache misses"
      - text: "Enable huge pages for the record buffer"
      - text: "Make the test branchless or group records by level"
        correct: true
      - text: "Add threads, since the loop is waiting on memory"
  - id: "hash-join-fixes"
    type: "multiple"
    prompt: "A hash join probes a 50 GB hash table with random keys. Counters show IPC 0.4, a high last-level-cache miss rate, few branch mispredictions and few page walks (the table already uses huge pages). Which changes are likely to help? Select all that apply."
    explanation: |-
      Low IPC with many LLC misses and few walks means the probes wait on DRAM latency (Chapters 1 and 2). Two classic fixes: expose memory-level parallelism by issuing many independent bucket loads before using them (group or software prefetching), and change the working set by radix-partitioning both sides so each partition's hash table fits in cache, turning random DRAM misses into cache hits.

      "SIMD comparisons" speed up arithmetic that is not the bottleneck.

      "More accumulators" breaks arithmetic dependency chains, not memory latency.

      "Higher scheduling priority" gives the thread more CPU time, which it would spend waiting for the same misses.
    options:
      - text: "Batch probes and prefetch their buckets"
        correct: true
      - text: "Partition inputs so each table fits in cache"
        correct: true
      - text: "Vectorize the key comparison with SIMD"
      - text: "Add independent accumulators to the probe loop"
      - text: "Raise the process's scheduling priority"
---
## Learning objectives

- Classify a hot path as compute-bound, latency-bound, bandwidth-bound or speculation-bound from counter values.
- Convert counter values into time shares to confirm a hypothesis.
- Choose the measurement that separates cache misses from page walks.
- Map each diagnosis to the fix family from earlier chapters.

## The invariant

Every cycle a core spends is either retiring useful instructions or stalled for a reason, and hardware counters attribute the cycles (Intel's top-down microarchitecture analysis and its Arm and AMD equivalents formalize this). Before optimizing, classify:

| Symptom set | Likely mechanism | First fix family |
|---|---|---|
| IPC ≥ 2, few misses and mispredictions | compute-bound (Ch. 1) | algorithm, less work, SIMD, accumulators |
| IPC < 1, many LLC misses, pointer-heavy data | memory latency, no MLP (Ch. 1–2) | contiguous layouts, batching, prefetching |
| Throughput flat as threads grow, sequential reads | memory bandwidth (Ch. 1–2) | move fewer bytes, compress, columnar |
| IPC < 1, many page-walk cycles | TLB reach (Ch. 4) | huge pages, smaller working set |
| IPC ≈ 1, high branch-miss rate | bad speculation (Ch. 1) | branchless code, sort or group data |
| Many conflict misses at power-of-two sizes | set associativity (Ch. 2) | pad strides |

Two habits make the classification reliable. First, measure the real workload, with production-sized data: a working set that fits in cache on a laptop and spills to DRAM in production turns a compute-bound profile into a memory-bound one, and test data that is sorted or uniform hides branch mispredictions that random production data exposes. Second, change one thing and measure again. If converting a layout to struct-of-arrays was supposed to cut cache misses, the LLC-miss count should drop by roughly the predicted ratio; if it does not, the hypothesis was wrong even if the run got faster for another reason. Counters are cheap to collect, so every optimization can be checked against the mechanism it claims to fix.

Then quantify: multiply event counts by typical costs and compare with the run time. A hypothesis that explains 90% of the cycles is worth acting on; one that explains 1% is not.

## Worked example

```bash
perf stat -e cycles,instructions,branches,branch-misses,LLC-loads,LLC-load-misses,dTLB-load-misses -- ./job
perf stat -M TopdownL1 -- ./job       # top-down level 1, where the CPU and perf support it
perf record -g -- ./job && perf report
```

A job reports 10 × 10^9 cycles at 3 GHz and 2 × 10^9 instructions, with 30 million LLC misses on a pointer-heavy graph:

| Quantity | Arithmetic | Value |
|---|---|---|
| Run time | 10 × 10^9 / 3 × 10^9 | ≈ 3.33 s |
| IPC | 2 × 10^9 / 10 × 10^9 | 0.2 |
| Serial miss time | 30 × 10^6 × 100 ns | ≈ 3.0 s, about 90% |

A streaming job at 8 GB/s per core on a 40 GB/s socket stops scaling at 40 / 8 = 5 threads: a bandwidth ceiling, not a software limit.

## Where this shows up today

As of November 2026, Linux `perf` ships top-down metric groups for many recent Intel, AMD and Arm server cores, and .NET developers can collect the same hardware events with `perf` on Linux or use `dotnet-counters` and `dotnet-trace` for runtime-level views. Event names differ between CPU generations; the classification above does not.

## Pitfalls checklist

- Optimizing arithmetic in a loop whose cycles go to cache misses.
- Adding threads to a bandwidth-bound loop.
- Reading low IPC as "slow CPU" instead of asking which stall dominates.
- Trusting one counter without converting it into a share of run time.

## Key takeaways

- Classify first: compute, latency, bandwidth, translation or speculation.
- IPC plus miss and misprediction rates usually separate the cases.
- Convert counts × typical costs into time and compare with the run time.
- Each class has its own fix family; using the wrong one changes nothing.

## Sources

- Yasin, A., "A Top-Down Method for Performance Analysis and Counters Architecture", ISPASS 2014.
- Linux man-pages: `perf-stat(1)`, `perf-record(1)`.
- Gregg, B., *Systems Performance: Enterprise and the Cloud*, 2nd ed. (CPU and memory analysis).
- Drepper, U., "What Every Programmer Should Know About Memory" (2007).
