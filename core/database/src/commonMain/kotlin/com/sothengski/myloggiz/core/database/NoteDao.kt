package com.sothengski.myloggiz.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Reads and writes [NoteEntity] rows. Writes return the number of rows changed. */
@Dao
interface NoteDao {

    /** Every note: pinned first, then most recently edited; `id` breaks ties. */
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, editedAt DESC, id DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    /** The note with [id], or `null` when there is none (or it was deleted). */
    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeNote(id: Long): Flow<NoteEntity?>

    /** Inserts [note] and returns its new ID. */
    @Insert
    suspend fun insert(note: NoteEntity): Long

    /** Changes only the title, text and edited time; `createdAt` and the pin stay. */
    @Query("UPDATE notes SET title = :title, body = :body, editedAt = :editedAt WHERE id = :id")
    suspend fun updateContent(id: Long, title: String, body: String, editedAt: Long): Int

    @Query("UPDATE notes SET isPinned = :isPinned WHERE id = :id")
    suspend fun updatePinned(id: Long, isPinned: Boolean): Int

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun delete(id: Long): Int
}
