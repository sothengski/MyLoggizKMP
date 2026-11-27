package com.sothengski.myloggiz.feature.myloggiz.presentation.navigation

import kotlinx.serialization.Serializable

/** The notes list, the app's home screen. */
@Serializable
data object NotesListRoute

/** One note. [isNew] opens it in Edit with the text focused (New note); otherwise it opens in Preview. */
@Serializable
data class NoteRoute(val noteId: Long, val isNew: Boolean = false)
