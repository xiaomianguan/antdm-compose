package com.antdm.compose.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle

/**
 * React Native's Android `<Text>` keeps `includeFontPadding = true`, which makes every
 * line slightly taller than Compose's default. Matching it is required for pixel parity.
 */
internal expect val RnPlatformTextStyle: PlatformTextStyle?

/**
 * The family the web `--adm-font-family` stack resolves to on this platform, or null for the
 * platform default. The stack names `roboto` before the generic fallback, so Android browsers
 * use Roboto even where the OEM system font differs.
 */
internal expect val WebStackFontFamily: androidx.compose.ui.text.font.FontFamily?

/** Hardware back (Android) — RN's `BackHandler` / `Modal.onRequestClose`. */
@Composable
internal expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

internal expect fun currentTimeMillis(): Long

/** Local time-zone offset in minutes for the given epoch millis. */
internal expect fun localTimeZoneOffsetMinutes(epochMillis: Long): Int

/** Public hardware-back hook (no-op on platforms without one). */
@Composable
fun PlatformBack(enabled: Boolean = true, onBack: () -> Unit) = PlatformBackHandler(enabled, onBack)
