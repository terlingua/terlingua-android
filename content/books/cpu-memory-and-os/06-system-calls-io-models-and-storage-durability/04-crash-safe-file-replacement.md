---
title: "Crash-Safe File Replacement and Torn Writes"
questions:
  - id: "replace-sequence"
    type: "single"
    prompt: "A program must replace `config.json` so that after a crash at any moment the file holds either the complete old version or the complete new version. Which sequence is correct?"
    explanation: |-
      `rename(2)` atomically replaces the target within one file system: any observer, and the file system after recovery, sees either the old or the new name binding, never a mix. That makes the switch atomic, but durability needs two more steps. The temp file's contents must be durable *before* the rename (`fsync` the temp file), or a crash can leave the new name pointing at empty or partial data. The rename itself is a change to the directory, which is made durable by `fsync` on the directory.

      "Truncate, write, `fsync`" leaves a window in which a crash leaves a truncated or half-written file.

      "Rename, then `fsync` the file" makes the data durable only after the name already points at it, so a crash in between can expose an empty file.

      "Overwrite with `O_DIRECT`" still updates the only copy in place: a crash mid-write leaves a file that is partly old and partly new, and `O_DIRECT` changes caching, not atomicity.
    options:
      - text: "Truncate `config.json`, write the new content, then `fsync` it"
      - text: "Write temp, `fsync` it, `rename` over target, `fsync` directory"
        correct: true
      - text: "Write `config.json.tmp`, `rename` it over `config.json`, then `fsync` the renamed file"
      - text: "Open `config.json` with `O_DIRECT`, overwrite it with the new content, then `fsync` it"
  - id: "skip-dir-fsync"
    type: "single"
    prompt: "A program follows write temp → `fsync(temp)` → `rename(temp, target)` but never `fsync`s the directory. The machine loses power one second after `rename` returns. What can be found after reboot?"
    explanation: |-
      `rename` is atomic but not, by itself, durable. It updates directory entries in the page cache and the file system's journal in memory; until that metadata is written back, a crash may roll the directory back to its previous state, where the target still names the old file (and the temp name may still exist). The new content is safe on disk thanks to the earlier `fsync`, but nothing points to it yet. `fsync` on the directory's descriptor forces the rename to stable storage. On some file systems and mount options this ordering happens to be stronger, but POSIX promises nothing without the directory `fsync`.

      "Always the new version" confuses atomicity (no intermediate state) with durability (the state survives a crash).

      "Mixing old and new bytes" is what `rename`'s atomicity prevents.

      "No target at all" misdescribes `rename`, which replaces the binding in one step without deleting first.
    options:
      - text: "Always the new version, because `rename` is atomic"
      - text: "A target file mixing old and new bytes"
      - text: "Either version; the rename may not be durable"
        correct: true
      - text: "No target file at all, because `rename` deletes the old file first"
  - id: "skip-file-fsync"
    type: "single"
    prompt: "An editor saves files by writing `doc.tmp`, then calling `rename(\"doc.tmp\", \"doc\")` and `fsync` on the directory, with no `fsync` of `doc.tmp`. After a power cut some users find `doc` empty. Why?"
    explanation: |-
      Without `fsync` on the temp file, its data may still be in the page cache (or, with delayed allocation, not even assigned to disk blocks) when the directory change is made durable. After the crash the directory says `doc` is the new inode, but the inode has length 0 or no data. This exact pattern bit many applications after ext4 introduced delayed allocation in 2009, and ext4 added a heuristic (`auto_da_alloc`) to flush data on replace-by-rename. Portable code must not rely on that: `fsync` the file before the rename.

      "The directory `fsync` erased the contents" inverts cause and effect; it only made the rename durable.

      "`rename` truncates the source" is false; it moves the name without touching data.

      "Power loss always empties open files" is false; data that was flushed survives.
    options:
      - text: "The directory `fsync` erased the file's contents"
      - text: "`rename` truncates the source file when it replaces a target"
      - text: "Power loss always empties files that were open for writing"
      - text: "The rename became durable before the file's data"
        correct: true
  - id: "torn-page-states"
    type: "single"
    prompt: "A database writes 16 KB pages in place on a device that guarantees atomicity only for each 4 KB sector. If power fails during a page write, how many distinct combinations of old and new sectors could the page contain, and what is the standard defense?"
    explanation: |-
      A 16 KB page spans 16,384 / 4,096 = 4 sectors. If each sector can independently end up old or new, the page can be in 2^4 = 16 states, of which 14 are a **torn write**: neither the old nor the new page. Databases detect torn pages with per-page checksums and repair them from a copy written elsewhere before the in-place write: PostgreSQL logs a full page image the first time a page changes after each checkpoint, and InnoDB writes pages to a double-write buffer first.

      "Only 2" assumes the whole 16 KB is atomic, which the device does not promise.

      "Up to 4, use 64 KB pages" undercounts the states, and larger pages tear in more places.

      "`fsync` twice" cannot make a single multi-sector write atomic; it only waits for it.
    options:
      - text: "Up to 16; checksums plus a full-page copy elsewhere"
        correct: true
      - text: "Only 2, old or new; no defense is needed"
      - text: "Up to 4 combinations; increase the page size to 64 KB"
      - text: "Up to 16 combinations; call `fsync` twice after every page write"
  - id: "same-filesystem"
    type: "single"
    prompt: "Why must the temporary file for an atomic replace be created on the same file system as the target, typically in the same directory?"
    explanation: |-
      `rename(2)` changes directory entries that point to an existing inode; that is only possible inside one file system. Across file systems the call fails with `EXDEV`, and tools that "move" files there fall back to copy-then-delete, which is neither atomic nor crash-safe. Creating the temporary file next to the target guarantees the same file system (and, usefully, the same directory to `fsync` afterwards).

      "Cannot be `fsync`ed in the same order" names no real constraint.

      "Inherits permissions" is not how permissions work; new files get permissions from the creating process's mode and umask.

      "Cross-directory renames are equally atomic" is true only within one file system, which is exactly the condition at stake.
    options:
      - text: "Files in different directories cannot be `fsync`ed in the same order"
      - text: "`rename` is atomic only within one file system"
        correct: true
      - text: "The temporary file inherits the target's permissions only in the same directory"
      - text: "Cross-directory renames are slower but equally atomic"
  - id: "cloud-volume-durability"
    type: "single"
    prompt: "A service writes to an Amazon EBS volume, which AWS replicates across multiple servers within an availability zone. Does that replication make it safe to skip `fsync` before acknowledging writes?"
    explanation: |-
      Volume replication operates below the operating system: it protects blocks once the instance has sent them to the volume. A buffered `write()` only reaches the instance's page cache, which lives in the instance's RAM; if the instance or its host fails, those dirty pages vanish no matter how well the volume is replicated. `fsync` is what sends them, and waits for the volume to acknowledge. As of November 2026, AWS documents EBS volumes as replicated within an availability zone, with an annual failure rate of 0.1% to 0.2% for most volume types and 0.001% for io2 Block Express; those figures describe volume loss, not the loss of unflushed writes.

      "Every `write()` durable immediately" ignores the page cache.

      "99.999% durability" is a volume-failure statistic, unrelated to unflushed data.

      "EBS ignores `fsync`" is false; flushes reach the volume and wait for its acknowledgment.
    options:
      - text: "Yes: replicated volumes make every `write()` durable immediately"
      - text: "Yes, as long as the volume type has 99.999% durability"
      - text: "No: unflushed page-cache data is lost if the instance fails"
        correct: true
      - text: "No, because EBS volumes ignore `fsync` entirely"
---
## Learning objectives

- Perform an atomic, durable file replacement with the right sequence of `fsync` and `rename`.
- Explain what goes wrong when either `fsync` is skipped.
- Count the states a torn multi-sector write can leave, and name the standard defenses.
- Separate storage replication from application durability.

## The invariant

Crash consistency is about which states the disk can be in after power fails at an arbitrary instant (Arpaci-Dusseau, OSTEP; Pillai et al., OSDI 2014). Two tools from POSIX make whole-file updates safe:

- **`rename(2)` is atomic within a file system.** Replacing a target by renaming over it leaves the name bound either to the old file or to the new one; no reader ever sees a partial file.
- **`fsync` makes data and metadata durable**, and a directory's own `fsync` makes changes to its entries (creations, renames) durable.

The crash-safe replacement recipe therefore has four steps, all in the target's directory:

1. Write the new content to a temporary file in the same directory.
2. `fsync` the temporary file, so its data is durable before anything points to it.
3. `rename` it over the target: the atomic switch.
4. `fsync` the directory, so the switch itself survives a crash.

In-place updates are harder. Devices guarantee atomicity, at best, for a single sector (commonly 512 bytes or 4 KB), so a larger write interrupted by power loss can be **torn**: some sectors new, some old. Databases detect torn pages with checksums and repair them from a full copy written elsewhere first (PostgreSQL's full-page writes in the WAL, InnoDB's double-write buffer) or avoid in-place updates altogether (copy-on-write and log-structured designs).

## Worked example

```csharp
static void AtomicWrite(string path, ReadOnlySpan<byte> content)
{
    string full = Path.GetFullPath(path);
    string dir = Path.GetDirectoryName(full)!;
    string tmp = Path.Combine(dir, $".{Path.GetFileName(full)}.{Guid.NewGuid():N}.tmp");

    using (var fs = new FileStream(tmp, FileMode.CreateNew, FileAccess.Write))
    {
        fs.Write(content);
        fs.Flush(flushToDisk: true);          // 1-2: data durable before anything points to it
    }
    File.Move(tmp, full, overwrite: true);    // 3: rename(2), atomic on one file system
    FsyncDirectory(dir);                      // 4: make the rename durable
}

[DllImport("libc", SetLastError = true)] static extern int open(string path, int flags);
[DllImport("libc", SetLastError = true)] static extern int fsync(int fd);
[DllImport("libc", SetLastError = true)] static extern int close(int fd);

static void FsyncDirectory(string dir)        // .NET has no public API for this on Unix
{
    int fd = open(dir, 0 /* O_RDONLY */);
    if (fd < 0) throw new IOException($"open({dir}) failed: {Marshal.GetLastPInvokeError()}");
    try { if (fsync(fd) != 0) throw new IOException($"fsync({dir}) failed: {Marshal.GetLastPInvokeError()}"); }
    finally { close(fd); }
}
```

| Step skipped | Possible state after a crash |
|---|---|
| `fsync` of the temp file | target names a new, empty or partial file |
| `rename` (write in place instead) | truncated or half-written target |
| `fsync` of the directory | old target back, new content orphaned under the temp name |
| none | old or new target, complete |

A 16 KB page over 4 KB sectors has 4 independently written sectors and 2^4 = 16 possible post-crash states, 14 of them torn.

## Where this shows up today

As of November 2026, AWS documents that EBS volumes are replicated across servers within an availability zone, with an annual failure rate of 0.1% to 0.2% for most volume types and 0.001% for io2 Block Express. That protects data the volume has received; it does nothing for writes still in an instance's page cache, so the recipe above applies unchanged on cloud volumes.

## Pitfalls checklist

- Writing configuration or state files in place with truncate-and-write.
- Skipping the `fsync` of the temporary file or of the directory.
- Creating the temporary file in `/tmp`, on another file system.
- Updating multi-sector pages in place without checksums and a recovery copy.

## Key takeaways

- `rename` gives atomicity; `fsync` on the file and on the directory gives durability.
- Order matters: make data durable before making it reachable.
- Multi-sector writes can tear; detect with checksums, repair from a separate copy.
- Replicated storage does not replace `fsync`: the page cache sits above it.

## Sources

- Linux man-pages: `rename(2)`, `fsync(2)`.
- Pillai, T. S., et al., "All File Systems Are Not Created Equal: On the Complexity of Crafting Crash-Consistent Applications", OSDI 2014.
- Arpaci-Dusseau, R. H., and Arpaci-Dusseau, A. C., *Operating Systems: Three Easy Pieces* (crash consistency: FSCK and journaling).
- PostgreSQL documentation, `full_page_writes`; MySQL documentation, InnoDB doublewrite buffer.
- AWS, Amazon EBS features and documentation (durability and replication within an Availability Zone).
