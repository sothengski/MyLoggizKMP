# Note Storage Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A Room database for notes in `:core:database`, a Room-free storage API in `:core:domain`, and its Room-backed implementation in `:core:data`, started by Koin on Android and iOS.

**Architecture:** `:core:database` owns the schema (`NoteEntity`, `NoteDao`, `MyLoggizDatabase`) and the per-platform file location. `:core:domain` owns `Note` and `NoteLocalDataSource`; both features will depend only on these. `:core:data` implements the interface with `RoomNoteDataSource`, which stamps times from an injected `Clock` and turns failures into `DataError.Local`.

**Tech Stack:** Kotlin 2.4.0 Multiplatform, Room 2.8.5 + `sqlite-bundled` 2.6.2 + KSP 2.3.14, Koin 4.2.2, kotlinx-coroutines 1.10.2, `kotlin.test` + AssertK + Turbine.

**Spec:** `docs/superpowers/specs/2026-11-26-note-storage-design.md`

## Global Constraints

- Versions live only in `gradle/libs.versions.toml`: `room = "2.8.5"`, `sqlite = "2.6.2"`, `ksp = "2.3.14"`.
- Targets: Android (minSdk 26) + `iosArm64` + `iosSimulatorArm64` only. KSP configurations: `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64` (no `kspIosX64`, no `kspDesktop`).
- Every DAO function is `suspend` or returns `Flow`. Driver: `BundledSQLiteDriver()`; query context `Dispatchers.IO`.
- Packages: `com.sothengski.myloggiz.core.database`, `com.sothengski.myloggiz.core.domain.note`, `com.sothengski.myloggiz.core.data.note` (+ `…di` for Koin modules).
- Database file name `myloggiz.db`; schema `version = 1`, `exportSchema = true`, schema JSON committed under `core/database/schemas/`.
- Only unit tests in `commonTest`; no Room/SQLite integration tests. Fakes, never mocks.
- Out of scope: sample notes, search matching, import/export, UI.
- Commits: Conventional Commits, no AI or `Co-Authored-By` trailer, never push.
- Definition of done per `AGENTS.md`: `./gradlew :androidApp:assembleDebug`, `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`, the `xcodebuild … ARCHS=arm64 …` command, and `./gradlew testAndroidHostTest iosSimulatorArm64Test` all green.

## Review Focus

- **Autosave lands after the note was deleted** (update for a missing ID): returns `NOT_FOUND`, never re-creates the note. → Task 2, `updateNote on a deleted note returns NOT_FOUND and creates nothing`.
- **The user leaves the screen mid-save** (coroutine cancelled): cancellation propagates; it is not reported as `UNKNOWN`. → Task 2, `cancellation is rethrown, not mapped`.
- **Device storage full while typing:** reported as `DISK_FULL`, distinct from other failures. → Task 2, `disk full maps to DISK_FULL`.
- **Editing must not rewrite when a note was created**, even when the clock returns the same instant twice. → Task 2, `updateNote keeps createdAt and stamps editedAt`.
- **Emoji, Khmer, combining accents and a 100k-character body** survive the entity ↔ model mapping unchanged. → Task 2, `mapping round-trips text exactly`.

---

### Task 1: `:core:database` schema with Room

**Files:**
- Modify: `gradle/libs.versions.toml` (versions `room`, `sqlite`, `ksp`; libraries `androidx-room-runtime`, `androidx-room-compiler`, `androidx-sqlite-bundled`, `androidx-room-gradlePlugin` (`androidx.room:room-gradle-plugin`), `ksp-gradlePlugin` (`com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin`); plugins `ksp` (`com.google.devtools.ksp`), `room` (`androidx.room`), `convention-room`)
- Modify: `build.gradle.kts` (root): `alias(libs.plugins.ksp) apply false`, `alias(libs.plugins.room) apply false`
- Modify: `build-logic/convention/build.gradle.kts`: `compileOnly` the two new plugin artifacts; register `room` → id `com.sothengski.myloggiz.convention.room`, class `RoomConventionPlugin`
- Create: `build-logic/convention/src/main/kotlin/RoomConventionPlugin.kt`
- Modify: `core/database/build.gradle.kts`
- Create (all under `core/database/src/`):
  - `commonMain/kotlin/com/sothengski/myloggiz/core/database/NoteEntity.kt`
  - `commonMain/kotlin/com/sothengski/myloggiz/core/database/NoteDao.kt`
  - `commonMain/kotlin/com/sothengski/myloggiz/core/database/MyLoggizDatabase.kt`
  - `commonMain/kotlin/com/sothengski/myloggiz/core/database/di/DatabaseModule.kt`
  - `androidMain/kotlin/com/sothengski/myloggiz/core/database/di/DatabasePlatformModule.android.kt`
  - `iosMain/kotlin/com/sothengski/myloggiz/core/database/di/DatabasePlatformModule.ios.kt`
- Create (generated, committed): `core/database/schemas/com.sothengski.myloggiz.core.database.MyLoggizDatabase/1.json`

**Interfaces:**
- Produces:
  - `data class NoteEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String, val createdAt: Long, val editedAt: Long, val isPinned: Boolean)`, `@Entity(tableName = "notes", indices = [Index("isPinned", "editedAt")])`. Times are epoch milliseconds, UTC.
  - `interface NoteDao`:
    - `fun observeNotes(): Flow<List<NoteEntity>>`: `SELECT * FROM notes ORDER BY isPinned DESC, editedAt DESC, id DESC`
    - `fun observeNote(id: Long): Flow<NoteEntity?>`
    - `suspend fun insert(note: NoteEntity): Long`
    - `suspend fun updateContent(id: Long, title: String, body: String, editedAt: Long): Int` (`UPDATE` of those three columns only)
    - `suspend fun updatePinned(id: Long, isPinned: Boolean): Int`
    - `suspend fun delete(id: Long): Int`
  - `abstract class MyLoggizDatabase : RoomDatabase` with `abstract fun noteDao(): NoteDao`; `@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)`, `@ConstructedBy(MyLoggizDatabaseConstructor::class)`; `expect object MyLoggizDatabaseConstructor : RoomDatabaseConstructor<MyLoggizDatabase>` with `@Suppress("KotlinNoActualForExpect")`.
  - `val databaseModule: Module`: `includes(databasePlatformModule)`, `single { createMyLoggizDatabase(get()) }`, `single { get<MyLoggizDatabase>().noteDao() }`.
  - `internal expect val databasePlatformModule: Module`, each actual providing `single<RoomDatabase.Builder<MyLoggizDatabase>> { … }`.

- [ ] **Step 1: Add the catalog entries, root `apply false` lines and `RoomConventionPlugin`**

  The plugin applies `com.google.devtools.ksp` and `androidx.room`, calls `RoomExtension.schemaDirectory("$projectDir/schemas")`, adds `commonMainApi` on `androidx-room-runtime` and `androidx-sqlite-bundled`, and `androidx-room-compiler` on the three KSP configurations from Global Constraints. It does not apply `kmp.library` itself; modules apply both.

- [ ] **Step 2: Apply the plugins in `core/database/build.gradle.kts`**

  `convention.kmp.library` + `convention.room`; `commonMain`: `projects.core.domain`, `libs.kotlinx.coroutines.core`, `libs.koin.core`; `androidMain`: `libs.koin.android`.

- [ ] **Step 3: Write `NoteEntity`, `NoteDao`, `MyLoggizDatabase`**

  In `MyLoggizDatabase.kt` also add `fun createMyLoggizDatabase(builder: RoomDatabase.Builder<MyLoggizDatabase>): MyLoggizDatabase` (`setDriver(BundledSQLiteDriver())`, `setQueryCoroutineContext(Dispatchers.IO)`, `build()`). KDoc on the entity states the epoch-millis/UTC and `""` = untitled rules; KDoc on `observeNotes` states the order.

- [ ] **Step 4: Write the Koin modules**

  Android actual: `Room.databaseBuilder<MyLoggizDatabase>(context = androidContext().applicationContext, name = androidContext().getDatabasePath("myloggiz.db").absolutePath)`. iOS actual: `Room.databaseBuilder<MyLoggizDatabase>(name = "<NSDocumentDirectory path>/myloggiz.db")`, resolving the directory with `NSFileManager.defaultManager.URLForDirectory(NSDocumentDirectory, NSUserDomainMask, null, create = false, error = null)` (`@OptIn(ExperimentalForeignApi::class)`), `requireNotNull(...).path`.

- [ ] **Step 5: Compile both platforms (Room checks every query at compile time)**

  Run: `./gradlew :core:database:compileAndroidMain :core:database:compileKotlinIosSimulatorArm64 :core:database:compileKotlinIosArm64`
  Expected: `BUILD SUCCESSFUL`, and `core/database/schemas/com.sothengski.myloggiz.core.database.MyLoggizDatabase/1.json` exists with table `notes`, six columns and index `index_notes_isPinned_editedAt`.

- [ ] **Step 6: Commit**

```bash
git add gradle/libs.versions.toml build.gradle.kts build-logic core/database
git commit -m "feat(database): add the Room notes schema"
```

---

### Task 2: Storage API and `RoomNoteDataSource`

**Files:**
- Modify: `core/domain/build.gradle.kts` (`commonMain`: `libs.kotlinx.coroutines.core`)
- Create: `core/domain/src/commonMain/kotlin/com/sothengski/myloggiz/core/domain/note/Note.kt`
- Create: `core/domain/src/commonMain/kotlin/com/sothengski/myloggiz/core/domain/note/NoteLocalDataSource.kt`
- Modify: `core/data/build.gradle.kts` (`commonMain`: `projects.core.database`, `libs.kotlinx.coroutines.core`, `libs.koin.core`)
- Create: `core/data/src/commonMain/kotlin/com/sothengski/myloggiz/core/data/note/NoteMappers.kt`
- Create: `core/data/src/commonMain/kotlin/com/sothengski/myloggiz/core/data/note/RoomNoteDataSource.kt`
- Create: `core/data/src/commonMain/kotlin/com/sothengski/myloggiz/core/data/di/CoreDataModule.kt`
- Test: `core/data/src/commonTest/kotlin/com/sothengski/myloggiz/core/data/note/FakeNoteDao.kt`
- Test: `core/data/src/commonTest/kotlin/com/sothengski/myloggiz/core/data/note/FakeClock.kt`
- Test: `core/data/src/commonTest/kotlin/com/sothengski/myloggiz/core/data/note/RoomNoteDataSourceTest.kt`
- Test: `core/data/src/commonTest/kotlin/com/sothengski/myloggiz/core/data/note/NoteMappersTest.kt`

**Interfaces:**
- Consumes: `NoteEntity`, `NoteDao` (Task 1).
- Produces:
  - `data class Note(val id: Long, val title: String, val body: String, val createdAt: Instant, val editedAt: Instant, val isPinned: Boolean)` (`kotlin.time.Instant`).
  - `interface NoteLocalDataSource`:
    - `fun observeNotes(): Flow<List<Note>>`
    - `fun observeNote(id: Long): Flow<Note?>`
    - `suspend fun createNote(title: String, body: String): Result<Long, DataError.Local>`
    - `suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local>`
    - `suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local>`
    - `suspend fun deleteNote(id: Long): EmptyResult<DataError.Local>`
  - `internal fun NoteEntity.toNote(): Note`, `internal fun Note.toNoteEntity(): NoteEntity`.
  - `class RoomNoteDataSource(private val dao: NoteDao, private val clock: Clock) : NoteLocalDataSource`.
  - `val coreDataModule: Module`: `single<Clock> { Clock.System }`, `singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }`.

**Test doubles:**
- `FakeNoteDao : NoteDao`: a `MutableStateFlow<List<NoteEntity>>`; `insert` assigns IDs from 1 upward; `updateContent` / `updatePinned` / `delete` change only their columns and return the number of rows changed; `observeNotes` sorts with the same order as the SQL. `var failure: Throwable? = null`: when set, every `suspend` function throws it.
- `FakeClock(var now: Instant) : Clock`.

- [ ] **Step 1: Write `Note` and `NoteLocalDataSource`** (KDoc: `observeNote` emits `null` once the note is deleted; `setPinned` does not change `editedAt`; `createNote` is used for new and imported notes).

- [ ] **Step 2: Write the failing tests**

  Fixtures: `t0 = Instant.fromEpochMilliseconds(1_700_000_000_000)`, `t1 = t0 + 5.minutes`.

  `RoomNoteDataSourceTest`:
  - `createNote stamps created and edited with now and starts unpinned`: clock at `t0`; `createNote("Ideas", "- one")` → `Result.Success(1L)`; the stored note has `createdAt == editedAt == t0`, `isPinned == false`.
  - `createNote never merges notes with the same title`: two `createNote("Ideas", …)` → IDs `1L` and `2L`, two notes stored.
  - `updateNote keeps createdAt and stamps editedAt`: create at `t0`, clock to `t1`, `updateNote(1, "New", "Body")` → `Success(Unit)`; note has `createdAt == t0`, `editedAt == t1`, new title and body. Repeat with the clock left at `t0`: `createdAt` and `editedAt` both stay `t0`.
  - `setPinned leaves editedAt unchanged`: create at `t0`, clock to `t1`, `setPinned(1, true)` → note pinned, `editedAt == t0`.
  - `updateNote on a deleted note returns NOT_FOUND and creates nothing`: create, delete, `updateNote(1, …)` → `Result.Error(NOT_FOUND)`, store empty.
  - `missing IDs return NOT_FOUND`: table over `setPinned(99, true)`, `deleteNote(99)`, each `Result.Error(DataError.Local.NOT_FOUND)`.
  - `disk full maps to DISK_FULL`: table over `SQLiteException("Error code: 13, message: database or disk is full")` and `SQLiteException("SQLITE_FULL")`, each thrown by `createNote` → `Result.Error(DISK_FULL)`.
  - `other failures map to UNKNOWN`: `SQLiteException("no such table: notes")` and `IllegalStateException()` → `Result.Error(UNKNOWN)`.
  - `cancellation is rethrown, not mapped`: `failure = CancellationException()`; `assertFailure { updateNote(…) }.isInstanceOf<CancellationException>()`.
  - `observeNotes emits domain notes in the DAO's order` (Turbine): two notes, the second pinned → emitted IDs `[2, 1]`.
  - `observeNote emits null after delete` (Turbine): create, observe `1` → note, `deleteNote(1)` → `null`.

  `NoteMappersTest`:
  - `mapping round-trips text exactly`: table over titles/bodies `"👨‍👩‍👧‍👦 plan"`, `"កំណត់ចំណាំ"`, `"école"`, `"École"`, `""`, `"a".repeat(100_000)`; `entity.toNote().toNoteEntity() == entity`.
  - `mapping converts millis to Instant and back`: table over `0L`, `-1L`, `1_700_000_000_123L`; `toNote().createdAt.toEpochMilliseconds()` equals the input.

- [ ] **Step 3: Run the tests and see them fail**

  Run: `./gradlew :core:data:testAndroidHostTest`
  Expected: compile FAIL, `Unresolved reference 'RoomNoteDataSource'` / `'toNote'`.

- [ ] **Step 4: Write the mappers, `RoomNoteDataSource` and `coreDataModule`**

  Every `suspend` call goes through one private helper with this error policy:

```kotlin
private inline fun <T> local(block: () -> T): Result<T, DataError.Local> = try {
    Result.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: SQLiteException) {
    val message = e.message.orEmpty()
    val full = message.contains("SQLITE_FULL") || message.contains("database or disk is full", ignoreCase = true)
    Result.Error(if (full) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN)
} catch (e: Exception) {
    Result.Error(DataError.Local.UNKNOWN)
}
```

  A row count of `0` from `updateContent` / `updatePinned` / `delete` becomes `Result.Error(NOT_FOUND)`.

- [ ] **Step 5: Run the tests on both platforms**

  Run: `./gradlew :core:data:testAndroidHostTest :core:data:iosSimulatorArm64Test`
  Expected: `BUILD SUCCESSFUL`; `core/data/build/test-results/` lists `RoomNoteDataSourceTest` and `NoteMappersTest` with 0 failures.

- [ ] **Step 6: Commit**

```bash
git add core/domain core/data
git commit -m "feat(data): add the note storage API backed by Room"
```

---

### Task 3: Start storage with the app, update the guide

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/sothengski/myloggiz/composeapp/di/InitKoin.kt` (`modules(databaseModule, coreDataModule)`)
- Modify: `AGENTS.md`: under *Tech stack* record "Search: plain queries over the `notes` table; matching, ranking and snippets in Kotlin, no FTS"; replace "Room and KSP get their own convention plugin when `:core:database` gets its first entity" with the `convention.room` plugin; mark `:core:database` as wired; delete the *Full-text search implementation* open decision.

**Interfaces:**
- Consumes: `databaseModule` (Task 1), `coreDataModule` (Task 2).

- [ ] **Step 1: Register the modules in `initKoin`.**

- [ ] **Step 2: Update `AGENTS.md`** as listed above (edit `AGENTS.md`; `CLAUDE.md` is a symlink).

- [ ] **Step 3: Run the full definition of done**

  Run, in order:
  - `./gradlew :androidApp:assembleDebug`
  - `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`
  - `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build -quiet`
  - `./gradlew testAndroidHostTest iosSimulatorArm64Test`

  Expected: each exits 0 (`BUILD SUCCESSFUL` / no xcodebuild errors).

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/sothengski/myloggiz/composeapp/di/InitKoin.kt AGENTS.md
git commit -m "feat(app): start note storage with Koin"
```
