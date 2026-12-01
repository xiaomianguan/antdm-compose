package com.antdm.showcase.demos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import kotlinx.coroutines.delay

@Composable
internal fun WebButtonDemo() {
    var requestFinished by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Space(vertical = true, verticalGap = 16.dp) {
            Space(wrap = true) {
                for (type in listOf(ButtonType.Default, ButtonType.Primary, ButtonType.Success, ButtonType.Warning, ButtonType.Danger)) {
                    Button(type.name, type = type)
                }
            }
            Space(wrap = true) {
                for (fill in ButtonFill.entries) Button(fill.name, type = ButtonType.Primary, fill = fill)
            }
            Space(wrap = true) {
                for (size in ButtonSize.entries) Button(size.name, size = size)
            }
            Space(wrap = true) {
                Button("Rounded", shape = ButtonShape.Rounded)
                Button("Rectangular", shape = ButtonShape.Rectangular)
                Button("Disabled", disabled = true)
            }
            Button("Full width", type = ButtonType.Primary, block = true)
            Button(
                "Load asynchronously",
                block = true,
                type = ButtonType.Primary,
                loadingText = "Loading",
                onPressAsync = {
                    requestFinished = false
                    delay(2400)
                    requestFinished = true
                },
            )
            if (requestFinished) Text("Request finished")
        }
    }
}

@Composable
internal fun WebListDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "Default") {
            ListItem("Profile", onPress = { Toast.show("Profile") })
            ListItem("Notifications", extra = "On")
            ListItem(onPress = { Toast.show("Downloads") }) {
                Column {
                    Text("Downloads")
                    Brief("Available offline")
                }
            }
        }
        List(renderHeader = "Card", mode = ListMode.Card) {
            ListItem("Documents", thumb = { Icon("file") })
            ListItem("Photos", thumb = { Icon("picture") }, onPress = { Toast.show("Photos") })
        }
    }
}

@Composable
internal fun WebSpaceDemo() {
    Space(Modifier.padding(12.dp), vertical = true) {
        Space { Button("First"); Button("Second"); Button("Third") }
        Text("Items can also be arranged vertically.")
    }
}

@Composable
internal fun WebNavBarDemo() {
    NavBar("Inbox", onBack = { Toast.show("Back") }, backLabel = "Back", right = { Icon("search") })
}

@Composable
internal fun WebPageIndicatorDemo() {
    var page by remember { mutableStateOf(0) }
    Space(Modifier.padding(12.dp), vertical = true) {
        PageIndicator(total = 5, current = page)
        PageIndicator(total = 5, current = page, vertical = true)
        Button("Next page", onPress = { page = (page + 1) % 5 })
    }
}

@Composable
internal fun WebProgressBarDemo() {
    var progress by remember { mutableStateOf(35f) }
    Space(Modifier.padding(12.dp), vertical = true) {
        ProgressBar(progress, showText = true)
        ProgressBar(progress, rounded = false)
        Button("Change progress", onPress = { progress = if (progress < 50f) 75f else 35f })
    }
}

@Composable
internal fun WebPopupDemo() {
    var position by remember { mutableStateOf<PopupPosition?>(null) }
    var lastPosition by remember { mutableStateOf(PopupPosition.Bottom) }
    Space(Modifier.padding(12.dp), wrap = true) {
        for (edge in PopupPosition.entries) {
            Button(edge.name, onPress = { lastPosition = edge; position = edge })
        }
    }
    Popup(position != null, onClose = { position = null }, position = lastPosition, closeOnMaskClick = true) {
        Column(Modifier.safeDrawingPadding().padding(24.dp)) {
            Text("Popup panel")
            Button("Close panel", onPress = { position = null })
        }
    }
}

@Composable
internal fun WebDotLoadingDemo() {
    Space(Modifier.padding(12.dp)) {
        DotLoading()
        DotLoading(color = com.antdm.compose.theme.AntTheme.current.brandPrimary)
    }
}

@Composable
internal fun WebSearchBarDemo() {
    var query by remember { mutableStateOf("Ant Design Mobile") }
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Space(vertical = true, verticalGap = 12.dp) {
            SearchBar(
                value = query,
                onChange = { query = it },
                placeholder = "Search",
                showCancelButton = true,
                onSubmit = { Toast.show("Search: $it") },
            )
            Text(if (query.isEmpty()) "No query" else "Query: $query")
        }
    }
}

@Composable
internal fun WebSelectorDemo() {
    val options = listOf(
        SelectorOption("standard", "Standard"),
        SelectorOption("express", "Express"),
        SelectorOption("pickup", "Pickup", disabled = true),
    )
    Space(Modifier.padding(12.dp), vertical = true, verticalGap = 16.dp) {
        Text("Delivery method")
        Selector(options, defaultValue = listOf("standard"))
        Text("Delivery methods")
        Selector(options, multiple = true, columns = 3)
    }
}
