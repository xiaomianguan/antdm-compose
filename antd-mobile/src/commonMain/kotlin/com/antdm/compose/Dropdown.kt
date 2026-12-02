package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

data class DropdownItem(
    val key: String,
    val title: String,
    val arrow: (@Composable () -> Unit)? = null,
    val highlight: Boolean = false,
    val content: @Composable (close: () -> Unit) -> Unit,
)

@Stable
class DropdownState internal constructor() {
    var activeKey by mutableStateOf<String?>(null)
        internal set

    fun close() { activeKey = null }
}

@Composable
fun rememberDropdownState(): DropdownState = remember { DropdownState() }

/** Drop-down panels attached to a row of filter triggers. */
@Composable
fun Dropdown(
    items: kotlin.collections.List<DropdownItem>,
    modifier: Modifier = Modifier,
    closeOnMaskClick: Boolean = true,
    closeOnClickAway: Boolean = false,
    state: DropdownState = rememberDropdownState(),
    arrow: (@Composable () -> Unit)? = LocalAntIcons.current.dropdownArrow,
    onChange: (String?) -> Unit = {},
) {
    var topEdge by remember { mutableFloatStateOf(0f) }
    var bottomEdge by remember { mutableFloatStateOf(0f) }
    val opened = items.find { it.key == state.activeKey }
    var lastOpened by remember { mutableStateOf<DropdownItem?>(null) }
    SideEffect { if (opened != null) lastOpened = opened }
    val currentChange by rememberUpdatedState(onChange)
    LaunchedEffect(state) {
        var previous = state.activeKey
        snapshotFlow { state.activeKey }.collect { next ->
            if (next != previous) currentChange(next)
            previous = next
        }
    }

    val panelTransition = remember { MutableTransitionState(false) }
    val maskTransition = remember { MutableTransitionState(false) }
    panelTransition.targetState = opened != null
    maskTransition.targetState = opened != null
    val rendered = opened ?: lastOpened
    val theme = AntTheme.current

    val portal = LocalPortalHost.current
    val observing = closeOnClickAway && opened != null
    DisposableEffect(portal, state, observing) {
        val observer: (Offset) -> Unit = { position ->
            if (position.y < topEdge) state.close()
        }
        if (observing) portal?.tapObservers?.add(observer)
        onDispose { portal?.tapObservers?.remove(observer) }
    }

    Row(
        modifier.fillMaxWidth().background(theme.fillBase)
            .sideBorders(if (opened == null) Color.Transparent else theme.borderColorBase, bottom = 1.dp)
            .onGloballyPositioned {
                topEdge = it.positionInRoot().y
                bottomEdge = topEdge + it.size.height
            },
    ) {
        for (item in items) {
            val active = opened?.key == item.key
            val angle by animateFloatAsState(if (active) -180f else 0f, tween(200), label = "Dropdown arrow")
            Row(
                Modifier.weight(1f).clickable(role = Role.Button) {
                    state.activeKey = if (active) null else item.key
                }.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    item.title, Modifier.weight(1f, fill = false),
                    style = TextStyle(color = if (item.highlight) theme.brandPrimary else theme.colorTextBase, fontSize = 13.sp),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Box(Modifier.rotate(angle), contentAlignment = Alignment.Center) {
                    when {
                        item.arrow != null -> item.arrow.invoke()
                        arrow != null -> arrow()
                        else -> Canvas(Modifier.size(9.dp)) {
                            val triangle = Path().apply {
                                moveTo(0f, size.height * 0.3f)
                                lineTo(size.width, size.height * 0.3f)
                                lineTo(size.width / 2f, size.height * 0.8f)
                                close()
                            }
                            drawPath(triangle, theme.colorIconBase)
                        }
                    }
                }
            }
        }
    }

    if (rendered != null && (!panelTransition.isIdle || panelTransition.currentState || panelTransition.targetState)) {
        val bottom = with(LocalDensity.current) { bottomEdge.toDp() }.coerceAtLeast(0.dp)
        Portal {
            PlatformBack(enabled = opened != null, onBack = state::close)
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().padding(top = bottom).clipToBounds()) {
                    AnimatedVisibility(
                        maskTransition,
                        enter = fadeIn(tween(200)),
                        exit = fadeOut(tween(200)),
                    ) {
                        Box(Modifier.fillMaxSize().background(theme.fillMask).pointerInput(closeOnMaskClick, closeOnClickAway, state) {
                            detectTapGestures { if (closeOnMaskClick || closeOnClickAway) state.close() }
                        })
                    }
                    AnimatedVisibility(
                        panelTransition,
                        enter = slideInVertically(tween(200)) { -it },
                        exit = slideOutVertically(tween(200)) { -it },
                    ) {
                        key(rendered.key) {
                            Column(
                                Modifier.fillMaxWidth().background(theme.fillBase)
                                    .pointerInput(Unit) { detectTapGestures {} }
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                rendered.content(state::close)
                            }
                        }
                    }
                }
            }
        }
    }
}
