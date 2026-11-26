# Note storage: design

Date: 2026-11-26 · Status: approved 2026-11-26, implemented

## Intent

MyLoggiz is local-first: every note lives only on the device. Before the notes
list, note screen or search can be built, notes need a durable home. This work
builds that home as reusable infrastructure: the Room database and its schema in
`:core:database`, a storage interface both features can use, and its Room-backed
implementation, wired into Koin. No screens use it yet.

## Goals

- One `notes` table holding everything the spec needs: title, Markdown text,
  created and edited times, pinned flag, and a unique ID per note (so duplicate
  titles on import never overwrite anything).
- A storage API the notes and search features use without knowing Room exists.
- Notes ordered the way the list shows them: pinned first, then most recently
  edited first (pinned notes are ordered by last edited too, as in the prototype).
- Expected failures come back as `DataError.Local`, never as thrown exceptions.
- Builds on Android and iOS (`iosArm64`, `iosSimulatorArm64`); unit tests green on both.

## Non-goals (this work)

- **Sample notes on first launch.** Later, with the notes list (agreed).
- **Search matching, ranking and snippets.** Later, with the search feature.
- **Import/export.** Later; it creates notes through the same API.
- Any UI, ViewModel or navigation.

## Anti-goals

- Anything from the spec's *Out of scope* list: no sync fields, tags, folders,
  attachments, version history, soft delete or "trash".
- Room types leaking past the data layer: features never import `androidx.room`.
- A full-text index (FTS) table (decided against, see Approaches).

## Constraints

- Room KMP rules: every DAO function is `suspend` or returns `Flow`; bundled
  SQLite driver; no `SupportSQLite*` APIs.
- Versions only in `gradle/libs.versions.toml`. New entries: Room `2.8.5`
  (latest stable; Room 3.0 is alpha), `androidx.sqlite:sqlite-bundled` `2.6.2`
  (the SQLite version Room 2.8.5 depends on), KSP `2.3.14` (latest; 2.3.10+
  carries the Kotlin 2.4.0 fixes).
- Only local unit tests in `commonTest`. Real-database (integration) tests are
  out of scope, so the DAO's SQL is checked by Room's compile-time verification,
  not by tests.
- Time comes from an injected `kotlin.time.Clock`, faked in tests.

## Approaches

**Search (decided by the user: A).**
- **A. Plain queries over the `notes` table.** Matches any part of a word,
  works for scripts without spaces (Khmer, Thai); every search reads all notes,
  fine at personal-notes scale. **Chosen.**
- B. SQLite FTS4 table. Fast at scale and built-in snippets, but matches only
  whole words or word starts, can't split Khmer/Thai, and needs a second table
  kept in sync. Rejected.

**Where the pieces live.** One sensible way given `AGENTS.md`: entity, DAO and
database in `:core:database`; `Note` + `NoteLocalDataSource` in `:core:domain`
(two features read notes); `RoomNoteDataSource` in `:core:data`. Rejected:
putting the data source in `:core:database` (mixes Room with app logic), or a
feature-owned database (both features need notes).

## Design

### Build

- New `convention.room` plugin (`RoomConventionPlugin` in `build-logic`):
  applies `com.google.devtools.ksp` and `androidx.room`, sets
  `schemaDirectory("$projectDir/schemas")`, adds `commonMainApi` for
  `room-runtime` and `sqlite-bundled`, and `room-compiler` on `kspAndroid`,
  `kspIosArm64`, `kspIosSimulatorArm64` only (no x64 or desktop targets exist).
- Catalog: versions `room`, `sqlite`, `ksp`; libraries `androidx-room-runtime`,
  `androidx-room-compiler`, `androidx-sqlite-bundled`, plus the plugin
  artifacts `androidx-room-gradle-plugin` and `ksp-gradlePlugin` (compileOnly
  in `build-logic`); plugins `ksp`, `room`, `convention-room`. Root
  `build.gradle.kts` declares `ksp` and `room` with `apply false` if needed.
- `:core:database` applies `convention.kmp.library` + `convention.room`.
- `:core:data` adds `projects.core.database`, coroutines and Koin.
- The exported schema (`core/database/schemas/…/1.json`) is committed.

### `:core:database` (`com.sothengski.myloggiz.core.database`)

```kotlin
@Entity(tableName = "notes", indices = [Index("isPinned", "editedAt")])
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,          // "" = untitled
    val body: String,           // raw Markdown
    val createdAt: Long,        // epoch milliseconds, UTC
    val editedAt: Long,         // epoch milliseconds, UTC
    val isPinned: Boolean,
)
```

`NoteDao`:
- `observeNotes(): Flow<List<NoteEntity>>`: `ORDER BY isPinned DESC, editedAt DESC, id DESC`
  (the `id` tie-break keeps order stable when two notes share a millisecond).
- `observeNote(id): Flow<NoteEntity?>`
- `insert(note): Long` (returns the new ID)
- `updateContent(id, title, body, editedAt): Int` (rows changed)
- `updatePinned(id, isPinned): Int`
- `delete(id): Int`

`MyLoggizDatabase` (`version = 1`, `exportSchema = true`) with
`@ConstructedBy` + the `expect object` constructor Room generates. A common
`createMyLoggizDatabase(builder)` sets `BundledSQLiteDriver()` and
`Dispatchers.IO`. Platform builders, file name `myloggiz.db`:
- Android: `context.getDatabasePath("myloggiz.db")`.
- iOS: the app's `NSDocumentDirectory` (same lookup as the data-layer skill).

Koin `databaseModule` provides the database (`single`) and `NoteDao`; a
platform part supplies the builder (Android reads `androidContext()`).

### `:core:domain` (`com.sothengski.myloggiz.core.domain.note`)

```kotlin
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val createdAt: Instant,   // kotlin.time.Instant
    val editedAt: Instant,
    val isPinned: Boolean,
)

interface NoteLocalDataSource {
    fun observeNotes(): Flow<Result<List<Note>, DataError.Local>>  // list order as above
    fun observeNote(id: Long): Flow<Result<Note?, DataError.Local>> // Success(null) once deleted
    suspend fun createNote(title: String, body: String): Result<Long, DataError.Local>
    suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local>
    suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local>
    suspend fun deleteNote(id: Long): EmptyResult<DataError.Local>
}
```

`:core:domain` gains a `kotlinx-coroutines-core` dependency for `Flow`.

*Changed at final review:* the observe flows emit `Result` so a failure (for
example a full disk when the database first opens) arrives as one
`Result.Error` that ends the flow, matching the goal that failures are never
thrown. The first draft returned plain `Flow<List<Note>>` / `Flow<Note?>`.

### `:core:data` (`com.sothengski.myloggiz.core.data.note`)

`RoomNoteDataSource(dao, clock) : NoteLocalDataSource`:
- `createNote` sets `createdAt = editedAt = clock.now()`, `isPinned = false`.
  New notes and imports both use it (import passes the file name and contents).
- `updateNote` sets `editedAt = clock.now()`; `setPinned` leaves `editedAt`
  alone (matches the prototype).
- 0 rows changed on update, pin or delete → `DataError.Local.NOT_FOUND`.
- Errors: `CancellationException` is rethrown; an `androidx.sqlite.SQLiteException`
  whose message reports a full disk (`SQLITE_FULL` / "database or disk is full")
  → `DISK_FULL`; any other exception → `UNKNOWN`.
- Mappers `NoteEntity.toNote()` / `Note.toNoteEntity()` convert millis ↔ `Instant`.

Koin `coreDataModule`: `single<Clock> { Clock.System }`,
`singleOf(::RoomNoteDataSource) bind NoteLocalDataSource::class`.
`initKoin` registers `databaseModule`, its platform part and `coreDataModule`.

### Tests (`:core:data` `commonTest`, fake DAO + fake clock)

Timestamps on create/update and not on pin; NOT_FOUND on missing IDs; error
mapping (disk full, other, cancellation rethrown); mapper round trip including
emoji, Khmer and very long text; list order passed through unchanged.

## Left to the builder

Exact Koin module names and file split, KDoc wording, and test names, following
the project skills.

## Builder's calls (made during write-up, check these)

- IDs are auto-numbered `Long`s, not UUIDs: the app never syncs, so IDs only
  need to be unique on one device, and a `Long` is simpler in routes.
- Times are stored as epoch milliseconds (UTC); display formatting is later work.
- The iOS file goes in Documents, per the data-layer skill. Application Support
  would hide it from the Files app if file sharing is ever turned on; say if you
  prefer that.
- An index on `(isPinned, editedAt)` backs the list order.
