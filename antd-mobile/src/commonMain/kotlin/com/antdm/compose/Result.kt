package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

/**
 * Port of RN `Result`. Provide either [imgUrl] (rendered 60×60) or a custom [img].
 * Only `primary`/`ghost` make sense for [buttonType], as upstream.
 */
@Composable
fun Result(
    modifier: Modifier = Modifier,
    imgUrl: String? = null,
    img: (@Composable () -> Unit)? = null,
    title: String? = null,
    titleContent: (@Composable () -> Unit)? = null,
    message: String? = null,
    messageContent: (@Composable () -> Unit)? = null,
    buttonText: String? = null,
    buttonType: ButtonType = ButtonType.Default,
    onButtonClick: () -> Unit = {},
) {
    val theme = AntTheme.current
    Column(
        modifier.fillMaxWidth().background(theme.fillBase).padding(vertical = theme.vSpacingXl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            img != null -> Box { img() }
            imgUrl != null -> NetworkImage(imgUrl, Modifier.size(60.dp))
        }
        if (titleContent != null || !title.isNullOrEmpty()) {
            Box(Modifier.padding(top = theme.vSpacingLg).padding(horizontal = theme.hSpacingLg)) {
                titleContent?.invoke() ?: Text(title!!, style = TextStyle(fontSize = 21.sp, color = theme.colorTextBase))
            }
        }
        if (messageContent != null || !message.isNullOrEmpty()) {
            Box(Modifier.padding(top = theme.vSpacingLg).padding(horizontal = theme.hSpacingLg)) {
                messageContent?.invoke()
                    ?: Text(message!!, style = TextStyle(fontSize = theme.fontSizeCaption, color = theme.colorTextCaption))
            }
        }
        if (!buttonText.isNullOrEmpty()) {
            Row(Modifier.fillMaxWidth().padding(top = theme.vSpacingLg).padding(horizontal = theme.hSpacingLg)) {
                Button(buttonText, onPress = onButtonClick, modifier = Modifier.weight(1f), type = buttonType)
            }
        }
    }
}
