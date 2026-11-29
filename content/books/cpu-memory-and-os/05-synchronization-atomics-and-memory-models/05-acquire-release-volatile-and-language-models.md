---
title: "Acquire, Release, volatile and Language Memory Models"
questions:
  - id: "publish-pattern"
    type: "single"
    prompt: "A producer fills a buffer and then signals a consumer:\n\n```csharp\n_data = ComputeResult();   // plain write\n_ready = true;             // signal\n// consumer:\nif (_ready) Use(_data);\n```\n\nWhat is the minimal correct way to make the consumer see the complete `_data` whenever it sees `_ready == true`?"
    explanation: |-
      This is the message-passing pattern. A **release** write of the flag guarantees that every earlier write (here `_data`) becomes visible no later than the flag; an **acquire** read of the flag guarantees that later reads (here `_data`) happen after it. Together they create a happens-before edge from the producer's write of `_data` to the consumer's read. Both halves are needed: release on the signal, acquire on the check.

      "`Volatile.Write` on `_data`" orders writes *before* `_data`, not the later flag write, so the flag can still become visible first.

      "A fence only in the consumer" leaves the producer free to make `_ready` visible before `_data`.

      "Coherence keeps both consistent" confuses per-location agreement with ordering across two locations.
    options:
      - text: "Write `_data` with `Volatile.Write`; leave `_ready` as a plain field"
      - text: "Release-write `_ready`; acquire-read `_ready`"
        correct: true
      - text: "Put `Interlocked.MemoryBarrier()` only in the consumer"
      - text: "No change is needed, because cache coherence keeps both fields consistent"
  - id: "cpp-volatile"
    type: "single"
    prompt: "C++ code signals another thread with `volatile bool ready;`, writing data first and then `ready = true`; the reader spins on `ready` and then reads the data. What does the C++ standard say about this program?"
    explanation: |-
      In C and C++, `volatile` means "this access is observable", for memory-mapped I/O and signal handlers: the compiler must not elide or merge it. It does not make an access atomic and does not create inter-thread ordering. Conflicting non-atomic accesses from two threads are a data race, which [intro.races] makes undefined behavior. `std::atomic<bool>` with `store(true, std::memory_order_release)` and `load(std::memory_order_acquire)` is the correct tool.

      "`volatile` makes accesses atomic and ordered" is the misconception; that meaning belongs to Java's and C#'s `volatile`, not C++'s.

      "Correct on x86-64" mixes hardware with the language: the compiler may still reorder or hoist the accesses, and the program is undefined regardless of the CPU.

      "Correct if the data is also `volatile`" orders volatile accesses only relative to each other at compile time; it still creates no happens-before relation between threads.
    options:
      - text: "It is correct, because `volatile` makes accesses atomic and ordered"
      - text: "It is correct on x86-64 and undefined only on Arm64"
      - text: "A data race (UB); use `std::atomic<bool>`"
        correct: true
      - text: "It is correct, but only if the data is also declared `volatile`"
  - id: "csharp-volatile-meaning"
    type: "single"
    prompt: "Which guarantee does a C# `volatile` field provide?"
    explanation: |-
      The C# compiler emits `volatile.`-prefixed IL for volatile fields, and the .NET memory model gives such reads acquire semantics (no later access moves before them) and such writes release semantics (no earlier access moves after them). That is exactly what the message-passing pattern needs.

      "Sequentially consistent, including store→load" is wrong: a volatile write followed by a volatile read of another field may still be reordered; a full fence is needed for that.

      "`x++` becomes atomic" is wrong: the .NET memory-model documentation states that volatile semantics do not by themselves imply atomicity; use `Interlocked`.

      "Bypasses the caches" is wrong: volatile accesses use the caches normally; coherence keeps them up to date.
    options:
      - text: "All reads and writes are sequentially consistent, including store→load order"
      - text: "Compound operations such as `x++` become atomic"
      - text: "The field bypasses the CPU caches and is read from DRAM"
      - text: "Reads have acquire semantics and writes have release semantics"
        correct: true
  - id: "relaxed-counter"
    type: "single"
    prompt: "In C++, many threads increment a statistics counter with `hits.fetch_add(1, std::memory_order_relaxed)`, and the main thread prints it after joining all the threads. Is the relaxed ordering correct here?"
    explanation: |-
      Every atomic read-modify-write, whatever its memory order, is atomic with respect to the same variable, and all RMWs on one atomic form a single modification order, so no increment is lost. Relaxed only means the increments impose no ordering on *other* memory, which nobody relies on here. Thread `join` synchronizes-with the end of each thread, so the final read sees every increment. Relaxed is the right, cheapest choice for pure counters.

      "Relaxed increments lose updates" confuses ordering with atomicity.

      "Reordered past `join`" is wrong: `join` creates a happens-before edge.

      "Only correct on x86-64" ties a language-level guarantee to hardware; it is correct on every platform.
    options:
      - text: "Yes: atomicity suffices, and `join` orders the read"
        correct: true
      - text: "No: relaxed increments can lose updates under contention"
      - text: "No: relaxed atomics can be reordered past `join`, so the count may be low"
      - text: "Yes, but only on x86-64, where relaxed is the same as sequentially consistent"
  - id: "java-dcl"
    type: "single"
    prompt: "A Java singleton uses double-checked locking with a plain field:\n\n```java\nprivate static Helper helper;\nstatic Helper get() {\n    if (helper == null) {\n        synchronized (Lock.class) {\n            if (helper == null) helper = new Helper();\n        }\n    }\n    return helper;\n}\n```\n\nUnder the Java Memory Model, what can go wrong, and what is the standard fix?"
    explanation: |-
      The unsynchronized first read is a data race. Without a happens-before edge, the JMM allows the write of the reference to become visible before the writes inside the constructor, so a second thread can take the fast path and use a partly initialized object. Declaring the field `volatile` (since Java 5's JSR-133 model) makes the write a release and the read an acquire, which fixes it; the initialization-on-demand holder idiom is an alternative. (.NET's documented memory model gives object-reference stores release semantics with respect to the new object's fields, so the same pattern with a plain field is documented as safe there; Java gives no such guarantee for non-`final` fields.)

      "Two instances can be created" is prevented by the second check inside the lock.

      "The first check throws" is wrong: comparing with null never throws.

      "`synchronized` makes every read safe" covers only reads made while holding the lock; the fast-path read is outside it.
    options:
      - text: "Two `Helper` instances can be created; synchronize the whole method instead"
      - text: "Readers may see a half-built `Helper`; make `helper` `volatile`"
        correct: true
      - text: "The first check throws when `helper` is null; remove it"
      - text: "Nothing; `synchronized` makes every read of `helper` safe"
  - id: "arm64-port-bug"
    type: "single"
    prompt: "A service that passes messages between threads with plain field writes and reads has run correctly for years on x86-64. After moving to Arm64 servers, consumers occasionally see the \"ready\" flag set but stale data. Why did the bug surface only now?"
    explanation: |-
      x86-64's TSO model never reorders a store with an earlier store or a load with an earlier load, so "write data, write flag" and "read flag, read data" happen to work in hardware even without annotations (the compiler could still break them). Arm64 is weakly ordered: without release/acquire or barriers, the flag store can become visible before the data store, and the data load can be satisfied before the flag load. The program always had a data race; weaker hardware exposed it. The fix is the same on both: release on the signal, acquire on the check.

      "Arm64 caches are not coherent" is false: Arm64 servers are fully cache-coherent; the issue is ordering across locations.

      "Arm64 lacks atomics" is false: it has load-acquire/store-release instructions (`LDAR`, `STLR`) and LSE atomics.

      "Faster cores break timing assumptions" may change how often a race shows, but the stale-data symptom comes from reordering, not speed.
    options:
      - text: "Arm64 caches are not coherent, so writes from other cores may never arrive"
      - text: "Arm64 lacks atomic instructions, so the runtime emulates them incorrectly"
      - text: "x86-64 hid the missing release/acquire; Arm64 reorders"
        correct: true
      - text: "Arm64 cores run faster, so the code's timing assumptions break"
---
## Learning objectives

- Implement message passing with release writes and acquire reads.
- Explain what `volatile` means in C/C++ versus C# and Java.
- Pick the weakest correct memory order, including relaxed for pure counters.
- Explain why weakly ordered hardware exposes data races that x86-64 hides.

## The invariant

Language memory models replace "whatever the hardware does" with a portable contract, built on **happens-before**: if a write happens-before a read of the same location, the read sees that write or a later one. Synchronization creates happens-before edges; plain accesses do not.

The workhorse is the **release/acquire** pair:

- A **release** write (store-release) guarantees that all earlier reads and writes in that thread are visible before it.
- An **acquire** read (load-acquire) guarantees that all later reads and writes happen after it.
- If an acquire read sees the value written by a release write, everything before the release happens-before everything after the acquire.

**Sequentially consistent** atomics add a single total order of all such operations (and forbid store→load reordering); **relaxed** atomics keep only atomicity on one variable. Most code needs release/acquire for publication, relaxed for counters, and sequential consistency rarely.

How languages spell it:

| Language | Release / acquire | Relaxed | Meaning of `volatile` |
|---|---|---|---|
| C++ (C++11 on) | `std::atomic` with `memory_order_release` / `_acquire` | `memory_order_relaxed` | I/O and signal handlers only; no inter-thread ordering |
| Rust | `Ordering::Release` / `Acquire` (C++20 model) | `Ordering::Relaxed` | `read_volatile` for device memory only |
| Java (JSR-133, Java 5 on) | `volatile` field (sequentially consistent), `VarHandle` modes | `VarHandle` opaque/plain | sequentially consistent field accesses |
| .NET | `Volatile.Write` / `Volatile.Read`, `volatile` fields | plain accesses with `Interlocked` for atomicity | acquire reads and release writes |

Hardware differs underneath. x86-64 (TSO) already orders store→store and load→load, so release and acquire compile to plain moves there, and missing annotations often go unpunished. **Arm64** is weakly ordered: release and acquire need `STLR`/`LDAR` (or barriers), and missing annotations show up as stale reads. Data races that "always worked" on x86-64 frequently break on Arm64.

## Worked example

```csharp
sealed class Mailbox
{
    private int[]? _data;
    private bool _ready;

    public void Publish(int[] data)
    {
        _data = data;                              // plain write
        Volatile.Write(ref _ready, true);          // release: _data visible first
    }

    public int[]? TryTake()
    {
        if (!Volatile.Read(ref _ready)) return null; // acquire: later reads see _data
        return _data;
    }
}
```

| Platform | Code for `Volatile.Write(ref _ready, true)` | Code for `Volatile.Read(ref _ready)` |
|---|---|---|
| x86-64 | ordinary store (TSO already orders it) | ordinary load |
| Arm64 | `STLR` (store-release) | `LDAR` or `LDAPR` (load-acquire) |

The source is the same; only the generated instructions differ. Without the annotations, the x86-64 code would usually still work and the Arm64 code would occasionally return a stale `_data`.

## Where this shows up today

As of November 2026, Arm64 server CPUs are standard in the major clouds (AWS Graviton, Azure Cobalt and Google Axion, for example), and many services are being ported from x86-64. Each runtime documents its model: the C++ standard's [intro.races] and [atomics.order], the Java Language Specification's chapter 17, Rust's reference (which adopts the C++20 model), and .NET's memory-model specification in the `dotnet/runtime` repository.

## Pitfalls checklist

- Using C/C++ `volatile` for thread communication.
- Annotating the data instead of the flag, or only one side of the handoff.
- Testing concurrency code only on x86-64 and shipping it to Arm64.
- Reaching for sequential consistency (or full fences) everywhere when release/acquire suffices.

## Key takeaways

- Release on publish plus acquire on observe creates happens-before.
- `volatile` means release/acquire in C#, sequential consistency in Java, and nothing about threads in C/C++.
- Relaxed atomics are correct for pure counters; ordering is about other memory.
- x86-64 hides missing release/acquire; Arm64 exposes them.

## Sources

- ISO C++ standard, [intro.races] and [atomics.order].
- Gosling, J., et al., *The Java Language Specification*, chapter 17 (threads and locks); Manson, Pugh and Adve, "The Java Memory Model", POPL 2005.
- .NET runtime, *Memory model* specification (`docs/design/specs/Memory-model.md`, dotnet/runtime).
- Arm, *Arm Architecture Reference Manual for A-profile architecture* (memory model, `LDAR`/`STLR`).
- Boehm, H.-J., and Adve, S. V., "Foundations of the C++ Concurrency Memory Model", PLDI 2008.
