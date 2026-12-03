package com.antdm.compose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme

private val ProgressCircleEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

/** Circular progress with a clockwise fill and optional centered content. */
@Composable
fun ProgressCircle(
    percent: Float = 0f,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    trackWidth: Dp = 3.dp,
    trackColor: Color = AntTheme.current.borderColorBase,
    fillColor: Color = AntTheme.current.brandPrimary,
    content: (@Composable () -> Unit)? = null,
) {
    val value = if (percent.isNaN()) 0f else percent.coerceIn(0f, 100f)
    val sweep by animateFloatAsState(value * 3.6f, tween(350, easing = ProgressCircleEasing), label = "Progress circle")
    Box(
        modifier.size(size).semantics { progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..100f) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val diameter = this.size.minDimension
            val thickness = trackWidth.toPx().coerceIn(0f, diameter)
            if (thickness == 0f) return@Canvas
            val radius = (diameter - thickness) / 2
            val topLeft = center - Offset(radius, radius)
            val arcSize = Size(radius * 2, radius * 2)
            drawCircle(trackColor, radius, style = Stroke(thickness))
            when {
                sweep >= 360f -> drawCircle(fillColor, radius, style = Stroke(thickness))
                sweep > 0f -> drawArc(
                    fillColor, -90f, sweep, false, topLeft, arcSize,
                    style = Stroke(thickness, cap = StrokeCap.Round),
                )
            }
        }
        content?.invoke()
    }
}
