package com.sothengski.myloggiz.core.files

import platform.Foundation.NSURL
import platform.UIKit.UIAdaptivePresentationControllerDelegateProtocol
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIPresentationController
import platform.UIKit.UIViewController
import platform.UIKit.presentationController
import platform.darwin.NSObject

/**
 * Delegate shared by the open and save pickers. UIKit holds delegates weakly,
 * so callers keep it in `remember`. [isOpen] guards against presenting twice.
 * Every way the picker can end (pick, cancel button, swipe down, presentation
 * refused) clears [isOpen] and reports, so the launcher never gets stuck.
 */
internal class DocumentPickerDelegate(
    private val onPicked: (NSURL) -> Unit,
    private val onCancelled: () -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol, UIAdaptivePresentationControllerDelegateProtocol {

    var isOpen = false

    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        isOpen = false
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        if (url != null) onPicked(url) else onCancelled()
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        cancel()
    }

    /** Swiping the sheet down dismisses it without calling [documentPickerWasCancelled]. */
    override fun presentationControllerDidDismiss(presentationController: UIPresentationController) {
        cancel()
    }

    fun cancel() {
        isOpen = false
        onCancelled()
    }
}

/**
 * Presents [picker] over whatever is on top. UIKit refuses a presentation
 * silently (for example while another one is still animating); that is
 * reported as a cancel so the launcher can be used again.
 */
internal fun UIViewController.presentPicker(picker: UIDocumentPickerViewController, delegate: DocumentPickerDelegate) {
    picker.delegate = delegate
    picker.presentationController?.delegate = delegate
    topPresented().presentViewController(picker, animated = true, completion = null)
    if (picker.presentingViewController == null) delegate.cancel()
}

/** The controller on top that isn't on its way out, so a picker can be presented over sheets. */
private fun UIViewController.topPresented(): UIViewController =
    generateSequence(this) { controller ->
        controller.presentedViewController?.takeUnless { it.isBeingDismissed() }
    }.last()
