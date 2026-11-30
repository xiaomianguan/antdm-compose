package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.icon.OutlineGlyphMap
import kotlinx.coroutines.delay

/** components/toast/demo/basic.tsx */
@Composable
fun ToastDemo() {
    var handler by remember { mutableStateOf<Int?>(null) }
    var enableMask by remember { mutableStateOf(Toast.getConfig().mask) }
    var enableStack by remember { mutableStateOf(Toast.getConfig().stackable) }
    val fill = Modifier.fillMaxWidth()
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List {
            ListItem(extra = { Switch(checked = enableMask, onChange = { Toast.config(mask = it); enableMask = Toast.getConfig().mask }) }) {
                Column { Text("Enable mask"); Brief("是否显示透明蒙层，防止触摸穿透") }
            }
            ListItem(extra = { Switch(checked = enableStack, onChange = { Toast.config(stackable = it); enableStack = Toast.getConfig().stackable }) }) {
                Column { Text("Enable stackable"); Brief("是否允许叠加显示") }
            }
        }
        List(renderHeader = "图标") {
            Button("成功", onPress = { Toast.success("Success") }, modifier = fill)
            Button("失败", onPress = { Toast.fail("Fail") }, modifier = fill)
            Button("网络失败", onPress = { Toast.offline("Network connection failed !!!") }, modifier = fill)
            Button("加载中", onPress = { Toast.loading("loading...") }, modifier = fill)
            Button("自定义图标", onPress = {
                Toast.show(ToastOptions(content = "上传中", icon = { Spinner() }))
            }, modifier = fill)
        }
        List(renderHeader = "更多功能") {
            Button("顶部提示", onPress = { Toast.show(ToastOptions(content = "Hello World", position = ToastPosition.Top)) }, modifier = fill)
            Button("底部提示", onPress = { Toast.show(ToastOptions(content = "Hello World", position = ToastPosition.Bottom)) }, modifier = fill)
            Button("动态内容", onPress = {
                Toast.show(ToastOptions(iconType = ToastType.Loading, contentSlot = { CountDownText() }, duration = 5.0))
            }, modifier = fill)
        }
        List(renderHeader = "手动清除") {
            Button("显示", onPress = {
                handler = Toast.show(ToastOptions(content = "这条提示不会自动消失", duration = 0.0, position = ToastPosition.Top, mask = false))
            }, modifier = fill)
            Button("清除", onPress = { handler?.let { Toast.remove(it) } }, modifier = fill)
            Button("关闭所有", onPress = { Toast.removeAll() }, modifier = fill)
        }
    }
}

@Composable
private fun CountDownText() {
    var count by remember { mutableStateOf(5) }
    LaunchedEffect(Unit) { while (true) { delay(1000); if (count > 1) count-- } }
    Text("还剩 $count 秒", style = TextStyle(color = Color.White))
}

/** components/divider/demo/basic.tsx */
@Composable
fun DividerDemo() {
    var thickness by remember { mutableStateOf(1.0) }
    var patternLen by remember { mutableStateOf(4.0) }
    var patternGap by remember { mutableStateOf(2.0) }
    var innerPadding by remember { mutableStateOf(0.0) }
    var orientationMargin by remember { mutableStateOf(0.0) }
    Column(Modifier.background(Color(0xFFF5F5F9)).verticalScroll(rememberScrollState())) {
        List(renderHeader = "基础分割线") { ListItem { Divider() } }
        List(renderHeader = "带内容的分割线") {
            ListItem {
                Column {
                    WhiteSpace(); Divider(content = "默认内容在中间")
                    WhiteSpace(); Divider(content = "左侧内容", position = DividerPosition.Left)
                    WhiteSpace(); Divider(content = "右侧内容", position = DividerPosition.Right)
                }
            }
        }
        List(renderHeader = "竖向分割线") {
            ListItem {
                WingBlankRow {
                    Flex(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
                        PlainText("Home", style = TextStyle(fontSize = 14.sp))
                        Divider(Modifier.padding(horizontal = 10.dp), orientation = DividerOrientation.Vertical)
                        PlainText("Guide", style = TextStyle(fontSize = 14.sp))
                        Divider(Modifier.padding(horizontal = 10.dp), orientation = DividerOrientation.Vertical)
                        PlainText("Contact", style = TextStyle(fontSize = 14.sp))
                    }
                }
            }
        }
        List(renderHeader = "自定义颜色") {
            ListItem {
                Column {
                    Divider(color = Color(0xFF5383EC))
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Divider(variant = DividerVariant.Dashed, color = Color(0xFFD85140))
                }
            }
        }
        List(renderHeader = "自定义厚度") {
            ListItem {
                Column {
                    Flex { PlainText("thickness: "); Stepper(min = 1.0, max = 10.0, step = 1.0, value = thickness, onChange = { thickness = it ?: 1.0 }) }
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Divider(thickness = thickness.dp)
                    WhiteSpace(WhiteSpaceSize.Lg)
                }
            }
        }
        List(renderHeader = "自定义节段") {
            ListItem {
                Column {
                    Flex {
                        PlainText("pattern: ")
                        Stepper(Modifier.padding(end = 20.dp), min = 4.0, max = 30.0, step = 1.0, value = patternLen, onChange = { patternLen = it ?: 4.0 })
                        Stepper(min = 2.0, max = 20.0, step = 1.0, value = patternGap, onChange = { patternGap = it ?: 2.0 })
                    }
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Divider(variant = DividerVariant.Dashed, color = Color(0xFFD85140), pattern = patternLen.toFloat() to patternGap.toFloat(), thickness = 1.dp)
                    WhiteSpace(WhiteSpaceSize.Lg)
                }
            }
        }
        List(renderHeader = "innerPadding") {
            ListItem {
                Column {
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Flex { PlainText("innerPadding: "); Stepper(min = 0.0, max = 30.0, step = 2.0, value = innerPadding, onChange = { innerPadding = it ?: 0.0 }) }
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Divider(content = "中间内容", innerPadding = innerPadding.dp, thickness = 1.dp)
                    WhiteSpace(WhiteSpaceSize.Lg)
                }
            }
        }
        List(renderHeader = "orientationMargin") {
            ListItem {
                Column {
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Flex { PlainText("orientationMargin: "); Stepper(min = 0.0, max = 30.0, step = 2.0, value = orientationMargin, onChange = { orientationMargin = it ?: 0.0 }) }
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Divider(content = "左侧内容", position = DividerPosition.Left, orientationMargin = orientationMargin.dp, thickness = 1.dp)
                    WhiteSpace(WhiteSpaceSize.Lg)
                    Divider(content = "右侧内容", position = DividerPosition.Right, variant = DividerVariant.Dashed, orientationMargin = orientationMargin.dp, thickness = 1.dp)
                    WhiteSpace(WhiteSpaceSize.Lg)
                }
            }
        }
    }
}

@Composable
private fun Circle(size: Int = 20) = Box(Modifier.padding(1.dp).size(size.dp).background(Color(0xFF527FE4), CircleShape))

/** components/flex/demo/basic.tsx */
@Composable
fun FlexDemo() {
    val bordered = Modifier.border(1.dp, Color(0xFF527FE4))
    @Composable
    fun dou(align: FlexAlign, height: Int) = Flex(Modifier.fillMaxWidth().height(height.dp), align = align) {
        listOf(20, 18, 16, 14).forEach { s ->
            Text("兜兜", if (align == FlexAlign.Stretch) bordered.fillMaxHeight() else bordered, style = TextStyle(fontSize = s.sp))
        }
    }
    @Composable
    fun circles(justify: FlexJustify) = Flex(Modifier.fillMaxWidth(), justify = justify) { repeat(5) { Circle() } }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WingBlank(Modifier.padding(top = 20.dp, bottom = 5.dp)) {
            Text("项目的排列方向", Modifier.padding(bottom = 10.dp))
            Text("direction=\"row\":主轴为水平方向，起点在左端")
        }
        WingBlank(Modifier.padding(bottom = 5.dp)) {
            Flex {
                listOf("按钮1", "按钮2", "按钮3").forEach {
                    Box(Modifier.flexItem().padding(horizontal = 4.dp)) { Button(it, size = ButtonSize.Small, modifier = Modifier.fillMaxWidth()) }
                }
            }
        }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("direction=\"column\":主轴为垂直方向，起点在上沿") }
        WingBlank(Modifier.padding(bottom = 5.dp)) {
            Flex(direction = FlexDirection.Column) {
                listOf("按钮1", "按钮2", "按钮3").forEach {
                    Box(Modifier.flexItem().padding(bottom = 4.dp)) { Button(it, size = ButtonSize.Small, modifier = Modifier.fillMaxWidth()) }
                }
            }
        }
        WingBlank(Modifier.padding(vertical = 5.dp)) {
            Text("项目在主轴上的对齐方式", Modifier.padding(vertical = 20.dp))
            Text("justify=\"start\":左对齐")
        }
        WingBlank(Modifier.padding(bottom = 5.dp)) { circles(FlexJustify.Start) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("justify=\"center\":居中") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { circles(FlexJustify.Center) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("justify=\"end\":右对齐") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { circles(FlexJustify.End) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("justify=\"between\":两端对齐，项目之间的间隔都相等") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { circles(FlexJustify.Between) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("justify=\"around\":每个项目两侧的间隔相等") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { circles(FlexJustify.Around) }
        WingBlank(Modifier.padding(vertical = 5.dp)) {
            Text("项目在交叉轴上的对齐方式", Modifier.padding(vertical = 20.dp))
            Text("align=\"start\":交叉轴的起点对齐")
        }
        WingBlank(Modifier.padding(bottom = 5.dp)) { dou(FlexAlign.Start, 30) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("align=\"center\":交叉轴的中点对齐") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { dou(FlexAlign.Center, 30) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("align=\"end\":交叉轴的终点对齐") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { dou(FlexAlign.End, 30) }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("align=\"stretch\":如果项目未设置高度或设为auto，将占满整个容器的高度") }
        WingBlank(Modifier.padding(bottom = 5.dp)) { WingBlank { dou(FlexAlign.Stretch, 70) } }
        WingBlank(Modifier.padding(vertical = 5.dp)) {
            Text("是否折行", Modifier.padding(bottom = 10.dp))
            Text("wrap=\"wrap\":换行")
        }
        WingBlank(Modifier.padding(bottom = 5.dp)) {
            Flex(Modifier.fillMaxWidth(), wrap = FlexWrap.Wrap) { repeat(29) { Circle() } }
        }
        WingBlank(Modifier.padding(vertical = 5.dp)) { Text("wrap=\"nowrap\":不换行") }
        WingBlank(Modifier.padding(bottom = 5.dp)) {
            Flex(Modifier.fillMaxWidth(), wrap = FlexWrap.NoWrap, onPress = {}) { repeat(29) { Circle() } }
        }
        WhiteSpace(); WhiteSpace(); WhiteSpace()
    }
}

/** components/view/demo/basic.tsx */
@Composable
fun ViewDemo() {
    Row(Modifier.fillMaxWidth().height(100.dp).padding(20.dp)) {
        Box(Modifier.weight(0.3f).fillMaxHeight().background(Color.Blue))
        Box(Modifier.weight(0.5f).fillMaxHeight().background(Color.Red))
        Text("Hello World!")
    }
}

/** components/icon/demo/basic.tsx */
@Composable
fun IconDemo() {
    val all = remember { OutlineGlyphMap.keys.toList() }
    var data by remember { mutableStateOf(all) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        SearchBar(
            placeholder = "Search by icon name",
            onChange = { text ->
                val r = runCatching { Regex(text, RegexOption.IGNORE_CASE) }.getOrNull()
                data = all.filter { r?.containsMatchIn(it) ?: true }
            },
        )
        Grid(
            data.map { GridItem(iconContent = { Icon(it) }, text = it) },
            columnNum = 3,
            hasLine = false,
            onPress = { item, _ -> Toast.show("<Icon name=\"${item?.text}\" />") },
        )
    }
}
