package com.sothengski.myloggiz.core.designsystem.components

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class TitleLineBreaksTest {

    @Test
    fun `a title without line breaks is unchanged`() {
        assertThat("Weekend checklist 🧺 ថ្ងៃសៅរ៍".withoutLineBreaks()).isEqualTo("Weekend checklist 🧺 ថ្ងៃសៅរ៍")
    }

    @Test
    fun `each kind of line break becomes exactly one space`() {
        assertThat("a\nb\r\nc\rd".withoutLineBreaks()).isEqualTo("a b c d")
    }

    @Test
    fun `consecutive and edge line breaks each become a space`() {
        assertThat("\nIdeas\n\n".withoutLineBreaks()).isEqualTo(" Ideas  ")
    }
}
