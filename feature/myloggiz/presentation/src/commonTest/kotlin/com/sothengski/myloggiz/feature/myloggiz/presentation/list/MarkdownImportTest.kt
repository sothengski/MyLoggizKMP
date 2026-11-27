package com.sothengski.myloggiz.feature.myloggiz.presentation.list

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.sothengski.myloggiz.core.files.PickedFile
import kotlin.test.Test

class MarkdownImportTest {

    private fun file(name: String, bytes: ByteArray) = PickedFile(name, bytes)

    @Test
    fun `the title is the file name without its md ending in any case`() {
        assertThat(titleFromFileName("Ideas.md")).isEqualTo("Ideas")
        assertThat(titleFromFileName("Ideas.MD")).isEqualTo("Ideas")
        assertThat(titleFromFileName("Trip.notes.md")).isEqualTo("Trip.notes")
        assertThat(titleFromFileName(".md")).isEqualTo("")
    }

    @Test
    fun `names without an md ending are kept whole`() {
        assertThat(titleFromFileName("notes.txt")).isEqualTo("notes.txt")
        assertThat(titleFromFileName("Ideas.md.txt")).isEqualTo("Ideas.md.txt")
        assertThat(titleFromFileName("readme")).isEqualTo("readme")
        assertThat(titleFromFileName("")).isEqualTo("")
    }

    @Test
    fun `utf-8 text is imported unchanged`() {
        val text = "## ថ្ងៃសៅរ៍\r\n- [ ] 🥬 é\n\n"
        assertThat(importedNote(file("Plan.md", text.encodeToByteArray())))
            .isEqualTo(ImportedNote(title = "Plan", body = text))
    }

    @Test
    fun `only a leading byte order mark is removed`() {
        val bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
        assertThat(importedNote(file("a.md", bom + "x﻿y".encodeToByteArray()))?.body).isEqualTo("x﻿y")
    }

    @Test
    fun `bytes that are not valid utf-8 are refused`() {
        listOf(
            byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x41, 0x00), // UTF-16 LE
            byteArrayOf(0x41, 0xC3.toByte()), // truncated sequence
            byteArrayOf(0xE9.toByte()), // Latin-1 é
        ).forEach { bytes -> assertThat(importedNote(file("Recipes.md", bytes))).isNull() }
    }

    @Test
    fun `an empty file imports as an empty note`() {
        assertThat(importedNote(file("Empty.md", ByteArray(0)))).isEqualTo(ImportedNote("Empty", ""))
    }
}
