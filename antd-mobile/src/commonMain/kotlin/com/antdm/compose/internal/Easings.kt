package com.antdm.compose.internal

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** RN `Animated.timing` default easing: `Easing.inOut(Easing.ease)`. */
val RnDefaultEasing: Easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/** `Easing.bezier(0.68, -0.55, 0.27, 1.55)` used by Checkbox (back-in-out). */
val RnBackEasing: Easing = Easing { x ->
    // CubicBezierEasing requires y within range for its solver; evaluate parametric manually.
    bezierY(x, 0.68f, -0.55f, 0.27f, 1.55f)
}

private fun bezierY(x: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
    if (x <= 0f) return 0f
    if (x >= 1f) return 1f
    var lo = 0f; var hi = 1f; var t = x
    repeat(30) {
        t = (lo + hi) / 2
        val bx = 3 * (1 - t) * (1 - t) * t * x1 + 3 * (1 - t) * t * t * x2 + t * t * t
        if (bx < x) lo = t else hi = t
    }
    return 3 * (1 - t) * (1 - t) * t * y1 + 3 * (1 - t) * t * t * y2 + t * t * t
}
