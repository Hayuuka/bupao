package com.acooldog.toolbox

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ui.feice.mochi.utils.mochiEnableEdgeToEdge
import com.acooldog.toolbox.ui.SettingsScreen
import com.acooldog.toolbox.ui.theme.PaodouTheme

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PaodouTheme {
                SettingsScreen(
                    onBack = { finish() },
                    onOpenAbout = { startActivity(Intent(this, AboutActivity::class.java)) },
                )
            }
        }
    }
}