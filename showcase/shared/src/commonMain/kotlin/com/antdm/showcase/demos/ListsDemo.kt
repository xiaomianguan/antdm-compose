package com.antdm.showcase.demos

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
