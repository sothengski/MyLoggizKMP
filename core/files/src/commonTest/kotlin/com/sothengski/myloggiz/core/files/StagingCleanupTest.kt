package com.sothengski.myloggiz.core.files

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

class StagingCleanupTest {

    private val now = Instant.fromEpochMilliseconds(1_700_000_000_000)

    @Test
    fun `a file staged just now is kept`() {
        assertThat(isStaleStagedFile(modifiedAt = now, now = now)).isFalse()
    }

    @Test
    fun `a file exactly 24 hours old is kept`() {
        assertThat(isStaleStagedFile(modifiedAt = now - 24.hours, now = now)).isFalse()
    }

    @Test
    fun `a file older than 24 hours is stale`() {
        assertThat(isStaleStagedFile(modifiedAt = now - 24.hours - 1.milliseconds, now = now)).isTrue()
    }

    @Test
    fun `a file dated in the future is kept`() {
        // The clock went backwards since it was staged.
        assertThat(isStaleStagedFile(modifiedAt = now + 2.hours, now = now)).isFalse()
    }

    @Test
    fun `a file with an unknown date is stale`() {
        // Android reports 0 when it can't read the date.
        assertThat(isStaleStagedFile(modifiedAt = Instant.fromEpochMilliseconds(0), now = now)).isTrue()
    }

    @Test
    fun `the oldest possible date doesn't overflow`() {
        assertThat(isStaleStagedFile(modifiedAt = Instant.DISTANT_PAST, now = now)).isTrue()
    }
}
