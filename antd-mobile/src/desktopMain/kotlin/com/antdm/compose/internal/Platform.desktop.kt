package com.antdm.compose.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle
import java.util.TimeZone

internal actual val RnPlatformTextStyle: PlatformTextStyle? = null

internal actual val WebStackFontFamily: androidx.compose.ui.text.font.FontFamily? = null

@Composable
internal actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun localTimeZoneOffsetMinutes(epochMillis: Long): Int =
    TimeZone.getDefault().getOffset(epochMillis) / 60_000
