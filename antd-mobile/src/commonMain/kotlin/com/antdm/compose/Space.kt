package com.antdm.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Horizontal or vertical spacing between direct children. */
@Composable
fun Space(
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    wrap: Boolean = false,
    block: Boolean = false,
    horizontalGap: Dp = 8.dp,
    verticalGap: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    val layout = if (block) modifier.fillMaxWidth() else modifier
    when {
        vertical -> Column(layout, verticalArrangement = Arrangement.spacedBy(verticalGap)) { content() }
        wrap -> FlowRow(
            layout,
            horizontalArrangement = Arrangement.spacedBy(horizontalGap),
            verticalArrangement = Arrangement.spacedBy(verticalGap),
        ) { content() }
        else -> Row(layout, horizontalArrangement = Arrangement.spacedBy(horizontalGap)) { content() }
    }
}
