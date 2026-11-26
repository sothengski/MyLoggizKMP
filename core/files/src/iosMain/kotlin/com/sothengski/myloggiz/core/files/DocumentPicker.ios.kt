package com.sothengski.myloggiz.core.files

import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.darwin.NSObject

/**
 * Delegate shared by the open and save pickers. UIKit holds delegates weakly,
 * so callers keep it in `remember`. [isOpen] guards against presenting twice.
 */
internal class DocumentPickerDelegate(
    private val onPicked: (NSURL) -> Unit,
    private val onCancelled: () -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {

    var isOpen = false

    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        isOpen = false
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        if (url != null) onPicked(url) else onCancelled()
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        isOpen = false
        onCancelled()
    }
}

/** The controller currently on top, so a picker can be presented over sheets. */
internal fun UIViewController.topPresented(): UIViewController =
    generateSequence(this) { it.presentedViewController }.last()
