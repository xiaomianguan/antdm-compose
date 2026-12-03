package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.*
import kotlinx.coroutines.delay

@Composable
internal fun WebButtonDemo() {
    var requestFinished by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Space(vertical = true, verticalGap = 16.dp) {
            Space(wrap = true) {
                for (type in listOf(ButtonType.Default, ButtonType.Primary, ButtonType.Success, ButtonType.Danger, ButtonType.Warning)) {
                    Button(type.name, type = type)
                }
            }
            Space(wrap = true) {
                for (fill in ButtonFill.entries) Button(fill.name, type = ButtonType.Primary, fill = fill)
            }
            Space(wrap = true, align = SpaceAlign.Center) {
                for (size in ButtonSize.entries) Button(size.name, size = size, type = ButtonType.Primary)
            }
            Space(wrap = true) {
                Button("Rounded", shape = ButtonShape.Rounded)
                Button("Rectangular", shape = ButtonShape.Rectangular)
                Button("Disabled", disabled = true)
            }
            Button("Full width", type = ButtonType.Primary, size = ButtonSize.Large, block = true)
            Button(
                "Load asynchronously",
                block = true,
                type = ButtonType.Primary,
                loadingText = "Loading",
                onPressAsync = {
                    requestFinished = false
                    delay(2400)
                    requestFinished = true
                },
            )
            if (requestFinished) Text("Request finished")
            Button {
                Space(align = SpaceAlign.Center) {
                    Icon(MobileIcon.SearchOutline, size = 17.sp)
                    Text("Search")
                }
            }
            Space(wrap = true) {
                Button("Default shape", type = ButtonType.Primary)
                Button("Rounded shape", type = ButtonType.Primary, shape = ButtonShape.Rounded)
                Button("Rectangular shape", type = ButtonType.Primary, shape = ButtonShape.Rectangular)
            }
            Space(wrap = true) {
                Button("Loading", loading = true)
                Button("Loading", type = ButtonType.Primary, loading = true, loadingText = "Loading")
                Button("Disabled", type = ButtonType.Primary, disabled = true)
            }

        }
    }
}

@Composable
internal fun WebListDemo() {
    var example by remember { mutableStateOf("Basic") }
    Column(Modifier.fillMaxSize()) {
        Segmented(
            listOf("Basic", "Users", "Virtual list", "Reorder").map { SegmentedOption(it) },
            modifier = Modifier.padding(12.dp),
            value = example,
            block = true,
            onChange = { example = it },
        )
        when (example) {
            "Users" -> WebListUsers(virtual = false)
            "Virtual list" -> WebListUsers(virtual = true)
            "Reorder" -> WebListReorder()
            else -> WebListBasic()
        }
    }
}

@Composable
private fun WebListBasic() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "Default") {
            ListItem("Profile", onPress = { Toast.show("Profile") })
            ListItem("Notifications", extra = "On")
            ListItem(title = "Storage", description = "Available offline", onPress = { Toast.show("Downloads") }) {
                Text("Downloads")
            }
            ListItem(arrow = null, extra = { Switch() }) { Text("Auto update") }
            ListItem(disabled = true, onPress = {}) { Text("Unavailable") }
            ListItem(onPress = { Toast.show("Details") }, arrowIcon = {
                Icon(MobileIcon.MoreOutline, size = 19.sp, color = AntTheme.current.colorIconBase)
            }) { Text("Custom arrow") }
            ListItem(onPress = { Toast.show("No arrow") }, arrow = null) { Text("Hidden arrow") }
        }
        List(renderHeader = "Card", mode = ListMode.Card) {
            ListItem("Documents", thumb = { Icon("file") })
            ListItem("Photos", thumb = { Icon("picture") }, onPress = { Toast.show("Photos") })
        }
    }
}

@Composable
private fun WebListUsers(virtual: Boolean) {
    val count = if (virtual) 200 else 5
    val avatar = "https://images.unsplash.com/photo-1548532928-b34e3be62fc6?crop=faces&fit=crop&w=144&h=144"
    @Composable fun user(id: Int) {
        ListItem(
            modifier = Modifier.height(72.dp),
            description = "Available for messages",
            thumb = { Avatar(avatar) },
        ) { Text("User $id") }
    }
    if (virtual) {
        LazyColumn {
            items(count, key = { it }) { index -> user(index + 1) }
        }
    } else {
        List(renderHeader = "Users") { repeat(count) { user(it + 1) } }
    }
}

@Composable
private fun WebListReorder() {
    var entries by remember { mutableStateOf((1..8).toList()) }
    var dragged by remember { mutableStateOf<Int?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    LazyColumn {
        items(entries, key = { it }) { id ->
            ListItem(
                modifier = Modifier.height(52.dp).zIndex(if (dragged == id) 1f else 0f)
                    .graphicsLayer { translationY = if (dragged == id) offset else 0f },
                extra = {
                    Icon(
                        MobileIcon.UnorderedListOutline,
                        modifier = Modifier.pointerInput(id) {
                            val row = 52.dp.toPx()
                            fun finish() { dragged = null; offset = 0f }
                            detectVerticalDragGestures(
                                onDragStart = { dragged = id },
                                onDragEnd = { finish() },
                                onDragCancel = { finish() },
                            ) { change, distance ->
                                change.consume()
                                offset += distance
                                val index = entries.indexOf(id)
                                if (index >= 0) {
                                    val steps = (offset / row).toInt()
                                    val destination = (index + steps).coerceIn(entries.indices)
                                    if (destination != index) {
                                        entries = entries.toMutableList().apply {
                                            removeAt(index)
                                            add(destination, id)
                                        }
                                        offset -= (destination - index) * row
                                    }
                                    if (destination == 0) offset = offset.coerceAtLeast(0f)
                                    if (destination == entries.lastIndex) offset = offset.coerceAtMost(0f)
                                }
                            }
                        }.padding(4.dp),
                        size = 18.sp,
                        color = AntTheme.current.colorTextCaption,
                    )
                },
            ) { Text("User $id") }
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
    Space(Modifier.padding(12.dp), vertical = true, verticalGap = 16.dp) {
        PageIndicator(total = 4, current = 0)
        PageIndicator(
            total = 4, current = 0,
            modifier = Modifier.background(Color(0xFFD4D4D4)).padding(8.dp),
            dotColor = Color.White.copy(alpha = 0.5f), activeDotColor = Color.White,
        )
        PageIndicator(total = 4, current = 0, vertical = true)
        PageIndicator(
            total = 4, current = 0, dotColor = Color.Black.copy(alpha = 0.4f),
            activeDotColor = Color(0xFFFFC0CB), dotSize = 10.dp, activeDotSize = 30.dp,
            dotRadius = 5.dp, activeDotRadius = 15.dp, spacing = 8.dp,
        )
    }
}

@Composable
internal fun WebProgressBarDemo() {
    var progress by remember { mutableStateOf(35f) }
    Space(Modifier.padding(12.dp), vertical = true) {
        ProgressBar(progress, showText = true)
        ProgressBar(progress, rounded = false)
        Button("Change progress", onPress = { progress = if (progress < 50f) 75f else 35f })
        Button("Reset", onPress = { progress = 0f })
        ProgressBar(50f, textWidth = 80.dp, text = { "3 of 6 steps" })
        ProgressBar(50f, trackWidth = 4.dp)
        ProgressBar(80f, trackWidth = 12.dp)
        ProgressBar(50f, fillColor = AntTheme.current.brandSuccess)
        ProgressBar(50f, trackColor = AntTheme.current.fillSelection)
    }
}

@Composable
internal fun WebPopupDemo() {
    var position by remember { mutableStateOf<PopupPosition?>(null) }
    var lastPosition by remember { mutableStateOf(PopupPosition.Bottom) }
    var styled by remember { mutableStateOf(false) }
    var first by remember { mutableStateOf(false) }
    var second by remember { mutableStateOf(false) }
    var center by remember { mutableStateOf(false) }
    Space(Modifier.padding(12.dp), wrap = true) {
        for (edge in PopupPosition.entries) {
            Button(edge.name, onPress = { lastPosition = edge; position = edge })
        }
        Button("Styled popup", onPress = { styled = true })
        Button("Open first popup", onPress = { first = true })
        Button("Center popup", onPress = { center = true })
    }
    Popup(position != null, onClose = { position = null }, position = lastPosition, closeOnMaskClick = true) {
        Column(Modifier.safeDrawingPadding().padding(24.dp)) {
            Text("Popup panel")
            Button("Close panel", onPress = { position = null })
        }
    }
    Popup(
        styled, onClose = { styled = false },
        modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        showCloseButton = true, closeOnMaskClick = true,
    ) {
        Column(Modifier.height(180.dp).padding(24.dp)) { Text("Rounded popup") }
    }
    Popup(first, onClose = { first = false; second = false }, closeOnMaskClick = true) {
        Column(Modifier.height(300.dp).padding(24.dp)) {
            Text("First popup")
            Button("Open second popup", onPress = { second = true })
        }
    }
    Popup(second, onClose = { second = false }, closeOnMaskClick = true) {
        Column(Modifier.height(170.dp).padding(24.dp)) { Text("Second popup") }
    }
    CenterPopup(center, onClose = { center = false }, closeOnMaskClick = true, showCloseButton = true) {
        Column(Modifier.padding(24.dp)) { Text("Centered popup") }
    }
}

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
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(theme.fillBody)) {
        SegmentExample("Basic") {
            Segmented((periods + "Yearly").map { SegmentedOption(it) })
        }
        SegmentExample("Full width") {
            Segmented(listOf("123", "456", "long-long-long").map { SegmentedOption(it) }, block = true)
        }
        SegmentExample("Controlled") {
            Segmented(maps, value = selectedMap, onChange = { selectedMap = it })
        }
        SegmentExample("Disabled options") {
            Segmented((periods + "Yearly").mapIndexed { index, label -> SegmentedOption(label, disabled = index % 2 == 1) })
        }
        SegmentExample("Disabled group") { Segmented(maps, disabled = true) }
        SegmentExample("Dynamic options") {
            Space(vertical = true, verticalGap = 10.dp) {
                val choices = if (moreLoaded) periods + listOf("Quarterly", "Yearly") else periods
                Segmented(choices.map { SegmentedOption(it) })
                Button("Load more options", size = ButtonSize.Mini, disabled = moreLoaded, onPress = { moreLoaded = true })
            }
        }
        val icons = listOf("List" to MobileIcon.UnorderedListOutline, "Kanban" to MobileIcon.AppOutline)
        SegmentExample("With icons") {
            Segmented(icons.map { (label, icon) -> SegmentedOption(label, icon = { Icon(icon, size = 13.sp, color = it) }) })
        }
        SegmentExample("Icons only") {
            Segmented(icons.map { (label, icon) -> SegmentedOption(label, label = null, icon = { Icon(icon, size = 13.sp, color = it) }) })
        }
        SegmentExample("Custom user content") {
            Segmented((1..3).map { number ->
                SegmentedOption(number, labelContent = {
                    Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar("https://joeschmoe.io/api/v1/random")
                        Text("User $number")
                    }
                })
            })
        }
        SegmentExample("Custom date content") {
            Segmented(listOf("Spring" to "Jan-Mar", "Summer" to "Apr-Jun", "Autumn" to "Jul-Sept", "Winter" to "Oct-Dec").map { (season, months) ->
                SegmentedOption(season, labelContent = {
                    Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(season)
                        Text(months)
                    }
                })
            }, block = true)
        }
    }
}

@Composable
private fun SegmentExample(title: String, content: @Composable () -> Unit) {
    ListHeader(title)
    Column(Modifier.fillMaxWidth().background(AntTheme.current.fillBase).padding(12.dp)) { content() }
}
