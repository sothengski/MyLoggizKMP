@file:OptIn(ExperimentalForeignApi::class)

package com.sothengski.myloggiz.core.files

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import com.sothengski.myloggiz.core.domain.Result
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSFileModificationDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToURL
import platform.UIKit.UIDocumentPickerViewController
import kotlin.time.Clock
import kotlin.time.Instant

/** The temp folder holding the file being exported, removed when the save ends. */
private class ExportSession {
    var folder: NSURL? = null
    var name: String = ""

    fun end() {
        folder?.let { NSFileManager.defaultManager.removeItemAtURL(it, error = null) }
        folder = null
    }
}

@Composable
actual fun rememberFileSaver(
    mimeType: String,
    onResult: (Result<SavedFile?, FileError>) -> Unit,
): FileSaverLauncher {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    val scope = rememberCoroutineScope()
    val session = remember { ExportSession() }

    val delegate = remember {
        DocumentPickerDelegate(
            onPicked = { url ->
                val name = url.lastPathComponent ?: session.name
                session.end()
                currentOnResult(Result.Success(SavedFile(name)))
            },
            onCancelled = {
                session.end()
                currentOnResult(Result.Success(null))
            },
        )
    }

    return remember(viewController) {
        object : FileSaverLauncher {
            override fun launch(suggestedName: String, bytes: ByteArray) {
                if (delegate.isOpen) return
                val name = safeFileName(suggestedName)
                if (name.isEmpty()) {
                    currentOnResult(Result.Error(FileError.WRITE_FAILED))
                    return
                }
                // Set before staging so a second tap during the write is ignored too.
                delegate.isOpen = true
                scope.launch {
                    val file = try {
                        withContext(Dispatchers.IO) { stage(name, bytes, session) }
                    } catch (e: CancellationException) {
                        // The screen went away mid-write: nothing will present this file.
                        delegate.isOpen = false
                        session.end()
                        throw e
                    }
                    if (file == null) {
                        delegate.isOpen = false
                        session.end()
                        currentOnResult(Result.Error(FileError.WRITE_FAILED))
                        return@launch
                    }
                    val picker = UIDocumentPickerViewController(forExportingURLs = listOf(file), asCopy = true)
                    viewController.presentPicker(picker, delegate)
                }
            }
        }
    }
}

/**
 * Writes [bytes] to `tmp/file-saver/<uuid>/<name>` and returns its URL, or null
 * if that fails. Also removes folders left over from saves that never finished.
 */
private fun stage(name: String, bytes: ByteArray, session: ExportSession): NSURL? {
    return try {
        val root = NSURL.fileURLWithPath(NSTemporaryDirectory()).URLByAppendingPathComponent(STAGING_DIR)
            ?: return null
        removeStaleStagingFolders(root)
        val folder = root.URLByAppendingPathComponent(NSUUID().UUIDString) ?: return null
        session.folder = folder
        session.name = name
        val created = NSFileManager.defaultManager.createDirectoryAtURL(
            folder,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        val file = folder.URLByAppendingPathComponent(name) ?: return null
        if (created && bytes.toNSData().writeToURL(file, atomically = true)) file else null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}

private fun removeStaleStagingFolders(root: NSURL) {
    val fileManager = NSFileManager.defaultManager
    val now = Clock.System.now()
    fileManager.contentsOfDirectoryAtURL(root, includingPropertiesForKeys = null, options = 0u, error = null)
        ?.filterIsInstance<NSURL>()
        ?.forEach { folder ->
            val modified = folder.path
                ?.let { fileManager.attributesOfItemAtPath(it, error = null) }
                ?.get(NSFileModificationDate) as? NSDate
            val modifiedAt = Instant.fromEpochMilliseconds(((modified?.timeIntervalSince1970 ?: 0.0) * 1000).toLong())
            if (isStaleStagedFile(modifiedAt, now)) fileManager.removeItemAtURL(folder, error = null)
        }
}

@OptIn(BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData {
    if (isEmpty()) return NSData()
    return usePinned { NSData.create(bytes = it.addressOf(0), length = size.convert()) }
}
