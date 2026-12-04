package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

private enum class Edge { Top, Bottom, Left, Right }
private enum class Cross { Start, Center, End }

enum class BubblePlacement(val label: String) {
    Auto("auto"), TopStart("top-start"), Top("top"), TopEnd("top-end"),
    RightStart("right-start"), Right("right"), RightEnd("right-end"),
    BottomEnd("bottom-end"), Bottom("bottom"), BottomStart("bottom-start"),
    LeftEnd("left-end"), Left("left"), LeftStart("left-start"),
}

enum class TooltipMode { Light, Dark }

@Stable
class TooltipState(initiallyVisible: Boolean = false) {
    var isVisible by mutableStateOf(initiallyVisible)
        private set

    fun show() { isVisible = true }
    fun hide() { isVisible = false }
}

@Composable
fun rememberTooltipState(initiallyVisible: Boolean = false): TooltipState =
    remember { TooltipState(initiallyVisible) }

@Composable
fun Tooltip(
    content: String,
    modifier: Modifier = Modifier,
    visible: Boolean? = null,
    defaultVisible: Boolean = false,
    placement: BubblePlacement = BubblePlacement.Top,
    mode: TooltipMode = TooltipMode.Light,
    onVisibleChange: (Boolean) -> Unit = {},
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) = Tooltip(
    modifier, visible, defaultVisible, placement = placement, mode = mode, onVisibleChange = onVisibleChange,
    content = { Text(content) }, trigger = trigger,
)

@Composable
fun Tooltip(
    modifier: Modifier = Modifier,
    visible: Boolean? = null,
    defaultVisible: Boolean = false,
    state: TooltipState = rememberTooltipState(defaultVisible),
    placement: BubblePlacement = BubblePlacement.Top,
    mode: TooltipMode = TooltipMode.Light,
    arrowColor: Color? = null,
    crossOffset: IntOffset = IntOffset.Zero,
    onVisibleChange: (Boolean) -> Unit = {},
    content: @Composable () -> Unit,
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) {
    val theme = AntTheme.current
    val dark = mode == TooltipMode.Dark
    val bg = if (dark) theme.tooltipDark else theme.fillBase
    val shown = visible ?: state.isVisible
    fun change(next: Boolean) {
        if (visible == null) {
            if (next) state.show() else state.hide()
        }
        if (shown != next) onVisibleChange(next)
    }

    Bubble(
        modifier, shown, placement, focusable = false,
        backgroundColor = bg, arrowColor = arrowColor ?: bg,
        arrowSize = theme.tooltipArrowSize, radius = theme.tooltipBorderRadius,
        elevation = 12.dp, crossOffset = crossOffset, onDismiss = { change(false) },
        trigger = { trigger { change(!shown) } },
    ) {
        Box(Modifier.widthIn(min = 32.dp).padding(horizontal = 12.dp, vertical = 8.dp)) {
            ProvideAntTextStyle(TextStyle(color = if (dark) Color.White else theme.colorTextBase), content)
        }
    }
}

data class TooltipAction(
    val text: String,
    val icon: (@Composable () -> Unit)? = null,
    val disabled: Boolean = false,
    val onPress: () -> Unit = {},
)

@Composable
fun TooltipMenu(
    actions: kotlin.collections.List<TooltipAction>,
    modifier: Modifier = Modifier,
    visible: Boolean? = null,
    placement: BubblePlacement = BubblePlacement.Top,
    mode: TooltipMode = TooltipMode.Light,
    maxCount: Int = 5,
    onVisibleChange: (Boolean) -> Unit = {},
    onAction: (TooltipAction) -> Unit = {},
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) {
    val theme = AntTheme.current
    val dark = mode == TooltipMode.Dark
    val bg = if (dark) theme.tooltipDark else theme.fillBase
    var inner by remember { mutableStateOf(false) }
    val shown = visible ?: inner
    fun change(next: Boolean) {
        if (visible == null) inner = next
        if (shown != next) onVisibleChange(next)
    }

    Bubble(
        modifier, shown, placement, backgroundColor = bg, arrowColor = bg,
        radius = theme.tooltipBorderRadius, arrowSize = theme.tooltipArrowSize, elevation = 12.dp,
        onDismiss = { change(false) },
        trigger = { trigger { change(!shown) } },
    ) {
        Column(
            Modifier.padding(horizontal = 12.dp)
                .heightIn(max = theme.listItemHeight * maxCount.coerceAtLeast(1)).verticalScroll(rememberScrollState()),
        ) {
            actions.forEachIndexed { index, action ->
                val foreground = if (dark) Color.White else theme.colorTextBase
                Row(
                    Modifier.heightIn(min = theme.listItemHeight)
                        .sideBorders(theme.borderColorThin, bottom = if (index < actions.lastIndex) hairlineWidth() else 0.dp)
                        .clickable(enabled = !action.disabled, role = Role.Button) {
                            change(false)
                            action.onPress()
                            onAction(action)
                        }.padding(end = theme.hSpacingMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    action.icon?.let { Box(Modifier.padding(end = theme.hSpacingMd)) { it() } }
                    Text(action.text, style = TextStyle(color = if (action.disabled) foreground.copy(alpha = 0.35f) else foreground))
                }
            }
        }
    }
}

/** Anchored web-style popover with a composable body. */
@Composable
fun Popover(
    modifier: Modifier = Modifier,
    visible: Boolean? = null,
    defaultVisible: Boolean = false,
    placement: BubblePlacement = BubblePlacement.Top,
    mode: TooltipMode = TooltipMode.Light,
    onVisibleChange: (Boolean) -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    content: @Composable () -> Unit,
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) = PlainPopover(modifier, visible, defaultVisible, placement, mode, onVisibleChange, contentPadding, false, content, trigger)

@Composable
private fun PlainPopover(
    modifier: Modifier,
    visible: Boolean?,
    defaultVisible: Boolean,
    placement: BubblePlacement,
    mode: TooltipMode,
    onVisibleChange: (Boolean) -> Unit,
    contentPadding: PaddingValues,
    menu: Boolean,
    content: @Composable () -> Unit,
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) {
    val theme = AntTheme.current
    val dark = mode == TooltipMode.Dark
    val surface = if (dark) Color.Black.copy(alpha = if (menu) 0.9f else 0.75f) else theme.fillBase
    var inner by remember { mutableStateOf(defaultVisible) }
    val shown = visible ?: inner
    fun change(next: Boolean) {
        if (visible == null) inner = next
        if (shown != next) onVisibleChange(next)
    }
    Bubble(
        modifier, shown, placement, surface, surface, arrowSize = 8.dp, radius = 8.dp,
        elevation = if (dark) 0.dp else 12.dp, focusable = menu, animationDurationMillis = 0,
        webArrow = true, anchorGap = 4.dp,
        onDismiss = { change(false) }, trigger = { trigger { change(!shown) } },
    ) {
        Box(Modifier.widthIn(min = 32.dp).padding(contentPadding)) {
            ProvideAntTextStyle(
                TextStyle(fontSize = 15.sp, color = if (dark) Color.White else theme.colorTextBase),
                content,
            )
        }
    }
}

@Composable
fun PopoverMenu(
    actions: kotlin.collections.List<TooltipAction>,
    modifier: Modifier = Modifier,
    placement: BubblePlacement = BubblePlacement.Top,
    mode: TooltipMode = TooltipMode.Light,
    maxCount: Int = Int.MAX_VALUE,
    onAction: (TooltipAction) -> Unit = {},
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    val theme = AntTheme.current
    val divider = if (mode == TooltipMode.Dark) Color.White else theme.borderColorBase
    val style = currentTextStyle(TextStyle(fontSize = 15.sp))
    val rowHeight = with(LocalDensity.current) { (style.fontSize.toDp() * 1.4f) + 28.dp }
    val limited = maxCount in 1 until actions.size
    PlainPopover(modifier, visible, false, placement, mode, { visible = it }, PaddingValues(0.dp), true, {
        Column(
            Modifier.widthIn(min = 120.dp).width(IntrinsicSize.Max)
                .then(if (limited) Modifier.heightIn(max = rowHeight * maxCount).verticalScroll(rememberScrollState()) else Modifier),
        ) {
            actions.forEachIndexed { index, action ->
                Row(
                    Modifier.fillMaxWidth().popoverItemPress(enabled = !action.disabled) {
                        visible = false
                        action.onPress()
                        onAction(action)
                    }.padding(start = 20.dp).alpha(if (action.disabled) 0.4f else 1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (action.icon != null) Box(Modifier.padding(end = 8.dp)) { action.icon.invoke() }
                    Text(action.text, Modifier.weight(1f)
                        .sideBorders(divider, top = if (index == 0) 0.dp else 1.dp)
                        .padding(end = 20.dp, top = 14.dp, bottom = 14.dp))
                }
            }
        }
    }, trigger)
}

data class PopoverItem<T>(
    val value: T,
    val disabled: Boolean = false,
    val modifier: Modifier = Modifier,
    val content: @Composable () -> Unit,
)

@Composable
fun <T> Popover(
    items: kotlin.collections.List<PopoverItem<T>>,
    modifier: Modifier = Modifier,
    visible: Boolean? = null,
    defaultVisible: Boolean = false,
    placement: BubblePlacement = BubblePlacement.Auto,
    animationDurationMillis: Int = 300,
    easing: Easing = PopoverOpenEasing,
    onVisibleChange: (Boolean) -> Unit = {},
    onSelect: (T) -> Unit = {},
    renderOverlay: (@Composable (items: @Composable () -> Unit) -> Unit)? = null,
    exitEasing: Easing = PopoverCloseEasing,
    trigger: @Composable (toggle: () -> Unit) -> Unit,
) {
    val theme = AntTheme.current
    var inner by remember { mutableStateOf(defaultVisible) }
    val shown = visible ?: inner
    fun change(next: Boolean) {
        if (visible == null) inner = next
        if (shown != next) onVisibleChange(next)
    }

    Bubble(
        modifier, shown, placement, backgroundColor = theme.fillBase,
        arrowColor = theme.fillBase, radius = theme.radiusSm, arrowSize = 6.dp, elevation = 3.dp,
        animationDurationMillis = animationDurationMillis, easing = easing, exitEasing = exitEasing, scaleFromAnchor = true,
        onDismiss = { change(false) }, trigger = { trigger { change(!shown) } },
    ) {
        val entries: @Composable () -> Unit = {
            Column {
                items.forEachIndexed { index, item ->
                    Box(
                        item.modifier.fillMaxWidth().heightIn(min = 40.dp)
                            .sideBorders(theme.borderColorThin, bottom = if (index < items.lastIndex) hairlineWidth() else 0.dp)
                            .popoverItemPress(enabled = !item.disabled) {
                                change(false)
                                onSelect(item.value)
                            }.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        ProvideAntTextStyle(TextStyle(color = if (item.disabled) theme.colorTextDisabled else theme.colorTextBase), item.content)
                    }
                }
            }
        }
        Box(Modifier.widthIn(min = 88.dp, max = 180.dp).width(IntrinsicSize.Max)) {
            if (renderOverlay != null) renderOverlay(entries)
            else entries()
        }
    }
}

private val PopoverOpenEasing = Easing { fraction ->
    val t = fraction - 1f
    1f + t * t * (2.70158f * t + 1.70158f)
}
private val PopoverCloseEasing = Easing { fraction ->
    if (fraction < 0.5f) 2f * fraction * fraction
    else 1f - 2f * (1f - fraction) * (1f - fraction)
}

@Composable
private fun Bubble(
    modifier: Modifier,
    visible: Boolean,
    placement: BubblePlacement,
    backgroundColor: Color,
    arrowColor: Color,
    arrowSize: Dp,
    radius: Dp,
    elevation: Dp,
    focusable: Boolean = true,
    crossOffset: IntOffset = IntOffset.Zero,
    animationDurationMillis: Int = 150,
    easing: Easing = FastOutSlowInEasing,
    exitEasing: Easing = easing,
    scaleFromAnchor: Boolean = false,
    webArrow: Boolean = false,
    anchorGap: Dp = 0.dp,
    onDismiss: () -> Unit,
    trigger: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val arrowPx = with(density) { arrowSize.roundToPx() }
    val gapPx = with(density) { anchorGap.roundToPx() }
    val provider = remember(placement, arrowPx, crossOffset, gapPx, webArrow) {
        BubblePosition(placement, arrowPx, crossOffset, gapPx, flipOnOverflow = webArrow)
    }
    val arrowPath = remember(webArrow) {
        if (webArrow) PathParser().parsePathString(
            "M0,0 L30,0 L18.07289,14.312538 C16.65863,16.009645 14.13637,16.238942 12.43926,14.824685 C12.25341,14.669808 12.08199,14.49839 11.92711,14.312538 L0,0 Z",
        ).toPath() else null
    }
    val transition = remember { MutableTransitionState(false) }
    transition.targetState = visible
    Box(modifier) {
        if (scaleFromAnchor) {
            var pressed by remember { mutableStateOf(false) }
            val opacity by popoverPressAlpha(pressed)
            Box(
                Modifier.alpha(opacity).pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        pressed = true
                        try {
                            waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        } finally {
                            pressed = false
                        }
                    }
                },
            ) { trigger() }
        } else {
            trigger()
        }
        if (transition.targetState || transition.currentState || !transition.isIdle) {
            Popup(
                popupPositionProvider = provider, onDismissRequest = onDismiss,
                properties = PopupProperties(focusable = focusable, dismissOnClickOutside = true),
            ) {
                val duration = animationDurationMillis.coerceAtLeast(0)
                AnimatedVisibility(
                    transition,
                    enter = if (scaleFromAnchor) EnterTransition.None else fadeIn(tween(duration, easing = easing)),
                    exit = if (scaleFromAnchor) ExitTransition.None else fadeOut(tween(duration, easing = exitEasing)),
                ) {
                    val motion = if (scaleFromAnchor) {
                        val scale by this.transition.animateFloat(
                            transitionSpec = { tween(duration, easing = if (targetState == EnterExitState.Visible) easing else exitEasing) },
                            label = "Popover anchor scale",
                        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
                        Modifier.graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            val cross = provider.arrowCross.toFloat()
                            transformOrigin = when (provider.side) {
                                Edge.Top -> TransformOrigin((cross / size.width.coerceAtLeast(1f)).coerceIn(0f, 1f), 1f)
                                Edge.Bottom -> TransformOrigin((cross / size.width.coerceAtLeast(1f)).coerceIn(0f, 1f), 0f)
                                Edge.Left -> TransformOrigin(1f, (cross / size.height.coerceAtLeast(1f)).coerceIn(0f, 1f))
                                Edge.Right -> TransformOrigin(0f, (cross / size.height.coerceAtLeast(1f)).coerceIn(0f, 1f))
                            }
                        }
                    } else Modifier
                    val shape = RoundedCornerShape(radius)
                    Box(
                        motion.drawBehind {
                            val arrow = arrowSize.toPx()
                            val side = provider.side
                            val vertical = side == Edge.Top || side == Edge.Bottom
                            val limit = if (vertical) size.width else size.height
                            val inset = (arrow * 2).coerceAtMost(limit / 2)
                            val cross = provider.arrowCross.toFloat().coerceIn(inset, limit - inset)
                            val edge = when (side) {
                                Edge.Top -> size.height - arrow
                                Edge.Bottom -> arrow
                                Edge.Left -> size.width - arrow
                                Edge.Right -> arrow
                            }
                            if (arrowPath != null) {
                                val rotation = when (side) {
                                    Edge.Top -> 0f
                                    Edge.Bottom -> 180f
                                    Edge.Left -> -90f
                                    Edge.Right -> 90f
                                }
                                withTransform({
                                    translate(if (vertical) cross else edge, if (vertical) edge else cross)
                                    rotate(rotation, Offset.Zero)
                                    scale(arrow / 16f, arrow / 16f, Offset.Zero)
                                    translate(-15f, 0f)
                                }) { drawPath(arrowPath, arrowColor) }
                                return@drawBehind
                            }
                            val point = when (side) {
                                Edge.Top -> Offset(cross, size.height)
                                Edge.Bottom -> Offset(cross, 0f)
                                Edge.Left -> Offset(size.width, cross)
                                Edge.Right -> Offset(0f, cross)
                            }
                            val first = if (vertical) Offset(cross - arrow, edge) else Offset(edge, cross - arrow)
                            val second = if (vertical) Offset(cross + arrow, edge) else Offset(edge, cross + arrow)
                            drawPath(Path().apply {
                                moveTo(first.x, first.y)
                                lineTo(point.x, point.y)
                                lineTo(second.x, second.y)
                                close()
                            }, color = arrowColor)
                        }.padding(arrowSize),
                    ) {
                        Box(Modifier.shadow(elevation, shape).background(backgroundColor, shape)) { content() }
                    }
                }
            }
        }
    }
}

@Composable
private fun popoverPressAlpha(pressed: Boolean) =
    animateFloatAsState(if (pressed) 0.75f else 1f, tween(if (pressed) 0 else 250))

@Composable
private fun Modifier.popoverItemPress(enabled: Boolean, onPress: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val opacity by popoverPressAlpha(pressed)
    return alpha(opacity).clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onPress)
}

private class BubblePosition(
    private val placement: BubblePlacement,
    private val arrow: Int,
    private val offset: IntOffset,
    private val gap: Int,
    private val flipOnOverflow: Boolean,
) : PopupPositionProvider {
    var side by mutableStateOf(Edge.Top)
        private set
    var arrowCross by mutableStateOf(0)
        private set

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val width = popupContentSize.width
        val height = popupContentSize.height
        val anchor = anchorBounds
        val preferred = when (placement) {
            BubblePlacement.Top, BubblePlacement.TopStart, BubblePlacement.TopEnd -> Edge.Top
            BubblePlacement.Bottom, BubblePlacement.BottomStart, BubblePlacement.BottomEnd -> Edge.Bottom
            BubblePlacement.Left, BubblePlacement.LeftStart, BubblePlacement.LeftEnd -> Edge.Left
            BubblePlacement.Right, BubblePlacement.RightStart, BubblePlacement.RightEnd -> Edge.Right
            BubblePlacement.Auto -> when {
                anchor.bottom + height <= windowSize.height -> Edge.Bottom
                anchor.top >= height -> Edge.Top
                anchor.right + width <= windowSize.width -> Edge.Right
                anchor.left >= width -> Edge.Left
                else -> if (windowSize.height - anchor.bottom > anchor.top) Edge.Bottom else Edge.Top
            }
        }
        val edge = if (flipOnOverflow && placement != BubblePlacement.Auto) {
            val (available, oppositeAvailable) = when (preferred) {
                Edge.Top -> anchor.top to (windowSize.height - anchor.bottom)
                Edge.Bottom -> (windowSize.height - anchor.bottom) to anchor.top
                Edge.Left -> anchor.left to (windowSize.width - anchor.right)
                Edge.Right -> (windowSize.width - anchor.right) to anchor.left
            }
            val depth = when (preferred) {
                Edge.Top, Edge.Bottom -> height
                Edge.Left, Edge.Right -> width
            }
            if (depth - arrow + gap > available && oppositeAvailable > available) {
                when (preferred) {
                    Edge.Top -> Edge.Bottom
                    Edge.Bottom -> Edge.Top
                    Edge.Left -> Edge.Right
                    Edge.Right -> Edge.Left
                }
            } else preferred
        } else preferred
        val cross = when (placement) {
            BubblePlacement.TopStart, BubblePlacement.BottomStart, BubblePlacement.LeftStart, BubblePlacement.RightStart -> Cross.Start
            BubblePlacement.TopEnd, BubblePlacement.BottomEnd, BubblePlacement.LeftEnd, BubblePlacement.RightEnd -> Cross.End
            else -> Cross.Center
        }
        val horizontalCross = if (layoutDirection == LayoutDirection.Rtl && cross != Cross.Center) {
            if (cross == Cross.Start) Cross.End else Cross.Start
        } else cross
        val centerX = (anchor.left + anchor.right) / 2
        val centerY = (anchor.top + anchor.bottom) / 2
        val x = when (edge) {
            Edge.Left -> anchor.left - width - gap
            Edge.Right -> anchor.right + gap
            else -> when (horizontalCross) {
                Cross.Start -> anchor.left - arrow
                Cross.Center -> centerX - width / 2
                Cross.End -> anchor.right - width + arrow
            }
        }
        val y = when (edge) {
            Edge.Top -> anchor.top - height - gap
            Edge.Bottom -> anchor.bottom + gap
            else -> when (cross) {
                Cross.Start -> anchor.top - arrow
                Cross.Center -> centerY - height / 2
                Cross.End -> anchor.bottom - height + arrow
            }
        }
        val left = (x + offset.x).coerceIn(0, (windowSize.width - width).coerceAtLeast(0))
        val top = (y + offset.y).coerceIn(0, (windowSize.height - height).coerceAtLeast(0))
        side = edge
        arrowCross = if (edge == Edge.Top || edge == Edge.Bottom) centerX - left else centerY - top
        return IntOffset(left, top)
    }
}
