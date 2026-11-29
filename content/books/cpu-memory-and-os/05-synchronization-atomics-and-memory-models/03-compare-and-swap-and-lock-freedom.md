---
title: "Compare-and-Swap, ABA and Lock-Freedom"
questions:
  - id: "cas-loop-trace"
    type: "single"
    prompt: "`x` starts at 5. Thread T1 runs this loop to add 1:\n\n```csharp\nint seen, next;\ndo { seen = Volatile.Read(ref x); next = seen + 1; }\nwhile (Interlocked.CompareExchange(ref x, next, seen) != seen);\n```\n\nAfter T1 reads 5 but before its first `CompareExchange`, thread T2 atomically adds 4. What is the final value of `x`, and how many `CompareExchange` calls does T1 make?"
    explanation: |-
      `CompareExchange(ref x, next, seen)` writes `next` only if `x` still equals `seen`, and always returns the value it found. T1's first call compares against 5, but `x` is now 9 (T2 added 4), so it writes nothing and returns 9 ≠ 5: retry. T1 re-reads 9, computes 10, and its second call finds 9, writes 10 and returns 9 = `seen`: done. Final value 10 = 5 + 4 + 1, two calls.

      "6, after 1 call" is the lost update that CAS exists to prevent.

      "10, after 1 call" ignores that the first CAS must fail when the value changed.

      "9, after 2 calls" drops T1's increment even though its retry succeeded.
    options:
      - text: "6, after 1 call"
      - text: "10, after 1 call"
      - text: "9, after 2 calls"
      - text: "10, after 2 calls"
        correct: true
  - id: "aba-scenario"
    type: "single"
    prompt: "In a native lock-free stack, T1 reads `head = A` and `A.next = B`, then stalls. T2 pops A, pops B (freeing it), and pushes A back. T1 resumes and its `CAS(head, expected: A, new: B)` succeeds. What has happened?"
    explanation: |-
      CAS compares values, not histories. Between T1's read and its CAS, `head` changed from A to B to nothing and back to A, so T1's comparison against A succeeds even though the state it reasoned about (`A.next == B`) is stale. T1 sets `head` to B, a freed node, corrupting the stack: this is the **ABA problem**. It needs both a value that returns to an old state and a decision based on data read alongside that value.

      "A lost update but otherwise intact" understates it: the head now points to freed memory.

      "Nothing wrong because the CAS succeeded" is exactly the false assumption ABA exploits.

      "A deadlock" cannot occur; neither thread waits for the other.
    options:
      - text: "ABA: `head` looked unchanged, so freed B was installed"
        correct: true
      - text: "A lost update: T2's push was overwritten, but the stack is otherwise intact"
      - text: "Nothing wrong: the CAS succeeded, so the stack is consistent"
      - text: "A deadlock: T1 and T2 now wait on each other"
  - id: "aba-fix"
    type: "single"
    prompt: "Which change prevents the ABA failure in a native (non-garbage-collected) lock-free stack?"
    explanation: |-
      With a version (tag) stored alongside the pointer, every successful update changes the pair even when the pointer returns to A: (A, 7) becomes (B, 8), then (A, 9). T1's CAS expects (A, 7) and fails. The pair is updated with a double-width CAS (`cmpxchg16b` on x86-64, `CASP` on Arm64) or by packing a small counter into unused pointer bits. Safe memory reclamation (hazard pointers, epoch-based reclamation) solves the related problem of nodes being freed while still in use.

      "`volatile`" affects visibility and ordering, not what CAS compares.

      "Retry twice" cannot detect a change that happened before the first attempt.

      "Weaker ordering" makes nothing more detectable and can introduce new bugs.
    options:
      - text: "Mark `head` as `volatile`"
      - text: "Pair `head` with a version counter; CAS both"
        correct: true
      - text: "Retry the CAS twice before accepting success"
      - text: "Use a weaker memory ordering for the CAS so it cannot be reordered"
  - id: "gc-and-aba"
    type: "single"
    prompt: "In C# or Java, a lock-free stack allocates a new node object for every push and never reuses nodes. Why is the classic memory-reuse form of ABA not a problem there?"
    explanation: |-
      In the native version, B was freed and its memory (or A's) reused, which is what made the stale pointer dangerous. With garbage collection, an object that T1 still references stays alive, and a fresh `new` never returns an address that some thread can still reach. So an old reference cannot alias a new node, and T1's CAS fails whenever the head is a different object. (ABA can still appear if the program pools and reuses nodes, or with value-based states such as integer indexes.)

      "Compares object contents" is wrong: reference CAS compares identity.

      "Forbids lock-free algorithms" is false: `ConcurrentQueue` and `ConcurrentStack` are lock-free.

      "Automatic version counters" do not exist.
    options:
      - text: "`Interlocked.CompareExchange` compares object contents, not references"
      - text: "Managed runtimes forbid lock-free algorithms on reference types"
      - text: "The GC cannot recycle a node T1 still references"
        correct: true
      - text: "The JIT inserts version counters into every reference automatically"
  - id: "contended-cas-counter"
    type: "single"
    prompt: "A hot counter shared by 64 threads is updated with a `CompareExchange` retry loop. Under heavy load it is much slower than the same counter updated with `Interlocked.Increment`. Why?"
    explanation: |-
      A CAS loop reads the value, computes, and attempts the CAS; if any of the other 63 threads updated the counter in between, the attempt fails and the work is repeated. Under heavy contention many attempts fail, and each attempt (successful or not) pulls the cache line into exclusive state. An atomic increment (`lock xadd` on x86-64, `LDADD` on Arm64 with LSE) performs the add on the line in one step and always succeeds, so each update costs one line acquisition. Use fetch-and-add for counters, and reserve CAS loops for updates that cannot be expressed as a single atomic operation.

      "A kernel lock" is false; both are user-space instructions.

      "Increment does not need exclusive state" is false; every atomic write needs ownership.

      "CAS loops are not atomic" is false; each CAS is atomic, and the loop is correct.

      "Flushes the whole L1" is false; an atomic instruction affects only its own cache line.
    options:
      - text: "`CompareExchange` takes a lock in the kernel on every call"
      - text: "`Interlocked.Increment` does not need the cache line in exclusive state to update it"
      - text: "Failed CAS attempts retry; fetch-and-add never fails"
        correct: true
      - text: "CAS loops are not atomic, so the JIT adds a lock around them"
      - text: "`CompareExchange` flushes the whole L1 cache"
  - id: "progress-guarantees"
    type: "multiple"
    prompt: "Which statements about progress guarantees are correct? Select all that apply."
    explanation: |-
      Herlihy's progress conditions: **lock-free** means the system as a whole always makes progress, because a failed CAS implies some other thread's CAS succeeded; an individual thread may retry forever (starve). **Wait-free** is stronger: every thread finishes within a bound, regardless of the others. A typical CAS retry loop is lock-free but not wait-free.

      "A CAS loop is wait-free" confuses one instruction finishing with the operation finishing; the loop may retry without bound.

      "No locks means wait-free" ignores that lock-free retry loops starve individuals.

      "Always faster" ignores retry storms, line contention and complexity; well-designed locks often win under heavy contention.
    options:
      - text: "A CAS retry loop is wait-free because a CAS instruction itself always finishes"
      - text: "Any algorithm that uses no locks is wait-free"
      - text: "Lock-free code is always faster than equivalent code using locks"
      - text: "Lock-free: some thread always completes in finite steps"
        correct: true
      - text: "Wait-free: every thread completes in bounded steps"
        correct: true
---
## Learning objectives

- Trace compare-and-swap retry loops, including failed attempts.
- Recognize the ABA problem and the conditions that create it.
- Fix ABA with version tags, and explain why garbage collection avoids the reuse form.
- Distinguish lock-free from wait-free, and choose fetch-and-add over CAS loops where possible.

## The invariant

**Compare-and-swap (CAS)** atomically compares a memory location with an expected value and, only if they are equal, replaces it with a new value; either way it returns (or reports) what it found. On x86-64 it is `lock cmpxchg`; on Arm64, `CAS` (with LSE) or a load-exclusive/store-exclusive loop; in .NET, `Interlocked.CompareExchange`. Any single-word update can be made atomic with a **retry loop**: read, compute, CAS; if the CAS fails, someone else changed the value, so read again.

CAS checks **equality of values, not absence of change**. If a location goes A → B → A between a thread's read and its CAS, the CAS succeeds although the world changed. That is harmless for a counter but fatal when the thread made decisions from other data read alongside A, such as `A.next` in a linked structure whose nodes were freed and reused: the **ABA problem**. Remedies: a **version tag** updated with every change (double-width CAS or tag bits packed in the pointer), or **safe memory reclamation** (hazard pointers, epochs) so that a node cannot be reused while a thread may still hold it. Garbage-collected runtimes provide the second automatically for nodes that are never pooled.

Progress guarantees (Herlihy, 1991) classify such algorithms:

| Guarantee | Promise | Typical example |
|---|---|---|
| Blocking | none if a lock holder stalls | mutex-protected stack |
| Lock-free | some thread always completes | CAS retry loop, Treiber stack |
| Wait-free | every thread completes in bounded steps | atomic fetch-and-add counter (where supported in hardware) |

Lock-free is not wait-free, and neither implies fast: under contention, failed CAS attempts multiply cache-line transfers.

## Worked example

A Treiber stack in C#, safe from reuse-ABA because nodes are never recycled:

```csharp
sealed class Node<T>(T value, Node<T>? next) { public readonly T Value = value; public Node<T>? Next = next; }

sealed class LockFreeStack<T>
{
    private Node<T>? _head;

    public void Push(T value)
    {
        var node = new Node<T>(value, null);
        Node<T>? seen;
        do { seen = Volatile.Read(ref _head); node.Next = seen; }
        while (Interlocked.CompareExchange(ref _head, node, seen) != seen);
    }

    public bool TryPop(out T value)
    {
        Node<T>? seen;
        do
        {
            seen = Volatile.Read(ref _head);
            if (seen is null) { value = default!; return false; }
        }
        while (Interlocked.CompareExchange(ref _head, seen.Next, seen) != seen);
        value = seen.Value;
        return true;
    }
}
```

| Trace (`x` = 5) | T1 | T2 | `x` |
|---|---|---|---|
| 1 | read 5, compute 6 | | 5 |
| 2 | | atomic add 4 | 9 |
| 3 | CAS(5 → 6) fails, returns 9 | | 9 |
| 4 | read 9, CAS(9 → 10) succeeds | | 10 |

A native version of the same stack needs tagged pointers: on x86-64 with 48-bit virtual addresses, 64 − 48 = 16 spare bits can hold a counter that wraps after 65,536 updates, or a 128-bit CAS can pair a full pointer with a full counter.

## Where this shows up today

As of November 2026, Arm64 servers implement the Large System Extensions (LSE) atomics, single instructions such as `LDADD` and `CAS`, which compilers and runtimes, including .NET, use instead of load-exclusive/store-exclusive loops when available. Production concurrent collections (`ConcurrentQueue<T>` in .NET, `java.util.concurrent`) are lock-free in their fast paths and rely on the garbage collector for safe reclamation.

## Pitfalls checklist

- Writing CAS loops for plain counters instead of using atomic add.
- Pooling nodes in a lock-free structure in a garbage-collected language and reintroducing ABA.
- Assuming lock-free means no starvation or always faster.
- Reading several fields before a CAS and assuming they are still consistent afterwards.

## Key takeaways

- CAS succeeds when the value matches, whatever happened in between.
- ABA needs a recycled value plus decisions based on related data; tags or safe reclamation fix it.
- Lock-free guarantees system progress; wait-free guarantees every thread's progress.
- Prefer single atomic RMW instructions over CAS loops for simple updates.

## Sources

- Herlihy, M., "Wait-Free Synchronization", *ACM TOPLAS* 13(1), 1991.
- Treiber, R. K., "Systems Programming: Coping with Parallelism", IBM Research Report RJ 5118, 1986.
- Michael, M. M., "Hazard Pointers: Safe Memory Reclamation for Lock-Free Objects", *IEEE TPDS* 15(6), 2004.
- Arm, *Arm Architecture Reference Manual for A-profile architecture* (LSE atomics); Intel SDM Vol. 2 (`CMPXCHG16B`).
