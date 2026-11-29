---
title: "TLB Reach, Huge Pages and Shootdowns"
questions:
  - id: "tlb-reach"
    type: "single"
    prompt: "A core's second-level TLB has 1,536 entries. What is its reach with 4 KB pages, and with 2 MB pages?"
    explanation: |-
      TLB reach = entries × page size: the amount of memory that can be accessed without a page walk. 1,536 × 4 KB = 6,144 KB = 6 MB. 1,536 × 2 MB = 3,072 MB = 3 GB. One 2 MB entry covers 512 times as much as a 4 KB entry, so reach grows 512×. (Real TLBs have separate or shared arrays per page size; this is the idealized figure.)

      "Entries do not depend on page size" misses the point: each entry maps one page, whatever its size.

      "1.5 MB and 1.5 GB" multiplies by 1 KB and 1 MB.

      "6 KB and 3 MB" treats each entry as covering 4 bytes or 2 KB, a unit slip of 1,024.
    options:
      - text: "6 MB with either page size; entries do not depend on page size"
      - text: "6 MB with 4 KB pages; 3 GB with 2 MB pages"
        correct: true
      - text: "1.5 MB with 4 KB pages; 1.5 GB with 2 MB pages"
      - text: "6 KB with 4 KB pages; 3 MB with 2 MB pages"
  - id: "entries-for-working-set"
    type: "single"
    prompt: "A database touches a 64 GiB buffer pool at random. How many TLB entries would it take to map the whole pool with 2 MiB pages, and with 1 GiB pages?"
    explanation: |-
      Entries = working set / page size. 64 GiB / 2 MiB = 2^36 / 2^21 = 2^15 = 32,768. 64 GiB / 1 GiB = 64. No current TLB holds 32,768 entries, so even 2 MiB pages leave random access over 64 GiB missing the TLB often, but each miss now walks one level fewer and the walk's upper levels cache far better. With 1 GiB pages, 64 entries could cover the whole pool.

      "16,777,216 and 65,536" divides by 4 KiB and 1 MiB.

      "32 and 64" divides 64 GiB by 2 GiB for the first case.

      "32,768 for both" forgets to recompute for the larger page.
    options:
      - text: "16,777,216 with 2 MiB pages; 65,536 with 1 GiB pages"
      - text: "32 with 2 MiB pages; 64 with 1 GiB pages"
      - text: "32,768 with 2 MiB pages; 64 with 1 GiB pages"
        correct: true
      - text: "32,768 with 2 MiB pages; 32,768 with 1 GiB pages"
  - id: "tlb-bound-lookups"
    type: "single"
    prompt: "A service does random lookups in a 32 GB in-memory hash table. Hardware counters show that a large fraction of cycles are spent in page walks (dTLB misses), not just in cache misses. Which change most directly attacks that cost?"
    explanation: |-
      With 4 KB pages, 32 GB is 8,388,608 pages, far beyond any TLB, so nearly every random lookup pays a walk on top of its data miss. 2 MB pages cut that to 16,384 pages, shorten each walk by one level and make the walk's own table entries much more cacheable; 1 GB pages cut it to 32. The data misses remain, but the translation overhead mostly disappears.

      "Shrink entries to 48 bytes" saves 25% of memory but still leaves millions of 4 KB pages.

      "A better hash function" reduces probes per lookup; each probe still needs a translation.

      "More threads" overlaps work, but every thread pays the same walks, and the TLB is per core.
    options:
      - text: "Shrink each entry from 64 bytes to 48 bytes"
      - text: "Switch the hash function to one with fewer collisions"
      - text: "Add more threads so that more lookups run in parallel"
      - text: "Back the table with 2 MB or 1 GB huge pages"
        correct: true
  - id: "shootdown-cost"
    type: "single"
    prompt: "A 64-thread process frequently calls `munmap` (and `mprotect`) on small regions. Profiling shows every thread periodically stalling, not just the caller. Why?"
    explanation: |-
      TLBs are per core, and hardware does not keep them coherent with page-table changes. When a mapping is removed or its permissions reduced, the kernel must make sure no core keeps a stale translation, so it sends inter-processor interrupts (IPIs) to every core that may hold entries for the address space and waits for them to invalidate. Each target thread is interrupted; the initiator waits for the slowest acknowledgment. The cost grows with the number of cores the process runs on, which is why allocators batch frees and avoid returning small regions to the OS.

      "A global lock blocking every process" overstates it; the effect is confined to cores running this address space.

      "Flushes the L3 cache" confuses TLB invalidation with cache flushing; data caches are untouched.

      "Copy the page tables" describes nothing that `munmap` does.
    options:
      - text: "Mapping changes force TLB shootdowns on every core the process uses"
        correct: true
      - text: "`munmap` takes a global lock that blocks every process on the machine until it returns"
      - text: "Unmapping memory flushes the L3 cache of every core"
      - text: "The kernel suspends all threads to copy the page tables"
  - id: "huge-page-bloat"
    type: "single"
    prompt: "A program allocates 1,000 small buffers, each 4 KB, and each ends up in a different 2 MB-aligned region that the kernel backs with a transparent huge page. Roughly how much physical memory is used, compared with 4 KB pages?"
    explanation: |-
      A huge page is allocated and mapped whole. With 4 KB pages: 1,000 × 4 KB = 4,000 KB ≈ 4 MB. With one 2 MB huge page per region: 1,000 × 2 MB = 2,000 MB ≈ 2 GB, a 512× blow-up. This internal fragmentation is the main memory cost of huge pages, and why Linux offers an `madvise` mode that limits them to regions the application asks for.

      "4 MB either way" assumes byte- or 4 KB-granular backing inside a huge page; a huge page is one unit.

      "About 8 MB" assumes huge pages double the cost, not multiply it by 512.

      "About 2 MB" assumes all 1,000 buffers share one huge page, contradicting the stated layout.
    options:
      - text: "About 4 MB either way, because the kernel only backs touched bytes"
      - text: "About 2 GB instead of about 4 MB"
        correct: true
      - text: "About 8 MB instead of about 4 MB"
      - text: "About 2 MB instead of about 4 MB"
  - id: "thp-madvise"
    type: "single"
    prompt: "A Linux server shows `madvise` selected in `/sys/kernel/mm/transparent_hugepage/enabled`. Which anonymous memory is eligible for transparent huge pages?"
    explanation: |-
      The kernel's transparent-hugepage admin guide describes three top-level modes: `always` (any eligible anonymous region may get huge pages), `madvise` (only regions flagged with `MADV_HUGEPAGE`), and `never`. As of November 2026 the guide also documents per-size controls for multi-size THP and notes that `MADV_COLLAPSE` can still collapse ranges even under `never`. `madvise` is a common server choice: applications that benefit (databases, JVMs, runtimes with large heaps) opt in, everyone else avoids bloat and compaction stalls.

      "All anonymous memory" describes `always`.

      "No memory" describes `never`.

      "The hugetlbfs pool" is the separate, explicitly reserved huge-page mechanism, which is not transparent.
    options:
      - text: "All anonymous memory of every process"
      - text: "No memory; `madvise` mode disables transparent huge pages"
      - text: "Only regions marked with `MADV_HUGEPAGE`"
        correct: true
      - text: "Only memory reserved at boot in the hugetlbfs pool"
---
## Learning objectives

- Compute TLB reach and the number of entries a working set needs.
- Recognize workloads bound by page walks and apply huge pages.
- Explain TLB shootdowns and why mapping changes hurt every thread.
- Weigh the memory bloat and latency risks of transparent huge pages.

## The invariant

The **translation lookaside buffer (TLB)** caches recent virtual-to-physical translations, one entry per page. Hits cost almost nothing; misses cost a page walk (previous section). The useful measure is **TLB reach**:

**reach = entries × page size**

Typical cores have a small first-level TLB (tens of entries) and a second-level TLB of one to a few thousand entries (hardware-dependent). With 4 KB pages that is only a few megabytes, smaller than the L3 cache, so programs with large, randomly accessed working sets miss the TLB constantly even when the data is in cache.

**Huge pages** raise reach. On x86-64 the walk can stop one level early (a 2 MB page) or two levels early (a 1 GB page); Arm64 has equivalent block mappings. One 2 MB entry covers 512 times the memory of a 4 KB entry, and each walk is shorter. The costs are coarser allocation (a huge page is backed in full even if one byte is used), the need for physically contiguous memory (which may require compaction), and slower faults (zeroing 2 MB instead of 4 KB).

TLBs are **not coherent** with page tables. When the kernel unmaps a page or reduces its permissions, it must invalidate the entry on every core that might hold it, using inter-processor interrupts: a **TLB shootdown**. The cost is paid by every core running the address space, so frequent `munmap`, `mprotect` or page migration in a multithreaded process slows all its threads.

## Worked example

A 1,536-entry second-level TLB:

| Page size | Reach | Pages in a 32 GB table | Walk levels (x86-64) |
|---|---|---|---|
| 4 KB | 6 MB | 8,388,608 | 4 |
| 2 MB | 3 GB | 16,384 | 3 |
| 1 GB | 1.5 TB | 32 | 2 |

Opting a region into transparent huge pages on Linux, from code that already maps it:

```csharp
// P/Invoke sketch: advise the kernel that this anonymous region should use THP.
[DllImport("libc", SetLastError = true)]
static extern int madvise(IntPtr addr, nuint length, int advice);
const int MADV_HUGEPAGE = 14;            // Linux value

int rc = madvise(regionStart, (nuint)regionLength, MADV_HUGEPAGE);
```

```bash
cat /sys/kernel/mm/transparent_hugepage/enabled     # e.g. always [madvise] never
grep -i -e AnonHugePages -e Hugepagesize /proc/meminfo
perf stat -e dTLB-load-misses,dtlb_load_misses.walk_active -- ./service   # event names vary by CPU
```

## Where this shows up today

As of November 2026, the Linux transparent-hugepage guide documents the `always`, `madvise` and `never` modes, per-size controls for multi-size THP, and `khugepaged`, which collapses small pages into huge ones in the background. Several databases and caches have long advised against `always` because of memory bloat and compaction stalls, while managed runtimes offer opt-in large-page settings for their heaps.

## Pitfalls checklist

- Profiling only cache misses and missing the page-walk cycles on large random working sets.
- Enabling THP `always` for sparse, fragmented allocators and wondering why memory doubled.
- Calling `munmap` or `mprotect` on hot paths in many-threaded processes.
- Expecting explicit huge pages (hugetlbfs) to appear without reserving them first.

## Key takeaways

- Reach = entries × page size; 4 KB pages give TLBs only megabytes of reach.
- Huge pages multiply reach and shorten walks, at the cost of internal fragmentation.
- Mapping changes require TLB shootdowns that interrupt every core running the process.
- On Linux, `madvise` mode lets the applications that benefit opt in to THP.

## Sources

- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (TLBs).
- Linux kernel documentation, *Transparent Hugepage Support* (admin-guide/mm/transhuge).
- Linux man-pages: `madvise(2)`, `munmap(2)`, `mprotect(2)`.
- Intel, *Intel 64 and IA-32 Architectures Software Developer's Manual*, Vol. 3 (TLBs, invalidation).
