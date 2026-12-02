package com.antdm.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role

/** A full-screen backdrop rendered over the nearest AntProvider. */
@Composable
fun Mask(
    visible: Boolean = true,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    opacity: Float = 0.55f,
    onMaskClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val visibility = remember { MutableTransitionState(visible) }
    visibility.targetState = visible
    if (!visibility.currentState && !visibility.targetState && visibility.isIdle) return

    val motion = spring<Float>(dampingRatio = 0.95f, stiffness = 250f, visibilityThreshold = 0.01f)
    val background = if (color == Color.Black || color == Color.White) {
        color.copy(alpha = opacity.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.55f)
    } else color
    Portal {
        AnimatedVisibility(visibleState = visibility, enter = fadeIn(motion), exit = fadeOut(motion)) {
            Box(modifier.fillMaxSize()) {
                val input = if (visible && onMaskClick != null) {
                    Modifier.clickable(role = Role.Button, onClickLabel = "Dismiss mask", onClick = onMaskClick)
                } else Modifier.pointerInput(Unit) { detectTapGestures {} }
                Box(Modifier.matchParentSize().background(background).then(input))
                content()
            }
        }
    }
}
