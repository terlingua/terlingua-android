---
title: "Working Sets, Cache Cliffs and NUMA"
questions:
  - id: "working-set-fit"
    type: "single"
    prompt: "A hot lookup table has 100,000 entries of 48 bytes each and is probed at random. The core has a 2 MB L2 cache and shares a 32 MB L3. Where will the table's lines mostly be served from once it is warm?"
    explanation: |-
      Working set = 100,000 × 48 bytes = 4,800,000 bytes ≈ 4.8 MB. That is more than twice the 2 MB L2, so random probes mostly miss L2; it is well under the 32 MB L3, so once warm the lines stay there (assuming other workloads leave room). Expect roughly L3 latency per probe, typically 10 to 20 ns, not L2 or DRAM latency. Randomness does not matter for capacity: a random pattern over data that fits still hits.

      "L2, because the table is small" judges by entry count instead of bytes.

      "DRAM, because random access defeats every cache" confuses defeating the prefetcher with exceeding capacity.

      "L1, because hot data is kept close" ignores that L1 is tens of kilobytes; capacity, not importance, decides.
    options:
      - text: "L2, because 100,000 entries is a small table"
      - text: "DRAM, because random access defeats every cache"
      - text: "L1, because hot data is always kept closest to the core"
      - text: "L3, because the 4.8 MB table exceeds L2 but fits in L3"
        correct: true
  - id: "read-the-cliffs"
    type: "single"
    prompt: "A random-access benchmark reports average latency by working-set size: 1.2 ns up to 48 KB, 4 ns up to 2 MB, 15 ns up to 32 MB, and 90 ns at 64 MB and above. What is the best reading of these results?"
    explanation: |-
      Each plateau is a level of the hierarchy and each jump is the point where the working set stops fitting in it. The steps (≈1 ns, ≈4 ns, ≈15 ns, ≈90 ns) match the typical latencies of L1, L2, L3 and DRAM, and the sizes where they occur bound each capacity. Measured curves like this are how engineers verify cache sizes rather than trusting a spec sheet.

      "A 64 MB L4" misreads the final plateau: a flat line beyond the last cache is DRAM, not another cache.

      "Latency grows linearly" ignores the shape; the data shows flat plateaus and sharp steps.

      "The 90 ns plateau is TLB overhead" is partly right that TLB misses add to large random working sets, but DRAM itself is typically 60 to 120 ns, not 15 ns; 15 ns is the L3 plateau.
    options:
      - text: "Caches of about 48 KB, 2 MB and 32 MB; DRAM about 90 ns"
        correct: true
      - text: "The machine has a 64 MB L4 cache, because latency stops rising there"
      - text: "Latency grows linearly with size, so caches are not involved"
      - text: "The 90 ns plateau is TLB overhead; DRAM itself costs about 15 ns"
  - id: "first-touch-bug"
    type: "single"
    prompt: "On a two-socket Linux server, the main thread allocates and zero-fills a 64 GB array, then 64 worker threads, spread across both sockets, each process their own slice. Workers on socket 1 run about 40% slower than workers on socket 0. What is the most likely cause?"
    explanation: |-
      Under Linux's default policy, a page is allocated on the NUMA node of the CPU that first touches it, not the one that calls `malloc` or `new`. The main thread ran on socket 0 and touched every page while zero-filling, so the whole array lives in socket 0's memory. Socket 1's workers then pay remote latency and share the inter-socket link's bandwidth for every miss. The fix is to initialize in parallel, each worker touching its own slice from the CPU that will use it (or to set an explicit memory policy).

      "Smaller caches on socket 1" is not plausible on a server with two identical processors.

      "TLB on socket 1 only" has no basis; both sockets have the same TLBs.

      "Caches full of zeros" is wrong: 64 GB of zeroing flushes through caches long before the workers start, and stale lines would not slow loads by 40%.
    options:
      - text: "Socket 1 has smaller caches than socket 0"
      - text: "First touch put every page on socket 0's memory"
        correct: true
      - text: "The array is too large for the TLB on socket 1 only"
      - text: "Zero-filling the array left socket 1's caches full of stale zeros that must be evicted"
  - id: "remote-mix-latency"
    type: "single"
    prompt: "A thread's cache misses go to local DRAM at 100 ns and to remote DRAM at 160 ns. Half of its misses are remote. What is the average miss latency, and how much slower is that than all-local?"
    explanation: |-
      Average = 0.5 × 100 + 0.5 × 160 = 50 + 80 = 130 ns. Compared with all-local: 130 / 100 = 1.30, that is 30% slower for memory-bound code. Real remote penalties are hardware-dependent (typically about 1.3× to 2× latency, plus lower bandwidth over the inter-socket link), so measure on your system.

      "160 ns, 60% slower" assumes every miss is remote.

      "130 ns, 23% slower" computes the difference relative to 130 instead of to the all-local baseline (30 / 130).

      "260 ns" adds the two latencies instead of averaging them.
    options:
      - text: "160 ns, which is 60% slower"
      - text: "130 ns, which is 23% slower"
      - text: "130 ns, which is 30% slower"
        correct: true
      - text: "260 ns, which is 160% slower"
  - id: "pin-threads-and-memory"
    type: "single"
    prompt: "A latency-sensitive database process on a two-socket server is started with `numactl --cpunodebind=0 --membind=0`. What problem does this prevent?"
    explanation: |-
      `--cpunodebind=0` restricts the process to CPUs on node 0, and `--membind=0` restricts its allocations to node 0's memory. Together they keep every thread next to its data, so misses stay local even if the scheduler would otherwise balance load across sockets. The cost is capacity: the process can use only one node's cores and memory.

      "Other processes reading its memory" is a protection question, handled by separate address spaces, not NUMA policy.

      "Using more than one core" is not prevented; the process can use every core on node 0.

      "Swapping to disk" is unrelated; `--membind` does not lock pages in memory (that is `mlock`).
    options:
      - text: "Other processes reading its memory through shared mappings on the other node"
      - text: "The process using more than one core"
      - text: "The kernel swapping its pages to disk"
      - text: "Threads migrating away from the node holding their memory"
        correct: true
  - id: "chiplet-l3"
    type: "single"
    prompt: "A server processor is built from several core chiplets, and each chiplet has its own L3 cache shared only by its own cores. A single-threaded job with a 60 MB working set runs on it. Each chiplet's L3 is 32 MB and the package total is 256 MB. What L3 capacity does the job effectively get?"
    explanation: |-
      On chiplet designs, the last-level cache is split per chiplet (for example, AMD's core complex dies each carry their own L3), and a core allocates lines only into its own chiplet's L3. A single thread therefore sees one chiplet's capacity, here 32 MB, and a 60 MB working set spills to DRAM even though the package advertises 256 MB. As of November 2026, AMD's stacked 3D V-Cache adds 64 MB to a chiplet's L3 (96 MB in total for that chiplet), which helps exactly this kind of single-chiplet working set.

      "256 MB acting as one" adds up caches that are private to their chiplets.

      "128 MB after coherence overhead" invents a fraction; coherence does not pool capacity.

      "Reserved for the OS" is false; user code uses L3 like any other cache.
    options:
      - text: "About 32 MB, the L3 of the chiplet its core belongs to"
        correct: true
      - text: "256 MB, because all L3 caches on the package act as one"
      - text: "128 MB, half of the total, after coherence overhead"
      - text: "None, because L3 is reserved for the operating system"
---
## Learning objectives

- Compute a working set and predict which cache level serves it.
- Read cache cliffs from a latency-versus-size benchmark.
- Explain NUMA, first-touch page placement and remote-access penalties.
- Keep threads and their memory on the same node, and account for per-chiplet caches.

## The invariant

The **working set** of a computation is the data it touches repeatedly over a short interval. Performance depends on which level of the hierarchy can hold it. Below a cache's capacity, accesses hit after warm-up; above it, they miss and fall to the next level. Plotting average access time against working-set size gives flat **plateaus** joined by sharp **cliffs**, one per cache level, the classic experiment in Drepper's paper. Random access does not change capacity; it only defeats the prefetcher once data has to come from farther away.

**NUMA** (non-uniform memory access): in multi-socket servers, and in some large single-socket parts, each group of cores (a **node**) has its own memory controllers. Memory attached to the local node is faster than memory reached across the inter-socket or inter-die link. Remote accesses typically cost about 1.3× to 2× the local latency and share the link's bandwidth (hardware-dependent).

The operating system decides placement page by page. Linux's default policy is **first touch**: a page is allocated on the node of the CPU that first writes it. Allocation calls only reserve virtual addresses, so the thread that initializes data decides where it lives. Tools and APIs (`numactl`, `mbind`, `set_mempolicy`) can override this with binding or interleaving.

## Worked example

A 2,000,000-entry table of 16-byte entries is 32 MB. A sweep of working-set sizes on one core shows the cliffs:

| Working set | Average random-read latency | Served from |
|---|---|---|
| 32 KB | ~1 ns | L1 |
| 1 MB | ~4 ns | L2 |
| 16 MB | ~15 ns | L3 |
| 512 MB | ~90 ns | DRAM |

(Illustrative values; your machine's plateaus will differ.) On a two-socket machine, with local misses at 100 ns and remote at 160 ns:

| Placement | Average miss latency | Versus all-local |
|---|---|---|
| All local | 100 ns | 1.00× |
| 10% remote | 0.9 × 100 + 0.1 × 160 = 106 ns | 1.06× |
| 50% remote (interleaved) | 0.5 × 100 + 0.5 × 160 = 130 ns | 1.30× |

Inspect the topology before tuning:

```bash
numactl --hardware            # nodes, their CPUs and memory, distance matrix
lscpu | grep -i -e numa -e 'L3'
numactl --cpunodebind=0 --membind=0 ./server
```

## Where this shows up today

As of November 2026, chiplet-based processors split the last-level cache per core die: AMD's EPYC and Ryzen parts give each core complex die its own L3, and stacked 3D V-Cache adds 64 MB to a die's L3, bringing it to 96 MB for that die. Core-to-core latency also differs inside and across dies, so placement now matters within a single socket, not only between sockets.

## Pitfalls checklist

- Initializing large arrays on one thread and processing them on threads spread across nodes.
- Reading a CPU's total L3 as the capacity available to one thread on a chiplet design.
- Benchmarking one working-set size and generalizing across cache cliffs.
- Letting the scheduler migrate latency-sensitive threads away from their memory.

## Key takeaways

- Fit the working set, not the dataset, into the fastest cache you can.
- Latency-versus-size curves reveal cache capacities as cliffs.
- On NUMA systems, the first thread to write a page decides where it lives.
- Bind threads and memory together, and count per-chiplet caches, not package totals.

## Sources

- Drepper, U., "What Every Programmer Should Know About Memory" (2007), sections on working sets and NUMA.
- Linux man-pages: `numa(7)`, `numactl(8)`, `set_mempolicy(2)`, `mbind(2)`.
- Linux kernel documentation, *NUMA Memory Policy* (admin-guide/mm/numa_memory_policy).
- AMD, 3D V-Cache technology overview (stacked L3 per core die).
