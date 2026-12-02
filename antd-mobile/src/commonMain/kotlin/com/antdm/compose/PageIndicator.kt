package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme

/** A passive indicator for the current page in a sequence. */
@Composable
fun PageIndicator(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    dotColor: Color = AntTheme.current.colorIconBase,
    activeDotColor: Color = AntTheme.current.brandPrimary,
    dotSize: Dp = 3.dp,
    activeDotSize: Dp = 13.dp,
    spacing: Dp = 3.dp,
    dotRadius: Dp = 1.dp,
    activeDotRadius: Dp = dotRadius,
) {
    val dots: @Composable () -> Unit = {
        repeat(total.coerceAtLeast(0)) { index ->
            val active = current == index
            val shape = RoundedCornerShape(if (active) activeDotRadius else dotRadius)
            Box(
                Modifier.size(
                    width = if (active && !vertical) activeDotSize else dotSize,
                    height = if (active && vertical) activeDotSize else dotSize,
                ).background(if (active) activeDotColor else dotColor, shape),
            )
        }
    }
    if (vertical) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing)) { dots() }
    } else {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(spacing)) { dots() }
    }
}
