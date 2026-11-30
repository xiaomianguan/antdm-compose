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
) {
    val theme = AntTheme.current
    Column(
        modifier.fillMaxWidth().background(backgroundColor)
            .then(if (safeArea) Modifier.statusBarsPadding() else Modifier),
    ) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = theme.listItemHeight)
                .padding(horizontal = theme.hSpacingMd),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = theme.listItemHeight, vertical = theme.vSpacingSm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    title, Modifier.semantics { heading() },
                    style = TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeHeading, textAlign = TextAlign.Center),
                    maxLines = 1,
                )
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = TextStyle(color = theme.colorTextCaption, fontSize = theme.fontSizeCaptionSm, textAlign = TextAlign.Center),
                    )
                }
            }
            if (onBack != null) {
                Row(
                    Modifier.align(Alignment.CenterStart).heightIn(min = theme.listItemHeight)
                        .clickable(role = Role.Button, onClickLabel = "Back", onClick = onBack)
                        .padding(horizontal = theme.hSpacingMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon("left", color = theme.colorTextBase)
                }
            }
        }
    }
}
