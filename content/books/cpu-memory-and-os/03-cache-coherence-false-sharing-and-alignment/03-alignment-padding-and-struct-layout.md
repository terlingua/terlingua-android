---
title: "Alignment, Padding and Struct Layout"
questions:
  - id: "sizeof-byte-int-byte"
    type: "single"
    prompt: "Under natural alignment (each field at a multiple of its own size; struct size a multiple of its largest field's alignment), what is the size of a sequential struct with fields `byte a; int b; byte c;`?"
    explanation: |-
      Lay out the fields in order. `a` at offset 0 (1 byte). `b` needs a multiple of 4, so 3 bytes of padding and `b` at 4 (bytes 4–7). `c` at 8. Fields end at 9. The struct's alignment is the largest field alignment, 4, so its size rounds up to 12, leaving 3 bytes of tail padding. The tail padding exists so that in an array every element's `b` is also 4-aligned.

      "6 bytes" adds field sizes (1 + 4 + 1) and ignores all padding.

      "8 bytes" pads `b` correctly but forgets that `c` follows it.

      "9 bytes" stops at the end of the last field and omits tail padding.
    options:
      - text: "6 bytes"
      - text: "8 bytes"
      - text: "12 bytes"
        correct: true
      - text: "9 bytes"
  - id: "offset-of-field"
    type: "single"
    prompt: "Under natural alignment, a sequential struct has fields `short a; double b; int c;`. What are the offset of `c` and the size of the struct?"
    explanation: |-
      `a` at 0 (2 bytes). `b` must be 8-aligned: 6 bytes of padding, `b` at 8 (bytes 8–15). `c` is 4-aligned and 16 is a multiple of 4: `c` at 16 (bytes 16–19). The largest alignment is 8, so the size rounds 20 up to 24.

      "Offset 10, size 14" packs the fields with no padding at all.

      "Offset 16, size 20" forgets the tail padding that keeps `b` aligned in arrays.

      "Offset 12, size 16" aligns `b` to 4 instead of 8.
    options:
      - text: "`c` at offset 10; size 14"
      - text: "`c` at offset 16; size 20"
      - text: "`c` at offset 12; size 16"
      - text: "`c` at offset 16; size 24"
        correct: true
  - id: "reorder-saves"
    type: "single"
    prompt: "A sequential struct declares `byte A; long B; byte C; int D; short E;`. Reordering the fields from largest to smallest alignment (`long B; int D; short E; byte A; byte C;`) changes its size from what to what?"
    explanation: |-
      Original: `A` 0; pad 7; `B` 8–15; `C` 16; pad 3; `D` 20–23; `E` 24–25; end 26, rounded to a multiple of 8 = 32 bytes, with 16 bytes of padding. Sorted: `B` 0–7; `D` 8–11; `E` 12–13; `A` 14; `C` 15; end 16, already a multiple of 8. Same 16 bytes of data, half the memory, and twice as many elements per cache line (2 versus 4).

      "Order does not matter" is the misconception this exercise disproves; padding depends on field order.

      "From 26 bytes" stops at the end of the last field and omits tail padding.

      "From 32 to 24" reorders only partly, leaving some interior padding.
    options:
      - text: "From 32 bytes to 16 bytes"
        correct: true
      - text: "From 16 bytes to 16 bytes; order does not matter"
      - text: "From 26 bytes to 16 bytes"
      - text: "From 32 bytes to 24 bytes"
  - id: "array-stride"
    type: "single"
    prompt: "A struct has fields `long a; byte b;`. How many bytes does an array of 1,000 of them occupy (element data only, natural alignment)?"
    explanation: |-
      `a` occupies 0–7 and `b` sits at 8, so fields end at 9; with 8-byte alignment the size rounds up to 16. In an array, element `i` starts at `16i`, so tail padding is paid in every element: 1,000 × 16 = 16,000 bytes, of which 7,000 are padding. The tail padding is what keeps each element's `a` 8-aligned.

      "9,000 bytes" uses the unpadded field total as the stride, which would misalign every other element's `long`.

      "9,007 bytes" pads only after the last element, as if padding were a one-time cost.

      "12,000 bytes" rounds to 4 instead of 8.
    options:
      - text: "9,000 bytes"
      - text: "16,000 bytes"
        correct: true
      - text: "9,007 bytes"
      - text: "12,000 bytes"
  - id: "pack-one-tradeoff"
    type: "single"
    prompt: "To save memory, a team adds `[StructLayout(LayoutKind.Sequential, Pack = 1)]` to a struct with fields `byte Flag; long Timestamp;`, so `Timestamp` sits at offset 1. Other threads read `Timestamp` while one thread updates it. What new risk does this introduce?"
    explanation: |-
      Natural alignment is what makes an 8-byte load or store a single, indivisible access on x86-64 and Arm64. With `Pack = 1`, `Timestamp` occupies offsets 1–8 within the struct; in an array of these 9-byte structs, some elements' `Timestamp` cross a 64-byte line boundary. A misaligned access that splits across lines is performed as two accesses, so a concurrent reader can observe a torn value, and the CLI only guarantees atomic reads and writes for properly aligned values up to the native word size. Split accesses are also slower. Packing trades size for both correctness under concurrency and speed.

      "Packing adds a header" is backwards; packing removes padding and makes the struct smaller (9 bytes here instead of 16).

      "The JIT refuses misaligned `long`" is false; x86-64 and Arm64 handle unaligned ordinary loads in hardware.

      "GC cannot move packed structs" is false; the GC moves objects regardless of their field layout.
    options:
      - text: "The struct now uses more memory, because packing adds a header and a length field"
      - text: "The JIT will refuse to compile code that reads a misaligned `long`"
      - text: "`Timestamp` can straddle two lines and be read torn"
        correct: true
      - text: "Garbage collection cannot move structs with `Pack = 1`"
  - id: "dotnet-layout-rules"
    type: "multiple"
    prompt: "Which statements about field layout in .NET are correct? Select all that apply."
    explanation: |-
      Classes get `LayoutKind.Auto` by default, so the CLR is free to arrange their fields, and it groups references and sorts fields to minimize padding. C# applies `LayoutKind.Sequential` to structs by default, but Microsoft's documentation states that for non-blittable types (for example, structs containing object references) `Sequential` controls only the marshaled layout, not the layout in managed memory; for blittable structs it controls both.

      "C# structs use `Auto` by default" is wrong: the C# compiler emits `Sequential` for structs.

      "`Pack = 1` makes access faster" is wrong: it causes misaligned fields, which can split across cache lines and are slower and not guaranteed atomic.

      "`sizeof` includes a header" is wrong: structs stored inline carry no header; only boxed copies and class instances have one.
    options:
      - text: "`LayoutKind.Sequential` fixes managed layout only for blittable structs"
        correct: true
      - text: "C# structs use `LayoutKind.Auto` unless you specify otherwise"
      - text: "`Pack = 1` makes field access faster because there is no padding"
      - text: "A struct's `sizeof` includes an object header and a type pointer"
      - text: "The runtime may reorder the fields of a class to reduce padding"
        correct: true
---
## Learning objectives

- Apply natural-alignment rules to compute field offsets, padding and struct size.
- Shrink a struct by reordering fields and explain tail padding in arrays.
- Explain why misaligned fields from packing can be slow and non-atomic.
- State what `LayoutKind.Sequential`, `Auto` and `Explicit` guarantee in .NET.

## The invariant

Processors load and store most efficiently, and indivisibly, when a value of size `n` sits at an address that is a multiple of `n` (for power-of-two sizes up to the word size). Compilers and runtimes therefore apply **natural alignment** to struct fields, following the platform ABI (the System V x86-64 psABI on Linux, the Arm AAPCS64, the Windows x64 ABI; all agree for basic types):

1. Each field is placed at the next offset that is a multiple of its alignment (1 for `byte`, 2 for `short`, 4 for `int`/`float`, 8 for `long`/`double`/references on 64-bit).
2. The struct's alignment is the largest alignment of its fields.
3. The struct's size is rounded up to a multiple of its alignment (**tail padding**), so that every element of an array is aligned too.

Padding depends on **order**. Declaring fields from largest to smallest alignment removes interior padding; the sizes of the fields never change, only the gaps.

In .NET, `[StructLayout]` selects the rule:

| Layout | Default for | Managed layout |
|---|---|---|
| `Sequential` | C# structs | declaration order with natural alignment, for blittable structs; runtime's choice otherwise |
| `Auto` | classes | runtime reorders fields to reduce padding |
| `Explicit` | none (opt in) | exactly the `[FieldOffset]` you give |

`Pack = n` caps alignment at `n` bytes, removing padding at the cost of misaligned fields. A misaligned field that straddles a cache line takes two accesses: slower, and not atomic for concurrent readers.

## Worked example

```csharp
[StructLayout(LayoutKind.Sequential)]
struct Wasteful                // offsets: A 0, B 8, C 16, D 20, E 24 -> size 32
{
    public byte A;   // 0, then 7 bytes padding
    public long B;   // 8..15
    public byte C;   // 16, then 3 bytes padding
    public int D;    // 20..23
    public short E;  // 24..25, then 6 bytes tail padding
}

[StructLayout(LayoutKind.Sequential)]
struct Compact                 // offsets: B 0, D 8, E 12, A 14, C 15 -> size 16
{
    public long B; public int D; public short E; public byte A; public byte C;
}
```

| Struct | Data bytes | Size | Padding | Per 64-byte line | 1,000,000 elements |
|---|---|---|---|---|---|
| `Wasteful` | 16 | 32 | 16 | 2 | 32 MB |
| `Compact` | 16 | 16 | 0 | 4 | 16 MB |
| `Wasteful` with `Pack = 1` | 16 | 16 | 0 | 4, some split across lines | 16 MB |

These offsets and sizes were verified for the equivalent C structs with `sizeof` and `offsetof` under gcc on x86-64 (see this book's build report); `Unsafe.SizeOf<T>()` reports the same values in .NET for blittable sequential structs.

## Where this shows up today

As of November 2026, the major 64-bit ABIs (System V for x86-64, AAPCS64 for Arm64, and Windows x64) all use natural alignment for primitive types, so the rules above produce the same layouts on Linux, macOS and Windows for blittable structs. Tools such as `pahole` (for C and kernel structs) and `ObjectLayoutInspector` (for .NET) print offsets and holes directly.

## Pitfalls checklist

- Declaring small and large fields alternately in hot structs and doubling their size.
- Forgetting tail padding when computing array sizes or interop buffers.
- Using `Pack = 1` on data that is read concurrently or accessed in hot loops.
- Assuming `Sequential` fixes the managed layout of a struct that contains references.

## Key takeaways

- Each field aligns to its size; the struct aligns to its largest field and pads its tail.
- Order fields from largest to smallest alignment to remove interior padding.
- Packing saves bytes but creates misaligned, possibly line-splitting, non-atomic fields.
- .NET classes are reordered by the runtime; structs are sequential, and fully fixed only when blittable.

## Sources

- *System V Application Binary Interface, AMD64 Architecture Processor Supplement* (data representation, alignment).
- Arm, *Procedure Call Standard for the Arm 64-bit Architecture (AAPCS64)* (data types and alignment).
- Microsoft, .NET API documentation for `StructLayoutAttribute` and `LayoutKind`.
- ECMA-335, *Common Language Infrastructure*, Partition I (atomic reads and writes of aligned values).
