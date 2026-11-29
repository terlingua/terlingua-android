---
title: "Stacks, Heaps and Context-Switch Costs"
questions:
  - id: "stackalloc-cheap"
    type: "single"
    prompt: "Inside a hot method, why is `Span<byte> buf = stackalloc byte[256];` usually cheaper than `byte[] buf = new byte[256];`?"
    explanation: |-
      A stack allocation is pointer arithmetic: subtract from the stack pointer, use the space, and the method's return restores the pointer. Nothing is tracked, and the top of the stack is almost always in L1 because it was just used. A heap allocation must find space in an allocator or GC region, initialize an object header and zero the memory, and the object must later be found dead and reclaimed by the garbage collector. The stack's limits are size (a thread's stack is a fixed region, typically 1 to 8 MB) and lifetime (the memory dies with the frame).

      "Faster RAM" is wrong: stack and heap are the same physical memory; only access patterns differ.

      "Held in registers" confuses the stack with registers; spilled locals and `stackalloc` buffers live in memory.

      "Bypass virtual memory" is wrong: stacks are ordinary virtual memory, translated like everything else.
    options:
      - text: "It just moves the stack pointer; return frees it"
        correct: true
      - text: "Stack memory is faster RAM than heap memory"
      - text: "The stack is always held in CPU registers"
      - text: "Stack allocations bypass virtual memory and use physical addresses directly"
  - id: "recursion-depth"
    type: "single"
    prompt: "A recursive parser uses about 200 bytes of stack per call, and its thread has a 1 MiB stack. Ignoring other stack use, roughly how deep can the recursion go before the stack overflows?"
    explanation: |-
      Depth ≈ stack size / frame size = 1,048,576 / 200 ≈ 5,242 calls. Deeply nested input, such as JSON nested thousands of levels or a degenerate tree, overflows the stack, and in .NET a stack overflow terminates the process instead of throwing a catchable exception. Recursive code on untrusted input needs a depth limit or an explicit heap-allocated stack.

      "About 52,000" uses 20 bytes per frame.

      "About 5,000,000" divides 1 GB, not 1 MiB.

      "About 520" uses 2,000-byte frames.
    options:
      - text: "About 52,000 calls"
      - text: "About 5,200 calls"
        correct: true
      - text: "About 5,000,000 calls"
      - text: "About 520 calls"
  - id: "indirect-switch-cost"
    type: "single"
    prompt: "A context switch's direct cost (saving registers, running the scheduler, switching address spaces) is about 2 µs here. The resumed thread then needs its 1 MiB working set again, which was evicted to L3 by the other thread; refetching each 64-byte line costs about 15 ns if done one at a time. Which cost dominates?"
    explanation: |-
      Lines: 1 MiB / 64 B = 16,384. Serial refetch: 16,384 × 15 ns ≈ 246 µs; memory-level parallelism can cut that several-fold, but it stays far above the 2 µs direct cost. Add the TLB entries, branch-predictor state and L1/L2 contents the thread also lost, and the **indirect** cost of a switch is usually the larger one, which is why frequent switching between busy threads hurts throughput more than the switch counts suggest.

      "Only the scheduler is real work" ignores the cache state the thread loses.

      "L3 hits are free" ignores that each costs about 15 ns here, tens of cycles.

      "15 ns in total" charges one line instead of 16,384.
    options:
      - text: "The direct cost, because the scheduler is the only real work done during the switch"
      - text: "Neither: L3 hits are free, so only the 2 µs counts"
      - text: "Indirect: up to about 250 µs of refetching"
        correct: true
      - text: "The indirect cost, but it is only about 15 ns in total"
  - id: "thread-per-request"
    type: "single"
    prompt: "A service handles each request on its own blocking OS thread. Under load it runs 2,000 threads on 16 cores; most wait on downstream calls, but during bursts hundreds are runnable at once. Throughput falls and tail latency rises during bursts. What is the best structural fix?"
    explanation: |-
      With hundreds of runnable threads per 16 cores, the scheduler time-slices among them: each burst becomes a storm of involuntary context switches, each thread resumes with cold caches and TLB entries, and requests wait in run queues behind threads that are not theirs. Asynchronous I/O decouples requests from threads: a waiting request costs a small heap object instead of a blocked thread, and a pool of roughly one thread per core runs whichever request is ready, so few switches occur and caches stay warm.

      "Raise the limit to 10,000" adds more runnable threads, more switching and more memory.

      "Smaller stacks" saves (mostly virtual) memory but does not reduce switching.

      "Shorter time slices" increase the number of switches and their indirect cost.
    options:
      - text: "Raise the thread limit to 10,000 so that no request waits for a thread"
      - text: "Reduce each thread's stack size from 1 MB to 256 KB"
      - text: "Lower the scheduler's time slice so that threads rotate faster"
      - text: "Async I/O on about one thread per core"
        correct: true
  - id: "involuntary-switches"
    type: "single"
    prompt: "`/proc/<pid>/status` for a busy service shows `nonvoluntary_ctxt_switches` growing 50 times faster than `voluntary_ctxt_switches`. What does that indicate?"
    explanation: |-
      A **voluntary** switch happens when a thread gives up the CPU by blocking (I/O, a lock, a sleep, waiting on a condition). A **nonvoluntary** (involuntary) switch happens when the scheduler takes the CPU away from a thread that could still run, because its time slice expired or a higher-priority task woke up. A high nonvoluntary rate means CPU contention: too many runnable threads, or a CPU quota (such as a container's CPU limit) throttling the process.

      "Mostly block on I/O and locks" would show high voluntary switches.

      "Swapping" would appear as major faults and voluntary switches while waiting for the disk.

      "Many system calls" do not by themselves cause context switches; a system call that does not block returns to the same thread.

      "Calls `Thread.Sleep` frequently" would raise *voluntary* switches, because sleeping gives up the CPU by choice.
    options:
      - text: "Its threads mostly block on I/O and locks"
      - text: "The kernel is swapping its pages to disk"
      - text: "It makes many system calls that each cause a context switch to the kernel thread"
      - text: "Its threads call `Thread.Sleep` frequently"
      - text: "Runnable threads are being preempted: CPU contention"
        correct: true
  - id: "cheap-allocations"
    type: "multiple"
    prompt: "In a .NET service handling many short requests, which choices typically reduce allocation and scheduling overhead per request? Select all that apply."
    explanation: |-
      `stackalloc` costs a stack-pointer adjustment and vanishes at return. `ArrayPool<byte>.Shared` hands out previously allocated arrays, so steady-state requests allocate nothing new and generate no garbage for those buffers.

      "A new OS thread per request" pays thread creation (a kernel object and a stack reservation), destruction and extra context switching every time.

      "A fresh 1 MB array per request" goes to the large object heap (objects of 85,000 bytes or more), is zeroed on every allocation and is reclaimed only by full, expensive collections.

      "`GC.Collect()` after every request" forces full collections that would otherwise run rarely and stalls the process.
    options:
      - text: "Using `stackalloc` for a small, short-lived scratch buffer"
        correct: true
      - text: "Renting buffers from `ArrayPool<byte>.Shared`"
        correct: true
      - text: "Creating a new OS thread for every request"
      - text: "Allocating a fresh 1 MB array for every request"
      - text: "Calling `GC.Collect()` after every request"
---
## Learning objectives

- Explain why stack allocation is cheap and what limits it.
- Compute recursion depth limits from stack and frame sizes.
- Separate the direct and indirect costs of a context switch.
- Read voluntary and involuntary switch counters and fix thread oversubscription.

## The invariant

Every thread has a **stack**: a contiguous, fixed-size region (typically 1 to 8 MB, depending on OS and runtime) that grows and shrinks by moving a pointer. Allocating a frame or a `stackalloc` buffer is one subtraction; freeing is automatic at return; and the top of the stack is nearly always in L1. Its limits are hard: the size is reserved at thread creation and guarded by an inaccessible page, so deep recursion overflows, and data cannot outlive the frame. The **heap** handles everything else, at the price of finding space, zeroing it and reclaiming it later, through a garbage collector or `free`.

A **context switch** replaces the running thread on a core (Arpaci-Dusseau, OSTEP, on limited direct execution and scheduling). Its **direct** cost is a few microseconds or less: enter the kernel, save registers, run the scheduler, restore the next thread's registers, and switch page tables if the next thread belongs to another process. Its **indirect** cost is usually larger: the resumed thread finds its L1 and L2 contents, TLB entries and branch-predictor history replaced by the other thread's, and pays misses until they are rebuilt.

Switches come in two kinds. **Voluntary**: the thread blocks (I/O, lock, sleep, wait). **Involuntary** (nonvoluntary): the scheduler preempts a runnable thread at the end of its time slice or for a higher-priority one. Many involuntary switches mean more runnable threads than CPUs; many voluntary switches mean lots of blocking.

## Worked example

| Item | Arithmetic | Result |
|---|---|---|
| Recursion limit, 1 MiB stack, 200-byte frames | 1,048,576 / 200 | ≈ 5,242 calls |
| Lines to refetch for a 1 MiB working set | 1,048,576 / 64 | 16,384 lines |
| Serial refetch from L3 at 15 ns | 16,384 × 15 ns | ≈ 246 µs (vs ≈ 2 µs direct) |
| 2,000 threads with 1 MiB stacks | 2,000 × 1 MiB | ≈ 2 GB of reserved address space |

```bash
grep ctxt /proc/$PID/status          # voluntary_ctxt_switches / nonvoluntary_ctxt_switches
pidstat -w -p $PID 1                 # cswch/s and nvcswch/s per second
perf stat -e context-switches,cpu-migrations -p $PID -- sleep 10
```

```csharp
// Allocation choices per request.
Span<byte> scratch = stackalloc byte[256];             // stack: free at return
byte[] rented = ArrayPool<byte>.Shared.Rent(64 * 1024); // pooled: no new garbage
try { /* use buffers */ }
finally { ArrayPool<byte>.Shared.Return(rented); }
```

## Where this shows up today

As of November 2026, mainstream runtimes multiplex many concurrent tasks onto a few OS threads: .NET's `async`/`await` on the thread pool, Java's virtual threads (final since JDK 21) and Go's goroutines. A waiting task costs a small heap object rather than a blocked kernel thread, which turns most context switches into cheap user-space continuations.

## Pitfalls checklist

- Recursing on untrusted, deeply nested input without a depth limit.
- Counting only direct switch cost and ignoring cold caches after a switch.
- Running hundreds of runnable threads per core and calling it "concurrency".
- Allocating large, short-lived arrays per request instead of pooling them.

## Key takeaways

- Stack allocation is a pointer bump with automatic, scoped lifetime and a fixed size limit.
- Depth limit ≈ stack size / frame size; overflow is fatal in .NET.
- The indirect cost of a context switch (cold caches, TLB) usually exceeds the direct cost.
- Many involuntary switches mean CPU oversubscription; prefer async I/O with about one thread per core.

## Sources

- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (limited direct execution, scheduling).
- Li, C., Ding, C., and Shen, K., "Quantifying the Cost of Context Switch", ExpCS 2007.
- Linux man-pages: `proc(5)` (`voluntary_ctxt_switches`, `nonvoluntary_ctxt_switches`), `getrusage(2)`.
- Microsoft, .NET documentation on `stackalloc`, `ArrayPool<T>` and the large object heap.
