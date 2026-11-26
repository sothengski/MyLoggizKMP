# File picker: design

Date: 2026-11-26 · Status: approved 2026-11-26

## Intent

The spec's import and export features (one `.md` file in, one `.md` file out)
need a way to let the user pick a file to read and choose where to save one.
`AGENTS.md` rules out a library: `:core:files` gets its own `expect`/`actual`
code, with the Storage Access Framework on Android and
`UIDocumentPickerViewController` on iOS. This work builds that module as
**general-purpose infrastructure that knows nothing about Markdown**. Callers
pass in what to filter for and how big a file may be. The notes feature
supplies the Markdown rules later, when the import and export buttons are built.

## Goals

- Open one file chosen by the user and return its display name and bytes.
- Save bytes to a place and name the user confirms, and return the name the
  system actually saved under.
- The caller supplies the file filter (MIME types and extensions). It is applied
  as tightly as each platform allows.
- The caller supplies a maximum size. A larger file is refused before it is read
  into memory.
- Cancelling either picker is not an error.
- Results survive Android killing the app while a picker is open (agreed reason
  for choosing approach 2).
- Builds on Android and iOS (`iosArm64`, `iosSimulatorArm64`). Unit tests are
  green on both.

## Non-goals (this work)

- **Markdown-specific rules.** These are the `.md` filter values, the 1 MB cap,
  strict UTF‑8 decoding, BOM stripping, title from file name and `Untitled.md`.
  They belong to the notes feature and are recorded under *Agreed for the import
  and export feature* below, so they aren't lost.
- Import and export buttons, snackbars, ViewModel actions and strings.
- Koin wiring. The module exposes composables, not injected services.

## Anti-goals

- Anything Markdown-specific inside `:core:files`.
- Any third-party file-picker library.
- Bulk pick or bulk save: one file at a time (spec *Out of scope*).
- Designed UI. The system pickers are used as they are. The prototype's picker
  sheet is explicitly a stand-in ("which the app doesn't design").

## Constraints

- `AGENTS.md`: hand-written `expect`/`actual`, and features use the module only
  through its common API.
- Errors follow `kmp-error-handling`: `Result<T, FileError>`, never thrown.
  `CancellationException` is rethrown.
- Unit tests in `commonTest` only. The platform pickers can't be unit-tested, so
  only the shared logic is (see *Tests*).
- No new libraries. `androidx.activity:activity-compose` is already in the
  catalog (`androidx-activity-compose`). iOS uses the platform's UIKit,
  Foundation and UniformTypeIdentifiers bindings.

## Approaches

**API shape (decided by the user: 2).**
1. A plain suspend interface called from the ViewModel. It keeps `kmp.library`
   and is trivial to fake. However, Android needs an activity holder wired in
   `MainActivity`, and if the app is killed while the picker is open the result
   is silently lost. Rejected.
2. **Compose launchers used in a screen's Root** (`rememberFilePicker`,
   `rememberFileSaver`). Results reach the ViewModel as ordinary Actions.
   Android's activity-result registry survives process death, and no wiring is
   needed in `androidApp`. The module becomes `cmp.library`. **Chosen.**

**Import edge cases (decided by the user).**
- Size: **B**, a cap with its own message (the value lives with the caller; see
  below).
- Filter: **filter for the type where the platform allows it, with filters
  always passed in from outside** so the module stays reusable.

## Design

### Build

- `core/files/build.gradle.kts` switches from `convention.kmp.library` to
  `convention.cmp.library`, and adds `androidMain` →
  `libs.androidx.activity.compose`.
- `AGENTS.md` module table: the `:core:files` row's plugin becomes `cmp.library`,
  and its description says it holds Compose launchers.

### Common API (`com.sothengski.myloggiz.core.files`)

```kotlin
/** What the open picker offers. Android uses [mimeTypes]; iOS uses both, mapped to system file types. */
data class FileFilter(val mimeTypes: List<String>, val extensions: List<String>)

class PickedFile(val name: String, val bytes: ByteArray)   // name = display name incl. extension
data class SavedFile(val name: String)                      // name the system actually saved

enum class FileError : Error { TOO_LARGE, READ_FAILED, WRITE_FAILED }

interface FilePickerLauncher { fun launch() }
interface FileSaverLauncher { fun launch(suggestedName: String, bytes: ByteArray) }

@Composable expect fun rememberFilePicker(
    filter: FileFilter,
    maxBytes: Long,
    onResult: (Result<PickedFile?, FileError>) -> Unit,   // Success(null) = cancelled
): FilePickerLauncher

@Composable expect fun rememberFileSaver(
    mimeType: String,
    onResult: (Result<SavedFile?, FileError>) -> Unit,    // Success(null) = cancelled
): FileSaverLauncher
```

`onResult` is always called on the main thread. File I/O runs on
`Dispatchers.IO` inside the launcher's own composition-scoped coroutine.

### Shared logic (`commonMain`, unit-tested)

- `safeFileName(name)` is **public**. Its input is a full name with extension,
  such as `"Weekend checklist.md"`. It:
  - replaces `/ \ : * ? " < > |` and control characters with `-`, and trims
    whitespace from the base name;
  - shortens the base name, never the extension, so the whole name fits in 255
    UTF‑8 bytes without splitting a character;
  - returns `""` when the base name is blank after cleaning (`""`, `"   "`,
    `".md"`, `"   .md"`). That way no hidden `.md` file is ever produced.

  **The caller cleans the name and applies its own fallback**, for example
  `safeFileName("$title.md").ifEmpty { "Untitled.md" }`. The saver re-applies
  `safeFileName` defensively (it's idempotent). If that leaves `""`, the saver
  returns `WRITE_FAILED` without opening a picker.
- `readLimited(maxBytes, readChunk)`: reads from a platform source in chunks and
  returns `TOO_LARGE` as soon as more than `maxBytes` arrive. It's the fallback
  for when the platform doesn't report a size up front, so an oversized file is
  never fully loaded.

### Android (`androidMain`)

- **Pick:** `rememberLauncherForActivityResult(OpenDocument())`, launched with
  `filter.mimeTypes`.
  - On a URI, query `OpenableColumns.DISPLAY_NAME` and `SIZE`. If the size is
    known and over `maxBytes`, return `TOO_LARGE`. Otherwise open the input
    stream with `readLimited`.
  - Failures (`SecurityException`, `IOException`, provider gone) return
    `READ_FAILED`.
- **Save:** `rememberLauncherForActivityResult(CreateDocument(mimeType))`.
  - Before launching, the bytes are written to a staging file in `cacheDir`, and
    its path is kept with `rememberSaveable`. That way the content survives
    process death, and large notes avoid the Bundle size limit.
  - On a URI, copy the staging file to it, then query `DISPLAY_NAME` for
    `SavedFile`. Either way the staging file is deleted afterwards.
  - A staging or copy failure returns `WRITE_FAILED`.

### iOS (`iosMain`)

- **Pick:** `UIDocumentPickerViewController(forOpeningContentTypes:, asCopy = true)`.
  - The content types are built from `UTType(filenameExtension:)` for each
    extension and `UTType(mimeType:)` for each MIME type, de-duplicated, falling
    back to `UTTypeData` if the list is empty.
  - The picker is presented from `LocalUIViewController.current`, and the
    delegate is kept alive with `remember`.
  - The size is checked with `NSURLFileSizeKey` before reading `NSData`. The
    name comes from `lastPathComponent`.
  - With `asCopy = true` the system copies the file into the app's tmp folder,
    and that copy is deleted after reading.
  - The deployment target is iOS 18.2, so every API used here (iOS 14+) is
    available.
- **Save:** the bytes are written to `NSTemporaryDirectory()/<uuid>/<safe name>`,
  then `UIDocumentPickerViewController(forExportingURLs:, asCopy = true)` is
  presented. The picked URL's `lastPathComponent` becomes `SavedFile.name`, and
  the temp folder is always removed.

### Tests (`:core:files` `commonTest`)

- `safeFileName`:
  - each reserved character and control characters
  - emoji, Khmer and mixed scripts kept intact
  - a 300-character title shortened to 255 bytes with the extension kept, and no
    broken multi-byte character at the cut
  - leading and trailing spaces
  - blank input → `""`
  - a name that is only an extension (`".md"`, `"  .md"`) → `""`
  - idempotence: cleaning an already-clean name changes nothing
- `readLimited`:
  - exactly `maxBytes` passes and `maxBytes + 1` fails
  - an empty source
  - chunk boundaries that straddle the limit
  - a read error mapped to `READ_FAILED`
  - cancellation rethrown

## Agreed for the import and export feature (later work, not this module)

- **Filter:** Markdown MIME types and the `md` extension. Android providers often
  label `.md` files `text/plain` or `application/octet-stream`, so the Android
  list has to be looser than iOS's.
- **Import checks, in order:**
  1. Over 1 MB (`maxBytes = 1_048_576`): *Couldn’t import “Recipes.md”. The file
     is over 1 MB.*
  2. Not valid UTF‑8, or `READ_FAILED`: *Couldn’t import “Recipes.md”. The file
     isn’t readable text.*
  3. Otherwise the title is the name minus a `.md` ending, and the text is the
     contents unchanged apart from a leading BOM.
- **Cancel** does nothing and shows no message.
- **Export:**
  - The suggested name is `safeFileName("<title>.md")`, falling back to
    `Untitled.md`.
  - The success snackbar uses `SavedFile.name`.
  - Pick the MIME type for `CreateDocument` with care. Some Android providers
    add their own extension, for example `Note.md.txt` with `text/plain`.
    `SavedFile.name` keeps the snackbar truthful either way.
  - **Export failure copy is missing from the design.** Ask before building it.
- **Design mismatch to fix in `design/`:** the prototype's failing file is
  “Recipes.md, 4.1 MB” showing the not-readable-text message. Under the 1 MB cap
  it would show the size message. Change the example file's size, or pair it
  with the size message.

## Risks (verify during implementation)

- **iOS `.md` filtering may not be exact.** `UTType(filenameExtension: "md")`
  can return a dynamic type when nothing on the device declares Markdown. Then
  `.md` files could show up greyed out in the picker.
  - Verify on the simulator.
  - If it fails, the fix is an imported-type declaration
    (`net.daringfireball.markdown`, extension `md`) in `iosApp`'s Info.plist.
    That keeps `:core:files` generic.

## Left to the builder

File split, KDoc wording, test names and internal helper names, following the
project skills.

## Builder's calls (check these)

- **The module returns bytes, not text.** Decoding is the caller's rule, which
  keeps the module general-purpose.
- **A non-`.md` file that slips past Android's loose filter isn't rejected by
  extension** (earlier option A). Only a `.md` ending is stripped from the title.
  This is for the feature to apply, and you didn't reject it.
- **Saving stages content in a temp or cache file on both platforms.** iOS's
  export picker needs an existing file, and on Android staging is what makes
  saves survive process death.
- **No previews for these composables.** They draw nothing (they only launch
  system UI), so the preview rule in the definition of done has nothing to show.
- **`onResult` always gets the latest lambda** (`rememberUpdatedState`), so a
  result that arrives after recomposition reaches the current ViewModel.
