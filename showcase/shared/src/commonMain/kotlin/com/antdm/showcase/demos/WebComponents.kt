package com.antdm.showcase.demos

import androidx.compose.foundation.layout.FlowRow

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.*
import kotlinx.coroutines.delay

@Composable
internal fun WebButtonDemo() {
    val alert = LocalNativeAlert.current
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState()),
    ) {
        WebExampleBlock("填充模式") {
            Space(wrap = true) {
                for (fill in ButtonFill.entries) Button(fill.name, type = ButtonType.Primary, fill = fill)
            }
        }
        WebExampleBlock("块级按钮") {
            Button("Block Button", type = ButtonType.Primary, size = ButtonSize.Large, block = true)
        }
        WebExampleBlock("按钮尺寸") {
            Space(wrap = true, align = SpaceAlign.Center) {
                for (size in ButtonSize.entries) Button(size.name, size = size, type = ButtonType.Primary)
            }
        }
        WebExampleBlock("语义按钮") {
            Space(wrap = true) {
                Button("Default", onPress = { alert("hello.") })
                for (type in listOf(ButtonType.Primary, ButtonType.Success, ButtonType.Danger, ButtonType.Warning)) {
                    Button(type.name, type = type)
                }
            }
        }
        WebExampleBlock("自定义图标") {
            Button {
                Space(align = SpaceAlign.Center) {
                    Icon(MobileIcon.SearchOutline, size = 17.sp)
                    Text("搜索")
                }
            }
        }
        WebExampleBlock("形状") {
            Space(wrap = true) {
                Button("Default Button", type = ButtonType.Primary)
                Button("Rounded Button", type = ButtonType.Primary, shape = ButtonShape.Rounded)
                Button("Rectangular Button", type = ButtonType.Primary, shape = ButtonShape.Rectangular)
            }
        }
        WebExampleBlock("加载状态") {
            Space(wrap = true) {
                Button("Loading", type = ButtonType.Primary, loading = true, loadingText = "正在加载")
                Button("Loading", loading = true)
                Button("Auto Loading", onPressAsync = { delay(1000) })
            }
        }
        WebExampleBlock("禁用状态") {
            Space(wrap = true) {
                Button("Disabled", disabled = true)
                Button("Disabled", type = ButtonType.Primary, disabled = true)
            }
        }
    }
}

@Composable
internal fun WebListDemo() {
    val canvas = Color(0xFFFAFBFC)
    Column(Modifier.fillMaxSize().background(canvas).verticalScroll(rememberScrollState())) {
        List(renderHeader = "基础用法", backgroundColor = canvas) {
            for (number in 1..3) ListItem(number.toString())
        }
        List(renderHeader = "可点击列表", backgroundColor = canvas) {
            ListItem("账单", thumb = { ListDemoIcon(MobileIcon.UnorderedListOutline) }, onPress = {})
            ListItem("总资产", thumb = { ListDemoIcon(MobileIcon.PayCircleOutline) }, onPress = {})
            ListItem("设置", thumb = { ListDemoIcon(MobileIcon.SetOutline) }, onPress = {})
        }
        List(renderHeader = "复杂列表", backgroundColor = canvas) {
            var notifications by remember { mutableStateOf(true) }
            ListItem(extra = { Switch(checked = notifications, onChange = { notifications = it }) }) { Text("新消息通知") }
            ListItem("大字号模式", extra = "未开启", onPress = {})
            ListItem(description = "管理已授权的产品和设备", onPress = {}) { Text("授权管理") }
            ListItem(title = "副标题信息A", description = "副标题信息B", onPress = {}) { Text("这里是主信息") }
        }
        List(renderHeader = "禁用状态", backgroundColor = canvas) {
            ListItem("账单", disabled = true, thumb = { ListDemoIcon(MobileIcon.UnorderedListOutline) }, onPress = {})
            ListItem("总资产", disabled = true, thumb = { ListDemoIcon(MobileIcon.PayCircleOutline) })
        }
        List(renderHeader = "自定义箭头", backgroundColor = canvas) {
            ListItem(
                thumb = { ListDemoIcon(MobileIcon.UnorderedListOutline) },
                description = "不显示箭头", arrow = null, onPress = {},
            ) { Text("账单") }
            ListItem(
                thumb = { ListDemoIcon(MobileIcon.PayCircleOutline) },
                description = "自定义箭头", onPress = {},
                arrowIcon = { Icon(MobileIcon.ArrowsAltOutline, size = 19.sp, color = AntTheme.current.colorIconBase) },
            ) { Text("总资产") }
        }
        List(renderHeader = "用户列表", backgroundColor = canvas) {
            WebListUsers.forEach { WebListUserRow(it) }
        }
        List(renderHeader = "卡片列表", backgroundColor = canvas, mode = ListMode.Card) {
            ListItem("扣款方式", extra = "按照支付设置的顺序扣款", onPress = {})
            ListItem("月限额", extra = "200元", onPress = {})
            ListItem("帮助中心", onPress = {})
            ListItem("关闭服务", onPress = {})
        }
        List(renderHeader = "结合 react-virtualized 实现长列表", backgroundColor = canvas) {
            val user = WebListUsers.first()
            LazyColumn(Modifier.height(480.dp)) {
                items(1_000) { index ->
                    Box(Modifier.height(60.dp)) {
                        WebListUserRow(
                            user,
                            Modifier.wrapContentHeight(Alignment.Top, unbounded = true),
                            name = "${user.name} $index",
                        )
                    }
                }
            }
        }
        List(renderHeader = "结合 react-beautiful-dnd 实现拖拽排序", backgroundColor = canvas) {
            WebListReorder()
        }
    }
}

@Composable
private fun ListDemoIcon(icon: MobileIcon) {
    Icon(icon, size = 17.sp)
}

private data class WebListUser(val name: String, val description: String, val avatar: String)

private val WebListUsers = listOf(
    WebListUser("Novalee Spicer", "Deserunt dolor ea eaque eos", ShowcasePortraits[0]),
    WebListUser("Sara Koivisto", "Animi eius expedita, explicabo", ShowcasePortraits[1]),
    WebListUser("Marco Gregg", "Ab animi cumque eveniet ex harum nam odio omnis", ShowcasePortraits[2]),
    WebListUser("Edith Koenig", "Commodi earum exercitationem id numquam vitae", ShowcasePortraits[3]),
)

@Composable
private fun WebListUserRow(user: WebListUser, modifier: Modifier = Modifier, name: String = user.name) {
    ListItem(
        modifier = modifier,
        description = user.description,
        thumb = {
            Image(
                user.avatar, Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop,
            )
        },
    ) { Text(name) }
}

@Composable
private fun WebListReorder() {
    var entries by remember { mutableStateOf(WebListUsers) }
    var dragged by remember { mutableStateOf<WebListUser?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val rowHeight = 71.dp
    LazyColumn(Modifier.height(rowHeight * WebListUsers.size)) {
        items(entries, key = { it.name }) { user ->
            val placement = if (dragged == user) Modifier else Modifier.animateItem()
            WebListUserRow(
                user,
                placement.height(rowHeight).zIndex(if (dragged == user) 1f else 0f)
                    .graphicsLayer {
                        translationY = if (dragged == user) offset else 0f
                        alpha = if (dragged == user) 0.8f else 1f
                    }
                    .pointerInput(user) {
                        val row = rowHeight.toPx()
                        var initialOrder = entries
                        fun finish() { dragged = null; offset = 0f }
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                initialOrder = entries
                                dragged = user
                            },
                            onDragEnd = { finish() },
                            onDragCancel = { entries = initialOrder; finish() },
                        ) { change, distance ->
                            change.consume()
                            offset += distance.y
                            val from = entries.indexOf(user)
                            val steps = kotlin.math.round(offset / row).toInt()
                            val to = (from + steps).coerceIn(entries.indices)
                            if (to != from) {
                                entries = entries.toMutableList().apply { add(to, removeAt(from)) }
                                offset -= (to - from) * row
                            }
                            if (to == 0) offset = offset.coerceAtLeast(0f)
                            if (to == entries.lastIndex) offset = offset.coerceAtMost(0f)
                        }
                    },
            )
        }
    }
}

@Composable
internal fun WebNavBarDemo() {
    val back = { Toast.show("点击了返回区域", duration = 1.0); Unit }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState()),
    ) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            NavBar("标题", onBack = back)
        }
        WebExampleBlock("返回按钮显示文字", contentPadding = 0.dp) {
            NavBar("标题", onBack = back, backLabel = "返回")
        }
        WebExampleBlock("返回按钮不显示图标", contentPadding = 0.dp) {
            NavBar("标题", onBack = back, backLabel = "返回", showBackIcon = false)
        }
        WebExampleBlock("自定义返回按钮图标", contentPadding = 0.dp) {
            NavBar("标题", onBack = back, backLabel = "返回", backIcon = { Icon(MobileIcon.CloseOutline) })
        }
        WebExampleBlock("自定义左侧区域", contentPadding = 0.dp) {
            NavBar("标题", onBack = back, backLabel = "返回", left = { Text("关闭") })
        }
        WebExampleBlock("自定义右侧区域", contentPadding = 0.dp) {
            NavBar("标题", onBack = back, right = {
                Space(Modifier.offset(y = (-0.5).dp), horizontalGap = 16.dp) {
                    Icon(MobileIcon.SearchOutline)
                    Icon(MobileIcon.MoreOutline)
                }
            })
        }
        WebExampleBlock("自定义高度及边框", contentPadding = 0.dp) {
            NavBar("标题", onBack = back, height = 36.dp, borderBottom = 1.dp)
        }
        WebExampleBlock("标题超长", contentPadding = 0.dp) {
            NavBar("这是一条很长很长很长很长很长很长的标题", onBack = back)
        }
        WebExampleBlock("显示副标题", contentPadding = 0.dp) {
            NavBar("标题", subtitle = "副标题", onBack = back)
        }
    }
}

@Composable
internal fun WebPageIndicatorDemo() {
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC))) {
        WebExampleBlock("基础用法") {
            PageIndicator(total = 4, current = 0)
        }
        WebExampleBlock("白色", background = Color(0xFFD4D4D4)) {
            PageIndicator(total = 4, current = 0, dotColor = Color.White.copy(alpha = 0.5f), activeDotColor = Color.White)
        }
        WebExampleBlock("竖直方向") {
            PageIndicator(total = 4, current = 0, vertical = true)
        }
        WebExampleBlock("自定义颜色和大小") {
            PageIndicator(
                total = 4, current = 0, dotColor = Color.Black.copy(alpha = 0.4f),
                activeDotColor = Color(0xFFFFC0CB), dotSize = 10.dp, activeDotSize = 30.dp,
                dotRadius = 5.dp, activeDotRadius = 15.dp, spacing = 8.dp,
            )
        }
    }
}

@Composable
internal fun WebProgressBarDemo() {
    val theme = AntTheme.current
    var progress by remember { mutableStateOf(20f) }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState()),
    ) {
        WebExampleBlock("基础用法") {
            Space(vertical = true, block = true) {
                Space(block = true) {
                    Button("进度+10", type = ButtonType.Primary, disabled = progress >= 100f, onPress = { progress += 10f })
                    Button("重置", type = ButtonType.Primary, fill = ButtonFill.Outline, onPress = { progress = 0f })
                }
                ProgressBar(progress)
            }
        }
        WebExampleBlock("显示进度文字") {
            Space(vertical = true, block = true) {
                ProgressBar(50f, showText = true)
                ProgressBar(50f, textWidth = 80.dp, text = { "已完成 3/6 步" })
            }
        }
        WebExampleBlock("指定线条宽度") {
            Space(vertical = true, block = true) {
                ProgressBar(50f, trackWidth = 4.dp)
                ProgressBar(80f, trackWidth = 12.dp)
            }
        }
        WebExampleBlock("直角的进度条") {
            ProgressBar(50f, rounded = false)
        }
        WebExampleBlock("指定线条颜色") {
            Space(vertical = true, block = true) {
                ProgressBar(90f, fillColor = theme.brandSuccess)
                ProgressBar(30f, fillColor = theme.brandWarning)
                ProgressBar(60f, fillColor = theme.brandError)
                ProgressBar(70f, fillBrush = Brush.horizontalGradient(listOf(theme.brandPrimary, theme.brandSuccess)))
            }
        }
        WebExampleBlock("指定轨道颜色") {
            ProgressBar(50f, trackColor = Color(0xFFCDE2FF))
        }
    }
}

private enum class PopupExample(val label: String, val position: PopupPosition) {
    Bottom("底部弹出", PopupPosition.Bottom),
    Top("顶部弹出", PopupPosition.Top),
    Left("左侧弹出", PopupPosition.Left),
    Right("右侧弹出", PopupPosition.Right),
    Rounded("圆角的弹出层", PopupPosition.Bottom),
    CloseButton("显示关闭按钮", PopupPosition.Bottom),
    RightCloseButton("显示右侧弹出关闭按钮", PopupPosition.Right),
    Scroll("内容超长滚动", PopupPosition.Bottom),
}

@Composable
internal fun WebPopupDemo() {
    var example by remember { mutableStateOf(PopupExample.Bottom) }
    var visible by remember { mutableStateOf(false) }
    fun open(selected: PopupExample) {
        example = selected
        visible = true
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState()),
    ) {
        WebExampleBlock("弹出位置") {
            Space(vertical = true) {
                for (fixture in PopupExample.entries.take(4)) {
                    Button(fixture.label, onPress = { open(fixture) })
                }
            }
        }
        WebExampleBlock("自定义样式") {
            Space(vertical = true) {
                for (fixture in PopupExample.entries.drop(4)) {
                    Button(fixture.label, onPress = { open(fixture) })
                }
            }
        }
        WebPopupStackingDemo()
    }
    val closable = example == PopupExample.CloseButton || example == PopupExample.RightCloseButton
    val modifier = when (example) {
        PopupExample.Bottom, PopupExample.Top, PopupExample.Scroll -> Modifier.fillMaxHeight(0.4f)
        PopupExample.Left, PopupExample.Right -> Modifier.fillMaxWidth(0.6f)
        PopupExample.Rounded -> Modifier.fillMaxHeight(0.4f)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
        PopupExample.CloseButton, PopupExample.RightCloseButton -> Modifier
    }
    Popup(
        visible = visible,
        onClose = { visible = false },
        modifier = modifier,
        position = example.position,
        showCloseButton = closable,
        closeOnMaskClick = !closable,
    ) {
        val scrollable = if (example == PopupExample.Scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier
        val verticalInsets = when (example.position) {
            PopupPosition.Top -> WindowInsetsSides.Top
            PopupPosition.Bottom -> WindowInsetsSides.Bottom
            else -> WindowInsetsSides.Vertical
        }
        val panelInsets = WindowInsets.safeDrawing.only(verticalInsets + WindowInsetsSides.Horizontal)
        val content = if (example == PopupExample.Scroll) LongPopupContent else PopupParagraph
        Text(
            content,
            Modifier.windowInsetsPadding(panelInsets).then(scrollable)
                .padding(start = 20.dp, end = 20.dp, top = if (closable) 40.dp else 20.dp, bottom = 20.dp),
        )
    }
}

@Composable
internal fun WebPopupStackingDemo(initialVisible: Boolean = false) {
    var first by remember { mutableStateOf(initialVisible) }
    var second by remember { mutableStateOf(false) }
    WebExampleBlock("多层堆叠") {
        Button("展开第一个弹出层", onPress = { first = true })
    }
    Popup(
        visible = first,
        onClose = { first = false; second = false },
        modifier = Modifier.fillMaxHeight(0.4f),
        closeOnMaskClick = true,
    ) {
        Space(Modifier.padding(24.dp), vertical = true) {
            Text("这是弹出层1")
            Button("展开第二个弹出层", onPress = { second = true })
        }
    }
    Popup(
        visible = second,
        onClose = { second = false },
        modifier = Modifier.fillMaxHeight(0.2f),
        closeOnMaskClick = true,
    ) {
        Text("这是弹出层2", Modifier.padding(24.dp))
    }
}

private const val PopupParagraph = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
    "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. " +
    "Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat."
private val LongPopupContent = List(10) { PopupParagraph }.joinToString("\n\n")

@Composable
internal fun WebSearchBarDemo() {
    val state = rememberSearchBarState()
    val theme = AntTheme.current
    var icon by remember { mutableStateOf<MobileIcon?>(MobileIcon.SetOutline) }
    val placeholder = "请输入内容"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { SearchBar(placeholder = placeholder) }
        WebExampleBlock("获取焦点后显示取消按钮") {
            SearchBar(placeholder = placeholder, showCancelButton = true, autoFocus = true)
        }
        WebExampleBlock("取消按钮长显") {
            SearchBar(placeholder = placeholder, cancelButtonVisible = { _, _ -> true })
        }
        WebExampleBlock("事件监听和 Ref") {
            Space(block = true, vertical = true) {
                SearchBar(
                    placeholder = placeholder, showCancelButton = true, state = state,
                    onSubmit = { Toast.show("你搜索了：$it") },
                    onFocus = { println("获得焦点") },
                    onBlur = { println("失去焦点") },
                    onCancel = { println("取消搜索") },
                )
                Space {
                    Button("清空内容", onPress = state::clear)
                    Button("激活", onPress = state::focus)
                }
            }
        }
        WebExampleBlock("自定义颜色", background = theme.fillGrey) {
            SearchBar(placeholder = placeholder, backgroundColor = theme.fillBase)
        }
        WebExampleBlock("自定义样式") {
            SearchBar(
                placeholder = placeholder, showCancelButton = true,
                backgroundColor = theme.fillBase, radius = 100.dp, startPadding = 12.dp,
            )
        }
        WebExampleBlock("自定义图标") {
            Space(block = true, vertical = true) {
                SearchBar(
                    placeholder = placeholder,
                    searchIcon = icon?.let { glyph -> { Icon(glyph, size = 16.sp, color = theme.colorIconBase) } },
                )
                Space(wrap = true) {
                    Button("不显示 icon", onPress = { icon = null })
                    Button("默认 icon", onPress = { icon = MobileIcon.SearchOutline })
                    Button("自定义 icon", onPress = { icon = MobileIcon.SetOutline })
                }
            }
        }
    }
}

@Composable
internal fun WebSelectorDemo() {
    val options = listOf("选项一", "选项二", "选项三").mapIndexed { index, label ->
        SelectorOption((index + 1).toString(), label)
    }
    val theme = AntTheme.current
    val multipleDefaults = listOf("2", "3")
    val report: (kotlin.collections.List<String>, kotlin.collections.List<SelectorOption<String>>) -> Unit =
        { values, items -> println("Selector values=$values items=${items.map { it.label }}") }
    var required by remember { mutableStateOf(listOf("1")) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        WebExampleBlock("单选") { Selector(options, defaultValue = listOf("1"), onChangeWithOptions = report) }
        WebExampleBlock("多选") { Selector(options, multiple = true, defaultValue = multipleDefaults, onChangeWithOptions = report) }
        WebExampleBlock("两列布局") { Selector(options, multiple = true, columns = 2, defaultValue = multipleDefaults) }
        WebExampleBlock("三列布局") { Selector(options, multiple = true, columns = 3, defaultValue = multipleDefaults) }
        WebExampleBlock("禁用状态") {
            Space(block = true, vertical = true) {
                Selector(options, defaultValue = listOf("1"), disabled = true)
                Selector(options.map { it.copy(disabled = it.value == "2") }, defaultValue = listOf("3"))
            }
        }
        WebExampleBlock("自定义FieldName") {
            val fields = options.map { mapOf("labelT" to it.label, "valueT" to it.value, "disabledT" to (it.value == "3").toString()) }
            Selector(
                fields.map { SelectorOption(it.getValue("valueT"), it.getValue("labelT"), disabled = it.getValue("disabledT").toBoolean()) },
                multiple = true, defaultValue = listOf("1"), onChangeWithOptions = report,
            )
        }
        WebExampleBlock("必须选择一项") {
            Selector(options, value = required, onChange = { if (it.isNotEmpty()) required = it })
        }
        WebExampleBlock("选项带描述") {
            Selector(options.take(2).map { it.copy(description = "描述信息") }, columns = 2, defaultValue = listOf("1"))
        }
        WebExampleBlock("自定义样式") {
            Selector(
                options, defaultValue = listOf("1"), showCheckMark = false,
                style = SelectorStyle(
                    radius = 100.dp,
                    padding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, Color.Transparent),
                    checkedBorder = BorderStroke(1.dp, theme.brandPrimary),
                ),
            )
        }
    }
}

@Composable
internal fun WebSegmentedDemo() {
    val periods = listOf("Daily", "Weekly", "Monthly")
    val maps = listOf("Map", "Transit", "Satellite").map { SegmentedOption(it) }
    var selectedMap by remember { mutableStateOf("Map") }
    var moreLoaded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFFFAFBFC))) {
        WebExampleBlock("基础用法") {
            Segmented((periods + "Yearly").map { SegmentedOption(it) })
        }
        WebExampleBlock("`block` 属性使其适合父元素宽度") {
            Segmented(listOf("123", "456", "long-long-long").map { SegmentedOption(it) }, block = true)
        }
        WebExampleBlock("受控的 Segmented") {
            Segmented(maps, value = selectedMap, onChange = { selectedMap = it })
        }
        WebExampleBlock("禁用状态 1") {
            Segmented((periods + "Yearly").mapIndexed { index, label -> SegmentedOption(label, disabled = index % 2 == 1) })
        }
        WebExampleBlock("禁用状态 2") { Segmented(maps, disabled = true) }
        WebExampleBlock("动态数据") {
            // Both are inline-blocks upstream: the button follows the strip on its line (baseline
            // aligned, 10px top margin) and wraps below once the strip grows.
            FlowRow {
                val choices = if (moreLoaded) periods + listOf("Quarterly", "Yearly") else periods
                Segmented(choices.map { SegmentedOption(it) }, Modifier.alignByBaseline())
                Button(
                    "Load more options", size = ButtonSize.Mini, disabled = moreLoaded, onPress = { moreLoaded = true },
                    modifier = Modifier.padding(top = 10.dp).alignByBaseline(),
                )
            }
        }
        val icons = listOf("List" to MobileIcon.UnorderedListOutline, "Kanban" to MobileIcon.AppOutline)
        WebExampleBlock("设置图标") {
            Segmented(icons.map { (label, icon) -> SegmentedOption(label, icon = { Icon(icon, size = 13.sp, color = it) }) })
        }
        WebExampleBlock("只设置图标") {
            Segmented(icons.map { (label, icon) -> SegmentedOption(label, label = null, icon = { Icon(icon, size = 13.sp, color = it) }) })
        }
        WebExampleBlock("自定义渲染 1") {
            Segmented((1..3).map { number ->
                SegmentedOption(number, labelContent = {
                    Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar("https://joeschmoe.io/api/v1/random")
                        Text("User $number")
                    }
                })
            })
        }
        WebExampleBlock("自定义渲染 2") {
            Segmented(listOf("Spring" to "Jan-Mar", "Summer" to "Apr-Jun", "Autumn" to "Jul-Sept", "Winter" to "Oct-Dec").map { (season, months) ->
                SegmentedOption(season, labelContent = {
                    Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(season)
                        Text(months)
                    }
                })
            })
        }
    }
}
