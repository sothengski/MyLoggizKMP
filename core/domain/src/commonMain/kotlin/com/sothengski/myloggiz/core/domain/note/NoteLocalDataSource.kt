package com.sothengski.myloggiz.core.domain.note

import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import com.sothengski.myloggiz.core.domain.Result
import kotlinx.coroutines.flow.Flow

/** The notes stored on this device. */
interface NoteLocalDataSource {

    /**
     * Every note: pinned first, then most recently edited. Re-emits on every
     * change. A failure (such as a full disk when the database is first opened)
     * is emitted as [Result.Error] and ends the flow; it is never thrown.
     */
    fun observeNotes(): Flow<Result<List<Note>, DataError.Local>>

    /**
     * The note with [id]; emits `Result.Success(null)` once it is deleted.
     * Failures are emitted as [Result.Error] and end the flow, as for [observeNotes].
     */
    fun observeNote(id: Long): Flow<Result<Note?, DataError.Local>>

    /**
     * Creates an unpinned note, created and edited now, and returns its ID.
     * Used for new notes and for imports; never merges with a same-titled note.
     */
    suspend fun createNote(title: String, body: String): Result<Long, DataError.Local>

    /** Saves [title] and [body] and marks the note edited now. */
    suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local>

    /** Pins or unpins the note. Doesn't change when it was last edited. */
    suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local>

    suspend fun deleteNote(id: Long): EmptyResult<DataError.Local>
}
