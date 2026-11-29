---
title: "The Page Cache, write, fsync and O_DIRECT"
questions:
  - id: "write-returns"
    type: "single"
    prompt: "On Linux, a buffered `write()` to a regular file returns success. Assuming nothing else is done, which failure can that data still be lost to?"
    explanation: |-
      A buffered `write()` copies the bytes into the kernel's page cache, marks the pages dirty and returns; writeback to the device happens later (typically within seconds, under the kernel's dirty-page policy). From that moment the data belongs to the kernel, so it survives the process exiting or crashing, and other processes see it immediately. It does not survive the kernel or the machine going down before writeback.

      "The process crashing" cannot lose it: the data is already in kernel memory.

      "Another process reading it" sees the new data from the page cache; reading never loses data.

      "Only after the data is on the device" describes `O_SYNC`/`O_DSYNC` writes or a write followed by `fsync`, not plain `write()`.
    options:
      - text: "A kernel crash or power loss before the page cache is written back"
        correct: true
      - text: "The writing process crashing immediately after `write()` returns"
      - text: "Another process reading the file before writeback"
      - text: "Nothing; `write()` returns only after the data is on the device"
  - id: "dotnet-flush"
    type: "single"
    prompt: "A .NET program writes a record with a `FileStream` and must not acknowledge it until it would survive a power cut. Which call provides that guarantee (assuming the storage device honors cache flushes)?"
    explanation: |-
      `Flush()` (like C's `fflush`) moves the user-space buffer into the operating system with a `write` call; the data is then in the page cache, not on stable storage. `Flush(true)` additionally asks the OS to make it durable: `fsync` on Unix-like systems and `FlushFileBuffers` on Windows. Only after that returns successfully may the program acknowledge the record.

      "`Flush()`" stops at the OS boundary.

      "`Dispose()`" flushes the user-space buffer and closes the handle; closing does not imply `fsync`.

      "`AutoFlush`" makes every write call `Flush()`, which is still only the OS boundary.
    options:
      - text: "`stream.Flush()`"
      - text: "`stream.Flush(flushToDisk: true)`"
        correct: true
      - text: "`stream.Dispose()`"
      - text: "`writer.AutoFlush = true` on a `StreamWriter` wrapping the stream"
  - id: "fdatasync-scope"
    type: "single"
    prompt: "A write-ahead log appends records to a file, so every append increases the file size. What does `fdatasync` write that `fsync` would also write, and what may it skip?"
    explanation: |-
      `fsync(2)` flushes the file's data and all its metadata (inode). `fdatasync` flushes the data and only the metadata needed to read that data back correctly, which includes the file size when it changed, but not timestamps such as `st_mtime`. For appends, `fdatasync` therefore still writes the size; for overwrites in place within a preallocated file, it may avoid a metadata write entirely, which is why databases preallocate log files.

      "Skips the file size" contradicts the man page: size is needed to retrieve the data.

      "Nothing until close" describes no real call.

      "All metadata, exactly like `fsync`" ignores the timestamp exception that makes `fdatasync` cheaper.
    options:
      - text: "It writes only the data and skips the file size, so the appended records may be unreachable"
      - text: "It writes nothing until the file is closed"
      - text: "It writes the data and the new file size, and may skip metadata such as the modification time"
        correct: true
      - text: "It writes the data and all metadata, exactly like `fsync`"
  - id: "fsync-retry-bug"
    type: "single"
    prompt: "A storage engine handles `fsync` errors like this:\n\n```csharp\nwhile (fsync(fd) != 0)\n    Thread.Sleep(100);      // retry until it succeeds\nAcknowledgeCommits();\n```\n\nWhy is this dangerous on Linux?"
    explanation: |-
      When writeback of dirty pages fails, Linux reports the error to `fsync` callers, but the failed pages may be marked clean (or dropped), and the error is reported once per file description. A retry then finds nothing dirty and returns success, although the data never reached the device. This was the 2018 "fsyncgate" discovery that led PostgreSQL to treat an `fsync` failure as fatal (panic and recover from its write-ahead log) instead of retrying. Correct handling: assume the data since the last successful `fsync` is lost, and recover from a source you trust.

      "Not thread-safe" is wrong; `fsync` can be called from any thread.

      "Writes the data twice" is wrong; retries rewrite nothing that is clean.

      "`Thread.Sleep` releases a lock" confuses sleeping with unlocking; no lock is involved.
    options:
      - text: "`fsync` is not thread-safe, so retrying from a loop corrupts the file"
      - text: "Retrying `fsync` writes the data twice and doubles disk usage"
      - text: "`Thread.Sleep` releases the file lock, letting other writers in"
      - text: "Failed pages may be marked clean, so a retry can falsely succeed"
        correct: true
  - id: "o-direct-alignment"
    type: "single"
    prompt: "A device has a 4,096-byte logical block size. A program opens a file with `O_DIRECT` and wants to write 10,000 bytes starting at file offset 1,000. What must change for the write to be accepted, and how many bytes must the aligned write cover at minimum?"
    explanation: |-
      `O_DIRECT` transfers directly between the user buffer and the device, bypassing the page cache, so `open(2)` requires the buffer address, the length and the file offset to be aligned to the device's logical block size (often 512 or 4,096 bytes; query it rather than assume). The data spans bytes 1,000 to 10,999. Aligned start: floor(1,000 / 4,096) × 4,096 = 0. Aligned end: ceil(11,000 / 4,096) × 4,096 = 12,288. So the program must read-modify-write three blocks, 12,288 bytes from offset 0. Also, `O_DIRECT` alone does not make data durable: the device may still hold it in a volatile cache until a flush.

      "Any offset and length" is wrong; misaligned direct I/O fails with `EINVAL`.

      "Only the buffer" ignores the offset and length rules.

      "Multiples of 512" uses the wrong block size for this device.
    options:
      - text: "Align offset, length and buffer to 4,096; write 12,288 bytes from 0"
        correct: true
      - text: "Nothing; `O_DIRECT` accepts any offset and length"
      - text: "Only the buffer must be aligned; write 10,000 bytes from offset 1,000"
      - text: "Offset and length must be multiples of 512; write 10,240 bytes from offset 512"
  - id: "survives-power-loss"
    type: "multiple"
    prompt: "A drive has a volatile write cache. Which of these make an acknowledged write survive a sudden power loss? Select all that apply."
    explanation: |-
      Durability requires the data to reach non-volatile media or a cache that is guaranteed to reach it. `fsync` writes back dirty pages and then sends a flush (or uses FUA writes) so the device commits its volatile cache. Enterprise SSDs with **power-loss protection** carry capacitors that let them write their cache to flash after power fails, which is why they can acknowledge flushes quickly and safely.

      "`O_DIRECT` alone" bypasses the page cache but not the device's volatile cache; the write may sit in drive DRAM.

      "`write()` returning" only means the page cache holds it.

      "`fflush()`" only moves stdio's user-space buffer into the kernel.
    options:
      - text: "Opening the file with `O_DIRECT` and doing nothing else"
      - text: "Waiting until `write()` returns successfully"
      - text: "Calling `fflush()` on the C `FILE*`"
      - text: "Following the write with `fsync`"
        correct: true
      - text: "A drive with power-loss protection"
        correct: true
---
## Learning objectives

- State exactly what `write`, `fflush`/`Flush`, `fsync`, `fdatasync` and `O_DIRECT` guarantee.
- Handle `fsync` failures correctly.
- Compute alignment for direct I/O.
- Account for device write caches and power-loss protection.

## The invariant

Data on its way to stable storage passes through several buffers, and each API call moves it across exactly one boundary (Linux `write(2)`, `fsync(2)`, `open(2)`; Arpaci-Dusseau, OSTEP, on file systems and crash consistency):

| Call | Moves data from → to | Survives process crash | Survives power loss |
|---|---|---|---|
| `fwrite`, `StreamWriter.Write` | program → user-space buffer | no | no |
| `fflush`, `Stream.Flush()` | user buffer → kernel page cache (via `write`) | yes | no |
| `write` (buffered) | program → page cache | yes | no |
| `fdatasync` | page cache → device, plus metadata needed to read the data back (such as size); then device-cache flush | yes | yes* |
| `fsync`, `Flush(true)` | page cache → device, with all metadata; then device-cache flush | yes | yes* |
| `O_DIRECT` write | user buffer → device, bypassing the page cache | yes | not without a flush or `O_DSYNC` |

\* Assuming the device honors flush commands, or has power-loss protection.

Three subtleties cause most real bugs:

- **The device has a cache too.** Drives acknowledge writes into volatile DRAM. Linux's `fsync` follows writeback with a cache flush (or uses Force Unit Access writes); drives with **power-loss protection** can acknowledge flushes quickly because they can drain the cache on power failure.
- **`fsync` errors are not retryable.** On Linux, a writeback error is reported to `fsync` callers, but the failed pages may be marked clean, so a second `fsync` can succeed without the data. Treat failure as data loss since the last successful `fsync`.
- **`O_DIRECT` is about caching, not durability.** It avoids double buffering and requires aligned buffers, offsets and lengths, but still needs a flush for durability.

Durability is expensive: each `fsync` waits for the device. **Group commit** amortizes it by making many transactions durable with one `fsync`.

## Worked example

```csharp
await using var fs = new FileStream(path, FileMode.Append, FileAccess.Write, FileShare.Read,
                                    bufferSize: 64 * 1024, FileOptions.None);
fs.Write(record);            // into FileStream's buffer
fs.Flush();                  // write(): now in the page cache, survives a process crash
fs.Flush(flushToDisk: true); // fsync()/FlushFileBuffers(): survives power loss
```

| Device | Typical flush latency | Commits/s, one `fsync` per commit | With 100 commits per `fsync` |
|---|---|---|---|
| SSD without power-loss protection | ~5 ms (illustrative) | ≈ 200 | ≈ 20,000 |
| SSD with power-loss protection | ~0.5 ms (illustrative) | ≈ 2,000 | ≈ 200,000 |

Flush latencies vary by orders of magnitude between devices; measure yours (for example with `fio --fsync=1`). Direct I/O alignment: data at bytes 1,000 to 10,999 on a 4,096-byte-block device must be written as blocks 0 to 2, 12,288 bytes from offset 0.

## Where this shows up today

As of November 2026, the `fsync(2)` man page and the Linux kernel's writeback-error reporting (errseq, since Linux 4.13) define these semantics, and PostgreSQL has treated `fsync` failures as fatal since its early-2019 releases. Cloud block volumes such as Amazon EBS are network-attached and replicated within an availability zone, so their flush latency is set by the network and replication path, not by a local drive cache.

## Pitfalls checklist

- Acknowledging work after `Flush()` instead of `Flush(true)`/`fsync`.
- Retrying `fsync` after an error and continuing as if nothing was lost.
- Assuming `O_DIRECT` means durable.
- Benchmarking durability on drives whose caches ignore flushes.

## Key takeaways

- `write` and `Flush()` reach the kernel; only `fsync`/`fdatasync` reach stable storage.
- `fdatasync` skips timestamps but not the size needed to read appended data.
- An `fsync` failure means data loss; do not retry and carry on.
- Durable throughput is bounded by flush latency; group commit amortizes it.

## Sources

- Linux man-pages: `write(2)`, `fsync(2)`, `fdatasync(2)`, `open(2)` (`O_DIRECT`, `O_DSYNC`).
- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (crash consistency, journaling).
- Rebello, A., et al., "Can Applications Recover from fsync Failures?", USENIX ATC 2020.
- PostgreSQL wiki, "Fsync Errors".
- Microsoft, .NET API documentation for `FileStream.Flush(Boolean)`.
