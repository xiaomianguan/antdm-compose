package com.antdm.compose.internal

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle
import android.graphics.fonts.SystemFonts
import android.os.Build
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import java.io.File
import java.util.TimeZone

@Suppress("DEPRECATION")
internal actual val RnPlatformTextStyle: PlatformTextStyle? = PlatformTextStyle(includeFontPadding = true)

internal actual val WebStackFontFamily: FontFamily? by lazy { systemRoboto() }

/**
 * Resolves the system Roboto file the way Chrome does for `font-family: roboto`. Android 12+
 * ships Roboto as a variable font, so each weight is a `wght` variation of the same file;
 * older releases ship static weight files, which are matched by name.
 */
@OptIn(ExperimentalTextApi::class)
private fun systemRoboto(): FontFamily? = runCatching {
    val files: kotlin.collections.List<File> = if (Build.VERSION.SDK_INT >= 29) {
        SystemFonts.getAvailableFonts().mapNotNull { it.file }
    } else {
        File("/system/fonts").listFiles()?.toList().orEmpty()
    }
    val roboto = files.filter { it.name.startsWith("Roboto-") }.associateBy { it.name }
    val regular = roboto["Roboto-Regular.ttf"] ?: return@runCatching null
    val staticWeights = mapOf(
        FontWeight.Thin to "Roboto-Thin.ttf", FontWeight.Light to "Roboto-Light.ttf",
        FontWeight.Medium to "Roboto-Medium.ttf", FontWeight.Bold to "Roboto-Bold.ttf",
        FontWeight.Black to "Roboto-Black.ttf",
    )
    val fonts = (1..9).map { FontWeight(it * 100) }.flatMap { weight ->
        val file = staticWeights[weight]?.let(roboto::get) ?: regular
        listOf(FontStyle.Normal, FontStyle.Italic).map { style ->
            Font(
                file, weight, style,
                FontVariation.Settings(FontVariation.weight(weight.weight), FontVariation.italic(if (style == FontStyle.Italic) 1f else 0f)),
            )
        }
    }
    FontFamily(fonts)
}.getOrNull()

@Composable
internal actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun localTimeZoneOffsetMinutes(epochMillis: Long): Int =
    TimeZone.getDefault().getOffset(epochMillis) / 60_000
