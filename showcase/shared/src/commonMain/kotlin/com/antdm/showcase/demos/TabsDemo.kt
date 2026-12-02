package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.*

@Composable
fun TabBarDemo() {
    var selected by remember { mutableIntStateOf(1) }
    val titles = listOf("Life", "Koubei", "Friend", "My")
    val icons = listOf(MobileIcon.AppOutline, MobileIcon.UnorderedListOutline, MobileIcon.MessageOutline, MobileIcon.UserOutline)
    TabBar(
        titles.mapIndexed { index, title ->
            TabBarItem(
                title = title, selected = selected == index, icon = { tint -> Icon(icons[index], color = tint) },
                selectedIcon = if (index == 2) ({ tint -> Icon(MobileIcon.MessageFill, color = tint) }) else null,
                badge = when (index) {
                    0 -> TabBarBadgeDot
                    1 -> 5
                    2 -> "99+"
                    else -> null
                },
                onPress = { selected = index },
            ) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    SearchBar(placeholder = "Search", showCancelButton = true)
                    Text("$title Tab", Modifier.padding(50.dp))
                }
            }
        },
    )
}

@Composable
fun TabsDemo() {
    val tabs = listOf("First Tab", "Second Tab", "Third Tab").map { Tab(it) }
    val manyTabs = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th").map { Tab("$it Tab") }
    val simple: @Composable (Tab, Int) -> Unit = { tab, _ ->
        Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
            Text("Content of ${tab.title}")
        }
    }
    Column(Modifier.fillMaxSize()) {
        Tabs(tabs, Modifier.weight(1f), content = simple)
        Text("Custom RenderTabBar", Modifier.padding(16.dp))
        Tabs(tabs, Modifier.weight(1f), renderTabBar = { state ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.tabs.forEachIndexed { index, tab ->
                    Text(tab.title, Modifier.clickable { state.select(index) }.padding(6.dp),
                        style = TextStyle(color = if (state.activeTab == index) Color(0xFF008000) else Color(0xFF333333)))
                }
            }
        }, content = simple)
        Tabs(manyTabs, Modifier.weight(2f), initialPage = 1) { tab, _ ->
            Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())) {
                repeat(8) { index ->
                    Box(
                        Modifier.padding(10.dp).fillMaxWidth().background(Color(0xFFDDDDDD)).padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("${tab.title} - ${index + 1}") }
                }
            }
        }
    }
}
