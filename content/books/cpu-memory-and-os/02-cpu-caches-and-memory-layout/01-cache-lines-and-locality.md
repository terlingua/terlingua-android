---
title: "Cache Lines and Locality"
questions:
  - id: "lines-for-array"
    type: "single"
    prompt: "An `int[]` of 1,000 elements (4 bytes each) starts exactly on a 64-byte cache-line boundary. How many cache lines does a full scan touch?"
    explanation: |-
      The array occupies 1,000 × 4 = 4,000 bytes. A 64-byte line holds 16 ints, so the scan needs 4,000 / 64 = 62.5 lines, and a partially used line still has to be fetched whole: ceil(62.5) = 63. A sequential scan pays one miss per 16 elements, not one per element.

      "62" truncates instead of rounding up and forgets the last, half-used line.

      "1,000" counts elements, as if each access fetched its own line.

      "16" is the number of ints per line, not the number of lines.
    options:
      - text: "62"
      - text: "1,000"
      - text: "16"
      - text: "63"
        correct: true
  - id: "locality-kinds"
    type: "single"
    prompt: "A loop repeatedly reads the same 2 KB lookup table while scanning a large input array once from start to end. Which kinds of locality do the two data sets provide?"
    explanation: |-
      Temporal locality means the same addresses are used again soon; spatial locality means nearby addresses are used soon. The lookup table is reused on every iteration, so its lines stay cached and keep hitting: temporal. The input is read once, but in address order, so each 64-byte line serves the next several elements and sequential prefetching hides most of the fetch: spatial.

      "Table spatial, input temporal" swaps the definitions.

      "Both only temporal" ignores that the input is never reused, so it cannot have temporal locality.

      "Neither, because read once" forgets that a single sequential pass still benefits from whole-line fetches.
    options:
      - text: "The table gives temporal locality; the input scan gives spatial locality"
        correct: true
      - text: "The table gives spatial locality; the input scan gives temporal locality"
      - text: "Both give only temporal locality"
      - text: "Neither, because the input is read only once"
  - id: "column-major-walk"
    type: "single"
    prompt: "This sum over a large `int[,]` (which .NET stores row by row) is much slower than expected:\n\n```csharp\nfor (int c = 0; c < cols; c++)\n    for (int r = 0; r < rows; r++)\n        sum += m[r, c];\n```\n\nWhat is the best fix?"
    explanation: |-
      Rectangular arrays in .NET (like C arrays) are row-major: `m[r, c]` and `m[r, c + 1]` are adjacent, while `m[r, c]` and `m[r + 1, c]` are a whole row apart. The inner loop over `r` therefore jumps by `cols × 4` bytes on every step, touching a new cache line each time and using 4 of its 64 bytes. Swapping the loops makes the inner loop sequential, so each line serves 16 consecutive ints and the prefetcher streams ahead.

      "Jagged arrays are column-major" is false; each row of a jagged array is a separate row-major array, and walking down a column is even worse, since every step also follows a different row pointer.

      "`unchecked`" removes overflow checks, which C# does not perform by default anyway; the cost is memory traffic.

      "Parallelize over columns" multiplies the strided traffic across cores and makes threads share the same lines.
    options:
      - text: "Switch to a jagged `int[][]`, which is laid out column by column"
      - text: "Swap the loops so the inner loop walks along a row"
        correct: true
      - text: "Add `unchecked` to remove the overflow checks"
      - text: "Run the outer loop in parallel over columns"
  - id: "column-lines-ratio"
    type: "single"
    prompt: "A 4,096 × 4,096 matrix of 4-byte ints is stored row-major. Assume 64-byte lines and that, when walking down a column, a line is evicted before the walk returns for the next column. How many cache lines are fetched by a row-order traversal and by a column-order traversal?"
    explanation: |-
      The matrix has 4,096 × 4,096 = 16,777,216 ints = 64 MiB. Row order reads each line once and uses all 16 ints in it: 16,777,216 / 16 = 1,048,576 lines. Column order, under the stated assumption, fetches a fresh line for every element and uses 4 bytes of it: 16,777,216 lines, 16 times as many. The same arithmetic shows up as 16 times the memory traffic.

      "16.8 million for both" ignores that row order uses every byte of each line.

      "1 million for both" assumes the column walk reuses its lines, which the stated eviction rules out.

      "65,000 versus 1 million" divides by 256 instead of 16, as if a line held 256 ints (1 KB).
    options:
      - text: "About 16.8 million for both"
      - text: "About 1 million for both"
      - text: "About 1 million versus about 16.8 million"
        correct: true
      - text: "About 65,000 versus about 1 million"
  - id: "blocked-transpose"
    type: "single"
    prompt: "A matrix transpose `b[c, r] = a[r, c]` on large matrices runs slowly because one of the two arrays is always walked by column. Processing the matrix in 32 × 32 tiles makes it several times faster. Why?"
    explanation: |-
      Without tiling, the column-walked array touches a new line on each element and returns to that line only after a whole column, by which time it has been evicted. With 32 × 32 tiles of 4-byte ints, each row segment of a tile is 32 × 4 = 128 bytes, two lines, so a tile spans 64 lines of `a` and 64 lines of `b`: 128 × 64 = 8 KB in total. All of them stay cached while the tile is processed, so each fetched line serves many elements before it is evicted. This is cache blocking (loop tiling): change the traversal order so the working set fits.

      "Fewer elements copied" is false; every element is still copied exactly once.

      "One-instruction transpose" invents hardware; the copies are ordinary loads and stores.

      "Avoid bounds checks" might save a little, but it cannot explain a several-fold gain in a memory-bound loop.

      "Fit in the TLB instead of the cache" confuses the two structures; tiling shrinks the working set of cache lines (and, as a side effect, pages), but the gain comes from line reuse.
    options:
      - text: "Tiles reduce the number of elements that have to be copied between the arrays"
      - text: "Each fetched line is reused for many elements while still cached"
        correct: true
      - text: "Tiles let the hardware transpose 32 × 32 blocks in one instruction"
      - text: "Tiles avoid the bounds checks on the inner loop"
      - text: "Tiles make the matrix fit in the TLB instead of the cache"
  - id: "line-size-facts"
    type: "multiple"
    prompt: "Which statements about cache-line sizes on current hardware are correct? Select all that apply."
    explanation: |-
      The line size is a property of each processor implementation, not of a programming language. On x86-64, every current Intel and AMD part uses 64-byte lines, which `getconf LEVEL1_DCACHE_LINESIZE` reports on Linux. On Apple silicon, macOS reports `hw.cachelinesize: 128` through `sysctl`; libraries such as Go's `x/sys/cpu` and libc++ use 128 bytes there when padding against interference. Portable code should query the value or pad conservatively.

      "Arm64 fixes the line size" is wrong: the architecture lets implementations choose, and software reads it from a system register (`CTR_EL0`).

      "A process can choose its line size" is wrong: the line size is fixed in hardware.

      "Runtimes align every object to a line" is wrong: .NET and the JVM align objects to 8 or 16 bytes, so small objects share lines.
    options:
      - text: "The Arm64 architecture fixes the line size at 64 bytes for all implementations"
      - text: "A process can choose its own cache-line size at startup"
      - text: "Current x86-64 processors from Intel and AMD use 64-byte lines"
        correct: true
      - text: "macOS on Apple silicon reports a `hw.cachelinesize` of 128 bytes"
        correct: true
      - text: "Managed runtimes align every object to a cache-line boundary"
---
## Learning objectives

- Explain why caches move whole lines and count the lines an access pattern touches.
- Distinguish spatial from temporal locality in real loops.
- Fix traversal orders that fight the memory layout.
- Use tiling to keep a working set of lines cached.

## The invariant

Caches never move single bytes. They transfer and track memory in fixed-size, aligned blocks called **cache lines**: 64 bytes on current x86-64 processors and most Arm64 cores (some implementations use 128). A load of one byte that misses brings in the whole line containing it. Line `n` covers addresses `64n` to `64n + 63`, so an address's line number is `address / 64`, discarding the remainder.

Two kinds of **locality** decide whether that transfer pays off (Drepper; Hennessy and Patterson):

- **Spatial locality**: after touching an address, the program soon touches nearby addresses, which arrived in the same line for free. Sequential scans are the ideal case: one miss serves 16 ints or 8 doubles, and hardware prefetchers fetch the next lines before they are asked for.
- **Temporal locality**: the program touches the same address again while its line is still cached. Small, hot tables and loop counters are the ideal case.

The cost of an access pattern is therefore not "number of accesses" but **number of distinct lines fetched**, and how many of their 64 bytes are used before eviction.

Multidimensional arrays in C, C++, C# (`int[,]`) and Java are stored **row-major**: elements of a row are adjacent, and consecutive rows follow each other. A loop whose inner index walks along a row is sequential; one whose inner index walks down a column jumps a whole row each step.

## Worked example

A 4,096 × 4,096 `int` matrix occupies 4,096 × 4,096 × 4 = 64 MiB, far more than any cache.

| Traversal | Bytes used per line | Lines fetched (worst case) |
|---|---|---|
| Row order (`m[r, c]`, inner `c`) | 64 of 64 | 16,777,216 / 16 = 1,048,576 |
| Column order (inner `r`) | 4 of 64 | 16,777,216 |

Column order moves 16 times as many lines and defeats the sequential prefetcher. If the lines touched by one column happened to survive until the next column, the gap would shrink, which is the idea behind **tiling**: process a small block of rows and columns at a time so every fetched line is reused before it is evicted.

Line arithmetic for a single address: `0x1000 / 64 = 64` and `0x1040 / 64 = 65`, so those two addresses, 64 bytes apart, sit in neighboring lines.

## Where this shows up today

As of November 2026, Linux exposes the line size through `getconf` and sysfs, and macOS on Apple silicon reports 128 bytes through `sysctl hw.cachelinesize`. Libraries that pad data against interference, such as Go's `x/sys/cpu` and libc++'s `hardware_destructive_interference_size`, use 128 bytes on Apple silicon and 64 bytes on most x86-64 targets.

```bash
getconf LEVEL1_DCACHE_LINESIZE                              # Linux
cat /sys/devices/system/cpu/cpu0/cache/index0/coherency_line_size
```

## Pitfalls checklist

- Counting accesses instead of distinct lines when estimating memory cost.
- Walking row-major arrays column by column in the inner loop.
- Assuming jagged arrays fix column access; each row is a separate allocation.
- Hard-coding 64 bytes in portable code without checking the platform.

## Key takeaways

- Caches move aligned lines, typically 64 bytes; one miss brings the whole line.
- Spatial locality uses the rest of the line; temporal locality reuses it before eviction.
- Arrays are row-major: keep the inner loop on the last index.
- Tiling reshapes traversal so that fetched lines are reused while cached.

## Sources

- Drepper, U., "What Every Programmer Should Know About Memory" (2007), sections on CPU caches and cache-conscious programming.
- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (memory hierarchy, locality).
- Intel, *Intel 64 and IA-32 Architectures Optimization Reference Manual* (cache line size, prefetchers).
- Go issue 53075, "internal/cpu: arm64 darwin (M1) should have a cacheLineSize of 128".
