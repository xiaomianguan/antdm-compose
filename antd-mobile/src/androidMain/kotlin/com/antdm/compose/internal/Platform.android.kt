package com.antdm.compose.internal

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle
import java.util.TimeZone

@Suppress("DEPRECATION")
internal actual val RnPlatformTextStyle: PlatformTextStyle? = PlatformTextStyle(includeFontPadding = true)

@Composable
internal actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun localTimeZoneOffsetMinutes(epochMillis: Long): Int =
    TimeZone.getDefault().getOffset(epochMillis) / 60_000
