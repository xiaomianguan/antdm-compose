package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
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

enum class PopupPosition { Bottom, Top, Left, Right }

/** A screen-edge overlay. The caller owns [visible] and inset padding for the panel. */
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
    content: @Composable () -> Unit,
) = PopupOverlay(visible, onClose, modifier, position, closeOnMaskClick, maskColor, showCloseButton, closeIcon, afterClose, content)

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
    content: @Composable () -> Unit,
) = PopupOverlay(visible, onClose, modifier, null, closeOnMaskClick, maskColor, showCloseButton, closeIcon, afterClose, content)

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
    content: @Composable () -> Unit,
) {
    val surface = AntTheme.current.fillBase
    val visibility = remember { MutableTransitionState(false) }
    val maskVisibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    maskVisibility.targetState = visible
    val afterCloseCallback = rememberUpdatedState(afterClose)
    val opened = remember { mutableStateOf(false) }
    val closed = !visibility.currentState && !visibility.targetState && visibility.isIdle
    LaunchedEffect(visible, closed) {
        if (visible) opened.value = true
        if (closed && opened.value) {
            opened.value = false
            afterCloseCallback.value()
        }
    }
    if (closed) return

    val (alignment, extent) = when (position) {
        PopupPosition.Bottom -> Alignment.BottomCenter to Modifier.fillMaxWidth()
        PopupPosition.Top -> Alignment.TopCenter to Modifier.fillMaxWidth()
        PopupPosition.Left -> AbsoluteAlignment.CenterLeft to Modifier.fillMaxHeight()
        PopupPosition.Right -> AbsoluteAlignment.CenterRight to Modifier.fillMaxHeight()
        null -> Alignment.Center to Modifier
    }

    Portal {
        PlatformBack(enabled = visible, onBack = onClose)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val centerExtent = Modifier.widthIn(min = 280.dp, max = (maxWidth * 0.75f).coerceAtLeast(280.dp))
                .clip(RoundedCornerShape(8.dp))
            AnimatedVisibility(
                maskVisibility,
                enter = fadeIn(if (position == null) CenterPopupMaskMotion else tween(200)),
                exit = fadeOut(if (position == null) CenterPopupMaskMotion else tween(200)),
            ) {
                val dismiss = rememberUpdatedState(onClose)
                Box(
                    Modifier.fillMaxSize().background(maskColor).pointerInput(closeOnMaskClick, visible) {
                        detectTapGestures { if (visible && closeOnMaskClick) dismiss.value() }
                    },
                )
            }
            val horizontal = position == PopupPosition.Left || position == PopupPosition.Right
            val sign = if (position == PopupPosition.Left || position == PopupPosition.Top) -1 else 1
            AnimatedVisibility(
                visibleState = visibility,
                modifier = Modifier.align(alignment),
                enter = when {
                    position == null -> scaleIn(CenterPopupMotion, initialScale = 0.8f) + fadeIn(CenterPopupMotion)
                    horizontal -> slideInHorizontally(tween(200)) { it * sign }
                    else -> slideInVertically(tween(200)) { it * sign }
                },
                exit = when {
                    position == null -> scaleOut(CenterPopupMotion, targetScale = 0.8f) + fadeOut(CenterPopupMotion)
                    horizontal -> slideOutHorizontally(tween(200)) { it * sign }
                    else -> slideOutVertically(tween(200)) { it * sign }
                },
            ) {
                Box(
                    (if (position == null) centerExtent else extent).then(modifier).background(surface)
                        .pointerInput(Unit) { detectTapGestures {} },
                ) {
                    content()
                    if (showCloseButton) {
                        val alignment = when (position) {
                            PopupPosition.Top -> Alignment.BottomEnd
                            PopupPosition.Right -> Alignment.TopStart
                            else -> Alignment.TopEnd
                        }
                        Box(
                            Modifier.align(alignment).padding(8.dp)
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
}
