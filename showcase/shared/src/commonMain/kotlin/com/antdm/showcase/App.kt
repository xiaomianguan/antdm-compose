package com.antdm.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.ui.Modifier
import com.antdm.compose.AntProvider
import com.antdm.compose.List
import com.antdm.compose.NavBar
import com.antdm.compose.Brief
import com.antdm.compose.theme.AntTheme
import com.antdm.showcase.demos.demo
import com.antdm.showcase.demos.WebSafeAreaDemo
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
    val nav = remember { Navigator().apply { if (initial != null && demo(initial) != null) push(initial) } }
    val saveable = rememberSaveableStateHolder()
    AntProvider {
        PlatformBack(enabled = nav.stack.isNotEmpty()) { nav.pop() }
        val theme = AntTheme.current
        PageTransition(nav.stack.toList(), depth = { it.size }, modifier = Modifier.fillMaxSize().background(theme.fillBase)) { stack ->
            val top = stack.lastOrNull()
            if (top == "SafeArea") {
                WebSafeAreaDemo(onBack = { nav.pop() })
                return@PageTransition
            }
            Column(Modifier.fillMaxSize().background(theme.fillBase)) {
                NavBar(title = top ?: "Ant Design Mobile", safeArea = true, onBack = if (top == null) null else ({ nav.pop() }))
                Box(Modifier.weight(1f).fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)) {
                    if (top == null) {
                        saveable.SaveableStateProvider("home") { Home(onOpen = nav::push) }
                    } else {
                        demo(top)?.invoke() ?: Text("Missing demo: $top")
                    }
                }
            }
        }
    }
}

@Composable
private fun Home(onOpen: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val query = text.trim()
    fun match(d: Demo) = d.title.contains(query, ignoreCase = true) || d.description.contains(query, ignoreCase = true)
    Column(Modifier.fillMaxSize()) {
        SearchBar(value = text, onChange = { text = it })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Demos.groups.forEach { (name, items) ->
                val matches = items.filter(::match)
                if (matches.isNotEmpty()) {
                    List(renderHeader = name) {
                        matches.forEach { d ->
                            ListItem(onPress = { onOpen(d.title) }) {
                                Column {
                                    Text(d.title)
                                    Brief(d.description)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
