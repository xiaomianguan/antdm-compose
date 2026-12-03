package com.antdm.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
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

data class ResultDetail(val label: String, val value: String, val bold: Boolean = false)

data class ResultPageStyle(
    val headerColor: Color? = null,
    val icon: (@Composable () -> Unit)? = null,
    val title: (@Composable () -> Unit)? = null,
    val description: (@Composable () -> Unit)? = null,
)

/** Full-page result with an optional receipt, content and fixed actions. */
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
) = ResultPage(title, modifier, status, description, details, primaryAction, secondaryAction, ResultPageStyle(), content)

@Composable
fun ResultPage(
    title: String,
    modifier: Modifier = Modifier,
    status: ResultStatus = ResultStatus.Success,
    description: String? = null,
    details: kotlin.collections.List<ResultDetail> = emptyList(),
    primaryAction: FooterLink? = null,
    secondaryAction: FooterLink? = null,
    style: ResultPageStyle,
    content: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val uriHandler = LocalUriHandler.current
    var expanded by remember { mutableStateOf(false) }
    var headerHeight by remember { mutableIntStateOf(0) }
    val tint = style.headerColor ?: theme.brandPrimary
    val defaultIcon = when (status) {
        ResultStatus.Success -> MobileIcon.CheckCircleFill
        ResultStatus.Waiting -> MobileIcon.ClockCircleFill
        ResultStatus.Info -> MobileIcon.InformationCircleFill
        ResultStatus.Warning -> MobileIcon.ExclamationCircleFill
        ResultStatus.Error -> MobileIcon.CloseCircleFill
    }
    val lineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    Column(modifier.fillMaxSize().background(theme.fillGrey)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).drawBehind {
                if (headerHeight > 0) clipRect {
                    val radius = size.width * 2.2f
                    val bottom = headerHeight + 54.dp.toPx() + size.width * 0.01f
                    drawCircle(tint, radius, Offset(size.width / 2f, bottom - radius))
                }
            },
        ) {
            Column(
                Modifier.fillMaxWidth().onSizeChanged { headerHeight = it.height }
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.padding(bottom = 8.dp).size(36.dp), contentAlignment = Alignment.Center) {
                    if (style.icon != null) style.icon.invoke()
                    else (LocalAntIcons.current.result[status])?.invoke() ?: Icon(defaultIcon, size = 32.sp, color = Color.White)
                }
                ProvideAntTextStyle(
                    TextStyle(fontSize = 18.sp, color = Color.White, textAlign = TextAlign.Center,
                        lineHeight = 25.2.sp, lineHeightStyle = lineHeight),
                ) {
                    if (style.title != null) style.title.invoke() else Text(title)
                }
                if (style.description != null || !description.isNullOrEmpty()) {
                    Box(Modifier.padding(top = 8.dp, bottom = 24.dp)) {
                        ProvideAntTextStyle(
                            TextStyle(fontSize = 14.sp, color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center, lineHeight = 19.6.sp, lineHeightStyle = lineHeight),
                        ) {
                            if (style.description != null) style.description.invoke() else Text(description.orEmpty())
                        }
                    }
                }
                val visibleDetails = if (expanded) details else details.take(3)
                visibleDetails.forEach {
                    val detailStyle = TextStyle(fontSize = 14.sp, color = Color.White,
                        fontWeight = if (it.bold) FontWeight.SemiBold else FontWeight.Normal)
                    Row(Modifier.fillMaxWidth().padding(bottom = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(it.label, style = detailStyle)
                        Text(it.value, style = detailStyle)
                    }
                }
                if (details.size > 3) {
                    Box(
                        Modifier.fillMaxWidth().semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
                            .clickable(role = Role.Button, onClickLabel = if (expanded) "Collapse details" else "Expand details") { expanded = !expanded },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(if (expanded) MobileIcon.UpOutline else MobileIcon.DownOutline,
                            Modifier.padding(bottom = 5.dp), size = 14.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
            if (content != null) Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)) {
                content()
            }
            Spacer(Modifier.height(54.dp))
        }
        if (primaryAction != null || secondaryAction != null) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            ) {
                if (secondaryAction == null || primaryAction == null) Spacer(Modifier.weight(0.5f))
                secondaryAction?.let {
                    Button(it.text, modifier = Modifier.weight(1f), size = ButtonSize.Large,
                        onPress = { it.onClick?.invoke() ?: it.href?.let(uriHandler::openUri) })
                }
                primaryAction?.let {
                    Button(it.text, modifier = Modifier.weight(1f), type = ButtonType.Primary, size = ButtonSize.Large,
                        onPress = { it.onClick?.invoke() ?: it.href?.let(uriHandler::openUri) })
                }
                if (primaryAction == null || secondaryAction == null) Spacer(Modifier.weight(0.5f))
            }
        }
    }
}

@Composable
fun ResultPageCard(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    Box(modifier.fillMaxWidth().background(AntTheme.current.fillBase, RoundedCornerShape(8.dp)), content = content)
}
