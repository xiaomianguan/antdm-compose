package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ModalDemo() {
    val scope = rememberCoroutineScope()
    var declared by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(vertical = true, block = true) {
                Button("最简单的弹窗", block = true, onPress = {
                    scope.launch { Modal.awaitAlert { ModalMessage(QuietPoem) } }
                })
                Button("点击遮罩关闭", block = true, onPress = {
                    scope.launch { Modal.awaitAlert(maskClosable = true) { ModalMessage("点击遮罩关闭") } }
                })
                Button("显示关闭图标", block = true, onPress = {
                    scope.launch {
                        Modal.awaitAlert(title = "带关闭图标的弹窗", closable = true) {
                            ModalMessage("右上角有个关闭的小图标，点击它也可以关闭弹窗")
                        }
                    }
                })
            }
        }
        WebExampleBlock("操作按钮") {
            Space(vertical = true, block = true) {
                Button("自定义按钮", block = true, onPress = {
                    Modal.show(
                        footer = listOf(ModalAction("在线阅读", primary = true), ModalAction("下载文件"), ModalAction("分享")),
                        closeOnAction = true,
                    ) { ModalMessage("人在天边月上明，风初紧，吹入画帘旌") }
                })
                ModalDescription("如果你想完全自由地控制按钮区域，那么可以通过 actions 参数来自定义操作按钮")
                Divider()
                Button("异步操作执行成功", block = true, onPress = {
                    scope.launch { showApplicationConfirmation(true) }
                })
                Button("异步操作执行失败", block = true, onPress = {
                    scope.launch { showApplicationConfirmation(false) }
                })
                ModalDescription("onAction、onConfirm、onCancel、onClick 这些事件函数都支持返回一个 Promise，通过这种方式，可以让按钮在执行异步操作的时候变为加载状态")
                Button("无操作按钮", block = true, onPress = {
                    Modal.show(maskClosable = true) { ModalMessage("点击遮罩关闭") }
                })
                ModalDescription("当你不设置操作按钮时，可以把 Modal 当作一个普通的弹层来使用")
            }
        }
        WebExampleBlock("内容区域") {
            Space(vertical = true, block = true) {
                Button("自定义内容区域", block = true, onPress = {
                    scope.launch {
                        Modal.awaitAlert(
                            title = "注意",
                            header = { Icon(MobileIcon.ExclamationCircleFill, size = 64.sp, color = AntTheme.current.brandWarning) },
                        ) {
                            Column {
                                Text(PhotoGuidance)
                                Text(buildAnnotatedString {
                                    append("详情说明请查阅")
                                    withStyle(SpanStyle(color = AntTheme.current.brandPrimary)) { append("操作指引") }
                                })
                            }
                        }
                    }
                })
                Button("有标题和图片", block = true, onPress = {
                    scope.launch {
                        Modal.awaitAlert(title = "手持工牌照示例", image = {
                            Image(
                                "https://gw.alipayobjects.com/mdn/rms_efa86a/afts/img/A*SE7kRojatZ0AAAAAAAAAAAAAARQnAQ",
                                Modifier.fillMaxWidth().aspectRatio(0.75f),
                                contentDescription = "modal header image",
                            )
                        }) { ModalMessage(PhotoGuidance) }
                    }
                })
                Button("超长文本", block = true, onPress = {
                    scope.launch { Modal.confirm(title = "提示") { Text(LongModalText) } }
                })
            }
        }
        WebExampleBlock("获取点击结果") {
            Space(vertical = true, block = true) {
                Button("等待 alert 完成", block = true, onPress = {
                    scope.launch {
                        Modal.awaitAlert { ModalMessage(QuietPoem) }
                        Toast.show(ToastOptions("已关闭", position = ToastPosition.Bottom))
                    }
                })
                ModalDescription("alert 和 confirm 方法都会返回一个 Promise，你可以通过这个 Promise 实现等待弹窗关闭")
                Divider()
                Button("等待 confirm 完成", block = true, onPress = {
                    scope.launch {
                        val accepted = Modal.confirm { ModalMessage(QuietPoem) }
                        Toast.show(ToastOptions(if (accepted) "点击了确认" else "点击了取消", position = ToastPosition.Bottom))
                    }
                })
                ModalDescription("confirm 返回的是 Promise<boolean> 你可以通过这个 boolean 来判断用户是点击的确认还是取消")
            }
        }
        WebExampleBlock("声明式") {
            Space(vertical = true, block = true) {
                Button("显示弹窗", block = true, onPress = { declared = true })
                ModalDescription("你可以手动控制 visible 状态")
            }
        }
    }
    Modal(
        visible = declared,
        onClose = { declared = false },
        closeOnAction = true,
        footer = listOf(ModalAction("我知道了")),
    ) { ModalMessage(QuietPoem) }
}

@Composable
private fun ModalMessage(message: String) {
    AutoCenter(Modifier.fillMaxWidth()) { Text(message) }
}

@Composable
private fun ModalDescription(description: String) {
    Text(description, style = TextStyle(color = AntTheme.current.colorTextCaption))
}

private suspend fun showApplicationConfirmation(succeeds: Boolean) {
    Modal.confirm(onConfirm = {
        delay(3000)
        Toast.show(ToastOptions(
            if (succeeds) "提交成功" else "提交失败",
            iconType = if (succeeds) ToastType.Success else ToastType.Fail,
            position = ToastPosition.Bottom,
        ))
        succeeds
    }) { ModalMessage("是否提交申请") }
}

private const val QuietPoem = "人在天边月上明"
private const val PhotoGuidance = "请用手机拍摄手持工牌照，注意保持照片清晰"
private val LongModalText = List(7) {
    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Nunc commodo commodo erat, at aliquam arcu viverra in. " +
        "Suspendisse potenti. Vestibulum ante ipsum primis in faucibus orci luctus et ultrices posuere cubilia curae. " +
        "Phasellus mattis sem quis mi vestibulum, quis convallis libero feugiat."
}.joinToString("\n\n")
