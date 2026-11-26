package com.sothengski.myloggiz.core.data.note

import com.sothengski.myloggiz.core.database.NoteEntity
import com.sothengski.myloggiz.core.domain.note.Note
import kotlin.time.Instant

internal fun NoteEntity.toNote(): Note = Note(
    id = id,
    title = title,
    body = body,
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    editedAt = Instant.fromEpochMilliseconds(editedAt),
    isPinned = isPinned,
)

internal fun Note.toNoteEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    body = body,
    createdAt = createdAt.toEpochMilliseconds(),
    editedAt = editedAt.toEpochMilliseconds(),
    isPinned = isPinned,
)
