package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

data class FooterLink(val text: String, val href: String? = null, val onClick: (() -> Unit)? = null) {
    constructor(text: String, onClick: () -> Unit) : this(text, null, onClick)
}
data class FooterChip(
    val text: String,
    val onClick: (() -> Unit)? = null,
    val linked: Boolean = onClick != null,
    val content: (@Composable () -> Unit)? = null,
)

/** Centered closing content, links and optional chips. */
@Composable
fun Footer(
    modifier: Modifier = Modifier,
    label: String? = null,
    links: kotlin.collections.List<FooterLink> = emptyList(),
    chips: kotlin.collections.List<FooterChip> = emptyList(),
    labelContent: (@Composable () -> Unit)? = null,
    backgroundColor: Color = AntTheme.current.fillBase,
    onLinkClick: ((FooterLink, Int) -> Unit)? = null,
    onChipClick: ((FooterChip, Int) -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val uriHandler = LocalUriHandler.current
    val lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    val baseStyle = TextStyle(fontSize = theme.fontSizeBase, lineHeightStyle = lineHeightStyle)
    Column(modifier.fillMaxWidth().background(backgroundColor), horizontalAlignment = Alignment.CenterHorizontally) {
        if (!label.isNullOrEmpty() || labelContent != null) {
            Divider(
                modifier = Modifier.padding(vertical = 16.dp),
                content = label,
                contentSlot = labelContent,
                contentStyle = baseStyle.copy(fontSize = 14.sp, lineHeight = 20.sp, color = theme.colorIconBase),
            )
        }
        if (links.isNotEmpty()) {
            Row(
                Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                links.forEachIndexed { index, link ->
                    if (index != 0) Divider(Modifier.padding(horizontal = 16.dp).height(11.7.dp), orientation = DividerOrientation.Vertical)
                    val action = when {
                        onLinkClick != null -> ({ onLinkClick(link, index) })
                        link.onClick != null -> link.onClick
                        link.href != null -> ({ uriHandler.openUri(link.href) })
                        else -> null
                    }
                    Text(
                        link.text,
                        if (action == null) Modifier else Modifier.clickable(role = Role.Button, onClick = action),
                        style = baseStyle.copy(color = theme.brandPrimary, lineHeight = 19.sp),
                        maxLines = 1,
                    )
                }
            }
        }
        if (content != null) Box(Modifier.padding(vertical = 8.dp)) {
            ProvideAntTextStyle(baseStyle.copy(color = theme.colorIconBase, lineHeight = 15.sp), content)
        }
        if (chips.isNotEmpty()) {
            Space(Modifier.padding(vertical = 8.dp), horizontalGap = 20.dp) {
                chips.forEachIndexed { index, chip ->
                    val action = when {
                        !chip.linked -> null
                        onChipClick != null -> ({ onChipClick(chip, index) })
                        else -> chip.onClick
                    }
                    Box(
                        Modifier.then(if (action == null) Modifier else Modifier.clickable(role = Role.Button, onClick = action))
                            .background(if (chip.linked) theme.fillSelection else theme.fillGrey, RoundedCornerShape(100.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        ProvideAntTextStyle(
                            baseStyle.copy(
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = if (chip.linked) theme.brandPrimary else theme.colorTextCaption,
                            ),
                        ) {
                            if (chip.content != null) chip.content() else Text(chip.text, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
