package com.sothengski.myloggiz.feature.search.presentation

import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.Note
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformWhile
import kotlin.time.Instant

/**
 * Notes held in memory for search, which only observes them. [notes] is
 * `null` until loaded; setting [observeError] emits it and ends the flow, as
 * the real data source does.
 */
class FakeNoteLocalDataSource(initial: List<Note>? = emptyList()) : NoteLocalDataSource {

    val notes = MutableStateFlow(initial)
    val observeError = MutableStateFlow<DataError.Local?>(null)

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> =
        kotlinx.coroutines.flow.combine(notes, observeError) { list, error ->
            when {
                error != null -> Result.Error(error)
                list != null -> Result.Success(list)
                else -> null
            }
        }
            .filterNotNull()
            .transformWhile { result ->
                emit(result)
                result is Result.Success
            }

    override fun observeNote(id: Long): Flow<Result<Note?, DataError.Local>> =
        observeNotes().map { result ->
            when (result) {
                is Result.Success -> Result.Success(result.data.firstOrNull { it.id == id })
                is Result.Error -> result
            }
        }

    override suspend fun createNote(title: String, body: String): Result<Long, DataError.Local> = error("search only reads")
    override suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local> = error("search only reads")
    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> = error("search only reads")
    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> = error("search only reads")
}

val T0: Instant = Instant.parse("2026-11-26T15:00:00Z")

fun note(
    id: Long,
    title: String = "Note $id",
    body: String = "",
    editedAt: Instant = T0,
    isPinned: Boolean = false,
) = Note(id = id, title = title, body = body, createdAt = editedAt, editedAt = editedAt, isPinned = isPinned)
