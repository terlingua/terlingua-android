---
title: "Pointer Chasing Versus Contiguous Arrays"
questions:
  - id: "list-traversal-time"
    type: "single"
    prompt: "A linked list of 1,000,000 nodes is scattered randomly across a heap much larger than the caches, so each node visit is a DRAM miss of about 100 ns. An `int[]` with the same 1,000,000 values is scanned sequentially at about 10 GB/s. Roughly how long does each traversal take?"
    explanation: |-
      List: each visit needs the previous node's `next` pointer, so the misses are serial: 1,000,000 × 100 ns = 0.1 s = 100 ms. Array: 1,000,000 × 4 bytes = 4,000,000 bytes, streamed sequentially with the prefetcher running ahead, so bandwidth binds: 4 × 10^6 / 10 × 10^9 s = 0.4 ms. The ratio is about 250×, for exactly the same values.

      "100 ms for both" ignores that a sequential scan pays roughly one miss per 16 ints, and even those are prefetched.

      "0.1 ms for the list" uses 100 ps per miss, a thousand times too fast.

      "10 ms and 4 ms" slips factors of ten in both directions and hides the real 250× gap.
    options:
      - text: "About 100 ms for the list and about 0.4 ms for the array"
        correct: true
      - text: "About 100 ms for both, since both touch a million values"
      - text: "About 0.1 ms for the list and about 0.4 ms for the array"
      - text: "About 10 ms for the list and about 4 ms for the array"
  - id: "struct-vs-class-lines"
    type: "single"
    prompt: "You sum the `X` field over 1,000,000 points. Version A uses `Point[]` where `Point` is a 16-byte struct. Version B uses `List<PointRef>` where `PointRef` is a class and the objects are scattered, each on its own 64-byte line; the list's backing array holds 8-byte references. Roughly how many cache lines does each version touch?"
    explanation: |-
      A struct array stores the values inline and contiguously: 1,000,000 × 16 bytes = 16,000,000 bytes = 250,000 lines of 64 bytes, read sequentially. A list of class instances stores references: the backing array is 1,000,000 × 8 bytes = 125,000 lines, and every reference points to an object on a separate line, adding 1,000,000 lines that are reached by dependent loads. Total for B: 125,000 + 1,000,000 = 1,125,000 lines, and most of them are random misses rather than a stream.

      "250,000 for both" assumes the objects are packed contiguously, which the question rules out.

      "1,000,000 for A" charges one line per struct, but 4 structs share each line.

      "125,000 for A" uses 8-byte structs; `Point` is 16 bytes.
    options:
      - text: "About 250,000 for both"
      - text: "About 250,000 for A and about 1,125,000 for B"
        correct: true
      - text: "About 1,000,000 for A and about 1,000,000 for B"
      - text: "About 125,000 for A and about 1,000,000 for B"
  - id: "linkedlist-queue"
    type: "single"
    prompt: "A work queue uses `LinkedList<Job>`: producers call `AddLast`, consumers call `RemoveFirst`. Profiling shows the queue operations themselves are a hot spot with many cache misses. What is the best replacement?"
    explanation: |-
      Every `LinkedList<T>` operation allocates or frees a separate node object and updates pointers in neighboring nodes, each on its own cache line, and every node costs an object header and two links. An array-backed ring buffer stores items (or references) contiguously: enqueue writes the next slot, dequeue reads the oldest, and the head and tail move through adjacent memory that is usually already cached. It also allocates nothing in steady state.

      "`SortedSet<Job>`" is a balanced tree: each insert walks about log2(n) nodes and rebalances, more pointer chasing, and it imposes an order the queue did not need.

      "Add a lock" changes nothing about the memory access pattern; it only adds synchronization cost.

      "`Dictionary<int, Job>`" hashes keys into buckets and entries, which is more indirection than a queue needs and gives no cheap access to the oldest item.
    options:
      - text: "A `SortedSet<Job>` so jobs stay ordered"
      - text: "A `LinkedList<Job>` with a lock around each operation"
      - text: "An array-backed circular buffer such as `Queue<Job>`"
        correct: true
      - text: "A `Dictionary<int, Job>` keyed by sequence number"
  - id: "benchmark-vs-production"
    type: "single"
    prompt: "A `List<Node>` of class instances is traversed quickly in a microbenchmark that allocates all nodes in a tight loop. The same traversal is several times slower in a long-running production service. What is the most likely cause?"
    explanation: |-
      Managed runtimes allocate with a bump pointer, so objects created back to back land next to each other, several per cache line, and a traversal in allocation order behaves almost like an array scan. In a real service, nodes are created over time between unrelated allocations, survive different numbers of collections, and are added and removed in arbitrary order, so following the list visits scattered lines: one miss per node. Microbenchmarks that allocate everything in one loop hide this.

      "The JIT disables bounds-check elimination after a GC" is not a real behavior and would cost cycles, not cache misses.

      "Smaller cache lines in production" is wrong: line size is a hardware constant, 64 bytes on mainstream x86-64 servers and desktops alike.

      "Lists become linked lists" is false; `List<T>` is always a resizable array.
    options:
      - text: "The production JIT disables bounds-check elimination after the first garbage collection"
      - text: "Production servers run with smaller cache lines than development machines do by default"
      - text: "Lists become linked lists internally once they exceed a size threshold"
      - text: "Benchmark nodes were allocated adjacently; production nodes are scattered"
        correct: true
  - id: "tree-fanout-depth"
    type: "single"
    prompt: "An index over 1,000,000 keys is stored either as a balanced binary search tree (one key per node) or as a B-tree with about 16 children per node. Each node visit on the search path is a dependent DRAM miss. Roughly how many dependent node visits does one lookup need in each?"
    explanation: |-
      Height ≈ log_fanout(n). Binary: log2(1,000,000) ≈ 19.9, so about 20 dependent misses. B-tree with fanout 16: log16(1,000,000) = log2(1,000,000) / 4 ≈ 5. Each B-tree node holds many keys in contiguous memory (a few cache lines that are searched with independent loads), so the expensive dependent hops drop by about 4×. That is why databases and many in-memory indexes use wide nodes.

      "About 20 for both" ignores that fanout sets the depth.

      "About 1,000 and 16" uses square roots or fanout itself instead of logarithms.

      "About 10 and 2" halves both depths, as if n were about 1,000 rather than 1,000,000.
    options:
      - text: "About 20 for the binary tree and about 5 for the B-tree"
        correct: true
      - text: "About 20 for both"
      - text: "About 1,000 for the binary tree and about 16 for the B-tree"
      - text: "About 10 for the binary tree and about 2 for the B-tree"
  - id: "contiguous-structures"
    type: "multiple"
    prompt: "In .NET, which collections keep their element values in one contiguous block, so that iterating them is a sequential memory scan? Select all that apply."
    explanation: |-
      `List<int>` wraps a single `int[]`, and an array of structs stores each struct's fields inline, one after another. Iterating either reads adjacent memory, which the prefetcher streams.

      "`LinkedList<int>`" stores each value in a separately allocated node object, linked by pointers.

      "`List<PointRef>`" stores references contiguously, but the objects they refer to live elsewhere on the heap, so reading their fields is a pointer chase.

      "`SortedSet<int>`" is a red-black tree of node objects; iteration follows child and parent links.
    options:
      - text: "`LinkedList<int>`"
      - text: "`List<PointRef>`, where `PointRef` is a class with two `double` fields"
      - text: "`SortedSet<int>`"
      - text: "`List<int>`"
        correct: true
      - text: "`Point[]`, where `Point` is a two-`double` struct"
        correct: true
---
## Learning objectives

- Estimate traversal time for linked structures versus contiguous arrays.
- Count cache lines for arrays of structs versus lists of object references.
- Explain why microbenchmarks can hide pointer chasing that appears in production.
- Use wide nodes and arrays to reduce dependent misses.

## The invariant

A **contiguous** layout (an array, or a list backed by one) puts element `i + 1` right after element `i`. Iteration reads adjacent cache lines, each line serves several elements, and the hardware prefetcher fetches ahead of the loop. The cost is set by **bandwidth**.

A **linked** layout (linked lists, trees, graphs of objects) stores each element in a separate allocation and reaches the next one through a pointer stored in the current one. Every hop is a load whose address depends on the previous load, so out-of-order execution cannot overlap the misses and prefetchers, which recognize address patterns rather than pointers, cannot predict them. The cost is set by **latency**: one full miss per hop once the structure outgrows the caches.

Managed languages add a twist. In C# and Java, a collection of class instances is a contiguous array of **references**; the objects themselves sit wherever the allocator put them. A freshly allocated batch of objects is usually adjacent, because allocation is a bump of a pointer, but objects created over time, interleaved with other allocations and reordered by the program, end up scattered. Value types (`struct` in C#) stored in arrays avoid the indirection entirely.

When a linked structure is unavoidable, make each hop do more work: **wide nodes** (B-trees, unrolled lists, chunked arrays) hold many elements per node in contiguous memory, so the number of dependent misses falls from log2(n) to log_fanout(n).

## Worked example

```csharp
public struct Point { public double X, Y; }        // 16 bytes, stored inline
public sealed class PointRef { public double X, Y; } // object on the heap

double SumStruct(Point[] pts)
{
    double s = 0;
    foreach (ref readonly Point p in pts.AsSpan()) s += p.X;  // sequential
    return s;
}

double SumRefs(List<PointRef> pts)
{
    double s = 0;
    foreach (PointRef p in pts) s += p.X;           // one dependent load per element
    return s;
}
```

For 1,000,000 points, assuming scattered objects, about 100 ns per miss and about 10 GB/s of streaming bandwidth:

| Layout | Lines touched | Dominant cost | Estimate |
|---|---|---|---|
| `Point[]` | 16,000,000 / 64 = 250,000, sequential | bandwidth | ≈ 1.6 ms |
| `List<PointRef>` | 125,000 for references + 1,000,000 for objects | latency, partly overlapped | up to ≈ 100 ms |
| Linked list of 1,000,000 nodes | 1,000,000, strictly serial | latency | ≈ 100 ms |

`List<PointRef>` lands between the two: its references are known in advance, so some object misses overlap, but each object still costs a separate line. A plain `int[]` of 1,000,000 values (4 MB) streams in about 0.4 ms, 250 times faster than the linked list.

## Where this shows up today

As of November 2026, the major managed runtimes still allocate objects individually on the heap, and the way to remove the indirection is still to store values inline: `struct` arrays and `Span<T>` in C#, primitive arrays in Java. Database and search engines keep using B-tree and columnar layouts for the same reason: dependent misses, not instructions, dominate their lookups.

## Pitfalls checklist

- Choosing `LinkedList<T>` for queues or iteration-heavy code.
- Benchmarking linked structures that were allocated in one tight loop.
- Assuming a `List<SomeClass>` iterates as fast as an array of values.
- Using binary trees for large in-memory indexes where a wide-node tree would do.

## Key takeaways

- Contiguous data is bandwidth-bound; linked data is latency-bound, one miss per hop.
- Collections of class instances are arrays of references; the objects can be anywhere.
- Allocation order can hide pointer chasing in benchmarks and expose it in production.
- Wide nodes cut dependent misses from log2(n) to log_fanout(n).

## Sources

- Drepper, U., "What Every Programmer Should Know About Memory" (2007), sections on cache-conscious data structures.
- Hennessy, J. L., and Patterson, D. A., *Computer Architecture: A Quantitative Approach* (memory hierarchy).
- Comer, D., "The Ubiquitous B-Tree", *ACM Computing Surveys* 11(2), 1979.
- Microsoft, .NET documentation on value types and `Span<T>`.
