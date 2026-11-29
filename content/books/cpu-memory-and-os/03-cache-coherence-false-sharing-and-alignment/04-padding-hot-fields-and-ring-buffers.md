---
title: "Padding Hot Fields and Ring-Buffer Indexes"
questions:
  - id: "min-field-distance"
    type: "single"
    prompt: "Two 8-byte fields, each aligned to 8 bytes, are written by different threads. You cannot control where the containing object starts. What is the smallest distance between the fields' start offsets that guarantees they are never in the same 64-byte cache line?"
    explanation: |-
      Two addresses at least 64 bytes apart can never share a 64-byte line, because a line spans only 64 consecutive addresses. With distance 64 the first field starts at some `x` (a multiple of 8) and the second at `x + 64`, always in the next line. With anything less, some placement puts both in one line: at distance 56, a first field at the start of a line (offset 0) and the second at offset 56 share it.

      "56 bytes" works only if the first field happens to sit at offset 8 or later in its line; at offset 0 both fields share the line.

      "8 bytes" makes them adjacent, the classic false-sharing layout.

      "72 bytes" works but is not the minimum.
    options:
      - text: "56 bytes"
      - text: "8 bytes"
      - text: "72 bytes"
      - text: "64 bytes"
        correct: true
  - id: "ring-mask"
    type: "single"
    prompt: "A ring buffer has a capacity of 1,024 slots and uses an ever-increasing 64-bit sequence number, mapping it to a slot with `seq & (capacity - 1)`. Which slot does sequence number 5,000 use?"
    explanation: |-
      When the capacity is a power of two, `seq & (capacity − 1)` equals `seq mod capacity`, computed with one AND instead of a division. 1,024 − 1 = 1,023 is ten one-bits, so the mask keeps the low 10 bits: 5,000 − 4 × 1,024 = 5,000 − 4,096 = 904. Using monotonically increasing sequence numbers also makes "full" and "empty" unambiguous: full when `tail − head == capacity`, empty when they are equal.

      "5,000" forgets to wrap; the array has only 1,024 slots.

      "905" numbers slots from 1; slots are array indexes and start at 0.

      "1,023" is the mask itself.
    options:
      - text: "904"
        correct: true
      - text: "5,000"
      - text: "905"
      - text: "1,023"
  - id: "explicit-layout-size"
    type: "single"
    prompt: "A single-producer, single-consumer queue keeps its indexes in this struct:\n\n```csharp\n[StructLayout(LayoutKind.Explicit, Size = 384)]\nstruct Indexes\n{\n    [FieldOffset(128)] public long Head;   // written by the consumer\n    [FieldOffset(256)] public long Tail;   // written by the producer\n}\n```\n\nWhy not put `Head` at offset 0, `Tail` at offset 128, and set `Size = 136`?"
    explanation: |-
      Padding between `Head` and `Tail` separates the two writers from each other, but each field can still share a line, or a 128-byte prefetch pair, with whatever sits just before or after the struct: other fields of the containing object, the object header, or the next object on the heap. Placing `Head` 128 bytes from the start and leaving 128 bytes after `Tail` (256 + 8 = 264, up to 384) isolates both indexes on all sides, whatever the struct's starting address.

      "Multiples of 128" is not a rule; `FieldOffset` accepts any offset that respects the field type's requirements.

      "At least 384 bytes" is not a rule; `Size` can be any value large enough for the fields.

      "Offset 0 cannot be atomic" is false; offset 0 is naturally aligned for any start address the runtime gives a struct.
    options:
      - text: "`FieldOffset` values must be multiples of 128 for explicit structs used across threads"
      - text: "It keeps neighboring data off both indexes' lines"
        correct: true
      - text: "Explicit structs must be at least 384 bytes"
      - text: "A `long` at offset 0 cannot be written atomically"
  - id: "cached-head"
    type: "single"
    prompt: "In a single-producer, single-consumer ring buffer, the producer keeps a private copy of the consumer's `Head` and re-reads the shared `Head` only when its cached copy says the buffer looks full. What does this optimization save?"
    explanation: |-
      Every time the producer reads the shared `Head` after the consumer has written it, the line must be transferred from the consumer's cache (and the consumer's next write must invalidate the producer's copy). The cached copy is a conservative lower bound on `Head`: if it already shows free space, the producer can proceed without touching the shared line. Only when the cached value says "full" does it pay for a fresh read. With a buffer that is rarely full, almost all those transfers disappear. The consumer can do the same with the producer's `Tail`.

      "No memory-ordering guarantees" is wrong: publishing a slot and then advancing `Tail` still needs release ordering, and reading `Tail` before the slot needs acquire ordering.

      "The cost of the AND" is a single-cycle instruction, irrelevant next to a line transfer.

      "No `Head` field" is wrong; the consumer still writes `Head`, the producer just reads it less often.
    options:
      - text: "The need for any memory-ordering guarantees between the two threads"
      - text: "The cost of the AND operation that maps sequence numbers to slots"
      - text: "Most cross-core reads of the line the consumer keeps writing"
        correct: true
      - text: "Memory, because the buffer no longer needs a `Head` field"
  - id: "overpadding"
    type: "single"
    prompt: "To \"avoid false sharing\", a team pads the `Version` field of every `Order` object to its own 128 bytes. The service holds 10,000,000 orders, and each order is updated by one request thread at a time. What is the main effect?"
    explanation: |-
      Padding helps only where different cores write nearby data concurrently and continuously. Here each order is touched by one thread at a time, so its lines rarely bounce, while every order grows by about 120 bytes (128 minus the 8-byte field): 10,000,000 × 120 = 1,200,000,000 bytes ≈ 1.2 GB. Fewer orders fit per cache line and per page, so scans and the garbage collector both get slower. Reserve padding for a few known-hot, concurrently written fields such as queue indexes and per-core counters.

      "A large speedup" assumes contention that the access pattern does not have.

      "The runtime removes unused padding" is false: explicit layout and padding fields are honored.

      "Eliminates data races" confuses layout with synchronization; padding never makes concurrent writes safe.
    options:
      - text: "A large speedup, because every field now has its own cache line"
      - text: "No effect, because the runtime removes unused padding"
      - text: "Data races are eliminated, because padded fields cannot be written concurrently"
      - text: "About 1.2 GB of extra memory and worse cache density, for little or no benefit"
        correct: true
  - id: "worth-padding"
    type: "multiple"
    prompt: "Which fields are good candidates for padding onto their own cache lines? Select all that apply."
    explanation: |-
      Padding pays off when a field is written frequently by one core while other cores frequently read or write data nearby. A queue's `Tail` is written by the producer on every enqueue and read by the consumer; if the consumer's `Head` or other hot data shared its line, both would bounce on every operation. Per-core counters are written constantly by different cores, the textbook false-sharing case.

      "A read-only configuration value" lives happily in every core's cache in the Shared state; padding wastes space.

      "Fields only one thread touches" never cause coherence traffic between cores.

      "A flag written once at shutdown" causes one transfer in the program's lifetime.
    options:
      - text: "The producer's `Tail` index in a high-throughput producer-consumer queue"
        correct: true
      - text: "Per-core statistics counters that are incremented on every request"
        correct: true
      - text: "A configuration value that all threads read and nobody writes after startup"
      - text: "Fields of an object that only one thread ever touches"
      - text: "A flag written once during shutdown"
---
## Learning objectives

- Compute the spacing that guarantees two fields never share a line or a prefetch pair.
- Lay out producer and consumer indexes with explicit offsets and surrounding padding.
- Use power-of-two masking and cached indexes in ring buffers.
- Judge when padding is worth its memory cost.

## The invariant

Two addresses at least 64 bytes apart can never share a 64-byte line; two addresses at least 128 bytes apart can never share an aligned 128-byte pair. Because you rarely control where an object or array starts, padding must be computed from that worst case, and it must protect a hot field from **neighbors on both sides**, not only from its partner.

Some Intel cores have a spatial prefetcher that fetches lines in aligned 128-byte pairs, which Intel's optimization manual describes; some Arm64 implementations, including Apple silicon, report 128-byte lines. That is why libraries such as Rust's crossbeam pad to 128 bytes on x86-64 and Arm64, and why this section uses 128.

The classic consumer of this rule is the **single-producer, single-consumer ring buffer**:

- The buffer has a power-of-two capacity, so `seq & (capacity − 1)` maps a monotonically increasing sequence number to a slot with one AND.
- The consumer writes `Head`; the producer writes `Tail`. Each is read by the other side. If they share a line, every enqueue and dequeue bounces it, so each index gets its own padded region.
- Each side keeps a **cached copy** of the other side's index and re-reads the shared one only when the cached value suggests the buffer is full (producer) or empty (consumer). Most operations then touch only lines owned by their own core.
- Ordering still matters: the producer writes the slot, then publishes `Tail` with release semantics; the consumer reads `Tail` with acquire semantics before reading the slot (Chapter 5).

.NET has no `[Padding]` attribute. Padding is expressed with `[StructLayout(LayoutKind.Explicit, Size = N)]` and `[FieldOffset]`, or with explicit unused fields; the runtime honors both.

## Worked example

```csharp
[StructLayout(LayoutKind.Explicit, Size = 384)]
struct PaddedIndexes
{
    [FieldOffset(128)] public long Head;   // consumer writes; 128 bytes of slack before
    [FieldOffset(256)] public long Tail;   // producer writes; 120 bytes of slack after
}

sealed class SpscRing<T>
{
    private readonly T[] _slots;           // capacity must be a power of two
    private readonly long _mask;
    private PaddedIndexes _ix;
    private long _cachedHead;              // producer-private copy of Head

    public SpscRing(int capacityPow2) { _slots = new T[capacityPow2]; _mask = capacityPow2 - 1; }

    public bool TryEnqueue(T item)
    {
        long tail = _ix.Tail;
        if (tail - _cachedHead == _slots.Length)                    // looks full
        {
            _cachedHead = Volatile.Read(ref _ix.Head);              // refresh only now
            if (tail - _cachedHead == _slots.Length) return false;
        }
        _slots[tail & _mask] = item;
        Volatile.Write(ref _ix.Tail, tail + 1);                     // release: publish slot
        return true;
    }
}
```

| Design choice | Arithmetic | Result |
|---|---|---|
| Slot for sequence 5,000, capacity 1,024 | 5,000 & 1,023 | 904 |
| Distance between `Head` and `Tail` | 256 − 128 | 128 bytes |
| 64 per-core counters, padded to 128 bytes | 64 × 128 | 8 KB (vs 512 bytes unpadded) |

The cost of padding is small for a handful of hot fields and large if applied indiscriminately to millions of objects.

## Where this shows up today

As of November 2026, padding constants are platform-specific in widely used libraries: crossbeam's `CachePadded` uses 128 bytes on x86-64 and Arm64, libc++ reports 128 bytes for `std::hardware_destructive_interference_size` on Apple Arm64, and high-throughput queues such as the LMAX Disruptor pad their sequence counters in the same way.

## Pitfalls checklist

- Padding the two indexes apart but leaving them adjacent to other hot data.
- Using 64-byte padding on hardware that pairs lines for prefetching.
- Using non-power-of-two capacities with `&` masking.
- Padding every object "just in case" and losing cache density.

## Key takeaways

- 64 bytes apart guarantees separate lines; 128 bytes apart guarantees separate prefetch pairs.
- Pad hot fields on both sides, because object start addresses are not under your control.
- Power-of-two rings map sequence numbers with a mask; cached indexes avoid most cross-core reads.
- Pad only fields that are written often while other cores touch nearby data.

## Sources

- Intel, *Intel 64 and IA-32 Architectures Optimization Reference Manual* (spatial prefetcher, false sharing).
- Thompson, M., et al., "Disruptor: High performance alternative to bounded queues" (LMAX technical paper, 2011).
- Microsoft, .NET API documentation for `StructLayoutAttribute`, `FieldOffsetAttribute` and `Volatile`.
- crossbeam-utils documentation for `CachePadded`.
