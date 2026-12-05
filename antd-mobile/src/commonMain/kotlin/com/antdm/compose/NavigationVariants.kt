package com.antdm.compose

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.layout.BoxWithConstraints

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.internal.sideBorders

data class NavigationItem(
    val key: String,
    val title: String = key,
    val description: String? = null,
    val disabled: Boolean = false,
)

@Composable
fun CapsuleTabs(
    items: kotlin.collections.List<NavigationItem>,
    modifier: Modifier = Modifier,
    activeKey: String? = null,
    defaultActiveKey: String? = null,
    onChange: (String) -> Unit = {},
    content: (@Composable (NavigationItem) -> Unit)? = null,
) {
    var selected by remember { mutableStateOf(defaultActiveKey) }
    val current = items.find { it.key == (activeKey ?: selected) } ?: items.firstOrNull { !it.disabled }
    val theme = AntTheme.current
    val scroll = rememberScrollState()
    val inset = with(LocalDensity.current) { 6.dp.toPx() }
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    var activeCenter by remember(current?.key) { mutableStateOf<Float?>(null) }
    val viewport = scroll.viewportSize
    val maximum = scroll.maxValue
    LaunchedEffect(activeCenter, viewport, maximum, rightToLeft) {
        val center = activeCenter ?: return@LaunchedEffect
        if (viewport == 0 || maximum == Int.MAX_VALUE || maximum == 0) return@LaunchedEffect
        val logicalCenter = if (rightToLeft) viewport + maximum - center else center
        val target = (logicalCenter - viewport / 2f).roundToInt().coerceIn(0, maximum)
        scroll.animateScrollTo(target)
    }
    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, bottom = 1.dp)
                .scrollEdgeFade(scroll, theme.fillBase, 30.dp, Orientation.Horizontal),
        ) {
            val viewport = with(LocalDensity.current) { (maxWidth - 12.dp).roundToPx() }
            FlexAutoRow(
                viewport,
                Modifier.horizontalScroll(scroll).selectableGroup().padding(horizontal = 6.dp, vertical = 12.dp),
            ) {
                items.forEach { item ->
                    val isSelected = item == current
                    val click = Modifier.selectable(isSelected, enabled = !item.disabled, role = Role.Tab) {
                        if (!isSelected) {
                            selected = item.key
                            onChange(item.key)
                        }
                    }.alpha(if (item.disabled) 0.5f else 1f)
                    Box(
                        Modifier.onPlaced {
                            if (isSelected) activeCenter = it.positionInParent().x + it.size.width / 2f + inset
                        }.padding(horizontal = 6.dp),
                    ) {
                        Text(
                            item.title,
                            click.fillMaxWidth()
                                .background(if (isSelected) theme.brandPrimary else theme.fillGrey, RoundedCornerShape(20.dp))
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            style = TextStyle(
                                fontSize = 15.sp, textAlign = TextAlign.Center,
                                color = if (isSelected) theme.colorTextBaseInverse else theme.colorTextBase,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        if (current != null && content != null) key(current.key) {
            Box(Modifier.fillMaxWidth().padding(12.dp)) { content(current) }
        }
    }
}

@Composable
fun JumboTabs(
    items: kotlin.collections.List<NavigationItem>,
    modifier: Modifier = Modifier,
    activeKey: String? = null,
    defaultActiveKey: String? = null,
    onChange: (String) -> Unit = {},
    content: (@Composable (NavigationItem) -> Unit)? = null,
) {
    var selected by remember { mutableStateOf(defaultActiveKey) }
    val current = items.find { it.key == (activeKey ?: selected ?: items.firstOrNull()?.key) }
    val theme = AntTheme.current
    val scroll = rememberScrollState()
    val centers = remember { mutableStateMapOf<String, Float>() }
    val center = centers[current?.key]
    var hasPositionedSelection by remember { mutableStateOf(false) }
    val viewport = scroll.viewportSize
    val maximum = scroll.maxValue
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    LaunchedEffect(center, viewport, maximum, rightToLeft) {
        if (center == null || viewport == 0 || maximum == 0 || maximum == Int.MAX_VALUE) return@LaunchedEffect
        val logicalCenter = if (rightToLeft) viewport + maximum - center else center
        val target = (logicalCenter - viewport / 2f).roundToInt().coerceIn(0, maximum)
        if (hasPositionedSelection) {
            scroll.animateScrollTo(target, spring(dampingRatio = 1f, stiffness = 300f))
        } else {
            hasPositionedSelection = true
            scroll.scrollTo(target)
        }
    }
    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        Box(Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, bottom = 1.dp)) {
            Layout(
                content = {
                    items.forEach { item ->
                        key(item.key) {
                            val active = item == current
                            Column(
                                Modifier.onPlaced { centers[item.key] = it.positionInParent().x + it.size.width / 2f }
                                    .selectable(
                                        selected = active,
                                        enabled = !item.disabled,
                                        role = Role.Tab,
                                        interactionSource = null,
                                        indication = null,
                                    ) {
                                        if (!active) {
                                            selected = item.key
                                            onChange(item.key)
                                        }
                                    }
                                    .alpha(if (item.disabled) 0.5f else 1f)
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    item.title,
                                    Modifier.padding(horizontal = 4.dp),
                                    style = TextStyle(
                                        fontSize = 17.sp,
                                        lineHeight = 24.sp,
                                        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                                        color = if (active) theme.brandPrimary else theme.colorTextBase,
                                    ),
                                    maxLines = 1,
                                )
                                item.description?.let {
                                    Text(
                                        it,
                                        Modifier.background(
                                            if (active) theme.brandPrimary else theme.fillGrey,
                                            RoundedCornerShape(10.dp),
                                        ).padding(horizontal = 8.dp),
                                        style = TextStyle(
                                            fontSize = 13.sp,
                                            color = if (active) theme.colorTextBaseInverse else theme.colorTextCaption,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
                    .scrollEdgeFade(scroll, theme.fillBase, 30.dp, Orientation.Horizontal)
                    .horizontalScroll(scroll)
                    .selectableGroup(),
            ) { measurables, constraints ->
                val outer = 8.dp.roundToPx()
                val inner = 4.dp.roundToPx()
                val children = measurables.map { it.measure(Constraints(maxHeight = constraints.maxHeight)) }
                val occupied = children.sumOf { it.width + 2 * inner } + 2 * outer
                val width = maxOf(occupied, constraints.minWidth)
                val height = children.maxOfOrNull { it.height } ?: 0
                val surplus = width - occupied
                layout(width, height) {
                    var x = outer
                    children.forEachIndexed { index, child ->
                        val extra = surplus * (index + 1) / children.size - surplus * index / children.size
                        child.placeRelative(x + inner + extra / 2, (height - child.height) / 2)
                        x += child.width + 2 * inner + extra
                    }
                }
            }
        }
        if (content != null) {
            val visited = remember { mutableStateListOf<String>() }
            LaunchedEffect(current?.key, items) {
                visited.retainAll(items.map(NavigationItem::key).toSet())
                current?.key?.let { if (it !in visited) visited.add(it) }
            }
            val panes = items.filter { it == current || it.key in visited }
            Layout(content = {
                panes.forEach { item ->
                    key(item.key) {
                        Box(Modifier.fillMaxWidth().padding(12.dp)) { content(item) }
                    }
                }
            }) { measurables, constraints ->
                val pane = measurables.getOrNull(panes.indexOf(current))?.measure(constraints)
                layout(pane?.width ?: constraints.minWidth, pane?.height ?: constraints.minHeight) {
                    pane?.placeRelative(0, 0)
                }
            }
        }
    }
}

/** A vertical selection rail. Place it next to the selected destination. */
@Composable
fun SideBar(
    items: kotlin.collections.List<NavigationItem>,
    modifier: Modifier = Modifier,
    activeKey: String? = null,
    defaultActiveKey: String? = null,
    width: Dp = 105.dp,
    onChange: (String) -> Unit = {},
) = SideBar(items, modifier, activeKey, defaultActiveKey, width, SideBarStyle(), onChange)

data class SideBarStyle(
    val cornerRadius: Dp = 8.dp,
    val background: Color? = null,
    val badges: Map<String, String?> = emptyMap(),
    val title: (@Composable (NavigationItem) -> Unit)? = null,
)

@Composable
fun SideBar(
    items: kotlin.collections.List<NavigationItem>,
    modifier: Modifier = Modifier,
    activeKey: String? = null,
    defaultActiveKey: String? = null,
    width: Dp = 105.dp,
    style: SideBarStyle,
    onChange: (String) -> Unit = {},
) {
    var selected by remember { mutableStateOf(defaultActiveKey) }
    val current = activeKey ?: selected ?: items.firstOrNull()?.key
    val theme = AntTheme.current
    val radius = style.cornerRadius.coerceAtLeast(0.dp)
    BoxWithConstraints(modifier.width(width)) {
        val background = Modifier.background(style.background ?: theme.fillGrey)
        val bounded = constraints.hasBoundedHeight
        val track = if (bounded) {
            Modifier.fillMaxHeight().then(background).verticalScroll(rememberScrollState())
        } else background
        Column(track.fillMaxWidth().selectableGroup()) {
            items.forEachIndexed { index, item ->
                val active = item.key == current
                Box(
                    Modifier.fillMaxWidth()
                        .then(if (active) Modifier.background(theme.fillBase) else Modifier)
                        .sideBarCorners(radius, theme.fillBase, items.getOrNull(index - 1)?.key == current,
                            items.getOrNull(index + 1)?.key == current)
                        .selectable(active, interactionSource = null, indication = null, enabled = !item.disabled, role = Role.Tab) {
                            if (!active) {
                                selected = item.key
                                onChange(item.key)
                            }
                        }.padding(horizontal = 12.dp, vertical = 16.dp),
                ) {
                    Badge(text = style.badges[item.key], dot = style.badges.containsKey(item.key) && style.badges[item.key] == null,
                        right = (-4).dp) {
                        Box(Modifier.alpha(if (item.disabled) 0.4f else 1f)) {
                            if (active) Box(Modifier.matchParentSize().drawBehind {
                                drawRoundRect(theme.brandPrimary, androidx.compose.ui.geometry.Offset(-12.dp.toPx(), 0f),
                                    androidx.compose.ui.geometry.Size(2.dp.toPx(), size.height),
                                    androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                            })
                            ProvideAntTextStyle(TextStyle(fontSize = 13.sp,
                                color = if (active) theme.brandPrimary else theme.colorTextBase)) {
                                if (style.title != null) style.title.invoke(item) else Text(item.title)
                            }
                        }
                    }
                }
            }
            if (bounded && items.isNotEmpty() && items.last().key == current) {
                Spacer(Modifier.fillMaxWidth().height(radius).sideBarCorners(radius, theme.fillBase, top = true, bottom = false))
            }
        }
    }
}

private fun Modifier.sideBarCorners(radius: Dp, color: Color, top: Boolean, bottom: Boolean): Modifier =
    drawBehind {
        val r = radius.toPx().coerceAtMost(minOf(size.width, size.height))
        if (r <= 0f) return@drawBehind
        val x = size.width - r
        val k = 0.55228475f
        if (top) drawPath(Path().apply {
            moveTo(x, 0f)
            lineTo(x + r, 0f)
            lineTo(x + r, r)
            cubicTo(x + r, r * (1f - k), x + r * k, 0f, x, 0f)
            close()
        }, color)
        if (bottom) drawPath(Path().apply {
            val y = size.height
            moveTo(x, y)
            lineTo(x + r, y)
            lineTo(x + r, y - r)
            cubicTo(x + r, y - r * (1f - k), x + r * k, y, x, y)
            close()
        }, color)
    }

/**
 * CSS `flex: auto` children in a non-wrapping row: each child starts at its intrinsic width and
 * receives an equal share of the space left in [viewport]; overflowing rows keep intrinsic widths.
 */
@Composable
internal fun FlexAutoRow(viewport: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val intrinsic = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val free = viewport - intrinsic.sum()
        val share = if (free > 0 && measurables.isNotEmpty()) free / measurables.size else 0
        var remainder = if (free > 0 && measurables.isNotEmpty()) free - share * measurables.size else 0
        val placeables = measurables.mapIndexed { i, m ->
            val extra = share + if (remainder > 0) { remainder--; 1 } else 0
            val w = intrinsic[i] + extra
            m.measure(androidx.compose.ui.unit.Constraints.fixedWidth(w).copy(maxHeight = constraints.maxHeight))
        }
        val height = placeables.maxOfOrNull { it.height } ?: 0
        layout(placeables.sumOf { it.width }, height) {
            var x = 0
            placeables.forEach { p -> p.placeRelative(x, (height - p.height) / 2); x += p.width }
        }
    }
}
