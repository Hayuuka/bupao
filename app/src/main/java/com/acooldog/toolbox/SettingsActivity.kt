package com.acooldog.toolbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.acooldog.toolbox.ui.SettingsScreen
import com.acooldog.toolbox.ui.theme.PaodouTheme

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PaodouTheme {
                SettingsScreen(onBack = { finish() })
            }
        }
    }
}