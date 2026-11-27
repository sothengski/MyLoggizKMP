package com.sothengski.myloggiz.core.designsystem.error

import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_disk_full
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_load_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_save_failed
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.presentation.UiText

// Messages for DataError.Local, shared by every feature and kept next to the strings they use.
// The design has no text for them; the wording is agreed with us.

/** The message for a write (save, new note, import, pin, delete) that failed. */
fun DataError.Local.toWriteErrorText(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.Resource(Res.string.error_disk_full)
    DataError.Local.NOT_FOUND, DataError.Local.UNKNOWN -> UiText.Resource(Res.string.error_save_failed)
}

/** The message for notes that couldn't be read. */
fun DataError.Local.toLoadErrorText(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.Resource(Res.string.error_disk_full)
    DataError.Local.NOT_FOUND, DataError.Local.UNKNOWN -> UiText.Resource(Res.string.error_load_failed)
}
