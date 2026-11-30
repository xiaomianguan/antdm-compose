package com.antdm.compose.internal

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.antdm.compose.ShareActionSheetOptions

@Composable
internal actual fun PlatformShare(
    config: ShareActionSheetOptions,
    onFailure: (Throwable) -> Unit,
    onResult: (Boolean, String?) -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val text = listOfNotNull(config.message, config.url).joinToString("\n")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, config.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val result = runCatching { context.startActivity(Intent.createChooser(intent, config.title)) }
        result.fold(onSuccess = { onResult(true, null) }, onFailure = onFailure)
    }
}
