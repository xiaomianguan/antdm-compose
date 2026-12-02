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
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

enum class ResultStatus { Success, Waiting, Info, Warning, Error }

/** Outcome summary with an optional status, image, or custom content. */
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
    status: ResultStatus? = null,
) {
    val theme = AntTheme.current
    val lineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    Column(
        modifier.fillMaxWidth().background(theme.fillBase).padding(horizontal = 12.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (img != null || imgUrl != null || status != null) {
            Box(Modifier.padding(bottom = 20.dp).size(64.dp), contentAlignment = Alignment.Center) {
                when {
                    img != null -> img()
                    imgUrl != null -> NetworkImage(imgUrl, Modifier.size(52.dp))
                    status != null -> {
                        val (icon, tint) = when (status) {
                            ResultStatus.Success -> MobileIcon.CheckCircleFill to theme.brandPrimary
                            ResultStatus.Waiting -> MobileIcon.ClockCircleFill to theme.brandSuccess
                            ResultStatus.Info -> MobileIcon.InformationCircleFill to theme.brandPrimary
                            ResultStatus.Warning -> MobileIcon.ExclamationCircleFill to theme.brandWarning
                            ResultStatus.Error -> MobileIcon.CloseCircleFill to theme.brandError
                        }
                        LocalAntIcons.current.result[status]?.invoke() ?: Icon(icon, size = 52.sp, color = tint)
                    }
                }
            }
        }
        if (titleContent != null || !title.isNullOrEmpty()) {
            ProvideAntTextStyle(
                TextStyle(fontSize = 18.sp, lineHeight = 25.2.sp, color = theme.colorTextBase, textAlign = TextAlign.Center, lineHeightStyle = lineHeight),
            ) {
                titleContent?.invoke() ?: Text(title!!)
            }
        }
        if (messageContent != null || !message.isNullOrEmpty()) {
            Box(Modifier.padding(top = 8.dp)) {
                ProvideAntTextStyle(
                    TextStyle(fontSize = theme.fontSizeBase, lineHeight = theme.fontSizeBase * 1.4f, color = theme.colorTextCaption, textAlign = TextAlign.Center, lineHeightStyle = lineHeight),
                ) {
                    messageContent?.invoke() ?: Text(message!!)
                }
            }
        }
        if (!buttonText.isNullOrEmpty()) {
            Row(Modifier.fillMaxWidth().padding(top = theme.vSpacingLg).padding(horizontal = theme.hSpacingLg)) {
                Button(buttonText, onPress = onButtonClick, modifier = Modifier.weight(1f), type = buttonType)
            }
        }
    }
}
