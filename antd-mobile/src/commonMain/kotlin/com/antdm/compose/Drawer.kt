package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.theme.AntTheme
import kotlin.math.roundToInt

enum class DrawerPosition { Left, Right }

@Stable
class DrawerState(initiallyOpen: Boolean = false) {
    var isOpen by mutableStateOf(initiallyOpen)
        private set

    fun openDrawer() { isOpen = true }
    fun closeDrawer() { isOpen = false }
}

@Composable
fun rememberDrawerState(initiallyOpen: Boolean = false): DrawerState =
    rememberSaveable(saver = Saver(
        save = { it.isOpen },
        restore = { DrawerState(it) },
    )) { DrawerState(initiallyOpen) }

/** Side drawer with edge gestures, scrim dismissal and imperative [DrawerState] controls. */
@Composable
fun Drawer(
    sidebar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    state: DrawerState = rememberDrawerState(),
    open: Boolean? = null,
    position: DrawerPosition = DrawerPosition.Left,
    drawerWidth: Dp = 300.dp,
    drawerBackgroundColor: Color = AntTheme.current.fillBase,
    overlayColor: Color = AntTheme.current.fillMask,
    swipeEnabled: Boolean = true,
    edgeWidth: Dp = 24.dp,
    onOpenChange: (Boolean) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val expanded = open ?: state.isOpen
    val transition = remember { Animatable(if (expanded) 1f else 0f) }
    var dragged by remember { mutableStateOf<Float?>(null) }
    var settleFrom by remember { mutableStateOf<Float?>(null) }
    var release by remember { mutableIntStateOf(0) }
    val progress = dragged ?: settleFrom ?: transition.value
    val latestProgress by rememberUpdatedState(progress)
    LaunchedEffect(expanded, release) {
        settleFrom?.let { transition.snapTo(it) }
        settleFrom = null
        transition.animateTo(if (expanded) 1f else 0f, tween(250))
    }
    val focus = LocalFocusManager.current
    val toggle by rememberUpdatedState<(Boolean) -> Unit> { next ->
        if (next != expanded) {
            if (open == null) {
                if (next) state.openDrawer() else state.closeDrawer()
            } else {
                onOpenChange(next)
            }
        }
    }

    var previous by remember { mutableStateOf(expanded) }
    LaunchedEffect(expanded) {
        if (expanded != previous) {
            previous = expanded
            if (open == null) onOpenChange(expanded)
        }
    }

    PlatformBack(expanded) { toggle(false) }
    BoxWithConstraints(modifier.fillMaxSize().clipToBounds()) {
        val width = drawerWidth.coerceIn(0.dp, maxWidth)
        val widthPx = with(LocalDensity.current) { width.toPx() }.coerceAtLeast(1f)
        val fromLeft = position == DrawerPosition.Left
        val sign = if (fromLeft) 1 else -1
        val drag = if (!swipeEnabled) Modifier else Modifier.pointerInput(expanded, fromLeft, edgeWidth, widthPx) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val edge = edgeWidth.toPx()
                val atEdge = if (fromLeft) down.position.x <= edge else down.position.x >= size.width - edge
                if (!expanded && !atEdge) return@awaitEachGesture
                val start = latestProgress
                var current = start
                val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                    val movement = sign * over
                    if ((expanded && movement < 0) || (!expanded && movement > 0)) {
                        change.consume()
                        current = (start + movement / widthPx).coerceIn(0f, 1f)
                        dragged = current
                    }
                } ?: return@awaitEachGesture
                try {
                    val ended = horizontalDrag(slop.id) { change ->
                        current = (current + sign * change.positionChange().x / widthPx).coerceIn(0f, 1f)
                        dragged = current
                        change.consume()
                    }
                    if (ended) toggle(current >= 0.5f)
                } finally {
                    settleFrom = dragged
                    dragged = null
                    release++
                }
            }
        }
        Box(Modifier.fillMaxSize().then(drag)) {
            content()
            if (expanded || progress > 0f) {
                Box(Modifier.fillMaxSize().background(overlayColor.copy(alpha = overlayColor.alpha * progress))
                    .clickable(interactionSource = null, indication = null) {
                        focus.clearFocus()
                        toggle(false)
                    })
                Box(
                    Modifier.align(if (fromLeft) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight)
                        .offset { IntOffset((sign * widthPx * (progress - 1f)).roundToInt(), 0) }
                        .width(width).fillMaxHeight().background(drawerBackgroundColor)
                        .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
                ) { sidebar() }
            }
        }
    }
}
