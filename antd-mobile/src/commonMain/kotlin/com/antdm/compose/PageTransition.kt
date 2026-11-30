package com.antdm.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection

private val PageEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** Animates pushes and pops by comparing the [depth] of the two destinations.
 * Changes at the same depth crossfade, as when switching between top-level tabs.
 */
@Composable
fun <T> PageTransition(
    destination: T,
    depth: (T) -> Int,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    AnimatedContent(
        targetState = destination,
        modifier = modifier.clipToBounds(),
        transitionSpec = {
            val motion = tween<IntOffset>(450, easing = PageEasing)
            val fromEnd: (Int) -> Int = { width -> width / 10 * direction }
            val fromStart: (Int) -> Int = { width -> -fromEnd(width) }
            when {
                depth(targetState) > depth(initialState) ->
                    (slideInHorizontally(motion, fromEnd) + fadeIn(tween(83, 50, LinearEasing)))
                        .togetherWith(slideOutHorizontally(motion, fromStart))
                        .apply { targetContentZIndex = 1f }
                depth(targetState) < depth(initialState) ->
                    slideInHorizontally(motion, fromStart)
                        .togetherWith(slideOutHorizontally(motion, fromEnd) + fadeOut(tween(83, 35, LinearEasing)))
                        .apply { targetContentZIndex = -1f }
                else -> fadeIn(tween(180)) togetherWith fadeOut(tween(180))
            }
        },
        label = "Page navigation",
    ) { screen ->
        val inactive = if (screen == destination) Modifier else Modifier
            .clearAndSetSemantics { hideFromAccessibility() }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            }
        Box(Modifier.fillMaxSize().then(inactive)) { content(screen) }
    }
}
