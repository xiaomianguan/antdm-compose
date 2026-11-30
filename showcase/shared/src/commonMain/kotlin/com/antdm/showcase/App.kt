package com.antdm.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.AntProvider
import com.antdm.compose.List
import com.antdm.compose.ListArrow
import com.antdm.compose.ListItem
import com.antdm.compose.PageTransition
import com.antdm.compose.SearchBar
import com.antdm.compose.Text
import com.antdm.compose.internal.PlatformBack

/** Navigation stack shared by the Android and desktop showcase. */
class Navigator {
    val stack = mutableStateListOf<String>()
    fun push(title: String) { stack.add(title) }
    fun pop(): Boolean = if (stack.isNotEmpty()) { stack.removeAt(stack.lastIndex); true } else false
}

@Composable
fun ShowcaseApp(initial: String? = null) {
    val nav = remember { Navigator().apply { if (initial != null && Demos.all.any { it.title == initial }) push(initial) } }
    val saveable = rememberSaveableStateHolder()
    AntProvider {
        PageTransition(nav.stack.toList(), depth = { it.size }, modifier = Modifier.fillMaxSize().background(Color.Black)) { stack ->
            Column(Modifier.fillMaxSize().background(Color.White)) {
                val top = stack.lastOrNull()
                Header(title = top ?: "Ant Design", canGoBack = top != null, onBack = { nav.pop() })
                Box(Modifier.weight(1f).fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)) {
                    if (top == null) {
                        saveable.SaveableStateProvider("home") { Home(onOpen = nav::push) }
                    } else {
                        val demo = Demos.all.firstOrNull { it.title == top }
                        demo?.content?.invoke() ?: Text("Missing demo: $top")
                    }
                }
            }
        }
        PlatformBack(enabled = nav.stack.isNotEmpty()) { nav.pop() }
    }
}

/** Mirrors the Android `@react-navigation/native-stack` header used by the RN showcase. */
@Composable
private fun Header(title: String, canGoBack: Boolean, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.Black).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            if (canGoBack) {
                Box(
                    Modifier.padding(start = 4.dp).size(48.dp)
                        .clickable(remember { MutableInteractionSource() }, null, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) { BackArrow() }
                Text(title, Modifier.padding(start = 20.dp), style = HeaderTitle, maxLines = 1)
            } else {
                Text(title, Modifier.padding(start = 16.dp), style = HeaderTitle, maxLines = 1)
            }
        }
    }
}

private val HeaderTitle = TextStyle(color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)

@Composable
private fun Home(onOpen: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val regex = remember(text) { runCatching { Regex(text, RegexOption.IGNORE_CASE) }.getOrNull() }
    fun match(d: Demo) = regex?.containsMatchIn(d.title) ?: true
    Column(Modifier.fillMaxSize()) {
        SearchBar(value = text, onChange = { text = it })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            listOf(
                "UI Views" to Demos.uiViews,
                "UI Controls" to Demos.uiControls,
                "Others" to Demos.others,
                "UI Bars" to Demos.uiBars,
            ).forEach { (name, items) ->
                List(renderHeader = name) {
                    items.filter(::match).forEach { d ->
                        ListItem(
                            text = "${d.title} ${d.description}",
                            thumbUrl = d.icon,
                            arrow = ListArrow.Horizontal,
                            onPress = { onOpen(d.title) },
                        )
                    }
                }
            }
        }
    }
}
