package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import kotlinx.coroutines.delay

private val DarkGray = Color(0xFFA9A9A9)

/** components/button/demo/basic.tsx */
@Composable
fun ButtonDemo() {
    val fill = Modifier.fillMaxWidth()
    WingBlank(Modifier.verticalScroll(rememberScrollState())) {
        WhiteSpace()
        Button("default", modifier = fill)
        WhiteSpace()
        Button("default disabled", modifier = fill, disabled = true)
        WhiteSpace()
        Button("primary", modifier = fill, type = ButtonType.Primary)
        WhiteSpace()
        Button("primary disabled", modifier = fill, type = ButtonType.Primary, disabled = true)
        WhiteSpace()
        Button("warning", modifier = fill, type = ButtonType.Warning)
        WhiteSpace()
        Button("warning disabled", modifier = fill, type = ButtonType.Warning, disabled = true)
        WhiteSpace()
        Button("loading button", modifier = fill, loading = true)
        Button("No click feedback", modifier = fill, activeStyle = null)
        WhiteSpace()
        Button("Custom Underlay", modifier = fill, underlayColor = Color.Blue)
        Button("custom feedback style", modifier = fill, activeStyle = ButtonActiveStyle(backgroundColor = Color.Red))
        WhiteSpace()
        Button(
            "custon background and text color",
            modifier = fill,
            backgroundColor = Color.Red,
            textStyle = TextStyle(color = DarkGray),
        )
        WingBlankRow(
            Modifier.padding(top = 20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button("ghost", type = ButtonType.Ghost)
            Button("ghost disabled", type = ButtonType.Ghost, disabled = true)
            Button("ghost", type = ButtonType.Ghost, size = ButtonSize.Small)
        }
        WhiteSpace()
        Button(modifier = fill, type = ButtonType.Primary) { Icon("login") }
    }
}

/** components/list/demo/basic.tsx */
@Composable
fun ListDemo() {
    Column(Modifier.fillMaxSize().background(Color(0xFFF5F5F9)).verticalScroll(rememberScrollState())) {
        List(renderHeader = "basic") {
            ListItem("标题文字点击无反馈，文字超长则隐藏，文字超长则隐藏")
            ListItem("文字超长折行文字超长折行文字超长折行文字超长折行文字超长折行", wrap = true)
            ListItem("标题文字", disabled = true, extra = "箭头向右", arrow = ListArrow.Horizontal, onPress = {})
            ListItem("标题文字", extra = "箭头向下", arrow = ListArrow.Down, onPress = {})
            ListItem("标题文字", extra = "箭头向上", arrow = ListArrow.Up, onPress = {})
            ListItem("标题文字", extra = "没有箭头", arrow = ListArrow.Empty)
            ListItem(
                extra = {
                    Column {
                        PlainText("内容内容")
                        Brief("辅助文字内容", style = TextStyle(textAlign = TextAlign.End))
                    }
                },
                multipleLine = true,
            ) { Text("垂直居中对齐") }
            ListItem(extra = { Text("内容内容") }, multipleLine = true) {
                Column {
                    Text("垂直居中对齐")
                    Brief("辅助文字内容")
                }
            }
            ListItem(
                wrap = true,
                extra = { Text("文字超长折行文字超长折行文字超长折行文字超长折行文字超长折行文字超长折行文字超长折行") },
                multipleLine = true,
                align = ListAlign.Top,
                arrow = ListArrow.Horizontal,
            ) {
                Column {
                    Text("顶部对齐")
                    Brief("辅助文字内容辅助文字内容辅助文字内容辅助文字内容")
                    Brief("辅助文字内容")
                }
            }
            ListItem(
                extra = {
                    Column {
                        PlainText("内容内容")
                        Brief("辅助文字内容", style = TextStyle(textAlign = TextAlign.End))
                    }
                },
                multipleLine = true,
                align = ListAlign.Bottom,
            ) { Text("底部对齐") }
        }
        List(renderHeader = "带缩略图") {
            ListItem("thumb", thumbUrl = "https://os.alipayobjects.com/rmsportal/mOoPurdIfmcuqtr.png")
            ListItem("thumb", thumbUrl = "https://os.alipayobjects.com/rmsportal/mOoPurdIfmcuqtr.png", arrow = ListArrow.Horizontal)
            ListItem(
                extra = { NetworkImage("https://os.alipayobjects.com/rmsportal/mOoPurdIfmcuqtr.png", Modifier.size(29.dp)) },
                arrow = ListArrow.Horizontal,
            ) { Text("extra为Image") }
        }
    }
}

@Composable
private fun PlaceHolder(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().background(Color.White).height(30.dp), contentAlignment = Alignment.Center) {
        Text("Block", style = TextStyle(color = Color(0xFFBBBBBB)))
    }
}

/** components/white-space/demo/basic.tsx */
@Composable
fun WhiteSpaceDemo() {
    Column {
        WhiteSpace(WhiteSpaceSize.Xs); PlaceHolder()
        WhiteSpace(WhiteSpaceSize.Sm); PlaceHolder()
        WhiteSpace(); PlaceHolder()
        WhiteSpace(WhiteSpaceSize.Lg); PlaceHolder()
        WhiteSpace(WhiteSpaceSize.Xl); PlaceHolder()
    }
}

/** components/wing-blank/demo/basic.tsx */
@Composable
fun WingBlankDemo() {
    Column {
        WhiteSpace()
        WingBlank { PlaceHolder() }
        WhiteSpace(WhiteSpaceSize.Lg)
        WingBlank(size = WingBlankSize.Md) { PlaceHolder() }
        WhiteSpace(WhiteSpaceSize.Lg)
        WingBlank(size = WingBlankSize.Sm) { PlaceHolder() }
    }
}

/** components/activity-indicator/demo/basic.tsx */
@Composable
fun ActivityIndicatorDemo() {
    var animating by remember { mutableStateOf(false) }
    LaunchedEffect(animating) {
        if (animating) { delay(2000); animating = false }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(top = 20.dp)) {
            @Composable
            fun row(label: String, content: @Composable () -> Unit) {
                WingBlank {
                    Flex {
                        Box(Modifier.flexItem()) { Text(label) }
                        Box(Modifier.flexItem()) { content() }
                    }
                }
            }
            row("Icon without text") { ActivityIndicator() }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            row("Icon with text") { ActivityIndicator(text = "Loading...") }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            row("Dark Background") {
                Box(Modifier.size(89.dp).background(Color(0xFF2B2F42)), contentAlignment = Alignment.Center) {
                    ActivityIndicator(color = Color.White)
                }
            }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            row("Large Size") { ActivityIndicator(size = IndicatorSize.Large) }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            WingBlank { Button("Click to show Toast", onPress = { animating = !animating }, modifier = Modifier.fillMaxWidth()) }
        }
        ActivityIndicator(animating = animating, toast = true, size = IndicatorSize.Large, text = "Loading...")
    }
}
