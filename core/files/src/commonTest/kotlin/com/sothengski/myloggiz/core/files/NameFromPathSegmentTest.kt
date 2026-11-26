package com.sothengski.myloggiz.core.files

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class NameFromPathSegmentTest {

    @Test
    fun `no segment gives empty`() {
        assertThat(nameFromPathSegment(null)).isEqualTo("")
    }

    @Test
    fun `keeps a plain file name`() {
        assertThat(nameFromPathSegment("Ideas.md")).isEqualTo("Ideas.md")
    }

    @Test
    fun `drops a document ID prefix and folders`() {
        assertThat(nameFromPathSegment("primary:Download/Ideas.md")).isEqualTo("Ideas.md")
    }

    @Test
    fun `drops a raw absolute path`() {
        assertThat(nameFromPathSegment("raw:/storage/emulated/0/Download/Ideas.md")).isEqualTo("Ideas.md")
    }

    @Test
    fun `drops the authority prefix of an opaque ID`() {
        assertThat(nameFromPathSegment("msf:1234")).isEqualTo("1234")
    }

    @Test
    fun `keeps Khmer and emoji names intact`() {
        assertThat(nameFromPathSegment("primary:Download/ការងារ 🚀.md")).isEqualTo("ការងារ 🚀.md")
    }

    @Test
    fun `a segment ending in a slash gives empty`() {
        assertThat(nameFromPathSegment("primary:Download/")).isEqualTo("")
    }
}
