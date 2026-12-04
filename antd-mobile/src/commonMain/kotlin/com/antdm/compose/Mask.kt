package com.antdm.compose

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role

/** A full-screen backdrop rendered over the nearest AntProvider. */
@Composable
fun Mask(
    visible: Boolean = true,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    opacity: Float = 0.55f,
    onMaskClick: (() -> Unit)? = null,
    destroyOnClose: Boolean = false,
    forceRender: Boolean = false,
    afterShow: (() -> Unit)? = null,
    afterClose: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val visibility = remember { MutableTransitionState(visible) }
    visibility.targetState = visible
    val transition = rememberTransition(visibility, label = "Mask visibility")
    val animatedOpacity = transition.animateFloat(
        transitionSpec = { spring(dampingRatio = 0.9486833f, stiffness = 250f, visibilityThreshold = 0.01f) },
        label = "Mask opacity",
    ) { if (it) 1f else 0f }
    val displaying = visible || visibility.currentState || !visibility.isIdle
    var mountedOnce by remember { mutableStateOf(visible) }
    var reportedVisible by remember { mutableStateOf(false) }
    var closePending by remember { mutableStateOf(visible) }
    val onShow by rememberUpdatedState(afterShow)
    val onClose by rememberUpdatedState(afterClose)
    LaunchedEffect(visible, visibility.isIdle) {
        if (visible) {
            mountedOnce = true
            closePending = true
        }
        if (visibility.isIdle) {
            if (visible && !reportedVisible) {
                reportedVisible = true
                onShow?.invoke()
            } else if (!visible && closePending) {
                closePending = false
                reportedVisible = false
                onClose?.invoke()
            }
        }
    }
    if (!displaying && !forceRender && (destroyOnClose || !mountedOnce)) return

    val background = if (color == Color.Black || color == Color.White) {
        color.copy(alpha = opacity.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.55f)
    } else color
    LayeredPortal(1000f, bringToFront = visible) {
        Layout(content = {
            Box(modifier.fillMaxSize().graphicsLayer { alpha = animatedOpacity.value.coerceIn(0f, 1f) }) {
                val input = if (visible && onMaskClick != null) {
                    Modifier.clickable(
                        interactionSource = null,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = "Dismiss mask",
                        onClick = onMaskClick,
                    )
                } else Modifier.pointerInput(Unit) { detectTapGestures {} }
                Box(Modifier.matchParentSize().background(background).then(input))
                content()
            }
        }) { measurables, constraints ->
            if (displaying) {
                val overlay = measurables.single().measure(constraints)
                layout(overlay.width, overlay.height) { overlay.place(0, 0) }
            } else {
                layout(0, 0) {}
            }
        }
    }
}
