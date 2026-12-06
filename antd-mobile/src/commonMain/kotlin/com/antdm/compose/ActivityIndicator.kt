package com.antdm.compose

import com.antdm.compose.theme.AntPalette
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.antdm.compose.theme.AntTheme

/** RN `ActivityIndicator` sizes: `small` = 20dp, `large` = 36dp, or any explicit size. */
sealed class IndicatorSize(val dp: Dp) {
    data object Small : IndicatorSize(20.dp)
    data object Large : IndicatorSize(36.dp)
    class Custom(size: Dp) : IndicatorSize(size)
}

private val Gray = AntPalette.gray[6]

/**
 * The platform spinner behind RN `<ActivityIndicator>` (Android `ProgressBar`, Material
 * indeterminate drawable: 48-unit viewport, radius 19, stroke 4).
 */
@Composable
fun Spinner(color: Color = Gray, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    // Material indeterminate: the arc grows then shrinks every 1333ms while the whole
    // drawable rotates; combined period is 4 cycles (5332ms).
    val cycle = 1333
    val rotation by transition.animateFloat(
        0f, 1080f,
        infiniteRepeatable(tween(cycle * 4, easing = LinearEasing), RepeatMode.Restart),
    )
    val easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val head by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(
            keyframes {
                durationMillis = cycle
                0f at 0 using easing
                1f at cycle / 2
                1f at cycle
            },
        ),
    )
    val tail by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(
            keyframes {
                durationMillis = cycle
                0f at 0
                0f at cycle / 2 using easing
                1f at cycle
            },
        ),
    )
    val offsetIndex by transition.animateFloat(
        0f, 4f,
        infiniteRepeatable(tween(cycle * 4, easing = LinearEasing), RepeatMode.Restart),
    )
    Canvas(modifier.size(size)) {
        val scale = this.size.minDimension / 48f
        val stroke = 4f * scale
        val radius = 19f * scale
        val tl = Offset(center.x - radius, center.y - radius)
        val baseOffset = (offsetIndex.toInt() % 4) * 286f
        val start = tail * 290f
        val sweep = (head - tail) * 290f + 3f
        rotate(rotation + baseOffset) {
            drawArc(
                color = color,
                startAngle = start - 90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = tl,
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Square),
            )
        }
    }
}

/**
 * Port of RN `ActivityIndicator` (antd wrapper). With [toast] it renders a 89×89 dark
 * loading toast centered over the parent (absolutely positioned, like RN).
 */
@Composable
fun ActivityIndicator(
    modifier: Modifier = Modifier,
    animating: Boolean = true,
    toast: Boolean = false,
    color: Color? = null,
    size: IndicatorSize? = null,
    text: String? = null,
) {
    if (!animating) return
    val theme = AntTheme.current
    if (toast) {
        Box(
            modifier.fillMaxSize().zIndex(1999f),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier.size(89.dp).background(theme.toastFill, RoundedCornerShape(theme.radiusMd)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spinner(color ?: Color.White, (size ?: IndicatorSize.Large).dp)
                if (!text.isNullOrEmpty()) {
                    Text(
                        text,
                        Modifier.padding(top = theme.vSpacingSm),
                        style = TextStyle(color = theme.colorTextBaseInverse, fontSize = theme.fontSizeBase),
                    )
                }
            }
        }
    } else {
        Row(modifier, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Spinner(color ?: Gray, (size ?: IndicatorSize.Small).dp)
            if (!text.isNullOrEmpty()) {
                Text(
                    text,
                    Modifier.padding(start = theme.hSpacingMd),
                    style = TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeBase),
                )
            }
        }
    }
}
