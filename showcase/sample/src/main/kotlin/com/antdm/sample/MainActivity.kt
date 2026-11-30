package com.antdm.sample

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.antdm.showcase.AntSampleApp
import com.antdm.showcase.demos.LocalNativeAlert

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        setContent {
            CompositionLocalProvider(LocalNativeAlert provides { message ->
                AlertDialog.Builder(this).setMessage(message).setPositiveButton("OK", null).show()
            }) {
                AntSampleApp()
            }
        }
    }
}
