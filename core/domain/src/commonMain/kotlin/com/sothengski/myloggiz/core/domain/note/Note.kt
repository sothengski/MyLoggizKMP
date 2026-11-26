package com.sothengski.myloggiz.core.domain.note

import kotlin.time.Instant

/**
 * A note. [title] is `""` when untitled; titles don't have to be unique, so
 * [id] is what tells notes apart. [body] is the raw Markdown.
 */
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val createdAt: Instant,
    val editedAt: Instant,
    val isPinned: Boolean,
)
