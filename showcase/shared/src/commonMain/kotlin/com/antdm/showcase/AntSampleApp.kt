package com.antdm.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.internal.PlatformBack
import com.antdm.compose.locale.enUS
import com.antdm.compose.theme.AntTheme
import com.antdm.showcase.demos.WebSafeAreaDemo

private enum class SamplePage(val title: String, val icon: MobileIcon) {
    Home("Home", MobileIcon.AppOutline),
    Icons("Icons", MobileIcon.AppstoreOutline),
    Colors("Colors", MobileIcon.PieOutline),
    Typography("Typography", MobileIcon.AaOutline),
    Settings("Settings", MobileIcon.SetOutline),
}

private val DemosByTitle by lazy { Demos.all.associateBy(Demo::title) }

/** A library explorer with the Miuix sample's top-level navigation structure. */
@Composable
fun AntSampleApp() {
    var selected by rememberSaveable { mutableStateOf(SamplePage.Home.name) }
    var detail by rememberSaveable { mutableStateOf<String?>(null) }
    var showDescriptions by rememberSaveable { mutableStateOf(true) }
    var showBadge by rememberSaveable { mutableStateOf(false) }
    var search by rememberSaveable { mutableStateOf("") }
    val pages = rememberSaveableStateHolder()
    AntProvider(locale = enUS) {
        PlatformBack(enabled = detail != null) { detail = null }
        val theme = AntTheme.current
        BoxWithConstraints(
            Modifier.fillMaxSize().background(theme.fillBase)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            val useRail = maxWidth >= 720.dp
            val showPage: @Composable (SamplePage) -> Unit = { current ->
                pages.SaveableStateProvider(current.name) {
                    when (current) {
                        SamplePage.Home -> HomePage(search, { search = it }, showDescriptions) { detail = it }
                        SamplePage.Icons -> IconsPage()
                        SamplePage.Colors -> ColorsPage()
                        SamplePage.Typography -> TypographyPage()
                        SamplePage.Settings -> SettingsPage(showDescriptions, { showDescriptions = it }, showBadge, { showBadge = it })
                    }
                }
            }
            PageTransition(
                destination = detail,
                depth = { if (it == null) 0 else 1 },
                modifier = Modifier.fillMaxSize(),
            ) { visibleDetail ->
                if (visibleDetail == "SafeArea") {
                    WebSafeAreaDemo(onBack = { detail = null })
                    return@PageTransition
                }
                val demo = visibleDetail?.let(DemosByTitle::get)
                val page = SamplePage.valueOf(selected)
                Column(
                    Modifier.fillMaxSize().background(theme.fillBase).statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
                ) {
                    NavBar(
                        title = demo?.title ?: page.title,
                        onBack = if (demo != null) ({ detail = null }) else null,
                    )
                    Divider(outerMargin = 0.dp)
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (demo != null) {
                            Box(Modifier.fillMaxSize().background(theme.fillBase)) { demo.content() }
                        } else if (useRail) {
                            Row(Modifier.fillMaxSize()) {
                                Column(Modifier.width(theme.listItemHeight * 4).fillMaxHeight().background(theme.fillBase)) {
                                    ListHeader("Ant Design")
                                    SamplePage.entries.forEach { item ->
                                        ListItem(
                                            onPress = { selected = item.name },
                                            backgroundColor = if (item == page) theme.fillBody else theme.fillBase,
                                            arrow = ListArrow.Empty,
                                            thumb = { Icon(item.icon, color = theme.brandPrimary) },
                                        ) { Text(item.title) }
                                    }
                                }
                                Box(Modifier.weight(1f)) { SamplePages(page, showPage) }
                            }
                        } else {
                            Column(Modifier.fillMaxSize()) {
                                Box(Modifier.weight(1f)) { SamplePages(page, showPage) }
                                Divider(outerMargin = 0.dp)
                                TabBarStrip(SamplePage.entries.map { item ->
                                    TabBarItem(
                                        title = item.title,
                                        selected = page == item,
                                        icon = { tint -> Icon(item.icon, size = 24.sp, color = tint) },
                                        badge = if (showBadge && item == SamplePage.Home) DemosByTitle.size else null,
                                        onPress = { selected = item.name },
                                    )
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Warms one additional page per frame and places only the active page. */
@Composable
private fun SamplePages(active: SamplePage, content: @Composable (SamplePage) -> Unit) {
    val prepared = remember { mutableStateListOf(active) }
    val measured = remember { mutableSetOf<SamplePage>() }
    SideEffect { if (active !in prepared) prepared.add(active) }
    LaunchedEffect(Unit) {
        for (page in SamplePage.entries) {
            if (page !in prepared) {
                withFrameNanos { }
                if (page !in prepared) prepared.add(page)
            }
        }
    }
    val composed = if (active in prepared) prepared.toList() else prepared.toList() + active

    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            composed.forEach { page ->
                key(page) {
                    Box(Modifier.fillMaxSize()) { content(page) }
                }
            }
        },
    ) { measurables, constraints ->
        val selectedIndex = composed.indexOf(active)
        val selected = measurables[selectedIndex].measure(constraints)
        measured.add(active)
        measurables.forEachIndexed { index, page ->
            if (measured.add(composed[index])) page.measure(constraints)
        }
        layout(selected.width, selected.height) {
            selected.placeRelative(0, 0)
        }
    }
}

@Composable
private fun SampleScroll(content: @Composable ColumnScope.() -> Unit) {
    val theme = AntTheme.current
    Column(
        modifier = Modifier.fillMaxSize().background(theme.fillBody)
            .verticalScroll(rememberScrollState()).padding(bottom = theme.vSpacingLg),
        content = content,
    )
}

@Composable
private fun SampleGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    List(renderHeader = title, content = content)
}

@Composable
private fun HomePage(query: String, onQuery: (String) -> Unit, captions: Boolean, open: (String) -> Unit) {
    val theme = AntTheme.current
    val term = query.trim()
    val matches = remember(term) {
        Demos.groups.map { (name, entries) ->
            name to entries.filter { it.title.contains(term, ignoreCase = true) || it.description.contains(term, ignoreCase = true) }
        }.filter { it.second.isNotEmpty() }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(theme.fillBody),
        contentPadding = PaddingValues(bottom = theme.vSpacingLg),
    ) {
        item(key = "search") {
            SearchBar(
                modifier = Modifier.background(theme.fillBase),
                value = query,
                placeholder = "Find a component",
                onChange = onQuery,
                showCancelButton = true,
            )
        }
        if (term.isEmpty()) {
            item(key = "playground") {
                WhiteSpace()
                SamplePlayground(open)
            }
        }
        if (matches.isEmpty()) {
            item(key = "empty") {
                WhiteSpace()
                Result(title = "No components found", message = "Try another name or clear the search.")
            }
        }
        for ((group, entries) in matches) {
            item(key = "group:$group", contentType = "group") { ListHeader(group) }
            items(entries, key = { "demo:${it.title}" }, contentType = { "demo" }) { demo ->
                ListItem(
                    onPress = { open(demo.title) },
                    arrow = ListArrow.Horizontal,
                    thumb = { Icon(MobileIcon.AppstoreOutline, size = 18.sp, color = theme.colorIconBase) },
                ) {
                    Column {
                        Text(demo.title)
                        if (captions) Brief(demo.description)
                    }
                }
            }
        }
    }
}

@Composable
private fun SamplePlayground(open: (String) -> Unit) {
    val theme = AntTheme.current
    Card(modifier = Modifier.padding(horizontal = theme.hSpacingLg)) {
        CardHeader(title = "Component playground")
        CardBody {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = theme.hSpacingLg, vertical = theme.vSpacingLg),
                horizontalArrangement = Arrangement.spacedBy(theme.hSpacingMd),
            ) {
                Button("Try a form", onPress = { open("Form") }, modifier = Modifier.weight(1f), type = ButtonType.Primary)
                Button("Open a dialog", onPress = { open("Modal") }, modifier = Modifier.weight(1f))
            }
        }
    }
}

private val SampleIcons = MobileIcon.entries.sortedBy { it.name }

@Composable
private fun IconsPage() {
    val theme = AntTheme.current
    var query by rememberSaveable { mutableStateOf("") }
    val icons = remember(query) { SampleIcons.filter { it.name.contains(query.trim(), ignoreCase = true) } }
    Column(Modifier.fillMaxSize().background(theme.fillBody)) {
        SearchBar(
            modifier = Modifier.background(theme.fillBase),
            value = query,
            placeholder = "Find an icon",
            onChange = { query = it },
        )
        WhiteSpace()
        if (icons.isEmpty()) {
            Result(title = "No icons found")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(theme.listItemHeight * 2),
                contentPadding = PaddingValues(start = theme.hSpacingLg, end = theme.hSpacingLg, bottom = theme.vSpacingLg),
                horizontalArrangement = Arrangement.spacedBy(theme.hSpacingMd),
                verticalArrangement = Arrangement.spacedBy(theme.vSpacingMd),
            ) {
                items(icons, key = { it.name }) { icon ->
                    Column(
                        Modifier.height(theme.listItemHeight * 2).clip(RoundedCornerShape(theme.radiusMd)).background(theme.fillBase),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(icon, color = theme.brandPrimary)
                        Text(icon.name, Modifier.padding(top = theme.vSpacingSm), style = TextStyle(fontSize = theme.fontSizeCaptionSm, color = theme.colorTextCaption), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorsPage() {
    val theme = AntTheme.current
    SampleScroll {
        SampleGroup("Brand") {
            Swatch("Primary", theme.brandPrimary)
            Swatch("Success", theme.brandSuccess)
            Swatch("Warning", theme.brandWarning)
            Swatch("Error", theme.brandError)
        }
        SampleGroup("Surface & text") {
            Swatch("Canvas", theme.fillBody)
            Swatch("Surface", theme.fillBase)
            Swatch("Primary text", theme.colorTextBase)
            Swatch("Secondary text", theme.colorTextCaption)
        }
    }
}

@Composable
private fun Swatch(name: String, color: Color) {
    val theme = AntTheme.current
    val code = listOf(color.red, color.green, color.blue).joinToString("", "#") {
        (it * 255 + 0.5f).toInt().toString(16).padStart(2, '0').uppercase()
    }
    ListItem(
        text = name, extra = code,
        thumb = { Box(Modifier.padding(end = theme.hSpacingMd).size(theme.iconSizeMd).background(color, RoundedCornerShape(theme.radiusMd))) },
    )
}

@Composable
private fun TypographyPage() {
    val theme = AntTheme.current
    SampleScroll {
        SampleGroup("Type scale") {
            listOf("Heading" to theme.fontSizeHeading, "Caption" to theme.fontSizeCaption,
                "Subheading" to theme.fontSizeSubhead, "Body" to theme.fontSizeBase, "Small" to theme.fontSizeCaptionSm)
                .forEach { (label, size) ->
                    ListItem { Text(label, style = TextStyle(fontSize = size, color = theme.colorTextBase)) }
                }
        }
    }
}

@Composable
private fun SettingsPage(captions: Boolean, setCaptions: (Boolean) -> Unit, badge: Boolean, setBadge: (Boolean) -> Unit) {
    SampleScroll {
        SampleGroup("Catalog") {
            ListItem(extra = { Switch(checked = captions, onChange = { setCaptions(it) }) }) { Text("Show component descriptions") }
            ListItem(extra = { Switch(checked = badge, onChange = { setBadge(it) }) }) { Text("Show component count on Home") }
        }
        SampleGroup("About") {
            ListItem(text = "Ant Design Mobile for Compose")
            ListItem(text = "Component demos", extra = DemosByTitle.size.toString())
        }
    }
}
