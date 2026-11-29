---
title: "Race Conditions, Data Races and Atomic Read-Modify-Write"
questions:
  - id: "lost-update-minimum"
    type: "single"
    prompt: "Two threads each execute `count++` 1,000 times on a shared `int` that starts at 0, with no synchronization. Assume each `count++` is a separate load, add and store to memory. What is the smallest final value that is possible?"
    explanation: |-
      `count++` is three steps, and a thread can be delayed between its load and its store. Trace: T1 loads 0 and stalls. T2 completes 999 increments (count = 999). T1 stores 1, wiping out T2's work. T2 loads 1 and stalls. T1 completes its remaining 999 increments (count = 1,000). T2 stores 2. Final value: 2. Every store is a stale snapshot overwriting newer data: the **lost update**.

      "1,000" is the minimum people intuitively expect (one thread's work fully lost), but the interleaving above loses more.

      "0" is impossible: some store of a value of at least 1 is always last.

      "2,000" is the correct total, which only synchronization guarantees.
    options:
      - text: "1,000"
      - text: "2"
        correct: true
      - text: "0"
      - text: "2,000"
  - id: "what-is-a-data-race"
    type: "single"
    prompt: "Which situation is a *data race* in the sense of the C++, Java and .NET memory models?"
    explanation: |-
      A **data race** is two conflicting accesses to the same memory location (at least one a write) from different threads that are not ordered by synchronization. In C++ a data race is undefined behavior; in Java and .NET the program stays memory-safe, but the reader may see stale, reordered or (for wide types) torn values. Atomics, locks, `volatile` (in Java and C#) and thread start/join create the ordering that removes the race.

      "Two concurrent reads" do not conflict; reads alone never race.

      "Two `Interlocked.Increment` calls" are atomic operations, which by definition do not race with each other.

      "Different fields under the same lock" are neither the same location nor unordered.
    options:
      - text: "Two threads read the same field `x` at the same time without a lock"
      - text: "Two threads each call `Interlocked.Increment` on the same field at the same moment"
      - text: "A writes `x` while B reads `x`, with nothing ordering them"
        correct: true
      - text: "Two threads write different fields of an object under the same lock"
  - id: "check-then-act"
    type: "single"
    prompt: "A cache uses a `ConcurrentDictionary<string, Session>`:\n\n```csharp\nif (!_sessions.ContainsKey(id))\n    _sessions[id] = CreateSession(id);\nreturn _sessions[id];\n```\n\nUnder load, two requests for the same `id` sometimes end up holding different `Session` objects. Every dictionary call is thread-safe. What is wrong?"
    explanation: |-
      This is a **race condition** without a data race: each call is individually atomic, but correctness needs the pair "check, then insert" to be atomic, and nothing makes it so. Both threads see the key missing, both create a session, both store, and each may return a different one. The fix is a single atomic operation such as `_sessions.GetOrAdd(id, CreateSession)`, which stores at most one value and returns that stored value to every caller (the factory may still run more than once, so wrap it in `Lazy<T>` if creation must happen exactly once).

      "Not safe for concurrent writes" is false; that is what `ConcurrentDictionary` is for.

      "The setter corrupts the dictionary" is false; the internal state stays consistent.

      "`ContainsKey` is stale" misses the point: even a perfectly fresh answer is out of date by the time the insert runs.
    options:
      - text: "`ConcurrentDictionary` is not safe for concurrent writes to the same key from two threads"
      - text: "The indexer setter is not atomic, so the dictionary becomes corrupted"
      - text: "`ContainsKey` returns stale results because it skips the lock"
      - text: "The check and the insert are not one atomic step"
        correct: true
  - id: "torn-long"
    type: "single"
    prompt: "In a 32-bit process, a `long` field holds `0x00000000_FFFFFFFF`. One thread stores `0x00000001_00000000` into it with a plain assignment while another thread reads it with a plain read. Which value could the reader observe even though no thread ever wrote it?"
    explanation: |-
      On a 32-bit platform, a 64-bit plain store or load may be performed as two 32-bit halves. The ECMA-335 specification guarantees atomicity only for properly aligned values up to the native word size, so `long` and `double` can tear there. If the reader takes the new high half (`0x00000001`) and the old low half (`0xFFFFFFFF`), it sees `0x00000001_FFFFFFFF`, a value nobody wrote; the opposite mix, `0x00000000_00000000`, is also possible. Use `Interlocked.Read` and `Interlocked.Exchange` (or a lock) for 64-bit values shared on 32-bit platforms.

      "`0x00000000_FFFFFFFF`" is the old value, a legitimate (if stale) result.

      "`0x00000001_00000000`" is the new value, also legitimate.

      "`0x00000002_00000000`" cannot be assembled from halves of either value.
    options:
      - text: "`0x00000001_FFFFFFFF`"
        correct: true
      - text: "`0x00000000_FFFFFFFF`"
      - text: "`0x00000001_00000000`"
      - text: "`0x00000002_00000000`"
  - id: "fix-the-counter"
    type: "single"
    prompt: "Eight threads each add 1 to a shared `long total` one million times. Which implementation always ends with exactly 8,000,000 and uses no lock?"
    explanation: |-
      `Interlocked.Increment` is an atomic **read-modify-write**: the load, add and store happen as one indivisible operation on the cache line (a `lock`-prefixed instruction on x86-64, an atomic add or a load-linked/store-conditional loop on Arm64). No other write can slip in between, so no update is lost: 8 × 1,000,000 = 8,000,000.

      "`volatile` `total++`" makes each load and store individually ordered and visible, but the increment is still load, add, store, so updates are lost.

      "`Volatile.Write(…, Volatile.Read(…) + 1)`" is the same three-step sequence spelled out.

      "Inside `try`/`finally`" has nothing to do with atomicity.

      "`total++` followed by a full barrier" orders the store with later accesses but still lets another thread's increment slip between the load and the store.
    options:
      - text: "`Interlocked.Increment(ref total)` in each iteration"
        correct: true
      - text: "`total++` with `total` declared `volatile`"
      - text: "`Volatile.Write(ref total, Volatile.Read(ref total) + 1)`"
      - text: "`total = total + 1` inside a `try`/`finally` block"
      - text: "`total++` followed by `Thread.MemoryBarrier()`"
  - id: "which-are-rmw"
    type: "multiple"
    prompt: "Which .NET operations perform an atomic read-modify-write on a shared variable? Select all that apply."
    explanation: |-
      The `Interlocked` methods map to hardware atomic instructions that read, modify and write a location indivisibly. `Add` returns the new value; `CompareExchange` writes `newValue` only if the current value equals `expected` and returns what it found, the building block of lock-free algorithms.

      "`x += 5` on a `volatile int`" compiles to a volatile load, an add and a volatile store: three steps, with a window for lost updates.

      "`Volatile.Write(ref x, x + 5)`" reads `x` with a plain read and writes with release semantics; still not atomic as a whole.

      "`x = Volatile.Read(ref x) + 5`" uses an acquire read and a plain write; again two separate accesses.
    options:
      - text: "`x += 5` where `x` is a `volatile int` field"
      - text: "`Interlocked.Add(ref x, 5)`"
        correct: true
      - text: "`Interlocked.CompareExchange(ref x, v, expected)`"
        correct: true
      - text: "`Volatile.Write(ref x, x + 5)`"
      - text: "`x = Volatile.Read(ref x) + 5`"
---
## Learning objectives

- Trace interleavings that lose updates, including the worst case.
- Define a data race precisely and distinguish it from a race condition.
- Recognize torn reads of values wider than the native word.
- Use atomic read-modify-write operations to make updates indivisible.

## The invariant

A statement like `count++` is not one action. It is a **load**, an **add** and a **store**, and a thread can be preempted or delayed between them. When two threads interleave those steps on the same variable, one thread's store can overwrite the other's newer value: a **lost update**. Lamport-style reasoning about all possible interleavings, not intuition about "usually", decides what a concurrent program can do.

Two distinct bugs hide behind the word "race":

- A **data race** is a pair of conflicting accesses (same location, at least one write, different threads) not ordered by synchronization. The C++ memory model makes it undefined behavior; Java and .NET keep memory safety but allow stale, reordered or torn results.
- A **race condition** is any bug where correctness depends on timing. It can occur with no data race at all: two individually atomic operations (check, then insert) that need to be atomic together.

**Atomic read-modify-write (RMW)** operations fix the first kind for single variables. The hardware performs the load and the store as one indivisible step on an exclusively owned cache line: `lock xadd` and `lock cmpxchg` on x86-64; `LDADD`, `CAS` or load-exclusive/store-exclusive loops on Arm64. .NET exposes them as `Interlocked`; C++ as `std::atomic`; Java as `AtomicLong` and `VarHandle`. Compound invariants spanning several variables need a lock or a different design.

Atomicity of plain accesses is also limited by width: ECMA-335 guarantees atomic reads and writes only for properly aligned values no larger than the native word, so a `long` can **tear** in a 32-bit process.

## Worked example

```csharp
static int _count;

static void Unsafe()  { for (int i = 0; i < 1000; i++) _count++; }                        // lost updates
static void Safe()    { for (int i = 0; i < 1000; i++) Interlocked.Increment(ref _count); } // always +1000

// Running two Unsafe threads: any result from 2 to 2,000 is possible.
// Running two Safe threads: always 2,000.
```

| Interleaving step | T1 | T2 | `count` |
|---|---|---|---|
| 1 | load 0 | | 0 |
| 2 | (stalled) | 999 full increments | 999 |
| 3 | store 1 | | 1 |
| 4 | | load 1 (stalls) | 1 |
| 5 | 999 full increments | | 1,000 |
| 6 | | store 2 | 2 |

Torn 64-bit read on a 32-bit platform: old `0x00000000_FFFFFFFF`, new `0x00000001_00000000`; a reader combining the new high half with the old low half sees `0x00000001_FFFFFFFF`.

## Where this shows up today

As of November 2026, the tools that find these bugs are mature: ThreadSanitizer (in Clang and GCC, and Go's `-race`) detects data races at run time in native code, and .NET analyzers flag some non-atomic patterns, but race conditions between atomic operations still need design review and stress tests. 32-bit processes are rare on servers but remain on some embedded and Arm devices.

## Pitfalls checklist

- Using `++` or `+=` on shared counters without `Interlocked`.
- Treating thread-safe collections as making multi-step logic atomic.
- Assuming `volatile` makes read-modify-write atomic.
- Sharing `long` or `double` fields between threads in 32-bit processes with plain accesses.

## Key takeaways

- `x++` is load, add, store; interleavings can lose almost all updates.
- A data race is unordered conflicting access; a race condition is a timing-dependent bug, possibly without a data race.
- Atomic RMW instructions make one update indivisible; compound invariants need more.
- Plain accesses wider than the native word may tear.

## Sources

- Lamport, L., "How to Make a Multiprocessor Computer That Correctly Executes Multiprocess Programs", *IEEE Transactions on Computers* C-28(9), 1979.
- ISO C++ standard, [intro.races] (data races, undefined behavior).
- ECMA-335, *Common Language Infrastructure*, Partition I (atomicity of memory accesses).
- Microsoft, .NET API documentation for `System.Threading.Interlocked` and `ConcurrentDictionary<TKey, TValue>.GetOrAdd`.
