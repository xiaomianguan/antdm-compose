package com.antdm.showcase.demos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import kotlinx.coroutines.delay

private enum class ExampleModal { Standard, FullScreen, Popup }

@Composable
fun ModalDemo() {
    var shown by remember { mutableStateOf<ExampleModal?>(null) }
    var native by remember { mutableStateOf(false) }
    val type = if (native) ModalType.Native else ModalType.Portal
    val close: () -> Unit = { shown = null }
    val operations = listOf(ModalAction("标为未读"), ModalAction("置顶聊天"))
    val buttons: kotlin.collections.List<Pair<String, () -> Unit>> = listOf(
        "showModal" to { shown = ExampleModal.Standard },
        "transparent:false" to { shown = ExampleModal.FullScreen },
        "popup" to { shown = ExampleModal.Popup },
        "Modal.alert" to { Modal.alert("Title", "alert content", listOf(ModalAction("Cancel"), ModalAction("OK"))) },
        "Modal.alert (promise)" to {
            Modal.alert("Title", "promise button", listOf(
                ModalAction("Cancel") { Toast.info("onPress promise resolve", 1.0); delay(1000); true },
                ModalAction("Hold on") { Toast.info("onPress promise reject", 1.0); delay(1000); false },
            ))
        },
        "Modal.opertation" to { Modal.operation(operations) },
        "Modal.opertation (onBackHandler)" to { Modal.operation(operations) { println("返回键点击"); false } },
        "Modal.prompt (default)" to {
            Modal.prompt("Name", "name message", placeholders = listOf("please input name")) { _, _ -> true }
        },
        "Modal.prompt (login-password)" to {
            Modal.prompt("Login", "Pleas input login information", ModalPromptType.LoginPassword,
                placeholders = listOf("Please input name", "Please input password"),
            ) { _, _ -> true }
        },
        "Modal.prompt (secure-text)" to {
            Modal.prompt("Input password", "password message", ModalPromptType.SecureText, defaultValue = "defaultValue") { _, _ -> true }
        },
    )
    Column(Modifier.padding(top = 20.dp).verticalScroll(rememberScrollState())) {
        List {
            ListItem(extra = { Switch(checked = native, onChange = { native = it }, checkedChildren = { Text("modal") },
                unCheckedChildren = { Text("portal") }) }
            ) {
                Column {
                    Text("切换modalType")
                    Brief("`modalType='modal'`时将调用原生Modal")
                }
            }
        }
        WingBlank {
            buttons.forEachIndexed { index, (text, action) ->
                if (index != 0) WhiteSpace()
                Button(text, onPress = action)
            }
        }
    }
    Modal(
        shown == ExampleModal.Standard, close, title = "Title", closable = true, maskClosable = true,
        modalType = type, footer = listOf(ModalAction("Cancel"), ModalAction("Ok")),
    ) {
        Column {
            ModalDemoContent(Modifier.padding(vertical = 20.dp))
            Button("close modal", onPress = close, type = ButtonType.Primary)
        }
    }
    Modal(
        shown == ExampleModal.FullScreen, close, transparent = false, modalType = type, animation = ModalAnimation.SlideUp,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            ModalDemoContent(Modifier.padding(vertical = 220.dp))
            Button(
                if (native) "Hello Toast not works when modalType='portal'" else "Hello Toast in Modal now works",
                onPress = { Toast.info("Hello Toast in Modal now works") },
                type = ButtonType.Primary,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            Button("close modal", onPress = close, type = ButtonType.Primary)
        }
    }
    Modal(shown == ExampleModal.Popup, close, popup = true, modalType = type, animation = ModalAnimation.SlideUp) {
        Column {
            ModalDemoContent(Modifier.padding(20.dp))
            Button("close modal", onPress = close, type = ButtonType.Primary)
        }
    }
}

@Composable
private fun ModalDemoContent(modifier: Modifier) {
    Column(modifier) {
        repeat(2) { Text("Content...", Modifier.fillMaxWidth(), style = TextStyle(textAlign = TextAlign.Center)) }
    }
}
