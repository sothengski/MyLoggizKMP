package com.sothengski.myloggiz.feature.myloggiz.presentation.list

import com.sothengski.myloggiz.core.files.FileFilter
import com.sothengski.myloggiz.core.files.PickedFile

/** The largest file that can be imported (agreed: 1 MB). */
const val MAX_IMPORT_BYTES: Long = 1_048_576

/**
 * What the import picker offers: Markdown files. Android providers often label
 * `.md` files `text/plain` or `application/octet-stream`, so those are allowed
 * too; iOS uses the `md` extension.
 */
val MarkdownFileFilter = FileFilter(
    mimeTypes = listOf("text/markdown", "text/x-markdown", "text/plain", "application/octet-stream"),
    extensions = listOf("md"),
)

/** A note to create from an imported file. */
data class ImportedNote(val title: String, val body: String)

/**
 * The note for [file], or `null` when its bytes aren't valid UTF-8.
 * The title is the file name without a `.md` ending (any case); the text is
 * the file's contents unchanged apart from a leading byte order mark.
 */
fun importedNote(file: PickedFile): ImportedNote? {
    val text = try {
        file.bytes.decodeToString(throwOnInvalidSequence = true)
    } catch (e: CharacterCodingException) {
        return null
    }
    return ImportedNote(title = titleFromFileName(file.name), body = text.removePrefix(BYTE_ORDER_MARK))
}

/** `"Ideas.md"` → `"Ideas"`; other names are kept whole (`"notes.txt"`, `"Ideas.md.txt"`). */
fun titleFromFileName(name: String): String =
    if (name.endsWith(MD_EXTENSION, ignoreCase = true)) name.dropLast(MD_EXTENSION.length) else name

private const val MD_EXTENSION = ".md"
private const val BYTE_ORDER_MARK = "﻿"
