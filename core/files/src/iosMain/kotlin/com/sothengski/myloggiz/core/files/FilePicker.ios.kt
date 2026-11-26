package com.sothengski.myloggiz.core.files

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.map
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSInputStream
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypeData

@Composable
actual fun rememberFilePicker(
    filter: FileFilter,
    maxBytes: Long,
    onResult: (Result<PickedFile?, FileError>) -> Unit,
): FilePickerLauncher {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentMaxBytes by rememberUpdatedState(maxBytes)
    val scope = rememberCoroutineScope()

    val delegate = remember {
        DocumentPickerDelegate(
            onPicked = { url ->
                scope.launch {
                    val result = withContext(Dispatchers.IO) { readPickedFile(url, currentMaxBytes) }
                    currentOnResult(result)
                }
            },
            onCancelled = { currentOnResult(Result.Success(null)) },
        )
    }

    return remember(viewController, filter) {
        object : FilePickerLauncher {
            override fun launch() {
                if (delegate.isOpen) return
                delegate.isOpen = true
                val picker = UIDocumentPickerViewController(
                    forOpeningContentTypes = filter.contentTypes(),
                    asCopy = true,
                )
                picker.allowsMultipleSelection = false
                viewController.presentPicker(picker, delegate)
            }
        }
    }
}

private fun FileFilter.contentTypes(): List<UTType> {
    val types = extensions.mapNotNull { UTType.typeWithFilenameExtension(it) } +
        mimeTypes.mapNotNull { UTType.typeWithMIMEType(it) }
    return types.distinctBy { it.identifier }.ifEmpty { listOf(UTTypeData) }
}

/** Reads the picker's copy of the file, then deletes that copy. */
@OptIn(ExperimentalForeignApi::class)
private fun readPickedFile(url: NSURL, maxBytes: Long): Result<PickedFile, FileError> {
    return try {
        val name = url.lastPathComponent ?: ""
        val size = url.path
            ?.let { NSFileManager.defaultManager.attributesOfItemAtPath(it, error = null) }
            ?.get(NSFileSize) as? NSNumber
        if (size != null && size.longLongValue > maxBytes) return Result.Error(FileError.TOO_LARGE)

        val stream = NSInputStream(uRL = url)
        stream.open()
        try {
            readLimited(maxBytes, sizeHint = size?.longLongValue) { buffer, offset, length ->
                // readLimited never asks for 0 bytes, so offset is always inside the buffer.
                val count = buffer.usePinned { pinned ->
                    stream.read(pinned.addressOf(offset).reinterpret(), length.convert())
                }
                when {
                    count > 0 -> count.toInt()
                    count == 0L -> -1 // end of stream
                    else -> error("Reading the file failed")
                }
            }.map { PickedFile(name, it) }
        } finally {
            stream.close()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(FileError.READ_FAILED)
    } finally {
        NSFileManager.defaultManager.removeItemAtURL(url, error = null)
    }
}
