# Terlingua Books (Android)

A free, open-source, 100% offline native Android reader and quiz companion for Terlingua Books,
distributed directly via GitHub Releases and Obtainium — no Google Play Store and no internet
connection required.

Built with **Kotlin**, **Jetpack Compose**, **Material 3 Adaptive**, **Navigation 3**, and
**Room 3 (SQLite + FTS5)** on **AGP 9.5+** and **Gradle 9.9+**. Targets **Android 8.0 (API 26)**
through **Android 17 (API 37)** across candy-bar phones, foldables, tablets, and notebook-style
Android PCs.

## Features

- **100% Offline & Private** — Zero network permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, and `ACCESS_LOCAL_NETWORK` are stripped from the merged manifest with `tools:node="remove"` and CI fails if any reappear); all books, authors, avatars, code highlighting, and quizzes are compiled into the APK at build time
- **Library Dashboard** — "Continue reading" card, study stats and day streak, filters by status or tag, five sort orders, and procedurally drawn covers for books without an image
- **Offline Full-Text Search** — Instant SQLite FTS5 search across all books, chapters, and sections, with type filters, highlighted matches, and recent searches
- **Comfortable Reader** — Text size, Sans/Serif font and line spacing settings, reading progress strip, callouts for notes, tips and warnings, copy and wrap buttons on code, zoomable images, and a focus mode that hides the contents pane on large screens
- **Interactive MCQs** — Single-answer (radio) and multiple-answer (checkbox) quizzes with immediate evaluation, retry, "Show answer", Markdown explanations, sticky completion state, and a celebration when a section or book is finished
- **Adaptive Multi-Device UI** — Material 3 `ListDetailPaneScaffold` adapts seamlessly to phones, foldables, tablets, and desktop/Chromebook windows with full keyboard and mouse support
- **Themes** — System, Light, Dark, Sepia, Solarized Light, Solarized Dark, and High Contrast, picked from live preview swatches
- **Multisensory Feedback** — Visual press effects alongside optional haptics and procedurally synthesised sound cues (configurable in Settings and respectful of silent/DND mode)
- **Reduce Motion** — A setting, also applied when system animations are off, that replaces slides, shakes and sparks with short fades
- **Offline Progress Backup & Sharing** — Export/import portable `.terlingua-progress.json` files (`schemaVersion = 1`) via Android Share Sheet (messaging apps, email, Bluetooth, Quick Share, USB, Syncthing) or Storage Access Framework, plus air-gapped QR code transfer with conflict-free merging
- **Automated Releases** — Every push to `main` builds and signs a universal APK and publishes a full GitHub Release for Obtainium
- **About & Licenses** — In-app screen listing the AGPLv3 license, source link and every bundled component

## Repository Structure

```text
terlingua-android/
├── LICENSE                       # GNU AGPLv3
├── README.md
├── export.sh                     # LLM context exporter (file tree + source; excludes content/ bodies)
├── .github/
│   ├── dependabot.yml            # Weekly updates for Gradle dependencies and GitHub Actions
│   └── workflows/
│       ├── pr-check.yml          # Build + tests on pull requests
│       └── release.yml           # Build + tests + signed universal APK + GitHub Release on main
├── gradle/
│   ├── libs.versions.toml        # Version Catalog (latest stable FOSS dependencies only)
│   └── wrapper/
├── build-logic/                  # Pure JVM/Kotlin Gradle content compiler (Markdown/YAML -> SQLite FTS5)
├── content/                      # Manually maintained books, authors, and author images
│   ├── authors/
│   ├── images/authors/
│   └── books/
└── app/                          # Native Android app (Kotlin + Jetpack Compose)
```

## Quick Start

Requirements: JDK 17+ to run Gradle (21 or 25 recommended) and an Android SDK with platform 37.1 (`platforms;android-37.1`) and build-tools 37.0.0 (`build-tools;37.0.0`).

```bash
./gradlew -p build-logic test       # content compiler tests (YAML/Markdown -> SQLite FTS5)
./gradlew :app:testDebugUnitTest    # unit, integration and Robolectric Compose UI tests
./gradlew :app:assembleDebug        # compiles content/ into the APK automatically
./gradlew :app:installDebug         # install on a connected device
./gradlew testAll                   # both test suites
```

Robolectric runs Android 17 (API 37), which needs Java 21, so unit tests always run on a JDK 21
toolchain. Gradle uses an installed JDK 21 if it finds one and otherwise downloads it once through the
Foojay toolchain resolver.

The build works with an empty `content/books/` (the app shows an empty state). Tests never read
`content/`; they use fixtures in `app/src/test/resources/fixtures/`.

## Architecture

- **`build-logic/`** — Gradle plugin `terlingua.content`. A per-variant `compile<Variant>TerlinguaContent`
  task (configuration-cache safe, cacheable) validates `content/`, renders Markdown to a JSON block tree
  with build-time syntax highlighting, writes `terlingua/terlingua-books.db` (with an FTS5 index) and
  copies referenced images. Output is wired in with `variant.sources.assets.addGeneratedSourceDirectory`,
  so nothing generated is committed.
- **`app/`** — single-activity Compose app. `domain/` (models, `BookProgress` schema v1, merge/codec
  logic, study stats, callout detection), `data/` (bundled-SQLite content reader, Room 3 progress store,
  DataStore settings, SAF/FileProvider I/O), `ui/` (Navigation 3 destinations, `ViewModel` + `StateFlow` per
  screen, `ui/components/` for shared icons, covers and celebrations), `feedback/` (`FeedbackEvent` cues
  delivered through the `FeedbackPlayer` sound and `AndroidHaptics` vibration channels).
- Icons beyond the core Material set are small vector paths in `ui/components/Icons.kt`; fonts are the system
  Sans, Serif and Monospace families.
- The content database is opened with the **bundled SQLite driver** so FTS5 is available on every API level.

## Keyboard, mouse and large screens

- Tablets, unfolded foldables, Chromebooks and desktop windows show the table of contents and the
  reader side by side (`NavigableListDetailPaneScaffold`); state survives folding and resizing.
- The pane button in the reader's top bar hides the table of contents for distraction-free reading.
- Mouse hover and wheel work everywhere. No orientation or aspect-ratio locks are declared.

| Key | Action |
| --- | --- |
| `Tab` / `Shift+Tab` | Move focus, shown with a focus ring |
| `Enter` / `Space` | Activate the focused control |
| `Esc` | Leave focus mode, otherwise go back |
| `←` / `→` | Previous / next section in the reader |
| `Page Down` / `Page Up`, `Space` / `Shift+Space` | Scroll the reader by a page |
| `Home` / `End` | Jump to the start / end of the section |
| `1`–`9` | Pick an option of the focused question |

## Content Format

All book content lives under `content/` and is compiled into a read-only SQLite FTS5 database
inside the APK during the Gradle build.

### Book and chapter manifests

```yaml
# content/books/<book-slug>/book.yml
title: Blazor Basics
author: terlingua-team          # author id (file name in content/authors), or a list
summary: Learn the fundamentals.
date: 2026-01-15                # optional; books dated after the UTC build date are skipped
updated: 2026-03-01             # optional
tags: [dotnet, web]
image: images/books/blazor.png  # optional, relative to content/
draft: false                    # optional

# content/books/<book-slug>/<NN>-<chapter-slug>/chapter.yml
title: Getting Started
summary: Optional chapter summary.
draft: false
```

Images in Markdown (`![alt](../../../images/x.png)` or `/images/x.png`) are bundled when they resolve to a
file under `content/`; remote images are shown as links because the app has no network access.

### Directory Layout

```text
content/
├── authors/
│   └── terlingua-team.yml        # author profile
├── images/
│   └── authors/
│       └── terlingua-team.png    # avatar referenced by `avatar: images/authors/...`
└── books/
    └── blazor-basics/            # book slug (lowercase, digits, single hyphens)
        ├── book.yml              # title, author, summary, date, updated, tags, image, draft
        ├── 01-getting-started/   # NN-chapter-slug; number sets display order
        │   ├── chapter.yml       # title, summary, draft
        │   ├── 01-intro.md       # NN-subchapter-slug.md
        │   └── 02-setup.md
        └── 02-components/
            └── ...
```

Chapters and subchapters are ordered numerically by their prefix (`01`, `05`, `10` gaps are fine).
Drafts (`draft: true`) and future-dated books (`date` after the UTC build date) are skipped.

### Author Manifest (`content/authors/<id>.yml`)

```yaml
name: Terlingua Team
email: hello@terlingua.example
bio: Building free, open-source learning tools.
avatar: images/authors/terlingua-team.png
socials:
  github: terlingua
  mastodon: "@terlingua@mastodon.social"
```

### Subchapter Format (`NN-slug.md`)

```markdown
---
title: What is this concept?
questions:
  - id: runtime                   # optional, defaults to q1, q2…; keep stable once published
    prompt: Where does the code run?
    explanation: Shown after a correct answer or when revealed.   # optional
    options:
      - text: On a remote server
      - text: Locally on your device
        correct: true
  - id: properties
    prompt: Which statements are true?
    type: multiple                # optional: single | multiple
    options:
      - id: offline               # optional, defaults to a, b, c…
        text: It works without internet access
        correct: true
      - text: It requires an account
---
Markdown body…
```

- `type` is inferred when omitted: more than one `correct: true` option implies `multiple`.
- Set `type: multiple` explicitly to show checkboxes even when only one option is correct.
- Prompts, options, and explanations support Markdown (inline code, emphasis, links).
- A blockquote that opens with a bold label is shown as a callout: `> **Tip:** …`. Recognised labels are Note,
  Info, Tip, Rule of thumb, Warning, Caution, Important and Key takeaway(s); other quotes stay plain.
- Reader progress is keyed on question and option IDs—keep IDs stable once published.
- Invalid content (no correct option, fewer than 2 options, unnumbered files, missing `chapter.yml`, malformed YAML, duplicate IDs) fails the Gradle build with a clear error list.
- Quote option text that YAML would parse as booleans, numbers, or null (`"Yes"`, `"50"`), and avoid `yes`, `no`, `true`, `false`, and `null` as IDs.

## Offline Progress & Sharing

- A section is complete once every question has been answered correctly, or—if it has no questions—once it has been opened.
- Progress is stored locally on device using the `BookProgress` v1 schema (`schemaVersion = 1`).
- Study stats are derived from that progress; nothing extra is recorded. The streak counts consecutive days with
  stored activity, so it can read low when a section is revisited, because only its latest visit is kept.
- **Share / Backup:** Export a `.terlingua-progress.json` file via the Android Share Sheet (works over Signal, WhatsApp, Telegram, Email, Bluetooth, Quick Share, Syncthing, or local Files via Storage Access Framework).
- Exported files are named with the UTC time, for example `terlingua-2026-12-23-18-30-05.terlingua-progress.json`.
- **QR Transfer:** Transfer a single book's progress air-gapped between two devices using a compressed QR code (open-source ZXing + CameraX; no Google Play Services). The code is shown at full screen brightness with a capacity meter; the scanner has a viewfinder and a torch button.
- **Conflict-Free Merge:** Imports default to a safe merge (`answeredCorrectly` is sticky via logical OR, earliest `firstVisitedAt` is preserved, and newest `updatedAt` wins for last-visited location), with a preview diff before applying and an optional Replace mode.

## Releases & Obtainium

Every push to `main` runs tests, builds a **single universal signed release `.apk`**, and publishes a
**full GitHub Release** (never pre-release) with a `.sha256` checksum.

### Installing with Obtainium

1. Install [Obtainium](https://github.com/ImranR98/Obtainium).
2. Add a new app with source URL: `https://github.com/terlingua/terlingua-android`
3. Set the APK filter regex (if needed) to `.*\.apk$`.
4. Verify and pin the signing certificate SHA-256 fingerprint on first install using `apksigner` or Obtainium's built-in hash check:
   ```bash
   apksigner verify --print-certs terlingua-books-*.apk
   ```

### Creating a signing key (once)

```bash
keytool -genkeypair -v -keystore release.keystore -alias terlingua -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 release.keystore > release.keystore.base64   # paste into the KEYSTORE_BASE64 secret
```

Keep the keystore safe: Obtainium (and Android) only accept updates signed with the same key.

### CI dependency downloads

- Both `settings.gradle.kts` files list Google's mirror of Maven Central ahead of Maven Central itself, because
  Maven Central rate-limits shared CI addresses with `429 Too Many Requests`. Maven Central stays as the fallback
  for artifacts the mirror does not have yet.
- `release.yml` saves the Gradle cache only when every step has passed. Entries are never overwritten, so a cache
  saved by a failed run would otherwise be restored, incomplete, until a Gradle file changes.

### CI Signing Secrets

GitHub Actions (`release.yml`) expects these repository secrets:

- `KEYSTORE_BASE64` — Base64-encoded release `.jks`/`.keystore`
- `KEYSTORE_PASSWORD` — Keystore password
- `KEY_ALIAS` — Signing key alias
- `KEY_PASSWORD` — Signing key password

## LLM Context Export

`export.sh` writes `docs/llm/dump.txt`, a snapshot of the repository for LLM context:

- **`## File Tree`** — Indented tree of **all git-tracked files** (including `content/`)
- **`## Path only`** — Binary files outside `content/` and `docs/`
- **`## Files`** — Full text of source, Gradle config, workflows, and `README.md` (`content/` and `docs/` file bodies are excluded)

```bash
bash export.sh                         # whole repository (excluding content/ and docs/ bodies)
bash export.sh -- app/src              # narrow with git pathspecs
bash export.sh -f -o /tmp/book.txt -- content/books/my-book   # explicitly include full text of one book
```

## Feedback, sound and haptics

Every interaction reports a `FeedbackEvent` (tap, toggle, copy, reveal, correct, incorrect, section complete,
success), delivered through two independent channels:

- **Sound** — `ToneSynthesizer` renders short bell-like cues in code, so the repository ships no audio files.
  They are written once to `cacheDir/sfx/` and played through `SoundPool`. Raise `ToneSynthesizer.VERSION`
  after changing a cue to refresh cached copies. Sounds never play in silent, vibrate or Do Not Disturb modes,
  or while the app is in the background.
- **Haptics** — `AndroidHaptics` uses composed primitives where the device supports them, then predefined
  effects (API 29+), then waveforms, and honours the system touch-feedback setting. This is why the app
  requests the `VIBRATE` permission.

Both can be switched off separately in Settings, which also has preview buttons for the main cues.

## Technology & Licensing

All dependencies are free and open-source software compatible with **GNU AGPLv3** — no Google Play Services, no proprietary SDKs, and no payment required, ever.

Licensed under **GNU AGPLv3**. See [LICENSE](LICENSE).
