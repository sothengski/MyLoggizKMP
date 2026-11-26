package com.sothengski.myloggiz.core.files

private const val MAX_NAME_BYTES = 255
private const val REPLACEMENT = '-'
private val RESERVED_CHARS = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

/**
 * Turns [name] (a full file name with its extension, e.g. `"Weekend checklist.md"`)
 * into one every common file system accepts:
 *
 * - `/ \ : * ? " < > |` and control characters become `-`;
 * - whitespace around the base name (the part before the last `.`) is trimmed;
 * - the base name, never the extension, is shortened so the whole name fits in
 *   255 UTF-8 bytes, without splitting a character.
 *
 * Returns `""` when the base name is blank (`""`, `"   "`, `".md"`), so callers
 * can apply their own fallback name. Cleaning a cleaned name changes nothing.
 */
fun safeFileName(name: String): String {
    val dot = name.lastIndexOf('.')
    val rawBase = if (dot < 0) name else name.substring(0, dot)
    val extension = if (dot < 0) "" else name.substring(dot).replaceUnsafeChars()

    val base = rawBase.trim().replaceUnsafeChars()
    if (base.isEmpty()) return ""

    val extensionBytes = extension.encodeToByteArray().size
    if (extensionBytes >= MAX_NAME_BYTES) return ""

    val shortened = base.takeUtf8Bytes(MAX_NAME_BYTES - extensionBytes).trim()
    if (shortened.isEmpty()) return ""
    return shortened + extension
}

private fun String.replaceUnsafeChars(): String =
    map { if (it in RESERVED_CHARS || it.isISOControl()) REPLACEMENT else it }.joinToString("")

/** The longest prefix of whole code points that fits in [maxBytes] UTF-8 bytes. */
private fun String.takeUtf8Bytes(maxBytes: Int): String {
    var bytes = 0
    var end = 0
    while (end < length) {
        val char = this[end]
        val isPair = char.isHighSurrogate() && end + 1 < length && this[end + 1].isLowSurrogate()
        val charCount = if (isPair) 2 else 1
        val charBytes = when {
            isPair -> 4
            char.code < 0x80 -> 1
            char.code < 0x800 -> 2
            else -> 3
        }
        if (bytes + charBytes > maxBytes) break
        bytes += charBytes
        end += charCount
    }
    return substring(0, end)
}
