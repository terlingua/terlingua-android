---
title: "System Calls, Mode Switches and the vDSO"
questions:
  - id: "byte-at-a-time"
    type: "single"
    prompt: "A program writes 1,000,000 bytes to a file one byte per `write()` system call. Each call costs about 0.5 µs of overhead (typical; hardware- and kernel-dependent). How much overhead is that, and how many calls would a 64 KiB user-space buffer need instead?"
    explanation: |-
      Every system call crosses from user mode to kernel mode and back, which costs far more than a function call, so per-call overhead dominates tiny writes. Overhead: 1,000,000 × 0.5 µs = 500,000 µs = 0.5 s. With a 64 KiB buffer, the program writes 65,536 bytes per call: ceil(1,000,000 / 65,536) = 16 calls, about 8 µs of overhead in total. That is why `StreamWriter`, `BufferedStream` and C's `stdio` buffer in user space.

      "About 0.5 ms" slips a factor of 1,000 (0.5 ns per call).

      "1 call" assumes the buffer is larger than the data; 64 KiB is smaller than 1,000,000 bytes.

      "5 s; 65,536 calls" multiplies by ten and confuses buffer size with call count.
    options:
      - text: "About 0.5 ms of overhead; 16 calls with the buffer"
      - text: "About 0.5 s of overhead; 1 call with the buffer"
      - text: "About 0.5 s of overhead; 16 calls with the buffer"
        correct: true
      - text: "About 5 s of overhead; 65,536 calls with the buffer"
  - id: "mode-vs-context"
    type: "single"
    prompt: "What is the difference between a mode switch and a context switch?"
    explanation: |-
      A **mode switch** moves the current thread between user mode and kernel mode (the `syscall` instruction on x86-64, `svc` on Arm64, or an interrupt or fault), runs kernel code on that thread's behalf, and usually returns to the same thread. A **context switch** saves one thread's state and resumes a different thread, possibly in another process. A system call that does not block costs one round-trip mode switch and no context switch; a call that blocks (a read with no data) leads to a context switch while the thread sleeps.

      "The same event" conflates them; most system calls never switch threads.

      "Changes the clock speed" is unrelated to either.

      "Mode switch only on interrupts" is wrong: system calls and faults also switch modes; and context switches happen on timer interrupts and blocking, not "only on system calls".
    options:
      - text: "They are the same event viewed from user space and kernel space"
      - text: "A mode switch changes the CPU's clock speed; a context switch changes privilege"
      - text: "A mode switch happens only on interrupts; a context switch only on system calls"
      - text: "A mode switch keeps the thread; a context switch replaces it"
        correct: true
  - id: "syscall-budget"
    type: "single"
    prompt: "A proxy handles 100,000 requests per second, and each request costs 6 system calls (receive, send, and event-loop calls) of about 1 µs each including the mode switches. Roughly how much CPU time per second goes to system calls?"
    explanation: |-
      Calls per second = 100,000 × 6 = 600,000. Time = 600,000 × 1 µs = 600,000 µs = 0.6 s of CPU per second of wall time, 60% of a core spent entering and leaving the kernel before any proxying work. At this scale, reducing the number of system calls per request (batching, larger reads, `sendmmsg`/`recvmmsg`, `io_uring`) matters as much as optimizing user code.

      "6% of one core" slips a factor of ten.

      "Six full cores" uses 10 µs per call.

      "0.6 ms per second" uses 1 ns per call, the cost of a function call, not a system call.
    options:
      - text: "About 0.6 core-seconds per second, 60% of one core"
        correct: true
      - text: "About 0.06 core-seconds per second, 6% of one core"
      - text: "About 6 core-seconds per second, six full cores"
      - text: "About 0.6 ms per second, negligible"
  - id: "strace-epoll-time"
    type: "single"
    prompt: "`strace -c -f -p <pid>` on an idle-looking web server reports that 97% of system-call time is in `epoll_wait`. A colleague concludes that `epoll_wait` is the bottleneck. What is the correct reading?"
    explanation: |-
      `strace -c` measures elapsed time inside each system call, including time the thread spends blocked. A server waiting for traffic sits in `epoll_wait` until an event arrives, so that call dominates the table without consuming CPU. To find CPU cost, look at user and system CPU time (`time`, `pidstat`, `perf`), or at syscalls with high call counts and short per-call times.

      "Replace with `poll`" gets it backwards: `poll` scans all descriptors per call, `epoll_wait` does not.

      "Spinning inside `epoll_wait`" is wrong: the thread sleeps until woken.

      "Overloaded" contradicts the evidence: a server that waits most of the time has spare capacity.
    options:
      - text: "`epoll_wait` is scanning every socket on each call and should be replaced with `poll`"
      - text: "Threads are blocked waiting for events: idle time"
        correct: true
      - text: "The kernel is spinning inside `epoll_wait`, burning 97% of a core"
      - text: "The server is overloaded and should be scaled out"
  - id: "needs-a-syscall"
    type: "multiple"
    prompt: "On Linux x86-64, which operations normally require entering the kernel? Select all that apply."
    explanation: |-
      Socket data sits in kernel buffers, so `recv`/`read` must enter the kernel to copy it out; changing the address space with `mmap` modifies kernel-owned page tables and bookkeeping.

      "`clock_gettime`" is served by the **vDSO**, a small shared library the kernel maps into every process, which reads a kernel-maintained time page and the CPU's timestamp counter in user mode (on x86-64 Linux the vDSO provides `clock_gettime`, `gettimeofday`, `time` and `getcpu`). It does not appear in `strace` output.

      "An uncontended futex mutex" is a user-space atomic instruction; the kernel is involved only on contention.

      "A small GC allocation" bumps a pointer in a thread-local allocation buffer the runtime already owns.
    options:
      - text: "Reading bytes that have arrived on a TCP socket"
        correct: true
      - text: "Reserving a new region of address space with `mmap`"
        correct: true
      - text: "Reading the current time with `clock_gettime(CLOCK_MONOTONIC)`"
      - text: "Acquiring an uncontended futex-based mutex"
      - text: "Allocating a small object on the .NET GC heap"
  - id: "strace-overhead"
    type: "single"
    prompt: "Under `strace -f`, a system-call-heavy program runs about ten times slower than normal, while `perf trace` slows it much less. Why?"
    explanation: |-
      `ptrace`-based tracing makes the traced thread stop at each system-call entry and exit, notifies the tracer process, context-switches to it, lets it read registers and memory, and then resumes the thread. Each call therefore costs several context switches instead of one mode-switch round trip. `perf trace` collects system-call events through in-kernel tracepoints and buffers them, with no per-call stop. Use `strace` for "what is it calling?", not for "how fast is it?"

      "Disables the vDSO" is false; vDSO calls simply are not traced.

      "Retried twice" is invented.

      "Samples one in a thousand" is wrong: `perf trace` records system-call events, not samples.
    options:
      - text: "`strace` disables the vDSO, turning every function call into a system call"
      - text: "`strace` forces every system call to be retried twice"
      - text: "`perf trace` only samples one call in a thousand, so it misses most of them"
      - text: "`ptrace` stops the thread at each call's entry and exit"
        correct: true
---
## Learning objectives

- Estimate the overhead of system calls and the savings from user-space buffering.
- Distinguish mode switches from context switches.
- Explain how the vDSO avoids kernel entry for time queries.
- Read `strace -c` output correctly and know the tracer's own overhead.

## The invariant

A **system call** is a controlled transition from user mode to kernel mode: the program places arguments in registers and executes a trap instruction (`syscall` on x86-64, `svc` on Arm64); the CPU switches privilege level and jumps to the kernel's entry point, which validates the request, does the work, and returns (Arpaci-Dusseau, OSTEP, "limited direct execution"; Linux `syscall(2)`). The transition saves and restores state, may switch page tables and clear buffers as speculative-execution mitigations, and disturbs caches and predictors, so a trivial call costs on the order of 0.1 to 1 µs (typical; hardware- and kernel-dependent), hundreds to thousands of times a function call.

Three consequences follow:

1. **Batch.** Fewer, larger calls amortize the fixed cost: user-space buffers (`stdio`, `BufferedStream`, `StreamWriter`), vectored I/O (`readv`/`writev`), multi-message calls (`sendmmsg`/`recvmmsg`), and submission queues (`io_uring`).
2. **Avoid the kernel when it is not needed.** The **vDSO** (`vdso(7)`) is a small ELF library the kernel maps into every process; on x86-64 Linux it implements `clock_gettime`, `gettimeofday`, `time` and `getcpu` in user mode by reading a shared time page. Futex-based locks and runtime allocators also stay in user space on their fast paths.
3. **Separate mode switches from context switches.** A non-blocking call returns to the same thread; only a call that blocks, or a preemption, swaps threads.

## Worked example

| Pattern | Calls for 1,000,000 bytes | Overhead at 0.5 µs per call |
|---|---|---|
| `write()` per byte | 1,000,000 | 0.5 s |
| 64 KiB buffer | ceil(1,000,000 / 65,536) = 16 | ≈ 8 µs |

```csharp
// Unbuffered: every WriteByte becomes a write() system call.
using var raw = new FileStream(path, FileMode.Create, FileAccess.Write, FileShare.None, bufferSize: 1);
// Buffered: bytes accumulate in a 64 KiB user-space buffer; one write() per 64 KiB.
using var buffered = new FileStream(path, FileMode.Create, FileAccess.Write, FileShare.None, bufferSize: 64 * 1024);
```

```bash
strace -c -f ./tool input.bin        # counts and time per system call (high overhead: ptrace)
perf trace -s ./tool input.bin       # summary via tracepoints, much lower overhead
perf stat -e 'syscalls:sys_enter_*' -- ./tool input.bin 2>&1 | sort -k1 -n -r | head
```

A proxy with 100,000 requests per second and 6 calls of about 1 µs each per request spends 600,000 µs per second, 60% of a core, in system calls alone.

## Where this shows up today

As of November 2026, the `vdso(7)` man page lists `clock_gettime`, `gettimeofday`, `time` and `getcpu` as the x86-64 vDSO functions, and runtimes read the clock through them, so .NET's `Stopwatch` and `DateTime.UtcNow` normally do not enter the kernel on Linux. Kernel-entry cost rose after the Spectre and Meltdown mitigations of 2018, which is one reason batched interfaces such as `io_uring` gained adoption.

## Pitfalls checklist

- Writing or reading one small item per system call.
- Reading high `epoll_wait` or `futex` time in `strace -c` as CPU work.
- Benchmarking with `strace` attached.
- Assuming every library call that sounds like a kernel service (`clock_gettime`) is a system call.

## Key takeaways

- System calls cost hundreds to thousands of function calls; batch them.
- The vDSO serves time queries in user mode on Linux.
- A mode switch keeps the thread; a context switch replaces it.
- `strace -c` reports elapsed time including blocking; use CPU profiles for cost.

## Sources

- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (limited direct execution).
- Linux man-pages: `syscall(2)`, `vdso(7)`, `strace(1)`, `perf-trace(1)`, `ptrace(2)`.
- Soares, L., and Stumm, M., "FlexSC: Flexible System Call Scheduling with Exception-Less System Calls", OSDI 2010.
