package com.sothengski.myloggiz.core.files

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.sothengski.myloggiz.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberFilePicker(
    filter: FileFilter,
    maxBytes: Long,
    onResult: (Result<PickedFile?, PickError>) -> Unit,
): FilePickerLauncher {
    val contentResolver = LocalContext.current.applicationContext.contentResolver
    val currentOnResult by rememberUpdatedState(onResult)
    val currentMaxBytes by rememberUpdatedState(maxBytes)
    // Saveable so a picker opened before process death still counts as open.
    var isOpen by rememberSaveable { mutableStateOf(false) }

    // Remembered: the contract is a key of the launcher's registration, so a new
    // instance on every recomposition would unregister and register it again.
    val contract = remember { ActivityResultContracts.OpenDocument() }
    val launcher = rememberLauncherForActivityResult(contract) { uri ->
        isOpen = false
        if (uri == null) {
            currentOnResult(Result.Success(null))
        } else {
            fileWorkScope.launch {
                val result = withContext(Dispatchers.IO) {
                    contentResolver.readPickedFile(uri, currentMaxBytes)
                }
                currentOnResult(result)
            }
        }
    }

    return remember(launcher, filter) {
        val mimeTypes = filter.mimeTypes.ifEmpty { listOf("*/*") }.toTypedArray()
        object : FilePickerLauncher {
            override fun launch() {
                if (isOpen) return
                isOpen = true
                try {
                    launcher.launch(mimeTypes)
                } catch (e: Exception) {
                    // No app on the device handles opening documents.
                    isOpen = false
                    currentOnResult(Result.Error(PickError(FileError.READ_FAILED, name = null)))
                }
            }
        }
    }
}

private fun ContentResolver.readPickedFile(uri: Uri, maxBytes: Long): Result<PickedFile, PickError> {
    var name: String? = null
    return try {
        val info = queryOpenableInfo(uri)
        val displayName = info.displayName ?: nameFromPathSegment(uri.lastPathSegment)
        name = displayName
        if (info.size != null && info.size > maxBytes) return Result.Error(PickError(FileError.TOO_LARGE, displayName))

        val stream = openInputStream(uri) ?: return Result.Error(PickError(FileError.READ_FAILED, displayName))
        stream.use { input ->
            readLimited(maxBytes, sizeHint = info.size) { buffer, offset, length -> input.read(buffer, offset, length) }
        }.toPicked(displayName)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(PickError(FileError.READ_FAILED, name))
    }
}

internal class OpenableInfo(val displayName: String?, val size: Long?)

/** The provider's display name and size for [uri]; either is null when it doesn't say. */
internal fun ContentResolver.queryOpenableInfo(uri: Uri): OpenableInfo {
    val columns = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
    query(uri, columns, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            return OpenableInfo(
                displayName = if (nameIndex >= 0 && !cursor.isNull(nameIndex)) cursor.getString(nameIndex) else null,
                size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else null,
            )
        }
    }
    return OpenableInfo(displayName = null, size = null)
}
