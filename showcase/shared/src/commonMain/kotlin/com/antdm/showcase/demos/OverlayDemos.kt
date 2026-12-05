package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import com.antdm.showcase.resources.Res
import com.antdm.showcase.resources.popover_reference
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.delay

@Composable
fun ActionSheetDemo() {
    var example by remember { mutableStateOf<Int?>(null) }
    var confirm by remember { mutableStateOf(false) }
    var imperative by remember { mutableStateOf<ActionSheetHandle?>(null) }
    val actions = remember {
        listOf(ActionSheetAction("copy", "复制"), ActionSheetAction("edit", "修改"), ActionSheetAction("save", "保存"))
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(wrap = true) {
                Button("最简单的用法", onPress = { example = 0 })
                Button("取消按钮和额外描述", onPress = { example = 1 })
            }
        }
        WebExampleBlock("选项状态") { Button("禁用和危险的选项", onPress = { example = 2 }) }
        WebExampleBlock("事件处理") { Button("事件处理", onPress = { example = 3 }) }
        WebExampleBlock("指令式") {
            Button("显示", onPress = {
                imperative = ActionSheet.show(
                    actions = actions.take(2).map { action ->
                        if (action.key == "edit") action.copy(onClick = { imperative?.close() }) else action
                    },
                    onClose = {
                        imperative = null
                        Toast.show("动作面板关闭")
                    },
                )
            })
        }
    }

    for (index in 0..3) {
        ActionSheet(
            visible = example == index,
            actions = when (index) {
                2 -> listOf(
                    actions[0],
                    actions[1].copy(disabled = true),
                    ActionSheetAction("delete", "删除", "删除后数据不可恢复", danger = true, bold = true),
                )
                3 -> actions.map { if (it.key == "save") it.copy(onClick = { confirm = true }) else it }
                else -> actions
            },
            onClose = { example = null },
            extra = if (index == 1) "请选择你要进行的操作" else null,
            cancelText = if (index == 1) "取消" else null,
            onAction = { if (index == 3 && it.key != "save") Toast.show("点击了${it.text}") },
            afterClose = { if (index == 3) Toast.show("动作面板已关闭") },
        )
    }
    Dialog(
        confirm,
        onClose = { confirm = false },
        actions = listOf(ModalAction("取消"), ModalAction("确定") {
            Toast.show("执行了保存操作")
            true
        }),
    ) { Text("确定要保存吗？") }
}

@Composable
fun DrawerDemo() {
    val state = rememberDrawerState()
    val thumb = "https://zos.alipayobjects.com/rmsportal/eOZidTabPoEbPeU.png"
    Drawer(
        state = state,
        drawerBackgroundColor = Color(0xFFCCCCCC),
        sidebar = {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                List {
                    ListItem(thumbUrl = thumb, multipleLine = true) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Categories - 0")
                            Button("close drawer", onPress = state::closeDrawer, type = ButtonType.Primary, size = ButtonSize.Small)
                        }
                    }
                    (1 until 20).forEach { ListItem("Categories - $it", thumbUrl = thumb) }
                }
            }
        },
    ) {
        Column(Modifier.padding(top = 114.dp).padding(8.dp)) {
            Button("Open drawer", onPress = state::openDrawer)
            WhiteSpace()
        }
    }
}

@Composable
internal fun WebCenterPopupDemo() {
    var visible by remember { mutableStateOf(true) }
    Column {
        WebExampleBlock("中心弹出的弹层") {
            Button("打开", onPress = { visible = true })
        }
    }
    CenterPopup(visible, onClose = { visible = false }, closeOnMaskClick = true) {
        Box(Modifier.width(280.dp).padding(36.dp), contentAlignment = Alignment.Center) {
            Text("Hello")
        }
    }
}

@Composable
fun PopoverDemo() {
    val examples = listOf("基础", "菜单", "复选框", "关闭按钮")
    var selected by remember { mutableStateOf(examples[0]) }
    Column(Modifier.fillMaxSize()) {
        Segmented(examples.map { SegmentedOption(it) }, Modifier.padding(12.dp), value = selected, block = true,
            onChange = { selected = it })
        androidx.compose.runtime.key(selected) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when (selected) {
                    examples[0] -> WebPopoverBasics()
                    examples[1] -> WebPopoverMenus()
                    examples[2] -> WebExampleBlock("配合 Checkbox") {
                        Popover(defaultVisible = true, placement = BubblePlacement.TopStart, content = { Text("Hello World") }) { toggle ->
                            Checkbox(onChange = { toggle() }) {
                                Row { Text("请确认"); Text("《服务协议》", style = TextStyle(color = AntTheme.current.brandPrimary)) }
                            }
                        }
                    }
                    else -> WebExampleBlock("带关闭按钮") {
                        WebClosablePopover(multiline = false)
                        WebClosablePopover(multiline = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun WebPopoverBasics() {
    val placements = BubblePlacement.entries.filter { it != BubblePlacement.Auto }
    var placement by remember { mutableStateOf(placements.first()) }
    LaunchedEffect(Unit) {
        var index = 0
        while (true) {
            delay(2000)
            index = (index + 1) % placements.size
            placement = placements[index]
        }
    }
    WebExampleBlock("基础用法") {
        Popover(defaultVisible = true, placement = BubblePlacement.Right, content = { Text("Hello World") }) {
            Button("点我", onPress = it)
        }
    }
    WebExampleBlock("深色气泡") {
        Popover(visible = true, placement = BubblePlacement.BottomStart, mode = TooltipMode.Dark, content = { Text("Hello World") }) {
            Button("点我", onPress = it)
        }
        Box(Modifier.height(52.dp))
    }
    WebExampleBlock("气泡位置") {
        Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
            Popover(visible = true, placement = placement, content = { Text("Popover\nContent") }) {
                Box(Modifier.size(100.dp).background(AntTheme.current.colorIconBase, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center) { Text(placement.label) }
            }
        }
    }
}

@Composable
private fun WebPopoverMenus() {
    val labels = listOf("扫一扫", "付钱/收钱", "乘车码", "智能助理")
    val icons = listOf(MobileIcon.ScanningOutline, MobileIcon.HandPayCircleOutline,
        MobileIcon.TransportQRcodeOutline, MobileIcon.AntOutline)
    val groups = listOf("浅色气泡菜单", "深色气泡菜单", "无图标气泡菜单", "超过最大数量，隐藏滚动")
    groups.forEachIndexed { index, title ->
        WebExampleBlock(title) {
            val actions = labels.mapIndexed { item, label ->
                TooltipAction(label, icon = if (index == 2) null else ({
                    Icon(icons[item], size = 20.sp, color = currentTextStyle().color)
                }))
            }
            PopoverMenu(
                actions, placement = if (index == 1) BubblePlacement.RightStart else BubblePlacement.BottomStart,
                mode = if (index == 1) TooltipMode.Dark else TooltipMode.Light,
                maxCount = if (index == 3) 2 else Int.MAX_VALUE,
                onAction = { Toast.show("选择了 ${it.text}") },
            ) { Button("点我", onPress = it) }
        }
    }
}

@Composable
private fun WebClosablePopover(multiline: Boolean) {
    var visible by remember { mutableStateOf(true) }
    val text = if (multiline) "多行文字推荐关闭按钮\n竖直方向上居中" else "单行文字推荐关闭按钮居中"
    Text(text.replace("\n", ""), style = TextStyle(color = AntTheme.current.colorTextCaption))
    Box(Modifier.padding(top = 10.dp, bottom = 80.dp)) {
        Popover(
            visible = visible, placement = BubblePlacement.BottomStart, mode = TooltipMode.Dark,
            content = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.Image(painterResource(Res.drawable.popover_reference), null,
                        Modifier.padding(end = 12.dp).size(36.dp))
                    Text(text)
                    Icon(
                        MobileIcon.CloseOutline,
                        Modifier.padding(start = 8.dp)
                            .then(if (multiline) Modifier.align(Alignment.Top) else Modifier)
                            .semantics { contentDescription = "关闭气泡" }.clickable { visible = false },
                        size = 18.sp, color = Color.White.copy(alpha = 0.6f),
                    )
                }
            },
        ) { Button("点我", onPress = { visible = !visible }) }
    }
}

@Composable
fun TooltipDemo() {
    val placements = BubblePlacement.entries.filter { it != BubblePlacement.Auto }
    var placement by remember { mutableStateOf(placements.first()) }
    LaunchedEffect(Unit) {
        var index = 0
        while (true) {
            delay(2_000)
            index = (index + 1) % placements.size
            placement = placements[index]
        }
    }
    val actions = listOf(
        TooltipAction("扫一扫", icon = { Icon("scan") }, disabled = true),
        TooltipAction("付钱/收钱", icon = { Icon("pay-circle") }, onPress = { Toast.success("触发了 onPress") }),
        TooltipAction("乘车码", icon = { Icon("qrcode") }),
        TooltipAction("智能助理", icon = { Icon("ant-design") }),
    )
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本用法") {
            Tooltip("Hello World", Modifier.padding(10.dp), placement = BubblePlacement.Right, defaultVisible = true) { toggle ->
                TooltipDemoButton("点我", toggle)
            }
        }
        List(renderHeader = "深色气泡") {
            Tooltip("Hello World", Modifier.padding(start = 10.dp, top = 10.dp, bottom = 30.dp),
                placement = BubblePlacement.Bottom, mode = TooltipMode.Dark, visible = true) { toggle ->
                TooltipDemoButton("点我", toggle)
            }
        }
        List(renderHeader = "气泡位置") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Tooltip(Modifier.padding(10.dp), visible = true, placement = placement, arrowColor = Color.Yellow,
                    content = { Column { Text("Popover"); Text("Content") } },
                    trigger = { toggle -> TooltipDemoButton(placement.label, toggle) })
            }
        }
        listOf(
            "浅色气泡菜单" to TooltipMode.Light,
            "深色气泡菜单" to TooltipMode.Dark,
            "超过最大数量，隐藏滚动" to TooltipMode.Light,
        ).forEachIndexed { index, (title, mode) ->
            List(renderHeader = title) {
                TooltipMenu(
                    actions, Modifier.padding(10.dp), mode = mode, placement = BubblePlacement.BottomStart,
                    maxCount = if (index == 2) 2 else 5, onAction = { Toast.show("选择了 ${it.text}") },
                ) { toggle -> TooltipDemoButton("点我", toggle) }
            }
        }
        Box(Modifier.height(300.dp))
    }
}

@Composable
private fun TooltipDemoButton(text: String, toggle: () -> Unit) {
    Button(text, onPress = toggle, modifier = Modifier.widthIn(max = 110.dp))
}
