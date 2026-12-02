package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlin.math.ceil

/** A [Grid] cell: an image URL or custom icon plus a caption. */
data class GridItem(
    val icon: String? = null,
    val iconContent: (@Composable () -> Unit)? = null,
    val text: String? = null,
    val extra: Any? = null,
)

/**
 * Port of RN `Grid`. Cells are square by default (window width / [columnNum], as upstream).
 * With [isCarousel], rows are paged [carouselMaxRow] at a time in a [Carousel].
 */
@Composable
fun Grid(
    data: kotlin.collections.List<GridItem?>,
    modifier: Modifier = Modifier,
    columnNum: Int = 4,
    hasLine: Boolean = true,
    isCarousel: Boolean = false,
    carouselMaxRow: Int = 2,
    carouselModifier: Modifier = Modifier,
    onPress: ((GridItem?, Int) -> Unit)? = null,
    itemHeight: Dp? = null,
    itemBackground: Color? = null,
    renderItem: (@Composable (GridItem, Int) -> Unit)? = null,
) {
    val theme = AntTheme.current
    val hairline = hairlineWidth()
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val cellHeight = itemHeight ?: (windowWidth / columnNum)
    val line = if (hasLine) hairline else 0.dp
    val rowCount = ceil(data.size / columnNum.toFloat()).toInt()

    @Composable
    fun cell(rowScope: androidx.compose.foundation.layout.RowScope, index: Int, first: Boolean) = with(rowScope) {
        val el = data.getOrNull(index)
        val exists = index < data.size
        Box(
            Modifier
                .weight(1f)
                .height(cellHeight)
                .let { if (itemBackground != null) it.background(itemBackground) else it }
                .sideBorders(theme.borderColorBase, start = if (exists && first) line else 0.dp, end = line)
                .let {
                    if (exists) it.clickable(remember { MutableInteractionSource() }, null) { onPress?.invoke(el, index) } else it
                },
        ) {
            if (exists && el != null) {
                if (renderItem != null) {
                    renderItem(el, index)
                } else {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when {
                            el.iconContent != null -> el.iconContent.invoke()
                            el.icon != null -> NetworkImage(el.icon, Modifier.size(theme.iconSizeMd))
                        }
                        Text(
                            el.text ?: "",
                            Modifier.padding(top = theme.vSpacingMd),
                            style = TextStyle(fontSize = theme.fontSizeCaptionSm, color = theme.colorTextBase),
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun row(i: Int, topLine: Boolean) {
        Row(Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, top = if (topLine) line else 0.dp, bottom = line)) {
            for (j in 0 until columnNum) cell(this, i * columnNum + j, j == 0)
        }
    }

    val pageCount = ceil(rowCount / carouselMaxRow.toFloat()).toInt()
    if (isCarousel && pageCount > 1) {
        Carousel(pageCount, carouselModifier.then(modifier), infinite = false, dots = true) { page ->
            Column(Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, top = if (page != 0) line else 0.dp)) {
                for (ii in 0 until carouselMaxRow) {
                    val r = page * carouselMaxRow + ii
                    if (r < rowCount) row(r, r == 0) else {
                        Row(Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, bottom = line)) {
                            repeat(columnNum) {
                                Box(Modifier.weight(1f).height(cellHeight).sideBorders(theme.borderColorBase, end = line))
                            }
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier) { for (i in 0 until rowCount) row(i, i == 0) }
    }
}

/** One item in the web grid. [span] is clamped to the available number of columns. */
data class GridCell(
    val span: Int = 1,
    val content: @Composable () -> Unit,
)

/** Equal-width column tracks, with optional cells spanning multiple columns. */
@Composable
fun Grid(
    columns: Int,
    cells: kotlin.collections.List<GridCell>,
    modifier: Modifier = Modifier,
    horizontalGap: Dp = 0.dp,
    verticalGap: Dp = 0.dp,
) {
    require(columns > 0) { "Grid requires at least one column" }
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = { cells.forEach { cell -> Box { cell.content() } } },
    ) { children, constraints ->
        val requestedGap = horizontalGap.roundToPx().coerceAtLeast(0)
        val rowsGap = verticalGap.roundToPx().coerceAtLeast(0)
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else {
            val track = children.indices.maxOfOrNull { index ->
                val span = cells[index].span.coerceIn(1, columns)
                ceil(children[index].maxIntrinsicWidth(constraints.maxHeight) / span.toDouble()).toInt()
            } ?: 0
            constraints.constrainWidth(track * columns + requestedGap * (columns - 1))
        }
        val gap = if (columns == 1) 0 else requestedGap.coerceAtMost(width / (columns - 1))
        val trackWidth = width - gap * (columns - 1)
        fun track(column: Int) = (trackWidth.toLong() * column / columns).toInt()
        var column = 0
        var rowTop = 0
        var rowHeight = 0
        val positions = children.mapIndexed { index, child ->
            val span = cells[index].span.coerceIn(1, columns)
            if (column + span > columns) {
                rowTop += rowHeight + rowsGap
                column = 0
                rowHeight = 0
            }
            val cellWidth = track(column + span) - track(column) + gap * (span - 1)
            val x = track(column) + gap * column
            val placeable = child.measure(constraints.copy(minWidth = cellWidth, maxWidth = cellWidth, minHeight = 0))
            rowHeight = maxOf(rowHeight, placeable.height)
            column += span
            Triple(placeable, x, rowTop)
        }
        layout(width, constraints.constrainHeight(rowTop + rowHeight)) {
            positions.forEach { (child, x, y) -> child.placeRelative(x, y) }
        }
    }
}
