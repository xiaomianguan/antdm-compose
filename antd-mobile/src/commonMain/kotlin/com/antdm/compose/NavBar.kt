package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/** Ant Design Mobile's centered top bar. Place it above the scrolling content to pin it. */
@Composable
fun NavBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backgroundColor: Color = AntTheme.current.fillBase,
    safeArea: Boolean = false,
    onBack: (() -> Unit)? = null,
    backLabel: String? = null,
    left: (@Composable () -> Unit)? = null,
    right: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    Column(
        modifier.fillMaxWidth().background(backgroundColor)
            .then(if (safeArea) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 45.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Row(
                        Modifier.heightIn(min = 45.dp)
                            .clickable(role = Role.Button, onClickLabel = "Back", onClick = onBack),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon("left", size = 24.sp, color = theme.colorTextBase)
                        backLabel?.let { Text(it, Modifier.padding(start = 4.dp), maxLines = 1) }
                    }
                }
                left?.invoke()
            }
            Column(
                Modifier.weight(3f).padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    title, Modifier.semantics { heading() },
                    style = TextStyle(color = theme.colorTextBase, fontSize = 18.sp, textAlign = TextAlign.Center),
                    maxLines = 1,
                )
                subtitle?.let {
                    Text(it, style = TextStyle(color = theme.colorTextCaption, fontSize = theme.fontSizeCaptionSm), maxLines = 1)
                }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { right?.invoke() }
        }
    }
}
