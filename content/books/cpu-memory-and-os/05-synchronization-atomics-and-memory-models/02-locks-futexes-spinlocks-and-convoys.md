---
title: "Locks: Futexes, Spinlocks, Convoys and Priority Inversion"
questions:
  - id: "futex-fast-path"
    type: "single"
    prompt: "On Linux, a mutex built on futexes is locked and unlocked by one thread while no other thread is interested in it. How many system calls does the lock/unlock pair make?"
    explanation: |-
      A futex ("fast user-space mutex") keeps the lock state in an ordinary memory word. Locking is an atomic compare-and-swap from "unlocked" to "locked" in user space; unlocking is an atomic store or exchange back. The kernel is involved only on contention: a thread that finds the lock held calls `futex(FUTEX_WAIT)` to sleep, and an unlocker that sees "locked with waiters" calls `futex(FUTEX_WAKE)`. Uncontended, both paths stay in user space: zero system calls, tens of nanoseconds.

      "Two" describes a naive kernel-object mutex, the design futexes replaced.

      "One for unlock" would be true only when waiters exist.

      "Four" invents kernel bookkeeping that the uncontended path never performs.
    options:
      - text: "Two: one to lock and one to unlock"
      - text: "One: only unlock needs the kernel, to wake waiters"
      - text: "None"
        correct: true
      - text: "Four: the kernel must also check and clear the wait queue"
  - id: "spin-or-block"
    type: "single"
    prompt: "Putting a thread to sleep and waking it costs about 5 µs here. Lock A is held for about 100 ns per acquisition; lock B is held for about 2 ms. Holders are not preempted. Which waiting strategy fits each?"
    explanation: |-
      Waiting costs the smaller of (expected wait while spinning) and (sleep + wake overhead). For A, the expected wait is around 100 ns, fifty times less than the 5 µs sleep/wake cost, so spinning briefly wins. For B, spinning would burn up to 2 ms of a core per waiter, 400 times the 5 µs cost of sleeping, so blocking wins. Hybrid locks encode exactly this: spin for a short, bounded time, then block.

      "Block for A, spin for B" inverts both trade-offs.

      "Spin for both" wastes up to 2 ms of CPU per waiter on lock B.

      "Block for both" pays 5 µs of overhead to save 100 ns on lock A.
    options:
      - text: "Block for A; spin for B"
      - text: "Spin for both, because spinning avoids the kernel"
      - text: "Block for both, because spinning always wastes CPU"
      - text: "Spin briefly for A; block (sleep) for B"
        correct: true
  - id: "spinlock-oversubscribed"
    type: "single"
    prompt: "A team replaces `lock` with a hand-written spinlock for a short critical section. On a test box with idle cores it is faster. In production, 32 busy threads share 8 cores, and throughput collapses. Why?"
    explanation: |-
      Spinning assumes the holder is running on another core and will release soon. With 32 runnable threads on 8 cores (4 per core), the scheduler regularly preempts a thread while it holds the lock. Every waiter that is scheduled then spins for its entire time slice (milliseconds) making no progress, while the holder waits in a run queue. A blocking or hybrid lock puts waiters to sleep, which frees the cores so that the holder can run.

      "Not atomic beyond 8 cores" is false; atomic instructions work on any core count.

      "Evicting the code from the instruction cache" is not a plausible cause of a collapse; spin loops are tiny.

      "The kernel disables atomics" is not something kernels do.
    options:
      - text: "A preempted holder leaves waiters spinning uselessly"
        correct: true
      - text: "Spinlocks are not atomic on machines with more than 8 cores"
      - text: "The spinning threads evict the critical section's code from the instruction cache"
      - text: "The production kernel disables atomic instructions under load"
  - id: "lock-convoy"
    type: "single"
    prompt: "A lock that is held for about 1 µs is uncontended most of the day. During a burst it becomes contended, and from then on throughput stays far below what 1 µs critical sections allow, even after the burst ends. Each release hands the lock to a sleeping waiter that takes about 20 µs to be woken and scheduled. What is this?"
    explanation: |-
      With strict handoff, the releasing thread gives the lock to the head of the wait queue, which must be woken and scheduled (about 20 µs) before it can run its 1 µs critical section. Meanwhile any thread that arrives finds the lock "owned" and queues too, so the queue never drains. Throughput becomes about one acquisition per wakeup latency, roughly 1 / 21 µs ≈ 48,000 per second instead of up to 1,000,000. Fixes: let a running thread barge in (most modern locks allow it), spin briefly before sleeping, and shrink or shard the critical section.

      "Priority inversion" needs threads of different priorities; nothing here mentions them.

      "False sharing" slows each access a little; it does not create a self-sustaining queue.

      "A deadlock" stops progress entirely; this lock still makes slow progress.
    options:
      - text: "Priority inversion: a low-priority holder blocks a high-priority waiter"
      - text: "A lock convoy: each handoff waits for a slow wakeup"
        correct: true
      - text: "False sharing between the lock word and the data it protects"
      - text: "A deadlock that resolves itself when the burst ends"
  - id: "priority-inversion"
    type: "single"
    prompt: "A low-priority thread holds a mutex that a high-priority thread needs. Meanwhile several medium-priority, CPU-bound threads are runnable. The high-priority thread misses its deadlines. What standard mechanism fixes this?"
    explanation: |-
      This is **priority inversion**: the high-priority thread waits for the low-priority holder, but the scheduler keeps running the medium-priority threads instead of the holder, so the effective priority of the high-priority work drops below medium. With priority inheritance (or a priority ceiling), the holder borrows the waiter's priority, preempts the medium threads, finishes the critical section and releases. The 1997 Mars Pathfinder resets were the famous case, fixed by enabling priority inheritance on a mutex.

      "Raising the medium threads" deepens the inversion.

      "A spinlock" makes the waiter burn CPU while the holder still cannot run, especially on one core.

      "Separate copies" removes sharing, which changes the program's semantics rather than fixing scheduling.

      "Lowering the high-priority thread" makes the deadline problem worse; the point is to let the holder finish sooner.
    options:
      - text: "Raising the medium-priority threads' priorities above the high-priority one"
      - text: "Priority inheritance: the holder temporarily runs at the waiter's priority until it releases"
        correct: true
      - text: "Replacing the mutex with a spinlock so the waiter keeps the CPU"
      - text: "Giving each thread its own copy of the protected data"
      - text: "Lowering the high-priority thread's priority so the scheduler treats all three fairly"
  - id: "reduce-contention"
    type: "multiple"
    prompt: "A single lock protecting a large in-memory map is the top contention point. Which changes reduce contention on it? Select all that apply."
    explanation: |-
      Contention is roughly (arrival rate) × (hold time) per lock. Moving slow work out of the critical section cuts hold time; sharding divides the arrival rate across many locks, so unrelated keys stop waiting for each other.

      "Spinlocks everywhere" changes how waiters wait, not how often they wait, and burns CPU under oversubscription.

      "More worker threads" raises the arrival rate on the same lock.

      "Strict FIFO fairness" forces handoffs to sleeping threads, which invites convoys and lowers throughput.
    options:
      - text: "Replacing every `lock` with a spinlock to avoid kernel calls"
      - text: "Increasing the number of worker threads"
      - text: "Moving serialization and I/O out of the lock"
        correct: true
      - text: "Splitting the map into shards, each with its own lock, chosen by key hash"
        correct: true
      - text: "Making the lock strictly FIFO-fair"
---
## Learning objectives

- Explain how futex-based locks avoid the kernel when uncontended.
- Choose between spinning and blocking from hold time and wake-up cost.
- Recognize lock convoys and priority inversion from their symptoms.
- Reduce contention by shortening and sharding critical sections.

## The invariant

A lock provides mutual exclusion; the engineering question is what a thread does while it **waits**.

- A **spinlock** loops on an atomic test until the lock is free. It is cheapest when the wait is shorter than the cost of sleeping and waking, and the holder is running on another core. It is disastrous when the holder is preempted, because waiters burn their time slices while the holder cannot run.
- A **blocking** lock asks the OS to put the waiter to sleep and wake it later. Sleeping and waking cost microseconds (hardware- and OS-dependent) but free the core.
- Modern locks are **hybrid**: they spin briefly, then block. On Linux they are built on **futexes** (`futex(2)`): the lock word lives in user memory, uncontended acquire and release are single atomic instructions, and the kernel is called only to sleep (`FUTEX_WAIT`) or wake (`FUTEX_WAKE`) when there is contention. Windows uses the same idea (`WaitOnAddress`, SRW locks).

Two scheduling pathologies are independent of the lock's implementation:

- A **lock convoy** forms when ownership is handed to sleeping waiters one at a time: each handoff costs a wake-up, during which newcomers queue, so throughput drops to one acquisition per wake-up latency and stays there.
- **Priority inversion** happens when a low-priority thread holds a lock needed by a high-priority thread while medium-priority threads keep the holder off the CPU. **Priority inheritance** (the holder borrows the waiter's priority) or a priority ceiling fixes it.

Contention itself is reduced by holding locks for less time and by spreading load across more locks (sharding), not by changing how waiters wait.

## Worked example

| Lock | Hold time | Sleep + wake cost | Better waiting strategy |
|---|---|---|---|
| A (update two fields) | ~100 ns | ~5 µs | spin briefly (50× cheaper than sleeping) |
| B (serialize and write a record) | ~2 ms | ~5 µs | block (spinning would waste 400× the sleep cost) |

```csharp
// .NET: lock is a hybrid lock; the critical section is kept minimal.
private readonly Lock _gate = new();          // System.Threading.Lock (.NET 9+); `object` works too
private readonly Dictionary<string, Item> _map = new();

public void Put(string key, Item item)
{
    byte[] blob = Serialize(item);            // expensive work outside the lock
    lock (_gate) { _map[key] = item; }        // short critical section
    Persist(key, blob);                       // I/O outside the lock
}
```

```bash
perf lock record -- ./service && perf lock report      # contended kernel locks
perf trace -s -e futex -p $PID                         # futex wait/wake counts and time
```

## Where this shows up today

As of November 2026, .NET has a dedicated `System.Threading.Lock` type (since .NET 9) that the C# `lock` statement uses when given one, and the runtime's locks spin briefly before blocking. Linux futexes back glibc's `pthread_mutex_t`, and real-time Linux uses priority-inheritance futexes (`FUTEX_LOCK_PI`) for the inversion problem.

## Pitfalls checklist

- Hand-rolling spinlocks in code that runs with more threads than cores.
- Doing I/O, logging or serialization inside a critical section.
- Requiring strict fairness and getting a convoy.
- Mixing thread priorities around shared locks without priority inheritance.

## Key takeaways

- Futex-based locks cost a single atomic instruction when uncontended.
- Spin when waits are shorter than a sleep/wake cycle and holders are running; otherwise block.
- Convoys cap throughput at the wake-up rate; barging, brief spinning and short critical sections avoid them.
- Priority inheritance fixes inversion; sharding and shorter holds fix contention.

## Sources

- Drepper, U., "Futexes Are Tricky" (Red Hat technical paper).
- Linux man-pages: `futex(2)`, `pthread_mutexattr_setprotocol(3)`.
- Sha, L., Rajkumar, R., and Lehoczky, J. P., "Priority Inheritance Protocols: An Approach to Real-Time Synchronization", *IEEE Transactions on Computers* 39(9), 1990.
- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (locks).
