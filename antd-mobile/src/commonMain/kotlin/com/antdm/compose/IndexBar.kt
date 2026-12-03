package com.antdm.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

data class IndexBarSection(
    val index: String,
    val title: String = index,
    val brief: String = index.take(1),
    val content: @Composable ColumnScope.() -> Unit,
) {
    constructor(index: String, title: String, content: @Composable ColumnScope.() -> Unit) :
        this(index, title, index.take(1), content)
}

@Stable
class IndexBarState internal constructor() {
    internal var request by mutableStateOf<Pair<String, Int>?>(null)
        private set

    fun scrollTo(index: String) {
        request = index to ((request?.second ?: 0) + 1)
    }
}

@Composable
fun rememberIndexBarState(): IndexBarState = remember { IndexBarState() }

/** Indexed scrolling sections with a tappable and draggable rail. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IndexBar(
    sections: kotlin.collections.List<IndexBarSection>,
    modifier: Modifier = Modifier,
    state: IndexBarState = rememberIndexBarState(),
    sticky: Boolean = true,
    onIndexChange: (String) -> Unit = {},
) {
    val list = rememberLazyListState()
    val theme = AntTheme.current
    val keys = sections.map { it.index }
    val start = list.firstVisibleItemIndex / 2
    var dragged by remember(keys) { mutableStateOf<Int?>(null) }
    val current = dragged ?: start
    val notify by rememberUpdatedState(onIndexChange)
    val activeIndex = keys.getOrNull(current)
    LaunchedEffect(activeIndex) { activeIndex?.let(notify) }
    val request = state.request
    var handledRequest by remember(state) { mutableStateOf<Pair<String, Int>?>(null) }
    LaunchedEffect(state, request, keys) {
        if (request == null || request == handledRequest) return@LaunchedEffect
        val index = keys.indexOf(request.first)
        if (index >= 0) {
            list.scrollToItem(index * 2)
            handledRequest = request
        }
    }
    fun moveTo(index: Int) {
        if (index in sections.indices) list.requestScrollToItem(index * 2)
    }

    BoxWithConstraints(modifier.fillMaxSize().background(theme.fillBase)) {
        LazyColumn(Modifier.fillMaxSize(), state = list) {
            sections.forEachIndexed { index, section ->
                val title: @Composable () -> Unit = {
                    Box(
                        Modifier.fillMaxWidth().height(35.dp).background(theme.fillGrey).padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(section.title, style = TextStyle(fontSize = 13.sp, color = theme.colorTextCaption))
                    }
                }
                if (sticky) stickyHeader(key = "header-$index-${section.index}") { title() }
                else item(key = "header-$index-${section.index}") { title() }
                item(key = "body-$index-${section.index}") {
                    Column(Modifier.fillMaxWidth()) { section.content(this) }
                }
            }
        }
        if (sections.isNotEmpty()) {
            val rowHeight = minOf(16.dp, maxHeight / sections.size)
            val direction = Modifier.pointerInput(keys, rowHeight) {
                val step = rowHeight.roundToPx().coerceAtLeast(1)
                fun dragTo(y: Float) {
                    val index = (y / step).toInt().coerceIn(keys.indices)
                    if (index != dragged) {
                        dragged = index
                        moveTo(index)
                    }
                }
                detectVerticalDragGestures(
                    onDragStart = { dragTo(it.y) },
                    onDragEnd = { dragged = null },
                    onDragCancel = { dragged = null },
                ) { change, _ ->
                    change.consume()
                    dragTo(change.position.y)
                }
            }
            Column(
                Modifier.align(Alignment.CenterEnd).then(direction),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                sections.forEachIndexed { index, section ->
                    val active = index == current
                    Box(
                        Modifier.width(40.dp).height(rowHeight)
                            .semantics {
                                selected = active
                                contentDescription = section.index
                            }
                            .clickable(role = Role.Button) { moveTo(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(rowHeight).background(if (active) theme.brandPrimary else theme.fillBase, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                section.brief,
                                Modifier.clearAndSetSemantics {},
                                style = TextStyle(
                                    color = if (active) theme.colorTextBaseInverse else theme.colorTextCaption,
                                    fontSize = 12.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            dragged?.let { index ->
                Box(
                    Modifier.align(Alignment.CenterEnd).padding(end = 60.dp).size(47.dp)
                        .background(theme.colorIconBase, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(sections[index].brief, style = TextStyle(fontSize = 25.sp, color = theme.colorTextBaseInverse))
                }
            }
        }
    }
}
