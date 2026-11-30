package com.antdm.showcase

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

/** Material "arrow back" as drawn by the native-stack header on Android. */
@Composable
fun BackArrow(color: Color = Color.White) {
    Canvas(Modifier.size(24.dp)) {
        val s = size.width / 24f
        val w = 2f * s
        drawLine(color, Offset(20f * s, 12f * s), Offset(4.8f * s, 12f * s), w, StrokeCap.Square)
        drawLine(color, Offset(12f * s, 4f * s), Offset(4f * s, 12f * s), w, StrokeCap.Square)
        drawLine(color, Offset(4f * s, 12f * s), Offset(12f * s, 20f * s), w, StrokeCap.Square)
    }
}
