package com.antdm.compose.internal

import androidx.compose.runtime.Composable
import com.antdm.compose.ShareActionSheetOptions

@Composable
internal expect fun PlatformShare(
    config: ShareActionSheetOptions,
    onFailure: (Throwable) -> Unit,
    onResult: (Boolean, String?) -> Unit,
)
