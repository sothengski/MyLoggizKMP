package com.sothengski.myloggiz.core.database

import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteConnection
import kotlin.time.Clock

/**
 * The example notes a new user starts with (spec: "Sample notes on first
 * launch"), copied from the Pocket prototype's first-launch data: the pinned
 * welcome note, then the weekend checklist and the snippets note, each one
 * second older than the one before so the list shows them in this order.
 * [nowMillis] is epoch milliseconds; IDs are left to the database.
 */
fun sampleNoteEntities(nowMillis: Long): List<NoteEntity> = listOf(
    sample(WELCOME_TITLE, WELCOME_BODY, nowMillis, isPinned = true),
    sample(WEEKEND_TITLE, WEEKEND_BODY, nowMillis - 1_000, isPinned = false),
    sample(SNIPPETS_TITLE, SNIPPETS_BODY, nowMillis - 2_000, isPinned = false),
)

/**
 * Inserts [sampleNoteEntities] when the database file is first created. It
 * never runs again, so sample notes the user deletes stay deleted.
 */
internal class SampleNotesCallback(private val clock: Clock) : RoomDatabase.Callback() {
    override fun onCreate(connection: SQLiteConnection) {
        val sql = "INSERT INTO notes (title, body, createdAt, editedAt, isPinned) VALUES (?, ?, ?, ?, ?)"
        sampleNoteEntities(clock.now().toEpochMilliseconds()).forEach { note ->
            connection.prepare(sql).use { statement ->
                statement.bindText(1, note.title)
                statement.bindText(2, note.body)
                statement.bindLong(3, note.createdAt)
                statement.bindLong(4, note.editedAt)
                statement.bindBoolean(5, note.isPinned)
                statement.step()
            }
        }
    }
}

private fun sample(title: String, body: String, at: Long, isPinned: Boolean) =
    NoteEntity(title = title, body = body, createdAt = at, editedAt = at, isPinned = isPinned)

private const val WELCOME_TITLE = "Welcome to MyLoggiz"
private const val WELCOME_BODY = """MyLoggiz keeps your notes as plain **Markdown**. Type the symbols as you write, then switch to *Preview* to read the note formatted.

## The basics
- Start a line with `#` to make a heading
- Wrap words in `**` for **bold** or `*` for *italic*
- Start a line with `- ` for a list, or `- [ ] ` for a checklist

## Your notes stay here
Every note lives on this device, with no account and no sync. Export any note as a `.md` file and open it in another editor. More about the format at [commonmark.org](https://commonmark.org)."""

private const val WEEKEND_TITLE = "Weekend checklist"
private const val WEEKEND_BODY = """Tick items in **Preview**. The text changes too, so the note still makes sense in any editor.

## Saturday
- [x] Farmers market before 10
- [ ] Return library books
- [ ] Call grandma

## Sunday
- [ ] Bike tune-up at *Spoke & Chain*
- [ ] Prep lunches for the week
- [x] Water the plants

> Leave Sunday evening empty."""

private const val SNIPPETS_TITLE = "Snippets & quotes"
private const val SNIPPETS_BODY = """## Undo the last commit
Keeps your changes and removes only the commit:

```bash
git reset --soft HEAD~1
```

## Worth keeping
> The faintest ink is better than the best memory.
> *Chinese proverb*

Reading list:
1. *A Pattern Language* by Christopher Alexander
2. *The Elements of Typographic Style*
3. [The Markdown guide](https://www.markdownguide.org)"""
