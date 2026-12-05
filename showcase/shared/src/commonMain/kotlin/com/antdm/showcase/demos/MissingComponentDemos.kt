package com.antdm.showcase.demos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.internal.PlatformBack
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SideBarOptions = listOf("选项一", "选项二", "选项三").mapIndexed { index, title ->
    NavigationItem("key${index + 1}", title)
}
@Composable internal fun WebCapsuleTabsDemo() {
    val categories = listOf(
        NavigationItem("fruits", "水果"), NavigationItem("vegetables", "蔬菜"), NavigationItem("animals", "动物"),
    )
    val coffees = listOf("Espresso", "Coffee Latte", "Cappuccino", "Americano", "Flat White", "Caramel Macchiato", "Cafe Mocha")
    Column(Modifier.verticalScroll(rememberScrollState())) {
        ListHeader("基础用法")
        CapsuleTabs(categories) { Text(when (it.key) {
            "fruits" -> "菠萝"
            "vegetables" -> "西红柿"
            else -> "蚂蚁"
        }) }
        ListHeader("超长自动滑动")
        CapsuleTabs(coffees.mapIndexed { index, name -> NavigationItem((index + 1).toString(), name) }) { Text(it.key) }
        ListHeader("没有内容区")
        CapsuleTabs(categories)
        ListHeader("禁用状态")
        CapsuleTabs(categories.map { if (it.key == "animals") it.copy(disabled = true) else it })
    }
}

@Composable internal fun WebJumboTabsDemo() {
    val categories = listOf("水果", "蔬菜", "动物").map { NavigationItem(it, description = "描述文案") }
    val longTabs = listOf("Espresso", "Coffee Latte", "Cappuccino", "Americano", "Flat White", "Caramel Macchiato", "Cafe Mocha")
        .mapIndexed { index, title -> NavigationItem((index + 1).toString(), title, "描述文案") }
    val headers = listOf("水果", "蔬菜", "昆虫", "花卉", "鸟类", "人类")
        .map { NavigationItem(it, description = "描述文案") }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            JumboTabs(categories) { item -> Text(when (item.key) {
                "水果" -> "菠萝"
                "蔬菜" -> "西红柿"
                else -> "蚂蚁"
            }) }
        }
        WebExampleBlock("超长自动滑动", contentPadding = 0.dp) {
            JumboTabs(longTabs, defaultActiveKey = "1") { Text(it.key) }
        }
        WebExampleBlock("没有内容区", contentPadding = 0.dp) {
            JumboTabs(headers)
        }
        WebExampleBlock("禁用状态", contentPadding = 0.dp) {
            JumboTabs(categories.map { if (it.key == "动物") it.copy(disabled = true) else it })
        }
    }
}

@Composable internal fun WebSideBarDemo() {
    val modes = listOf("基础", "样式", "内容切换", "滚动联动")
    var mode by remember { mutableStateOf(modes[0]) }
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize()) {
        Segmented(modes.map { SegmentedOption(it) }, Modifier.padding(12.dp), value = mode, block = true,
            onChange = { mode = it })
        when (mode) {
            modes[0] -> Column(Modifier.verticalScroll(rememberScrollState())) {
                WebExampleBlock("基础用法", contentPadding = 0.dp) { SideBar(SideBarOptions) }
                WebExampleBlock("搭配 Badge 使用", contentPadding = 0.dp) {
                    SideBar(SideBarOptions, style = SideBarStyle(badges = mapOf("key1" to null, "key2" to "5", "key3" to "99+")))
                }
                WebExampleBlock("禁用状态", contentPadding = 0.dp) {
                    SideBar(SideBarOptions.map { if (it.key == "key3") it.copy(disabled = true) else it })
                }
            }
            modes[1] -> Column(Modifier.verticalScroll(rememberScrollState())) {
                WebExampleBlock("选项带数字", contentPadding = 0.dp) {
                    val items = listOf(NavigationItem("1", "选项一"), NavigationItem("2", "选项二有点长它折行了"))
                    SideBar(items, style = SideBarStyle(title = { item ->
                        val label = androidx.compose.ui.text.buildAnnotatedString {
                            append(item.title)
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = theme.colorTextCaption))
                            append(if (item.key == "1") "(8)" else "(5)")
                            pop()
                        }
                        Text(label)
                    }))
                }
                WebExampleBlock("自定义列宽", contentPadding = 0.dp) { SideBar(SideBarOptions, width = 120.dp) }
                WebExampleBlock("自定义选中项圆角", contentPadding = 0.dp) {
                    SideBar(SideBarOptions, style = SideBarStyle(cornerRadius = 0.dp))
                }
            }
            modes[2] -> {
                var active by remember { mutableStateOf("key1") }
                Row(Modifier.fillMaxSize().background(theme.fillBase)) {
                    SideBar(SideBarOptions, activeKey = active, onChange = { active = it })
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        Text("页面 ${active.last()}", style = TextStyle(fontSize = 32.sp, color = theme.colorIconBase))
                    }
                }
            }
            else -> LinkedSideBarExample()
        }
    }
}

@Composable
private fun LinkedSideBarExample() {
    val items = listOf("第一项", "第二项", "第三项", "第四项").mapIndexed { index, title ->
        NavigationItem((index + 1).toString(), title)
    }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val offsets = remember { mutableStateMapOf<String, Int>() }
    val active by remember {
        derivedStateOf { items.lastOrNull { (offsets[it.key] ?: Int.MAX_VALUE) <= scroll.value }?.key ?: "1" }
    }
    Row(Modifier.fillMaxSize().background(AntTheme.current.fillBase)) {
        SideBar(items, activeKey = active, onChange = { key ->
            offsets[key]?.let { scope.launch { scroll.scrollTo(it) } }
        })
        Column(Modifier.weight(1f).verticalScroll(scroll).padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
            items.forEach { item ->
                Column(Modifier.onPlaced { offsets[item.key] = it.positionInParent().y.toInt() }) {
                    Text(item.title, Modifier.padding(vertical = 12.dp), style = TextStyle(fontSize = 20.sp))
                    repeat(8) {
                        Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Duis vitae sem nec metus feugiat fermentum. Integer id lorem at arcu consequat porttitor. Suspendisse potenti. Maecenas at vestibulum erat. ")
                    }
                }
            }
        }
    }
}

@Composable internal fun WebCheckListDemo() {
    val items = listOf("A", "B", "C").map { CheckListOption(it, it) }
    var visible by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf("A") }
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            CheckList(
                items.map { it.copy(disabled = it.value == "C") } + CheckListOption("D", "D", readOnly = true),
                defaultValue = setOf("B"),
            )
        }
        WebExampleBlock("多选", contentPadding = 0.dp) {
            CheckList(items, multiple = true, defaultValue = setOf("B", "C"))
        }
        WebExampleBlock("自定义选中图标", contentPadding = 0.dp) {
            CheckList(items, defaultValue = setOf("B"), activeIcon = {
                Icon(MobileIcon.SmileOutline, size = 18.sp, color = AntTheme.current.brandPrimary)
            })
        }
        WebExampleBlock("自定义列表右侧区域", contentPadding = 0.dp) {
            CheckList(items, defaultValue = setOf("B"), trailingContent = { _, active ->
                Icon(
                    if (active) MobileIcon.CheckCircleFill else MobileIcon.CheckCircleOutline,
                    size = 18.sp,
                    color = AntTheme.current.brandPrimary,
                )
            })
        }
        WebExampleBlock("整组只读", contentPadding = 0.dp) {
            CheckList(items.take(2), readOnly = true, defaultValue = setOf("B"))
        }
        WebExampleBlock("整组禁用", contentPadding = 0.dp) {
            CheckList(items.take(2), disabled = true)
        }
        WebExampleBlock("Popup + SearchBar + CheckList 组合使用") {
            Space(align = SpaceAlign.Center) {
                Button("显示面板", onPress = { visible = true })
                Text("你选择了 $selected")
            }
        }
    }
    Popup(visible, onClose = { visible = false }, closeOnMaskClick = true) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
            SearchBar(
                modifier = Modifier.padding(12.dp),
                placeholder = "输入文字过滤选项",
                value = query,
                onChange = { query = it },
            )
            Column(Modifier.height(300.dp).verticalScroll(rememberScrollState())) {
                CheckList(
                    ('A'..'H').map(Char::toString).filter { query in it }.map { CheckListOption(it, it) },
                    value = setOf(selected),
                    onChange = {
                        selected = it.firstOrNull().orEmpty()
                        visible = false
                    },
                )
            }
        }
    }
}

@Composable
internal fun WebFooterDemo() {
    val links = listOf(FooterLink("阿里云", "https://www.aliyun.com/"), FooterLink("支付宝", "https://www.antgroup.com/"))
    val chips = listOf("蚂蚁借呗", "备用金", "蚂蚁花呗").map { FooterChip(it) }
    val copyright = "@ 2004-2020 Alipay.com All rights reserved"
    val label = "没有更多了"
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础页脚") { Footer(label = label) }
        WebExampleBlock("自定义 label") {
            Footer(labelContent = {
                Space(horizontalGap = 4.dp, align = SpaceAlign.Center) {
                    Icon(MobileIcon.HandPayCircleOutline, size = 14.sp, color = AntTheme.current.colorIconBase)
                    Text("蚂蚁财富")
                }
            })
        }
        WebExampleBlock("带内容的页脚") { Footer { Text(copyright) } }
        WebExampleBlock("带链接的页脚") { Footer(links = links.take(1)) }
        WebExampleBlock("通过点击事件跳转") {
            Footer(links = links, onLinkClick = { link, _ -> Toast.show("跳转到${link.href}") })
        }
        WebExampleBlock("带标签的页脚") { Footer(chips = chips) }
        WebExampleBlock("标签可点击") {
            Footer(chips = chips.map { it.copy(linked = true) }, onChipClick = { chip, _ ->
                Toast.show("${chip.text}被点击了")
            })
        }
        WebExampleBlock("组合使用") {
            Footer(label = label, links = links, chips = chips) { Text(copyright) }
        }
    }
}

@Composable
internal fun WebEllipsisDemo() {
    val sample = "蚂蚁的企业级产品是一个庞大且复杂的体系。这类产品不仅量级巨大且功能复杂，而且变动和并发频繁，常常需要设计与开发能够快速的做出响应。同时这类产品中有存在很多类似的页面以及组件，可以通过抽象得到一些稳定且高复用性的内容。"
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("尾部省略") {
            Ellipsis(sample)
        }
        WebExampleBlock("头部省略") {
            Ellipsis(sample, direction = EllipsisDirection.Start)
        }
        WebExampleBlock("中间省略") {
            Ellipsis(sample, direction = EllipsisDirection.Middle)
        }
        WebExampleBlock("多行省略") {
            Ellipsis(sample, rows = 3)
        }
        WebExampleBlock("展开收起") {
            Ellipsis(sample, expandText = "展开", collapseText = "收起", onExpand = {
                Toast.show(if (it) "展开了" else "收起了")
            })
        }
        WebExampleBlock("仅展开") {
            Space(vertical = true, block = true) {
                for (direction in listOf(EllipsisDirection.End, EllipsisDirection.Start, EllipsisDirection.Middle)) {
                    Ellipsis(sample, direction = direction, expandText = "展开")
                }
            }
        }
        WebExampleBlock("默认展开") {
            Ellipsis(sample, defaultExpanded = true, expandText = "展开", collapseText = "收起")
        }
        WebExampleBlock("emoji") {
            Ellipsis("🎉".repeat(26), expandText = "展开", collapseText = "收起")
        }
        WebExampleBlock("这是一个使用icon的例子") {
            Ellipsis(
                sample, expandText = "展开", collapseText = "收起",
                expandIcon = { Icon(MobileIcon.DownOutline, size = 14.sp, color = theme.brandPrimary) },
                collapseIcon = { Icon(MobileIcon.UpOutline, size = 14.sp, color = theme.brandPrimary) },
            )
        }
    }
}

@Composable internal fun WebDialogDemo() {
    var visible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val poem = "人在天边月上明"
    val longPoem = "$poem，风初紧，吹入画帘旌"
    val ok = listOf(listOf(DialogAction("我知道了")))
    fun toast(message: String, icon: ToastType? = null) {
        Toast.show(ToastOptions(content = message, iconType = icon, position = ToastPosition.Bottom))
    }
    fun alert(message: String, closeOnMaskClick: Boolean = false, afterClose: () -> Unit = {}) {
        showDialog(actionRows = ok, closeOnAction = true, closeOnMaskClick = closeOnMaskClick, afterClose = afterClose) {
            Text(message)
        }
    }
    fun submit(success: Boolean) {
        showDialog(
            actionRows = listOf(listOf(DialogAction("取消"), DialogAction("确认", bold = true) {
                delay(3_000)
                if (success) toast("提交成功", ToastType.Success) else toast("提交失败", ToastType.Fail)
                success
            })),
            closeOnAction = true,
        ) { Text("是否提交申请") }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(vertical = true, block = true) {
                Button("最简单的小对话框", block = true, onPress = { alert(poem) })
                Button("点击遮罩关闭", block = true, onPress = { alert("点击遮罩关闭", closeOnMaskClick = true) })
            }
        }
        WebExampleBlock("操作按钮") {
            Space(vertical = true, block = true) {
                Button("自定义按钮", block = true, onPress = {
                    showDialog(
                        actionRows = listOf(
                            listOf(DialogAction("在线阅读")),
                            listOf(DialogAction("下载文件")),
                            listOf(DialogAction("取消"), DialogAction("删除", bold = true, danger = true)),
                        ),
                        closeOnAction = true,
                    ) { Text(longPoem) }
                })
                Text("如果你想完全自由地控制按钮区域，那么可以通过 actions 参数来自定义操作按钮，当传入一个二级数组时，可以在同一行内并排放置多个按钮", style = TextStyle(color = AntTheme.current.colorTextCaption))
                Divider()
                Button("异步操作执行成功", block = true, onPress = { submit(true) })
                Button("异步操作执行失败", block = true, onPress = { submit(false) })
                Text("onAction、onConfirm、onCancel、onClick 这些事件函数都支持返回一个 Promise，通过这种方式，可以让按钮在执行异步操作的时候变为加载状态", style = TextStyle(color = AntTheme.current.colorTextCaption))
            }
        }
        WebExampleBlock("内容区域") {
            Space(vertical = true, block = true) {
                Button("自定义内容区域", block = true, onPress = {
                    showDialog(
                        title = "注意", actionRows = ok, closeOnAction = true,
                        header = { Icon(MobileIcon.ExclamationCircleFill, size = 64.sp, color = AntTheme.current.brandWarning) },
                    ) {
                        Column {
                            Text("请用手机拍摄手持工牌照，注意保持照片清晰")
                            Text("详情说明请查阅操作指引")
                        }
                    }
                })
                Button("有标题和图片", block = true, onPress = {
                    showDialog(
                        title = "手持工牌照示例", actionRows = ok, closeOnAction = true,
                        imageUrl = "https://gw.alipayobjects.com/mdn/rms_efa86a/afts/img/A*SE7kRojatZ0AAAAAAAAAAAAAARQnAQ",
                    ) { Text("请用手机拍摄手持工牌照，注意保持照片清晰") }
                })
                Button("超长文本", block = true, onPress = {
                    showDialog(
                        title = "提示",
                        actionRows = listOf(listOf(DialogAction("取消"), DialogAction("确认", bold = true))),
                        closeOnAction = true,
                    ) { Text(List(30) { longPoem }.joinToString("\n\n")) }
                })
            }
        }
        WebExampleBlock("获取点击结果") {
            Space(vertical = true, block = true) {
                Button("等待 alert 完成", block = true, onPress = { alert(poem, afterClose = { toast("已关闭") }) })
                Text("alert 和 confirm 方法都会返回一个 Promise，你可以通过这个 Promise 实现等待弹窗关闭", style = TextStyle(color = AntTheme.current.colorTextCaption))
                Divider()
                Button("等待 confirm 完成", block = true, onPress = {
                    showConfirmDialog(
                        onResult = { toast(if (it) "点击了确认" else "点击了取消") },
                    ) { Text(poem) }
                })
                Text("confirm 返回的是 Promise<boolean> 你可以通过这个 boolean 来判断用户是点击的确认还是取消", style = TextStyle(color = AntTheme.current.colorTextCaption))
            }
        }
        WebExampleBlock("声明式") {
            Space(vertical = true, block = true) {
                Button("显示对话框", block = true, onPress = { visible = true })
                Text("你可以手动控制 visible 状态", style = TextStyle(color = AntTheme.current.colorTextCaption))
            }
        }
        WebExampleBlock("自定义关闭操作") {
            Space(vertical = true, block = true) {
                Button("显示对话框", block = true, onPress = {
                    var tried = false
                    lateinit var handler: DialogHandle
                    handler = showDialog(actionRows = listOf(listOf(DialogAction("关闭") {
                        if (tried) handler.close() else {
                            tried = true
                            toast("再试一下")
                        }
                        false
                    }))) { Text(longPoem) }
                })
                Text("你可以根据需求，自定义关闭弹窗的时机", style = TextStyle(color = AntTheme.current.colorTextCaption))
            }
        }
        WebExampleBlock("关闭所有对话框") {
            Button("连续展示对话框", block = true, onPress = {
                scope.launch {
                    repeat(3) { index ->
                        if (index > 0) delay(500)
                        showDialog(actionRows = ok, closeOnAction = true) {
                            Button("close all", onPress = ::clearDialogs)
                        }
                    }
                }
            })
        }
    }
    Dialog(
        visible, onClose = { visible = false }, actionRows = ok, closeOnAction = true,
    ) { Text(poem) }
}

internal const val DemoPhoto = "https://images.unsplash.com/photo-1567945716310-4745a6b7844b?auto=format&fit=crop&w=800&q=60"

@Composable internal fun WebImageDemo() {
    val source = "https://images.unsplash.com/photo-1567945716310-4745a6b7844b?ixid=MnwxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8&ixlib=rb-1.2.1&auto=format&fit=crop&w=1500&q=60"
    val lazySource = "https://images.unsplash.com/photo-1620476214170-1d8080f65cdb?ixid=MnwxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8&ixlib=rb-1.2.1&auto=format&fit=crop&w=3150&q=80"
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Image(source, Modifier.fillMaxWidth().aspectRatio(1500f / 1053f))
        }
        WebExampleBlock("多种填充模式") {
            Space(wrap = true) {
                for (fit in listOf(ContentScale.FillBounds, ContentScale.Fit, ContentScale.Crop, ContentScale.Inside, ContentScale.None)) {
                    Image(source, Modifier.size(100.dp), contentScale = fit)
                }
            }
        }
        WebExampleBlock("自定义圆角") {
            Space(wrap = true) {
                for (radius in listOf(4, 8, 32)) {
                    Image(source, Modifier.size(64.dp).clip(RoundedCornerShape(radius.dp)), contentScale = ContentScale.Crop)
                }
            }
        }
        WebExampleBlock("通过 CSS 变量统一设置图片大小") {
            Space(wrap = true) { repeat(3) { Image(source, Modifier.size(90.dp, 60.dp)) } }
        }
        WebExampleBlock("加载失败") {
            Image("https://ant-design-mobile.antgroup.com/404", Modifier.size(100.dp))
        }
        WebExampleBlock("懒加载") {
            Image(lazySource, Modifier.fillMaxWidth().aspectRatio(1.5f), lazy = true, contentDescription = "懒加载照片")
        }
    }
}

@Composable
internal fun WebInfiniteScrollDemo() {
    val examples = listOf("基础", "搜索", "虚拟列表", "失败重试", "自定义内容")
    var example by remember { mutableStateOf(examples.first()) }
    Column(Modifier.fillMaxSize()) {
        Segmented(examples.map { SegmentedOption(it) }, modifier = Modifier.padding(12.dp), value = example, block = true, onChange = { example = it })
        key(example) {
            InfiniteScrollExample(example)
        }
    }
}

private const val InfiniteScrollAvatar =
    "https://images.unsplash.com/photo-1548532928-b34e3be62fc6?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ"

@Composable
private fun InfiniteScrollExample(example: String) {
    var query by remember { mutableStateOf("") }
    var generation by remember { mutableIntStateOf(0) }
    Column {
        if (example == "搜索") {
            fun search() { generation++ }
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchBar(
                    modifier = Modifier.weight(1f), value = query,
                    placeholder = "搜索数据", onChange = { query = it }, onSubmit = { search() },
                )
                Button("搜索", type = ButtonType.Primary, size = ButtonSize.Small, onPress = ::search)
            }
        }
        key(generation) {
            val state = rememberLazyListState()
            var pages by remember { mutableIntStateOf(0) }
            var failNext by remember { mutableStateOf(example == "失败重试") }
            val term = remember { query.trim() }
            val matches = remember(term) { ('A'..'Q').map(Char::toString).filter { term.isEmpty() || it.contains(term, ignoreCase = true) } }
            val virtualized = example == "虚拟列表"
            val itemCount = pages * matches.size + if (virtualized) 20 else 0
            val hasMore = pages < 5
            val progress = rememberInfiniteScrollState(state, hasMore, threshold = 1) {
                delay(if (virtualized) 2_000 else 800)
                if (failNext) {
                    failNext = false
                    error("Mock paging failure")
                }
                pages = if (matches.isEmpty()) 5 else pages + 1
            }
            LazyColumn(
                state = state,
                modifier = if (virtualized) Modifier.semantics { stateDescription = "$itemCount items" } else Modifier,
            ) {
                items(itemCount, key = { it }) { index ->
                    if (virtualized) {
                        ListItem(
                            modifier = Modifier.height(70.dp),
                            thumb = { Avatar(InfiniteScrollAvatar, size = 40.dp, radius = 20.dp) },
                            description = "Deserunt dolor ea eaque eos",
                        ) { Text("Novalee Spicer $index") }
                    } else ListItem(matches[index % matches.size])
                }
                item {
                    InfiniteScroll(
                        progress, hasMore, retryText = "点击重试",
                        loading = {
                            if (virtualized) {
                                DotLoading(Modifier.semantics { contentDescription = "Loading more rows" })
                            } else if (example == "搜索" && pages == 0) Text("正在拼命加载数据")
                            else if (example == "自定义内容") Space(align = SpaceAlign.Center) {
                                Text("Loading")
                                DotLoading()
                            } else DotLoading()
                        },
                        finished = { Text(if (matches.isEmpty()) "没有搜索结果" else "没有更多了") },
                    )
                }
            }
        }
    }
}

// The web Popup uses mass 0.4, tension 300, and friction 30.
private val NumberKeyboardSlide = spring<IntOffset>(dampingRatio = 1.3693f, stiffness = 750f)

@Composable
internal fun WebNumberKeyboardDemo() {
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableIntStateOf(-1) }
    var lastSelected by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf(false) }
    val open: (Int) -> Unit = {
        selected = it
        lastSelected = it
    }
    val focusManager = LocalFocusManager.current
    val close: () -> Unit = {
        if (selected == 5) focusManager.clearFocus()
        if (selected in 0..5) Toast.show("closed")
        selected = -1
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            List {
                listOf("默认键盘", "带标题键盘", "带确认键盘", "乱序键盘", "弹窗内展示键盘")
                    .forEachIndexed { index, label ->
                        ListItem(label, onPress = { if (index == 4) dialog = true else open(index) })
                    }
                ListItem(onPress = { open(5) }, arrow = ListArrow.Empty) {
                    Input(value = input, readOnly = true, placeholder = "请输入内容", onFocus = { open(5) })
                }
            }
        }
        WebExampleBlock("自定义按钮", contentPadding = 0.dp) {
            List {
                listOf("自定义键盘", "多个自定义键盘", "带确认键盘", "多个自定义带确认键盘")
                    .forEachIndexed { index, label -> ListItem(label, onPress = { open(index + 6) }) }
            }
        }
    }
    Dialog(
        visible = dialog,
        onClose = { dialog = false; selected = -1 },
        actions = listOf(ModalAction("确定")),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Button("打开键盘", type = ButtonType.Primary, fill = ButtonFill.Outline, onPress = { open(4) })
        }
    }
    key(dialog) {
        Portal {
            PlatformBack(selected >= 0, close)
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.BottomCenter) {
                AnimatedVisibility(visible = selected >= 0, enter = slideInVertically(NumberKeyboardSlide) { it }, exit = slideOutVertically(NumberKeyboardSlide) { it }) {
                    val index = lastSelected
                    val keys = when (index) {
                        1, 6, 8 -> listOf(NumberKeyboardKey('-'))
                        3, 5 -> listOf(NumberKeyboardKey('X'))
                        7, 9 -> listOf(NumberKeyboardKey('-'), NumberKeyboardKey('.'))
                        else -> emptyList()
                    }
                    NumberKeyboard(
                        onInput = { if (index == 5) input += it else if (index < 5) Toast.show(it.toString()) },
                        onDelete = { if (index == 5) input = input.dropLast(1) else if (index < 5) Toast.show("delete") },
                        modifier = Modifier.navigationBarsPadding(),
                        onClose = close,
                        confirmText = if (index == 2 || index == 3 || index >= 8) "确定" else null,
                        title = if (index == 1) "数字键盘" else null,
                        customKeys = keys,
                        randomOrder = index == 3,
                        showCloseButton = index != 2,
                    )
                }
            }
        }
    }
}

@Composable
internal fun WebPasscodeInputDemo() {
    val titles = listOf("基础用法", "显示明文", "错误状态", "格子间距")
    val values = remember { mutableStateListOf("", "", "", "") }
    var selected by remember { mutableIntStateOf(-1) }
    var native by remember { mutableStateOf("") }
    var rtl by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).imePadding().verticalScroll(rememberScrollState()),
    ) {
        titles.forEachIndexed { index, label ->
            WebExampleBlock(label) {
                Space(vertical = true, block = true) {
                    PasscodeInput(
                        values[index], length = if (index == 1) 4 else 6,
                        masked = index != 1, error = index == 2 && values[index].length == 6,
                        separated = index == 3, focused = selected == index,
                        onPress = { selected = index },
                    )
                    if (index == 2) WebDemoDescription("尝试输入一些内容吧，当你输入完成时会提示错误")
                }
            }
        }
        WebExampleBlock("使用系统原生键盘") {
            PasscodeInput(native, masked = false, onChange = { native = it })
        }
        WebExampleBlock("输入框方向") {
            PasscodeInput(rtl, direction = LayoutDirection.Rtl, onChange = { rtl = it })
        }
    }
    Popup(selected >= 0, onClose = { selected = -1 }, closeOnMaskClick = true) {
        val index = selected
        NumberKeyboard(
            onInput = {
                if (index >= 0 && values[index].length < if (index == 1) 4 else 6) values[index] += it
            },
            onDelete = { if (index >= 0) values[index] = values[index].dropLast(1) },
            modifier = Modifier.navigationBarsPadding(),
            onClose = { selected = -1 },
        )
    }
}

private val VirtualAmount = Regex("(0|[1-9][0-9]{0,11})([.][0-9]{0,2})?")
private val VirtualAmountLeadingZero = Regex("^0+([0-9])")

@Composable
internal fun WebVirtualInputDemo() {
    val titles = listOf(
        "配合 NumberKeyboard 使用", "带清除按钮", "光标位置不可调整", "禁用状态",
        "右侧对齐", "自定义光标样式", "只支持两位小数的金额输入，配合 NumberKeyboard 使用",
    )
    val values = remember { mutableStateListOf("", "", "", "这是一个被禁用的输入框", "", "", "0") }
    val carets = remember { mutableStateListOf(0, 0, 0, 0, 0, 0, 1) }
    var selected by remember { mutableIntStateOf(-1) }
    var lastSelected by remember { mutableIntStateOf(0) }
    PlatformBack(selected >= 0) { selected = -1 }
    var keyboardHeight by remember { mutableIntStateOf(0) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        Column(
            Modifier.fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { selected = -1 } }
                .verticalScroll(rememberScrollState()),
        ) {
            val theme = AntTheme.current
            titles.forEachIndexed { index, title ->
                Text(
                    title,
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                    style = TextStyle(color = Color(0xFF697B8C), fontSize = 14.sp),
                )
                val movable = index == 0 || index == 1 || index == 6
                val requester = remember { BringIntoViewRequester() }
                val focused = selected == index
                var fieldSize by remember { mutableStateOf(IntSize.Zero) }
                LaunchedEffect(focused, keyboardHeight, fieldSize) {
                    if (focused && keyboardHeight > 0 && fieldSize.height > 0) {
                        requester.bringIntoView(
                            Rect(0f, 0f, fieldSize.width.toFloat(), (fieldSize.height + keyboardHeight).toFloat()),
                        )
                    }
                }
                VirtualInput(
                    values[index],
                    modifier = Modifier.bringIntoViewRequester(requester)
                        .onSizeChanged { fieldSize = it }
                        .background(theme.fillBase)
                        .padding(12.dp),
                    placeholder = "请输入内容",
                    disabled = index == 3,
                    focused = focused,
                    caretPosition = if (movable) carets[index] else values[index].length,
                    onCaretMove = if (movable) ({ carets[index] = it }) else null,
                    onPress = {
                        selected = index
                        lastSelected = index
                    },
                    onClear = if (index == 1) ({
                        values[index] = ""
                        carets[index] = 0
                    }) else null,
                    textAlign = if (index == 4) TextAlign.Right else TextAlign.Left,
                    caretWidth = if (index == 5) 1.dp else 2.dp,
                    caretColor = if (index == 5) Color(0xFF666666) else theme.brandPrimary,
                    fontSize = if (index == 6) 40.sp else 17.sp,
                )
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(viewportHeight))
        }
        AnimatedVisibility(
            visible = selected >= 0,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(NumberKeyboardSlide) { it },
            exit = slideOutVertically(NumberKeyboardSlide) { it },
        ) {
            val index = lastSelected
            fun edit(key: Char?) {
                val value = values[index]
                val movable = index == 0 || index == 1 || index == 6
                val offset = if (movable) carets[index].coerceIn(0, value.length) else value.length
                if (key == null && offset == 0) return
                val raw = if (key == null) value.removeRange(offset - 1, offset)
                    else value.substring(0, offset) + key + value.substring(offset)
                val edited = if (index == 6) {
                    val normalized = (if (raw.startsWith('.')) "0" + raw else raw)
                        .replace(VirtualAmountLeadingZero, "\$1")
                    if (normalized.isEmpty()) "0" else normalized.takeIf(VirtualAmount::matches) ?: return
                } else raw
                if (edited == value) return
                values[index] = edited
                carets[index] = if (raw != edited) edited.length else offset + if (key == null) -1 else 1
            }
            val confirm = index == 0 || index == 2 || index == 6
            NumberKeyboard(
                onInput = { edit(it) },
                onDelete = { edit(null) },
                modifier = Modifier.onSizeChanged { keyboardHeight = it.height }.navigationBarsPadding(),
                customKeys = if (confirm) listOf(NumberKeyboardKey('.', if (index == 2) "." else "小数点")) else emptyList(),
                confirmText = if (confirm) "确定" else null,
                onClose = { selected = -1 },
            )
        }
    }
}

/** Upstream `cascader/demos/data.ts` `sameValueOptions`: equal values on every level. */
private val SameValueOptions: List<PickerOption<String>> = listOf("左转", "右转").map { a ->
    PickerOption(a, a, listOf("左转", "右转").map { b ->
        PickerOption(b, b, listOf("左转", "右转").map { c -> PickerOption(c, c) })
    })
}

/** components/cascader-view/demos/demo1.tsx */
@Composable
internal fun WebCascaderViewDemo() {
    var value by remember { mutableStateOf<List<String>>(emptyList()) }
    val disabled: (PickerOption<String>) -> Boolean = { it.value in DisabledLocations }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) { CascaderView(CascaderLocations, isDisabled = disabled) }
        WebExampleBlock("受控模式", contentPadding = 0.dp) {
            CascaderView(CascaderLocations, value = value, isDisabled = disabled, onChange = { value = it })
        }
        WebExampleBlock("自定义选项渲染", contentPadding = 0.dp) {
            CascaderView(CascaderLocations, isDisabled = disabled, optionContent = { option ->
                Space(horizontalGap = 4.dp, align = SpaceAlign.Center) {
                    Text(option.label, style = TextStyle(fontSize = 14.sp, lineHeight = 21.sp))
                    if (disabled(option)) Text("已满", style = TextStyle(fontSize = 12.sp, lineHeight = 21.sp, color = Color(0xFF999999)))
                }
            })
        }
        WebExampleBlock("自定义高度", contentPadding = 0.dp) {
            CascaderView(CascaderLocations, isDisabled = disabled, height = 320.dp)
        }
        WebExampleBlock("不同层级中存在 value 重复的选项", contentPadding = 0.dp) { CascaderView(SameValueOptions) }
        WebExampleBlock("开启骨架屏", contentPadding = 0.dp) { CascaderView(CascaderLocations, loading = true) }
    }
}

private val CascaderLocations = listOf(
    PickerOption("浙江", "浙江", listOf(
        PickerOption("杭州", "杭州", listOf(
            PickerOption("西湖区", "西湖区"),
            PickerOption("上城区", "上城区"),
            PickerOption("余杭区", "余杭区"),
        )),
        PickerOption("温州", "温州", listOf(
            PickerOption("鹿城区", "鹿城区"),
            PickerOption("龙湾区", "龙湾区"),
            PickerOption("瓯海区", "瓯海区"),
        )),
        PickerOption("宁波", "宁波", listOf(
            PickerOption("海曙区", "海曙区"),
            PickerOption("江北区", "江北区"),
            PickerOption("镇海区", "镇海区"),
        )),
    )),
    PickerOption("安徽", "安徽", listOf(
        PickerOption("合肥", "合肥", listOf(
            PickerOption("包河区", "包河区"),
            PickerOption("蜀山区", "蜀山区"),
            PickerOption("瑶海区", "瑶海区"),
        )),
        PickerOption("芜湖", "芜湖", listOf(
            PickerOption("镜湖区", "镜湖区"),
            PickerOption("弋江区", "弋江区"),
            PickerOption("湾沚区", "湾沚区"),
        )),
    )),
    PickerOption("江苏", "江苏", listOf(
        PickerOption("南京", "南京", listOf(
            PickerOption("玄武区", "玄武区"),
            PickerOption("秦淮区", "秦淮区"),
            PickerOption("建邺区", "建邺区"),
        )),
        PickerOption("苏州", "苏州", listOf(
            PickerOption("虎丘区", "虎丘区"),
            PickerOption("吴中区", "吴中区"),
            PickerOption("相城区", "相城区"),
        )),
    )),
)
private val DisabledLocations = setOf("余杭区", "龙湾区")

private fun longCascaderOptions(prefix: String = "", depth: Int = 0): List<PickerOption<String>> =
    (1..20).map { index ->
        val path = if (prefix.isEmpty()) index.toString() else "$prefix/$index"
        PickerOption("标题 $path", path, if (depth < 2) longCascaderOptions(path, depth + 1) else emptyList())
    }

@Composable internal fun WebCascaderDemo() {
    var example by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var selection by remember { mutableStateOf(emptyList<String>()) }
    var requested by remember { mutableStateOf(emptyList<String>()) }
    val loaded = remember { mutableStateMapOf<List<String>, List<String>>() }
    LaunchedEffect(requested) {
        val path = requested
        if (path.size < 3 && path !in loaded) {
            delay(1000)
            loaded[path] = (1..5).map { index ->
                path.lastOrNull()?.let { "$it-$index" } ?: "选项 $index"
            }
        }
    }
    fun asyncOptions(prefix: List<String>): List<PickerOption<String>> =
        loaded[prefix].orEmpty().map { entry -> PickerOption(entry, entry, asyncOptions(prefix + entry)) }
    fun open(label: String) {
        example = label
        if (label == "异步加载数据") requested = emptyList()
        visible = true
    }
    fun report(result: List<String>?) {
        Toast.show(result?.joinToString(" - ", prefix = "你选择了 ") ?: "你没有进行选择")
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { Button("选择", onPress = { open("基础用法") }) }
        WebExampleBlock("渲染所选值") {
            Space(align = SpaceAlign.Center) {
                Button("选择", onPress = { open("渲染所选值") })
                Text(selection.joinToString("-").ifEmpty { "未选择" })
            }
        }
        WebExampleBlock("指令式调用") {
            Button("弹出 Cascader", onPress = { showCascader(CascaderLocations, title = "选择地址", isDisabled = { it.value in DisabledLocations }, onResult = ::report) })
        }
        WebExampleBlock("长数据") {
            Button("选择", onPress = { showCascader(longCascaderOptions(), placeholder = "请选择", onResult = ::report) })
        }
        WebExampleBlock("自定义选项渲染") { Button("选择", onPress = { open("自定义选项渲染") }) }
        WebExampleBlock("使用 actions 来控制显示/隐藏") {
            Space(vertical = true, block = true) {
                Button("选择", onPress = { open("使用 actions 来控制显示/隐藏") })
                WebDemoDescription("在 children 渲染函数中，你可以使用第二个参数 actions 来非常方便的控制 Picker 的显示或隐藏")
            }
        }
        WebExampleBlock("异步加载数据") { Button("选择", onPress = { open("异步加载数据") }) }
    }
    val asynchronous = example == "异步加载数据"
    Cascader(
        visible, if (asynchronous) asyncOptions(emptyList()) else CascaderLocations,
        onClose = { visible = false },
        onConfirm = { if (example == "渲染所选值") selection = it },
        value = if (example == "渲染所选值") selection else emptyList(),
        title = "",
        placeholder = "请选择",
        cancelText = "取消",
        confirmText = "确定",
        isDisabled = { it.value in DisabledLocations },
        isLoading = { asynchronous && it.size < 3 && it !in loaded },
        optionContent = if (example == "自定义选项渲染") {
            { option ->
                Space(horizontalGap = 4.dp, align = SpaceAlign.Center) {
                    Text(option.label)
                    if (option.value in DisabledLocations) {
                        Text("已满", style = TextStyle(fontSize = 12.sp, color = AntTheme.current.colorTextCaption))
                    }
                }
            }
        } else null,
        onSelect = { if (asynchronous) requested = it },
    )
}
