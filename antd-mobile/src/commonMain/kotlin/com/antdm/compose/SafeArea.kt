package com.antdm.compose

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt

enum class SafeAreaPosition { Top, Bottom }

/** Reserves the unconsumed inset on the selected screen edge. */
@Composable
fun SafeArea(
    position: SafeAreaPosition,
    modifier: Modifier = Modifier,
    multiple: Float = 1f,
) {
    val density = LocalDensity.current
    val insets = WindowInsets.safeDrawing
    val top = position == SafeAreaPosition.Top
    val side = if (top) WindowInsetsSides.Top else WindowInsetsSides.Bottom
    val selected = if (multiple == 1f) {
        insets.only(side)
    } else {
        val scale = if (multiple.isFinite()) multiple.coerceAtLeast(0f) else 1f
        val edge = if (top) insets.getTop(density) else insets.getBottom(density)
        val pixels = (edge * scale).roundToInt()
        if (top) WindowInsets(top = pixels) else WindowInsets(bottom = pixels)
    }
    Spacer(modifier.fillMaxWidth().windowInsetsPadding(selected))
}
