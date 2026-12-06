package com.acooldog.toolbox

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ui.feice.mochi.utils.mochiEnableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.acooldog.toolbox.route.domain.model.RouteDefinition
import com.acooldog.toolbox.route.presentation.RouteListViewModel
import com.acooldog.toolbox.ui.RouteLibraryScreen
import com.acooldog.toolbox.ui.theme.PaodouTheme
import com.acooldog.toolbox.utils.GoUtils
import com.acooldog.toolbox.utils.ShareUtils

class RouteActivity : ComponentActivity() {
    private val viewModel: RouteListViewModel by viewModels()
    private var deleteTarget by mutableStateOf<RouteDefinition?>(null)

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importRoute(uri)
    }

    private val batchImportLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.importRoutes(uris)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PaodouTheme {
                RouteLibraryScreen(
                    viewModel = viewModel,
                    deleteTarget = deleteTarget,
                    onBack = { finish() },
                    onImport = { importLauncher.launch(arrayOf("*/*")) },
                    onBatchImport = { batchImportLauncher.launch(arrayOf("*/*")) },
                    onCreate = { startActivity(Intent(this, RouteCreateActivity::class.java)) },
                    onRun = { route ->
                        startActivity(
                            Intent(this, RouteRunActivity::class.java)
                                .putExtra(RouteRunActivity.EXTRA_ROUTE_ID, route.id)
                        )
                    },
                    onEdit = { route ->
                        startActivity(
                            Intent(this, RouteCreateActivity::class.java)
                                .putExtra(RouteCreateActivity.EXTRA_EDIT_ROUTE_ID, route.id)
                        )
                    },
                    onShare = { route ->
                        try {
                            ShareUtils.shareFile(this, route.file, route.name)
                        } catch (exception: RuntimeException) {
                            GoUtils.DisplayToast(this, getString(R.string.route_export_failed))
                        }
                    },
                    onRequestDelete = { deleteTarget = it },
                    onConfirmDelete = { route ->
                        deleteTarget = null
                        viewModel.deleteRoute(route)
                    },
                    onCancelDelete = { deleteTarget = null },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}