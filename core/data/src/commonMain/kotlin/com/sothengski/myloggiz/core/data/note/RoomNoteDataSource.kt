package com.sothengski.myloggiz.core.data.note

import com.sothengski.myloggiz.core.database.NoteDao
import com.sothengski.myloggiz.core.database.NoteEntity
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.Note
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

/**
 * [NoteLocalDataSource] on the Room database. Times come from [clock].
 * A write that matches no row returns [DataError.Local.NOT_FOUND].
 */
class RoomNoteDataSource(
    private val dao: NoteDao,
    private val clock: Clock,
) : NoteLocalDataSource {

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> =
        dao.observeNotes().asResults { notes -> notes.map { it.toNote() } }

    override fun observeNote(id: Long): Flow<Result<Note?, DataError.Local>> =
        dao.observeNote(id).asResults { it?.toNote() }

    /** Wraps each emission in [Result.Success]; a failure becomes one [Result.Error] and ends the flow. */
    private fun <T, R> Flow<T>.asResults(transform: (T) -> R): Flow<Result<R, DataError.Local>> =
        map<T, Result<R, DataError.Local>> { Result.Success(transform(it)) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(Result.Error(e.toLocalError()))
            }

    override suspend fun createNote(title: String, body: String): Result<Long, DataError.Local> = local {
        val now = clock.now().toEpochMilliseconds()
        dao.insert(
            NoteEntity(title = title, body = body, createdAt = now, editedAt = now, isPinned = false),
        )
    }

    override suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local> =
        changeOne { dao.updateContent(id, title, body, editedAt = clock.now().toEpochMilliseconds()) }

    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> =
        changeOne { dao.updatePinned(id, isPinned) }

    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> =
        changeOne { dao.delete(id) }

    /** Runs a write that returns its row count; no rows changed means the note doesn't exist. */
    private inline fun changeOne(write: () -> Int): EmptyResult<DataError.Local> =
        when (val result = local(write)) {
            is Result.Error -> result
            is Result.Success -> if (result.data == 0) Result.Error(DataError.Local.NOT_FOUND) else Result.Success(Unit)
        }

    /**
     * Turns failures into [DataError.Local]; cancellation still propagates.
     * A full disk is recognised by SQLite's message, whatever exception type
     * carries it (the driver reports "Error code: 13, message: database or disk is full").
     */
    private inline fun <T> local(block: () -> T): Result<T, DataError.Local> = try {
        Result.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(e.toLocalError())
    }

    private fun Throwable.toLocalError(): DataError.Local {
        val text = message.orEmpty()
        val isDiskFull = text.contains("SQLITE_FULL") || text.contains("database or disk is full", ignoreCase = true)
        return if (isDiskFull) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN
    }
}
