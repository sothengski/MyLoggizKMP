package com.sothengski.myloggiz.core.files

import com.sothengski.myloggiz.core.domain.Error

/**
 * Which files the open picker offers. Android filters by [mimeTypes]; iOS maps
 * both [mimeTypes] and [extensions] (without the dot, e.g. `"txt"`) to system
 * file types. Filtering is as tight as each platform allows, so callers should
 * still check what they get back.
 */
data class FileFilter(
    val mimeTypes: List<String>,
    val extensions: List<String>,
)

/** A file the user picked: its display [name] (with extension) and its raw [bytes]. */
class PickedFile(
    val name: String,
    val bytes: ByteArray,
)

/** A file that was saved, under the [name] the system actually used. */
data class SavedFile(val name: String)

enum class FileError : Error {
    /** The file is larger than the caller's limit. */
    TOO_LARGE,

    /** The file couldn't be opened or read. */
    READ_FAILED,

    /** The file couldn't be written. */
    WRITE_FAILED,
}

/**
 * Why picking a file failed: [reason] is [FileError.TOO_LARGE] or
 * [FileError.READ_FAILED]. [name] is the file's display name (with extension)
 * when the platform reported one before failing, so callers can name the file
 * in their message; it is `null` when no file was chosen (no app could open one).
 */
data class PickError(
    val reason: FileError,
    val name: String?,
) : Error

/** Opens the system picker for one file. */
interface FilePickerLauncher {
    fun launch()
}

/** Opens the system save screen for one file. */
interface FileSaverLauncher {
    fun launch(suggestedName: String, bytes: ByteArray)
}
