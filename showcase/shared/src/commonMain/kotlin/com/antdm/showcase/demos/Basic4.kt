package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ToastDemo() {
    var handler by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Button("轻提示", onPress = {
                Toast.show(ToastOptions(content = "Hello World, This is a long text", afterClose = { println("after") }))
            })
        }
        WebExampleBlock("图标") {
            Space(wrap = true) {
                Button("成功", onPress = { Toast.show(ToastOptions(content = "保存成功", iconType = ToastType.Success)) })
                Button("失败", onPress = { Toast.show(ToastOptions(content = "名称已存在", iconType = ToastType.Fail)) })
                Button("加载中", onPress = { Toast.show(ToastOptions(content = "加载中…", iconType = ToastType.Loading)) })
                Button("自定义图标", onPress = {
                    Toast.show(ToastOptions(content = "上传中", icon = {
                        Icon(MobileIcon.UploadOutline, size = 36.sp, color = Color.White)
                    }))
                })
            }
        }
        WebExampleBlock("更多功能") {
            Space(wrap = true) {
                Button("顶部提示", onPress = {
                    Toast.show(ToastOptions(content = "Hello World", position = ToastPosition.Top))
                })
                Button("底部提示", onPress = {
                    Toast.show(ToastOptions(content = "Hello World", position = ToastPosition.Bottom))
                })
                Button("阻止背景点击", onPress = {
                    Toast.show(ToastOptions(content = "请耐心等待, 不要退出", maskClickable = false))
                })
                Button("动态内容", onPress = {
                    Toast.show(ToastOptions(iconType = ToastType.Loading, contentSlot = { CountDownText() }, duration = 5.0))
                })
            }
        }
        WebExampleBlock("手动清除") {
            Space(wrap = true) {
                Button("显示", onPress = {
                    handler = Toast.show(ToastOptions(content = "这条提示不会自动消失", duration = 0.0, position = ToastPosition.Top))
                })
                Button("清除", onPress = Toast::clear)
                Button("关闭", onPress = { handler?.let(Toast::remove) })
            }
        }
    }
}

@Composable
private fun CountDownText() {
    var count by remember { mutableStateOf(5) }
    LaunchedEffect(Unit) { repeat(4) { delay(1000); count-- } }
    Text("还剩 $count 秒", style = TextStyle(color = Color.White))
}

@Composable
fun DividerDemo() {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(scroll)) {
        WebExampleBlock("基础分割线") { Divider() }
        WebExampleBlock("带内容的分割线") {
            Column(
                Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Divider(content = "默认内容在中间", outerMargin = 0.dp)
                Divider(content = "左侧内容", position = DividerPosition.Left, outerMargin = 0.dp)
                Divider(content = "右侧内容", position = DividerPosition.Right, outerMargin = 0.dp)
            }
        }
        WebExampleBlock("自定义样式") {
            Divider(
                content = "自定义样式",
                variant = DividerVariant.Dashed,
                color = theme.brandPrimary,
                contentStyle = TextStyle(color = theme.brandPrimary),
            )
        }
        WebExampleBlock("竖向分割线") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Text")
                repeat(2) {
                    Divider(orientation = DividerOrientation.Vertical)
                    Text(
                        "Link",
                        Modifier.clickable { scope.launch { scroll.scrollTo(0) } },
                        style = TextStyle(color = theme.brandPrimary),
                    )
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

private enum class IconStyle { Outlined, Filled }
private enum class IconCopy { Name, Compose }

@Suppress("DEPRECATION")
@Composable
fun IconDemo() {
    val clipboard = LocalClipboardManager.current
    val theme = AntTheme.current
    var styles by remember { mutableStateOf(IconStyle.entries.toList()) }
    var copy by remember { mutableStateOf(IconCopy.Compose) }
    var query by remember { mutableStateOf("") }
    val matching = remember(query) {
        MobileIcon.entries.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }

    BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
        val columns = (maxWidth / 80.dp).toInt().coerceIn(4, 7)
        LazyVerticalGrid(columns = GridCells.Fixed(columns)) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(8.dp)) {
                    ListHeader("Basic")
                    Space(wrap = true) {
                        Icon(MobileIcon.AntOutline, size = 36.sp)
                        Icon(MobileIcon.ArrowDownCircleOutline, size = 36.sp)
                    }
                    ListHeader("Size")
                    Space(wrap = true, align = SpaceAlign.Center) {
                        for (size in listOf(12, 24, 36, 48)) Icon(MobileIcon.AntOutline, size = size.sp)
                    }
                    ListHeader("Color")
                    Space(wrap = true) {
                        for (color in listOf(Color(0xFF76C6B8), theme.brandPrimary, theme.colorTextCaption, theme.brandError)) {
                            Icon(MobileIcon.AntOutline, size = 36.sp, color = color)
                        }
                    }
                    ListHeader("Icon gallery")
                    Space(vertical = true, block = true) {
                        Selector(
                            IconStyle.entries.map { SelectorOption(it, it.name) },
                            value = styles,
                            multiple = true,
                            onChange = { styles = it },
                        )
                        Selector(
                            listOf(SelectorOption(IconCopy.Name, "Copy Name"), SelectorOption(IconCopy.Compose, "Copy Compose")),
                            value = listOf(copy),
                            onChange = { copy = it.firstOrNull() ?: copy },
                        )
                        SearchBar(value = query, placeholder = "Search Icon", radius = 100.dp, onChange = { query = it })
                    }
                }
            }
            for (style in styles.sorted()) {
                val icons = matching.filter { it.name.endsWith("Outline") == (style == IconStyle.Outlined) }
                if (icons.isEmpty()) continue
                item(span = { GridItemSpan(maxLineSpan) }) { ListHeader(style.name) }
                items(icons, key = { it.name }) { icon ->
                    Column(
                        Modifier.clickable {
                            val code = if (copy == IconCopy.Name) icon.name else "Icon(MobileIcon.${icon.name})"
                            clipboard.setText(AnnotatedString(code))
                            Toast.show("Copied successfully", duration = 1.0)
                        }.padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(icon, size = 32.sp)
                        Text(icon.name, Modifier.padding(top = 6.dp), style = TextStyle(fontSize = 12.sp))
                    }
                }
            }
        }
    }
}
