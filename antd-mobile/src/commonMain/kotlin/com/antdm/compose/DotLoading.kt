package com.antdm.compose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.antdm.compose.theme.AntTheme

/** The three staggered dots used by the web loading button. */
@Composable
fun DotLoading(
    modifier: Modifier = Modifier,
    color: Color = AntTheme.current.colorTextCaption,
    height: Dp = 13.dp,
) {
    val transition = rememberInfiniteTransition(label = "DotLoading")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "cycle",
    )
    Canvas(modifier.size(width = height * 2.5f, height = height)) {
        val x = size.width / 100f
        val y = size.height / 40f
        repeat(3) { index ->
            val t = (phase + 1f - index * 0.1f) % 1f
            val top = when {
                t < 0.1f -> lerp(16f, 6f, t / 0.1f)
                t < 0.3f -> lerp(6f, 26f, (t - 0.1f) / 0.2f)
                t < 0.4f -> lerp(26f, 16f, (t - 0.3f) / 0.1f)
                else -> 16f
            }
            drawRoundRect(
                color, Offset((20 + index * 26) * x, top * y), Size(8 * x, 8 * y),
                CornerRadius(2 * x, 2 * y),
            )
        }
    }
}
