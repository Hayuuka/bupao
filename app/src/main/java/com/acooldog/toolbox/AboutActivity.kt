package com.acooldog.toolbox

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.acooldog.toolbox.ui.AboutScreen
import com.acooldog.toolbox.ui.theme.PaodouTheme
import ui.feice.mochi.utils.mochiEnableEdgeToEdge

class AboutActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PaodouTheme {
                AboutScreen(
                    onBack = { finish() },
                    onOpenRepo = {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.about_repo_url))))
                    },
                )
            }
        }
    }
}