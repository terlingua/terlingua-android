---
title: "Store Buffers, Reordering and Sequential Consistency"
questions:
  - id: "sb-under-sc"
    type: "single"
    prompt: "Store-buffering test: `x` and `y` start at 0. Thread 1 runs `x = 1; r1 = y;` and thread 2 runs `y = 1; r2 = x;`. Under sequential consistency, which final result is impossible?"
    explanation: |-
      Sequential consistency (Lamport, 1979) requires one global order of all four operations that respects each thread's program order. For `r1 == 0`, T1's read of `y` must precede T2's write of `y`; T2's write precedes its own read of `x`; and T1's write of `x` precedes its read of `y`. So T1's write of `x` comes before T2's read of `x`, which then returns 1, not 0. Hence (0, 0) is impossible. Enumerating all 6 interleavings that respect program order gives only (0, 1), (1, 0) and (1, 1).

      "(1, 1)" happens when both writes come before both reads.

      "(0, 1)" happens when T1 runs entirely before T2.

      "(1, 0)" happens when T2 runs entirely before T1.

      "All four are possible" is the TSO answer, not the SC one; SC forbids one of them.
    options:
      - text: "`r1 == 1` and `r2 == 1`"
      - text: "`r1 == 0` and `r2 == 1`"
      - text: "`r1 == 1` and `r2 == 0`"
      - text: "None; all four results are possible under sequential consistency"
      - text: "`r1 == 0` and `r2 == 0`"
        correct: true
  - id: "tso-allows"
    type: "single"
    prompt: "The same store-buffering test runs on an x86-64 machine using plain (non-atomic, non-fenced) machine stores and loads. Can `r1 == 0 && r2 == 0` be observed, and why?"
    explanation: |-
      Every core buffers its stores in a private **store buffer** so that it need not wait for cache-line ownership before continuing. A later load to a different address can complete from the cache while the store is still buffered and invisible to other cores. Both threads can thus read the old 0 before either store drains. Intel's and AMD's manuals document this as the one reordering x86's TSO model permits: a later load may be reordered before an earlier store to a different location.

      "x86-64 is sequentially consistent" is the common misconception; TSO is slightly weaker than SC exactly here.

      "Reorders the two stores" is wrong: x86 keeps stores in order (FIFO store buffer); here each thread has only one store anyway.

      "Coherence makes it impossible" confuses coherence (agreement per location) with consistency (ordering across locations).
    options:
      - text: "No: x86-64 is sequentially consistent for plain accesses"
      - text: "Yes: stores wait in store buffers while loads proceed"
        correct: true
      - text: "Yes: x86-64 may reorder the two stores with each other"
      - text: "No: the cache-coherence protocol makes that result impossible"
  - id: "sb-fix"
    type: "single"
    prompt: "In .NET, what is the minimal change that rules out `r1 == 0 && r2 == 0` in the store-buffering test (`x = 1; r1 = y;` and `y = 1; r2 = x;`)?"
    explanation: |-
      The forbidden result needs a store followed by a load in the same thread to be reordered. Release writes (`Volatile.Write`) only order *earlier* accesses before the write; acquire reads (`Volatile.Read`) only order *later* accesses after the read. Neither stops a release store from being overtaken by a later acquire load, so release/acquire alone still permits (0, 0). A full fence (`Interlocked.MemoryBarrier()`, `mfence` or a `lock`-prefixed instruction on x86-64, `dmb ish` on Arm64) drains the store buffer before the load, restoring the sequentially consistent outcome. Making both accesses sequentially consistent atomics (C++ `memory_order_seq_cst`, Java `volatile`) has the same effect.

      "`Volatile.Write`" gives release semantics, which do not order a store with a later load.

      "`Volatile.Read`" gives acquire semantics, which have the same gap.

      "`volatile` locals" are not legal in C#, and locals are not shared anyway.
    options:
      - text: "Write `x` and `y` with `Volatile.Write`"
      - text: "Read `x` and `y` with `Volatile.Read` in both threads"
      - text: "A full fence between store and load in both threads"
        correct: true
      - text: "Declare `r1` and `r2` as `volatile` locals"
  - id: "sc-definition"
    type: "single"
    prompt: "Which statement matches Lamport's definition of sequential consistency?"
    explanation: |-
      Lamport (1979): a multiprocessor is sequentially consistent if "the result of any execution is the same as if the operations of all the processors were executed in some sequential order, and the operations of each individual processor appear in this sequence in the order specified by its program." It is the interleaving model programmers assume, and the one hardware and compilers weaken for performance.

      "Other threads' in any order" describes no useful model; programs could not communicate.

      "Real-time order of start times" is linearizability-like and is not what SC requires; SC allows any interleaving consistent with program order.

      "Directly to DRAM" confuses a consistency model with an implementation; SC machines can have caches.
    options:
      - text: "Each thread sees its own operations in program order, and other threads' in any order"
      - text: "All operations take effect in real-time order of their start times"
      - text: "Every memory access goes directly to DRAM without caching"
      - text: "Some single interleaving that respects program order"
        correct: true
  - id: "hoisted-stop-flag"
    type: "single"
    prompt: "In a Release build, this worker sometimes never stops after another thread sets `_stop = true`:\n\n```csharp\nprivate bool _stop;\nvoid Worker() { while (!_stop) { counter++; } }\n```\n\nWhat is the cause and fix?"
    explanation: |-
      Memory models constrain compilers as well as CPUs. Because `_stop` is a plain field and the loop body does not write it, the JIT may legally treat it as loop-invariant: load it once, keep it in a register, and spin forever. Hardware would deliver the new value within nanoseconds; the code simply never looks again. A volatile read (or a `volatile` field) forbids that optimization and gives the read acquire semantics. `CancellationToken` packages the same pattern.

      "Store sits forever in the store buffer" is false; store buffers drain in nanoseconds without fences.

      "Never receives the invalidation" is false; coherence always delivers it.

      "`bool` writes are not atomic" is false; a single byte write is atomic.
    options:
      - text: "The JIT may hoist the read of `_stop`; make it volatile"
        correct: true
      - text: "The store to `_stop` sits forever in the setter's store buffer; add a fence after the store"
      - text: "The worker's core never receives the cache invalidation; pin both threads to one core"
      - text: "`bool` writes are not atomic; use an `int` flag instead"
  - id: "tso-reorderings"
    type: "multiple"
    prompt: "Under the x86-64 (TSO) memory model, which statements about plain loads and stores are correct? Select all that apply."
    explanation: |-
      x86-64's ordering rules (Intel SDM Vol. 3, "Memory Ordering"; formalized as x86-TSO by Sewell and colleagues) allow exactly one reordering of ordinary accesses: store → later load to a different location. The second statement is store-to-load forwarding: a core reads its own pending store from the store buffer, so it can see its write earlier than other cores do.

      "Stores reordered" is forbidden: stores drain from the store buffer in program order.

      "Loads reordered" is forbidden in its observable effect: x86 may speculate loads early but replays them if the line changes, so loads appear in order.

      "Store before an earlier load" is forbidden: load → store order is preserved.
    options:
      - text: "A core can read its own buffered store early"
        correct: true
      - text: "Two stores may become visible to other cores in the opposite order"
      - text: "Two loads may be satisfied in the opposite order as observed by other cores"
      - text: "A store may become visible before an earlier load in the same thread completes"
      - text: "A load may pass an earlier store to another address"
        correct: true
---
## Learning objectives

- Define sequential consistency and enumerate the outcomes of a litmus test under it.
- Explain how store buffers produce the store→load reordering allowed by x86-TSO.
- Choose a full fence, not release/acquire, to forbid that reordering.
- Recognize compiler reordering and hoisting as part of the memory model.

## The invariant

**Sequential consistency (SC)**, defined by Lamport in 1979, is the model programmers intuitively assume: every execution behaves as some interleaving of the threads' operations, each thread's operations staying in program order. No mainstream CPU provides SC for ordinary accesses, because it would forbid the most valuable optimization in a core: the **store buffer**.

A store must own its cache line before it can update the cache, which may take a long time if another core holds the line. Instead of stalling, the core places the store in a private, in-order store buffer and continues. Later loads by the same core check the buffer first (**store-to-load forwarding**) and otherwise read the cache. Other cores see the store only when it drains. Consequence: a store followed by a load to a different address can appear reordered to other cores.

x86-64 permits only this reordering; its model is **total store order (TSO)** (Intel SDM Vol. 3; AMD APM Vol. 2; Sewell et al., "x86-TSO", CACM 2010). Arm64 and POWER are **weakly ordered**: they also let stores reorder with stores and loads with loads unless the program asks otherwise (next section).

**Fences** restore order. A **full fence** (`mfence` or any `lock`-prefixed instruction on x86-64, `dmb ish` on Arm64; `Interlocked.MemoryBarrier()` in .NET) waits until the store buffer drains before later loads proceed. Release and acquire operations are cheaper, but they do not forbid store→load reordering.

Compilers reorder too: they cache values in registers, hoist loads out of loops, and merge or eliminate stores, all legal for single-threaded code. Language memory models (C++, Java, .NET) define which reorderings are allowed for plain accesses, and atomics or `volatile` (in Java and C#) are how a program forbids them.

## Worked example

```csharp
static int x, y;

static (int r1, int r2) RunOnce()
{
    x = 0; y = 0;
    int r1 = -1, r2 = -1;
    var t1 = new Thread(() => { x = 1; /* Interlocked.MemoryBarrier(); */ r1 = y; });
    var t2 = new Thread(() => { y = 1; /* Interlocked.MemoryBarrier(); */ r2 = x; });
    t1.Start(); t2.Start(); t1.Join(); t2.Join();
    return (r1, r2);
}
```

| Model | Possible (r1, r2) | (0, 0)? |
|---|---|---|
| Sequential consistency | (0, 1), (1, 0), (1, 1) | no |
| x86-TSO, plain accesses | all four | yes: both stores still buffered |
| Either, with a full fence after each store | (0, 1), (1, 0), (1, 1) | no |

Thread start-up is so slow relative to the race window that a harness like this one rarely observes (0, 0); litmus-testing tools such as `herd7` and `litmus7` run the threads in tight, synchronized loops to see it. The JIT is also free to reorder these plain accesses, which is one more reason the fence is needed.

## Where this shows up today

As of November 2026, the formal models behind these rules are public and executable: the herd7 tool and its `.cat` models describe x86-TSO, Arm64 and other architectures, and the Arm Architecture Reference Manual specifies Arm's model formally. Developers moving services from x86-64 to Arm64 servers meet the difference between TSO and weak ordering in practice.

## Pitfalls checklist

- Assuming x86-64 is sequentially consistent for plain accesses.
- Using release/acquire where a store must be ordered before a later load.
- Polling plain fields in loops and relying on the JIT to re-read them.
- Treating cache coherence as a guarantee about ordering across different variables.

## Key takeaways

- SC means one interleaving that respects program order; real CPUs relax it.
- Store buffers let a later load overtake an earlier store; x86-TSO allows exactly this.
- Only a full fence (or seq-cst atomics) forbids store→load reordering.
- Compilers reorder and hoist plain accesses; use atomics or volatile accesses for shared flags.

## Sources

- Lamport, L., "How to Make a Multiprocessor Computer That Correctly Executes Multiprocess Programs", *IEEE Transactions on Computers* C-28(9), 1979.
- Sewell, P., Sarkar, S., Owens, S., Zappa Nardelli, F., and Myreen, M. O., "x86-TSO: A Rigorous and Usable Programmer's Model for x86 Multiprocessors", *CACM* 53(7), 2010.
- Intel, *Intel 64 and IA-32 Architectures Software Developer's Manual*, Vol. 3 (memory ordering).
- Sorin, D. J., Hill, M. D., and Wood, D. A., *A Primer on Memory Consistency and Cache Coherence*.
