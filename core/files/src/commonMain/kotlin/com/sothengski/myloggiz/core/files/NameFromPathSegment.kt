package com.sothengski.myloggiz.core.files

/**
 * A readable file name from the last segment of a document URI, used when the
 * provider doesn't report a display name. Such segments are document IDs like
 * `primary:Download/Ideas.md` or `raw:/storage/…/Ideas.md`, so everything up to
 * the last `/` or `:` is dropped. Returns `""` when there's nothing left.
 */
internal fun nameFromPathSegment(segment: String?): String =
    segment.orEmpty().substringAfterLast('/').substringAfterLast(':')
