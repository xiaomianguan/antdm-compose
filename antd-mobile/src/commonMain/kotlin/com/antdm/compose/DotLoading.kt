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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import com.antdm.compose.theme.AntTheme
import kotlin.math.roundToInt

/**
 * Three staggered dots sized to the current text style unless [height] is supplied.
 * Pass [Color.Unspecified] to inherit the current text color.
 */
@Composable
fun DotLoading(
    modifier: Modifier = Modifier,
    color: Color = AntTheme.current.colorTextCaption,
    height: Dp = with(LocalDensity.current) {
        val fontSize = currentTextStyle().fontSize
        (if (fontSize.isSp) fontSize else AntTheme.current.fontSizeBase).toDp()
    },
) {
    val fill = if (color == Color.Unspecified) currentTextStyle().color else color
    val transition = rememberInfiniteTransition(label = "DotLoading")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "cycle",
    )
    Canvas(
        modifier.size(width = height * 2.5f, height = height).layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val baseline = (placeable.height * 0.875f).roundToInt()
            layout(placeable.width, placeable.height, mapOf(FirstBaseline to baseline)) {
                placeable.place(0, 0)
            }
        },
    ) {
        val scale = minOf(size.width / 100f, size.height / 40f)
        val origin = center - Offset(50f * scale, 20f * scale)
        repeat(3) { index ->
            val t = (phase.value + 1f - index * 0.1f) % 1f
            val top = when {
                t < 0.1f -> lerp(16f, 6f, t / 0.1f)
                t < 0.3f -> lerp(6f, 26f, (t - 0.1f) / 0.2f)
                t < 0.4f -> lerp(26f, 16f, (t - 0.3f) / 0.1f)
                else -> 16f
            }
            drawRoundRect(
                fill, origin + Offset((20 + index * 26) * scale, top * scale), Size(8 * scale, 8 * scale),
                CornerRadius(2 * scale),
            )
        }
    }
}
