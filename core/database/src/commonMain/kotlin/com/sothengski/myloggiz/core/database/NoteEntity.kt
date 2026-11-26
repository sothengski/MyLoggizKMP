package com.sothengski.myloggiz.core.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One row of the `notes` table.
 *
 * [title] is `""` for an untitled note; [body] is the raw Markdown.
 * [createdAt] and [editedAt] are epoch milliseconds (UTC). The index backs
 * the list order: pinned first, then most recently edited.
 */
@Entity(tableName = "notes", indices = [Index("isPinned", "editedAt")])
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val createdAt: Long,
    val editedAt: Long,
    val isPinned: Boolean,
)
