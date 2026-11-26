package com.sothengski.myloggiz.core.data.note

import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.Note
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class RoomNoteDataSourceTest {

    private val t0 = Instant.fromEpochMilliseconds(1_700_000_000_000)
    private val t1 = t0 + 5.minutes

    private val dao = FakeNoteDao()
    private val clock = FakeClock(t0)
    private val dataSource = RoomNoteDataSource(dao, clock)

    private fun stored(id: Long) = dao.rows.value.single { it.id == id }.toNote()

    @Test
    fun `createNote stamps created and edited with now and starts unpinned`() = runTest {
        val result = dataSource.createNote("Ideas", "- one")

        assertThat(result).isEqualTo(Result.Success(1L))
        val note = stored(1)
        assertThat(note.title).isEqualTo("Ideas")
        assertThat(note.body).isEqualTo("- one")
        assertThat(note.createdAt).isEqualTo(t0)
        assertThat(note.editedAt).isEqualTo(t0)
        assertThat(note.isPinned).isFalse()
    }

    @Test
    fun `createNote never merges notes with the same title`() = runTest {
        val first = dataSource.createNote("Ideas", "old")
        val second = dataSource.createNote("Ideas", "imported")

        assertThat(first).isEqualTo(Result.Success(1L))
        assertThat(second).isEqualTo(Result.Success(2L))
        assertThat(dao.rows.value.map { it.body }).containsExactly("old", "imported")
    }

    @Test
    fun `updateNote keeps createdAt and stamps editedAt`() = runTest {
        dataSource.createNote("Old", "Old body")
        clock.now = t1

        val result = dataSource.updateNote(1, "New", "Body")

        assertThat(result).isEqualTo(Result.Success(Unit))
        val note = stored(1)
        assertThat(note.title).isEqualTo("New")
        assertThat(note.body).isEqualTo("Body")
        assertThat(note.createdAt).isEqualTo(t0)
        assertThat(note.editedAt).isEqualTo(t1)
    }

    @Test
    fun `updateNote at the same instant as creation keeps both times`() = runTest {
        dataSource.createNote("Old", "")

        dataSource.updateNote(1, "New", "")

        assertThat(stored(1).createdAt).isEqualTo(t0)
        assertThat(stored(1).editedAt).isEqualTo(t0)
    }

    @Test
    fun `setPinned leaves editedAt unchanged`() = runTest {
        dataSource.createNote("Index", "")
        clock.now = t1

        val result = dataSource.setPinned(1, true)

        assertThat(result).isEqualTo(Result.Success(Unit))
        assertThat(stored(1).isPinned).isTrue()
        assertThat(stored(1).editedAt).isEqualTo(t0)
    }

    @Test
    fun `updateNote on a deleted note returns NOT_FOUND and creates nothing`() = runTest {
        dataSource.createNote("Gone", "")
        dataSource.deleteNote(1)

        val result = dataSource.updateNote(1, "Late autosave", "text")

        assertThat(result).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        assertThat(dao.rows.value).isEmpty()
    }

    @Test
    fun `missing IDs return NOT_FOUND`() = runTest {
        val results = mapOf(
            "setPinned" to dataSource.setPinned(99, true),
            "deleteNote" to dataSource.deleteNote(99),
        )

        results.forEach { (call, result) ->
            assertThat(result, name = call).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        }
    }

    @Test
    fun `disk full maps to DISK_FULL`() = runTest {
        // Android host tests only see a stub of the framework SQLException
        // (its message is null), so carry SQLite's message on a plain exception.
        listOf("Error code: 13, message: database or disk is full", "SQLITE_FULL").forEach { message ->
            dao.failure = RuntimeException(message)

            assertThat(dataSource.createNote("A", "B"), name = message)
                .isEqualTo(Result.Error(DataError.Local.DISK_FULL))
        }
    }

    @Test
    fun `other failures map to UNKNOWN`() = runTest {
        listOf(SQLiteException("no such table: notes"), IllegalStateException()).forEach { failure ->
            dao.failure = failure

            assertThat(dataSource.updateNote(1, "A", "B"), name = failure.toString())
                .isEqualTo(Result.Error(DataError.Local.UNKNOWN))
        }
    }

    @Test
    fun `cancellation is rethrown instead of mapped`() = runTest {
        dao.failure = CancellationException("left the screen")

        assertFailure { dataSource.updateNote(1, "A", "B") }.isInstanceOf<CancellationException>()
    }

    @Test
    fun `observeNotes emits domain notes in the DAO's order`() = runTest {
        dataSource.createNote("First", "")
        dataSource.createNote("Pinned", "")
        dataSource.setPinned(2, true)

        dataSource.observeNotes().test {
            val notes = (awaitItem() as Result.Success<List<Note>>).data
            assertThat(notes.map { it.id }).containsExactly(2L, 1L)
        }
    }

    @Test
    fun `observeNotes reports a failure as an error instead of throwing`() = runTest {
        dao.observeFailure = RuntimeException("Error code: 13, message: database or disk is full")

        dataSource.observeNotes().test {
            assertThat(awaitItem()).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
            awaitComplete()
        }
    }

    @Test
    fun `observeNote reports a failure as an error instead of throwing`() = runTest {
        dao.observeFailure = IllegalStateException("database closed")

        dataSource.observeNote(1).test {
            assertThat(awaitItem()).isEqualTo(Result.Error(DataError.Local.UNKNOWN))
            awaitComplete()
        }
    }

    @Test
    fun `observeNote emits null after delete`() = runTest {
        dataSource.createNote("Short-lived", "")

        dataSource.observeNote(1).test {
            assertThat((awaitItem() as Result.Success<Note?>).data).isNotNull()
            dataSource.deleteNote(1)
            assertThat(awaitItem()).isEqualTo(Result.Success(null))
        }
    }
}
