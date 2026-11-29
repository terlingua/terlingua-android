---
title: "Array-of-Structs Versus Struct-of-Arrays"
questions:
  - id: "aos-bytes-fetched"
    type: "single"
    prompt: "`Particle` is a 32-byte struct (eight 4-byte fields, one of them `Mass`). A loop sums `Mass` over a `Particle[]` of 1,000,000 elements that is not in cache. With 64-byte lines, roughly how many bytes come from memory?"
    explanation: |-
      Caches fetch whole lines, and with an array of structs every line holds complete particles: 64 / 32 = 2 particles per line. Reading one field from each particle therefore fetches every line of the array: 1,000,000 × 32 bytes = 32,000,000 bytes ≈ 32 MB, of which only the 4 MB of `Mass` values are used.

      "About 4 MB" counts only the bytes the loop uses, not the lines it must fetch.

      "About 64 MB" charges a full line per particle, but two particles share each line.

      "About 8 MB" assumes 8 bytes per particle, as if only `Mass` and one neighbor were fetched.
    options:
      - text: "About 4 MB"
      - text: "About 32 MB"
        correct: true
      - text: "About 64 MB"
      - text: "About 8 MB"
  - id: "useful-fraction"
    type: "single"
    prompt: "In the same 32-byte `Particle` array-of-structs layout, what fraction of each fetched 64-byte line does the `Mass`-only loop actually use?"
    explanation: |-
      Each line holds 2 particles, and the loop reads one 4-byte `Mass` from each: 2 × 4 = 8 useful bytes out of 64, that is 8 / 64 = 12.5%. Equivalently, 4 useful bytes per 32-byte struct. The other 87.5% of the memory traffic is wasted.

      "6.25%" counts only one 4-byte field per line (4 / 64), forgetting the second particle.

      "50%" counts the bytes of the particles touched as if all were used.

      "100%" is what a struct-of-arrays `Mass[]` array would achieve.
    options:
      - text: "6.25%"
      - text: "50%"
      - text: "12.5%"
        correct: true
      - text: "100%"
  - id: "aos-still-fine"
    type: "single"
    prompt: "A physics step reads and writes `X`, `Y`, `Z`, `VX`, `VY` and `VZ` (six of the eight 4-byte fields) for every particle in each iteration. A colleague proposes converting the 32-byte `Particle[]` to a struct of arrays for cache efficiency. What is the most accurate assessment?"
    explanation: |-
      Bytes used per particle: 6 × 4 = 24 of 32, that is 75% of every line fetched. For 1,000,000 particles the AoS loop moves 32 MB; six SoA arrays would move 6 × 4 MB = 24 MB. That is at most a 25% reduction, not 8×. SoA can still help this loop by making SIMD loads trivial, but the cache argument is weak when most fields are used together.

      "About 8×" applies the single-field ratio (32 / 4) to a loop that uses six fields.

      "Always needs more cache lines" is false: the SoA version moves 24 MB versus 32 MB here, and six sequential streams prefetch well.

      "Layout does not matter" ignores that the ratio of used to fetched bytes is exactly what layout controls.
    options:
      - text: "SoA will cut memory traffic by about 8×, as it does for single-field loops"
      - text: "SoA will make this loop slower, because six separate arrays always need more cache lines"
      - text: "Layout does not matter once a loop touches more than one field"
      - text: "Small gain: AoS already uses 75% of each line, so SoA saves ≤ 25%"
        correct: true
  - id: "hot-cold-split"
    type: "single"
    prompt: "A `Customer` struct holds `Id` (8 bytes), `Balance` (8 bytes) and 240 bytes of rarely used fields (address, notes). A nightly job scans 10,000,000 customers to total `Balance` and is slow. Which change cuts its memory traffic the most?"
    explanation: |-
      Each record is 8 + 8 + 240 = 256 bytes, four lines, and the scan needs one 8-byte field per record, so it fetches the line holding `Balance` from every record: 10,000,000 lines × 64 = 640 MB. Splitting hot from cold fields (hot/cold splitting) leaves 16-byte records, 4 per line: 10,000,000 × 16 = 160 MB, a 4× cut. A pure `Balance[]` column would need only 80 MB.

      "Convert to a class" adds a reference and an object header per customer and scatters the records.

      "Reorder so `Balance` comes first" still leaves one record per 256 bytes; the loop fetches one line per record either way.

      "Reverse order" changes direction, not the number of lines fetched.
    options:
      - text: "Move the cold fields out, leaving a 16-byte hot record"
        correct: true
      - text: "Convert `Customer` from a struct to a class"
      - text: "Reorder the fields so that `Balance` comes first"
      - text: "Process the array in reverse order"
  - id: "soa-simd"
    type: "single"
    prompt: "Why is a struct-of-arrays layout usually easier to vectorize with SIMD than an array of structs?"
    explanation: |-
      SIMD lanes are filled from adjacent memory. In SoA, `X[i]` to `X[i + 7]` are adjacent, so one 256-bit load gives eight `X` values, ready to be multiplied by eight `VX` values loaded the same way. In AoS, consecutive `X` values are 32 bytes apart with other fields in between, so the code needs gathers or shuffle sequences to collect them into a register.

      "Only arrays of primitive types" is wrong; SIMD instructions read raw memory, so any contiguous run of equal-sized values works.

      "Struct fields are not aligned, so loads fault" is wrong on two counts: fields are naturally aligned, and modern SIMD loads accept unaligned addresses.

      "Arrays of structs are stored column by column" is false; each struct's fields are stored together.
    options:
      - text: "SIMD instructions can only read from arrays of primitive types, never from structs"
      - text: "One load from the `X` array fills every lane with `X` values"
        correct: true
      - text: "Struct fields are not aligned, so SIMD loads fault on them"
      - text: "Arrays of structs are stored column by column"
  - id: "soa-costs"
    type: "multiple"
    prompt: "A team converts a `Particle[]` (eight 4-byte fields, 32 bytes each) into eight separate field arrays. Assuming 64-byte lines and data not in cache, which operations become more expensive after the change? Select all that apply."
    explanation: |-
      SoA spreads one record across eight arrays. A random lookup of a whole record therefore touches eight different lines (one per field array) instead of one 32-byte struct inside a single line, eight misses instead of one. Structural changes multiply too: inserting or removing in the middle must shift eight arrays instead of one, and keeping them in step is the programmer's job.

      "Summing `Mass`" gets cheaper: 4 MB per million particles instead of 32 MB.

      "Loading eight consecutive `X` values" becomes a single contiguous vector load; in AoS it needed a gather or shuffles.

      "Scanning `X` and `VX`" reads 8 of 32 bytes per particle; two dense streams (8 MB per million) beat fetching the whole AoS array (32 MB).
    options:
      - text: "Inserting a particle mid-array, shifting every field array"
        correct: true
      - text: "Summing `Mass` over all particles"
      - text: "Loading eight consecutive `X` values into one SIMD register"
      - text: "Scanning `X` and `VX` together over all particles"
      - text: "Reading all eight fields of one random particle"
        correct: true
---
## Learning objectives

- Compute the bytes a loop fetches under array-of-structs and struct-of-arrays layouts.
- Compute the fraction of each cache line a loop actually uses.
- Decide when splitting fields pays off and when it does not.
- Apply hot/cold splitting and connect layout to SIMD.

## The invariant

An **array of structs (AoS)** stores each record's fields together: `p[0].X, p[0].Y, …, p[1].X, p[1].Y, …`. A **struct of arrays (SoA)** stores each field in its own array: `X[0], X[1], …` and separately `Y[0], Y[1], …`. Both hold the same data. They differ in which bytes share a cache line.

Because caches fetch whole lines, a loop pays for every byte in every line it touches, used or not. The deciding quantity is

**bytes fetched = lines touched × line size**, compared with **bytes used**.

A loop that reads one field of every record in an AoS layout fetches the whole array; the same loop over SoA fetches only that field's array. A loop that uses most fields of each record gains little from SoA, because AoS already uses most of each line, and AoS keeps a record's fields together for random access by index.

Two related techniques sit between the extremes. **Hot/cold splitting** keeps frequently scanned fields in a compact record and moves rarely used ones to a parallel structure. **AoSoA** (blocks of, say, 8 records stored field by field) keeps SIMD-friendly runs while preserving some locality per record.

SoA also matches SIMD: one vector load from a field array fills every lane with consecutive values of that field, while AoS needs gathers or shuffles.

## Worked example

```csharp
public struct Particle                 // 8 × 4 bytes = 32 bytes, 2 per 64-byte line
{
    public float X, Y, Z, VX, VY, VZ, Mass;
    public int Id;
}

public sealed class Particles          // struct of arrays
{
    public float[] X, Y, Z, VX, VY, VZ, Mass;
    public int[] Id;
}
```

For 1,000,000 particles not in cache:

| Loop | AoS bytes fetched | SoA bytes fetched | Ratio |
|---|---|---|---|
| Sum `Mass` (4 of 32 bytes used) | 32 MB | 4 MB | 8× |
| Update position and velocity (24 of 32 bytes) | 32 MB | 24 MB | 1.33× |

The single-field loop uses 12.5% of each AoS line; the six-field loop uses 75%. Layout choice should follow the dominant loops, measured, not taste.

## Where this shows up today

As of November 2026, columnar storage is the default for analytics: Apache Arrow's in-memory format and Parquet files store each column contiguously, and columnar databases scan only the columns a query names. Entity-component-system game engines apply the same idea to game objects, grouping components by type so that per-frame systems stream through dense arrays.

## Pitfalls checklist

- Converting to SoA for loops that use nearly every field, and gaining little.
- Keeping large, rarely used fields inline in records that are scanned constantly.
- Forgetting that SoA makes random access to a whole record touch one line per field.
- Assuming that reordering fields changes the traffic of a full scan.

## Key takeaways

- Loops pay for whole lines; compare bytes fetched with bytes used.
- SoA wins for loops over a few fields; AoS is fine when most fields are used together.
- Hot/cold splitting is the cheap middle ground.
- SoA layouts make SIMD loads direct; AoS needs gathers or shuffles.

## Sources

- Drepper, U., "What Every Programmer Should Know About Memory" (2007), section on cache-conscious data layout.
- Intel, *Intel 64 and IA-32 Architectures Optimization Reference Manual* (data structure layout for SIMD).
- Apache Arrow, *Columnar Format* specification.
