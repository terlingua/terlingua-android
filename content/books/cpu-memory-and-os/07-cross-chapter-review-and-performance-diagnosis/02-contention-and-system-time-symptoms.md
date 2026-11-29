---
title: "Diagnosing Contention, False Sharing and System Time"
questions:
  - id: "futex-heavy-sys"
    type: "single"
    prompt: "A 32-thread service shows 40% system CPU time and poor scaling. A CPU profile attributes most kernel time to futex wait and wake paths, called from one `lock` statement around a shared dictionary. What is the mechanism, and what is the right first fix?"
    explanation: |-
      An uncontended futex-based lock never enters the kernel (Chapter 5). Kernel time in futex wait/wake therefore means threads are finding the lock held, sleeping, and being woken: contention. The system time is the cost of all those sleeps, wakes and context switches. Fixes act on contention itself: move work out of the critical section, shard the dictionary by key, or use a concurrent structure.

      "False sharing" happens in user space without any kernel involvement.

      "I/O system calls" would show `write`/`read`/`send` paths, not futex.

      "TLB shootdowns" appear as inter-processor interrupts and memory-unmapping paths.
    options:
      - text: "False sharing: pad the dictionary's entries to separate cache lines"
      - text: "Too many system calls for I/O: buffer the writes"
      - text: "TLB shootdowns: stop calling `munmap`"
      - text: "Lock contention; shorten or shard the critical section"
        correct: true
  - id: "amdahl-lock"
    type: "single"
    prompt: "Profiling shows that 5% of each request's work runs inside one global lock and the rest runs in parallel. Ignoring all other overheads, what is the best possible speedup on 32 cores compared with 1 core?"
    explanation: |-
      Amdahl's law: speedup = 1 / (s + (1 − s) / N), with serial fraction s = 0.05 and N = 32. 1 / (0.05 + 0.95 / 32) = 1 / (0.05 + 0.0297) = 1 / 0.0797 ≈ 12.5. A critical section that looks small caps scaling hard; real locks do worse, because contention adds handoff and wake-up costs on top (Chapter 5).

      "About 32×" ignores the serial part.

      "About 20×" is the limit with infinitely many cores (1 / 0.05), not with 32.

      "About 30.4×" counts only the parallel 95% (0.95 × 32).
    options:
      - text: "About 12.5×"
        correct: true
      - text: "About 32×"
      - text: "About 20×"
      - text: "About 30.4×"
  - id: "negative-scaling-no-locks"
    type: "single"
    prompt: "A parallel aggregation takes no locks and uses no atomics. Each thread updates its own entry in a small shared array of per-thread totals. Going from 1 to 8 threads makes it slower. `perf c2c` reports one cache line with heavy HITM traffic, written at offsets 0, 8, 16 and 24 by different threads. What is the diagnosis and fix?"
    explanation: |-
      No locks, per-thread variables, negative scaling and one hot line written at several distinct offsets by different threads is the signature of false sharing (Chapter 3): independent variables share a 64-byte line, so every write by one thread invalidates the line in the others. Accumulating in a local variable and storing once, or spacing the totals at least a line (or two) apart, removes it.

      "Lock contention" contradicts "no locks".

      "Bandwidth saturation" would plateau, not get worse, and would not concentrate on one line.

      "A data race; use `Interlocked`" misreads the case: each total has one writer, so there is no race, and atomics would keep the line bouncing.
    options:
      - text: "Lock contention inside the runtime; switch to a spinlock"
      - text: "False sharing; accumulate locally or pad"
        correct: true
      - text: "Memory bandwidth saturation; compress the input"
      - text: "A data race on the totals; wrap each update in `Interlocked.Add`"
  - id: "small-writes-sys-time"
    type: "single"
    prompt: "An exporter spends 70% of its CPU time in the kernel. `strace -c` shows about 3,000,000 `write` calls in 10 seconds, nearly all of 20 to 40 bytes, to one file. At roughly 1 µs per call including the mode switches, how much CPU per second do the calls cost, and what is the fix?"
    explanation: |-
      Calls per second = 3,000,000 / 10 = 300,000. CPU per second = 300,000 × 1 µs = 0.3 s, a third of a core spent entering and leaving the kernel for tiny payloads (Chapter 6). A user-space buffer (a `BufferedStream` or `StreamWriter` with a 64 KB buffer) turns about 2,000 records into one call, cutting the overhead by three orders of magnitude.

      "About 3 core-seconds" uses 10 µs per call.

      "`fsync` after each write" adds a device flush to every record and makes things far slower.

      "About 0.03" uses 0.1 µs per call and then dismisses the cause, contradicting the 70% kernel time.
    options:
      - text: "About 3 core-seconds per second; move the file to a faster disk"
      - text: "About 0.3 core-seconds per second; call `fsync` after each write to clear the backlog"
      - text: "About 0.3 core-s per s; buffer the output"
        correct: true
      - text: "About 0.03 core-seconds per second; the cost is elsewhere"
  - id: "cfs-throttling"
    type: "single"
    prompt: "A container has a CPU limit of 2 CPUs, enforced as a cgroup quota of 200 ms per 100 ms period. Its service runs 16 busy threads after a burst of traffic. Latency spikes are close to 90 ms, and `cpu.stat` shows `nr_throttled` rising. What is happening?"
    explanation: |-
      CFS bandwidth control gives the cgroup 200 ms of CPU time per 100 ms period, which averages to 2 CPUs, but it does not limit parallelism. Sixteen runnable threads burn 16 ms of quota per millisecond of wall time, so the 200 ms are gone after 200 / 16 = 12.5 ms, and then every thread is throttled until the next period begins, about 87.5 ms later. Requests caught in that window see near-90 ms stalls, and the throttling shows up as `nr_throttled` and `throttled_usec` in `cpu.stat`. Fixes: size thread pools to the quota, or raise or remove the limit.

      "Blocked on a lock" would show futex waits, not throttling counters.

      "Swapping" would show major faults and I/O, not `nr_throttled`.

      "GC pauses every period" would not be tied to the cgroup's 100 ms period or its throttling counters.
    options:
      - text: "The threads are blocked on a lock for 90 ms at a time"
      - text: "The host is swapping the container's memory"
      - text: "The garbage collector stops the process for 90 ms every period"
      - text: "16 threads spend the quota in 12.5 ms, then are throttled"
        correct: true
  - id: "false-sharing-or-locks"
    type: "multiple"
    prompt: "Which observations point to false sharing rather than lock contention? Select all that apply."
    explanation: |-
      False sharing (Chapter 3) is pure user-space cache-line ping-pong: no thread blocks, the kernel is not involved, and the evidence is in coherence events, HITMs on one line at distinct offsets. Negative scaling without any synchronization in the code is its classic signature.

      "Futex wait and wake time" means threads block on a contended lock (Chapter 5).

      "Many voluntary context switches" also mean blocking, as on a contended lock or I/O.

      "Threads blocked in the kernel" is off-CPU waiting, again contention or I/O, not false sharing.
    options:
      - text: "High CPU time in the kernel's futex wait and wake paths"
      - text: "`perf c2c` HITMs on one line at different offsets"
        correct: true
      - text: "Throughput falls with more threads, yet no locks"
        correct: true
      - text: "Many voluntary context switches per second"
      - text: "Threads frequently found blocked in the kernel by stack sampling"
---
## Learning objectives

- Separate lock contention, false sharing, system-call overhead and CPU throttling from their symptoms.
- Apply Amdahl's law to a serialized critical section.
- Quantify system-call and throttling costs from counters.
- Pick the first measurement for each hypothesis.

## The invariant

When adding threads stops helping, the cause is almost always one of four mechanisms, each with its own fingerprint:

| Mechanism | Where time goes | Fingerprint | Chapter |
|---|---|---|---|
| Lock contention | off-CPU waiting, kernel futex paths | voluntary switches, futex wait/wake, lock-contention counters | 5 |
| False or true sharing | user-mode stalls on coherence | HITMs on hot lines (`perf c2c`), negative scaling, no blocking | 3 |
| System-call overhead | kernel CPU time | high sys%, huge call counts of small calls | 6 |
| CPU quota throttling | runnable but not running | `nr_throttled`, latency spikes at period boundaries | 4 |

Amdahl's law bounds what any fix can achieve: with a serial fraction `s`, speedup on `N` cores is at most 1 / (s + (1 − s) / N), and never more than 1 / s. A critical section is a serial fraction.

The same symptom can come from different layers, so each hypothesis needs a confirming measurement rather than a guess. Rising system time, for example, means lock contention only if the kernel time sits in futex paths; if it sits in `write`, `read` or `sendmsg`, the program is making too many small system calls; if it sits in page-fault or memory-unmapping paths, the cause is memory management. Likewise, poor scaling with no kernel time at all points to coherence traffic: either true sharing of a hot variable, which needs an algorithmic change such as striping, or false sharing, which needs only a layout change. Throttling is the odd one out: the threads are runnable and want CPU, but the cgroup has spent its quota, so neither user nor kernel profiles show the missing time; only the cgroup's own counters do.

The order of investigation follows from the table: check whether threads are running or waiting (on-CPU versus off-CPU), then whether running time is in user or kernel mode, then which hardware or kernel events dominate.

## Worked example

```bash
pidstat -u -w -p $PID 1                 # %usr, %system, cswch/s, nvcswch/s
perf top -p $PID                        # kernel futex paths? user hot loops?
perf c2c record -p $PID -- sleep 10 && perf c2c report --stdio
cat /sys/fs/cgroup/cpu.max /sys/fs/cgroup/cpu.stat   # quota/period, nr_throttled, throttled_usec
dotnet-counters monitor -p $PID System.Runtime        # includes Monitor lock contention count
```

| Case | Arithmetic | Result |
|---|---|---|
| 5% serial on 32 cores | 1 / (0.05 + 0.95 / 32) | ≈ 12.5× maximum |
| 3,000,000 writes in 10 s at 1 µs | 300,000 calls/s × 1 µs | 0.3 core-seconds per second |
| 16 busy threads, 200 ms quota per 100 ms | 200 / 16 | quota gone after 12.5 ms; throttled ≈ 87.5 ms |

## Where this shows up today

As of November 2026, cgroup v2 CPU limits (`cpu.max`) are how Kubernetes enforces container CPU limits on current Linux distributions, and throttling from oversized thread pools under small quotas is a common source of unexplained tail latency. The .NET runtime reports lock contention through `dotnet-counters`, and `perf c2c` remains the standard Linux tool for coherence hotspots.

## Pitfalls checklist

- Treating every scaling problem as "need more cores".
- Fixing false sharing with locks or atomics, or contention with padding.
- Reading system CPU time as "the kernel is slow" rather than counting calls.
- Running thread pools sized for the host inside a small CPU quota.

## Key takeaways

- Decide first whether threads are waiting, running in the kernel, or running in user space.
- Futex time means lock contention; HITMs without blocking mean false sharing.
- Amdahl's law caps the benefit of parallelism around any serialized section.
- CPU quotas limit time, not parallelism; many threads exhaust them early in each period.

## Sources

- Amdahl, G. M., "Validity of the Single Processor Approach to Achieving Large Scale Computing Capabilities", AFIPS 1967.
- Linux man-pages: `perf-c2c(1)`, `pidstat(1)`, `futex(2)`.
- Linux kernel documentation, *CFS Bandwidth Control* (scheduler/sched-bwc) and *Control Group v2* (cpu controller).
- Gregg, B., *Systems Performance: Enterprise and the Cloud*, 2nd ed. (off-CPU analysis, USE method).
