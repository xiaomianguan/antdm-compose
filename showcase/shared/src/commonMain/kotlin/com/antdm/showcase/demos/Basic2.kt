package com.antdm.showcase.demos

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import com.antdm.showcase.resources.Res
import com.antdm.showcase.resources.alipay
import org.jetbrains.compose.resources.painterResource

/** components/badge/demo/basic.tsx */
@Composable
fun BadgeDemo() {
    @Composable
    fun box() = Box(Modifier.size(52.dp).background(Color(255, 140, 101).copy(alpha = 0.15f)))
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
        Badge(text = 9) { box() }
        WhiteSpace(WhiteSpaceSize.Lg)
        Badge(text = 109, overflowCount = 100) { box() }
        WhiteSpace(WhiteSpaceSize.Lg)
        Badge(text = 109) { box() }
        WhiteSpace(WhiteSpaceSize.Lg)
        Badge(text = "new") { box() }
        WhiteSpace(WhiteSpaceSize.Lg)
        Badge(text = 109, dot = true) { box() }
        WhiteSpace(WhiteSpaceSize.Lg)
        Badge(text = 33, corner = true) { box() }
    }
}

private const val CardThumb = "https://gw.alipayobjects.com/zos/rmsportal/MRhHctKOineMbKAZslML.jpg"

/** components/card/demo/basic.tsx */
@Composable
fun CardDemo() {
    Column(Modifier.padding(top = 30.dp)) {
        WingBlank(size = WingBlankSize.Lg) {
            Card {
                CardHeader(title = "This is title", thumbSize = 30.dp, thumbUrl = CardThumb, extra = "this is extra")
                CardBody {
                    Box(Modifier.height(42.dp)) { Text("Card Content", Modifier.padding(start = 16.dp)) }
                }
                CardFooter(content = "footer content", extra = "footer extra content")
            }
        }
        WhiteSpace(WhiteSpaceSize.Lg)
        Card(full = true) {
            CardHeader(title = "Full Column", thumbSize = 30.dp, thumbUrl = CardThumb, extra = "this is extra")
            CardBody {
                Box(Modifier.height(42.dp)) { Text("Card Content", Modifier.padding(start = 16.dp)) }
            }
            CardFooter(content = "footer content", extra = "footer extra content")
        }
    }
}

/** components/tag/demo/basic.tsx */
@Composable
fun TagDemo() {
    Column(Modifier.padding(10.dp)) {
        Tag("Basic")
        WhiteSpace()
        Tag("Selected", selected = true)
        WhiteSpace()
        Tag("Disabled", disabled = true)
        WhiteSpace()
        Tag("Callback", onChange = { println("tag selected: $it") })
        WhiteSpace()
        Tag("Closable", closable = true, onClose = { println("onClose") }, afterClose = { println("afterClose") })
        WhiteSpace()
        Tag("Small and Readonly", small = true)
        WhiteSpace()
        Tag("LongPress", onLongPress = { println("onLongPress") })
    }
}

/** components/result/demo/basic.tsx */
@Composable
fun ResultDemo() {
    val alert = LocalNativeAlert.current
    val caption = TextStyle(color = Color(0xFF999999))
    Column(Modifier.fillMaxSize().background(Color(0xFFF5F5F9)).verticalScroll(rememberScrollState())) {
        Text("URI 图片", Modifier.padding(10.dp), style = caption)
        Result(
            imgUrl = "https://zos.alipayobjects.com/rmsportal/GcBguhrOdlYvGfnsXgrE.png",
            title = "验证成功",
            message = "所提交内容已成功完成验证",
        )
        Text("Image source", Modifier.padding(10.dp), style = caption)
        Result(
            img = { Image(painterResource(Res.drawable.alipay), null, Modifier.size(60.dp)) },
            title = "验证成功",
            message = "所提交内容已成功完成验证",
        )
        Text("Image element", Modifier.padding(10.dp), style = caption)
        Result(
            img = { Image(painterResource(Res.drawable.alipay), null, Modifier.size(60.dp)) },
            title = "验证成功",
            messageContent = { Text("所提交内容已成功完成验证") },
        )
        Text("含 button 操作", Modifier.padding(10.dp), style = caption)
        Result(
            img = { Image(painterResource(Res.drawable.alipay), null, Modifier.size(60.dp)) },
            title = "验证成功",
            message = "所提交内容已成功完成验证",
            buttonText = "完成",
            buttonType = ButtonType.Primary,
            onButtonClick = { alert("[object Object]") },
        )
    }
}

/** components/progress/demo/basic.tsx */
@Composable
fun ProgressDemo() {
    var percent by remember { mutableStateOf(40) }
    Box(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(top = 80.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.padding(end = 10.dp).height(4.dp).weight(1f)) { Progress(percent.toFloat()) }
                Text("$percent%")
            }
            Button(
                "(+-)10",
                onPress = { percent = if (percent >= 100) 0 else percent + 10 },
                modifier = Modifier.padding(start = 10.dp).width(50.dp),
                type = ButtonType.Ghost,
                size = ButtonSize.Small,
            )
            WhiteSpace()
            Progress(5f)
        }
        Progress(90f, position = ProgressPosition.Fixed)
    }
}
