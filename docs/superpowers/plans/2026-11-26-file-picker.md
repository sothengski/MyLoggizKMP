# File picker Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn `:core:files` into a general-purpose Compose module that opens one user-picked file (name + bytes, size-capped) and saves bytes to a user-chosen place, on Android (Storage Access Framework) and iOS (`UIDocumentPickerViewController`).

**Architecture:** Common types plus two `expect` composables, `rememberFilePicker` and `rememberFileSaver`, with `actual`s per platform. Results go to an `onResult` lambda, which the screen's Root turns into ViewModel Actions. The only pure logic, `safeFileName` and `readLimited`, lives in `commonMain` and is unit-tested. The platform pickers aren't unit-testable and are checked by building.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, `androidx.activity:activity-compose` (Android result APIs), UIKit / Foundation / UniformTypeIdentifiers (iOS), kotlinx-coroutines, kotlin.test + AssertK.

**Spec:** `docs/superpowers/specs/2026-11-26-file-picker-design.md`

## Global Constraints

- The package and Android namespace are `com.sothengski.myloggiz.core.files`. All code lives in `core/files/src/{commonMain,androidMain,iosMain,commonTest}/kotlin/com/sothengski/myloggiz/core/files/`.
- Nothing Markdown-specific in this module. No `.md`, no 1 MB, no UTF‑8 decoding, no `Untitled`.
- No new libraries and no versions in build files. Use catalog aliases only: `libs.androidx.activity.compose`, `libs.kotlinx.coroutines.core`.
- Errors are `Result<T, FileError>` (from `:core:domain`), never thrown. `CancellationException` is always rethrown.
- Cancelling a picker returns `Result.Success(null)`.
- `onResult` is always invoked on the main thread, and it is always the latest lambda (`rememberUpdatedState`).
- File I/O runs on `Dispatchers.IO`.
- `safeFileName`: replace `/ \ : * ? " < > |` and control characters with `-`. The result must fit in **255 UTF‑8 bytes** with the extension kept. Return `""` when the base name is blank.
- Targets: Android minSdk 26, `iosArm64`, `iosSimulatorArm64`. The iOS deployment target is 18.2.
- Unit tests in `commonTest` only. No UI, instrumented or integration tests. No previews for these composables (they draw nothing).
- Commits use Conventional Commits with scope `files`. **No `Co-Authored-By` or any AI trailer.** Never push.
- Each task ends green on: `./gradlew :androidApp:assembleDebug :composeApp:linkDebugFrameworkIosSimulatorArm64 :core:files:testAndroidHostTest :core:files:iosSimulatorArm64Test`

## Review Focus

These are the inputs most likely to bite a real user that no unit test can reach, because they live in platform code. Reviewers check them by reading.

1. **Rotation, or the app being killed while a picker is open.** The result must still reach the current `onResult`. Android uses `rememberLauncherForActivityResult` (re-registers on recreation), `rememberUpdatedState(onResult)` and the staged path in `rememberSaveable` (Tasks 3 and 4).
2. **Android provider gives no size.** `OpenableColumns.SIZE` is null, and the file is larger than `maxBytes`. The result must be `TOO_LARGE` without the whole file being read. Pinned by the `readLimited` "stops reading early" test (Task 2), and Task 3 must route every read through `readLimited`.
3. **Android provider gives no display name.** The name falls back to `uri.lastPathSegment ?: ""` and never crashes (Tasks 3 and 4).
4. **Double tap on the import or export button.** A second `launch()` while a picker is open is ignored, so it never opens two pickers or presents twice on iOS (Tasks 3 and 4).
5. **The staged save file is gone after the app restarts** (the system cleared the cache). The result must be `WRITE_FAILED`, never a crash or an empty file written to the user's folder (Task 4).

---

### Task 1: Compose module, common types and `safeFileName`

**Files:**
- Modify: `core/files/build.gradle.kts`
- Modify: `AGENTS.md`, the `:core:files` row in the *Where things live* table
- Create: `core/files/src/commonMain/kotlin/com/sothengski/myloggiz/core/files/FileTypes.kt`
- Create: `core/files/src/commonMain/kotlin/com/sothengski/myloggiz/core/files/SafeFileName.kt`
- Test: `core/files/src/commonTest/kotlin/com/sothengski/myloggiz/core/files/SafeFileNameTest.kt`

**Interfaces:**
- Produces, in `FileTypes.kt`:
  ```kotlin
  data class FileFilter(val mimeTypes: List<String>, val extensions: List<String>)
  class PickedFile(val name: String, val bytes: ByteArray)
  data class SavedFile(val name: String)
  enum class FileError : Error { TOO_LARGE, READ_FAILED, WRITE_FAILED }   // Error = core.domain.Error
  interface FilePickerLauncher { fun launch() }
  interface FileSaverLauncher { fun launch(suggestedName: String, bytes: ByteArray) }
  ```
  Each type gets a KDoc that says what it is for, without mentioning Markdown.
- Produces: `fun safeFileName(name: String): String` (public).

- [ ] **Step 1: Switch the build.**
  - `plugins { alias(libs.plugins.convention.cmp.library) }`
  - `commonMain`: `api(projects.core.domain)` (it's `api` because `Result` and `Error` are in the public signatures) and `implementation(libs.kotlinx.coroutines.core)`
  - `androidMain`: `implementation(libs.androidx.activity.compose)`

  In `AGENTS.md`, the row becomes:
  `| \`:core:files\` | General-purpose file open/save as Compose launchers (\`rememberFilePicker\`, \`rememberFileSaver\`): Storage Access Framework on Android, \`UIDocumentPickerViewController\` on iOS. Knows nothing about Markdown; callers pass filters and limits | \`cmp.library\` |`

- [ ] **Step 2: Write the failing tests** in `SafeFileNameTest`:
  ```kotlin
  @Test fun `keeps an already safe name`() =
      assertThat(safeFileName("Weekend checklist.md")).isEqualTo("Weekend checklist.md")
  @Test fun `replaces each reserved character with a dash`() =
      assertThat(safeFileName("a/b\\c:d*e?f\"g<h>i|j.md")).isEqualTo("a-b-c-d-e-f-g-h-i-j.md")
  @Test fun `trims the base then replaces control characters`() {
      assertThat(safeFileName("Line one\nLine two\t.md")).isEqualTo("Line one-Line two.md")
      assertThat(safeFileName("a\u0007b.md")).isEqualTo("a-b.md")
  }
  @Test fun `trims spaces around the base name`() =
      assertThat(safeFileName("  Ideas  .md")).isEqualTo("Ideas.md")
  @Test fun `keeps emoji Khmer and CJK intact`() =
      assertThat(safeFileName("🚀 ការងារ 日本.md")).isEqualTo("🚀 ការងារ 日本.md")
  @Test fun `shortens a long Khmer base to 255 bytes and keeps the extension`() =
      assertThat(safeFileName("ក".repeat(300) + ".md")).isEqualTo("ក".repeat(84) + ".md")   // 3-byte chars: (255-3)/3
  @Test fun `never splits a surrogate pair when shortening`() =
      assertThat(safeFileName("😀".repeat(100) + ".md")).isEqualTo("😀".repeat(63) + ".md")  // 4-byte chars: (255-3)/4
  @Test fun `a name without an extension is shortened as a whole`() {
      assertThat(safeFileName("README")).isEqualTo("README")
      assertThat(safeFileName("a".repeat(300))).isEqualTo("a".repeat(255))
  }
  @Test fun `blank base name gives empty`() {
      listOf("", "   ", ".md", "  .md").forEach { assertThat(safeFileName(it)).isEqualTo("") }
  }
  @Test fun `is idempotent`() {
      listOf("a/b.md", "  x  .md", "ក".repeat(300) + ".md", "😀".repeat(100) + ".md")
          .forEach { assertThat(safeFileName(safeFileName(it))).isEqualTo(safeFileName(it)) }
  }
  ```

- [ ] **Step 3: Run the tests and confirm they fail.**
  Run `./gradlew :core:files:testAndroidHostTest`. The build should fail with `Unresolved reference 'safeFileName'`.

- [ ] **Step 4: Implement `safeFileName(name: String): String` in `SafeFileName.kt`.**
  - Split at the **last** `.`. If it's at index 0 or there's no dot, the base is the part before it (empty for index 0) and the extension is the rest from the dot.
  - Trim the base, then replace reserved and control characters (`Char.isISOControl()`) in both base and extension.
  - Return `""` if the base is blank, or if the extension alone is already 255 bytes or more.
  - Drop whole code points from the end of the base until `(base + ext).encodeToByteArray().size <= 255`. Never leave a lone high surrogate.
  - Trim the base again after shortening.

- [ ] **Step 5: Run the tests and confirm they pass.**
  Run `./gradlew :core:files:testAndroidHostTest :core:files:iosSimulatorArm64Test`. Expect `BUILD SUCCESSFUL`, and `core/files/build/test-results/` should contain `SafeFileNameTest`.

- [ ] **Step 6: Run the full build line** from Global Constraints and confirm `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit.**
  ```bash
  git add core/files AGENTS.md
  git commit -m "feat(files): add file types and safe file names"
  ```

---

### Task 2: `readLimited`

**Files:**
- Create: `core/files/src/commonMain/kotlin/com/sothengski/myloggiz/core/files/ReadLimited.kt`
- Test: `core/files/src/commonTest/kotlin/com/sothengski/myloggiz/core/files/ReadLimitedTest.kt`

**Interfaces:**
- Consumes: `FileError`, `Result` (Task 1).
- Produces: `internal fun readLimited(maxBytes: Long, chunkSize: Int = 8 * 1024, readChunk: (buffer: ByteArray) -> Int): Result<ByteArray, FileError>`. `readChunk` fills `buffer` from the start and returns how many bytes it read, or `-1` at the end of the source. It may throw.

- [ ] **Step 1: Write the failing tests.**
  - Use a test helper `source(bytes: ByteArray, onRead: () -> Unit = {})` that returns a `readChunk` serving `bytes` in buffer-sized pieces, then `-1`.
  - Compare successes with `contentEquals`.

  The tests:
  - `exactly maxBytes is read in full`: 10 bytes, `maxBytes = 10` → Success with the same 10 bytes.
  - `one byte over maxBytes is too large`: 11 bytes, `maxBytes = 10` → `Result.Error(FileError.TOO_LARGE)`.
  - `an empty source gives empty bytes`: Success with size 0.
  - `chunk boundaries that straddle the limit`: `chunkSize = 4`. 10 bytes with max 9 → `TOO_LARGE`. 9 bytes with max 9 → Success.
  - `stops reading as soon as the limit is passed`: 1000 bytes, `maxBytes = 10`, `chunkSize = 4` → `TOO_LARGE`, and `onRead` was called **at most 3 times**.
  - `a read error is READ_FAILED`: `readChunk` throws `IllegalStateException("boom")` → `Result.Error(FileError.READ_FAILED)`.
  - `cancellation is rethrown`: `assertFailure { readLimited(10) { throw CancellationException("x") } }.isInstanceOf<CancellationException>()`.

- [ ] **Step 2: Run the tests and confirm they fail.**
  Run `./gradlew :core:files:testAndroidHostTest`. Expect `Unresolved reference 'readLimited'`.

- [ ] **Step 3: Implement `readLimited`.**
  - Accumulate the chunks (a growable byte buffer, or a list of copies joined at the end).
  - Return `TOO_LARGE` as soon as the running total exceeds `maxBytes`.
  - Catch `CancellationException` and rethrow it. Map any other `Exception` to `READ_FAILED`.

- [ ] **Step 4: Run the tests and confirm they pass.**
  Run `./gradlew :core:files:testAndroidHostTest :core:files:iosSimulatorArm64Test`. Expect `BUILD SUCCESSFUL`, and `ReadLimitedTest` should be in `core/files/build/test-results/`.

- [ ] **Step 5: Commit.**
  ```bash
  git add core/files
  git commit -m "feat(files): read sources with a byte limit"
  ```

---

### Task 3: `rememberFilePicker` on Android and iOS

**Files:**
- Create: `core/files/src/commonMain/kotlin/com/sothengski/myloggiz/core/files/FilePicker.kt` (the `expect`)
- Create: `core/files/src/androidMain/kotlin/com/sothengski/myloggiz/core/files/FilePicker.android.kt`
- Create: `core/files/src/iosMain/kotlin/com/sothengski/myloggiz/core/files/FilePicker.ios.kt`

**Interfaces:**
- Consumes: `FileFilter`, `PickedFile`, `FileError`, `FilePickerLauncher` (Task 1) and `readLimited` (Task 2).
- Produces:
  ```kotlin
  @Composable expect fun rememberFilePicker(
      filter: FileFilter,
      maxBytes: Long,
      onResult: (Result<PickedFile?, FileError>) -> Unit,
  ): FilePickerLauncher
  ```

- [ ] **Step 1: Write the `expect` with KDoc.** Cover:
  - one file only;
  - `Success(null)` on cancel;
  - `TOO_LARGE` above `maxBytes`, and `READ_FAILED` when the file can't be read;
  - `onResult` runs on the main thread;
  - a `launch()` while a picker is already open is ignored.

- [ ] **Step 2: Write the Android `actual`.**
  - Use `rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument())` and `LocalContext`.
  - Keep `rememberUpdatedState(onResult)`, a coroutine scope, and an `isOpen` flag held with `rememberSaveable`.
  - `launch()`:
    - if `isOpen`, return;
    - otherwise set it and call `launcher.launch(mimeTypes.ifEmpty { listOf("*/*") }.toTypedArray())`.
  - When the result comes back:
    1. Clear `isOpen`. A `null` URI means cancelled: return `Success(null)`.
    2. Otherwise, on `Dispatchers.IO`, query `OpenableColumns.DISPLAY_NAME` and `SIZE`. The name falls back to `uri.lastPathSegment ?: ""`.
    3. A known size over `maxBytes` → `TOO_LARGE`.
    4. Otherwise read `contentResolver.openInputStream(uri)` with `readLimited(maxBytes) { stream.read(it) }`. A `null` stream → `READ_FAILED`.
    5. A non-cancellation exception (`SecurityException`, `IOException`, …) → `READ_FAILED`.
    6. Deliver on the main thread.

- [ ] **Step 3: Write the iOS `actual`.**
  - The delegate is an `NSObject` subclass implementing `UIDocumentPickerDelegateProtocol` (`didPickDocumentsAtURLs`, `documentPickerWasCancelled`), held in `remember`.
  - Build the content types:
    - `UTType.typeWithFilenameExtension` for each extension, then `UTType.typeWithMIMEType` for each MIME type;
    - drop `null`s and duplicates (by identifier);
    - an empty list falls back to `UTTypeData`.
  - `launch()`, unless already open:
    - create `UIDocumentPickerViewController(forOpeningContentTypes = types, asCopy = true)` with `allowsMultipleSelection = false`;
    - present it from the top-most presented controller of `LocalUIViewController.current`, using `generateSequence(root) { it.presentedViewController }.last()`.
  - When a file is picked, on `Dispatchers.IO`:
    1. Name = `url.lastPathComponent ?: ""`.
    2. If `NSURLFileSizeKey` is over `maxBytes` → `TOO_LARGE`.
    3. Otherwise read an `NSInputStream(uRL)` through `readLimited`. Inside it, the stream's `read` returning `0` maps to `-1` (end), and a negative value throws, which gives `READ_FAILED`.
    4. Always delete the copied file afterwards with `NSFileManager.defaultManager.removeItemAtURL`.
    5. Deliver on the main thread.
  - Mark `@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)` where the interop needs it.

- [ ] **Step 4: Run the full build line** from Global Constraints, then the `xcodebuild` command from `AGENTS.md` (*Definition of done*, item 5). Expect `BUILD SUCCESSFUL` and no xcodebuild errors.

- [ ] **Step 5: Commit.**
  ```bash
  git add core/files
  git commit -m "feat(files): pick one file with a type filter and size cap"
  ```

---

### Task 4: `rememberFileSaver` on Android and iOS

**Files:**
- Create: `core/files/src/commonMain/kotlin/com/sothengski/myloggiz/core/files/FileSaver.kt` (the `expect`)
- Create: `core/files/src/androidMain/kotlin/com/sothengski/myloggiz/core/files/FileSaver.android.kt`
- Create: `core/files/src/iosMain/kotlin/com/sothengski/myloggiz/core/files/FileSaver.ios.kt`

**Interfaces:**
- Consumes: `SavedFile`, `FileError`, `FileSaverLauncher` and `safeFileName` (Task 1).
- Produces:
  ```kotlin
  @Composable expect fun rememberFileSaver(
      mimeType: String,
      onResult: (Result<SavedFile?, FileError>) -> Unit,
  ): FileSaverLauncher
  ```

- [ ] **Step 1: Write the `expect` with KDoc.** Cover:
  - `suggestedName` is cleaned with `safeFileName`, and `WRITE_FAILED` comes back without any picker if the cleaned name is `""`;
  - `SavedFile.name` is the name the system actually saved under;
  - `Success(null)` on cancel;
  - a `launch()` while a picker is open is ignored.

- [ ] **Step 2: Write the Android `actual`.**
  - Use `rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType))` and `rememberUpdatedState(onResult)`.
  - Keep `stagedPath: String?` in `rememberSaveable`. A non-null value means a save is in progress, which doubles as the in-flight guard.
  - `launch(suggestedName, bytes)`:
    1. Return if a save is in progress.
    2. `name = safeFileName(suggestedName)`. If it's empty → `WRITE_FAILED`.
    3. On `Dispatchers.IO`, write `bytes` to `File(context.cacheDir, "file-saver/<random UUID>")`.
    4. Back on the main thread, set `stagedPath` and call `launcher.launch(name)`. A staging failure → `WRITE_FAILED`.
  - When the result comes back, on `Dispatchers.IO`:
    1. A missing staged file → `WRITE_FAILED`.
    2. A `null` URI → `Success(null)`.
    3. Otherwise copy the staged file into `contentResolver.openOutputStream(uri, "wt")`. A `null` stream or any exception → `WRITE_FAILED`.
    4. Query `DISPLAY_NAME`, falling back to `uri.lastPathSegment ?: ""`, and return `Success(SavedFile(it))`.
    5. In every case, delete the staged file and clear `stagedPath`. Deliver on the main thread.

- [ ] **Step 3: Write the iOS `actual`.**
  - `launch(suggestedName, bytes)`:
    1. Ignore it if a save is open. An empty `safeFileName` → `WRITE_FAILED`.
    2. On `Dispatchers.IO`, create `NSTemporaryDirectory()/<NSUUID>/` and write `bytes` there as `<safe name>` via `NSData`. A failure → `WRITE_FAILED`, and the folder is removed.
    3. On the main thread, present `UIDocumentPickerViewController(forExportingURLs = listOf(fileUrl), asCopy = true)` from the top-most presented controller, as in Task 3.
  - Delegate: on picked URLs, return `Success(SavedFile(urls.first().lastPathComponent ?: name))`. On cancel, return `Success(null)`. Either way, remove the temp folder.

- [ ] **Step 4: Run the full build line** from Global Constraints, then the `xcodebuild` command from `AGENTS.md`. Expect `BUILD SUCCESSFUL` and no xcodebuild errors.

- [ ] **Step 5: Run every module's tests:** `./gradlew testAndroidHostTest iosSimulatorArm64Test`. Expect `BUILD SUCCESSFUL`.

- [ ] **Step 6: Commit.**
  ```bash
  git add core/files
  git commit -m "feat(files): save bytes to a place the user picks"
  ```

---

## Not verifiable in this work

The iOS `.md` filter risk (spec, *Risks*) needs a screen that opens the picker, and no screen uses it yet. It's checked on the simulator when the import button is built. If `.md` files show greyed out, add the `net.daringfireball.markdown` imported type to `iosApp`'s Info.plist.
