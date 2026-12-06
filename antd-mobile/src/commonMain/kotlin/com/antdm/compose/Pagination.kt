package com.antdm.compose

import com.antdm.compose.theme.AntPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.PaginationLocale
import com.antdm.compose.theme.AntTheme

enum class PaginationMode { Button, Number, Pointer }

/** One-based pagination with optional controlled [current] and localized navigation labels. */
@Composable
fun Pagination(
    total: Int,
    modifier: Modifier = Modifier,
    current: Int? = null,
    defaultCurrent: Int = 1,
    simple: Boolean = false,
    mode: PaginationMode = PaginationMode.Button,
    locale: PaginationLocale = AntLocale.current.pagination,
    indicatorModifier: Modifier = Modifier,
    onChange: (Int) -> Unit = {},
) {
    val theme = AntTheme.current
    var localPage by rememberSaveable { mutableIntStateOf(defaultCurrent) }
    val page = current ?: localPage
    fun select(next: Int) {
        if (current == null) localPage = next
        onChange(next)
    }

    when (mode) {
        PaginationMode.Button -> Row(
            modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(theme.hSpacingSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(locale.prevText, onPress = { select(page - 1) }, modifier = Modifier.weight(1f), disabled = page <= 1)
            if (simple) Spacer(Modifier.weight(1f)) else PageNumber(page, total, Modifier.weight(1f))
            Button(locale.nextText, onPress = { select(page + 1) }, modifier = Modifier.weight(1f), disabled = page >= total)
        }
        PaginationMode.Number -> PageNumber(page, total, modifier.fillMaxWidth())
        PaginationMode.Pointer -> Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(indicatorModifier) {
                repeat(total.coerceAtLeast(0)) { index ->
                    Box(
                        Modifier.padding(horizontal = theme.hSpacingSm / 2, vertical = theme.vSpacingSm / 2)
                            .size(8.dp)
                            .background(if (index + 1 == page) AntPalette.gray[6] else theme.colorIconBase, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun PageNumber(page: Int, total: Int, modifier: Modifier) {
    val theme = AntTheme.current
    Row(modifier, horizontalArrangement = Arrangement.Center) {
        Text(page.toString(), style = TextStyle(color = theme.colorLink, fontSize = 18.sp))
        Text("/$total", style = TextStyle(color = theme.colorTextBase, fontSize = 18.sp))
    }
}
