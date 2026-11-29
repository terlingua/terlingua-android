---
title: "Blocking, Readiness and Completion I/O Models"
questions:
  - id: "poll-scan-cost"
    type: "single"
    prompt: "A server holds 10,000 open connections, and on a typical wakeup 50 of them have data. Per wakeup, roughly how many descriptors must the kernel examine with `poll()`, and how many entries does `epoll_wait()` return?"
    explanation: |-
      `poll` (and `select`) are stateless: every call passes the whole descriptor list in, the kernel checks each one and registers the caller on every wait queue, and the program then scans all 10,000 results to find the 50 ready ones. Cost per call is O(N) in the number of watched descriptors. `epoll` keeps the interest set in the kernel; sockets append themselves to a ready list when data arrives, and `epoll_wait` hands back only those, O(ready) ≈ 50 entries. With 100 wakeups per second, that is about 1,000,000 descriptor checks per second for `poll` versus about 5,000 entries for `epoll`.

      "Both handle 50" ignores that `poll` has no persistent kernel state to know which are ready.

      "`poll` 50, `epoll` 10,000" swaps the two designs.

      "The kernel must check every socket" is what `epoll`'s ready list avoids: sockets announce readiness when it changes.
    options:
      - text: "Both handle about 50, because both only report ready descriptors"
      - text: "`poll()` examines about 50; `epoll_wait()` examines all 10,000"
      - text: "Both examine all 10,000, because the kernel must check every socket"
      - text: "`poll()` examines all 10,000; `epoll_wait()` returns about 50"
        correct: true
  - id: "readiness-meaning"
    type: "single"
    prompt: "`epoll_wait` reports that a non-blocking TCP socket is readable (`EPOLLIN`). What has actually happened, and what must the program do next?"
    explanation: |-
      `epoll` and `kqueue` are **readiness** interfaces: they tell the program that an operation would not block now. The data is still in the kernel's socket buffer, and the program performs the I/O itself with a non-blocking `read`, which returns what is available (or `EAGAIN` if another thread got there first). Contrast **completion** interfaces (IOCP, `io_uring`), where the program submits the read with a buffer and is told when the bytes are already there.

      "Already copied into the buffer" describes the completion model.

      "Guaranteed to stay readable" is false; after the program drains the buffer, it is no longer readable.

      "Will block on the next `read`" contradicts readiness; with non-blocking sockets nothing blocks.
    options:
      - text: "Data or EOF is available; the program must still `read` it"
        correct: true
      - text: "The data has already been copied into the program's buffer"
      - text: "The connection is guaranteed to stay readable until the program closes it"
      - text: "The socket will block on the next `read`, so the program must use a thread"
  - id: "completion-model"
    type: "single"
    prompt: "What distinguishes a completion-based I/O interface (Windows IOCP, Linux `io_uring`) from a readiness-based one (`epoll`, `kqueue`)?"
    explanation: |-
      In the completion model the I/O request itself is handed to the kernel: "read up to 64 KB from this socket into this buffer". The kernel performs it when it can and posts a completion entry with the result; the program never makes a separate `read` call. `io_uring` does this through two shared ring buffers (submission and completion), so many operations can be submitted and reaped with one system call or, in polling modes, none. This also covers regular files, which readiness APIs cannot help with because files are always "ready".

      "Notified when it would not block, then performs it itself" is the readiness model.

      "Only files / only sockets" is wrong: IOCP and `io_uring` handle both; `epoll` handles sockets, pipes and similar descriptors.

      "One thread per operation" is the blocking model these interfaces replace.
    options:
      - text: "The program is notified when an operation would not block, then performs it itself"
      - text: "The program submits the operation; the kernel reports when it is done"
        correct: true
      - text: "Completion interfaces work only for files, readiness interfaces only for sockets"
      - text: "Completion interfaces need one thread per outstanding operation"
  - id: "edge-triggered-stall"
    type: "single"
    prompt: "A server registers sockets with `EPOLLIN | EPOLLET` (edge-triggered). On each event it does:\n\n```csharp\nint n = read(fd, buf, 4096);   // once, then back to epoll_wait\n```\n\nClients that send more than 4 KB at once sometimes hang. Why?"
    explanation: |-
      Level-triggered `epoll` keeps reporting a descriptor as long as it is readable. Edge-triggered `epoll` reports a change from not-ready to ready; if the program reads only part of the data, the descriptor stays ready but no new edge occurs, so no new event arrives until the peer sends more. A client that sent its whole request and now waits for a reply never sends more, so both sides wait. With `EPOLLET`, `epoll(7)` says to read (and write) until the call returns `EAGAIN`.

      "Drops data beyond 4 KB" is false; the data stays in the socket buffer.

      "Cannot return more than 4 KB" is false; `read` returns up to the requested size, which here is 4 KB, and the rest remains.

      "Call `epoll_wait` twice" would not produce an event that was never generated.
    options:
      - text: "Edge-triggered mode drops data beyond 4 KB"
      - text: "`read` on a non-blocking socket cannot return more than 4 KB"
      - text: "Unread data after one read produces no new edge"
        correct: true
      - text: "`epoll_wait` must be called twice per event in edge-triggered mode"
  - id: "idle-connections-threads"
    type: "single"
    prompt: "A blocking server dedicates one thread to each connection. It must hold 10,000 mostly idle keep-alive connections, and each thread reserves a 1 MiB stack. How much virtual address space do the stacks reserve, and what does an `epoll`-based server need instead?"
    explanation: |-
      10,000 × 1 MiB = 10,000 MiB ≈ 9.77 GiB of reserved stack (only touched pages are physically committed, typically tens of kilobytes each, still hundreds of MB in total), plus a kernel thread structure per connection and scheduler overhead whenever many wake at once. A readiness server keeps a small state object per connection and lets a few event-loop threads, typically about one per core, serve whichever connections are ready, so idle connections cost kilobytes, not a thread.

      "About 10 MiB" divides by 1,000 by mistake.

      "The same 10,000 threads" misses the point of the readiness model.

      "About 98 GiB" multiplies by ten; "one thread per core per connection" is not a model.
    options:
      - text: "About 10 MiB for 10,000 threads; the same number of threads"
      - text: "About 9.8 GiB, but an `epoll` server needs the same 10,000 threads"
      - text: "About 98 GiB for 10,000 threads; one thread per core per connection"
      - text: "About 9.8 GiB; a few threads plus per-connection state"
        correct: true
  - id: "io-uring-eperm"
    type: "single"
    prompt: "A service that uses `io_uring` works on developers' Linux machines but fails at startup with `EPERM` from `io_uring_setup` when deployed in containers with the platform's default security settings. What is the most likely reason?"
    explanation: |-
      Because `io_uring` exposes a large kernel attack surface, several platforms restrict it. As of November 2026, Docker's default seccomp profile blocks `io_uring_setup`, `io_uring_enter` and `io_uring_register` (Docker's documentation cites container-escape vulnerabilities), containerd's default profile disallows them too, and Linux provides the `kernel.io_uring_disabled` sysctl (0 allows all, 1 restricts creation to privileged processes or the `io_uring_group`, 2 disables creation for everyone, with `io_uring_setup` failing with `EPERM`). Google reported in 2023 that 60% of the kernel exploits submitted to its kCTF reward program targeted `io_uring`, and disabled it on ChromeOS and its production servers. Production code should detect the failure and fall back to `epoll`.

      "Requires more than 64 GB of RAM" is invented.

      "Containers cannot do async I/O" is false; `epoll` and thread pools work normally.

      "Queue full" cannot be the cause: the failing call is `io_uring_setup`, which creates the rings, so nothing has been queued yet.
    options:
      - text: "A default seccomp profile or `io_uring_disabled` blocks it"
        correct: true
      - text: "`io_uring` requires more than 64 GB of RAM"
      - text: "Containers cannot perform asynchronous I/O of any kind"
      - text: "`EPERM` means the submission queue is full and must be drained"
---
## Learning objectives

- Compare the per-call cost of `select`/`poll` with `epoll`/`kqueue`.
- Explain readiness notification versus completion notification.
- Use edge-triggered notification correctly.
- Account for the platform restrictions around `io_uring`.

## The invariant

Every I/O model answers one question: what does a thread do while an operation cannot complete yet?

- **Blocking**: the thread sleeps inside `read`. Simple, but each waiting connection costs a thread (a stack, a kernel task, scheduling work).
- **Readiness** (non-blocking descriptors plus a notifier): the program asks "which descriptors can make progress?" and then performs the I/O itself. `select` and `poll` pass the whole interest list on every call, so their cost is O(N) in watched descriptors. `epoll` (Linux) and `kqueue` (BSD, macOS) register interest once and keep a kernel-side ready list, so each wait costs O(ready).
- **Completion**: the program submits the operation itself (buffer included) and is told when it is done. Windows IOCP and Linux `io_uring` work this way; `io_uring` uses shared submission and completion rings so that many operations cost one system call, or none in polled modes. Completion APIs also handle regular files, which readiness APIs cannot make asynchronous because a file is always "ready".

`epoll` offers **level-triggered** notification (report while readable) and **edge-triggered** notification (report on each transition to readable). Edge-triggered mode cuts redundant wakeups but obliges the program to drain each descriptor until `EAGAIN`, as `epoll(7)` warns.

## Worked example

| Model | Threads for 10,000 idle connections | Work per wakeup with 50 ready |
|---|---|---|
| Blocking, thread per connection | 10,000 (≈ 9.8 GiB of reserved stacks at 1 MiB) | n/a: each thread wakes separately |
| `poll` | 1 to a few | scan 10,000 entries in kernel and user space |
| `epoll`, level-triggered | about one per core | 50 entries returned |
| `io_uring` | about one per core | 50 completions, reads already done |

An edge-triggered read loop, written as pseudocode in C# syntax over a raw non-blocking descriptor:

```csharp
while (true)
{
    int n = ReadNonBlocking(fd, buf);            // > 0: bytes read, 0: EOF, -1: EAGAIN
    if (n > 0) { Process(buf.AsSpan(0, n)); continue; }
    if (n == 0) CloseConnection(fd);
    break;                                       // EAGAIN: drained; wait for the next edge
}
```

.NET hides the model behind `Socket` and `async`/`await`: its socket engine uses `epoll` on Linux, `kqueue` on macOS and IOCP on Windows, which is why one thread pool can serve tens of thousands of connections.

## Where this shows up today

As of November 2026, `io_uring` is the fastest Linux I/O interface but also the most restricted: Docker's and containerd's default seccomp profiles block its system calls, Linux offers `kernel.io_uring_disabled` to turn it off, and Google disabled it on ChromeOS and its production servers in 2023 after most kCTF kernel exploits used it. Portable servers therefore treat `io_uring` as an optimization with an `epoll` fallback.

## Pitfalls checklist

- Using `select` or `poll` with thousands of descriptors.
- Reading once per edge-triggered event instead of draining to `EAGAIN`.
- Treating readiness as "the data has been read".
- Shipping `io_uring` code without a fallback for environments that block it.

## Key takeaways

- `poll`/`select` cost O(watched) per call; `epoll`/`kqueue` cost O(ready).
- Readiness says "try now"; completion says "done".
- Edge-triggered descriptors must be drained until `EAGAIN`.
- `io_uring` batches submissions and completions, but is often disabled for security reasons.

## Sources

- Linux man-pages: `select(2)`, `poll(2)`, `epoll(7)`, `io_uring(7)`, `io_uring_setup(2)`.
- Linux kernel documentation, admin-guide/sysctl/kernel (`io_uring_disabled`, `io_uring_group`).
- Docker documentation, "Seccomp security profiles for Docker".
- Google Security Blog, "Learnings from kCTF VRP's 42 Linux kernel exploits submissions" (June 2023).
- Kegel, D., "The C10K problem".
