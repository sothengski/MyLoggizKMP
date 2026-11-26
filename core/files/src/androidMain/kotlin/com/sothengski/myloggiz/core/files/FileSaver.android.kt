package com.sothengski.myloggiz.core.files

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val STAGING_DIR = "file-saver"

@Composable
actual fun rememberFileSaver(
    mimeType: String,
    onResult: (Result<SavedFile?, FileError>) -> Unit,
): FileSaverLauncher {
    val context = LocalContext.current.applicationContext
    val currentOnResult by rememberUpdatedState(onResult)
    val scope = rememberCoroutineScope()
    // Saveable so the staged bytes are found again after process death. Non-null
    // means a save is in progress.
    var stagedPath by rememberSaveable { mutableStateOf<String?>(null) }
    // True while bytes are staged or copied; not saveable, so it can never outlive the screen.
    var isBusy by remember { mutableStateOf(false) }

    // Remembered: the contract is a key of the launcher's registration (see rememberFilePicker).
    val contract = remember(mimeType) { ActivityResultContracts.CreateDocument(mimeType) }
    val launcher = rememberLauncherForActivityResult(contract) { uri ->
        // Clear the saveable state first, so a cancelled copy can't leave the saver stuck.
        val path = stagedPath
        stagedPath = null
        isBusy = true
        scope.launch {
            // The copy finishes (and cleans up) even if the screen goes away meanwhile.
            val result = withContext(NonCancellable + Dispatchers.IO) {
                context.contentResolver.finishSave(path, uri)
            }
            isBusy = false
            currentOnResult(result)
        }
    }

    return remember(launcher) {
        object : FileSaverLauncher {
            override fun launch(suggestedName: String, bytes: ByteArray) {
                if (stagedPath != null || isBusy) return
                val name = safeFileName(suggestedName)
                if (name.isEmpty()) {
                    currentOnResult(Result.Error(FileError.WRITE_FAILED))
                    return
                }
                isBusy = true
                scope.launch {
                    val staged = withContext(Dispatchers.IO) { context.stage(bytes) }
                    isBusy = false
                    if (staged == null) {
                        currentOnResult(Result.Error(FileError.WRITE_FAILED))
                        return@launch
                    }
                    stagedPath = staged.path
                    try {
                        launcher.launch(name)
                    } catch (e: Exception) {
                        // No app on the device handles creating documents.
                        staged.delete()
                        stagedPath = null
                        currentOnResult(Result.Error(FileError.WRITE_FAILED))
                    }
                }
            }
        }
    }
}

/** Writes [bytes] to a new file in the app's cache, or returns null if that fails. */
private fun Context.stage(bytes: ByteArray): File? {
    val file = File(File(cacheDir, STAGING_DIR).apply { mkdirs() }, UUID.randomUUID().toString())
    return try {
        file.writeBytes(bytes)
        file
    } catch (e: Exception) {
        file.delete()
        null
    }
}

/**
 * Copies the staged file to [uri] (null when the user cancelled) and always
 * deletes the staged file. If the copy fails, the document the save screen
 * created is removed so no empty file is left behind.
 */
private fun ContentResolver.finishSave(stagedPath: String?, uri: Uri?): Result<SavedFile?, FileError> {
    val staged = stagedPath?.let(::File)
    return try {
        when {
            uri == null -> Result.Success(null)
            staged == null || !staged.exists() -> failSave(uri)
            else -> {
                val output = openOutputStream(uri, "wt") ?: return failSave(uri)
                output.use { out -> staged.inputStream().use { it.copyTo(out) } }
                // The file is saved; a failing name lookup must not undo that.
                val name = runCatching { queryOpenableInfo(uri).displayName }.getOrNull()
                Result.Success(SavedFile(name ?: nameFromPathSegment(uri.lastPathSegment)))
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        failSave(uri)
    } finally {
        staged?.delete()
    }
}

private fun ContentResolver.failSave(uri: Uri?): Result<SavedFile?, FileError> {
    if (uri != null) {
        try {
            DocumentsContract.deleteDocument(this, uri)
        } catch (e: Exception) {
            // Best effort: the provider may not allow deleting.
        }
    }
    return Result.Error(FileError.WRITE_FAILED)
}
