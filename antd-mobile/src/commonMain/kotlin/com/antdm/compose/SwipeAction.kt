package com.antdm.compose

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.roundToInt

enum class SwipeActionSide { Closed, Left, Right }

data class SwipeActionButton(
    val text: String,
    val backgroundColor: Color,
    val color: Color = Color.White,
    val disabled: Boolean = false,
    val onPress: suspend () -> Unit = {},
)

@Stable
class SwipeActionState {
    internal val draggable = AnchoredDraggableState(SwipeActionSide.Closed)
    val side: SwipeActionSide get() = draggable.settledValue

    suspend fun openLeft() = open(SwipeActionSide.Left)
    suspend fun openRight() = open(SwipeActionSide.Right)
    suspend fun close() = open(SwipeActionSide.Closed)

    private suspend fun open(side: SwipeActionSide) {
        if (draggable.anchors.positionOf(side).isFinite()) draggable.animateTo(side)
    }
}

@Composable
fun rememberSwipeActionState(): SwipeActionState = remember { SwipeActionState() }

private class SwipeGroup {
    class Entry(val close: () -> Unit) {
        var bounds: Rect = Rect.Zero
        var open = false
    }
    val entries = mutableListOf<Entry>()
}

private val LocalSwipeGroup = staticCompositionLocalOf<SwipeGroup?> { null }

/** Parent hit region for rows with [SwipeAction.closeOnTouchOutside]. */
@Composable
fun SwipeActionGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val group = remember { SwipeGroup() }
    var origin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    CompositionLocalProvider(LocalSwipeGroup provides group) {
        Box(
            modifier.onGloballyPositioned { origin = it.boundsInRoot().topLeft }.pointerInput(group) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val point = down.position + origin
                    group.entries.filter { it.open && !it.bounds.contains(point) }.forEach { it.close() }
                }
            },
        ) { content() }
    }
}

private class SwipeOvershoot(
    private val leftEnabled: Boolean,
    private val rightEnabled: Boolean,
) : OverscrollEffect {
    override val node = object : Modifier.Node() {}
    var offset by mutableFloatStateOf(0f)
        private set
    private var gestureVersion = 0
    override val isInProgress: Boolean get() = offset != 0f

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        if (source != NestedScrollSource.UserInput || delta.x == 0f) return performScroll(delta)
        gestureVersion++
        val released = if (delta.x * offset < 0f) sign(delta.x) * minOf(abs(delta.x), abs(offset)) else 0f
        offset += released
        val motion = delta - Offset(released, 0f)
        val consumed = performScroll(motion)
        val excess = motion.x - consumed.x
        val overshoot = if (excess > 0f && leftEnabled || excess < 0f && rightEnabled) excess else 0f
        offset += overshoot
        return consumed + Offset(released + overshoot, 0f)
    }

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        val version = gestureVersion
        coroutineScope {
            if (offset != 0f) launch {
                AnimationState(offset).animateTo(0f, spring(dampingRatio = 0.9f, stiffness = 200f)) {
                    if (version == gestureVersion) offset = value else cancelAnimation()
                }
            }
            performFling(velocity)
        }
    }
}

/** Reveals actions when the row is swiped to either side. */
@Composable
fun SwipeAction(
    modifier: Modifier = Modifier,
    left: kotlin.collections.List<SwipeActionButton> = emptyList(),
    right: kotlin.collections.List<SwipeActionButton> = emptyList(),
    state: SwipeActionState = rememberSwipeActionState(),
    enabled: Boolean = true,
    closeOnAction: Boolean = true,
    closeOnTouchOutside: Boolean = true,
    onSwipeableOpen: (SwipeActionSide) -> Unit = {},
    onSwipeableClose: (SwipeActionSide) -> Unit = {},
    onActionError: (Throwable) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val group = LocalSwipeGroup.current
    val scope = rememberCoroutineScope()
    val entry = remember(state) { SwipeGroup.Entry { scope.launch { state.close() } } }
    DisposableEffect(group, entry, closeOnTouchOutside) {
        if (closeOnTouchOutside) group?.entries?.add(entry)
        onDispose { group?.entries?.remove(entry) }
    }
    val onOpen by rememberUpdatedState(onSwipeableOpen)
    val onClose by rememberUpdatedState(onSwipeableClose)
    var previous by remember { mutableStateOf(SwipeActionSide.Closed) }
    LaunchedEffect(state.side) {
        val side = state.side
        entry.open = side != SwipeActionSide.Closed
        if (previous != side) {
            val was = previous
            previous = side
            if (side != SwipeActionSide.Closed) onOpen(side)
            if (was != SwipeActionSide.Closed) onClose(was)
        }
    }
    var leftWidth by remember { mutableIntStateOf(0) }
    var rightWidth by remember { mutableIntStateOf(0) }
    LaunchedEffect(state, leftWidth, rightWidth, left.isNotEmpty(), right.isNotEmpty()) {
        state.draggable.updateAnchors(DraggableAnchors {
            SwipeActionSide.Closed at 0f
            if (left.isNotEmpty() && leftWidth > 0) SwipeActionSide.Left at leftWidth.toFloat()
            if (right.isNotEmpty() && rightWidth > 0) SwipeActionSide.Right at -rightWidth.toFloat()
        })
    }
    val overshoot = remember(left.isNotEmpty(), right.isNotEmpty()) {
        SwipeOvershoot(left.isNotEmpty(), right.isNotEmpty())
    }
    val offset = state.draggable.offset.takeIf { it.isFinite() } ?: 0f
    var acting by remember { mutableStateOf(false) }
    val theme = AntTheme.current

    @Composable
    fun actions(buttons: kotlin.collections.List<SwipeActionButton>, modifier: Modifier, leading: Boolean, progress: Float) {
        val widths = remember(buttons.size) { mutableStateMapOf<Int, Int>() }
        Row(modifier) {
            buttons.forEachIndexed { index, button ->
                val width = widths[index] ?: 0
                val hiddenOffset = if (leading) -width else (index until buttons.size).sumOf { widths[it] ?: 0 }
                Box(
                    Modifier.fillMaxHeight().onSizeChanged { widths[index] = it.width }
                        .absoluteOffset { IntOffset((hiddenOffset * (1f - progress)).roundToInt(), 0) }
                        .background(button.backgroundColor)
                        .clickable(
                            enabled = progress > 0f && !button.disabled && !acting,
                            role = Role.Button, interactionSource = null, indication = null,
                        ) {
                            acting = true
                            if (closeOnAction) scope.launch { state.close() }
                            scope.launch {
                                try {
                                    button.onPress()
                                } catch (canceled: kotlinx.coroutines.CancellationException) {
                                    throw canceled
                                } catch (failure: Exception) {
                                    onActionError(failure)
                                } finally {
                                    acting = false
                                }
                            }
                        }.padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(button.text, style = TextStyle(color = button.color, fontSize = 17.sp)) }
            }
        }
    }

    Box(
        modifier.fillMaxWidth().clipToBounds().onGloballyPositioned { entry.bounds = it.boundsInRoot() }
            .anchoredDraggable(
                state = state.draggable, orientation = Orientation.Horizontal, reverseDirection = false,
                enabled = enabled && !acting && (left.isNotEmpty() || right.isNotEmpty()),
                overscrollEffect = overshoot,
            )
            .semantics {
                if (enabled) customActions = buildList {
                    if (left.isNotEmpty() && offset == 0f) add(CustomAccessibilityAction("Show left actions") {
                        scope.launch { state.openLeft() }; true
                    })
                    if (right.isNotEmpty() && offset == 0f) add(CustomAccessibilityAction("Show right actions") {
                        scope.launch { state.openRight() }; true
                    })
                    if (offset != 0f) add(CustomAccessibilityAction("Close actions") {
                        scope.launch { state.close() }; true
                    })
                }
            },
    ) {
        if (left.isNotEmpty()) {
            Box(Modifier.matchParentSize()) {
                actions(left, Modifier.align(AbsoluteAlignment.CenterLeft).onSizeChanged { leftWidth = it.width }, leading = true, progress = if (leftWidth > 0) (offset / leftWidth).coerceIn(0f, 1f) else 0f)
            }
        }
        if (right.isNotEmpty()) {
            Box(Modifier.matchParentSize()) {
                actions(right, Modifier.align(AbsoluteAlignment.CenterRight).onSizeChanged { rightWidth = it.width }, leading = false, progress = if (rightWidth > 0) (-offset / rightWidth).coerceIn(0f, 1f) else 0f)
            }
        }
        Box(
            Modifier.fillMaxWidth().absoluteOffset { IntOffset((offset + overshoot.offset).roundToInt(), 0) }.background(theme.fillBase)
        ) {
            content()
            if (offset != 0f) {
                Box(Modifier.matchParentSize().clickable(interactionSource = null, indication = null) {
                    scope.launch { state.close() }
                })
            }
        }
    }
}
