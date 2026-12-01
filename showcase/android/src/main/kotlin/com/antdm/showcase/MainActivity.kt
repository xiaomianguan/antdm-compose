package com.antdm.showcase

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.antdm.showcase.demos.LocalNativeAlert

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        val deepLink = intent?.data?.host
        setContent {
            CompositionLocalProvider(
                LocalNativeAlert provides { msg ->
                    android.app.AlertDialog.Builder(this).setTitle("Alert").setMessage(msg)
                        .setPositiveButton("OK", null).show()
                },
            ) { ShowcaseApp(initial = deepLink) }
        }
    }
}
