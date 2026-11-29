---
title: "Out-of-Order Execution and Memory-Level Parallelism"
questions:
  - id: "overlapped-misses"
    type: "single"
    prompt: "An out-of-order core executes 8 loads whose addresses are all known up front. Each load misses every cache and takes about 100 ns from DRAM, and the core can track at least 10 outstanding misses. Roughly how long until all 8 loads have completed?"
    explanation: |-
      An out-of-order core does not wait for one load to finish before issuing the next when the addresses are independent. All 8 misses are sent to the memory system within a few cycles and their latencies overlap, so the group completes in about one miss latency, roughly 100 ns plus a few nanoseconds of issue spread. This overlap is memory-level parallelism (MLP).

      "About 800 ns" is the serial cost (8 × 100 ns), what you get when each address depends on the previous load.

      "About 12.5 ns" divides latency by the count, as if parallelism made each miss faster; overlap hides latency, it does not shrink it.

      "About 400 ns" assumes only two misses can be outstanding at once, but the core can track at least 10.

      "About 1,000 ns" multiplies by the miss-tracking capacity (10 × 100 ns), which is a limit on overlap, not a cost.
    options:
      - text: "About 800 ns"
      - text: "About 12.5 ns"
      - text: "About 400 ns"
      - text: "About 1,000 ns"
      - text: "About 100 ns"
        correct: true
  - id: "pointer-chase-time"
    type: "single"
    prompt: "A linked list has 1,000 nodes scattered randomly across a heap far larger than the caches, so every node access misses to DRAM at about 100 ns. Approximately how long does a full traversal take?"
    explanation: |-
      Each node's address is stored inside the previous node, so the next load cannot even be issued until the current miss returns. The misses are strictly serial: 1,000 × 100 ns = 100,000 ns = 100 µs. Out-of-order execution has nothing independent to overlap.

      "About 10 µs" applies memory-level parallelism, which needs independent addresses; a pointer chain has none.

      "About 1 µs" assumes the hardware prefetcher can predict the next node, but standard prefetchers detect address patterns such as sequential or constant-stride streams; they do not read pointers out of data.

      "About 100 ns" is the cost of one miss, as if all 1,000 addresses were known in advance.
    options:
      - text: "About 10 µs, because about 10 misses overlap"
      - text: "About 100 µs"
        correct: true
      - text: "About 1 µs, because the prefetcher follows the pointers"
      - text: "About 100 ns, because all nodes are fetched in parallel"
  - id: "rob-window"
    type: "single"
    prompt: "Each iteration of a loop performs one independent load that misses to DRAM, followed by about 400 instructions that use the loaded value. The core's reorder buffer holds about 200 instructions. Profiling shows misses are not overlapping. Why?"
    explanation: |-
      Out-of-order execution only looks ahead as far as its window. Instructions enter the reorder buffer (ROB) in program order and leave it in order at retirement. While the miss is outstanding, the oldest instruction cannot retire, so the ROB fills with the 200 instructions after it. The next load is about 400 instructions later, outside the window, so it is not even fetched into the ROB until the miss returns. MLP needs independent misses within one window's reach.

      "Loads that miss block all later instructions" is the in-order model; an OoO core keeps executing independent work until the window fills.

      "Depend on each other through the loop counter" confuses a cheap register increment, which completes in one cycle, with a dependence on the loaded data.

      "The prefetcher is disabled for long loops" invents a rule; prefetchers watch address patterns and know nothing about loop length.
    options:
      - text: "Loads that miss to DRAM block all later instructions on an out-of-order core"
      - text: "The loads depend on each other through the loop counter, which serializes every iteration"
      - text: "The next load lies beyond the reorder-buffer window until the miss returns"
        correct: true
      - text: "The hardware prefetcher is disabled when a loop has more than 200 instructions"
  - id: "in-order-retire"
    type: "single"
    prompt: "An out-of-order core executes instructions in whatever order their inputs become ready. Why does it still retire (commit) them in program order?"
    explanation: |-
      Results are computed out of order into renamed, speculative registers and buffered stores, but they become architecturally visible only when the instruction retires, in program order. If an instruction faults (a page fault, a divide by zero) or an interrupt arrives, everything older has committed and everything younger is discarded, so the program can be resumed or debugged as if it had executed sequentially. The same mechanism lets the core throw away work after a branch misprediction.

      "One register write per cycle" is false; superscalar cores write several results per cycle, and that limit would not dictate order anyway.

      "Stores in increasing address order" is not a memory rule; stores go to arbitrary addresses.

      "Lower clock rate" names no mechanism; retirement order is about correctness, not frequency.
    options:
      - text: "Because the register file can only be written one instruction per cycle"
      - text: "Because memory can only accept stores in increasing address order within a page"
      - text: "Because retiring out of order would make the clock rate lower"
      - text: "So exceptions and interrupts see a precise, sequential state"
        correct: true
  - id: "batch-probes"
    type: "single"
    prompt: "A service looks up 64 keys in a hash table much larger than the caches. Each lookup hashes the key, loads the bucket (a DRAM miss) and compares. The lookups run one after another in a loop and each takes about one DRAM latency. Which change most increases memory-level parallelism?"
    explanation: |-
      Each lookup's bucket address depends only on its key, so the 64 misses are independent; the loop structure is what serializes them, because the comparison and the next iteration's work fill the instruction window. Separating the phases (hash all keys and issue all bucket loads or software prefetches, then compare) puts many independent misses in flight together, and total time approaches a few DRAM latencies instead of 64 of them. This is the technique behind batched or "group prefetching" hash joins.

      "Double the table size" shortens chains but each lookup still waits for its own miss, one at a time.

      "A reader-writer lock" adds synchronization cost and does nothing for overlap.

      "Sort the results afterwards" happens after the misses have already been paid serially.
    options:
      - text: "Hash all 64 keys and prefetch their buckets before comparing"
        correct: true
      - text: "Double the table size so that collision chains become shorter and probes cheaper"
      - text: "Protect the table with a reader-writer lock"
      - text: "Sort the 64 results after the lookups complete"
  - id: "loops-that-overlap"
    type: "multiple"
    prompt: "On an out-of-order core, which loops over a large, uncached data set can overlap many cache misses at once? Select all that apply."
    explanation: |-
      Misses overlap when their addresses can be computed without waiting for earlier misses. In `a[idx[i]]`, the `idx` array is read sequentially (prefetch-friendly), and each `a[...]` address comes from `idx`, not from a previous `a` load, so many can be outstanding. Reading every 1,000th element computes addresses from the loop counter alone; each access misses, but they are independent (and a constant stride is even predictable by the prefetcher).

      "Following `node.Next`" is a pointer chase: each address is inside the previous node.

      "Repeating `i = table[i]`" is the same pattern in array form: the next index is the value just loaded, so misses are serial.

      "Walking a tree from parent to child" also loads each address from the previous node, so the descent is a chain of dependent misses.
    options:
      - text: "Reading every 1,000th element of a large array"
        correct: true
      - text: "Following `node = node.Next` through a shuffled linked list"
      - text: "Repeating `i = table[i]` over a random permutation"
      - text: "Walking a tree where each child pointer is loaded from its parent node"
      - text: "Summing `a[idx[i]]`, where `idx` is a precomputed array of random indices"
        correct: true
---
## Learning objectives

- Describe how an out-of-order core renames registers, buffers work in a reorder buffer and retires in order.
- Compute serial versus overlapped miss time and define memory-level parallelism.
- Explain why pointer chasing defeats out-of-order execution and prefetching.
- Restructure lookups so that independent misses are issued together.

## The invariant

An **out-of-order (OoO)** core fetches and decodes instructions in program order, renames their registers to remove false dependencies, and places them in a **reorder buffer (ROB)**. A scheduler executes each instruction as soon as its inputs are ready, in any order. Results become architecturally visible only at **retirement**, which is strictly in program order. In-order retirement gives **precise exceptions** and lets the core discard work after a misprediction or fault.

The payoff is latency hiding. While one load waits 100 ns for DRAM, the core keeps executing later, independent instructions, including other loads. When several cache misses are outstanding at once, their latencies overlap: this is **memory-level parallelism (MLP)**. MLP is bounded by the instruction window (the ROB, a few hundred entries) and by the number of outstanding misses the cache can track (miss-status holding registers or line-fill buffers, typically on the order of 10 to 20 per core for L1).

The limit is dependence. If a load's address comes from a previous load, as in a linked list, a tree descent or `i = table[i]`, the second load cannot issue until the first returns. Such **pointer chasing** gets no MLP at all, and hardware prefetchers, which detect address patterns such as sequential or constant-stride streams, cannot predict it either.

## Worked example

Two ways to touch 1,000 random locations in a 1 GB data set, each access a DRAM miss of about 100 ns:

```csharp
// A: indices known in advance; misses are independent.
long SumIndexed(long[] data, int[] idx)
{
    long s = 0;
    for (int i = 0; i < idx.Length; i++) s += data[idx[i]];
    return s;
}

// B: each index is the value just loaded; misses form a chain.
long Chase(int[] next, int start, int steps)
{
    long s = 0;
    int i = start;
    for (int k = 0; k < steps; k++) { i = next[i]; s += i; }
    return s;
}
```

| Version | Overlap | Estimate for 1,000 accesses |
|---|---|---|
| A, about 10 misses in flight | MLP ≈ 10 | 1,000 / 10 × 100 ns ≈ 10 µs |
| B, pointer chase | none | 1,000 × 100 ns = 100 µs |

The same number of misses costs ten times more when each address depends on the previous one. The ratio grows with the core's miss-tracking capacity.

## Where this shows up today

As of November 2026, reorder buffers on high-end x86-64 and Arm64 cores hold several hundred instructions, so a modern core can keep many misses in flight if the code exposes them. Columnar databases, garbage collectors and hash joins exploit this deliberately by batching lookups or issuing software prefetches, while object graphs in managed runtimes remain a common source of pointer chasing.

## Pitfalls checklist

- Assuming the hardware prefetcher will "follow" a linked structure.
- Interleaving each lookup with long dependent work, so the next miss never enters the window.
- Measuring average latency per lookup and concluding that DRAM is slow, when the code serialized independent misses.
- Replacing an array of indices with an array of object references and losing independence.

## Key takeaways

- Out-of-order cores execute in dataflow order but retire in program order, which keeps exceptions precise.
- Independent misses overlap; dependent misses (pointer chasing) are paid one at a time.
- MLP is bounded by the instruction window and the number of outstanding misses the cache can track.
- Separate address computation from use to expose independent misses.

## Sources

- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (dynamic scheduling, reorder buffers, memory-level parallelism).
- Drepper, U., "What Every Programmer Should Know About Memory" (2007), section on prefetching.
- Intel, *Intel 64 and IA-32 Architectures Optimization Reference Manual* (out-of-order engine, fill buffers).
