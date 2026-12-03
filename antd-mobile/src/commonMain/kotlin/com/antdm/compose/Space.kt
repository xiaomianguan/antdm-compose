package com.antdm.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class SpaceAlign { Start, Center, End, Baseline }
enum class SpaceJustify { Start, Center, End, Between, Around, Evenly, Stretch }

/** Horizontal or vertical spacing between direct children. */
@Composable
fun Space(
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    wrap: Boolean = false,
    block: Boolean = false,
    horizontalGap: Dp = 8.dp,
    verticalGap: Dp = 8.dp,
    align: SpaceAlign = SpaceAlign.Start,
    justify: SpaceJustify = SpaceJustify.Start,
    content: @Composable () -> Unit,
) {
    val layout = if (block) modifier.fillMaxWidth() else modifier
    val horizontalAlignment = when (align) {
        SpaceAlign.Center -> Alignment.CenterHorizontally
        SpaceAlign.End -> Alignment.End
        else -> Alignment.Start
    }
    val verticalAlignment = when (align) {
        SpaceAlign.Center -> Alignment.CenterVertically
        SpaceAlign.End -> Alignment.Bottom
        else -> Alignment.Top
    }
    val horizontalArrangement: Arrangement.Horizontal = when (justify) {
        SpaceJustify.Start, SpaceJustify.Stretch -> Arrangement.spacedBy(horizontalGap, Alignment.Start)
        SpaceJustify.Center -> Arrangement.spacedBy(horizontalGap, Alignment.CenterHorizontally)
        SpaceJustify.End -> Arrangement.spacedBy(horizontalGap, Alignment.End)
        SpaceJustify.Between -> DistributedSpace(horizontalGap, justify)
        SpaceJustify.Around -> DistributedSpace(horizontalGap, justify)
        SpaceJustify.Evenly -> DistributedSpace(horizontalGap, justify)
    }
    val verticalArrangement: Arrangement.Vertical = when (justify) {
        SpaceJustify.Start, SpaceJustify.Stretch -> Arrangement.spacedBy(verticalGap, Alignment.Top)
        SpaceJustify.Center -> Arrangement.spacedBy(verticalGap, Alignment.CenterVertically)
        SpaceJustify.End -> Arrangement.spacedBy(verticalGap, Alignment.Bottom)
        SpaceJustify.Between -> DistributedSpace(verticalGap, justify)
        SpaceJustify.Around -> DistributedSpace(verticalGap, justify)
        SpaceJustify.Evenly -> DistributedSpace(verticalGap, justify)
    }
    when {
        vertical -> Column(layout, verticalArrangement = verticalArrangement, horizontalAlignment = horizontalAlignment) { content() }
        wrap -> FlowRow(
            layout,
            horizontalArrangement = horizontalArrangement,
            verticalArrangement = Arrangement.spacedBy(verticalGap),
            itemVerticalAlignment = verticalAlignment,
        ) { content() }
        align == SpaceAlign.Baseline -> Layout(content, layout) { children, constraints ->
            val gap = horizontalArrangement.spacing.roundToPx().coerceAtLeast(0)
            var remaining = constraints.maxWidth
            val placeables = children.map { child ->
                child.measure(constraints.copy(minWidth = 0, minHeight = 0, maxWidth = remaining)).also {
                    if (constraints.hasBoundedWidth) remaining = (remaining - it.width - gap).coerceAtLeast(0)
                }
            }
            val widths = placeables.map { it.width }.toIntArray()
            val baselines = placeables.map { it[FirstBaseline].takeUnless { line -> line == AlignmentLine.Unspecified } ?: it.height }
            val baseline = baselines.maxOrNull() ?: 0
            val descent = placeables.indices.maxOfOrNull { placeables[it].height - baselines[it] } ?: 0
            val width = constraints.constrainWidth(widths.sum() + gap * (widths.size - 1).coerceAtLeast(0))
            val height = constraints.constrainHeight(baseline + descent)
            val offsets = IntArray(widths.size)
            with(horizontalArrangement) { arrange(width, widths, layoutDirection, offsets) }
            layout(width, height) {
                placeables.forEachIndexed { index, child -> child.place(offsets[index], baseline - baselines[index]) }
            }
        }
        else -> Row(layout, horizontalArrangement = horizontalArrangement, verticalAlignment = verticalAlignment) { content() }
    }
}

private class DistributedSpace(
    override val spacing: Dp,
    private val justify: SpaceJustify,
) : Arrangement.Horizontal, Arrangement.Vertical {
    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) =
        position(totalSize, sizes, false, outPositions, spacing.roundToPx())

    override fun Density.arrange(totalSize: Int, sizes: IntArray, layoutDirection: LayoutDirection, outPositions: IntArray) =
        position(totalSize, sizes, layoutDirection == LayoutDirection.Rtl, outPositions, spacing.roundToPx())

    private fun position(total: Int, sizes: IntArray, rtl: Boolean, offsets: IntArray, gap: Int) {
        if (sizes.isEmpty()) return
        val free = (total - sizes.sum() - gap * (sizes.size - 1)).coerceAtLeast(0)
        val additionalGap = when (justify) {
            SpaceJustify.Between -> if (sizes.size == 1) 0f else free.toFloat() / (sizes.size - 1)
            SpaceJustify.Around -> free.toFloat() / sizes.size
            else -> free.toFloat() / (sizes.size + 1)
        }
        var position = when (justify) {
            SpaceJustify.Between -> 0f
            SpaceJustify.Around -> additionalGap / 2f
            else -> additionalGap
        }
        sizes.forEachIndexed { index, size ->
            val start = position.roundToInt()
            offsets[index] = if (rtl) total - start - size else start
            position += size + gap + additionalGap
        }
    }
}
