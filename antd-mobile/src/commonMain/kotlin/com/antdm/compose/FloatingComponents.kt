package com.antdm.compose

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import kotlin.math.abs
import kotlin.math.roundToInt

enum class FloatingBubbleAxis { Horizontal, Vertical, Both, Lock }
enum class FloatingBubbleMagnetic { Horizontal, Vertical }

/** Translation from the initial position. Positive values move right and down. */
data class FloatingBubbleOffset(val x: Dp = 0.dp, val y: Dp = 0.dp)

/** A draggable action within the bounds supplied by the parent. */
@Composable
fun FloatingBubble(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    draggable: Boolean = true,
    size: Dp = 48.dp,
    axis: FloatingBubbleAxis = FloatingBubbleAxis.Vertical,
    magnetic: FloatingBubbleMagnetic? = null,
    initialRight: Dp = 24.dp,
    initialBottom: Dp = 24.dp,
    edgeDistance: Dp = 0.dp,
    offset: FloatingBubbleOffset? = null,
    defaultOffset: FloatingBubbleOffset = FloatingBubbleOffset(),
    onOffsetChange: (FloatingBubbleOffset) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val theme = AntTheme.current
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxX = with(density) { (maxWidth - size).coerceAtLeast(0.dp).toPx() }
        val maxY = with(density) { (maxHeight - size).coerceAtLeast(0.dp).toPx() }
        val gap = with(density) { edgeDistance.toPx().coerceAtLeast(0f) }
        val minX = minOf(gap, maxX / 2)
        val minY = minOf(gap, maxY / 2)
        val right = maxX - minX
        val bottom = maxY - minY
        val origin = with(density) {
            Offset((maxX - initialRight.toPx()).coerceIn(minX, right), (maxY - initialBottom.toPx()).coerceIn(minY, bottom))
        }
        var inner by remember { mutableStateOf(defaultOffset) }
        var dragPosition by remember { mutableStateOf<Offset?>(null) }
        val current = offset ?: inner
        val resting = with(density) {
            Offset((origin.x + current.x.toPx()).coerceIn(minX, right), (origin.y + current.y.toPx()).coerceIn(minY, bottom))
        }
        val animated by animateOffsetAsState(resting, label = "Floating bubble position")
        val latestResting by rememberUpdatedState(resting)
        val controlled by rememberUpdatedState(offset != null)
        val report by rememberUpdatedState(onOffsetChange)

        val drag = if (draggable) Modifier.pointerInput(origin, minX, minY, right, bottom, axis, magnetic) {
            var dragAxis = axis
            fun update(position: Offset) {
                val translation = FloatingBubbleOffset((position.x - origin.x).toDp(), (position.y - origin.y).toDp())
                if (!controlled) inner = translation
                report(translation)
            }
            detectDragGestures(
                onDragStart = {
                    dragAxis = axis
                    dragPosition = latestResting
                },
                onDragCancel = { dragPosition = null },
                onDragEnd = {
                    val point = dragPosition ?: latestResting
                    val destination = when (magnetic) {
                        FloatingBubbleMagnetic.Horizontal -> point.copy(x = if (point.x - minX < right - point.x) minX else right)
                        FloatingBubbleMagnetic.Vertical -> point.copy(y = if (point.y - minY < bottom - point.y) minY else bottom)
                        null -> point
                    }
                    update(destination)
                    dragPosition = null
                },
            ) { pointer, delta ->
                pointer.consume()
                if (dragAxis == FloatingBubbleAxis.Lock) {
                    dragAxis = if (abs(delta.x) >= abs(delta.y)) FloatingBubbleAxis.Horizontal else FloatingBubbleAxis.Vertical
                }
                val from = dragPosition ?: latestResting
                val next = Offset(
                    (from.x + if (dragAxis != FloatingBubbleAxis.Vertical) delta.x else 0f).coerceIn(minX, right),
                    (from.y + if (dragAxis != FloatingBubbleAxis.Horizontal) delta.y else 0f).coerceIn(minY, bottom),
                )
                dragPosition = next
                update(next)
            }
        } else Modifier
        Box(
            Modifier.absoluteOffset {
                val point = if (dragPosition != null) {
                    if (offset != null) resting else dragPosition ?: resting
                } else animated
                IntOffset(point.x.roundToInt(), point.y.roundToInt())
            }.size(size).clip(CircleShape).background(theme.brandPrimary)
                .alpha(if (dragPosition != null) 0.8f else 1f)
                .then(drag).clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

enum class FloatingPanelPlacement { Bottom, Top }

@Stable
class FloatingPanelState internal constructor() {
    internal var requestedHeight by mutableStateOf<Dp?>(null)
        private set
    internal var animate by mutableStateOf(true)
        private set

    fun setHeight(height: Dp, animated: Boolean = true) {
        animate = animated
        requestedHeight = height
    }
}

@Composable
fun rememberFloatingPanelState(): FloatingPanelState = remember { FloatingPanelState() }

/** Resizable panel. Align its modifier to [placement] in a Box.
 * [inertiaFactor] is the projection time in milliseconds. Use zero to snap by distance alone.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingPanel(
    anchors: kotlin.collections.List<Dp>,
    modifier: Modifier = Modifier,
    height: Dp? = null,
    onHeightChange: (Dp) -> Unit = {},
    placement: FloatingPanelPlacement = FloatingPanelPlacement.Bottom,
    state: FloatingPanelState = rememberFloatingPanelState(),
    handleDraggingOfContent: Boolean = true,
    inertiaFactor: Float = 50f,
    content: @Composable ColumnScope.() -> Unit,
) {
    val stops = anchors.filter { it > 0.dp && it.value.isFinite() }.distinct().sorted()
    if (stops.isEmpty()) return
    val minimum = stops.first()
    val maximum = stops.last()
    val resting = (height ?: state.requestedHeight ?: minimum).coerceIn(minimum, maximum)
    var dragged by remember { mutableStateOf<Dp?>(null) }
    val motion = if (dragged == null && state.animate) spring<Dp>(dampingRatio = 0.9f, stiffness = 300f) else snap()
    val animated by animateDpAsState(dragged ?: resting, animationSpec = motion, label = "Floating panel height")
    val shown = dragged ?: animated
    val callback by rememberUpdatedState(onHeightChange)
    val latestShown by rememberUpdatedState(shown)
    val latestControlled by rememberUpdatedState(height != null)
    val density = LocalDensity.current
    LaunchedEffect(Unit) { snapshotFlow { latestShown }.collect { callback(it) } }
    val bottom = placement == FloatingPanelPlacement.Bottom
    val sign = if (bottom) -1 else 1

    var handlePosition by remember { mutableStateOf<Dp?>(null) }

    fun move(delta: Float, resistEdges: Boolean = false): Float = with(density) {
        val from = if (resistEdges) handlePosition ?: latestShown else dragged ?: latestShown
        val raw = from + (delta * sign).toDp()
        val bounded = raw.coerceIn(minimum, maximum)
        if (resistEdges) {
            handlePosition = raw
            val distance = (raw - bounded).value
            val span = (maximum - minimum).value
            // Match the reference rubber band, keeping enough height to grab the handle.
            val resisted = if (span > 0f) distance * 0.15f / (1 + abs(distance) * 0.15f / span) else 0f
            dragged = (bounded + resisted.dp).coerceAtLeast(minOf(minimum, 28.dp))
            delta
        } else {
            if (bounded != from) dragged = bounded
            (bounded - from).toPx() * sign
        }
    }
    fun settle(velocity: Float) {
        val position = dragged ?: return
        handlePosition = null
        val projection = with(density) {
            (velocity * sign * (inertiaFactor.takeIf { it.isFinite() } ?: 0f).coerceAtLeast(0f) / 1000f).toDp()
        }
        val projectedHeight = (position + projection).coerceIn(minimum, maximum)
        val next = stops.minBy { abs((it - projectedHeight).value) }
        if (!latestControlled) state.setHeight(next)
        else callback(next)
        dragged = null
    }

    val latestMove by rememberUpdatedState<(Float, Boolean) -> Float>(::move)
    val latestSettle by rememberUpdatedState<(Float) -> Unit>(::settle)
    val nested = remember(sign, handleDraggingOfContent) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (handleDraggingOfContent && source == NestedScrollSource.UserInput && available.y * sign > 0f) {
                    Offset(0f, latestMove(available.y, false))
                } else Offset.Zero

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (handleDraggingOfContent && source == NestedScrollSource.UserInput && available.y * sign < 0f) {
                    Offset(0f, latestMove(available.y, false))
                } else Offset.Zero

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragged == null) return Velocity.Zero
                latestSettle(available.y)
                return Velocity(0f, available.y)
            }
        }
    }

    val theme = AntTheme.current
    val corners = if (bottom) RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
        else RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
    val handle: @Composable () -> Unit = {
        Box(
            Modifier.fillMaxWidth().height(28.dp).semantics { contentDescription = "Resize panel" }
                .pointerInput(sign, minimum, maximum, state) {
                    val tracker = VelocityTracker()
                    var distance = 0f
                    detectDragGestures(
                        orientationLock = Orientation.Vertical,
                        onDragStart = { down, _, _ ->
                            tracker.resetTracking()
                            distance = 0f
                            tracker.addPosition(down.uptimeMillis, Offset.Zero)
                        },
                        onDragCancel = {
                            handlePosition = null
                            dragged = null
                        },
                        onDragEnd = { up ->
                            tracker.addPosition(up.uptimeMillis, Offset(0f, distance))
                            latestSettle(tracker.calculateVelocity().y)
                        },
                        onDrag = { change, delta ->
                            distance += delta.y
                            tracker.addPosition(change.uptimeMillis, Offset(0f, distance))
                            latestMove(delta.y, true)
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Spacer(Modifier.size(20.dp, 3.dp).background(theme.colorIconBase, CircleShape))
        }
    }
    Column(
        modifier.fillMaxWidth().height(shown).clip(corners).background(theme.fillBase),
    ) {
        if (bottom) handle()
        Column(Modifier.weight(1f).fillMaxWidth().nestedScroll(nested), content = content)
        if (!bottom) handle()
    }
}
