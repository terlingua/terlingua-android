---
title: "MESI and Cache-Line Ownership"
questions:
  - id: "two-readers-state"
    type: "single"
    prompt: "Under MESI, core A reads variable `x`; no other cache holds its line, so A gets it. Then core B reads `x`. What are the states of the line in A's and B's caches afterwards?"
    explanation: |-
      MESI tracks each line as Modified, Exclusive, Shared or Invalid. A's first read finds no other copy, so A takes the line in Exclusive (clean, sole copy). B's read is then observed by A (through snooping or the directory), and A must give up exclusivity: both copies become Shared, clean and read-only. Either core may now read without any coherence traffic.

      "Exclusive in A, Shared in B" is impossible: Exclusive and Shared copies of one line cannot coexist.

      "Exclusive in A, Invalid in B" ignores B's read; B now holds a valid copy.

      "Modified in A" would require A to have written the line; nobody wrote.
    options:
      - text: "Shared in A and Shared in B"
        correct: true
      - text: "Exclusive in A and Shared in B"
      - text: "Exclusive in A and Invalid in B"
      - text: "Modified in A and Shared in B"
  - id: "write-after-share"
    type: "single"
    prompt: "Continuing from both caches holding `x`'s line in the Shared state, core A writes to `x`. What happens?"
    explanation: |-
      A Shared line is read-only. To write, A needs ownership: it broadcasts (or asks the directory for) an invalidation, waits until every other copy is gone, and then writes, leaving its copy Modified (dirty, sole copy). B's copy is Invalid, so B's next read of `x` misses and must fetch the new data from A. MESI is an invalidate protocol: writers remove other copies rather than pushing updates to them.

      "Both stay Shared" would let B keep reading the old value forever, breaking coherence.

      "B is updated in place" describes an update protocol, which mainstream CPU caches do not use.

      "Write the line back to DRAM first" is unnecessary: the line is clean, and a Modified line is written back only when evicted or when another core needs it.
    options:
      - text: "A writes immediately; both copies stay Shared and B sees the new value"
      - text: "A sends an invalidation; B's copy becomes Invalid and A's becomes Modified"
        correct: true
      - text: "A's copy becomes Modified and B's copy is updated in place to the new value"
      - text: "A must write the line back to DRAM before it is allowed to modify it"
  - id: "moesi-owned"
    type: "single"
    prompt: "MOESI adds an Owned state to MESI. What does it allow that plain MESI does not?"
    explanation: |-
      In MESI, when core B reads a line that core A holds Modified, the dirty data must be written back to memory (or memory must be updated) as the line drops to Shared. In MOESI, A moves to Owned instead: it keeps the only up-to-date dirty copy, supplies it to readers, which hold it Shared, and remains responsible for the eventual write-back. This saves memory bandwidth when dirty data is read by other cores.

      "Two Modified copies at once" would allow two writers with different values, breaking coherence in any protocol.

      "Write a Shared line without invalidations" is still forbidden in MOESI: even the Owned copy must invalidate the Shared copies before it is written again.

      "Cached without being stored in DRAM" is not a feature: every line has a home address in memory.
    options:
      - text: "Two cores can hold the same line in the Modified state at once"
      - text: "A core can write to a Shared line without sending invalidations"
      - text: "Dirty lines can be shared without a write-back"
        correct: true
      - text: "A line can be cached without being stored in DRAM at all"
  - id: "ping-pong-cost"
    type: "single"
    prompt: "Two threads on different cores take turns incrementing one shared counter, 1,000,000 increments each, strictly alternating. Assume every increment must pull the line from the other core and that each transfer costs about 50 ns. Roughly how long does the coherence traffic take?"
    explanation: |-
      Each increment needs the line in Modified state on the incrementing core. Because the threads alternate, every increment finds the line on the other core: 2 × 1,000,000 = 2,000,000 ownership transfers. At about 50 ns each: 2,000,000 × 50 ns = 0.1 s = 100 ms. The same 2,000,000 increments on one core, hitting L1, would take a few milliseconds at most. Core-to-core transfer latency is hardware-dependent (typically tens of ns within a die, more across dies or sockets).

      "About 50 ms" counts only one thread's increments.

      "About 2 ms" charges about 1 ns per increment, the cost of an L1 hit, ignoring the transfers.

      "About 1 s" uses 500 ns per transfer, closer to a slow cross-socket worst case than the stated 50 ns.
    options:
      - text: "About 50 ms"
      - text: "About 2 ms"
      - text: "About 1 s"
      - text: "About 100 ms"
        correct: true
  - id: "global-counter-scaling"
    type: "single"
    prompt: "A web server calls `Interlocked.Increment(ref _requests)` on one static field for every request. Throughput stops improving beyond about 8 cores, and profiling shows most time on that instruction. What is the best fix?"
    explanation: |-
      The atomic increment is correct, but every core writes the same cache line, so the line migrates from core to core in Modified state; throughput is bounded by how fast one line can bounce, no matter how many cores you add. Striping the counter (one slot per core or thread, padded to separate lines) makes each increment hit a line that stays in its own core's cache. Reads, which are rare, sum the slots. .NET's `ThreadPool` and many metrics libraries use this pattern.

      "`_requests++`" removes atomicity and loses updates, and it still writes the same shared line.

      "`volatile`" does not keep a value in a register (it does the opposite) and does nothing about the line bouncing.

      "A `lock`" adds a lock word that itself bounces between cores, plus blocking.
    options:
      - text: "Per-core counters on separate lines, summed on read"
        correct: true
      - text: "Replace `Interlocked.Increment` with `_requests++` to avoid the lock prefix"
      - text: "Mark `_requests` as `volatile` so the CPU keeps it cached in a register between requests"
      - text: "Wrap the increment in a `lock` statement to serialize it fairly"
  - id: "what-invalidates"
    type: "multiple"
    prompt: "Core B holds a cache line in the Shared state. Under MESI, which events cause B's copy to become Invalid? Select all that apply."
    explanation: |-
      Coherence works on whole lines. Any write by another core, plain or atomic, requires that core to own the line exclusively, which invalidates every other copy, including B's, even if B only cares about different bytes in the line. An atomic read-modify-write is a write for this purpose.

      "Core A reads the same line" leaves both copies Shared; reads never invalidate.

      "Core B reads again" is a hit in B's own cache.

      "A different line in the same page" has no effect on B's line; pages matter for translation, not for coherence.
    options:
      - text: "Core A reads the same line"
      - text: "Core B reads the line again"
      - text: "Core A writes to any byte of that line"
        correct: true
      - text: "Core A does an atomic update of a variable in that line"
        correct: true
      - text: "Core A writes to a different line in the same 4 KB page of memory"
---
## Learning objectives

- Trace MESI state transitions for reads and writes from several cores.
- Explain read-for-ownership and why writes need exclusive access to a whole line.
- Estimate the cost of a line bouncing between cores.
- Replace a single hot shared counter with per-core counters.

## The invariant

Each core has private caches, yet all cores must agree on the value of every memory location. **Cache coherence** protocols guarantee that, for any single line, all cores observe writes in one order and no core reads a stale value once a newer write is visible. Mainstream CPUs use **invalidation-based** protocols in the MESI family, tracked per cache line (Hennessy and Patterson; Sorin, Hill and Wood):

| State | Meaning | May read? | May write? |
|---|---|---|---|
| Modified | Only copy, dirty | yes | yes |
| Exclusive | Only copy, clean | yes | yes (silently becomes M) |
| Shared | One of several clean copies | yes | no: must invalidate others first |
| Invalid | Not present | no | no |

A write to a line the core does not own triggers a **read-for-ownership (RFO)**: the core fetches the whole line (it needs the other 56 bytes) and invalidates all other copies before writing. MOESI adds **Owned** (dirty but shared, so dirty data can be served to readers without a write-back) and Intel's MESIF adds **Forward** (which Shared copy answers requests).

The performance consequence: reading shared data scales, because many cores can hold Shared copies. **Writing** shared data does not: only one core can own a line at a time, so a line written by several cores **ping-pongs** between them, each transfer costing a core-to-core round trip (typically tens of nanoseconds within a die, more across dies and sockets; hardware-dependent). Atomic instructions do not avoid this, because each atomic operation must own the line.

## Worked example

Two threads alternately increment one counter, 1,000,000 times each:

```csharp
static long _shared;                          // one line, written by both threads

static void Worker()
{
    for (int i = 0; i < 1_000_000; i++)
        Interlocked.Increment(ref _shared);   // lock xadd on x64, LDADD or LL/SC on Arm64
}
```

| Case | Line transfers | Estimate |
|---|---|---|
| Strict alternation, 50 ns per transfer | 2 × 1,000,000 = 2,000,000 | ≈ 100 ms |
| Same 2,000,000 increments on one core | 0 | ≈ 2 ms or less |

In practice threads do not alternate perfectly, so a core often does several increments in a row before losing the line, but the shape holds: the shared line, not the arithmetic, sets the speed. The fix is to stop sharing the written data: per-thread or per-core counters on separate lines, combined when someone reads the total.

## Where this shows up today

As of November 2026, server processors with dozens to hundreds of cores make a single hot written line one of the most common scalability ceilings. Runtimes respond with striped counters: Java's `LongAdder` stripes a counter across cells, the .NET thread pool gives each worker its own local queue to the same end, and Linux uses per-CPU counters for kernel statistics.

## Pitfalls checklist

- Assuming atomic instructions are cheap because they are "one instruction".
- Keeping global request, error or byte counters as a single shared field on hot paths.
- Treating reads and writes of shared data as equally scalable.
- Measuring contention on a small machine and extrapolating to a many-core server.

## Key takeaways

- Coherence is per line; many readers can share, only one writer can own.
- A write to a shared line invalidates every other copy, and the next reader must fetch it again.
- A line written by several cores ping-pongs, and atomics do not avoid the transfer.
- Split hot written data per core or per thread and combine on read.

## Sources

- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (snooping and directory coherence).
- Sorin, D. J., Hill, M. D., and Wood, D. A., *A Primer on Memory Consistency and Cache Coherence* (Morgan & Claypool).
- Intel, *Intel 64 and IA-32 Architectures Software Developer's Manual*, Vol. 3 (cache control and MESI).
- AMD, *AMD64 Architecture Programmer's Manual*, Vol. 2 (MOESI).
