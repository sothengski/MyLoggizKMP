package com.sothengski.myloggiz.core.data.note

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.sothengski.myloggiz.core.database.NoteEntity
import kotlin.test.Test

class NoteMappersTest {

    private fun entity(text: String = "Note", millis: Long = 1_700_000_000_123) = NoteEntity(
        id = 7,
        title = text,
        body = text,
        createdAt = millis,
        editedAt = millis,
        isPinned = true,
    )

    @Test
    fun `mapping round-trips text exactly`() {
        listOf(
            "👨‍👩‍👧‍👦 plan",
            "កំណត់ចំណាំ",
            "école",
            "École",
            "",
            "a".repeat(100_000),
        ).forEach { text ->
            val original = entity(text)

            assertThat(original.toNote().toNoteEntity(), name = text.take(20)).isEqualTo(original)
        }
    }

    @Test
    fun `mapping converts millis to Instant and back`() {
        listOf(0L, -1L, 1_700_000_000_123L).forEach { millis ->
            val note = entity(millis = millis).toNote()

            assertThat(note.createdAt.toEpochMilliseconds(), name = "createdAt $millis").isEqualTo(millis)
            assertThat(note.editedAt.toEpochMilliseconds(), name = "editedAt $millis").isEqualTo(millis)
        }
    }
}
