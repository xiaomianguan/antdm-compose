package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.theme.AntTheme

internal val CenterPopupMotion = spring<Float>(
    dampingRatio = 0.80687153f,
    stiffness = 166.66667f,
    visibilityThreshold = 0.01f,
)
internal val CenterPopupMaskMotion = spring<Float>(
    dampingRatio = 0.9486833f,
    stiffness = 250f,
    visibilityThreshold = 0.01f,
)

private const val EdgePopupDampingRatio = 1.3693064f
private const val EdgePopupStiffness = 750f

private val EdgePopupMotion = spring<Float>(
    dampingRatio = EdgePopupDampingRatio,
    stiffness = EdgePopupStiffness,
    visibilityThreshold = 0.001f,
)

internal val SheetSlideMotion = spring(
    dampingRatio = EdgePopupDampingRatio,
    stiffness = EdgePopupStiffness,
    visibilityThreshold = IntOffset(1, 1),
)

enum class PopupPosition { Bottom, Top, Left, Right }

/**
 * A screen-edge overlay. The caller owns [visible] and panel insets.
 * Content stays composed after closing unless [destroyOnClose] is set.
 * [forceRender] composes the content before the first opening.
 */
@Composable
fun Popup(
    visible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    position: PopupPosition = PopupPosition.Bottom,
    closeOnMaskClick: Boolean = false,
    maskColor: Color = Color.Black.copy(alpha = 0.55f),
    showCloseButton: Boolean = false,
    closeIcon: (@Composable () -> Unit)? = LocalAntIcons.current.popupClose,
    afterClose: () -> Unit = {},
    mask: Boolean = true,
    onMaskClick: (() -> Unit)? = null,
    closeOnSwipe: Boolean = false,
    afterShow: () -> Unit = {},
    destroyOnClose: Boolean = false,
    forceRender: Boolean = false,
    content: @Composable () -> Unit,
) = PopupOverlay(
    visible, onClose, modifier, position, closeOnMaskClick, maskColor, showCloseButton, closeIcon,
    afterClose, afterShow, mask, onMaskClick, closeOnSwipe, destroyOnClose, forceRender, content,
)

/** A centered popup with scale and fade motion. */
@Composable
fun CenterPopup(
    visible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeOnMaskClick: Boolean = false,
    maskColor: Color = Color.Black.copy(alpha = 0.55f),
    showCloseButton: Boolean = false,
    closeIcon: (@Composable () -> Unit)? = LocalAntIcons.current.popupClose,
    afterClose: () -> Unit = {},
    afterShow: () -> Unit = {},
    destroyOnClose: Boolean = false,
    forceRender: Boolean = false,
    content: @Composable () -> Unit,
) = PopupOverlay(
    visible, onClose, modifier, null, closeOnMaskClick, maskColor, showCloseButton, closeIcon,
    afterClose, afterShow, true, null, false, destroyOnClose, forceRender, content,
)

@Composable
private fun PopupOverlay(
    visible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier,
    position: PopupPosition?,
    closeOnMaskClick: Boolean,
    maskColor: Color,
    showCloseButton: Boolean,
    closeIcon: (@Composable () -> Unit)?,
    afterClose: () -> Unit,
    afterShow: () -> Unit,
    mask: Boolean,
    onMaskClick: (() -> Unit)?,
    closeOnSwipe: Boolean,
    destroyOnClose: Boolean,
    forceRender: Boolean,
    content: @Composable () -> Unit,
) {
    val surface = AntTheme.current.fillBase
    val visibility = remember { MutableTransitionState(false) }
    val maskVisibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    maskVisibility.targetState = visible && mask
    val transition = rememberTransition(visibility, label = "Popup panel")
    val progress by transition.animateFloat(
        transitionSpec = { if (position == null) CenterPopupMotion else EdgePopupMotion },
        label = "Popup visibility",
    ) { if (it) 1f else 0f }
    val dismiss by rememberUpdatedState(onClose)
    val maskClick by rememberUpdatedState(onMaskClick)
    val afterShowCallback by rememberUpdatedState(afterShow)
    val afterCloseCallback by rememberUpdatedState(afterClose)
    var rendered by remember { mutableStateOf(visible) }
    SideEffect { if (visible) rendered = true }
    val retainBody = forceRender || (rendered && !destroyOnClose)
    var opened by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(false) }
    val closed = !visibility.currentState && !visibility.targetState && visibility.isIdle
    val settledOpen = visible && visibility.currentState && visibility.isIdle
    LaunchedEffect(visible, closed, settledOpen) {
        if (visible) opened = true
        if (settledOpen && !shown) {
            shown = true
            afterShowCallback()
        }
        if (!visible) shown = false
        if (closed && opened) {
            opened = false
            afterCloseCallback()
        }
    }
    if (closed && !retainBody) return

    val (alignment, extent) = when (position) {
        PopupPosition.Bottom -> Alignment.BottomCenter to Modifier.fillMaxWidth()
        PopupPosition.Top -> Alignment.TopCenter to Modifier.fillMaxWidth()
        PopupPosition.Left -> AbsoluteAlignment.CenterLeft to Modifier.fillMaxHeight()
        PopupPosition.Right -> AbsoluteAlignment.CenterRight to Modifier.fillMaxHeight()
        null -> Alignment.Center to Modifier
    }

    LayeredPortal(1000f, bringToFront = visible) {
        if (visible) PlatformBack(enabled = true, onBack = onClose)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val centerExtent = Modifier.widthIn(min = 280.dp, max = (maxWidth * 0.75f).coerceAtLeast(280.dp))
                .clip(RoundedCornerShape(8.dp))
            AnimatedVisibility(
                maskVisibility,
                enter = fadeIn(CenterPopupMaskMotion),
                exit = fadeOut(CenterPopupMaskMotion),
            ) {
                Box(
                    Modifier.fillMaxSize().background(maskColor).pointerInput(closeOnMaskClick, visible) {
                        detectTapGestures {
                            if (visible) {
                                maskClick?.invoke()
                                if (closeOnMaskClick) dismiss()
                            }
                        }
                    },
                )
            }
            val horizontal = position == PopupPosition.Left || position == PopupPosition.Right
            val sign = if (position == PopupPosition.Left || position == PopupPosition.Top) -1 else 1
            val swipe = if (closeOnSwipe && visible && position != null && !horizontal) {
                Modifier.pointerInput(sign) {
                    var distance = 0f
                    val velocity = VelocityTracker()
                    detectVerticalDragGestures(
                        onDragStart = { distance = 0f; velocity.resetTracking() },
                        onDragEnd = {
                            if (distance * sign > 50.dp.toPx() && velocity.calculateVelocity().y * sign > 500.dp.toPx()) {
                                dismiss()
                            }
                        },
                    ) { change, delta ->
                        distance += delta
                        velocity.addPosition(change.uptimeMillis, change.position)
                    }
                }
            } else Modifier
            val hidden = if (closed) Modifier.layout { _, _ -> layout(0, 0) {} } else Modifier
            Box(
                Modifier.align(alignment).then(hidden)
                    .then(if (position == null) centerExtent else extent)
                    .then(modifier).graphicsLayer {
                        val fraction = progress.coerceIn(0f, 1f)
                        when {
                            position == null -> {
                                alpha = fraction
                                scaleX = 0.8f + 0.2f * fraction
                                scaleY = scaleX
                            }
                            horizontal -> translationX = size.width * (1f - fraction) * sign
                            else -> translationY = size.height * (1f - fraction) * sign
                        }
                    }.background(surface)
                    .then(swipe).pointerInput(Unit) { detectTapGestures {} },
            ) {
                content()
                if (showCloseButton) {
                    val closeAlignment = when (position) {
                        PopupPosition.Top -> AbsoluteAlignment.BottomRight
                        PopupPosition.Right -> AbsoluteAlignment.TopLeft
                        else -> AbsoluteAlignment.TopRight
                    }
                    val closeInsets = if (horizontal) {
                        Modifier.windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                        )
                    } else Modifier
                    Box(
                        Modifier.align(closeAlignment).then(closeInsets).padding(8.dp)
                            .clickable(role = Role.Button, onClickLabel = "Close popup", onClick = onClose)
                            .padding(4.dp),
                    ) {
                        if (closeIcon != null) closeIcon()
                        else Icon(MobileIcon.CloseOutline, size = 18.sp, color = AntTheme.current.colorTextCaption)
                    }
                }
            }
        }
    }
}
