package com.sothengski.myloggiz.feature.myloggiz.domain

import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import kotlinx.coroutines.flow.Flow

/**
 * Writes the note being edited (spec: autosave, no save button). Writes
 * outlive the screen that asked for them, so leaving a note or sending the
 * app to the background never loses the last change.
 */
interface NoteWriter {

    /**
     * Saves [title] and [body] for [noteId] soon. Returns at once; a newer
     * save for the same note replaces one that hasn't been written yet, and
     * writes land in the order they were asked for. Saves for a note that
     * was deleted through [delete] are ignored.
     */
    fun save(noteId: Long, title: String, body: String)

    /** The outcome of each write [save] made, for every note. */
    val saveResults: Flow<NoteSaveResult>

    /**
     * Deletes [noteId] after any write already in progress and drops saves
     * that haven't been written yet. Completes even if the caller is cancelled.
     */
    suspend fun delete(noteId: Long): EmptyResult<DataError.Local>
}

/** How one autosave write of [noteId] went. */
data class NoteSaveResult(
    val noteId: Long,
    val result: EmptyResult<DataError.Local>,
)
