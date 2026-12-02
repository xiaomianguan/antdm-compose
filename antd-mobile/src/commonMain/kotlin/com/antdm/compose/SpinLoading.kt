package com.antdm.compose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme

/** The web-style rotating loading arc. */
@Composable
fun SpinLoading(
    modifier: Modifier = Modifier,
    color: Color = AntTheme.current.colorTextCaption,
    size: Dp = 32.dp,
) {
    val transition = rememberInfiniteTransition(label = "SpinLoading")
    val rotation by transition.animateFloat(
        0f, 360f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "Rotation",
    )
    val dashOffset by transition.animateFloat(
        80f, 30f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse), label = "Dash",
    )
    Canvas(modifier.size(size)) {
        val scale = this.size.minDimension / 32
        val radius = 15 * scale
        val inset = Offset(radius, radius)
        drawArc(
            color, rotation, 360f * (1f - dashOffset / 94.24778f), false,
            center - inset, Size(radius * 2, radius * 2),
            style = Stroke(2 * scale, cap = StrokeCap.Square),
        )
    }
}
