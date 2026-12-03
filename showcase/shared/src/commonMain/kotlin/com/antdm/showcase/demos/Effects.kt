package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.antdm.compose.*

@Composable
fun PortalDemo() {
    val openKeys = remember { mutableSetOf<Int>() }
    DisposableEffect(Unit) {
        onDispose { openKeys.forEach(Portal::remove) }
    }

    Button("Open Portal", onPress = {
        var portalKey = -1
        portalKey = Portal.add {
            Box(Modifier.fillMaxWidth().background(Color(0xFF008000))) {
                Text("自定义Portal", Modifier.padding(100.dp))
                Button(
                    onPress = {
                        Portal.remove(portalKey)
                        openKeys.remove(portalKey)
                    },
                    modifier = Modifier.align(Alignment.TopEnd).offset(y = 100.dp),
                    type = ButtonType.Primary,
                ) { Icon("close-circle") }
            }
        }
        openKeys.add(portalKey)
    })
}

@Composable
fun SkeletonDemo() {
    SkeletonProvider {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            WebExampleBlock("基础用法") {
                SkeletonTitle()
                SkeletonParagraph(firstLineTop = 0.dp)
            }
            WebExampleBlock("有动画的骨架屏") {
                SkeletonTitle(animated = true)
                SkeletonParagraph(lineCount = 5, animated = true, firstLineTop = 0.dp)
            }
            WebExampleBlock("自定义") {
                Skeleton(
                    modifier = Modifier.fillMaxWidth(0.7f).height(100.dp),
                    animated = true,
                    radius = 8.dp,
                )
            }
        }
    }
}

@Composable
fun RateDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Rate(onChange = { Toast.show(it.toString().removeSuffix(".0")) })
        }
        WebExampleBlock("半星") { Rate(defaultValue = 2.5f, allowHalf = true) }
        WebExampleBlock("只读") { Rate(value = 4f, readOnly = true) }
        WebExampleBlock("清除") {
            Space(vertical = true) {
                Space(align = SpaceAlign.Center) { Rate(defaultValue = 3f, allowClear = true); Text("可清除") }
                Space(align = SpaceAlign.Center) { Rate(defaultValue = 3f, allowClear = false); Text("不可清除") }
            }
        }
        WebExampleBlock("自定义字符和样式") {
            Space(vertical = true) {
                Rate(defaultValue = 2f, allowHalf = true, character = { Icon(MobileIcon.SmileOutline, color = it) })
                Rate(defaultValue = 1.5f, allowHalf = true, character = { Text("A") })
                Rate(defaultValue = 3.5f, allowHalf = true, iconSize = 32.dp, color = Color(0xFFFF7F7F), character = { Text("好") })
            }
        }
    }
}
