package com.antdm.showcase.demos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.antdm.compose.LocalAntTextMaxLines
import com.antdm.compose.LocalAntTextStyle
import com.antdm.compose.Text

/** A bare RN `<Text>` that ignores contextual component text styles. */
@Composable
fun PlainText(text: String, modifier: Modifier = Modifier, style: TextStyle = TextStyle.Default) {
    CompositionLocalProvider(LocalAntTextStyle provides TextStyle.Default, LocalAntTextMaxLines provides Int.MAX_VALUE) {
        Text(text, modifier, style)
    }
}
