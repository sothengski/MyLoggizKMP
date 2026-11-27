package com.sothengski.myloggiz.core.database

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import assertk.assertions.isTrue
import kotlin.test.Test

class SampleNotesTest {

    private val now = 1_795_000_000_000L
    private val samples = sampleNoteEntities(now)

    @Test
    fun `the first launch notes match the prototype in list order`() {
        assertThat(samples.map { it.title }).containsExactly("Welcome to MyLoggiz", "Weekend checklist", "Snippets & quotes")
        assertThat(samples.map { it.isPinned }).containsExactly(true, false, false)
    }

    @Test
    fun `each note is one second older than the one before and created when edited`() {
        assertThat(samples.map { it.editedAt }).containsExactly(now, now - 1_000, now - 2_000)
        samples.forEach { assertThat(it.createdAt).isEqualTo(it.editedAt) }
    }

    @Test
    fun `ids are left to the database`() {
        samples.forEach { assertThat(it.id).isEqualTo(0L) }
    }

    @Test
    fun `bodies are complete markdown with unix line endings`() {
        samples.forEach { note ->
            assertThat(note.body.trim()).isNotEmpty()
            assertThat(note.body).doesNotContain("\r")
            assertThat(note.body).doesNotContain("\\`")
        }
        assertThat(samples[1].body.contains("- [x] Farmers market before 10\n- [ ] Return library books")).isTrue()
        assertThat(samples[2].body.contains("```bash\ngit reset --soft HEAD~1\n```")).isTrue()
    }

}
