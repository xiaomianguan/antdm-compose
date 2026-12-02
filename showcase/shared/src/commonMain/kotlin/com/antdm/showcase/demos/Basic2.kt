package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme

@Composable
fun BadgeDemo() {
    @Composable
    fun box(dark: Boolean = false) {
        Box(
            Modifier.size(40.dp).background(
                if (dark) Color(0xFF666666) else Color(0xFFEEEEEE),
                androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            ),
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        ListHeader("基础用法")
        Space(horizontalGap = 24.dp) {
            Badge(text = "5") { box() }
            Badge(text = "新") { box() }
            Badge(dot = true) { box() }
        }
        ListHeader("带边框")
        Badge(text = "更新啦", bordered = true) { box(dark = true) }
        ListHeader("独立使用")
        Space {
            Badge(text = "99+")
            Badge(text = "新消息!")
        }
        ListHeader("自定义颜色和偏移量")
        Space(horizontalGap = 24.dp) {
            Badge(dot = true, color = Color(0xFF108EE9), rightFraction = 1f, topFraction = 1f) { box() }
            Badge(dot = true, color = Color(0xFF87D068), rightFraction = 1f) { box() }
            Badge(dot = true) { box() }
            Badge(dot = true, color = Color(0xFFFFA500), topFraction = 1f) { box() }
        }
    }
}

@Composable
fun CardDemo() {
    val theme = AntTheme.current
    val onClick = { Toast.show("点击了卡片"); Unit }
    Column(
        Modifier.fillMaxSize().background(theme.fillBody)
            .verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
    ) {
        ListHeader("基础用法")
        Card("卡片标题", onClick = onClick) { Text("卡片内容") }
        ListHeader("没有卡片内容")
        Card("卡片标题", onClick = onClick)
        ListHeader("没有卡片标题")
        Card(title = null, onClick = onClick) { Text("卡片内容") }
        ListHeader("自定义卡片内容")
        Card(
            title = null,
            radius = 16.dp,
            titleContent = { Text("卡片标题", style = TextStyle(fontWeight = FontWeight.Normal)) },
            icon = { Icon(MobileIcon.AntOutline, size = 16.sp, color = theme.brandPrimary) },
            extra = { Icon(MobileIcon.RightOutline, size = 16.sp) },
            onHeaderClick = { Toast.show("点击了卡片Header区域") },
            onBodyClick = { Toast.show("点击了卡片Body区域") },
        ) {
            Box(Modifier.height(50.dp)) { Text("卡片内容") }
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(theme.borderColorBase))
            Button(
                "底部按钮",
                modifier = Modifier.align(Alignment.End).padding(top = 11.dp),
                type = ButtonType.Primary,
                onPress = { Toast.show("点击了底部按钮") },
            )
        }
        ListHeader("自定义卡片样式")
        Card(
            "卡片标题",
            headerStyle = TextStyle(color = theme.brandPrimary),
            bodyStyle = TextStyle(color = theme.brandSuccess),
        ) { Text("卡片内容") }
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        for (status in ResultStatus.entries) {
            ListHeader(status.name)
            Result(status = status, title = status.name, message = "Result details")
        }
        ListHeader("Custom icon")
        Result(
            img = { Icon(MobileIcon.SmileOutline, size = 52.sp, color = AntTheme.current.brandPrimary) },
            title = "Custom result",
            message = "Result details",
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
