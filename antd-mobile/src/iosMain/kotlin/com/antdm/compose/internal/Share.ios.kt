package com.antdm.compose.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.antdm.compose.ShareActionSheetOptions
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun PlatformShare(
    config: ShareActionSheetOptions,
    onFailure: (Throwable) -> Unit,
    onResult: (Boolean, String?) -> Unit,
) {
    LaunchedEffect(Unit) {
        val app = UIApplication.sharedApplication
        val window = app.keyWindow
        var presenter = window?.rootViewController
        while (presenter?.presentedViewController != null) presenter = presenter.presentedViewController
        if (presenter == null) {
            onFailure(IllegalStateException("No window is available to present the share sheet"))
            return@LaunchedEffect
        }
        val items = listOfNotNull(config.message, config.url?.let { NSURL.URLWithString(it) })
        val sheet = UIActivityViewController(activityItems = items, applicationActivities = null)
        sheet.excludedActivityTypes = config.excludedActivityTypes
        sheet.completionWithItemsHandler = { activity, completed, _, error ->
            if (error == null) onResult(completed, activity)
            else onFailure(IllegalStateException(error.localizedDescription))
        }
        sheet.popoverPresentationController?.sourceView = presenter.view
        presenter.presentViewController(sheet, animated = true, completion = null)
    }
}
