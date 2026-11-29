---
title: "Page Faults, mmap and the Page Cache"
questions:
  - id: "second-run-faster"
    type: "single"
    prompt: "A batch job reads a 10 GB file with `read()`. The first run takes 60 s; a second run, started as a new process a minute later on the same machine with 64 GB of RAM, takes 6 s. What explains the difference?"
    explanation: |-
      File data read through the kernel is kept in the **page cache**, physical pages owned by the kernel and indexed by (file, offset). They stay after the reading process exits, until memory pressure evicts them. With 64 GB of RAM and a 10 GB file, the whole file stays cached, so the second run's reads are memory copies instead of device I/O.

      "The first process's heap was reused" is impossible: an exiting process's private memory is freed, never handed to another process.

      "L3 held the file" is off by three orders of magnitude: L3 is tens of megabytes, the file 10 GB.

      "The disk warmed up" is not a thing for sequential throughput; any device cache is far smaller than 10 GB.
    options:
      - text: "The first process left its heap mapped for the second one to reuse"
      - text: "The CPU's L3 cache still held the file's contents"
      - text: "The page cache still held the file"
        correct: true
      - text: "The disk's sequential read speed increased after warm-up"
  - id: "first-touch-faults"
    type: "single"
    prompt: "A process allocates 1 GiB of fresh anonymous memory and writes one byte to every 4 KB page. Assume each minor fault costs about 1 µs (typical; hardware- and kernel-dependent). How many page faults occur, and roughly how long do they take?"
    explanation: |-
      Allocation only reserves virtual addresses; no physical pages exist yet. The first write to each page traps into the kernel, which allocates a zeroed frame and installs the mapping: a **minor** fault, since no disk I/O is needed. Pages: 2^30 / 2^12 = 262,144 faults × 1 µs ≈ 0.26 s. With 2 MB pages the count would drop 512×.

      "1 fault at allocation time" describes eager allocation, which Linux does not do by default for anonymous memory.

      "Major faults, 26 s" requires reading from disk; fresh anonymous memory is zero-filled, not read.

      "One per byte" ignores that one fault maps a whole page; the remaining 4,095 bytes then hit directly.
    options:
      - text: "1 fault at allocation time, about 1 µs"
      - text: "262,144 major faults, about 26 s"
      - text: "1,073,741,824 faults, one per byte, about 18 minutes"
      - text: "262,144 minor faults, about 0.26 s"
        correct: true
  - id: "mmap-versus-read"
    type: "single"
    prompt: "A process scans a file that is already fully in the page cache. Compared with calling `read()` into a user buffer, what does mapping it with `mmap(..., MAP_SHARED, ...)` change?"
    explanation: |-
      `read()` copies bytes from page-cache pages into the caller's buffer, one system call per chunk. `mmap` instead installs page-table entries that point at the same page-cache frames, lazily: the first access to each page takes a minor fault that maps it, and later accesses are ordinary loads. There is no copy and no per-chunk system call, though each page fault and the later unmapping (with its TLB shootdowns) have their own costs.

      "Bypasses the page cache" is backwards; a file mapping *is* a view of the page cache.

      "Every load is a system call" is wrong: once mapped, loads go straight to memory through the MMU.

      "Copied into the heap" describes reading the file eagerly, which `mmap` deliberately avoids.
    options:
      - text: "It reads page-cache pages in place, with no copy"
        correct: true
      - text: "The file is read from disk again, because `mmap` bypasses the page cache"
      - text: "Every load from the mapping becomes a system call handled by the kernel's file layer"
      - text: "The whole file is copied into the process's heap when `mmap` returns"
  - id: "map-private-writes"
    type: "single"
    prompt: "A process maps a configuration file with `mmap(..., PROT_READ | PROT_WRITE, MAP_PRIVATE, fd, 0)` and modifies bytes in the mapping. What happens to the file on disk?"
    explanation: |-
      `MAP_PRIVATE` creates a copy-on-write mapping: reads see the file's page-cache pages, but the first write to a page traps, and the kernel gives the process its own anonymous copy of that page. The file and other processes never see the modification. `MAP_SHARED` is the mode in which stores modify the page-cache pages and eventually the file.

      "Updated when the process exits" is wrong; private copies are discarded at exit.

      "Updated immediately and visible" describes `MAP_SHARED`.

      "The write fails" is wrong; with `PROT_WRITE` a private mapping is writable, just not shared.
    options:
      - text: "The file is updated when the process exits"
      - text: "Nothing: writes go to private copies of the pages"
        correct: true
      - text: "The file is updated immediately, and other processes see the change"
      - text: "The write fails, because private mappings are read-only"
  - id: "cold-mmap-latency"
    type: "single"
    prompt: "After a deployment, a search service that `mmap`s a 20 GB index shows p99 latency spikes of several milliseconds for about ten minutes, then settles. CPU usage is low during the spikes. What is the most likely cause and fix?"
    explanation: |-
      A new process starts with none of the index mapped, and after a deployment (or a new machine) many index pages are not even in the page cache. The first query to touch each page takes a **major** fault: the thread blocks while the kernel reads the page from storage, typically tens of microseconds to milliseconds per fault (hardware-dependent). Low CPU usage fits threads waiting on I/O. As the hot pages load, faults stop. Fixes: read or touch the index sequentially at startup, use `madvise(MADV_WILLNEED)` or `MAP_POPULATE`, and keep the instance out of the load balancer until warm.

      "Minor faults on the heap" cost microseconds, not milliseconds, and would not involve the index.

      "JIT compilation" burns CPU, contradicting the low CPU usage, and settles in seconds, not minutes.

      "`munmap` after each query" would make every query fault again and add shootdowns.
    options:
      - text: "Minor faults from the zero-filled heap; preallocate the heap"
      - text: "JIT compilation of the search code; increase the tiered-compilation threshold"
      - text: "Major faults on cold pages; warm the index first"
        correct: true
      - text: "TLB shootdowns from `mmap`; call `munmap` after each query"
  - id: "major-fault-causes"
    type: "multiple"
    prompt: "Which events cause a *major* page fault? Select all that apply."
    explanation: |-
      A fault is **major** when the kernel must perform I/O to satisfy it: reading a file page from storage, or reading a swapped-out page back in. Both block the thread for a device access.

      "The first write to fresh anonymous memory" is a minor fault: the kernel zero-fills a new frame, with no I/O.

      "A page another process already cached" is a minor fault: the frame is in the page cache, so only the mapping is installed.

      "A TLB miss on a resident page" is not a fault at all; the hardware walks the page tables and finds a valid entry.
    options:
      - text: "The first write to freshly allocated anonymous memory"
      - text: "The first access to a mapped-file page that another process already brought into the page cache"
      - text: "A TLB miss on a page that is mapped and resident"
      - text: "The first access to a page of a mapped file that is not in the page cache"
        correct: true
      - text: "An access to an anonymous page that was previously swapped out"
        correct: true
---
## Learning objectives

- Explain demand paging and classify page faults as minor or major.
- Count and cost the faults caused by touching fresh memory or a cold mapping.
- Contrast `read()` and `mmap`, and `MAP_SHARED` and `MAP_PRIVATE`.
- Diagnose and fix latency spikes caused by cold memory-mapped files.

## The invariant

Operating systems allocate physical memory **on demand**. Allocating memory or mapping a file only creates virtual address ranges; page-table entries are filled in later. When a process touches a page with no valid entry, the CPU raises a **page fault** and the kernel decides (Arpaci-Dusseau, OSTEP; Linux `mmap(2)`):

| Fault | What the kernel does | Typical cost |
|---|---|---|
| Minor (soft) | page is already in memory (page cache, or a zero page to allocate); install the mapping | around a microsecond |
| Major (hard) | page must be read from storage (file data or swap) | tens of µs to ms, device-dependent |
| Invalid | address not mapped or access not permitted | signal (`SIGSEGV`) or exception |

File data lives in the **page cache**: kernel-owned frames indexed by file and offset, shared by every process that reads or maps the file, and kept after those processes exit until memory pressure evicts them. `read()` copies from page-cache frames into a user buffer. `mmap` maps the same frames into the process: with `MAP_SHARED`, stores modify the page cache and eventually the file; with `MAP_PRIVATE`, the first store to each page creates a private copy (copy-on-write) and the file never changes.

Two kernel policies shape what those faults cost. **Readahead**: when a file is read or faulted sequentially, the kernel fetches the following pages in larger batches, so a sequential scan of a cold file pays far fewer major faults than a random one. **Reclaim**: under memory pressure the kernel evicts clean page-cache pages first (they can be re-read from the file) and writes dirty ones back before reusing them, so a file that was hot yesterday can be cold again after a large batch job has streamed through the cache. `madvise` hints (`MADV_SEQUENTIAL`, `MADV_RANDOM`, `MADV_WILLNEED`) let a program tell the kernel which pattern to expect.

The consequences: a fresh process pays a fault for every page it touches; a fresh machine also pays storage I/O for every file page it touches; and with `mmap`, those costs appear inside ordinary loads, where no profiler of "I/O calls" will see them.

## Worked example

```bash
/usr/bin/time -v ./indexer 2>&1 | grep -E 'page faults'
#   Major (requiring I/O) page faults: 12873
#   Minor (reclaiming a frame) page faults: 5244012
perf stat -e page-faults,major-faults,minor-faults -- ./indexer
```

| Scenario | Pages | Faults | Estimate |
|---|---|---|---|
| Touch 1 GiB of fresh heap (4 KB pages) | 262,144 | 262,144 minor | ≈ 0.26 s at ~1 µs each |
| Map a 20 GB index already in page cache, touch all | 5,242,880 | 5,242,880 minor | seconds |
| Same index, cold cache, 10,000 random pages touched | 10,000 | 10,000 major | ≈ 1 s at ~100 µs each |

Warming a mapping before serving traffic:

```csharp
using var mmf = MemoryMappedFile.CreateFromFile(path, FileMode.Open, null, 0, MemoryMappedFileAccess.Read);
using var view = mmf.CreateViewAccessor(0, 0, MemoryMappedFileAccess.Read);
long sum = 0;
for (long off = 0; off < view.Capacity; off += 4096)
    sum += view.ReadByte(off);           // one touch per page: faults now, not under load
```

## Where this shows up today

As of November 2026, memory-mapped files remain common in embedded databases, search indexes and runtimes (.NET exposes them as `MemoryMappedFile`, Java as `MappedByteBuffer`). Database researchers have argued that `mmap`-based buffer management gives up control over eviction, I/O stalls and error handling (Crotty, Leis and Pavlo, CIDR 2022), which is why many engines manage their own buffer pools with explicit I/O.

## Pitfalls checklist

- Benchmarking a memory-mapped workload only with a warm page cache.
- Taking traffic before a large mapping is warm.
- Expecting writes to a `MAP_PRIVATE` mapping to reach the file.
- Reading "minor faults" in the millions as harmless when they cost a microsecond each.

## Key takeaways

- Memory is mapped lazily; the first touch of each page faults.
- Minor faults install mappings; major faults wait for storage.
- The page cache outlives processes and is shared by `read()` and `mmap` alike.
- `MAP_SHARED` writes reach the file; `MAP_PRIVATE` writes are private copies.

## Sources

- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (swapping, page faults, memory-mapped files).
- Linux man-pages: `mmap(2)`, `madvise(2)`, `getrusage(2)` (minor and major fault counters).
- Crotty, A., Leis, V., and Pavlo, A., "Are You Sure You Want to Use MMAP in Your Database Management System?", CIDR 2022.
- Microsoft, .NET API documentation for `System.IO.MemoryMappedFiles`.
