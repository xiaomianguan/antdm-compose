package com.antdm.showcase.demos

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.showcase.resources.Res
import com.antdm.showcase.resources.error_alternate_empty
import com.antdm.showcase.resources.error_custom_empty
import com.antdm.showcase.resources.water_mark_logo
import org.jetbrains.compose.resources.painterResource
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

@Composable
internal fun WebCalendarDemo() {
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val start = LocalDate(2022, 3, 9)
    val end = LocalDate(2022, 3, 21)
    val initialRange = remember(today) { today.plus(-2, DateTimeUnit.DAY)..today.plus(2, DateTimeUnit.DAY) }
    var controlled by remember { mutableStateOf<ClosedRange<LocalDate>?>(initialRange) }
    var styled by remember { mutableStateOf<ClosedRange<LocalDate>?>(initialRange) }
    val custom = CalendarNavigation(
        previousYear = { Text("上一年") },
        previousMonth = { Text("上一月") },
        nextMonth = { Text("下一月") },
        nextYear = { Text("下一年") },
    )
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("仅展示") {
            Calendar()
            WebDemoDescription("如果你不设置 selectionMode 属性，那么日历默认是不支持进行选择操作的")
        }
        WebExampleBlock("自定义导航") {
            Calendar(navigation = custom)
        }
        WebExampleBlock("选择某一天") {
            Calendar(defaultValue = start..start, onChange = {})
        }
        WebExampleBlock("选择日期范围") {
            Calendar(defaultValue = start..end, range = true, onChange = {})
        }
        WebExampleBlock("受控模式") {
            Calendar(value = controlled, range = true, onChange = { controlled = it })
        }
        WebExampleBlock("周一作为每周的第一天") {
            Calendar(mondayFirst = true)
        }
        WebExampleBlock("给日期添加一些标记") {
            Calendar(renderLabel = { date ->
                when {
                    date == today -> "今天"
                    date.dayOfWeek.isoDayNumber >= 6 -> "周末"
                    else -> null
                }
            })
        }
        WebExampleBlock("限制日期范围") {
            Calendar(
                min = LocalDate(today.year, today.month, 5),
                max = LocalDate(today.year, today.month, 20),
                range = true,
                onChange = {},
            )
        }
        WebExampleBlock("限制可切换的页面") {
            Calendar(minPage = LocalDate(2022, 8, 1), maxPage = LocalDate(2022, 12, 1))
        }
        WebExampleBlock("默认展示 4 月") {
            val state = rememberCalendarState()
            LaunchedEffect(state) { state.jumpTo(LocalDate(2022, 4, 1)) }
            Calendar(state = state)
        }
        WebExampleBlock("自定义样式") {
            Calendar(
                value = styled,
                range = true,
                cellHeight = 38.dp,
                onChange = { styled = it },
                renderCell = { cell, default ->
                    if (cell.selected) {
                        val edge = cell.rangeStart || cell.rangeEnd
                        Box(
                            Modifier.fillMaxSize()
                                .background(Color(0xFFE5F2FA))
                                .padding(horizontal = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier.size(36.dp).background(
                                    if (edge) theme.brandPrimary else Color(0xFFE5F2FA),
                                    CircleShape,
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    cell.date.day.toString(),
                                    style = TextStyle(fontSize = 18.sp, color = if (edge) Color.White else theme.brandPrimary),
                                )
                            }
                        }
                    } else default()
                },
            )
        }
        WebExampleBlock("自定义日期渲染") {
            Calendar(renderDate = { date ->
                Box(
                    Modifier.size(26.dp).background(
                        if (date.day in 16..19) theme.fillSelection else Color.Transparent,
                        CircleShape,
                    ),
                    contentAlignment = Alignment.Center,
                ) { Text(date.day.toString(), style = TextStyle(fontSize = 18.sp)) }
            })
        }
        WebExampleBlock("自定义日期单元格渲染") {
            Calendar(onChange = {}, renderCell = { cell, default ->
                val color = when {
                    cell.date.dayOfWeek.isoDayNumber >= 6 -> theme.fillSelection
                    cell.date.month.ordinal == 0 && cell.date.day == 1 -> theme.brandWarning.copy(alpha = 0.18f)
                    cell.date.day == 1 -> theme.brandSuccess.copy(alpha = 0.14f)
                    cell.date < today -> theme.fillGrey
                    else -> Color.Transparent
                }
                Box(Modifier.fillMaxSize().padding(1.dp).background(color)) { default() }
            })
        }
        WebExampleBlock("禁用导航按钮") {
            Calendar(navigation = CalendarNavigation(null, null, null, null))
        }
        WebExampleBlock("自定义部分导航按钮") {
            Calendar(navigation = custom.copy(previousYear = null, nextYear = null))
        }
    }
}

@Composable
internal fun WebCalendarPickerViewDemo() {
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC))) {
        WebExampleBlock("只展示内容区域") { CalendarPickerView() }
    }
}

@Composable
internal fun WebCalendarPickerDemo() {
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val start = LocalDate(2023, 6, 3)
    val minMonth = today.plus(-1, DateTimeUnit.MONTH)
    val maxMonth = today.plus(1, DateTimeUnit.MONTH)
    val monthJump = rememberCalendarState(today)
    val yearJump = rememberCalendarState(today)
    var example by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    fun open(label: String) {
        example = label
        visible = true
    }
    var selected by remember {
        mutableStateOf<ClosedRange<LocalDate>?>(today.plus(-2, DateTimeUnit.DAY)..today.plus(2, DateTimeUnit.DAY))
    }
    var styledSelection by remember { mutableStateOf(selected) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "日期选择") {
            for (label in listOf("选择单个日期", "选择日期范围", "受控日期选择")) {
                ListItem(label, onPress = { open(label) })
            }
        }
        List(renderHeader = "基础配置") {
            for (label in listOf("自定义标题", "自定义确认文案", "周一作为每周的第一天", "限制日期范围（单选）", "限制日期范围（多选）")) {
                ListItem(label, onPress = { open(label) })
            }
        }
        List(renderHeader = "自定义样式") {
            for (label in listOf("自定义日期顶部信息", "自定义日期底部信息", "自定义日期渲染", "高级自定义样式")) {
                ListItem(label, onPress = { open(label) })
            }
        }
        List(renderHeader = "自定义跳转") {
            ListItem("跳转到 3 月后", onPress = {
                monthJump.jumpTo(monthJump.month.plus(3, DateTimeUnit.MONTH))
                open("跳转到 3 月后")
            })
            ListItem("跳转到 3 年后", onPress = {
                yearJump.jumpTo(yearJump.month.plus(3, DateTimeUnit.YEAR))
                open("跳转到 3 年后")
            })
        }
    }
    val bounded = example == "限制日期范围（单选）" || example == "限制日期范围（多选）"
    val theme = AntTheme.current
    CalendarPicker(
        visible = visible,
        onClose = { visible = false },
        onConfirm = {},
        onConfirmSelection = {
            when (example) {
                "受控日期选择" -> selected = it
                "高级自定义样式" -> styledSelection = it
            }
        },
        showTopLabel = example != "高级自定义样式",
        showBottomLabel = example != "高级自定义样式",
        value = when (example) {
            "选择单个日期" -> start..start
            "选择日期范围" -> today..today.plus(2, DateTimeUnit.DAY)
            "受控日期选择" -> selected
            "高级自定义样式" -> styledSelection
            "限制日期范围（单选）" -> today..today
            else -> null
        },
        range = example in setOf("选择日期范围", "受控日期选择", "限制日期范围（多选）", "高级自定义样式"),
        min = when {
            bounded -> LocalDate(minMonth.year, minMonth.month, 5)
            example == "跳转到 3 年后" -> LocalDate(2024, 9, 1)
            else -> null
        },
        max = when {
            bounded -> LocalDate(maxMonth.year, maxMonth.month, 20)
            example == "跳转到 3 年后" -> LocalDate(2029, 11, 1)
            else -> null
        },
        title = if (example == "自定义标题") "请选择日期" else null,
        confirmText = if (example == "自定义确认文案") "确认选择" else "确定",
        mondayFirst = example == "周一作为每周的第一天",
        state = when (example) {
            "跳转到 3 月后" -> monthJump
            "跳转到 3 年后" -> yearJump
            else -> null
        },
        renderTop = if (example == "自定义日期顶部信息") {
            { date -> listOf("初一", "初二", "初三").getOrNull(date.day - 1) }
        } else null,
        renderLabel = if (example == "自定义日期底部信息") {
            { date -> if (date.day in 16..19) "¥100" else null }
        } else null,
        renderDate = if (example == "自定义日期渲染") {
            { date ->
                Box(
                    Modifier.size(26.dp).background(
                        if (date.day in 16..19) theme.fillSelection else Color.Transparent,
                        CircleShape,
                    ),
                    contentAlignment = Alignment.Center,
                ) { Text(date.day.toString(), style = TextStyle(fontSize = 18.sp)) }
            }
        } else null,
        renderCell = if (example == "高级自定义样式") {
            { cell, default ->
                if (cell.selected) {
                    Box(
                        Modifier.fillMaxSize().background(theme.fillSelection, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text(cell.date.day.toString(), style = TextStyle(color = theme.brandPrimary, fontSize = 18.sp)) }
                } else default()
            }
        } else null,
    )
}

@Composable
internal fun WebDropdownDemo() {
    var sort by remember { mutableStateOf("综合排序") }
    val imperative = rememberDropdownState()
    var outsideTaps by remember { mutableIntStateOf(0) }
    val theme = AntTheme.current
    val twoItems = listOf(
        DropdownItem("sorter", "排序") { DropdownText("排序内容", 4) },
        DropdownItem("bizop", "商机筛选") { DropdownText("商机筛选内容", 4) },
    )
    val threeItems = twoItems + DropdownItem("more", "更多筛选") { DropdownText("更多筛选内容", 4) }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("一列", contentPadding = 0.dp) {
            Dropdown(listOf(DropdownItem("sorter", "排序") {
                RadioGroup(Modifier.padding(12.dp), value = sort, onChange = { sort = it as String }) {
                    Space(vertical = true, block = true) {
                        for (label in listOf("综合排序", "距离最近", "评分最高")) {
                            Radio(label, Modifier.fillMaxWidth(), value = label)
                        }
                    }
                }
            }))
        }
        WebExampleBlock("两列", contentPadding = 0.dp) {
            Dropdown(twoItems)
        }
        WebExampleBlock("三列", contentPadding = 0.dp) {
            Dropdown(threeItems)
        }
        WebExampleBlock("自定义arrow", contentPadding = 0.dp) {
            Dropdown(
                threeItems.map { item ->
                    if (item.key == "bizop") item.copy(arrow = {
                        Icon(MobileIcon.ArrowDownCircleOutline, size = 9.sp, color = theme.colorIconBase)
                    }) else item
                },
                arrow = { Icon(MobileIcon.DownOutline, size = 9.sp, color = theme.colorIconBase) },
            )
        }
        WebExampleBlock("点击内部按钮隐藏", contentPadding = 0.dp) {
            Dropdown(
                listOf(DropdownItem("sorter", "排序") {
                    DropdownText("排序内容", 4)
                    Button(
                        "确定", type = ButtonType.Primary, block = true,
                        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                        onPress = imperative::close,
                    )
                }),
                state = imperative,
            )
        }
        WebExampleBlock("避免自动关闭", contentPadding = 0.dp) {
            Dropdown(
                listOf(DropdownItem("sorter", "排序") { DropdownText("内容", 4) }),
                closeOnMaskClick = false,
                closeOnClickAway = false,
            )
        }
        WebExampleBlock("点击外部关闭", contentPadding = 0.dp) {
            Button("外部操作 $outsideTaps", modifier = Modifier.padding(horizontal = 12.dp), onPress = { outsideTaps++ })
        }
        Dropdown(
            listOf(DropdownItem("sorter", "外部关闭排序") { DropdownText("外部关闭内容", 4) }),
            closeOnMaskClick = false,
            closeOnClickAway = true,
        )
    }
}

@Composable
private fun DropdownText(label: String, lines: Int) {
    Text(List(lines) { label }.joinToString("\n"), Modifier.padding(12.dp))
}

@Composable
internal fun WebErrorBlockDemo() {
    var fullPage by remember { mutableStateOf(false) }
    val theme = AntTheme.current
    if (fullPage) {
        Column(Modifier.fillMaxSize().background(theme.fillBase)) {
            Button("返回示例", modifier = Modifier.padding(horizontal = 12.dp), onPress = { fullPage = false })
            ErrorBlock(Modifier.weight(1f), fullPage = true)
        }
    } else {
        Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
            WebExampleBlock("全页错误") {
                Button("显示全页错误", onPress = { fullPage = true })
            }
            WebExampleBlock("四种状态") {
                Space(vertical = true, block = true, verticalGap = 16.dp) {
                    for (status in ErrorBlockStatus.entries) ErrorBlock(status = status)
                }
            }
            WebExampleBlock("自定义") {
                ErrorBlock(
                    imageHeight = 150.dp,
                    image = {
                        androidx.compose.foundation.Image(
                            painterResource(Res.drawable.error_custom_empty), null, Modifier.fillMaxHeight(),
                        )
                    },
                    descriptionContent = {
                        Row {
                            Text("Customize ")
                            Text("Description", style = TextStyle(color = theme.brandPrimary))
                        }
                    },
                ) {
                    Button("Create Now", type = ButtonType.Primary)
                }
            }
            WebExampleBlock("替换图片") {
                Space(vertical = true, block = true, verticalGap = 16.dp) {
                    ErrorBlock()
                    ErrorBlock(status = ErrorBlockStatus.Empty, image = {
                        androidx.compose.foundation.Image(
                            painterResource(Res.drawable.error_alternate_empty), null, Modifier.fillMaxHeight(),
                        )
                    })
                }
            }
            WebExampleBlock("使用图标") {
                Space(vertical = true, block = true, verticalGap = 16.dp) {
                    for ((status, icon) in listOf(
                        ErrorBlockStatus.Default to MobileIcon.FileWrongOutline,
                        ErrorBlockStatus.Empty to MobileIcon.SearchOutline,
                    )) {
                        ErrorBlock(status = status, image = {
                            Icon(icon, size = 48.sp, color = theme.colorTextCaption)
                        })
                    }
                }
            }
        }
    }
}

@Composable
internal fun WebFloatingBubbleDemo() {
    val variants = listOf("基础", "磁吸", "角落", "受控")
    var variant by remember { mutableStateOf(variants.first()) }
    var controlled by remember { mutableStateOf(FloatingBubbleOffset((-24).dp, (-24).dp)) }
    Box(Modifier.fillMaxSize()) {
        Segmented(
            variants.map { SegmentedOption(it) },
            modifier = Modifier.padding(12.dp),
            value = variant,
            block = true,
            onChange = { variant = it },
        )
        Column(Modifier.align(Alignment.Center).padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            WebDemoDescription(when (variant) {
                "磁吸" -> "在 x 轴、y 轴方向上都允许拖动，并且会自动磁吸到 x 轴方向上最近的一边"
                "角落" -> "只允许在左下角和右下角"
                "受控" -> "受控模式"
                else -> "尝试拖拽和点击一下气泡吧"
            }, androidx.compose.ui.text.style.TextAlign.Center)
            if (variant == "受控") {
                Divider()
                WebDemoDescription("x: ${controlled.x.value.toInt()}")
                WebDemoDescription("y: ${controlled.y.value.toInt()}")
            }
        }
        key(variant) {
            FloatingBubble(
                onClick = { if (variant == "基础") Toast.show("你点击了气泡") },
                axis = when (variant) {
                    "角落" -> FloatingBubbleAxis.Horizontal
                    "基础" -> FloatingBubbleAxis.Vertical
                    else -> FloatingBubbleAxis.Both
                },
                magnetic = if (variant == "磁吸" || variant == "角落") FloatingBubbleMagnetic.Horizontal else null,
                edgeDistance = if (variant == "受控") 0.dp else 24.dp,
                initialRight = if (variant == "受控") 0.dp else 24.dp,
                initialBottom = if (variant == "受控") 0.dp else 24.dp,
                offset = if (variant == "受控") controlled else null,
                onOffsetChange = { if (variant == "受控") controlled = it },
            ) {
                Icon(
                    MobileIcon.MessageFill,
                    Modifier.semantics { contentDescription = "浮动气泡" },
                    size = 32.sp,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
internal fun WebFloatingPanelDemo() {
    val variants = listOf("基础", "透明度", "组合", "顶部")
    var variant by remember { mutableStateOf(variants.first()) }
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize()) {
        Segmented(
            variants.map { SegmentedOption(it) },
            modifier = Modifier.padding(12.dp),
            value = variant,
            block = true,
            onChange = { variant = it },
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).background(Color(0xFFFAFBFC))) {
            val maxPanel = maxHeight * 0.8f
            val stops = when (variant) {
                "组合" -> listOf(72.dp, 191.dp, maxPanel)
                "透明度" -> listOf(100.dp, maxHeight * 0.2f, maxPanel)
                else -> listOf(100.dp, maxHeight * 0.4f, maxPanel)
            }.map { it.coerceAtMost(maxHeight) }
            key(variant) {
                val state = rememberFloatingPanelState()
                var shown by remember { mutableStateOf(stops.first()) }
                val top = variant == "顶部"
                if (variant == "组合") {
                    Button("展开地点面板", modifier = Modifier.padding(12.dp), onPress = { state.setHeight(stops[1]) })
                } else if (variant == "透明度") {
                    Text("结合 onHeightChange 实现透明度变化", Modifier.padding(12.dp))
                }
                FloatingPanel(
                    stops,
                    Modifier.align(if (top) Alignment.TopCenter else Alignment.BottomCenter),
                    placement = if (top) FloatingPanelPlacement.Top else FloatingPanelPlacement.Bottom,
                    state = state,
                    onHeightChange = { shown = it },
                ) {
                    when (variant) {
                        "透明度" -> {
                            val alpha = (shown.value / maxPanel.value).coerceIn(0f, 1f)
                            Box(
                                Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
                                    Color(0xFFB993D6).copy(alpha = alpha), Color(0xFF8CA6DB).copy(alpha = alpha),
                                ))),
                            )
                        }
                        "组合" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                            var focused by remember { mutableStateOf(false) }
                            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchBar(
                                    modifier = Modifier.weight(1f),
                                    placeholder = "Search for a place or address",
                                    showCancelButton = true,
                                    onFocus = { focused = true; state.setHeight(maxPanel) },
                                    onBlur = { focused = false },
                                )
                                if (!focused) Avatar(null)
                            }
                            List(renderHeader = "Favorites") {
                                Space(Modifier.padding(12.dp), block = true, justify = SpaceJustify.Around) {
                                    for (name in listOf("Home", "Work", "School")) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Avatar(null)
                                            Text(name)
                                        }
                                    }
                                }
                            }
                            List(renderHeader = "Find Nearby") {
                                for (name in listOf("Restaurants", "Coffee", "Shopping", "Hotels")) {
                                    ListItem(name, thumb = { Icon(MobileIcon.SearchOutline, size = 18.sp) })
                                }
                            }
                        }
                        else -> LazyColumn {
                            items(('A'..'Q').toList()) { ListItem(it.toString()) }
                        }
                    }
                }
            }
        }
    }
}

private const val SecondPhoto = "https://images.unsplash.com/photo-1620476214170-1d8080f65cdb?auto=format&w=800&q=80"

private val ViewerPhotos = listOf(
    "https://images.unsplash.com/photo-1620476214170-1d8080f65cdb?auto=format&fit=crop&w=3150&q=80",
    "https://images.unsplash.com/photo-1601128533718-374ffcca299b?auto=format&fit=crop&w=3128&q=80",
    "https://images.unsplash.com/photo-1567945716310-4745a6b7844b?auto=format&fit=crop&w=3113&q=80",
    "https://images.unsplash.com/photo-1624993590528-4ee743c9896e?auto=format&fit=crop&w=200&h=1000&q=80",
)

@Composable internal fun WebImageViewerDemo() {
    var visible by remember { mutableStateOf<String?>(null) }
    var closing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val video = "https://mdn.alipayobjects.com/huamei_iwk9zp/afts/file/A*uYT7SZwhJnUAAAAAAAAAAAAADgCCAQ"
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("单张图片预览") { Button("显示图片", onPress = { visible = "single" }) }
        WebExampleBlock("多张图片预览") { Button("显示图片", onPress = { visible = "multi" }) }
        WebExampleBlock("指令式调用") { Button("显示图片", onPress = { showImageViewer(ViewerPhotos) }) }
        WebExampleBlock("手动控制关闭") {
            Button("显示图片并在3秒后关闭", onPress = {
                val handler = showImageViewer(ViewerPhotos.take(1))
                scope.launch { delay(3000); handler.close() }
            })
        }
        WebExampleBlock("自定义底部额外内容") { Button("显示图片", onPress = { visible = "footer" }) }
        WebExampleBlock("自定义预览内容") { Button("显示图片", onPress = { visible = "media" }) }
    }
    val variant = visible
    if (variant != null) key(variant) {
        ImageViewer(
            visible = !closing,
            images = when (variant) {
                "single" -> ViewerPhotos.take(1)
                "media" -> listOf(video, ViewerPhotos.first())
                else -> ViewerPhotos
            },
            initialIndex = if (variant == "multi" || variant == "footer") 1 else 0,
            onClose = { closing = true },
            options = ImageViewerOptions(
                afterClose = { visible = null; closing = false },
                renderFooter = if (variant == "footer") ({ _, index ->
                    Text(
                        "查看原图${index + 1}",
                        Modifier.padding(16.dp).clip(RoundedCornerShape(100.dp))
                            .background(Color(0x66999999)).clickable { println("Loading...") }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        style = TextStyle(color = Color.White, fontSize = 12.sp),
                    )
                }) else null,
                renderMedia = if (variant == "media") ({ uri, index ->
                    if (index == 0) ({ ImageViewerVideo(uri) }) else null
                }) else null,
            ),
        )
    }
}

@Composable
internal expect fun ImageViewerVideo(uri: String)

@Composable internal fun WebImageUploaderDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { UploadExample() }
        WebExampleBlock("上传状态") {
            UploadExample(fail = true, note = "尝试上传几张图片，可以看到上传中和失败的效果")
        }
        WebExampleBlock("限制上传大小") {
            UploadExample(sizeLimit = 1024 * 1024L, note = "当用户选择的文件超过 1M 时，跳过上传并提示用户")
        }
        WebExampleBlock("限制图片数量") {
            UploadExample(maxCount = 3, note = "限制用户最多上传 3 张图片，当达到最大数量时隐藏掉上传按钮")
        }
        WebExampleBlock("删除图片确认") {
            UploadExample(confirmDelete = true, note = "当用户删除图片时，进行确认，确认后可删除图片")
        }
        WebExampleBlock("自定义大小") { UploadExample(size = 90.dp) }
        WebExampleBlock("自定义列数") { UploadExample(columns = 5) }
        WebExampleBlock("自定义上传按钮") { UploadExample(customButton = true) }
        WebExampleBlock("手动调起相册") { UploadExample(manual = true) }
    }
}

internal data class ShowcasePhoto(val uri: String, val size: Long?)

@Composable
internal expect fun rememberShowcasePhotoPicker(multiple: Boolean, onPicked: (List<ShowcasePhoto>) -> Unit): () -> Unit

@Composable
private fun UploadExample(
    fail: Boolean = false,
    sizeLimit: Long? = null,
    maxCount: Int = Int.MAX_VALUE,
    confirmDelete: Boolean = false,
    size: androidx.compose.ui.unit.Dp = 80.dp,
    columns: Int? = null,
    customButton: Boolean = false,
    manual: Boolean = false,
    note: String? = null,
) {
    val source = "https://images.unsplash.com/photo-1567945716310-4745a6b7844b?auto=format&fit=crop&w=300&q=60"
    var items by remember { mutableStateOf(List(if (columns == null) 1 else 2) { ImageUploadItem("initial-$it", source) }) }
    var nextId by remember { mutableIntStateOf(0) }
    var pendingDeletion by remember { mutableStateOf<ImageUploadItem?>(null) }
    val scope = rememberCoroutineScope()
    val theme = AntTheme.current
    val pick = rememberShowcasePhotoPicker(maxCount != Int.MAX_VALUE) { photos ->
        val allowed = photos.filter { sizeLimit == null || (it.size ?: 0) <= sizeLimit }
        if (allowed.size < photos.size) Toast.show("请选择小于 1M 的图片")
        val remaining = (maxCount - items.size).coerceAtLeast(0)
        if (allowed.size > remaining) Toast.show("最多选择 $maxCount 张图片，你多选了 ${allowed.size - remaining} 张")
        val uploads = allowed.take(remaining).map { ImageUploadItem("upload-${nextId++}", it.uri, ImageUploadStatus.Uploading) }
        items += uploads
        if (uploads.isNotEmpty()) scope.launch {
            val ids = uploads.map(ImageUploadItem::key).toSet()
            delay(3000)
            items = items.map {
                if (it.key !in ids) it else it.copy(status = if (fail) ImageUploadStatus.Failed else ImageUploadStatus.Complete)
            }
        }
    }
    Space(vertical = true, block = true) {
        ImageUploader(
            items, onAdd = pick, maxCount = maxCount, tileSize = size,
            onRemove = { item -> if (confirmDelete) pendingDeletion = item else items = items.filterNot { it.key == item.key } },
            onPreview = { item -> item.uri?.let { showImageViewer(listOf(it)) } },
            style = ImageUploaderStyle(columns = columns),
            addContent = if (customButton) ({
                Box(Modifier.size(80.dp).background(theme.fillGrey, RoundedCornerShape(40.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(MobileIcon.PictureOutline, size = 32.sp, color = theme.colorTextCaption)
                }
            }) else null,
        )
        if (manual) Button("手动调起相册", onPress = pick)
        if (note != null) Text(note, style = TextStyle(color = theme.colorTextCaption))
    }
    Dialog(
        visible = pendingDeletion != null,
        onClose = { pendingDeletion = null },
        content = { Text("是否确认删除") },
        actions = listOf(
            ModalAction("取消"),
            ModalAction("确定") {
                val key = pendingDeletion?.key
                items = items.filterNot { it.key == key }
                true
            },
        ),
    )
}

private val IndexedWords = listOf("lorem", "ipsum", "dolor", "amet", "magna", "consectetur", "adipiscing",
    "vehicula", "ullamcorper", "sapien", "euismod", "vestibulum", "suspendisse", "aliquam", "ligula",
    "volutpat", "pharetra", "viverra", "dignissim")

private val IndexedSections = ('A'..'Z').mapIndexed { index, letter ->
    letter to List(3 + (index * 5) % 7) { row ->
        "${IndexedWords[(index * 3 + row) % IndexedWords.size]} ${IndexedWords[(index + row * 7 + 1) % IndexedWords.size]}"
    }
}

@Composable
internal fun WebIndexBarDemo() {
    val variants = listOf("基础", "指定索引", "搜索")
    var variant by remember { mutableStateOf(variants.first()) }
    Column(Modifier.fillMaxSize()) {
        Segmented(variants.map { SegmentedOption(it) }, modifier = Modifier.padding(12.dp), value = variant, block = true, onChange = { variant = it })
        key(variant) {
            val state = rememberIndexBarState()
            var query by remember { mutableStateOf("") }
            val searching = variant == "搜索"
            if (variant != "基础") LaunchedEffect(state) { state.scrollTo("D") }
            if (searching) {
                SearchBar(
                    placeholder = "请输入搜索关键词",
                    value = query,
                    showCancelButton = true,
                    onChange = { query = it },
                )
            }
            val needle = query.trim()
            val sections = remember(needle) {
                IndexedSections.mapNotNull { (letter, values) ->
                    val rows = if (needle.isBlank() || needle.equals(letter.toString(), ignoreCase = true)) values
                    else values.filter { it.contains(needle, ignoreCase = true) }
                    if (rows.isEmpty()) null else IndexBarSection(letter.toString(), title = "标题$letter") {
                        rows.forEach { ListItem(it) }
                    }
                }
            }
            IndexBar(sections, modifier = Modifier.weight(1f), state = state)
        }
    }
}

@Composable internal fun WebPullToRefreshDemo() {
    val options = listOf("基础", "自定义文案", "刷新失败", "嵌套滚动")
    var mode by remember { mutableIntStateOf(0) }
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize()) {
        Segmented(options.map { SegmentedOption(it) }, Modifier.padding(12.dp), value = options[mode], block = true,
            onChange = { mode = options.indexOf(it) })
        key(mode) {
            var revision by remember { mutableIntStateOf(0) }
            val words = remember { listOf("lorem", "ipsum", "dolor", "consectetur", "adipiscing", "vitae", "molestie", "rhoncus",
                "consequat", "finibus", "tincidunt", "venenatis", "porta", "rutrum", "egestas", "pellentesque", "vestibulum", "dignissim") }
            fun word(index: Int) = words[(index + revision) % words.size]
            var rows by remember { mutableStateOf(words) }
            val style = PullRefreshStyle(renderStatus = if (mode == 1) ({ status ->
                Text(when (status) {
                    PullRefreshStatus.Pulling -> "用力拉"
                    PullRefreshStatus.CanRelease -> "松开吧"
                    PullRefreshStatus.Refreshing -> "玩命加载中..."
                    PullRefreshStatus.Complete -> "好啦"
                }, style = TextStyle(color = theme.colorTextCaption))
            }) else null)
            PullToRefresh(
                onRefresh = {
                    delay(1000)
                    if (mode == 2) {
                        Toast.show(ToastOptions(content = "刷新失败", iconType = ToastType.Fail))
                        throw IllegalStateException("Refresh failed")
                    }
                    revision++
                    if (mode == 0 || mode == 1) rows = List(18) { word(it) } + rows
                },
                modifier = Modifier.weight(1f),
                style = style,
            ) {
                when (mode) {
                    2 -> BoxWithConstraints(Modifier.fillMaxSize()) {
                        val viewport = maxHeight
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Box(Modifier.fillMaxWidth().height(viewport), contentAlignment = Alignment.Center) {
                                Text("下拉刷新一下试试", style = TextStyle(color = theme.colorTextCaption))
                            }
                        }
                    }
                    3 -> Column(Modifier.fillMaxSize()) {
                        List(renderHeader = "头部的一些内容", mode = ListMode.Card) {
                            repeat(3) { ListItem(word(it)) }
                        }
                        TabsStrip(listOf(Tab("面板 A"), Tab("面板 B")), Modifier.padding(top = 12.dp))
                        LazyColumn(Modifier.weight(1f)) {
                            items(20) { index -> ListItem(word(index + 3)) }
                        }
                    }
                    else -> LazyColumn {
                        items(rows) { word -> ListItem(word) }
                    }
                }
            }
        }
    }
}

@Composable internal fun WebResultPageDemo() {
    val examples = listOf("基础", "详情", "卡片", "按钮", "自定义")
    var mode by remember { mutableIntStateOf(0) }
    val description = "内容详情可折行，建议不超过两行建议不超过两行建议不超过两行"
    Column(Modifier.fillMaxSize()) {
        Segmented(examples.map { SegmentedOption(it) }, Modifier.padding(12.dp), value = examples[mode], block = true,
            onChange = { mode = examples.indexOf(it) })
        key(mode) {
            when (mode) {
                0 -> ResultPage("操作成功", description = description)
                1 -> ResultPage("操作成功", description = description, details = listOf(
                    ResultDetail("收款方", "张三", bold = true),
                    ResultDetail("付款方式", "账户余额"),
                    ResultDetail("转账金额", "¥100.00"),
                    ResultDetail("转账金额", "¥100.00"),
                    ResultDetail("转账金额", "¥100.00"),
                ))
                2 -> ResultPage("操作成功", description = description) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResultPageCard(Modifier.height(64.dp)) { Text("搭配 ResultPage.Card 使用", Modifier.padding(8.dp)) }
                        Card(modifier = Modifier.height(128.dp)) { Text("搭配 Card 使用") }
                    }
                }
                3 -> ResultPage("操作成功", description = description,
                    secondaryAction = FooterLink("辅助操作") { Toast.show("点击了辅助按钮") },
                    primaryAction = FooterLink("主要操作") { Toast.show("点击了主要按钮") })
                else -> ResultPage(
                    title = "支付成功", status = ResultStatus.Waiting,
                    details = listOf(ResultDetail("肯德基（嘉里中心店）", "¥ 36.50", bold = true), ResultDetail("付款方式", "账户余额")),
                    secondaryAction = FooterLink("辅助操作"), primaryAction = FooterLink("主要操作"),
                    style = ResultPageStyle(
                        icon = { Icon(MobileIcon.AlipayCircleFill, size = 32.sp, color = Color.White) },
                        title = { Text("支付成功", style = TextStyle(fontSize = 15.sp)) },
                        description = {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("¥", Modifier.padding(end = 4.dp), style = TextStyle(fontSize = 32.sp, color = Color.White, lineHeight = 45.sp))
                                Text("36.50", style = TextStyle(fontSize = 48.sp, color = Color.White, lineHeight = 67.sp))
                            }
                        },
                    ),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResultPageCard(Modifier.height(64.dp))
                        repeat(5) { ResultPageCard(Modifier.height(128.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WebWaterMarkDemo() {
    var variant by remember { mutableIntStateOf(0) }
    var scope by remember { mutableStateOf("全页面水印") }
    val local = scope == "局部水印"
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Segmented(
            listOf(SegmentedOption("全页面水印"), SegmentedOption("局部水印")),
            modifier = Modifier.padding(12.dp),
            value = scope,
            block = true,
            onChange = { scope = it },
        )
        if (local) {
            WebExampleBlock("局部水印") {
                Box(Modifier.fillMaxWidth().aspectRatio(1.5f)) {
                    Image(
                        "https://images.unsplash.com/photo-1529919864908-4c7b46026144?ixid=MnwxMjA3fDB8MHxwcm9maWxlLXBhZ2V8NTN8fHxlbnwwfHx8fA%3D%3D&ixlib=rb-1.2.1&auto=format&fit=crop&w=900&q=60",
                        Modifier.fillMaxSize(),
                    )
                    WaterMark(
                        lines = listOf("Ant Design Mobile"), modifier = Modifier.matchParentSize(),
                        fullPage = false, gapX = 12.dp, gapY = 24.dp,
                    )
                }
                Text(
                    "把 WaterMark 放到一个 relative 定位的父元素，它会自动撑满这个父元素的范围。",
                    style = TextStyle(color = theme.colorTextCaption, fontSize = 13.sp),
                )
            }
        } else {
            Column(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                listOf("普通水印", "多行文字水印", "图片水印").forEachIndexed { index, label ->
                    Button(label, onPress = { variant = index })
                }
            }
        }
    }
    if (!local) {
        when (variant) {
            0 -> WaterMark(lines = listOf("Ant Design Mobile"))
            1 -> WaterMark(lines = listOf("Ant Design Mobile", "Ant Design Mobile Pro"))
            2 -> WaterMark(
                image = painterResource(Res.drawable.water_mark_logo),
                tileWidth = 140.dp, tileHeight = 80.dp, imageWidth = 115.dp, imageHeight = 36.dp,
            )
        }
    }
}
