---
title: "Diagnosing Durability Loss and Tail-Latency Incidents"
questions:
  - id: "lost-acks-power-cut"
    type: "single"
    prompt: "After a data-center power cut, a queue service lost the last few seconds of messages that it had acknowledged to producers. Its code writes each message with `FileStream.Write` followed by `Flush()` before acknowledging. What is the mechanism?"
    explanation: |-
      Each layer has its own buffer (Chapter 6): `Write` fills the `FileStream` buffer, `Flush()` issues `write` into the kernel's page cache, and only `Flush(true)` (`fsync`) forces the data, and a device-cache flush, to stable storage. The kernel writes dirty pages back after a few seconds, which matches losing "the last few seconds". The fix is to acknowledge only after a successful `fsync`, ideally with group commit to keep throughput.

      "Store buffers" hold nanoseconds of stores; they drain long before seconds of data could accumulate.

      "Data in L3" confuses CPU caches with the page cache; L3 is tens of megabytes and coherent with memory, not a write-back layer for files.

      "Producers retried and overwrote" would duplicate or replace messages, not make acknowledged ones vanish only after a power cut.
    options:
      - text: "`Flush()` stopped at the page cache; no `fsync`"
        correct: true
      - text: "The CPU's store buffers were not drained before the power cut"
      - text: "The messages were in the L3 cache, which is volatile"
      - text: "The producers retried and overwrote the acknowledged messages"
  - id: "fsync-throughput-ceiling"
    type: "single"
    prompt: "A ledger service performs one `fsync` per transaction before replying. Each `fsync` on its volume takes about 2 ms. Throughput plateaus near 480 transactions per second no matter how many client threads are added. What is the ceiling, and what is the standard fix?"
    explanation: |-
      If every transaction waits for its own flush and flushes are serialized, throughput ≤ 1 / flush latency = 1 / 0.002 s = 500 per second; 480 is that ceiling minus overhead. More threads only queue behind the same device. Group commit (Chapter 6) lets transactions that arrive while one `fsync` is in flight share the next one: with 50 transactions per flush, the same device supports about 25,000 durable commits per second.

      "About 5,000" uses 0.2 ms per flush.

      "Switch to `fflush`" gives up durability; it only reaches the page cache.

      "About 50" uses 20 ms per flush and contradicts the observed 480.
    options:
      - text: "About 5,000 commits per second; the plateau must be lock contention"
      - text: "About 500/s; use group commit"
        correct: true
      - text: "About 500 commits per second; switch to `fflush` to avoid the device"
      - text: "About 50 commits per second; the service is already faster than its hardware allows"
  - id: "mmap-config-empty"
    type: "single"
    prompt: "A daemon writes its new state into a `MAP_SHARED` memory mapping of `state.tmp`, then calls `rename(\"state.tmp\", \"state\")` and `fsync` on the directory. After a power cut, `state` exists but contains zeros. What was missing?"
    explanation: |-
      Stores to a `MAP_SHARED` mapping dirty page-cache pages (Chapter 4), exactly like `write`; they reach the disk only at writeback or when the program forces them with `msync(MS_SYNC)` or `fsync`. The directory `fsync` made the rename durable, so after the crash `state` names the new file, but its data had not been written: the crash-safe replacement recipe (Chapter 6) requires the file's data to be durable *before* the rename.

      "`munmap` writes the pages to disk" is false; unmapping leaves dirty pages in the page cache for later writeback.

      "`MAP_PRIVATE` writes through" is backwards; private mappings never reach the file.

      "A second directory `fsync`" repeats a step that already succeeded and does nothing for the file's data.
    options:
      - text: "Calling `munmap`, which writes the pages to disk"
      - text: "Using `MAP_PRIVATE`, which writes through to the file immediately"
      - text: "`msync(MS_SYNC)` or `fsync` before the rename"
        correct: true
      - text: "A second `fsync` of the directory after the first"
  - id: "thp-latency-spikes"
    type: "single"
    prompt: "After a kernel upgrade changed the transparent-hugepage setting to `always`, a latency-critical service with a large, fragmented heap shows p99 spikes of tens of milliseconds and higher memory use. CPU profiles during spikes show time in page-fault handling and memory compaction. What is the likely cause and first fix?"
    explanation: |-
      With THP `always`, a page fault in an eligible region may try to allocate a 2 MB page; if physical memory is fragmented, the kernel may reclaim and compact memory synchronously first, stalling the faulting thread, and sparsely used heaps get backed by whole 2 MB pages (Chapter 4). Both effects match the symptoms. `madvise` mode keeps the benefit for regions that ask for it; compaction stalls can be confirmed in `/proc/vmstat` (`compact_stall`, `thp_fault_alloc`, `thp_fault_fallback`).

      "Huge pages increase TLB misses" is backwards; they reduce them, and TLBs cannot be disabled.

      "The GC cannot handle 2 MB pages" is not the mechanism; the stalls are in the kernel's fault path.

      "Pin all threads to core 0" would serialize the service and does nothing about compaction.
    options:
      - text: "Huge pages increase TLB misses; disable the TLB"
      - text: "The garbage collector cannot handle 2 MB pages; switch to a different GC"
      - text: "The new kernel has a slower scheduler; pin all threads to core 0"
      - text: "THP compaction stalls and bloat; switch to `madvise`"
        correct: true
  - id: "fork-snapshot-pause"
    type: "single"
    prompt: "A cache holding 128 GiB of resident data in 4 KiB pages forks a child every hour to write a snapshot. Assume page-table entries are 8 bytes and the kernel copies and write-protects them at about 2 GB/s. Roughly how long is the parent paused in `fork()`, and what would shrink the pause most?"
    explanation: |-
      `fork()` shares data copy-on-write but copies page tables (Chapter 4). Entries: 128 GiB / 4 KiB = 33,554,432; × 8 bytes = 256 MiB of tables. At about 2 GB/s: 268,435,456 / 2 × 10^9 ≈ 0.134 s, roughly 130 ms during which the parent cannot serve requests, followed by extra copy-on-write faults. With 2 MiB pages the tables are 512 times smaller (about 0.5 MiB), so the pause almost disappears; a snapshot design that does not fork avoids it entirely.

      "About 64 s, copies all data" is the eager-copy misconception.

      "About 130 µs" slips a factor of 1,000.

      "Adding cores" does not speed up the single-threaded table copy in the parent.
    options:
      - text: "About 130 ms; use 2 MiB pages"
        correct: true
      - text: "About 64 s; it copies all 128 GiB of data"
      - text: "About 130 µs; it is negligible"
      - text: "About 130 ms; adding more CPU cores to the machine"
  - id: "sync-replica-latency"
    type: "multiple"
    prompt: "A database commits locally with an `fsync` of about 0.5 ms and synchronously replicates each commit to a standby in a region 3,000 km away by fiber. Commit latency is about 35 ms at p50. Which components explain most of that latency? Select all that apply."
    explanation: |-
      Light in fiber covers about 200,000 km/s, so a 3,000 km path costs at least 2 × 3,000 / 200,000 s = 30 ms per round trip (Chapter 1), before routing detours and queuing. The standby must make the record durable (its own `fsync`, Chapter 6) before acknowledging, adding about a millisecond, and the primary's local `fsync` adds about 0.5 ms. Together they explain about 32 ms of the 35.

      "Cache misses" cost about 100 ns each; it would take hundreds of thousands per commit to matter.

      "TLB misses" are tens to hundreds of nanoseconds, the same orders of magnitude too small.

      "Branch mispredictions" cost a few nanoseconds each.
    options:
      - text: "Last-level-cache misses on the primary's commit path"
      - text: "TLB misses during log-record serialization"
      - text: "The round trip to the standby, at least 30 ms"
        correct: true
      - text: "The standby's durable write before acking"
        correct: true
      - text: "Branch mispredictions in the commit code"
---
## Learning objectives

- Trace acknowledged-data loss to the buffer layer the data never left.
- Bound durable throughput by flush latency and apply group commit.
- Diagnose latency spikes from huge-page compaction and from forking large processes.
- Decompose cross-region commit latency into physics and storage terms.

## The invariant

Incidents involving data loss and tail latency are usually one of the book's invariants violated at scale. Three questions resolve most of them:

1. **Which layer held the data when the failure happened?** Program buffer, page cache (via `write`, `Flush()` or a shared mapping), device cache, or stable media (Chapter 6). Data is only as safe as the lowest layer it was forced through, and only `fsync`/`fdatasync`/`msync(MS_SYNC)`, followed by a directory `fsync` for new names, cross the last boundaries.
2. **What does the slowest serial step cost?** Flushes bound durable commit rates; speed-of-light round trips bound replication latency (Chapter 1). No amount of CPU optimization moves these floors; batching (group commit) and placement (nearby replicas, asynchronous replication) do.
3. **Which kernel mechanism scales with memory size?** Page-table copies in `fork`, compaction for huge pages, TLB shootdowns and page faults all grow with the number of pages a process maps (Chapter 4). Large-memory services hit them as periodic pauses.

For durability incidents, reconstruct the exact sequence of calls the program made for one acknowledged write, then mark the last call that crossed each boundary. If no call crossed from page cache to device before the acknowledgment, data loss on power failure is expected behavior, not a mystery, and the fix is in the protocol, not the hardware. For latency incidents, line up the spikes with periodic events: snapshot forks, checkpoints, log rotations, cron jobs, and the kernel's own background work. A spike that repeats with the period of a snapshot or a cgroup quota usually names its cause; one that tracks memory growth points to page-table, compaction or fault costs that grow with the number of mapped pages.

## Worked example

| Incident | Arithmetic | Conclusion |
|---|---|---|
| One `fsync` of 2 ms per commit | 1 / 0.002 s | ≤ 500 commits/s; group commit lifts the ceiling |
| `fork` of 128 GiB in 4 KiB pages | 33,554,432 PTEs × 8 B = 256 MiB at ~2 GB/s | ≈ 134 ms pause |
| Synchronous replica 3,000 km away | 2 × 3,000 / 200,000 s | ≥ 30 ms per commit |

```bash
grep -E 'compact_stall|thp_fault_alloc|thp_fault_fallback' /proc/vmstat
cat /sys/kernel/mm/transparent_hugepage/enabled
perf trace -s -e fsync,fdatasync,msync -p $PID     # durability calls and their latency
fio --name=flush --rw=write --bs=4k --size=64m --fsync=1   # measure your device's flush latency
```

## Where this shows up today

As of November 2026, cloud databases expose these trade-offs as configuration: synchronous versus asynchronous replicas, zone versus region placement, and commit batching. The Linux kernel's transparent-hugepage guide still documents `always`, `madvise` and `never`, with compaction controls under `/sys/kernel/mm/transparent_hugepage/defrag`; many latency-sensitive deployments choose `madvise`.

## Pitfalls checklist

- Acknowledging writes that have only reached the page cache.
- Adding client threads to a service whose ceiling is one flush per commit.
- Forking a very large process on a latency-critical path.
- Expecting synchronous cross-region replication to cost single-digit milliseconds.

## Key takeaways

- Data is only as durable as the lowest layer it was explicitly flushed to.
- Flush latency and the speed of light set hard floors; batching and placement move around them.
- Kernel work proportional to mapped pages shows up as pauses in large-memory services.
- Convert every hypothesis into arithmetic before acting on it.

## Sources

- Linux man-pages: `fsync(2)`, `msync(2)`, `fork(2)`, `rename(2)`.
- Linux kernel documentation, *Transparent Hugepage Support* (admin-guide/mm/transhuge).
- Pillai, T. S., et al., "All File Systems Are Not Created Equal", OSDI 2014.
- Gregg, B., *Systems Performance: Enterprise and the Cloud*, 2nd ed.
