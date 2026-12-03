package com.antdm.showcase.demos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerModeImport
import platform.UIKit.UIDocumentPickerViewController
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberShowcasePhotoPicker(
    multiple: Boolean,
    onPicked: (List<ShowcasePhoto>) -> Unit,
): () -> Unit {
    val latest = rememberUpdatedState(onPicked)
    val delegate = remember {
        object : NSObject(), UIDocumentPickerDelegateProtocol {
            override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
                latest.value(didPickDocumentsAtURLs.filterIsInstance<NSURL>().mapNotNull { url ->
                    val path = url.path ?: return@mapNotNull null
                    val uri = url.absoluteString ?: return@mapNotNull null
                    val metadata = NSFileManager.defaultManager.attributesOfItemAtPath(path, error = null)
                    ShowcasePhoto(uri, (metadata?.get(NSFileSize) as? NSNumber)?.longLongValue)
                })
            }
        }
    }
    return {
        val picker = UIDocumentPickerViewController(documentTypes = listOf("public.image"), inMode = UIDocumentPickerModeImport)
        picker.allowsMultipleSelection = multiple
        picker.delegate = delegate
        var root = UIApplication.sharedApplication.keyWindow?.rootViewController
        while (root?.presentedViewController != null) root = root.presentedViewController
        root?.presentViewController(picker, animated = true, completion = null)
    }
}
