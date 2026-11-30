import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.antdm.showcase.ShowcaseApp

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "AntD Mobile Compose", state = rememberWindowState(width = 412.dp, height = 900.dp)) {
        ShowcaseApp()
    }
}
