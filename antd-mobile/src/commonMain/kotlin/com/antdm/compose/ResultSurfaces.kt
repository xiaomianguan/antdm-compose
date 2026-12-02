package com.antdm.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.resources.Res
import com.antdm.compose.resources.error_block_busy
import com.antdm.compose.resources.error_block_default
import com.antdm.compose.resources.error_block_disconnected
import com.antdm.compose.resources.error_block_empty
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.locale.AntLocale
import org.jetbrains.compose.resources.painterResource

enum class ErrorBlockStatus(val title: String) {
    Default("Something went wrong"),
    Disconnected("No network connection"),
    Empty("No data"),
    Busy("The system is busy"),
}

@Composable
fun ErrorBlock(
    modifier: Modifier = Modifier,
    status: ErrorBlockStatus = ErrorBlockStatus.Default,
    title: String? = AntLocale.current.errorBlock[status].title,
    description: String? = AntLocale.current.errorBlock[status].description,
    fullPage: Boolean = false,
    image: (@Composable () -> Unit)? = null,
    imageHeight: Dp = if (fullPage) 200.dp else 100.dp,
    imageWidth: Dp = Dp.Unspecified,
    titleContent: (@Composable () -> Unit)? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    BoxWithConstraints(modifier.fillMaxWidth().then(if (fullPage) Modifier.fillMaxHeight() else Modifier)) {
        val topInset = if (fullPage && maxHeight != Dp.Infinity) {
            (maxHeight / 2 - imageHeight).coerceAtLeast(0.dp)
        } else 0.dp
        Column(
            Modifier.fillMaxWidth()
                .then(if (fullPage) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(top = topInset),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val artwork = Modifier.height(imageHeight)
                .then(if (imageWidth != Dp.Unspecified) Modifier.width(imageWidth) else Modifier)
            if (image != null) Box(artwork, contentAlignment = Alignment.Center) { image() }
            else Image(
                painterResource(when (status) {
                    ErrorBlockStatus.Default -> Res.drawable.error_block_default
                    ErrorBlockStatus.Disconnected -> Res.drawable.error_block_disconnected
                    ErrorBlockStatus.Empty -> Res.drawable.error_block_empty
                    ErrorBlockStatus.Busy -> Res.drawable.error_block_busy
                }),
                contentDescription = null,
                modifier = artwork,
            )
            if (title != null || titleContent != null || description != null || descriptionContent != null) {
                Column(
                    Modifier.padding(top = if (fullPage) 20.dp else 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (title != null || titleContent != null) {
                        ProvideAntTextStyle(
                            TextStyle(
                                fontSize = if (fullPage) 20.sp else 15.sp,
                                color = if (fullPage) theme.colorTextBase else theme.colorTextCaption,
                                textAlign = TextAlign.Center,
                            ),
                        ) { if (titleContent != null) titleContent() else Text(title.orEmpty()) }
                    }
                    if (description != null || descriptionContent != null) {
                        Box(Modifier.padding(top = 8.dp)) {
                            ProvideAntTextStyle(
                                TextStyle(
                                    fontSize = if (fullPage) 13.sp else 12.sp,
                                    color = theme.colorTextCaption,
                                    textAlign = TextAlign.Center,
                                    lineHeight = if (fullPage) 18.2.sp else 16.8.sp,
                                ),
                            ) { if (descriptionContent != null) descriptionContent() else Text(description.orEmpty()) }
                        }
                    }
                }
            }
            if (content != null) Box(Modifier.padding(top = 12.dp)) { content() }
        }
    }
}

data class ResultDetail(val label: String, val value: String)

/** Full-page result with a colored header, optional receipt details and actions. */
@Composable
fun ResultPage(
    title: String,
    modifier: Modifier = Modifier,
    status: ResultStatus = ResultStatus.Success,
    description: String? = null,
    details: kotlin.collections.List<ResultDetail> = emptyList(),
    primaryAction: FooterLink? = null,
    secondaryAction: FooterLink? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val uriHandler = LocalUriHandler.current
    val (icon, tint) = when (status) {
        ResultStatus.Success -> MobileIcon.CheckCircleFill to theme.brandPrimary
        ResultStatus.Waiting -> MobileIcon.ClockCircleFill to theme.brandSuccess
        ResultStatus.Info -> MobileIcon.InformationCircleFill to theme.brandPrimary
        ResultStatus.Warning -> MobileIcon.ExclamationCircleFill to theme.brandWarning
        ResultStatus.Error -> MobileIcon.CloseCircleFill to theme.brandError
    }
    Column(modifier.fillMaxSize().background(theme.fillBody).verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().background(tint).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, size = 32.sp, color = Color.White)
            Text(title, Modifier.padding(top = 8.dp), style = TextStyle(fontSize = 18.sp, color = Color.White, textAlign = TextAlign.Center))
            description?.let {
                Text(it, Modifier.padding(top = 8.dp), style = TextStyle(fontSize = 14.sp, color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center))
            }
            if (details.isNotEmpty()) Spacer(Modifier.height(24.dp))
            details.forEach {
                Row(Modifier.fillMaxWidth().padding(bottom = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(it.label, style = TextStyle(color = Color.White))
                    Text(it.value, style = TextStyle(color = Color.White))
                }
            }
        }
        if (content != null || primaryAction != null || secondaryAction != null) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content?.invoke()
                primaryAction?.let { Button(it.text, block = true, type = ButtonType.Primary, onPress = { it.onClick?.invoke() ?: it.href?.let(uriHandler::openUri) }) }
                secondaryAction?.let { Button(it.text, block = true, onPress = { it.onClick?.invoke() ?: it.href?.let(uriHandler::openUri) }) }
            }
        }
    }
}
