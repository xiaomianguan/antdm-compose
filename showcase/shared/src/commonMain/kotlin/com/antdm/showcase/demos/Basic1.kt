package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import kotlinx.coroutines.delay

@Composable
private fun PlaceHolder(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().background(Color.White).height(30.dp), contentAlignment = Alignment.Center) {
        Text("Block", style = TextStyle(color = Color(0xFFBBBBBB)))
    }
}

/** components/white-space/demo/basic.tsx */
@Composable
fun WhiteSpaceDemo() {
    Column {
        WhiteSpace(WhiteSpaceSize.Xs); PlaceHolder()
        WhiteSpace(WhiteSpaceSize.Sm); PlaceHolder()
        WhiteSpace(); PlaceHolder()
        WhiteSpace(WhiteSpaceSize.Lg); PlaceHolder()
        WhiteSpace(WhiteSpaceSize.Xl); PlaceHolder()
    }
}

/** components/wing-blank/demo/basic.tsx */
@Composable
fun WingBlankDemo() {
    Column {
        WhiteSpace()
        WingBlank { PlaceHolder() }
        WhiteSpace(WhiteSpaceSize.Lg)
        WingBlank(size = WingBlankSize.Md) { PlaceHolder() }
        WhiteSpace(WhiteSpaceSize.Lg)
        WingBlank(size = WingBlankSize.Sm) { PlaceHolder() }
    }
}

/** components/activity-indicator/demo/basic.tsx */
@Composable
fun ActivityIndicatorDemo() {
    var animating by remember { mutableStateOf(false) }
    LaunchedEffect(animating) {
        if (animating) { delay(2000); animating = false }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(top = 20.dp)) {
            @Composable
            fun row(label: String, content: @Composable () -> Unit) {
                WingBlank {
                    Flex {
                        Box(Modifier.flexItem()) { Text(label) }
                        Box(Modifier.flexItem()) { content() }
                    }
                }
            }
            row("Icon without text") { ActivityIndicator() }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            row("Icon with text") { ActivityIndicator(text = "Loading...") }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            row("Dark Background") {
                Box(Modifier.size(89.dp).background(Color(0xFF2B2F42)), contentAlignment = Alignment.Center) {
                    ActivityIndicator(color = Color.White)
                }
            }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            row("Large Size") { ActivityIndicator(size = IndicatorSize.Large) }
            WhiteSpace(WhiteSpaceSize.Xl, Modifier.background(Color.White))
            WingBlank { Button("Click to show Toast", onPress = { animating = !animating }, modifier = Modifier.fillMaxWidth()) }
        }
        ActivityIndicator(animating = animating, toast = true, size = IndicatorSize.Large, text = "Loading...")
    }
}
