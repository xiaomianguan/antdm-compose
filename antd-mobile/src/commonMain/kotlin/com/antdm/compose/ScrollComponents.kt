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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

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

enum class PullRefreshStatus { Pulling, CanRelease, Refreshing, Complete }

data class PullRefreshStyle(
    val headHeight: Dp = 40.dp,
    val completeDelayMillis: Long = 500,
    val disabled: Boolean = false,
    val renderStatus: (@Composable (PullRefreshStatus) -> Unit)? = null,
)

/** Refresh gesture wrapper for a vertically scrolling child. */
@Composable
fun PullToRefresh(
    onRefresh: suspend () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Dp = 60.dp,
    content: @Composable () -> Unit,
) = PullToRefresh(onRefresh, modifier, threshold, PullRefreshStyle(), content)

@Composable
fun PullToRefresh(
    onRefresh: suspend () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Dp = 60.dp,
    style: PullRefreshStyle,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thresholdPx = with(density) { threshold.toPx().coerceAtLeast(1f) }
    val headPx = with(density) { style.headHeight.toPx().coerceAtLeast(1f) }
    val refresh by rememberUpdatedState(onRefresh)
    val settings by rememberUpdatedState(style)
    var pull by remember { mutableFloatStateOf(0f) }
    var target by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf(PullRefreshStatus.Pulling) }
    val animated by animateFloatAsState(
        target,
        spring(dampingRatio = 1f, stiffness = 300f, visibilityThreshold = 0.5f),
        label = "Refresh header height",
        finishedListener = { if (it <= 0f) status = PullRefreshStatus.Pulling },
    )
    val connection = remember(thresholdPx, headPx) {
        object : NestedScrollConnection {
            fun updatePull(next: Float) {
                pull = next.coerceAtLeast(0f)
                val limit = headPx * 5f
                target = limit * (1f - 1f / (pull * 0.5f / limit + 1f))
                status = if (target > thresholdPx) PullRefreshStatus.CanRelease else PullRefreshStatus.Pulling
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (pull <= 0f || available.y >= 0f || source != NestedScrollSource.UserInput) return Offset.Zero
                val consumed = available.y.coerceAtLeast(-pull)
                updatePull(pull + consumed)
                return Offset(0f, consumed)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (settings.disabled || source != NestedScrollSource.UserInput || available.y <= 0f ||
                    status == PullRefreshStatus.Refreshing || status == PullRefreshStatus.Complete
                ) return Offset.Zero
                updatePull(pull + available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull <= 0f) return Velocity.Zero
                pull = 0f
                if (status == PullRefreshStatus.CanRelease && !settings.disabled) {
                    status = PullRefreshStatus.Refreshing
                    target = headPx
                    scope.launch {
                        try {
                            refresh()
                            status = PullRefreshStatus.Complete
                            delay(settings.completeDelayMillis.coerceAtLeast(0))
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            // Failed refreshes collapse the header without showing success.
                        } finally {
                            target = 0f
                        }
                    }
                } else target = 0f
                return Velocity(0f, available.y)
            }
        }
    }
    Box(modifier.nestedScroll(connection).clipToBounds()) {
        Box(Modifier.fillMaxSize().offset { IntOffset(0, animated.roundToInt().coerceAtLeast(0)) }) { content() }
        if (animated > 0f) {
            Box(Modifier.fillMaxWidth().height(with(density) { animated.toDp() }).clipToBounds()) {
                Box(
                    Modifier.fillMaxWidth().wrapContentHeight(Alignment.Bottom, unbounded = true)
                        .height(style.headHeight).align(Alignment.BottomCenter),
                    contentAlignment = Alignment.Center,
                ) {
                    if (style.renderStatus != null) style.renderStatus.invoke(status)
                    else {
                        val zh = com.antdm.compose.locale.AntLocale.current.locale.startsWith("zh")
                        Text(when (status) {
                            PullRefreshStatus.Pulling -> if (zh) "下拉刷新" else "Pull to refresh"
                            PullRefreshStatus.CanRelease -> if (zh) "释放立即刷新" else "Release to refresh"
                            PullRefreshStatus.Refreshing -> if (zh) "加载中..." else "Loading..."
                            PullRefreshStatus.Complete -> if (zh) "刷新成功" else "Refreshed"
                        }, style = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = AntTheme.current.colorTextCaption),
                            maxLines = 1)
                    }
                }
            }
        }
    }
}
