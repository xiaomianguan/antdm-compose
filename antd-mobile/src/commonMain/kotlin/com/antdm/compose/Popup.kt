package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.theme.AntTheme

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
    content: @Composable () -> Unit,
) {
    val surface = AntTheme.current.fillBase
    val visibility = remember { MutableTransitionState(false) }
    val maskVisibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    maskVisibility.targetState = visible
    if (!visibility.currentState && !visibility.targetState && visibility.isIdle) return

    val (alignment, extent) = when (position) {
        PopupPosition.Bottom -> Alignment.BottomCenter to Modifier.fillMaxWidth()
        PopupPosition.Top -> Alignment.TopCenter to Modifier.fillMaxWidth()
        PopupPosition.Left -> AbsoluteAlignment.CenterLeft to Modifier.fillMaxHeight()
        PopupPosition.Right -> AbsoluteAlignment.CenterRight to Modifier.fillMaxHeight()
    }

    Portal {
        PlatformBack(enabled = visible, onBack = onClose)
        Box(Modifier.fillMaxSize()) {
            AnimatedVisibility(maskVisibility, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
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
                enter = if (horizontal) slideInHorizontally(tween(200)) { it * sign }
                    else slideInVertically(tween(200)) { it * sign },
                exit = if (horizontal) slideOutHorizontally(tween(200)) { it * sign }
                    else slideOutVertically(tween(200)) { it * sign },
            ) {
                Box(
                    extent.then(modifier).background(surface)
                        .pointerInput(Unit) { detectTapGestures {} },
                ) { content() }
            }
        }
    }
}
