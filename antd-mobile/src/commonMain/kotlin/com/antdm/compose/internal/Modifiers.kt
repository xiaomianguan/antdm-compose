package com.antdm.compose.internal

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** `StyleSheet.hairlineWidth`: exactly one physical pixel. */
@Composable
@ReadOnlyComposable
fun hairlineWidth(): Dp = (1f / LocalDensity.current.density).dp

/**
 * RN per-side borders (`borderTopWidth`, …). Like RN, the border occupies layout space,
 * so content is inset by the border widths.
 */
fun Modifier.sideBorders(
    color: Color,
    top: Dp = 0.dp,
    end: Dp = 0.dp,
    bottom: Dp = 0.dp,
    start: Dp = 0.dp,
): Modifier = this
    .drawBehind {
        val t = top.toPx(); val e = end.toPx(); val b = bottom.toPx(); val s = start.toPx()
        val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        val l = if (rtl) e else s
        val r = if (rtl) s else e
        if (t > 0f) drawRect(color, Offset.Zero, Size(size.width, t))
        if (b > 0f) drawRect(color, Offset(0f, size.height - b), Size(size.width, b))
        if (l > 0f) drawRect(color, Offset.Zero, Size(l, size.height))
        if (r > 0f) drawRect(color, Offset(size.width - r, 0f), Size(r, size.height))
    }
    .padding(start = start, top = top, end = end, bottom = bottom)

/** Like [sideBorders] but drawn as an overlay that takes no layout space (RN absolute hairlines). */
fun Modifier.overlayLines(
    color: Color,
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
): Modifier = this.drawBehind {
    val t = top.toPx(); val b = bottom.toPx()
    if (t > 0f) drawRect(color, Offset.Zero, Size(size.width, t))
    if (b > 0f) drawRect(color, Offset(0f, size.height - b), Size(size.width, b))
}

/**
 * RN `Pressable`/`Touchable*` semantics without ripple: press state is exposed through
 * the returned [State] so components can draw their own RN-style feedback.
 */
class PressState internal constructor(val interactionSource: MutableInteractionSource) {
    var pressed by mutableStateOf(false)
        internal set
}

@Composable
fun rememberPressState(
    onPressIn: (() -> Unit)? = null,
    onPressOut: (() -> Unit)? = null,
): PressState {
    val source = remember { MutableInteractionSource() }
    val state = remember(source) { PressState(source) }
    val pressIn by rememberUpdatedState(onPressIn)
    val pressOut by rememberUpdatedState(onPressOut)
    LaunchedEffect(source) {
        var active = 0
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    active++
                    state.pressed = true
                    pressIn?.invoke()
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    active = (active - 1).coerceAtLeast(0)
                    if (active == 0) {
                        state.pressed = false
                        pressOut?.invoke()
                    }
                }
            }
        }
    }
    return state
}

/** Clickable without any platform indication; feedback is drawn by the caller via [PressState]. */
fun Modifier.rnPressable(
    state: PressState,
    enabled: Boolean = true,
    onLongPress: (() -> Unit)? = null,
    onPress: () -> Unit,
): Modifier = this.combinedClickable(
    interactionSource = state.interactionSource,
    indication = null,
    enabled = enabled,
    onLongClick = onLongPress,
    onClick = onPress,
)
