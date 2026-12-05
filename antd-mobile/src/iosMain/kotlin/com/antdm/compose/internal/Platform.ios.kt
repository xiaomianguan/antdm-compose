package com.antdm.compose.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle
import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localTimeZone
import platform.Foundation.timeIntervalSince1970

internal actual val RnPlatformTextStyle: PlatformTextStyle? = null

internal actual val WebStackFontFamily: androidx.compose.ui.text.font.FontFamily? = null

@Composable
internal actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

internal actual fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

internal actual fun localTimeZoneOffsetMinutes(epochMillis: Long): Int {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)
    return (NSTimeZone.localTimeZone.secondsFromGMTForDate(date) / 60).toInt()
}
