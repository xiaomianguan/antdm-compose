package com.antdm.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.ListViewLocale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class ListPage<T>(val items: kotlin.collections.List<T>, val pageSize: Int) {
    val hasMore: Boolean get() = pageSize > 0 && items.size >= pageSize
}

@Stable
class ListViewState {
    internal var refreshId by mutableIntStateOf(0)
    fun refresh() { refreshId++ }
}

@Composable
fun rememberListViewState(): ListViewState = remember { ListViewState() }

/** A lazy list or grid with paginated loading and pull-to-refresh. [onFetch] starts at page one. */
@Composable
fun <T> ListView(
    onFetch: suspend (Int) -> ListPage<T>,
    modifier: Modifier = Modifier,
    state: ListViewState = rememberListViewState(),
    numColumns: Int = 1,
    horizontal: Boolean = false,
    scrollEnabled: Boolean = true,
    refreshable: Boolean = true,
    pagination: Boolean = true,
    autoPagination: Boolean = true,
    keyExtractor: ((T, Int) -> Any)? = null,
    locale: ListViewLocale = AntLocale.current.listView,
    header: (@Composable () -> Unit)? = null,
    emptyView: (@Composable () -> Unit)? = null,
    firstLoader: (@Composable () -> Unit)? = null,
    paginationFetchingView: (@Composable () -> Unit)? = null,
    paginationAllLoadedView: (@Composable () -> Unit)? = null,
    paginationWaitingView: (@Composable () -> Unit)? = null,
    separator: (@Composable () -> Unit)? = null,
    onError: (Throwable) -> Unit = {},
    renderItem: @Composable (T, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val latestFetch by rememberUpdatedState(onFetch)
    val reportError by rememberUpdatedState(onError)
    val grid = rememberLazyGridState()
    var rows by remember { mutableStateOf(emptyList<T>()) }
    var nextPage by remember { mutableIntStateOf(1) }
    var loadedOnce by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var fetching by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    var request by remember { mutableStateOf<Job?>(null) }
    var pull by remember { mutableFloatStateOf(0f) }
    val threshold = with(LocalDensity.current) { 64.dp.toPx() }

    fun fetch(reload: Boolean) {
        if (!reload && (fetching || !pagination || !hasMore)) return
        if (reload) request?.cancel()
        val page = if (reload) 1 else nextPage
        fetching = true
        refreshing = reload && loadedOnce
        failed = false
        request = scope.launch(start = CoroutineStart.LAZY) {
            try {
                val result = latestFetch(page)
                rows = if (reload) result.items.toList() else rows + result.items
                hasMore = result.hasMore
                nextPage = page + 1
                loadedOnce = true
                if (reload) grid.scrollToItem(0)
            } catch (canceled: CancellationException) {
                throw canceled
            } catch (failure: Exception) {
                failed = true
                reportError(failure)
            } finally {
                val active = coroutineContext[Job]
                if (request === active) {
                    fetching = false
                    refreshing = false
                    pull = 0f
                }
            }
        }
        request?.start()
    }

    LaunchedEffect(state, state.refreshId) { fetch(reload = true) }
    LaunchedEffect(grid, autoPagination, pagination, fetching, hasMore, failed, rows.size) {
        if (!autoPagination || !pagination || fetching || !hasMore || failed || rows.isEmpty()) return@LaunchedEffect
        snapshotFlow { grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index }.collect { visible ->
            val lastDataIndex = rows.lastIndex + if (header == null) 0 else 1
            if (visible != null && visible >= lastDataIndex) fetch(reload = false)
        }
    }

    val refresh by rememberUpdatedState<() -> Unit> { fetch(reload = true) }
    val refreshInProgress by rememberUpdatedState(refreshing || fetching)
    val connection = remember(refreshable, horizontal, threshold, grid) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!refreshable || horizontal || pull <= 0f || available.y >= 0f || refreshInProgress) return Offset.Zero
                val consumed = available.y.coerceAtLeast(-pull)
                pull += consumed
                return Offset(0f, consumed)
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (!refreshable || horizontal || source != NestedScrollSource.UserInput ||
                    grid.canScrollBackward || available.y <= 0f || refreshInProgress
                ) return Offset.Zero
                pull = (pull + available.y * 0.5f).coerceAtMost(threshold * 1.5f)
                return Offset(0f, available.y)
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull == 0f) return Velocity.Zero
                if (pull >= threshold && !refreshInProgress) refresh()
                else pull = 0f
                return Velocity(0f, available.y)
            }
        }
    }

    val content: LazyGridScope.() -> Unit = {
        if (header != null) item(key = "list_header", span = { GridItemSpan(maxLineSpan) }) { header() }
        items(
            count = rows.size,
            key = { index -> keyExtractor?.invoke(rows[index], index) ?: "list_item_$index" },
        ) { index ->
            Column {
                renderItem(rows[index], index)
                if (index < rows.lastIndex) separator?.invoke()
            }
        }
        if (loadedOnce && rows.isNotEmpty() && pagination) {
            item(key = "list_footer", span = { GridItemSpan(maxLineSpan) }) {
                when {
                    fetching && !refreshing -> paginationFetchingView?.invoke() ?: ListViewStatus(locale.loading, loading = true)
                    !hasMore -> paginationAllLoadedView?.invoke() ?: ListViewStatus(locale.done)
                    failed || !autoPagination -> Box(Modifier.fillMaxWidth().clickable { fetch(reload = false) }) {
                        paginationWaitingView?.invoke() ?: ListViewStatus(locale.loading)
                    }
                }
            }
        }
    }

    Column(modifier.fillMaxSize().nestedScroll(connection)) {
        if (refreshing || pull > 0f) {
            ListViewStatus(
                when {
                    refreshing -> locale.refreshableTitleRefreshing
                    pull >= threshold -> locale.refreshableTitleRelease
                    else -> locale.refreshableTitlePull
                },
                loading = refreshing,
                arrow = if (pull >= threshold) "arrow-up" else "arrow-down",
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            val cells = GridCells.Fixed(numColumns.coerceAtLeast(1))
            if (horizontal) LazyHorizontalGrid(cells, Modifier.fillMaxSize(), grid, userScrollEnabled = scrollEnabled, content = content)
            else LazyVerticalGrid(cells, Modifier.fillMaxSize(), grid, userScrollEnabled = scrollEnabled, content = content)
            if (rows.isEmpty()) {
                Box(Modifier.align(Alignment.Center)) {
                    when {
                        !loadedOnce && !failed -> firstLoader?.invoke() ?: ActivityIndicator()
                        failed -> Box(Modifier.clickable { fetch(reload = true) }) { Text(locale.loading) }
                        loadedOnce && !refreshing -> emptyView?.invoke() ?: Text(locale.noData, Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ListViewStatus(text: String, loading: Boolean = false, arrow: String? = null) {
    Row(
        Modifier.fillMaxWidth().height(44.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) ActivityIndicator() else if (arrow != null) Icon(arrow, IconSize.Xs)
        Text(text, Modifier.padding(start = if (loading || arrow != null) 5.dp else 0.dp))
    }
}
