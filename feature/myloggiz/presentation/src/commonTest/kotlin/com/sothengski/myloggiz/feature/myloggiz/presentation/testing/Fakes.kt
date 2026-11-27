package com.sothengski.myloggiz.feature.myloggiz.presentation.testing

import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.Note
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import com.sothengski.myloggiz.core.domain.settings.ThemeSettings
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteSaveResult
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteWriter
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.TimeTicker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant

/** Notes held in memory. [notes] drives both observe flows; set the error fields to make calls fail. */
class FakeNoteLocalDataSource(initial: List<Note> = emptyList()) : NoteLocalDataSource {

    val notes = MutableStateFlow(initial)

    /** When set, observe flows emit this error instead of notes. */
    val observeError = MutableStateFlow<DataError.Local?>(null)
    var createError: DataError.Local? = null
    var pinError: DataError.Local? = null
    val created = mutableListOf<Pair<String, String>>()
    val pinCalls = mutableListOf<Pair<Long, Boolean>>()
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> =
        kotlinx.coroutines.flow.combine(notes, observeError) { list, error ->
            if (error != null) Result.Error(error) else Result.Success(list)
        }

    override fun observeNote(id: Long): Flow<Result<Note?, DataError.Local>> =
        kotlinx.coroutines.flow.combine(notes, observeError) { list, error ->
            if (error != null) Result.Error(error) else Result.Success(list.firstOrNull { it.id == id })
        }

    override suspend fun createNote(title: String, body: String): Result<Long, DataError.Local> {
        createError?.let { return Result.Error(it) }
        created += title to body
        val id = nextId++
        notes.value = notes.value + note(id, title, body)
        return Result.Success(id)
    }

    override suspend fun updateNote(id: Long, title: String, body: String): EmptyResult<DataError.Local> = error("use NoteWriter")

    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> {
        pinCalls += id to isPinned
        pinError?.let { return Result.Error(it) }
        notes.value = notes.value.map { if (it.id == id) it.copy(isPinned = isPinned) else it }
        return Result.Success(Unit)
    }

    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> = error("use NoteWriter")
}

/** Records saves; emit outcomes with [results]. [deleteResult] is what delete returns. */
class FakeNoteWriter : NoteWriter {
    val saves = mutableListOf<Triple<Long, String, String>>()
    val deletes = mutableListOf<Long>()
    var deleteResult: EmptyResult<DataError.Local> = Result.Success(Unit)
    val results = MutableSharedFlow<NoteSaveResult>(extraBufferCapacity = 16)

    override fun save(noteId: Long, title: String, body: String) {
        saves += Triple(noteId, title, body)
    }

    override val saveResults: Flow<NoteSaveResult> = results

    override suspend fun delete(noteId: Long): EmptyResult<DataError.Local> {
        deletes += noteId
        return deleteResult
    }
}

/** The theme choice held in memory; [saved] records every choice made. */
class FakeThemeSettings(initial: ThemePreference = ThemePreference.SYSTEM) : ThemeSettings {
    private val flow = MutableStateFlow(initial)
    val saved = mutableListOf<ThemePreference>()
    override val preference: StateFlow<ThemePreference> = flow

    override fun setPreference(preference: ThemePreference) {
        saved += preference
        flow.value = preference
    }
}

class FakeClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}

/** Ticks only when the test calls [tick]. */
class FakeTicker : TimeTicker {
    private val flow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override fun ticks(): Flow<Unit> = flow
    fun tick() {
        flow.tryEmit(Unit)
    }
}

val T0: Instant = Instant.parse("2026-11-26T15:00:00Z")

fun note(
    id: Long,
    title: String = "Note $id",
    body: String = "",
    editedAt: Instant = T0,
    isPinned: Boolean = false,
) = Note(id = id, title = title, body = body, createdAt = editedAt, editedAt = editedAt, isPinned = isPinned)

