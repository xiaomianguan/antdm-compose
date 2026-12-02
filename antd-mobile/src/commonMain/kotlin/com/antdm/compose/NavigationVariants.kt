package com.antdm.compose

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
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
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
) = VariantTabs(items, modifier, activeKey, defaultActiveKey, onChange, content, capsule = true)

@Composable
fun JumboTabs(
    items: kotlin.collections.List<NavigationItem>,
    modifier: Modifier = Modifier,
    activeKey: String? = null,
    defaultActiveKey: String? = null,
    onChange: (String) -> Unit = {},
    content: (@Composable (NavigationItem) -> Unit)? = null,
) = VariantTabs(items, modifier, activeKey, defaultActiveKey, onChange, content, capsule = false)

@Composable
private fun VariantTabs(
    items: kotlin.collections.List<NavigationItem>,
    modifier: Modifier,
    activeKey: String?,
    defaultActiveKey: String?,
    onChange: (String) -> Unit,
    content: (@Composable (NavigationItem) -> Unit)?,
    capsule: Boolean,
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
        if (!capsule || viewport == 0 || maximum == Int.MAX_VALUE || maximum == 0) return@LaunchedEffect
        val logicalCenter = if (rightToLeft) viewport + maximum - center else center
        val target = (logicalCenter - viewport / 2f).roundToInt().coerceIn(0, maximum)
        scroll.animateScrollTo(target)
    }
    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        Row(
            Modifier.fillMaxWidth()
                .then(
                    if (capsule) Modifier.sideBorders(theme.borderColorBase, bottom = 1.dp)
                        .scrollEdgeFade(scroll, theme.fillBase, 30.dp, Orientation.Horizontal)
                    else Modifier,
                )
                .horizontalScroll(scroll).selectableGroup()
                .padding(horizontal = if (capsule) 6.dp else 8.dp, vertical = if (capsule) 12.dp else 0.dp),
            horizontalArrangement = if (capsule) Arrangement.SpaceAround else Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                val isSelected = item == current
                val click = Modifier.selectable(isSelected, enabled = !item.disabled, role = Role.Tab) {
                    if (!isSelected) {
                        selected = item.key
                        onChange(item.key)
                    }
                }.alpha(if (item.disabled) 0.5f else 1f)
                if (capsule) {
                    Box(
                        Modifier.onPlaced {
                            if (isSelected) activeCenter = it.positionInParent().x + it.size.width / 2f + inset
                        }.padding(horizontal = 6.dp),
                    ) {
                        Text(
                            item.title,
                            click.background(if (isSelected) theme.brandPrimary else theme.fillGrey, RoundedCornerShape(20.dp))
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            style = TextStyle(fontSize = 15.sp, color = if (isSelected) theme.colorTextBaseInverse else theme.colorTextBase),
                            maxLines = 1,
                        )
                    }
                } else Column(click.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        item.title, Modifier.padding(horizontal = 4.dp),
                        style = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, color = if (isSelected) theme.brandPrimary else theme.colorTextBase),
                        maxLines = 1,
                    )
                    item.description?.let {
                        Text(
                            it,
                            Modifier.background(if (isSelected) theme.brandPrimary else theme.fillGrey, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp),
                            style = TextStyle(color = if (isSelected) theme.colorTextBaseInverse else theme.colorTextCaption),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        if (!capsule) Divider(thickness = 1.dp)
        if (current != null && content != null) key(current.key) {
            Box(Modifier.fillMaxWidth().padding(12.dp)) { content(current) }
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
) {
    var selected by remember { mutableStateOf(defaultActiveKey) }
    val current = items.find { it.key == (activeKey ?: selected) } ?: items.firstOrNull { !it.disabled }
    val theme = AntTheme.current
    Column(modifier.width(width).fillMaxHeight().background(theme.fillGrey).verticalScroll(rememberScrollState()).selectableGroup()) {
        items.forEach { item ->
            val active = item == current
            Box(
                Modifier.fillMaxWidth().background(if (active) theme.fillBase else theme.fillGrey)
                    .selectable(active, enabled = !item.disabled, role = Role.Tab) {
                        if (!active) {
                            selected = item.key
                            onChange(item.key)
                        }
                    },
            ) {
                if (active) Box(Modifier.matchParentSize()) {
                    Spacer(Modifier.width(2.dp).fillMaxHeight().background(theme.brandPrimary, RoundedCornerShape(2.dp)))
                }
                Text(
                    item.title,
                    Modifier.padding(horizontal = 12.dp, vertical = 16.dp).alpha(if (item.disabled) 0.4f else 1f),
                    style = TextStyle(color = if (active) theme.brandPrimary else theme.colorTextBase),
                )
            }
        }
    }
}
