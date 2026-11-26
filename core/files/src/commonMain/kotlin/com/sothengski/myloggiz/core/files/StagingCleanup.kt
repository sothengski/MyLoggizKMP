package com.sothengski.myloggiz.core.files

import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Folder, inside the platform's cache or temp directory, holding bytes waiting to be saved. */
internal const val STAGING_DIR = "file-saver"

/** How long a staged file may wait for its save to finish before it counts as left over. */
private val STAGED_FILE_MAX_AGE = 24.hours

/**
 * True when a staged file last changed at [modifiedAt] is left over from a save
 * that never finished (the app was killed and the user never came back), so it
 * can be deleted. A date in the future (the clock went back) is kept.
 */
internal fun isStaleStagedFile(modifiedAt: Instant, now: Instant): Boolean =
    now - modifiedAt > STAGED_FILE_MAX_AGE
