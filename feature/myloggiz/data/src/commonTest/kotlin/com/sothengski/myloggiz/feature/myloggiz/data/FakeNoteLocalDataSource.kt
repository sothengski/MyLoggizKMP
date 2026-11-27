package com.sothengski.myloggiz.feature.myloggiz.data

import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.Note
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Records every write. Set [updateGate] to hold `updateNote` until the test
 * completes it, and [updateError] / [deleteError] to make writes fail.
 */
class FakeNoteLocalDataSource : NoteLocalDataSource {

    val calls = mutableListOf<String>()
    var updateGate: CompletableDeferred<Unit>? = null
    var updateError: DataError.Local? = null
    var deleteError: DataError.Local? = null
    var throwOnUpdate: Boolean = false

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> = emptyFlow()
    override fun observeNote(id: Long): Flow<Result<Note?, DataError.Local>> = emptyFlow()

    override suspend fun createNote(title: String, body: String): Result<Long, DataError.Local> = error("unused")

    override suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local> {
        calls += "update $id $title|$body"
        updateGate?.await()
        if (throwOnUpdate) throw IllegalStateException("driver crashed")
        return updateError?.let { Result.Error(it) } ?: Result.Success(Unit)
    }

    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> = error("unused")

    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> {
        calls += "delete $id"
        return deleteError?.let { Result.Error(it) } ?: Result.Success(Unit)
    }
}
