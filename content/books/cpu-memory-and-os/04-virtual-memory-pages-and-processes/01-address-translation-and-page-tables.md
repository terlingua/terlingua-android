---
title: "Address Translation and Multi-Level Page Tables"
questions:
  - id: "vpn-and-offset"
    type: "single"
    prompt: "With 4 KB pages, what are the virtual page number and the page offset of virtual address `0x7F1234567ABC`?"
    explanation: |-
      A 4 KB page is 2^12 bytes, so the low 12 bits (three hex digits) are the offset within the page and everything above is the virtual page number: `0x7F1234567ABC` = page `0x7F1234567`, offset `0xABC`. Translation replaces the page number with a physical frame number and keeps the offset unchanged.

      "Offset `0x67ABC`" uses 20 offset bits, which fits 1 MB pages, not 4 KB.

      "Offset `0xBC`" uses 8 offset bits, which fits 256-byte pages.

      "Offset 0" treats the whole address as a page number, which would require 1-byte pages.

      "Page number `0xABC`" swaps the two fields: the offset is the low bits, the page number the high bits.
    options:
      - text: "Page number `0x7F12345`, offset `0x67ABC`"
      - text: "Page number `0x7F1234567`, offset `0xABC`"
        correct: true
      - text: "Page number `0x7F1234567A`, offset `0xBC`"
      - text: "Page number `0x7F1234567ABC`, offset 0"
      - text: "Page number `0xABC`, offset `0x7F1234567`"
  - id: "levels-for-48-bits"
    type: "single"
    prompt: "A 64-bit architecture translates 48-bit virtual addresses with 4 KB pages. Each page-table page is 4 KB and each entry is 8 bytes. How many levels of tables does a full translation walk?"
    explanation: |-
      Each table holds 4,096 / 8 = 512 entries, so each level resolves log2(512) = 9 bits. The offset takes 12 bits, leaving 48 − 12 = 36 bits for the page number, and 36 / 9 = 4 levels. This is x86-64's classic four-level paging (and Arm64's with a 4 KB granule): each level's entry gives the physical address of the next table, and the last gives the frame.

      "3" would cover only 12 + 27 = 39 bits (256 GB of address space).

      "5" is the number of levels for 57-bit addresses (5-level paging, 12 + 45 = 57).

      "2" would need 18 bits per level, that is 2 MB tables.

      "6" divides 48 by 8 bits per level, using the entry size as if it were index bits.
    options:
      - text: "3"
      - text: "5"
      - text: "4"
        correct: true
      - text: "2"
      - text: "6"
  - id: "page-table-memory"
    type: "single"
    prompt: "A process maps 1 GiB of memory with 4 KB pages, and every page is touched. Using 8-byte page-table entries, roughly how much memory do the last-level page tables for that region use?"
    explanation: |-
      1 GiB / 4 KiB = 2^30 / 2^12 = 262,144 pages, each needing one 8-byte entry: 262,144 × 8 = 2,097,152 bytes = 2 MiB, in 512 table pages of 4 KiB. The upper levels add only a few pages. This overhead, about 0.2% of the mapped memory, is per process: many processes mapping the same large region each pay it unless tables are shared.

      "About 8 KiB" counts two table pages, enough for only 1,024 pages (4 MiB).

      "About 256 KiB" forgets to multiply the entry count by 8 bytes per entry (it counts 262,144 single bytes).

      "About 1 GiB" confuses the mapped memory with the tables that map it.
    options:
      - text: "About 8 KiB"
      - text: "About 256 KiB"
      - text: "About 2 MiB"
        correct: true
      - text: "About 1 GiB"
  - id: "vm-facts"
    type: "multiple"
    prompt: "Which statements about virtual memory are correct? Select all that apply."
    explanation: |-
      Each process has its own page tables, selected by a register (CR3 on x86-64, TTBR0_EL1 on Arm64) that the kernel switches on a context switch, so the same virtual address maps to different frames in different processes. Translation replaces only the page number; the low offset bits are copied straight into the physical address.

      "Smaller than installed RAM" confuses the virtual address space (256 TiB with 48 bits) with physical memory; most of it is simply unmapped.

      "The kernel translates each access" is wrong: the hardware MMU walks the tables and caches results in the TLB; the kernel only builds the tables and handles faults.

      "Permanently held in caches" is wrong: page tables are ordinary memory, cached like any other data and evicted under pressure.
    options:
      - text: "The page-offset bits pass through translation unchanged"
        correct: true
      - text: "Virtual addresses must be smaller than the installed RAM"
      - text: "The OS kernel translates each load and store in software through a lookup table"
      - text: "Each process's page tables are permanently held in the CPU's caches"
      - text: "Two processes can map one virtual address differently"
        correct: true
  - id: "walk-cost"
    type: "single"
    prompt: "A random-access workload over 200 GB misses the TLB on nearly every access. Assume a four-level walk in which the top two levels hit in cache and the bottom two each miss to DRAM at 100 ns, and that the data access itself also misses to DRAM at 100 ns. Roughly what does one access cost?"
    explanation: |-
      A page walk is pointer chasing: each level's entry holds the physical address of the next table, so the reads are dependent, and the data access cannot start until the final entry supplies the frame. Cost ≈ 2 cached levels (a few ns) + 2 DRAM misses (2 × 100 ns) + the data miss (100 ns) ≈ 300 ns, three times the cost the program "sees" in its own code. Page-walk caches and larger pages (next section) exist to shrink exactly this.

      "Runs in parallel" ignores that the physical address is unknown until the walk completes.

      "About 500 ns" assumes all four levels miss, contradicting the stated top-level hits.

      "About 400 ns, none for the data" forgets the data access, which is the whole point of the walk.
    options:
      - text: "About 300 ns, three DRAM accesses in sequence"
        correct: true
      - text: "About 100 ns, because the walk runs in parallel with the data access"
      - text: "About 500 ns, because all four levels always go to DRAM"
      - text: "About 400 ns, one DRAM access per level plus none for the data"
  - id: "granule-levels"
    type: "single"
    prompt: "An Arm64 kernel can use 4 KB, 16 KB or 64 KB translation granules; tables are one granule in size with 8-byte entries. With a 64 KB granule, how many index bits does each level resolve, and how many levels are needed for 48-bit addresses?"
    explanation: |-
      A 64 KB table holds 65,536 / 8 = 8,192 entries, so each level resolves log2(8,192) = 13 bits. The page offset is log2(65,536) = 16 bits, leaving 48 − 16 = 32 bits of page number. Two full levels resolve 26 bits, so a third (partially used) level is needed: ceil(32 / 13) = 3 levels. Bigger granules mean wider tables, fewer levels and shorter walks, at the cost of coarser allocation.

      "9 bits, 4 levels" is the 4 KB granule.

      "16 bits per level" confuses the page-offset width with the index width.

      "13 bits; 4 levels" gets the width right but over-counts: 3 × 13 = 39 bits already exceed the 32 needed.
    options:
      - text: "9 bits per level; 4 levels"
      - text: "13 bits per level; 3 levels"
        correct: true
      - text: "16 bits per level; 2 levels"
      - text: "13 bits per level; 4 levels"
---
## Learning objectives

- Split a virtual address into page number and offset, and the page number into per-level indexes.
- Derive the number of page-table levels from address width, page size and entry size.
- Estimate page-table memory and the latency of a page walk.
- Explain how larger translation granules change the walk.

## The invariant

Every load, store and instruction fetch in a modern process uses a **virtual address**. The memory-management unit (MMU) translates it to a **physical address** in units of **pages**. Translation replaces the high bits (the **virtual page number**) with a physical frame number and keeps the low bits (the **offset**) unchanged. Each process has its own mapping, so isolation, sharing and lazy allocation all come from the page tables (Arpaci-Dusseau, OSTEP, chapters on paging).

A flat table for a 48-bit address space would need 2^36 entries per process, so the table is a **radix tree**. On x86-64 with 4 KB pages (Intel SDM Vol. 3; AMD APM Vol. 2), each table is one 4 KB page of 512 eight-byte entries, so each level consumes 9 bits:

| Bits | 47–39 | 38–30 | 29–21 | 20–12 | 11–0 |
|---|---|---|---|---|---|
| Use | level 4 index | level 3 index | level 2 index | level 1 index | offset |

That is four levels for 48 bits (256 TiB), and five levels for 57 bits (128 PiB) where 5-level paging is enabled. Only the parts of the tree that cover mapped memory exist, so sparse address spaces are cheap.

A **walk** is a chain of dependent memory reads: the root register (CR3 on x86-64, TTBR on Arm64) points to the top table; each entry points to the next table; the last entry gives the frame. The hardware walks; the kernel builds the tables and handles faults when an entry is missing. Because a walk costs up to four or five dependent reads, CPUs cache translations in the TLB and cache upper-level entries in page-walk caches.

Arm64 lets the OS choose a 4 KB, 16 KB or 64 KB **granule**. Bigger granules mean bigger tables (more bits per level), fewer levels and fewer entries, at the cost of coarser allocation.

## Worked example

Decompose `0x00007F1234567ABC` (48-bit, 4 KB pages):

```csharp
ulong va = 0x0000_7F12_3456_7ABC;
int l4 = (int)((va >> 39) & 0x1FF);   // 254
int l3 = (int)((va >> 30) & 0x1FF);   // 72
int l2 = (int)((va >> 21) & 0x1FF);   // 418
int l1 = (int)((va >> 12) & 0x1FF);   // 359
int off = (int)(va & 0xFFF);          // 0xABC
```

| Granule | Offset bits | Entries per table | Bits per level | Levels for 48 bits |
|---|---|---|---|---|
| 4 KB | 12 | 512 | 9 | 4 |
| 16 KB | 14 | 2,048 | 11 | 4 (one partial) |
| 64 KB | 16 | 8,192 | 13 | 3 (one partial) |

Mapping 1 GiB with 4 KB pages needs 262,144 last-level entries, 2 MiB of tables per process.

## Where this shows up today

As of November 2026, Linux on x86-64 supports 5-level paging on processors that implement it (57-bit virtual addresses), and `lscpu` reports the widths in use. On Arm64, macOS uses 16 KB pages, Linux distributions offer 4 KB and 64 KB kernels, and Android 15 and later support 16 KB-page devices; Google Play has begun requiring apps to support 16 KB pages.

```bash
lscpu | grep 'Address sizes'      # e.g. 52 bits physical, 57 bits virtual
getconf PAGESIZE
```

## Pitfalls checklist

- Assuming virtual address space is limited by installed RAM.
- Forgetting that a TLB miss on a large working set adds several dependent memory reads.
- Hard-coding 4 KB as the page size in native code that must run on Arm64 systems with 16 KB or 64 KB pages.
- Ignoring per-process page-table memory when many processes map the same huge region.

## Key takeaways

- Translation swaps the page number and keeps the offset.
- Levels = (address bits − offset bits) / bits per level, rounded up.
- A page walk is a chain of dependent reads; TLBs and walk caches exist to avoid it.
- Larger granules mean shorter walks and coarser pages.

## Sources

- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (paging, multi-level page tables).
- Intel, *Intel 64 and IA-32 Architectures Software Developer's Manual*, Vol. 3 (paging, 4-level and 5-level).
- Arm, *Arm Architecture Reference Manual for A-profile architecture* (VMSAv8-64 translation granules).
- Android Developers, "Support 16 KB page sizes".
