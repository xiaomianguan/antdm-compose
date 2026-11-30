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
import androidx.compose.foundation.layout.widthIn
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
import com.antdm.compose.*
import kotlinx.coroutines.delay

@Composable
fun ActionSheetDemo() {
    val alert = LocalNativeAlert.current
    var clicked by remember { mutableStateOf("none") }
    var shared by remember { mutableStateOf("") }
    Column(Modifier.padding(top = 30.dp)) {
        Button("showActionSheet", modifier = Modifier.padding(8.dp), onPress = {
            val choices = listOf("Operation1", "Operation2", "Operation3", "Delete", "Cancel")
            ActionSheet.showActionSheetWithOptions(
                ActionSheetOptions(choices, "Title", "Description", cancelButtonIndex = 4, destructiveButtonIndices = setOf(3)),
            ) { index -> clicked = choices.getOrNull(index).orEmpty() }
        })
        Text("clicked button: $clicked", Modifier.padding(8.dp))
        Button("showShareActionSheet", modifier = Modifier.padding(8.dp), onPress = {
            ActionSheet.showShareActionSheetWithOptions(
                ShareActionSheetOptions("Message to go with the shared url", "Share Actionsheet"),
                onFailure = { alert(it.message.orEmpty()) },
                onResult = { success, method -> shared = if (success) "Shared with ${method ?: "undefined"}" else "Did not share" },
            )
        })
        Text(shared, Modifier.padding(8.dp))
    }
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
fun PopoverDemo() {
    val items = (1..3).map { index ->
        PopoverItem("option $index") { Text("option $index") }
    } + listOf(
        PopoverItem("disabled", disabled = true) { Text("disabled opt", style = TextStyle(color = Color(0xFFDDDDDD))) },
        PopoverItem("button ct", modifier = Modifier.background(Color(0xFFEFEFF4))) { Text("关闭") },
    )
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List {
            repeat(8) {
                var selected by remember { mutableStateOf("") }
                ListItem(extra = {
                    Popover(items, onSelect = { selected = it }) { toggle ->
                        Text("菜单", Modifier.clickable(onClick = toggle).padding(horizontal = 6.dp))
                    }
                }) { Text("选择了：$selected") }
            }
        }
        Popover(
            listOf(PopoverItem("test") { Text("自定义组件 x") }),
            renderOverlay = { options ->
                Column {
                    Text("我是自定义组件title", Modifier.padding(start = 9.dp, end = 9.dp, top = 16.dp),
                        style = TextStyle(color = Color(0xFF2B2B2B), fontWeight = FontWeight.Bold))
                    options()
                }
            },
        ) { toggle -> Text("自定义组件", Modifier.clickable(onClick = toggle).padding(16.dp)) }
        Popover(
            items,
            animationDurationMillis = 200,
            easing = androidx.compose.animation.core.Easing { fraction -> fraction * fraction },
            exitEasing = androidx.compose.animation.core.Easing { fraction -> if (fraction > 0f) 1f else 0f },
        ) { toggle ->
            Text("自定义动画", Modifier.clickable(onClick = toggle).padding(16.dp))
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("如果你设置了 placement 属性请确保你的内容够位置显示，默认是 auto 自动计算位置",
                Modifier.padding(16.dp), style = TextStyle(color = Color.Red))
            listOf(BubblePlacement.Left, BubblePlacement.Right, BubblePlacement.Top, BubblePlacement.Bottom).forEach { placement ->
                Popover(listOf(PopoverItem(placement.label) { Text("自定义组件 ${placement.label}") }), placement = placement) { toggle ->
                    Text(placement.label, Modifier.clickable(onClick = toggle).padding(16.dp))
                }
            }
        }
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
