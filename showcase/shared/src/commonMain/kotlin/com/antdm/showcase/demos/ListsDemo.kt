package com.antdm.showcase.demos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import kotlinx.coroutines.delay

@Composable
fun ListViewDemo() {
    ListView(
        onFetch = { page ->
            val pageLimit = 30
            val rows = if (page >= 3) emptyList() else List(pageLimit) { index ->
                "item -> ${index + (page - 1) * pageLimit}"
            }
            delay(2_000)
            ListPage(rows, pageLimit)
        },
        keyExtractor = { item, index -> "list - $item - $index" },
    ) { item, _ -> Text(item, Modifier.padding(10.dp)) }
}

@Composable
fun SwipeActionDemo() {
    val left = listOf(
        SwipeActionButton("Read", Color.Blue),
        SwipeActionButton("Reply", Color(0xFF008000)),
    )
    val right = listOf(
        SwipeActionButton("More", Color(0xFFFFA500)) { delay(1_500) },
        SwipeActionButton("Delete", Color.Red),
    )
    SwipeActionGroup(Modifier.fillMaxSize().padding(top = 30.dp)) {
        Column {
            repeat(2) { index ->
                List {
                    SwipeAction(left = left, right = right, closeOnAction = index == 0, closeOnTouchOutside = true) {
                        ListItem("Simple example: left and right buttons", extra = "extra content")
                    }
                }
            }
        }
    }
}
