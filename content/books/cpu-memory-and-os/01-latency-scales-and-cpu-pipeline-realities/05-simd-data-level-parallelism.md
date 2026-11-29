---
title: "SIMD and Data-Level Parallelism"
questions:
  - id: "lanes-per-register"
    type: "single"
    prompt: "How many 16-bit integers (`short`) fit in one 256-bit SIMD register?"
    explanation: |-
      A SIMD register is a fixed number of bits split into equal lanes. Lanes = register width / element width = 256 / 16 = 16. One instruction then operates on all 16 shorts at once.

      "8" is the lane count for 32-bit elements (256 / 32), such as `int` or `float`.

      "32" is the lane count for 8-bit elements (256 / 8), such as `byte`.

      "4" is the lane count for 64-bit elements (256 / 64), such as `long` or `double`.
    options:
      - text: "8"
      - text: "32"
      - text: "16"
        correct: true
      - text: "4"
  - id: "remainder-loop"
    type: "single"
    prompt: "A loop processes an array of 1,003 `int` values with 8-lane vectors and handles the leftovers with scalar code. How many vector iterations and scalar iterations run?"
    explanation: |-
      Full vectors: floor(1,003 / 8) = 125, covering 125 × 8 = 1,000 elements. Remainder: 1,003 − 1,000 = 3 elements, handled one at a time. (Alternatives such as masked loads or overlapping the last vector exist, but the question fixes the scalar tail.)

      "126 vector iterations and 0 scalar" rounds up and would read 5 elements past the end of the array, out of bounds.

      "125 vector and 0 scalar" silently drops the last 3 elements, a classic off-by-remainder bug.

      "1,003 vector iterations with one active lane" throws away the parallelism the vectors exist for.
    options:
      - text: "126 vector iterations and 0 scalar iterations"
      - text: "125 vector iterations and 0 scalar iterations"
      - text: "1,003 vector iterations, each with one active lane"
      - text: "125 vector iterations and 3 scalar iterations"
        correct: true
  - id: "memory-bound-simd"
    type: "single"
    prompt: "A loop sums a 1 GiB array of `float` that is not in cache. One core can stream about 20 GB/s from DRAM, and with 8-lane SIMD it can add about 8 floats per cycle at 3 GHz. Roughly what bounds the loop's run time?"
    explanation: |-
      Compute both bounds and take the larger. Data: 2^30 bytes / 4 bytes = 268,435,456 floats. Compute: 268,435,456 / 8 per cycle = 33,554,432 cycles; / 3 × 10^9 ≈ 11.2 ms. Memory: 2^30 bytes / 20 × 10^9 bytes/s ≈ 53.7 ms. The loop cannot finish before its data arrives, so memory bandwidth binds at about 54 ms; doubling SIMD width would only make the core wait longer.

      "Compute, at about 11 ms" is the compute bound alone, which the memory bound exceeds by about 5×.

      "Scalar 90 ms, SIMD 11 ms" assumes SIMD always delivers its lane count; once memory binds, the scalar loop (268 M adds at roughly one per cycle) and the SIMD loop both end up near the bandwidth limit.

      "About 1 ms" would need about 1 TB/s of bandwidth for one core.
    options:
      - text: "Memory bandwidth, at about 54 ms; wider SIMD would not help"
        correct: true
      - text: "Compute, at about 11 ms; wider SIMD would halve it"
      - text: "Compute, at about 90 ms for scalar code; SIMD makes it 11 ms"
      - text: "Neither; the loop takes about 1 ms"
  - id: "fp-autovectorize"
    type: "single"
    prompt: "A compiler auto-vectorizes `for (...) s += a[i];` when `a` is an `int[]` but leaves the same loop scalar when `a` is a `float[]`. What is the most likely reason?"
    explanation: |-
      A vector sum keeps one partial sum per lane and combines them at the end, which regroups the additions. Integer addition is associative (even with wrap-around), so the result is identical. Floating-point addition is not: `(a + b) + c` and `a + (b + c)` can round differently. A compiler that must reproduce the source's exact result therefore keeps the scalar order unless the programmer opts in (for example with fast-math flags in C/C++) or writes the vector code explicitly, as with `Vector<float>` in .NET.

      "SIMD registers cannot hold floats" is false; SSE, AVX and NEON all have packed single- and double-precision operations.

      "No SIMD float add" is false for the same reason.

      "Floats are larger than ints" is wrong: `float` and `int` are both 32 bits, so the lane counts are the same.
    options:
      - text: "SIMD registers cannot hold floating-point values"
      - text: "Vectorizing reorders the additions, which changes float rounding"
        correct: true
      - text: "Floating-point adds have no SIMD instruction"
      - text: "Floats are larger than ints, so fewer fit in a register and the gain disappears"
  - id: "gather-no-gain"
    type: "single"
    prompt: "A developer vectorizes `sum += table[idx[i]]` with hardware gather instructions over a 4 GB `table` and random `idx` values. The SIMD version is barely faster than the scalar one. Why?"
    explanation: |-
      SIMD multiplies arithmetic throughput, but a gather is many independent loads packed into one instruction. With random indices into 4 GB, nearly every lane misses the caches, so the loop is bounded by memory latency and memory-level parallelism, exactly as the scalar loop was. The add itself was never the bottleneck. SIMD pays off on contiguous data where one load fills all lanes from one or two cache lines.

      "Emulated by the operating system" is wrong; gathers are real instructions executed by the core, and the OS is not involved.

      "Only arrays smaller than L1" is false; streaming SIMD over large contiguous arrays works well up to the bandwidth limit.

      "`idx` must be sorted" is not a requirement; unsorted indices are legal, just slow when they scatter across memory.

      "Integer additions cannot be vectorized" is false; packed integer add is one of the most basic SIMD operations.
    options:
      - text: "Each lane still loads from a random address, so misses dominate"
        correct: true
      - text: "Gather instructions are emulated in software by the operating system"
      - text: "SIMD only works on arrays smaller than the L1 cache of the core running the loop"
      - text: "The `idx` array must be sorted for SIMD to work at all"
      - text: "Integer additions cannot be vectorized"
  - id: "dotnet-vector-types"
    type: "multiple"
    prompt: "Which statements about SIMD types in .NET are correct? Select all that apply."
    explanation: |-
      `System.Numerics.Vector<T>` is the portable, size-agnostic type: the JIT picks its width for the current machine (for example 16 bytes with 128-bit SIMD, 32 bytes with AVX2), and `Vector<T>.Count` exposes the resulting lane count as a JIT-time constant. `Vector128<T>`, `Vector256<T>` and `Vector512<T>` in `System.Runtime.Intrinsics` have fixed widths, so `Vector128<float>` is always 128 / 32 = 4 lanes.

      "Always 512 bits" is wrong: the width follows the hardware and runtime configuration, and is commonly 128 or 256 bits.

      "Only runs on x86-64" is wrong: `Vector<T>` is portable and maps to NEON on Arm64, falling back to software when SIMD is unavailable.

      "Exactly its lane count" ignores remainders, memory bandwidth and the cost of combining lanes; the lane count is an upper bound.
    options:
      - text: "`Vector<T>` is always 512 bits wide on 64-bit processes"
      - text: "`Vector<T>.Count` is fixed by the JIT for the CPU the process runs on"
        correct: true
      - text: "`Vector128<float>` always holds exactly 4 floats"
        correct: true
      - text: "Code using `Vector<T>` only runs on x86-64 processors with AVX2 support"
      - text: "Using `Vector<T>` speeds a loop up by exactly its lane count"
---
## Learning objectives

- Compute lane counts from register and element widths.
- Structure a vector loop with a correct remainder.
- Decide whether SIMD can help by comparing the compute bound with the memory bound.
- Recognize the data layouts and operations (contiguous loads, not gathers) that SIMD rewards.

## The invariant

**SIMD** (single instruction, multiple data) instructions apply one operation to every lane of a wide register. The register width is fixed by the instruction set: 128 bits for SSE on x86-64 and NEON on Arm64, 256 bits for AVX2, 512 bits for AVX-512, and an implementation-chosen width between 128 and 2048 bits for Arm's scalable SVE. The number of lanes is

**lanes = register bits / element bits**

so a 256-bit register holds 8 floats, 16 shorts or 32 bytes. One vector add does the work of 8, 16 or 32 scalar adds.

Three conditions decide whether that work turns into speed:

1. **The data must be contiguous.** One vector load fills every lane from adjacent memory. Scattered data needs gathers, which are many loads in one instruction and no faster than the cache misses behind them.
2. **The loop must be compute-bound.** SIMD multiplies arithmetic throughput, not memory bandwidth. Once a loop streams data faster than DRAM can deliver it, more lanes only make the core wait.
3. **The operation order must be free to change.** Vectorizing a reduction regroups the operations. That is harmless for integers and changes rounding for floating point, so compilers do not do it to floating-point reductions unless told to.

Every vector loop also needs a **remainder**: when the length is not a multiple of the lane count, the last few elements are handled with scalar code or masked operations.

## Worked example

Summing floats with the portable .NET type, whose width the JIT picks for the machine:

```csharp
using System.Numerics;

static float SumSimd(ReadOnlySpan<float> a)
{
    var acc = Vector<float>.Zero;
    int i = 0, w = Vector<float>.Count;          // 8 on a 256-bit (AVX2) machine
    for (; i <= a.Length - w; i += w)
        acc += new Vector<float>(a.Slice(i, w));  // one load, 8 adds
    float s = Vector.Sum(acc);                   // combine the lanes
    for (; i < a.Length; i++) s += a[i];         // remainder
    return s;
}
```

For 1,000,003 floats with 8 lanes: 125,000 vector iterations and 3 scalar ones. Now scale up to a 1 GiB array (268,435,456 floats) on a 3 GHz core that can add 8 floats per cycle and stream 20 GB/s:

| Bound | Arithmetic | Time |
|---|---|---|
| Compute | 268,435,456 / 8 / 3 × 10^9 | ≈ 11.2 ms |
| Memory | 2^30 bytes / 20 × 10^9 bytes/s | ≈ 53.7 ms |

The loop is memory-bound, so it takes about 54 ms with 8 lanes, 16 lanes or a well-written scalar loop with several accumulators. For data already in cache, the compute bound would apply and SIMD would pay off fully. The result differs slightly from a scalar left-to-right sum because the additions are grouped per lane.

## Where this shows up today

As of November 2026, 128-bit NEON is baseline on every Arm64 CPU and newer Arm server cores add SVE or SVE2; on x86-64, AVX2 is near universal and AVX-512 is common on server processors from both Intel and AMD but absent from Intel's hybrid client chips. Runtimes hide much of this: .NET 8 and later expose `Vector128`, `Vector256` and `Vector512` alongside the portable `Vector<T>`, and the base libraries vectorize searching, copying and comparison for you.

## Pitfalls checklist

- Dropping or overrunning the remainder elements.
- Vectorizing a memory-bound loop and expecting a lane-count speedup.
- Expecting gathers over random indices to run at SIMD speed.
- Comparing a SIMD floating-point sum bit-for-bit with a scalar one.

## Key takeaways

- Lanes = register width / element width; contiguous loads fill all lanes at once.
- SIMD raises compute throughput only; memory bandwidth still bounds streaming loops.
- Floating-point reductions change rounding when vectorized, so compilers need permission.
- Portable vector types adapt to the hardware; fixed-width types do not.

## Sources

- Intel, *Intel 64 and IA-32 Architectures Software Developer's Manual* (SSE, AVX, AVX-512).
- Arm, *Arm Architecture Reference Manual for A-profile architecture* (Advanced SIMD and SVE).
- Microsoft, .NET API documentation for `System.Numerics.Vector<T>` and `System.Runtime.Intrinsics`.
- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (data-level parallelism).
