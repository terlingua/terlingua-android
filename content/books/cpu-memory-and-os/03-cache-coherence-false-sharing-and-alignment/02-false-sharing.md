---
title: "False Sharing"
questions:
  - id: "which-share-a-line"
    type: "single"
    prompt: "A `long[] counters` (8 bytes per element) starts exactly on a 64-byte line boundary. Four threads update `counters[0]`, `counters[1]`, `counters[8]` and `counters[9]` respectively. Which threads share a cache line?"
    explanation: |-
      A 64-byte line holds 64 / 8 = 8 longs. With the array starting on a line boundary, element `i` is in line `i / 8` (integer division): indices 0 and 1 → line 0, indices 8 and 9 → line 1. So two pairs of threads each fight over one line, while the pairs do not interfere with each other.

      "All four share one line" assumes the 80-byte span fits in one line; it covers two.

      "None share" is the false-sharing misconception: coherence works per line, not per element.

      "1 and 8 share a line" uses thread order instead of addresses; index 1 is in line 0 and index 8 in line 1.
    options:
      - text: "All four share one line, because the array is only 80 bytes"
      - text: "The threads on indices 0 and 1 share one line; those on 8 and 9 share another"
        correct: true
      - text: "None share a line, because each thread writes a different element"
      - text: "Indices 1 and 8 share a line, because they are adjacent in thread order"
  - id: "per-thread-counts-bug"
    type: "single"
    prompt: "Eight threads each count matches in their own slice of the input:\n\n```csharp\nvar counts = new long[8];\nParallel.For(0, 8, t =>\n{\n    foreach (var item in Slice(t))\n        if (Matches(item)) counts[t]++;\n});\n```\n\nThe parallel version is slower than a single-threaded loop. Why?"
    explanation: |-
      Each thread writes a different element, so there is no data race and the totals are correct, but the eight longs occupy 64 bytes (plus the array header before them), one or two cache lines. Every `counts[t]++` is a write, so the writing core must own the line, invalidating the other cores' copies. The line ping-pongs on nearly every increment: false sharing. The fix is to count in a local variable and store it once at the end, or to space the slots at least a line apart.

      "Not atomic, so the loop retries" is wrong: each slot has a single writer, so there is no race, and nothing retries.

      "Runs one after another" is not how `Parallel.For` behaves on a multi-core machine; it uses several worker threads.

      "Bounds checks dominate" mistakes a cheap, predictable compare for the bottleneck; it cannot make the parallel loop slower than the sequential one.
    options:
      - text: "`counts[t]++` is not atomic, so the results are wrong and the loop retries until they match"
      - text: "`Parallel.For` runs the eight bodies one after another on one thread"
      - text: "The eight counters share one or two cache lines"
        correct: true
      - text: "Bounds checks on `counts[t]` dominate the loop"
  - id: "padding-stride"
    type: "single"
    prompt: "To remove false sharing, per-thread `long` counters are stored at indices `t * stride` in one array. To be safe on CPUs whose adjacent-line prefetcher pairs lines, you want each counter 128 bytes from the next. What `stride` do you need, and how long must the array be for 32 threads?"
    explanation: |-
      Stride in elements = desired spacing / element size = 128 / 8 = 16. Thread `t` uses index `16t`, so the highest used index for 32 threads is 31 × 16 = 496 and the array must hold at least 32 × 16 = 512 elements (4 KB). Because a managed array's data does not start on a line boundary, a little extra padding before the first slot is also wise.

      "`stride` = 8, length 256" gives 64-byte spacing, one line per counter, which works on many CPUs but not the 128-byte spacing asked for.

      "`stride` = 128" uses bytes as if they were elements, spacing counters 1 KB apart.

      "`stride` = 2" spaces them 16 bytes apart, so four counters still share each line.
    options:
      - text: "`stride` = 8, array length 256"
      - text: "`stride` = 128, array length 4,096"
      - text: "`stride` = 2, array length 64"
      - text: "`stride` = 16, array length 512"
        correct: true
  - id: "true-versus-false"
    type: "single"
    prompt: "Which situation is *false* sharing rather than true sharing?"
    explanation: |-
      True sharing means threads actually communicate through the same variable, so the line transfer is inherent and only an algorithm change can remove it. False sharing means the threads use different variables that merely land in the same line; the transfers are an artifact of layout and disappear when the variables are moved to separate lines.

      "The same `Interlocked` counter" is true sharing: both threads must write that one variable.

      "A flag that another thread polls" is true sharing too, and it is the purpose of the flag.

      "Many readers, no writers" is not a problem at all: all copies stay Shared and nothing moves.
    options:
      - text: "Two threads update their own fields, which share a line"
        correct: true
      - text: "Two threads both increment the same `Interlocked` counter"
      - text: "One thread writes a flag that another thread polls"
      - text: "Many threads read the same configuration object without writing it"
  - id: "local-accumulate"
    type: "single"
    prompt: "A worker loop updates a field of a shared results object one million times per task: `results.Totals[workerId] += value;`. Which change removes the false sharing with the least code?"
    explanation: |-
      A local variable lives in a register or on the thread's own stack, so a million updates touch no shared line. Writing the result once at the end costs one line transfer per task instead of one per update. This is usually simpler and faster than padding, and the same idea underlies `Parallel.For` overloads with thread-local state.

      "`Interlocked.Add`" keeps every update on the shared line and adds an atomic operation's cost.

      "`volatile`" forces each update to memory with ordering constraints; the line still bounces.

      "`Thread.Yield()`" adds a scheduler call per update and does nothing about where the data lives.
    options:
      - text: "Use `Interlocked.Add` for each update so that the cores coordinate their writes"
      - text: "Sum into a local, then write `Totals[workerId]` once"
        correct: true
      - text: "Declare `Totals` as `volatile`"
      - text: "Call `Thread.Yield()` after every update"
  - id: "detect-false-sharing"
    type: "single"
    prompt: "On a Linux server you suspect false sharing in a multithreaded service. Which tool is designed to report the cache lines with the most cross-core contention, together with the code and data offsets that touch them?"
    explanation: |-
      `perf c2c` ("cache to cache") samples loads and stores with the CPU's precise memory-event facilities and ranks cache lines by HITM events: loads that hit a line held Modified in another core's cache. Its report lists the hottest lines, the offsets within each line that are read and written, and the instructions and threads involved, which is exactly the evidence that two independent fields share a line. As of November 2026 it is documented in the `perf-c2c(1)` man page and in the Linux kernel's false-sharing guide; on Intel it relies on load-latency and precise store events, and Arm support uses SPE.

      "`strace -c`" counts system calls; false sharing happens entirely in user-space memory accesses.

      "`top -H`" shows that threads are busy, not why.

      "`vmstat 1`" reports paging and memory totals, not cache-line traffic.
    options:
      - text: "`strace -c`, which counts system calls per thread"
      - text: "`top -H`, which shows CPU time per thread"
      - text: "`perf c2c record` followed by `perf c2c report`"
        correct: true
      - text: "`vmstat 1`, which shows memory and swap activity per second"
---
## Learning objectives

- Map array indices and fields to cache lines and spot variables that share one.
- Distinguish false sharing from true sharing.
- Remove false sharing with local accumulation or padding, and size the padding.
- Detect false sharing with hardware-event tools rather than guesswork.

## The invariant

Coherence is enforced per **cache line**, not per variable. When two threads write **different** variables that happen to sit in the **same** line, each write still needs exclusive ownership of the whole line, so the line ping-pongs between cores exactly as if the threads were fighting over one variable. This is **false sharing**: the program is correct, there is no data race, and it runs as if it were heavily contended.

True sharing (two threads really writing the same variable) can only be fixed by changing the algorithm. False sharing is a **layout** problem, fixed by moving the variables apart:

1. **Accumulate locally** and publish once. Usually the simplest fix.
2. **Pad** each independently written variable to its own line (or two lines, for CPUs whose adjacent-line prefetcher fetches lines in 128-byte pairs).
3. **Group by writer**: put all fields written by one thread together, away from fields written by others.

Managed runtimes complicate the arithmetic. A .NET array's elements start after the object header and length (16 bytes into the object on 64-bit), and objects are aligned to 8 bytes, not 64, so element `i` of a `long[]` is not guaranteed to begin a line even when `i` is a multiple of 8. Padding should therefore leave a full line of slack.

## Worked example

```csharp
// False sharing: 4 counters in 32 bytes, all in one or two lines.
var shared = new long[4];

// Fixed by padding: slot t at index t * 16 (128 bytes apart), plus slack before slot 0.
const int Stride = 16;
var padded = new long[(4 + 1) * Stride];
ref long Slot(int t) => ref padded[(t + 1) * Stride];

// Fixed by local accumulation: no shared writes inside the loop.
Parallel.For(0, 4, t =>
{
    long local = 0;
    foreach (var item in Slice(t)) if (Matches(item)) local++;
    shared[t] = local;                       // one write per task
});
```

The padded array uses 5 × 16 × 8 = 640 bytes for 4 counters instead of 32, a small price. As a measured example (C, gcc -O2, two threads pinned to two vCPUs of a KVM guest on an Intel Xeon at 2.1 GHz, each doing 50 million relaxed atomic increments): counters in the same line took 1.35 to 1.45 s, counters 128 bytes apart 0.29 to 0.39 s, a 3.6× to 5.0× slowdown. The factor depends on core count, topology and how often the variables are written, so treat it as hardware-dependent.

```bash
perf c2c record -g -- ./service --duration 30
perf c2c report --stdio | less      # hottest lines, offsets, code and threads
```

## Where this shows up today

As of November 2026, `perf c2c` (documented in `perf-c2c(1)` and in the Linux kernel's false-sharing guide) is the standard Linux tool: it ranks lines by HITM events, loads that hit a line modified in another core. Libraries encode padding defaults per platform: C++17's `std::hardware_destructive_interference_size`, Rust's `crossbeam_utils::CachePadded` (128 bytes on x86-64 and Arm64) and Java's internal `@Contended` annotation.

## Pitfalls checklist

- Giving each thread "its own slot" in a small shared array and expecting independence.
- Padding to 64 bytes without accounting for array headers or 128-byte prefetch pairing.
- Using `Interlocked` or `volatile` to "fix" a layout problem.
- Diagnosing false sharing from CPU utilization alone instead of HITM counters.

## Key takeaways

- Coherence is per line: different variables in one line contend as if they were one.
- False sharing is correct but slow; it is fixed by layout, not by synchronization.
- Accumulate locally, or pad written fields to separate lines with slack.
- Confirm with hardware events (`perf c2c`) before and after the fix.

## Sources

- Drepper, U., "What Every Programmer Should Know About Memory" (2007), section on multi-processor support and false sharing.
- Linux man-pages: `perf-c2c(1)`.
- Linux kernel documentation, *False Sharing* (kernel-hacking/false-sharing).
- ISO C++17, `[hardware.interference]`; crossbeam-utils documentation for `CachePadded`.
