package com.antdm.compose.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.antdm.compose.ShareActionSheetOptions

@Composable
internal actual fun PlatformShare(
    config: ShareActionSheetOptions,
    onFailure: (Throwable) -> Unit,
    onResult: (Boolean, String?) -> Unit,
) {
    LaunchedEffect(Unit) {
        onFailure(UnsupportedOperationException("A system share sheet is unavailable on desktop"))
    }
}
