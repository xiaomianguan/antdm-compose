package com.antdm.showcase.demos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.locale.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import com.antdm.showcase.resources.Res
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private val weekdays = PickerData.Independent(
    listOf(
        listOf("周一" to "Mon", "周二" to "Tues", "周三" to "Wed", "周四" to "Thur", "周五" to "Fri"),
        listOf("上午" to "am", "下午" to "pm"),
    ).map { column -> column.map { (label, value) -> PickerOption(label, value) } },
)

@Composable
fun PickerViewDemo() {
    var selected by remember { mutableStateOf<kotlin.collections.List<String>?>(null) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基础用法") { PickerView(weekdays) }
        List(renderHeader = "自定义高度") { PickerView(weekdays, Modifier.height(450.dp), itemHeight = 55.dp) }
        List(renderHeader = "受控模式") { PickerView(weekdays, value = selected, onChange = { selected = it.values }) }
    }
}

@Composable
fun PickerDemo() {
    val data = PickerData.Cascading(districtOptions())
    val empty = PickerData.Cascading<String>(emptyList())
    var selected by remember { mutableStateOf(emptyList<String>()) }
    var custom by remember { mutableStateOf(emptyList<String>()) }
    var visible by remember { mutableStateOf(false) }
    var labels by remember { mutableStateOf(" 未选择") }
    var loadAsync by remember { mutableStateOf(false) }
    val asyncData by produceState(empty, data, loadAsync) {
        if (loadAsync) {
            delay(500)
            value = data
        }
    }
    Column {
        List(renderHeader = "List Children") {
            Picker(data, cols = 3, value = selected, onChange = { selected = it.values }) { extra, open ->
                ListItem("省市选择", extra = extra, onPress = open, arrow = ListArrow.Horizontal)
            }
            Picker(asyncData, cols = 2, value = selected, onChange = { selected = it.values }) { extra, open ->
                ListItem("省市选择(异步加载)", extra = extra, arrow = ListArrow.Horizontal, onPress = {
                    loadAsync = true
                    open()
                })
            }
            Picker(data, cols = 2, value = custom, title = "选择地区", onChange = { custom = it.values }) { extra, open ->
                Row(
                    Modifier.fillMaxWidth().height(36.dp).clickable(onClick = open).padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Customized children", Modifier.weight(1f))
                    Text(extra, style = TextStyle(color = Color(0xFF888888)))
                }
            }
        }
        List(renderHeader = "visible 控制显示/隐藏") {
            Row(Modifier.padding(start = 16.dp, top = 5.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Button("选择", type = ButtonType.Primary, onPress = { visible = true })
                Text(labels)
            }
            Picker(data, cols = 3, visible = visible, onVisibleChange = { visible = it }, onOk = { selection ->
                labels = selection.items.joinToString(",") { it.label }
            })
        }
    }
}

@Composable
internal fun districtOptions(): kotlin.collections.List<PickerOption<String>> {
    val options by produceState(emptyList<PickerOption<String>>()) {
        val district = Res.readBytes("files/district.json").decodeToString()
        value = Json.parseToJsonElement(district).jsonArray.map { districtOption(it.jsonObject) }
    }
    return options
}

private fun districtOption(json: JsonObject): PickerOption<String> = PickerOption(
    label = json.getValue("label").jsonPrimitive.content,
    value = json.getValue("value").jsonPrimitive.content,
    children = (json["children"] as? JsonArray).orEmpty().map { districtOption(it.jsonObject) },
)

@Composable
fun DatePickerDemo() {
    val now = remember { currentLocalDateTime() }
    val localizedLabel: @Composable (DatePrecision, Int) -> Unit = { field, number ->
        Text(dateLabel(field, number))
    }
    Column {
        WebExampleBlock("基础用法") {
            DatePickerExample(title = "时间选择", maximum = now)
        }
        WebExampleBlock("渲染所选值") {
            DatePicker(
                defaultValue = now,
                maxDate = now,
                format = { it.toDemoDateString() },
            ) { selected, open ->
                Space(align = SpaceAlign.Center) {
                    Button("选择", onPress = open)
                    Text(selected)
                }
            }
        }
        WebExampleBlock("控制选择精度") {
            Space(wrap = true) {
                DatePickerExample(button = "年-月", precision = DatePrecision.Month, showTime = true)
                DatePickerExample(button = "年-月-日-时-分", precision = DatePrecision.Minute, showTime = true)
            }
        }
        WebExampleBlock("自定义每列的渲染内容") {
            DatePickerExample(
                title = "时间选择", initial = now, maximum = now, renderLabel = localizedLabel,
            )
        }
        WebExampleBlock("周选择器") {
            DatePickerExample(initial = now, precision = DatePrecision.WeekDay, renderLabel = localizedLabel)
        }
        WebExampleBlock("季度选择器") {
            DatePickerExample(initial = now, precision = DatePrecision.Quarter, renderLabel = localizedLabel)
        }
        WebExampleBlock("至今") {
            var visible by remember { mutableStateOf(false) }
            var selectedTillNow by remember { mutableStateOf(false) }
            Button("选择", onPress = { visible = true })
            DatePicker(
                defaultValue = now,
                maxDate = now,
                visible = visible,
                title = "时间选择",
                tillNow = true,
                tillNowSelected = selectedTillNow,
                onVisibleChange = { visible = it },
                onTillNowChange = { selectedTillNow = it },
                onChange = { Toast.show("Till Now: $selectedTillNow") },
            )
        }
    }
}

@Composable
private fun DatePickerExample(
    button: String = "选择",
    title: String? = null,
    initial: LocalDateTime? = null,
    maximum: LocalDateTime? = null,
    precision: DatePrecision = DatePrecision.Day,
    renderLabel: (@Composable (DatePrecision, Int) -> Unit)? = null,
    showTime: Boolean = false,
) {
    var visible by remember { mutableStateOf(false) }
    Button(button, onPress = { visible = true })
    val confirm: (LocalDateTime) -> Unit = {
        val date = it.toDemoDateString()
        Toast.show(if (showTime) "$date ${it.time}" else date)
    }
    if (maximum == null) {
        DatePicker(
            defaultValue = initial, precision = precision, visible = visible, title = title,
            renderLabel = renderLabel, onVisibleChange = { visible = it }, onOk = confirm,
        )
    } else {
        DatePicker(
            defaultValue = initial, precision = precision, visible = visible, title = title, maxDate = maximum,
            renderLabel = renderLabel, onVisibleChange = { visible = it }, onOk = confirm,
        )
    }
}

private fun LocalDateTime.toDemoDateString(): String {
    val weekday = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
    val monthName = month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
    return "$weekday $monthName ${day.toString().padStart(2, '0')} $year"
}

@Composable
fun DatePickerViewDemo() {
    val now = remember { currentLocalDateTime() }
    var value by remember { mutableStateOf(now) }
    val renderDateLabel: @Composable (DatePrecision, Int) -> Unit = { field, number ->
        Text(dateLabel(field, number))
    }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now)
        }
        WebExampleBlock("自定义高度", contentPadding = 0.dp) {
            DatePickerView(Modifier.height(500.dp), defaultValue = now)
        }
        WebExampleBlock("受控模式", contentPadding = 0.dp) {
            DatePickerView(value = value, onChange = { value = it })
        }
        WebExampleBlock("自定义每列的渲染内容", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, renderLabel = renderDateLabel)
        }
        WebExampleBlock("周选择器", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, precision = DatePrecision.WeekDay, renderLabel = renderDateLabel)
        }
        WebExampleBlock("季度选择器", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, precision = DatePrecision.Quarter, renderLabel = renderDateLabel)
        }
        WebExampleBlock("过滤可供选择的时间", contentPadding = 0.dp) {
            DatePickerView(
                defaultValue = now,
                precision = DatePrecision.Hour,
                renderLabel = renderDateLabel,
                filter = { field, number, candidate ->
                    when (field) {
                        DatePrecision.Day -> candidate.date.dayOfWeek.isoDayNumber <= 5
                        DatePrecision.Hour -> number in 14..18
                        else -> true
                    }
                },
            )
        }
        WebExampleBlock("至今", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, maxDate = now, tillNow = true)
        }
        WebExampleBlock("过滤时间", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, precision = DatePrecision.Hour, filter = { field, number, candidate ->
                when (field) {
                    DatePrecision.Year -> number > now.year - 3
                    DatePrecision.Month -> number % 2 == 0
                    DatePrecision.Day -> number >= 5 && candidate.date.dayOfWeek.isoDayNumber <= 5
                    DatePrecision.Hour -> number in 14..18
                    else -> true
                }
            })
        }
        WebExampleBlock("周选择器过滤", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, precision = DatePrecision.WeekDay, filter = { field, number, _ ->
                when (field) {
                    DatePrecision.Year -> number > now.year - 3
                    DatePrecision.Week -> number >= 10
                    DatePrecision.WeekDay -> number in 2..5
                    else -> true
                }
            })
        }
        WebExampleBlock("季度选择器过滤", contentPadding = 0.dp) {
            DatePickerView(defaultValue = now, precision = DatePrecision.Quarter, filter = { field, number, _ ->
                when (field) {
                    DatePrecision.Year -> number > now.year - 3
                    DatePrecision.Quarter -> number % 2 == 0
                    else -> true
                }
            })
        }
        WebExampleBlock("过滤时间", contentPadding = 0.dp) {
            Row {
                DatePickerView(Modifier.weight(3f), defaultValue = now)
                PickerView(dayPeriods, Modifier.weight(1f))
            }
        }
    }
}

private val dayPeriods = PickerData.Independent(
    listOf(listOf(PickerOption("上午", "am"), PickerOption("下午", "pm"))),
)

private fun dateLabel(field: DatePrecision, number: Int): String = when (field) {
    DatePrecision.Year -> "${number}年"
    DatePrecision.Month -> "${number}月"
    DatePrecision.Day -> "${number}日"
    DatePrecision.Hour -> "${number}时"
    DatePrecision.Minute -> "${number}分"
    DatePrecision.Second -> "${number}秒"
    DatePrecision.Week -> "${number}周"
    DatePrecision.Quarter -> "${number}季度"
    DatePrecision.WeekDay -> listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")[number - 1]
}

@Composable
fun ProviderDemo() {
    val languages = listOf(
        "中国" to zhCN, "English" to enUS, "Русский" to ruRU, "Español" to esES,
        "Português - BR" to ptBR, "Sverige" to svSE, "Persian" to faIR, "한국" to koKR,
    )
    val options = PickerData.Independent(listOf(languages.map { (label, locale) -> PickerOption(label, locale.locale) }))
    var language by remember { mutableStateOf(enUS.locale) }
    val locale = languages.first { it.second.locale == language }.second
    val seasons = PickerData.Independent(listOf(listOf("2013", "2014"), listOf("春", "夏")).map { column ->
        column.map { PickerOption(it, it) }
    })
    Column(Modifier.verticalScroll(rememberScrollState())) {
        for ((label, sampleLocale) in listOf(
            "中文" to zhCN, "英文" to enUS, "中文(台湾繁体)" to zhTW,
            "中文(香港繁体)" to zhHK, "波斯语" to faIR,
        )) {
            ListHeader(label)
            AntProvider(locale = sampleLocale, isRTL = sampleLocale == faIR) {
                ErrorBlock(status = if (sampleLocale == faIR) ErrorBlockStatus.Default else ErrorBlockStatus.Disconnected)
            }
        }
        ListHeader("设置全局默认值")
        Space(Modifier.padding(horizontal = 12.dp), wrap = true) {
            Button("切换到中文", onPress = {
                setDefaultConfig(getDefaultConfig().copy(locale = zhCN))
                showAlertDialog { Text("已切换到中文") }
            })
            Button("Switch to English", onPress = {
                setDefaultConfig(getDefaultConfig().copy(locale = enUS))
                showAlertDialog { Text("Switched to English") }
            })
        }
        ListHeader("组件图标默认值")
        AntProvider(icons = AntComponentIcons(
            searchBarIcon = { ProviderDemoIcon(MobileIcon.SetOutline, "默认搜索图标") },
            listArrow = { ProviderDemoIcon(MobileIcon.RightOutline, "继承的列表箭头") },
        )) {
            SearchBar(placeholder = "默认图标", modifier = Modifier.padding(horizontal = 12.dp))
            AntProvider(icons = AntComponentIcons(
                searchBarIcon = { ProviderDemoIcon(MobileIcon.FilterOutline, "嵌套搜索图标") },
            )) {
                SearchBar(placeholder = "嵌套默认图标", modifier = Modifier.padding(horizontal = 12.dp))
                List {
                    ListItem("继承外层配置", onPress = {})
                }
                SearchBar(
                    placeholder = "显式传入图标",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    searchIcon = { ProviderDemoIcon(MobileIcon.AddOutline, "显式搜索图标") },
                )
            }
        }
        ProviderComponentIconDemo()
        ListHeader("选择语言")
        AntProvider(locale = locale) {
            WingBlank {
                Picker(options, value = listOf(language), onChange = { language = it.values.first() }) { extra, open ->
                    ListItem("Choose language", extra = extra, arrow = ListArrow.Horizontal, onPress = open)
                }
                WhiteSpace()
                Pagination(total = 5)
                WhiteSpace()
                List(backgroundColor = Color.White) {
                    DatePicker(
                        title = "Select date",
                        minDate = LocalDateTime(2015, 8, 6, 8, 30),
                        maxDate = LocalDateTime(2018, 12, 3, 22, 0),
                    ) { extra, open ->
                        ListItem("DatePicker", extra = extra, arrow = ListArrow.Horizontal, onPress = open)
                    }
                    Picker(seasons) { extra, open ->
                        ListItem("Picker", extra = extra, arrow = ListArrow.Horizontal, onPress = open)
                    }
                    WhiteSpace()
                    SearchBar(placeholder = "Search", showCancelButton = true)
                }
            }
        }
    }
}


@Composable
private fun ProviderDemoIcon(icon: MobileIcon, label: String) {
    Icon(icon, Modifier.semantics { contentDescription = label }, size = 16.sp)
}


@Composable
private fun ProviderComponentIconDemo() {
    var popupVisible by remember { mutableStateOf(false) }
    AntProvider(icons = AntComponentIcons(
        checkListActive = { ProviderDemoIcon(MobileIcon.SmileOutline, "配置的选中标记") },
        collapseArrow = { expanded ->
            ProviderDemoIcon(if (expanded) MobileIcon.MinusOutline else MobileIcon.AddOutline, "配置的折叠标记")
        },
        dropdownArrow = { ProviderDemoIcon(MobileIcon.ArrowDownCircleOutline, "配置的下拉箭头") },
        formHelp = { ProviderDemoIcon(MobileIcon.InformationCircleFill, "配置的表单帮助图标") },
        inputClear = { ProviderDemoIcon(MobileIcon.CloseOutline, "配置的输入清除图标") },
        navBarBack = { ProviderDemoIcon(MobileIcon.LeftOutline, "配置的返回图标") },
        noticeBarIcon = { ProviderDemoIcon(MobileIcon.InformationCircleFill, "配置的通告图标") },
        noticeBarClose = { ProviderDemoIcon(MobileIcon.CloseCircleOutline, "配置的通告关闭图标") },
        popupClose = { ProviderDemoIcon(MobileIcon.CloseCircleOutline, "配置的弹窗关闭图标") },
        result = mapOf(ResultStatus.Success to { ProviderDemoIcon(MobileIcon.SmileOutline, "配置的成功图标") }),
    )) {
        ListHeader("更多组件图标")
        NavBar("导航组件", onBack = { Toast.show("点击了返回") })
        CheckList(listOf(CheckListOption("selected", "选择项")), defaultValue = setOf("selected"))
        Collapse(listOf(CollapsePanel("sample", { Text("折叠面板") }) { Text("展开内容") }))
        Dropdown(listOf(DropdownItem("sample", "下拉菜单") { Text("菜单内容", Modifier.padding(12.dp)) }))
        Input(
            modifier = Modifier.padding(12.dp),
            defaultValue = "可清除内容",
            placeholder = "输入内容",
            allowClear = true,
        )
        Form {
            FormItem(label = "表单字段", labelHelp = "这是字段的帮助信息") {
                Text("字段内容")
            }
        }
        NoticeBar("可关闭的通告", mode = NoticeBarMode.Closable)
        Button("显示配置弹窗", modifier = Modifier.padding(12.dp), onPress = { popupVisible = true })
        Result(title = "操作成功", status = ResultStatus.Success)
        Popup(popupVisible, onClose = { popupVisible = false }, showCloseButton = true) {
            Text("配置弹窗内容", Modifier.padding(24.dp))
        }
    }
}
