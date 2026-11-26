package com.sothengski.myloggiz.core.data.note

import com.sothengski.myloggiz.core.database.NoteDao
import com.sothengski.myloggiz.core.database.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [NoteDao] that mirrors the SQL: same list order, writes touch only
 * their own columns and return the number of rows changed. Set [failure] to
 * make every write throw it, and [observeFailure] to make the observe flows throw it.
 */
class FakeNoteDao : NoteDao {

    val rows = MutableStateFlow<List<NoteEntity>>(emptyList())
    var failure: Throwable? = null
    var observeFailure: Throwable? = null
    private var nextId = 1L

    override fun observeNotes(): Flow<List<NoteEntity>> = rows.map { notes ->
        observeFailure?.let { throw it }
        notes.sortedWith(
            compareByDescending<NoteEntity> { it.isPinned }
                .thenByDescending { it.editedAt }
                .thenByDescending { it.id },
        )
    }

    override fun observeNote(id: Long): Flow<NoteEntity?> = rows.map { notes ->
        observeFailure?.let { throw it }
        notes.find { it.id == id }
    }

    override suspend fun insert(note: NoteEntity): Long {
        failure?.let { throw it }
        val id = nextId++
        rows.value += note.copy(id = id)
        return id
    }

    override suspend fun updateContent(id: Long, title: String, body: String, editedAt: Long): Int =
        change(id) { it.copy(title = title, body = body, editedAt = editedAt) }

    override suspend fun updatePinned(id: Long, isPinned: Boolean): Int =
        change(id) { it.copy(isPinned = isPinned) }

    override suspend fun delete(id: Long): Int {
        failure?.let { throw it }
        val before = rows.value.size
        rows.value = rows.value.filterNot { it.id == id }
        return before - rows.value.size
    }

    private fun change(id: Long, update: (NoteEntity) -> NoteEntity): Int {
        failure?.let { throw it }
        if (rows.value.none { it.id == id }) return 0
        rows.value = rows.value.map { if (it.id == id) update(it) else it }
        return 1
    }
}
