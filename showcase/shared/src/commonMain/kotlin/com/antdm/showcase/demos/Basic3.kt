package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.antdm.compose.*

private val gridData = List(9) { GridItem(icon = "https://os.alipayobjects.com/rmsportal/IptWdCkrtkAUfjE.png", text = "Name$it") }

/** components/grid/demo/basic.tsx */
@Composable
fun GridDemo() {
    val alert = LocalNativeAlert.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Box(Modifier.padding(10.dp)) { Text("Simple") }
        Box(Modifier.padding(10.dp)) { Grid(gridData, hasLine = false) }
        Box(Modifier.padding(10.dp)) { Text("Carousel") }
        Grid(
            gridData,
            columnNum = 3,
            isCarousel = true,
            carouselModifier = Modifier.fillMaxWidth().height(320.dp),
            onPress = { _, index -> alert("$index") },
        )
        Box(Modifier.padding(10.dp)) { Text("Custom GridCell Style") }
        Grid(gridData, columnNum = 3, itemHeight = 150.dp, itemBackground = Color(0xFFFFFF00))
    }
}

/** components/carousel/demo/basic.tsx */
@Composable
fun CarouselDemo() {
    var autoplay by remember { mutableStateOf(true) }
    val horizontal = rememberCarouselState(selectedIndex = 2)
    val colors = listOf(Color.Red, Color.Blue, Color.Yellow, Color(0xFF00FFFF), Color(0xFFFF00FF))
    @Composable
    fun page(i: Int) = Box(Modifier.fillMaxSize().background(colors[i]), contentAlignment = Alignment.Center) {
        Text("Carousel ${i + 1}")
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 30.dp)) {
        Column(Modifier.padding(horizontal = 15.dp)) {
            Text("horizontal")
            Carousel(
                5,
                Modifier.background(Color.White).fillMaxWidth().height(150.dp),
                state = horizontal,
                autoplay = true,
                infinite = true,
                afterChange = { println("horizontal change to $it") },
            ) { page(it) }
            Button("Go to 0", onPress = { horizontal.goTo(0) }, modifier = Modifier.fillMaxWidth())
        }
        Column(Modifier.padding(horizontal = 15.dp)) {
            Text("vertical")
            Carousel(
                5,
                Modifier.background(Color.White).fillMaxWidth().height(150.dp),
                state = rememberCarouselState(selectedIndex = 1),
                autoplay = autoplay,
                infinite = true,
                vertical = true,
                afterChange = { println("vertical change to $it") },
            ) { page(it) }
            Button("Toggle autoplay $autoplay", onPress = { autoplay = !autoplay }, modifier = Modifier.fillMaxWidth())
        }
    }
}
