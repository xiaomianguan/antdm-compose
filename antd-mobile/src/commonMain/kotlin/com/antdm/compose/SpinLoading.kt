package com.antdm.compose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import kotlin.math.PI
import kotlin.math.abs

/** The web-style rotating loading arc. */
@Composable
fun SpinLoading(
    modifier: Modifier = Modifier,
    color: Color = AntTheme.current.colorTextCaption,
    size: Dp = 32.dp,
) {
    val phase = rememberInfiniteTransition(label = "SpinLoading").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "Spinner cycle",
    )
    Canvas(modifier.size(size)) {
        // Three rotations fit into one forward and reverse dash cycle.
        val cycle = phase.value
        val rotation = (cycle * 3f % 1f) * 360f
        val dashOffset = 80f - (1f - abs(2f * cycle - 1f)) * 50f
        val scale = this.size.minDimension / 32
        val radius = 15 * scale
        val inset = Offset(radius, radius)
        clipRect {
            drawArc(
                color, rotation, 360f * (1f - dashOffset / (30f * PI.toFloat())), false,
                center - inset, Size(radius * 2, radius * 2),
                style = Stroke(2 * scale, cap = StrokeCap.Square),
            )
        }
    }
}
