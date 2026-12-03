package com.antdm.showcase.demos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

private val CategoryTabs = listOf(Tab("水果", "fruits"), Tab("蔬菜", "vegetables"), Tab("动物", "animals"))
private val CategoryContent = listOf("菠萝", "西红柿", "蚂蚁")
private val CoffeeTabs = listOf("Espresso", "Coffee Latte", "Cappuccino", "Americano", "Flat White", "Caramel Macchiato", "Cafe Mocha")
    .mapIndexed { index, title -> Tab(title, (index + 1).toString()) }
private val LongTabs = listOf("超长的tab111", "超长的tab2", "超长的tab333", "超长的tab4444", "超长的tab55555")
    .mapIndexed { index, title -> Tab(title, (index + 1).toString()) }

@Composable
fun TabsDemo() {
    var showAnchors by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            TabsWithContent(CategoryTabs, CategoryContent)
        }
        WebExampleBlock("超长自动滚动", contentPadding = 0.dp) {
            TabsWithContent(CoffeeTabs, CoffeeTabs.mapIndexed { index, _ -> "${index + 1}" })
        }
        WebExampleBlock("没有内容区", contentPadding = 0.dp) { TabsStrip(CategoryTabs) }
        WebExampleBlock("禁用状态", contentPadding = 0.dp) {
            TabsStrip(CategoryTabs.map { if (it.key == "animals") it.copy(disabled = true) else it })
        }
        WebExampleBlock("搭配 Badge 使用", contentPadding = 0.dp) {
            TabsWithContent(CategoryTabs, CategoryContent, renderTitle = { tab ->
                if (tab.key == "animals") {
                    Badge(text = "1", top = 8.dp, right = (-10).dp) { Text(tab.title) }
                } else Text(tab.title)
            })
        }
        WebExampleBlock("自定义选中项下划线长度", contentPadding = 0.dp) {
            TabsWithContent(LongTabs, LongTabs.mapIndexed { index, _ -> "${index + 1}" }, fixedLineWidth = 20.dp)
        }
        WebExampleBlock("自定义字体大小", contentPadding = 0.dp) {
            TabsStrip(CategoryTabs, textStyle = TextStyle(fontSize = 13.sp))
        }
        WebExampleBlock("自定义拓展图标", contentPadding = 0.dp) {
            TabsStrip(LongTabs, trailing = {
                Icon(MobileIcon.AppstoreOutline, Modifier.padding(horizontal = 12.dp), size = 17.sp, color = AntTheme.current.colorTextBase)
            })
        }
        WebExampleBlock("配合 Swiper 实现手势滑动", contentPadding = 0.dp) {
            var active by remember { mutableIntStateOf(1) }
            val carousel = rememberCarouselState(1)
            TabsStrip(CategoryTabs, selectedIndex = active, onSelect = { _, index ->
                active = index
                carousel.goTo(index)
            })
            Swiper(3, Modifier.fillMaxWidth().height(120.dp), state = carousel, loop = true,
                showIndicator = false, onIndexChange = { active = it },
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(CategoryContent[it], style = TextStyle(fontSize = 24.sp, color = AntTheme.current.colorTextCaption))
                }
            }
        }
        WebExampleBlock("作为页面滚动的导航") {
            Button("打开滚动导航", onPress = { showAnchors = true })
        }
        WebExampleBlock("RTL", contentPadding = 0.dp) { RtlTabs() }
    }
    Popup(showAnchors, onClose = { showAnchors = false }, modifier = Modifier.fillMaxSize()) {
        AnchorTabs(onClose = { showAnchors = false })
    }
}

@Composable
private fun TabsWithContent(
    tabs: kotlin.collections.List<Tab>,
    labels: kotlin.collections.List<String>,
    fixedLineWidth: androidx.compose.ui.unit.Dp? = null,
    renderTitle: (@Composable (Tab) -> Unit)? = null,
) {
    var active by remember { mutableIntStateOf(0) }
    TabsStrip(
        tabs, selectedIndex = active, onSelect = { _, index -> active = index },
        lineMode = if (fixedLineWidth == null) TabsLineMode.Auto else TabsLineMode.Fixed,
        fixedLineWidth = fixedLineWidth ?: 30.dp,
        renderTitle = renderTitle,
    )
    Text(labels[active], Modifier.padding(12.dp))
}

@Composable
private fun RtlTabs() {
    var rtl by remember { mutableStateOf(true) }
    var mode by remember { mutableStateOf(TabsLineMode.Auto) }
    var active by remember { mutableIntStateOf(0) }
    Switch(
        checked = rtl,
        checkedChildren = { Text("RTL") },
        unCheckedChildren = { Text("LTR") },
        onChange = { rtl = it },
    )
    Divider()
    Text("activeLineMode:")
    RadioGroup(value = mode, onChange = { if (it is TabsLineMode) mode = it }) {
        Space {
            TabsLineMode.entries.forEach { option ->
                Radio(value = option) { Text(option.name.lowercase()) }
            }
        }
    }
    Divider()
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        TabsStrip(CoffeeTabs, Modifier.padding(top = 12.dp), selectedIndex = active,
            onSelect = { _, index -> active = index }, lineMode = mode)
        Text("${active + 1}", Modifier.padding(12.dp))
    }
}

@Composable
private fun AnchorTabs(onClose: () -> Unit) {
    val anchors = listOf("第一项", "第二项", "第三项", "第四项").map { Tab(it) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val paragraph = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec a leo id nunc fringilla vulputate. " +
        "Sed quis ultrices tortor. Etiam sollicitudin dictum velit at luctus. Nam porta suscipit erat, ac gravida nibh dignissim sed."
    Column(Modifier.fillMaxSize()) {
        NavBar("作为页面滚动的导航", safeArea = true, onBack = onClose)
        TabsStrip(anchors, selectedIndex = list.firstVisibleItemIndex,
            onSelect = { _, index -> scope.launch { list.scrollToItem(index) } })
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list) {
            itemsIndexed(anchors) { _, tab ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                    Text(tab.title, Modifier.padding(vertical = 12.dp),
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold))
                    Text(List(8) { paragraph }.joinToString(" "))
                }
            }
        }
        SafeArea(SafeAreaPosition.Bottom)
    }
}
