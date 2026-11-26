package com.sothengski.myloggiz.core.files

import androidx.compose.runtime.Composable
import com.sothengski.myloggiz.core.domain.Result

/**
 * Remembers a launcher for the system save screen, where the user confirms
 * where one file goes. `launch(suggestedName, bytes)` cleans the name with
 * [safeFileName]; if nothing is left of it, [onResult] gets `Error(WRITE_FAILED)`
 * and no screen opens, so callers should apply their own fallback name first.
 *
 * [onResult] is called on the main thread with:
 * - `Success(SavedFile)` with the name the system actually saved under (the user
 *   may rename the file, or the system may add a suffix to avoid a clash);
 * - `Success(null)` when the user cancels;
 * - `Error(WRITE_FAILED)` when the file couldn't be written.
 *
 * [mimeType] is used on Android; iOS derives the type from the name's extension.
 * A `launch()` while a save is in progress is ignored. On Android the bytes are
 * staged in the app's cache, so a save survives the process being restored.
 *
 * [onResult] may run after the composable has left composition (for example when
 * the screen is recreated while a file is read), so it should only forward the
 * result, typically as an action to the screen's ViewModel.
 */
@Composable
expect fun rememberFileSaver(
    mimeType: String,
    onResult: (Result<SavedFile?, FileError>) -> Unit,
): FileSaverLauncher
