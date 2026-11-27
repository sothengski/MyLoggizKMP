package com.sothengski.myloggiz.core.files

import androidx.compose.runtime.Composable
import com.sothengski.myloggiz.core.domain.Result

/**
 * Remembers a launcher for the system picker that opens **one** file matching
 * [filter] (as tightly as the platform allows; see [FileFilter]).
 *
 * [onResult] is called on the main thread with:
 * - `Success(PickedFile)` with the file's display name and bytes;
 * - `Success(null)` when the user cancels;
 * - `Error(PickError(TOO_LARGE, name))` when the file is larger than [maxBytes]
 *   (checked before the file is read into memory where the platform reports a size);
 * - `Error(PickError(READ_FAILED, name))` when the file can't be opened or read
 *   (`name` is `null` when the picker itself couldn't open).
 *
 * A `launch()` while the picker is already open is ignored. On Android the
 * result still arrives after the activity is recreated or the process restored.
 *
 * [onResult] may run after the composable has left composition (for example when
 * the screen is recreated while a file is read), so it should only forward the
 * result, typically as an action to the screen's ViewModel.
 */
@Composable
expect fun rememberFilePicker(
    filter: FileFilter,
    maxBytes: Long,
    onResult: (Result<PickedFile?, PickError>) -> Unit,
): FilePickerLauncher
