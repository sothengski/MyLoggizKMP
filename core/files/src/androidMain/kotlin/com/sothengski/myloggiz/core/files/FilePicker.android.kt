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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.map
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberFilePicker(
    filter: FileFilter,
    maxBytes: Long,
    onResult: (Result<PickedFile?, FileError>) -> Unit,
): FilePickerLauncher {
    val contentResolver = LocalContext.current.applicationContext.contentResolver
    val currentOnResult by rememberUpdatedState(onResult)
    val currentMaxBytes by rememberUpdatedState(maxBytes)
    val scope = rememberCoroutineScope()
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
            scope.launch {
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
                    currentOnResult(Result.Error(FileError.READ_FAILED))
                }
            }
        }
    }
}

private fun ContentResolver.readPickedFile(uri: Uri, maxBytes: Long): Result<PickedFile, FileError> {
    return try {
        val info = queryOpenableInfo(uri)
        val name = info.displayName ?: nameFromPathSegment(uri.lastPathSegment)
        if (info.size != null && info.size > maxBytes) return Result.Error(FileError.TOO_LARGE)

        val stream = openInputStream(uri) ?: return Result.Error(FileError.READ_FAILED)
        stream.use { input ->
            readLimited(maxBytes, sizeHint = info.size) { buffer, offset, length -> input.read(buffer, offset, length) }
        }
            .map { PickedFile(name, it) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(FileError.READ_FAILED)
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
