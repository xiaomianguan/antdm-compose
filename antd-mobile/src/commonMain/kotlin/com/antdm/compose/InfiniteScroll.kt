package com.antdm.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException

@Stable
class InfiniteScrollState internal constructor() {
    internal var failed by mutableStateOf(false)
    internal var attempt by mutableIntStateOf(0)

    fun retry() {
        if (failed) {
            failed = false
            attempt++
        }
    }
}

/** Keep this next to the list so requests survive when the footer scrolls out of view. */
@Composable
fun rememberInfiniteScrollState(
    listState: LazyListState,
    hasMore: Boolean,
    threshold: Int = 1,
    resetKey: Any? = null,
    loadMore: suspend () -> Unit,
): InfiniteScrollState {
    val progress = remember(listState, resetKey) { InfiniteScrollState() }
    val latestLoad by rememberUpdatedState(loadMore)
    val more by rememberUpdatedState(hasMore)
    val distance by rememberUpdatedState(threshold.coerceAtLeast(0))
    LaunchedEffect(listState, progress) {
        var lastRequest: Pair<Int, Int>? = null
        snapshotFlow {
            val layout = listState.layoutInfo
            val count = layout.totalItemsCount
            val last = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
            if (more && !progress.failed && last >= 0 && last >= count - 1 - distance) {
                count to progress.attempt
            } else null
        }.collect { request ->
            if (request != null && request != lastRequest) {
                lastRequest = request
                try {
                    latestLoad()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    progress.failed = true
                }
            }
        }
    }
    return progress
}

/** Renders loading, retry or completion at the end of the list. */
@Composable
fun InfiniteScroll(
    progress: InfiniteScrollState,
    hasMore: Boolean,
    modifier: Modifier = Modifier,
    retryText: String = "Retry",
    loading: @Composable () -> Unit = { DotLoading() },
    finished: @Composable () -> Unit = {},
) {
    Box(modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
        when {
            !hasMore -> finished()
            progress.failed -> Button(retryText, size = ButtonSize.Small, onPress = progress::retry)
            else -> loading()
        }
    }
}

/** Convenience for a list footer whose paging work may be canceled when it leaves composition. */
@Composable
fun InfiniteScroll(
    state: LazyListState,
    hasMore: Boolean,
    loadMore: suspend () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Int = 1,
    finished: @Composable () -> Unit = {},
) {
    val progress = rememberInfiniteScrollState(state, hasMore, threshold, loadMore = loadMore)
    InfiniteScroll(progress, hasMore, modifier, finished = finished)
}
