package com.antdm.compose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import kotlin.math.abs

private val LocalSkeletonProgress = staticCompositionLocalOf<State<Float>?> { null }

/** Starts one animation clock for the skeletons inside [content]. */
@Composable
fun SkeletonProvider(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSkeletonProgress provides skeletonProgress(), content = content)
}

@Composable
private fun skeletonProgress(): State<Float> =
    rememberInfiniteTransition(label = "Skeleton").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f))),
        label = "Shimmer",
    )

/** Loading placeholder. Set its size with [modifier]. */
@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    radius: Dp = 0.dp,
    color: Color = AntTheme.current.skeletonBackgroundColor,
    shimmerColor: Color = Color(0x24818181),
    shimmerWidth: Dp = 160.dp,
) {
    val progress = if (animated) LocalSkeletonProgress.current ?: skeletonProgress() else null
    Canvas(
        modifier.fillMaxWidth().clip(RoundedCornerShape(radius)).graphicsLayer {
            alpha = progress?.value?.let { 0.3f + 0.7f * abs(2 * it - 1) } ?: 1f
        },
    ) {
        drawRect(color)
        if (progress != null) {
            val fraction = progress.value
            val width = shimmerWidth.toPx()
            drawRect(
                color = shimmerColor,
                topLeft = Offset((size.width + 2 * width) * fraction - width, 0f),
                size = Size(width, size.height),
                alpha = 1f - abs(2 * fraction - 1),
            )
        }
    }
}

@Composable
fun SkeletonTitle(modifier: Modifier = Modifier, animated: Boolean = false) {
    Skeleton(
        modifier.padding(top = 16.dp, bottom = 8.dp).fillMaxWidth(0.45f).height(32.dp),
        animated = animated,
        radius = AntTheme.current.radiusXs,
    )
}

@Composable
fun SkeletonParagraph(modifier: Modifier = Modifier, lineCount: Int = 3, animated: Boolean = false) {
    val count = lineCount.coerceAtLeast(1)
    Column(modifier.fillMaxWidth()) {
        repeat(count) { index ->
            val last = index == count - 1
            Skeleton(
                Modifier.padding(top = 6.dp, bottom = if (last) 12.dp else 6.dp)
                    .fillMaxWidth(if (last) 0.65f else 1f).height(18.dp),
                animated = animated,
                radius = AntTheme.current.radiusXs,
            )
        }
    }
}
