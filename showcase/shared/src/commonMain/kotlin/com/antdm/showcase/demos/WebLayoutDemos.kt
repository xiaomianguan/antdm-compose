package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.internal.PlatformBack
import kotlinx.coroutines.launch

private const val AutoCenterShortText = "Lorem ipsum dolor"
private val AutoCenterLongText = """
    Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.
    Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.
    Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur.
    Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.
    Curabitur pretium tincidunt lacus. Nulla gravida orci a odio. Nullam varius, turpis et commodo pharetra,
    est eros bibendum elit, nec luctus magna felis sollicitudin mauris. Integer in mauris eu nibh euismod gravida.
    Duis ac tellus et risus vulputate vehicula. Donec lobortis risus a elit. Etiam tempor.
""".trimIndent().replace('\n', ' ')

@Composable
internal fun WebAutoCenterDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("内容不够整行宽度时自动居中") {
            AutoCenter { Text(AutoCenterShortText) }
        }
        WebExampleBlock("内容达到满宽后保持正常的左对齐") {
            AutoCenter { Text(AutoCenterLongText) }
        }
    }
}

internal val ShowcasePortraits = listOf(
    "https://images.unsplash.com/photo-1548532928-b34e3be62fc6?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ",
    "https://images.unsplash.com/photo-1493666438817-866a91353ca9?ixlib=rb-0.3.5&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&s=b616b2c5b373a80ffc9636ba24f7a4a9",
    "https://images.unsplash.com/photo-1542624937-8d1e9f53c1b9?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ",
    "https://images.unsplash.com/photo-1546967191-fdfb13ed6b1e?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ",
)

@Composable
internal fun WebAvatarDemo() {
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(wrap = true, block = true) { ShowcasePortraits.forEach { Avatar(it) } }
        }
        WebExampleBlock("占位头像") {
            Space(vertical = true, block = true) {
                Avatar("")
                Text(
                    "如果你不传图片，或者图片加载失败，那么会显示一个默认的图像",
                    style = TextStyle(color = theme.colorTextCaption),
                )
            }
        }
        WebExampleBlock("自定义尺寸") {
            Space(wrap = true, block = true) {
                listOf(32, 48, 64).forEach { Avatar(ShowcasePortraits.first(), size = it.dp) }
            }
        }
        WebExampleBlock("配合列表使用", contentPadding = 0.dp) {
            List {
                ListItem(
                    title = "Novalee Spicer",
                    description = "Deserunt dolor ea eaque eos",
                    thumb = { Avatar(ShowcasePortraits.first()) },
                )
            }
        }
    }
}

@Composable
internal fun WebSafeAreaDemo(onBack: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize()) {
        SafeArea(SafeAreaPosition.Top, Modifier.background(Color(0xFFACE0FF)))
        if (onBack != null) NavBar(title = "SafeArea", onBack = onBack)
        // `lorem.generateParagraphs(10)` inside a div: HTML collapses the newlines into one text run.
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(List(10) { AutoCenterLongText }.joinToString(" "))
        }
        SafeArea(SafeAreaPosition.Bottom, Modifier.background(Color(0xFFFFCFAC)))
    }
}

@Composable
internal fun WebProgressCircleDemo() {
    val theme = AntTheme.current
    val mainText = TextStyle(fontSize = 20.sp, lineHeight = 26.sp)
    val secondaryText = TextStyle(fontSize = 10.sp, color = theme.colorTextCaption)
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(horizontalGap = 24.dp) {
                ProgressCircle(80f)
                ProgressCircle(50f) { Text("50%") }
            }
        }
        WebExampleBlock("指定线条宽度") {
            Space(horizontalGap = 24.dp) {
                for (width in listOf(2, 4, 6)) ProgressCircle(75f, trackWidth = width.dp)
            }
        }
        WebExampleBlock("指定画布宽高") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                for ((diameter, percent, font) in listOf(Triple(40, 50, 12), Triple(60, 75, 16), Triple(90, 100, 20))) {
                    ProgressCircle(percent.toFloat(), size = diameter.dp) {
                        Text("$percent%", style = TextStyle(fontSize = font.sp))
                    }
                }
            }
        }
        WebExampleBlock("自定义内部文字") {
            Space(horizontalGap = 24.dp) {
                ProgressCircle(60f, size = 100.dp, trackWidth = 4.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("本月剩余流量", style = secondaryText)
                        Text("60", style = mainText)
                        Text("GB", style = secondaryText)
                    }
                }
                ProgressCircle(30f, size = 100.dp, trackWidth = 4.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("3241", style = mainText)
                        Text("步", style = secondaryText)
                    }
                }
            }
        }
        WebExampleBlock("自定义颜色") {
            Space(horizontalGap = 24.dp) {
                for (color in listOf(theme.brandSuccess, theme.brandWarning, theme.brandError)) {
                    ProgressCircle(60f, fillColor = color) { Text("60%") }
                }
            }
        }
    }
}

/** Background of the upstream demo pages (`#fafbfc`), shown around each demo block. */
internal val WebDemoPageBackground = Color(0xFFFAFBFC)

@Composable
internal fun WebExampleBlock(
    title: String,
    background: Color = AntTheme.current.fillBase,
    contentPadding: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    Text(
        title,
        Modifier.fillMaxWidth().background(WebDemoPageBackground).padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        style = TextStyle(
            fontSize = 14.sp, lineHeight = 20.sp, color = Color(0xFF697B8C),
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        ),
    )
    Column(
        Modifier.fillMaxWidth().background(WebDemoPageBackground).padding(bottom = 12.dp).background(background).padding(contentPadding),
    ) {
        content()
    }
}

/** Upstream `DemoDescription`: weak-colored note inside a demo block. */
@Composable
internal fun WebDemoDescription(text: String, textAlign: androidx.compose.ui.text.style.TextAlign? = null) {
    Text(text, style = TextStyle(color = Color(0xFF999999), textAlign = textAlign ?: androidx.compose.ui.text.style.TextAlign.Unspecified))
}

@Composable
internal fun WebEmptyDemo() {
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState()),
    ) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) { Empty() }
        WebExampleBlock("描述文字", contentPadding = 0.dp) { Empty(description = "暂无数据") }
        WebExampleBlock("自定义样式", contentPadding = 0.dp) {
            Empty(description = "暂无数据", imageWidth = 128.dp, verticalPadding = 64.dp)
        }
        WebExampleBlock("自定义图片", contentPadding = 0.dp) {
            Empty(description = "暂无数据", verticalPadding = 64.dp) {
                Icon(MobileIcon.QuestionCircleOutline, size = 48.sp, color = AntTheme.current.colorIconBase)
            }
        }
    }
}

@Composable
internal fun WebDotLoadingDemo() {
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("默认") { DotLoading() }
        WebExampleBlock("主题色 Loading") { DotLoading(color = theme.brandPrimary) }
        WebExampleBlock("白色 Loading", background = Color(0xFFA5A5A5)) {
            DotLoading(color = Color.White)
        }
        WebExampleBlock("自动适配字号") {
            Row {
                for (fontSize in listOf(14.sp, 18.sp, 24.sp)) {
                    ProvideAntTextStyle(TextStyle(fontSize = fontSize)) {
                        DotLoading(Modifier.alignByBaseline())
                    }
                }
            }
        }
        WebExampleBlock("自动适配文本颜色") {
            for ((label, color) in listOf("绿色文字" to theme.brandSuccess, "红色文字" to theme.brandError)) {
                ProvideAntTextStyle(TextStyle(color = color)) {
                    Row {
                        DotLoading(Modifier.alignByBaseline(), color = Color.Unspecified)
                        Text(label, Modifier.alignByBaseline())
                    }
                }
            }
        }
    }
}

@Composable
internal fun WebSpinLoadingDemo() {
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("默认") { SpinLoading() }
        WebExampleBlock("颜色") {
            Space(wrap = true, block = true, horizontalGap = 16.dp, verticalGap = 16.dp) {
                SpinLoading()
                SpinLoading(color = theme.brandPrimary)
                SpinLoading(color = theme.colorTextBase)
            }
        }
        WebExampleBlock("大小") {
            Space(wrap = true, block = true, horizontalGap = 16.dp, verticalGap = 16.dp) {
                for (size in listOf(24, 32, 48)) SpinLoading(size = size.dp)
            }
        }
    }
}

@Composable
internal fun WebMaskDemo() {
    var choice by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    val close = { visible = false }
    val labels = listOf(
        "显示背景蒙层", "显示浅一些的背景蒙层", "显示深一些的背景蒙层",
        "显示自定义透明度的背景蒙层", "显示白色的背景蒙层", "显示自定义颜色的背景蒙层",
        "显示带内容的背景蒙层",
    )
    val trigger: @Composable (Int) -> Unit = { index ->
        Button(labels[index], onPress = {
            choice = index
            visible = true
        })
    }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { trigger(0) }
        WebExampleBlock("背景蒙层的颜色深度") {
            Space(wrap = true) { for (index in 1..3) trigger(index) }
        }
        WebExampleBlock("背景蒙层的颜色") {
            Column {
                trigger(4)
                trigger(5)
            }
        }
        WebExampleBlock("自定义内容") { trigger(6) }
    }
    Mask(
        visible = visible,
        color = when (choice) {
            4 -> Color.White
            5 -> Color(0xFFDB0A0A).copy(alpha = 0.5f)
            else -> Color.Black
        },
        opacity = when (choice) {
            1 -> 0.35f
            2 -> 0.75f
            3 -> 1f
            else -> 0.55f
        },
        onMaskClick = close,
    ) {
        if (choice == 6) {
            Box(
                Modifier.align(Alignment.Center).size(150.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .pointerInput(Unit) { detectTapGestures {} },
                contentAlignment = Alignment.Center,
            ) { Text("内容", style = TextStyle(color = Color(0xFF333333))) }
        }
    }
}

@Composable
internal fun WebGridDemo() {
    val theme = AntTheme.current
    @Composable fun cell(label: String) {
        Box(
            Modifier.fillMaxWidth().height(17.dp).background(theme.fillBody)
                .border(1.dp, Color(0xFF999999)),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = TextStyle(color = Color(0xFF999999), fontSize = 13.sp))
        }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC))) {
        WebExampleBlock("基础用法") {
            val cells = ('A'..'E').map { GridCell { cell(it.toString()) } }
            Grid(3, cells, horizontalGap = 8.dp, verticalGap = 8.dp)
        }
        WebExampleBlock("控制格子的跨度") {
            val cells = listOf(1, 2, 2, 1, 3).mapIndexed { index, span ->
                GridCell(span) { cell(('A' + index).toString()) }
            }
            Grid(3, cells, horizontalGap = 8.dp, verticalGap = 8.dp)
        }
    }
}

@Composable
internal fun WebScrollMaskDemo() {
    Column {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            ScrollMask(Orientation.Horizontal, Modifier.fillMaxWidth().height(30.dp)) {
                Text(
                    "Lorem ipsum dolor sit amet consectetur adipiscing elit sed do eiusmod tempor incididunt ut labore et dolore magna aliqua enim",
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}


@Composable
internal fun TagDemo() {
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { Tag("123") }
        WebExampleBlock("线框标签") {
            Space {
                Tag("Primary", tone = TagTone.Primary, fill = TagFill.Outline)
                Tag("#87d068", color = Color(0xFF87D068), fill = TagFill.Outline)
                Tag("#ff6430", color = Color(0xFFFF6430), fill = TagFill.Outline)
            }
        }
        WebExampleBlock("语义标签") {
            Space {
                Tag("Default")
                Tag("测试", tone = TagTone.Primary)
                Tag("Success", tone = TagTone.Success)
                Tag("Warning", tone = TagTone.Warning)
                Tag("Danger", tone = TagTone.Danger)
            }
        }
        WebExampleBlock("圆角标签") { Tag("kongxin", color = Color(0xFF2DB7F5), round = true) }
        WebExampleBlock("自定义颜色") {
            Space {
                Tag("#2db7f5", color = Color(0xFF2DB7F5))
                Tag("#87d068", color = Color(0xFF87D068))
                Tag("#108ee9", color = Color(0xFF108EE9))
            }
        }
        WebExampleBlock("通过 CSS 变量个性化") {
            Space {
                Tag("Primary", tone = TagTone.Primary, fill = TagFill.Outline, radius = 6.dp)
                Tag("Success", tone = TagTone.Success, fill = TagFill.Outline, backgroundColor = Color(0xFFC8F7C5))
                Tag("Warning", tone = TagTone.Warning, textColor = theme.colorTextBase)
                Tag("Danger", tone = TagTone.Danger, fill = TagFill.Outline, borderColor = theme.colorTextCaption)
            }
        }
    }
}


@Composable
internal fun WebTreeSelectDemo() {
    val threeLevels = remember {
        ('A'..'D').map { branch ->
            PickerOption("分类$branch", branch.toString(), (1..2).map { child ->
                PickerOption("分类$branch-$child", "$branch$child", (1..2).map { leaf ->
                    PickerOption("分类$branch-$child-$leaf", "$branch$child$leaf")
                })
            })
        }
    }
    val twoLevels = remember {
        ('A'..'B').map { branch ->
            val title = if (branch == 'A') "分类A很长很长很长很长的标题" else "分类B"
            PickerOption(title, branch.toString(), (1..2).map { PickerOption("分类$branch-$it", "$branch$it") })
        }
    }
    val report: (kotlin.collections.List<String>, kotlin.collections.List<PickerOption<String>>) -> Unit =
        { values, options -> println("TreeSelect values=$values options=${options.map { it.label }}") }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("单选", contentPadding = 0.dp) {
            TreeSelect(
                threeLevels, Modifier.height(180.dp), defaultValue = listOf("A", "A1", "A12"),
                onChangeWithOptions = report,
            )
        }
        WebExampleBlock("两列单选", contentPadding = 0.dp) {
            TreeSelect(
                twoLevels, Modifier.height(180.dp), defaultValue = listOf("A", "A1"),
                onChangeWithOptions = report,
            )
        }
    }
}


@Composable
internal fun StepsDemo() {
    val organization = listOf("填写机构信息", "签约机构", "关联服务区")
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("横向步骤条") {
            Steps((1..3).map { Step("标题$it", "描述") }, current = 1)
        }
        WebExampleBlock("横向步骤条失败") {
            Steps(listOf(Step("第一步"), Step("第二步"), Step("第三步", status = StepStatus.Error), Step("第四步")), current = 2)
        }
        WebExampleBlock("纵向步骤条") {
            Steps(organization.map { Step(it) }, direction = StepsDirection.Vertical)
        }
        WebExampleBlock("纵向步骤条失败") {
            Steps(
                organization.map { Step(it, "完成时间：2020-12-01 12:30", status = StepStatus.Finish) } +
                    Step("审批失败", status = StepStatus.Error),
                direction = StepsDirection.Vertical,
            )
        }
        WebExampleBlock("自定义图标及大小") {
            val icons = listOf(MobileIcon.CheckCircleFill, MobileIcon.ClockCircleFill, MobileIcon.HandPayCircleOutline)
            Steps(
                organization.mapIndexed { index, title ->
                    Step(
                        title = title,
                        description = if (index != 1) "这里是一些描述" else null,
                        descriptionSlot = if (index == 1) ({
                            Space(block = true, vertical = true) {
                                Text("这里是一些描述")
                                Button("去查看", type = ButtonType.Primary)
                            }
                        }) else null,
                        icon = {
                            val style = currentTextStyle()
                            Icon(icons[index], size = style.fontSize, color = style.color)
                        },
                    )
                },
                current = 1,
                direction = StepsDirection.Vertical,
                titleFontSize = 17.sp,
                descriptionFontSize = 15.sp,
                indicatorMargin = 12.dp,
                iconSize = 22.sp,
            )
        }
    }
}


@Composable
internal fun WebSpaceDemo() {
    val numbered: @Composable (Int) -> Unit = { count ->
        repeat(count) { Button("按钮${it + 1}") }
    }
    val multiline: @Composable () -> Unit = {
        Button("1")
        Button("2\n2")
        Button("3\n3\n3")
    }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("水平方向的间距") { Space { numbered(3) } }
        WebExampleBlock("换行") { Space(wrap = true) { numbered(11) } }
        WebExampleBlock("垂直方向的间距") { Space(vertical = true) { numbered(3) } }
        WebExampleBlock("自定义间距大小") { Space(horizontalGap = 24.dp) { numbered(3) } }
        WebExampleBlock("渲染为块级元素") { Space(vertical = true, block = true) { numbered(3) } }
        WebExampleBlock("主轴对齐方式") { Space(block = true, justify = SpaceJustify.Center, content = multiline) }
        WebExampleBlock("交叉轴对齐方式") { Space(align = SpaceAlign.End, content = multiline) }
    }
}


@Composable
internal fun StepperDemo() {
    val theme = AntTheme.current
    var precise by remember { mutableStateOf("9999999999999999") }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { Stepper(defaultValue = 1.0, onChange = { println(it) }) }
        WebExampleBlock("步长设置") { Stepper(defaultValue = 10.0, step = 10.0) }
        WebExampleBlock("限制输入范围") { Stepper(min = -5.0, max = 5.0) }
        WebExampleBlock("格式化到整数") { Stepper(digits = 0) }
        WebExampleBlock("格式化到一位小数") { Stepper(digits = 1) }
        WebExampleBlock("自定义格式") {
            Stepper(
                defaultValue = 93.0,
                formatter = { "$ ${fmtNum(it)}" },
                parser = { it.replace("$", "").trim().toDoubleOrNull() ?: Double.NaN },
            )
        }
        WebExampleBlock("禁用状态") { Stepper(disabled = true) }
        WebExampleBlock("输入框只读状态") { Stepper(readOnly = true) }
        WebExampleBlock("自定义宽度") { Stepper(defaultValue = 10_000.0, step = 10_000.0, width = 120.dp) }
        WebExampleBlock("获得/失去焦点") {
            Stepper(onFocus = { Toast.show("获得焦点") }, onBlur = { Toast.show("失去焦点") })
        }
        WebExampleBlock("允许清空") { Stepper(allowEmpty = true, min = 10.0, max = 20.0, onChange = { println(it) }) }
        WebExampleBlock("自定义 CSS 变量") {
            Stepper(
                defaultValue = 10_000.0, step = 10_000.0, width = 142.dp,
                styles = StepperStyles(
                    height = 36.dp, innerGap = 0.dp, borderColor = theme.fillGrey,
                    activeBorderColor = theme.brandPrimary, inputBackground = theme.fillBase,
                ),
            )
        }
        WebExampleBlock("stringMode") {
            StringStepper(defaultValue = "0.000000000000002", step = "0.000000000000001", width = null)
        }
        WebExampleBlock("stringMode control") {
            StringStepper(value = precise, step = "13579", onChange = { precise = it.orEmpty() }, width = null)
        }
    }
}

@Composable
internal fun SwipeActionDemo() {
    val theme = AntTheme.current
    val manual = rememberSwipeActionState()
    val scope = rememberCoroutineScope()
    val delete = SwipeActionButton("删除", theme.brandError)
    val left = listOf(SwipeActionButton("置顶", theme.brandPrimary))
    val right = listOf(
        SwipeActionButton("取消关注", theme.colorIconBase),
        SwipeActionButton("免打扰", theme.brandWarning),
        delete,
    )
    SwipeActionGroup(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            WebExampleBlock("搭配列表使用", contentPadding = 0.dp) {
                List {
                    for (label in listOf("A", "B", "C")) {
                        SwipeAction(left = left, right = right) { ListItem(label) }
                    }
                }
            }
            WebExampleBlock("搭配图片使用", contentPadding = 0.dp) {
                SwipeAction(right = listOf(delete)) {
                    Image(
                        "https://images.unsplash.com/photo-1567945716310-4745a6b7844b?ixid=MnwxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8&ixlib=rb-1.2.1&auto=format&fit=crop&w=300&q=60",
                        Modifier.fillMaxWidth().aspectRatio(300f / 211f),
                    )
                }
            }
            WebExampleBlock("手动控制归位逻辑", contentPadding = 0.dp) {
                List {
                    SwipeAction(
                        state = manual,
                        closeOnAction = false,
                        closeOnTouchOutside = false,
                        right = listOf(delete.copy(onPress = {
                            showConfirmDialog(
                                confirmText = "确定",
                                cancelText = "取消",
                                onResult = { scope.launch { manual.close() } },
                            ) { Text("确定要删除吗？") }
                        })),
                    ) {
                        ListItem("A", onPress = { Toast.show("你点击了列表项") })
                    }
                }
            }
        }
    }
}

private val SwiperColors = listOf(Color(0xFFACE0FF), Color(0xFFBCFFBD), Color(0xFFE4FABD), Color(0xFFFFCFAC))

@Composable
private fun SwiperSlide(index: Int) {
    Box(Modifier.fillMaxSize().background(SwiperColors[index]), contentAlignment = Alignment.Center) {
        Text("${index + 1}", style = TextStyle(fontSize = 48.sp, color = Color.White))
    }
}

@Composable
internal fun WebSwiperDemo() {
    val track = Modifier.fillMaxWidth().height(120.dp)
    val tall = Modifier.fillMaxWidth().height(200.dp)
    val rounded = track.clip(RoundedCornerShape(8.dp))
    val manual = rememberCarouselState()
    val theme = AntTheme.current
    var onboarding by remember { mutableStateOf(false) }
    var slideCount by remember { mutableIntStateOf(4) }
    @Composable fun description(label: String) = Text(label, style = TextStyle(color = theme.colorTextCaption))

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { Swiper(4, track, content = { SwiperSlide(it) }) }
        WebExampleBlock("自动播放") { Swiper(4, track, autoplay = true, content = { SwiperSlide(it) }) }
        WebExampleBlock("循环") { Swiper(4, track, loop = true, autoplay = true, content = { SwiperSlide(it) }) }
        WebExampleBlock("手动控制") {
            Space(block = true, vertical = true) {
                Swiper(4, track, state = manual, loop = true, allowTouchMove = false, content = { SwiperSlide(it) })
                Space {
                    Button("上一张", onPress = { manual.goTo((manual.selectedIndex + 3) % 4) })
                    Button("下一张", onPress = { manual.goTo((manual.selectedIndex + 1) % 4) })
                }
                description("在禁用手势拖拽后，可以通过 Ref 进行手动翻页")
            }
        }
        WebExampleBlock("自定义样式") {
            Space(block = true, vertical = true) {
                Swiper(4, rounded, state = rememberCarouselState(3), content = { SwiperSlide(it) })
                description("通过 CSS 变量可以控制整体的圆角等样式")
            }
        }
        WebExampleBlock("指示器颜色") {
            Space(block = true, vertical = true) {
                Swiper(4, track, state = rememberCarouselState(1), whiteIndicator = true, content = { SwiperSlide(it) })
                description("通过 indicatorProps 可以控制指示器的外观")
            }
        }
        WebExampleBlock("指示器在滑块外面") {
            Space(block = true, vertical = true) {
                Swiper(4, Modifier.fillMaxWidth().height(136.dp), trackBottomPadding = 16.dp, content = { SwiperSlide(it) })
                description("通过 --track-padding 可以控制滑动轨道区域的 padding，从而实现指示器和滑块分离的效果")
            }
        }
        WebExampleBlock("自定义指示器") {
            Space(block = true, vertical = true) {
                Swiper(4, track, indicator = { total, current ->
                    Text(
                        "${current + 1} / $total",
                        Modifier.align(Alignment.TopEnd).padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        style = TextStyle(color = Color.White),
                    )
                }, content = { SwiperSlide(it) })
                description("你可以完全自定义指示器的渲染，甚至改变指示器的位置")
            }
        }
        WebExampleBlock("无指示器") { Swiper(4, track, showIndicator = false, content = { SwiperSlide(it) }) }

        WebExampleBlock("全屏引导") {
            Space(block = true, vertical = true) {
                Button("显示弹出层", onPress = { onboarding = true })
                description("配合 Popup 组件可以实现全屏引导")
            }
        }

        WebExampleBlock("卡在边界") {
            Swiper(4, rounded, slideSize = 80f, trackOffset = 10f, content = { SwiperSlide(it) })
        }
        WebExampleBlock("允许越过边界") {
            Space(block = true, vertical = true) {
                Swiper(4, track, state = rememberCarouselState(3), slideSize = 80f, stuckAtBoundary = false, content = { SwiperSlide(it) })
                description("允许最后一项越过边界")
            }
        }
        WebExampleBlock("居中展示") {
            Swiper(4, track, slideSize = 80f, trackOffset = 10f, stuckAtBoundary = false, content = { SwiperSlide(it) })
        }
        WebExampleBlock("循环居中展示") {
            Swiper(4, track, loop = true, slideSize = 70f, trackOffset = 15f, stuckAtBoundary = false, content = { SwiperSlide(it) })
        }

        WebExampleBlock("竖向") { Swiper(4, tall, vertical = true, content = { SwiperSlide(it) }) }
        WebExampleBlock("竖向居中展示") {
            Swiper(4, tall, vertical = true, slideSize = 80f, trackOffset = 10f, stuckAtBoundary = false, content = { SwiperSlide(it) })
        }

        WebExampleBlock("高度自动撑起") {
            Swiper(4, Modifier.fillMaxWidth(), matchContentHeight = true) { index ->
                val sentences = AutoCenterLongText.split(". ")
                val paragraphs = sentences.take(4 + index).joinToString(". ")
                Text(paragraphs, Modifier.fillMaxWidth().background(SwiperColors[index]))
            }
        }
        WebExampleBlock("items 动态变化") {
            Space(block = true, vertical = true) {
                Swiper(slideCount, track, loop = true) { SwiperSlide(it) }
                Button("Change", onPress = { slideCount = ((slideCount + 2) % 4) + 1 })
            }
        }
        WebExampleBlock("无限滚动") {
            val colors = SwiperColors + Color(0xFFFFD6E7)
            Swiper(
                20, track, state = rememberCarouselState(2), slideSize = 60f, trackOffset = 20f,
                stuckAtBoundary = false, showIndicator = false, inactiveSlideScale = 0.6f,
            ) { index ->
                Box(Modifier.fillMaxSize().background(colors[index % colors.size]), contentAlignment = Alignment.Center) {
                    Text("${index + 1}", style = TextStyle(fontSize = 48.sp, color = Color.White))
                }
            }
        }
    }
    Popup(onboarding, onClose = { onboarding = false }, modifier = Modifier.fillMaxSize()) {
        Swiper(3, Modifier.fillMaxSize()) { index ->
            if (index < 2) {
                Box(Modifier.fillMaxSize().background(SwiperColors[index]), contentAlignment = Alignment.Center) {
                    Text("1", style = TextStyle(fontSize = 48.sp, color = Color.White))
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Button("开始使用", onPress = { onboarding = false })
                }
            }
        }
    }
}

private val TabBarTitles = listOf("首页", "待办", "消息", "我的")
private val TabBarIcons = listOf(MobileIcon.AppOutline, MobileIcon.UnorderedListOutline, MobileIcon.MessageOutline, MobileIcon.UserOutline)
private val TabBarRoutes = listOf("/home", "/todo", "/message", "/me")

private fun showcaseTabItems(
    selected: Int,
    onSelect: (Int) -> Unit,
    icons: Boolean = true,
    titles: Boolean = true,
    badges: Boolean = false,
    activeMessageIcon: Boolean = true,
): kotlin.collections.List<TabBarItem> = TabBarTitles.mapIndexed { index, title ->
    TabBarItem(
        title = if (titles) title else "",
        selected = index == selected,
        icon = if (icons) ({ tint -> Icon(TabBarIcons[index], size = 24.sp, color = tint) }) else null,
        selectedIcon = if (icons && activeMessageIcon && index == 2) ({
            tint -> Icon(MobileIcon.MessageFill, size = 24.sp, color = tint)
        }) else null,
        accessibilityLabel = if (!titles) title else null,
        badge = if (badges) when (index) {
            0 -> TabBarBadgeDot
            1 -> "5"
            2 -> "99+"
            else -> null
        } else null,
        onPress = { onSelect(index) },
    )
}

@Composable
internal fun TabBarDemo() {
    var routeVisible by remember { mutableStateOf(false) }
    var controlled by remember { mutableIntStateOf(1) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) {
            var selected by remember { mutableIntStateOf(0) }
            TabBarStrip(showcaseTabItems(selected, { selected = it }))
        }
        WebExampleBlock("徽标", contentPadding = 0.dp) {
            var selected by remember { mutableIntStateOf(0) }
            TabBarStrip(showcaseTabItems(selected, { selected = it }, badges = true))
        }
        WebExampleBlock("仅图标", contentPadding = 0.dp) {
            var selected by remember { mutableIntStateOf(0) }
            TabBarStrip(showcaseTabItems(selected, { selected = it }, titles = false))
        }
        WebExampleBlock("仅标题", contentPadding = 0.dp) {
            var selected by remember { mutableIntStateOf(0) }
            TabBarStrip(showcaseTabItems(selected, { selected = it }, icons = false))
        }
        WebExampleBlock("受控组件", contentPadding = 0.dp) {
            TabBarStrip(showcaseTabItems(controlled, { controlled = it }))
        }
        WebExampleBlock("开启安全区", contentPadding = 0.dp) {
            var selected by remember { mutableIntStateOf(0) }
            TabBarStrip(showcaseTabItems(selected, { selected = it }), safeArea = true)
        }
        WebExampleBlock("配合路由使用") {
            Button("打开路由示例", onPress = { routeVisible = true })
        }
    }
    Popup(routeVisible, onClose = { routeVisible = false }, modifier = Modifier.fillMaxSize()) {
        val history = remember { mutableStateListOf(TabBarRoutes.first()) }
        val destination = TabBarRoutes.indexOf(history.last())
        val back = {
            if (history.size > 1) history.removeAt(history.lastIndex) else routeVisible = false
            Unit
        }
        PlatformBack(enabled = routeVisible, onBack = back)
        Column(Modifier.fillMaxSize()) {
            NavBar("配合路由使用", safeArea = true, onBack = back)
            Divider(outerMargin = 0.dp)
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(TabBarTitles[destination])
            }
            Divider(outerMargin = 0.dp)
            TabBarStrip(showcaseTabItems(destination, { index ->
                val route = TabBarRoutes[index]
                if (history.last() != route) history.add(route)
            }, activeMessageIcon = false), safeArea = true)
        }
    }
}
