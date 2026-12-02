package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme

@Composable
internal fun WebAutoCenterDemo() {
    Column {
        LayoutExample("Short content") { AutoCenter { Text("Centered title") } }
        LayoutExample("Full-width content") {
            AutoCenter {
                Text("Long content fills the available width and its lines start at the leading edge. ".repeat(3))
            }
        }
    }
}

@Composable
internal fun WebAvatarDemo() {
    val images = listOf(
        "https://images.unsplash.com/photo-1548532928-b34e3be62fc6?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ",
        "https://images.unsplash.com/photo-1493666438817-866a91353ca9?ixlib=rb-0.3.5&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&s=b616b2c5b373a80ffc9636ba24f7a4a9",
        "https://images.unsplash.com/photo-1542624937-8d1e9f53c1b9?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ",
        "https://images.unsplash.com/photo-1546967191-fdfb13ed6b1e?ixlib=rb-1.2.1&q=80&fm=jpg&crop=faces&fit=crop&h=200&w=200&ixid=eyJhcHBfaWQiOjE3Nzg0fQ",
    )
    Column {
        LayoutExample("Basic") { Space(wrap = true) { images.forEach { Avatar(it) } } }
        LayoutExample("Fallback") { Avatar(null) }
        LayoutExample("Custom size") {
            Space(wrap = true) { listOf(32, 48, 64).forEach { Avatar(images.first(), size = it.dp) } }
        }
        List(renderHeader = "In a list") {
            ListItem(thumb = { Avatar(images.first()) }) {
                Column {
                    Text("Novalee Spicer")
                    Brief("Deserunt dolor ea eaque eos")
                }
            }
        }
    }
}

@Composable
internal fun WebSafeAreaDemo() {
    val theme = AntTheme.current
    Column {
        SafeArea(SafeAreaPosition.Top, Modifier.background(theme.fillGrey))
        LayoutExample("Safe area") { Text("Content between the top and bottom insets") }
        SafeArea(SafeAreaPosition.Bottom, Modifier.background(theme.fillGrey))
    }
}

@Composable
internal fun WebProgressCircleDemo() {
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        LayoutExample("Basic") {
            Space(horizontalGap = 24.dp) {
                ProgressCircle(80f)
                ProgressCircle(50f) { Text("50%") }
            }
        }
        LayoutExample("Track width") {
            Space(horizontalGap = 24.dp) {
                for (width in listOf(2, 4, 6)) ProgressCircle(75f, trackWidth = width.dp)
            }
        }
        LayoutExample("Size") {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(24.dp),
            ) {
                for ((diameter, percent, font) in listOf(Triple(40, 50, 12), Triple(60, 75, 16), Triple(90, 100, 24))) {
                    ProgressCircle(percent.toFloat(), size = diameter.dp) {
                        Text("$percent%", style = TextStyle(fontSize = font.sp))
                    }
                }
            }
        }
        LayoutExample("Custom content") {
            Space(horizontalGap = 24.dp) {
                ProgressCircle(60f, size = 100.dp, trackWidth = 4.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Remaining data")
                        Text("60", style = TextStyle(fontSize = 24.sp))
                        Text("GB")
                    }
                }
                ProgressCircle(30f, size = 100.dp, trackWidth = 4.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("3241", style = TextStyle(fontSize = 24.sp))
                        Text("steps")
                    }
                }
            }
        }
        LayoutExample("Fill colors") {
            Space(horizontalGap = 24.dp) {
                for (color in listOf(theme.brandSuccess, theme.brandWarning, theme.brandError)) {
                    ProgressCircle(60f, fillColor = color) { Text("60%") }
                }
            }
        }
    }
}

@Composable
private fun LayoutExample(title: String, content: @Composable () -> Unit) {
    ListHeader(title)
    Column(Modifier.fillMaxWidth().padding(12.dp)) { content() }
}

@Composable
internal fun WebEmptyDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        LayoutExample("Basic") { Empty() }
        LayoutExample("Description") { Empty(description = "No data") }
        LayoutExample("Custom size") {
            Empty(description = "No data", imageWidth = 128.dp, verticalPadding = 64.dp)
        }
        LayoutExample("Custom image") {
            Empty(description = "No data", verticalPadding = 64.dp) {
                Icon(MobileIcon.QuestionCircleOutline, size = 48.sp, color = AntTheme.current.colorIconBase)
            }
        }
    }
}

@Composable
internal fun WebSpinLoadingDemo() {
    val theme = AntTheme.current
    Column {
        LayoutExample("Basic") { SpinLoading() }
        LayoutExample("Colors") {
            Space(horizontalGap = 16.dp) {
                SpinLoading()
                SpinLoading(color = theme.brandPrimary)
                SpinLoading(color = theme.colorTextBase)
            }
        }
        LayoutExample("Sizes") {
            Space(horizontalGap = 16.dp) {
                for (size in listOf(24, 32, 48)) SpinLoading(size = size.dp)
            }
        }
    }
}

@Composable
internal fun WebMaskDemo() {
    var choice by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    val descriptions = listOf("Default", "Thin", "Thick", "Custom opacity", "White", "Custom color", "With content")
    val close = { choice = null }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        LayoutExample("Mask options") {
            Space(wrap = true) {
                for (description in descriptions) Button(description, onPress = { choice = description })
            }
        }
    }
    Mask(
        visible = choice != null,
        color = when (choice) {
            "White" -> androidx.compose.ui.graphics.Color.White
            "Custom color" -> AntTheme.current.brandPrimary.copy(alpha = 0.4f)
            else -> androidx.compose.ui.graphics.Color.Black
        },
        opacity = when (choice) {
            "Thin" -> 0.35f
            "Thick" -> 0.75f
            "Custom opacity" -> 0.25f
            else -> 0.55f
        },
        onMaskClick = close,
    ) {
        if (choice == "With content") Button("Close mask", modifier = Modifier.align(Alignment.Center), onPress = close)
    }
}

@Composable
internal fun WebGridDemo() {
    val theme = AntTheme.current
    @Composable fun cell(label: String) {
        Text(
            label,
            Modifier.fillMaxWidth().background(theme.fillSelection).padding(10.dp),
            style = TextStyle(color = theme.brandPrimary, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
        )
    }
    Column {
        LayoutExample("Basic") {
            Grid(3, (1..6).map { GridCell { cell(it.toString()) } }, horizontalGap = 8.dp, verticalGap = 8.dp)
        }
        LayoutExample("Column spans") {
            Grid(
                3,
                listOf(1, 2, 3, 2, 1, 1, 1).mapIndexed { index, span -> GridCell(span) { cell("Item ${index + 1}") } },
                horizontalGap = 8.dp,
                verticalGap = 8.dp,
            )
        }
    }
}
