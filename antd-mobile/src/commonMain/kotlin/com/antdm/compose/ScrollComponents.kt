package com.antdm.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

/** Fades the obscured edges of a vertically scrollable region. */
@Composable
fun ScrollMask(
    modifier: Modifier = Modifier,
    color: Color = AntTheme.current.fillBase,
    edge: Dp = 30.dp,
    state: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.scrollEdgeFade(state, color, edge, Orientation.Vertical).verticalScroll(state), content = content)
}

/** Scrollable container with fades at either axis. */
@Composable
fun ScrollMask(
    orientation: Orientation,
    modifier: Modifier = Modifier,
    color: Color = AntTheme.current.fillBase,
    edge: Dp = 30.dp,
    state: ScrollState = rememberScrollState(),
    content: @Composable () -> Unit,
) {
    val container = modifier.scrollEdgeFade(state, color, edge, orientation)
    if (orientation == Orientation.Horizontal) Row(container.horizontalScroll(state)) { content() }
    else Column(container.verticalScroll(state)) { content() }
}

@Composable
internal fun Modifier.scrollEdgeFade(
    state: ScrollState,
    color: Color,
    edge: Dp,
    orientation: Orientation,
): Modifier {
    // React Spring defaults to tension 170 and friction 26, with endpoint clamping.
    val motion = spring<Float>(dampingRatio = 1f, stiffness = 170f, visibilityThreshold = 0.001f)
    val backward = animateFloatAsState(
        if (state.canScrollBackward) 1f else 0f, motion, label = "Scroll mask backward",
    )
    val forward = animateFloatAsState(
        if (state.canScrollForward) 1f else 0f, motion, label = "Scroll mask forward",
    )
    return drawWithContent {
        drawContent()
        val horizontal = orientation == Orientation.Horizontal
        val axisSize = if (horizontal) size.width else size.height
        val extent = edge.toPx().coerceIn(0f, axisSize)
        if (extent <= 0f) return@drawWithContent
        val reverse = horizontal && layoutDirection == LayoutDirection.Rtl
        val leading = if (reverse) forward.value else backward.value
        val trailing = if (reverse) backward.value else forward.value
        fun fade(start: Float, colorAtStart: Boolean, opacity: Float) {
            if (opacity <= 0f) return
            val opaque = color.copy(alpha = color.alpha * opacity.coerceAtMost(1f))
            val transparent = color.copy(alpha = 0f)
            val colors = if (colorAtStart) listOf(opaque, transparent) else listOf(transparent, opaque)
            val brush = if (horizontal) Brush.horizontalGradient(colors, start, start + extent)
                else Brush.verticalGradient(colors, start, start + extent)
            val topLeft = if (horizontal) Offset(start, 0f) else Offset(0f, start)
            val area = if (horizontal) Size(extent, size.height) else Size(size.width, extent)
            drawRect(brush, topLeft, area)
        }
        fade(0f, colorAtStart = true, opacity = leading)
        fade(axisSize - extent, colorAtStart = false, opacity = trailing)
    }
}

/** Refresh gesture wrapper for a vertically scrolling child. */
@Composable
fun PullToRefresh(
    onRefresh: suspend () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Dp = 60.dp,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val thresholdPx = with(LocalDensity.current) { threshold.toPx().coerceAtLeast(1f) }
    val refresh by rememberUpdatedState(onRefresh)
    var distance by remember { mutableFloatStateOf(0f) }
    var loading by remember { mutableStateOf(false) }
    val connection = remember(thresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (distance <= 0f || available.y >= 0f || source != NestedScrollSource.UserInput) return Offset.Zero
                val consumed = available.y.coerceAtLeast(-distance)
                distance += consumed
                return Offset(0f, consumed)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y <= 0f || loading) return Offset.Zero
                distance = (distance + available.y / 2).coerceAtMost(thresholdPx * 1.5f)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (distance <= 0f) return Velocity.Zero
                val shouldRefresh = distance >= thresholdPx && !loading
                distance = 0f
                if (shouldRefresh) {
                    loading = true
                    scope.launch {
                        try {
                            refresh()
                        } finally {
                            loading = false
                        }
                    }
                }
                return Velocity(0f, available.y)
            }
        }
    }
    Column(modifier.nestedScroll(connection)) {
        if (distance > 0f || loading) {
            val size = with(LocalDensity.current) { distance.toDp() }
            Box(Modifier.fillMaxWidth().height(if (loading) 48.dp else size), contentAlignment = Alignment.Center) {
                if (loading) DotLoading() else Text(if (distance >= thresholdPx) "Release to refresh" else "Pull to refresh", maxLines = 1)
            }
        }
        Box(Modifier.weight(1f)) { content() }
    }
}
