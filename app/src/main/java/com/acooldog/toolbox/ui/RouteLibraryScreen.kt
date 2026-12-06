package com.acooldog.toolbox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.livedata.observeAsState
import com.acooldog.toolbox.R
import com.acooldog.toolbox.route.domain.model.RouteDefinition
import com.acooldog.toolbox.route.presentation.RouteListViewModel
import com.acooldog.toolbox.utils.GoUtils
import com.acooldog.toolbox.utils.SearchSortUtils
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale

@Composable
fun RouteLibraryScreen(
    viewModel: RouteListViewModel,
    deleteTarget: RouteDefinition?,
    onBack: () -> Unit,
    onImport: () -> Unit,
    onBatchImport: () -> Unit,
    onCreate: () -> Unit,
    onRun: (RouteDefinition) -> Unit,
    onEdit: (RouteDefinition) -> Unit,
    onShare: (RouteDefinition) -> Unit,
    onRequestDelete: (RouteDefinition) -> Unit,
    onConfirmDelete: (RouteDefinition) -> Unit,
    onCancelDelete: () -> Unit,
) {
    val context = LocalContext.current
    val routes by viewModel.routes.observeAsState(emptyList())
    val loading by viewModel.isLoading.observeAsState(false)
    val error by viewModel.error.observeAsState(0)
    val message by viewModel.message.observeAsState(0)
    val batchMessage by viewModel.batchMessage.observeAsState()
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(message) {
        if (message != 0) {
            GoUtils.DisplayToast(context, context.getString(message))
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(batchMessage) {
        batchMessage?.let {
            GoUtils.DisplayToast(context, it)
            viewModel.consumeBatchMessage()
        }
    }

    val trimmedQuery = query.trim()
    val filtered = routes.filter { SearchSortUtils.matches(trimmedQuery, it.name) }
    val failed = error != 0

    Scaffold(
        containerColor = MiuixTheme.colorScheme.background,
        topBar = {
            SmallTopAppBar(
                title = stringResource(R.string.home_route_library),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.route_share_cancel),
                        )
                    }
                },
                actions = {
                    TextButton(text = stringResource(R.string.route_import_batch_button), onClick = onBatchImport)
                    TextButton(text = stringResource(R.string.home_route_create), onClick = onCreate)
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { if (!loading) onImport() }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.route_import_button),
                )
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
        ) {
            TextField(
                value = query,
                onValueChange = { query = it },
                label = stringResource(R.string.route_library_search_hint),
                useLabelAsPlaceholder = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (trimmedQuery.isEmpty()) R.string.route_count_all else R.string.route_count_filtered,
                    filtered.size,
                ),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
            if (failed) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(error),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.error,
                )
                TextButton(text = stringResource(R.string.route_retry), onClick = { viewModel.refresh() })
            }
            if (filtered.isEmpty() && !loading && !failed) {
                Spacer(Modifier.height(32.dp))
                Text(
                    text = stringResource(
                        if (trimmedQuery.isEmpty()) R.string.route_library_empty else R.string.route_library_search_empty
                    ),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { route ->
                    RouteItemCard(
                        route = route,
                        busy = loading,
                        onRun = { onRun(route) },
                        onEdit = { onEdit(route) },
                        onShare = { onShare(route) },
                        onDelete = { onRequestDelete(route) },
                    )
                }
            }
        }

        if (deleteTarget != null) {
            OverlayDialog(
                title = stringResource(R.string.route_delete_title),
                summary = stringResource(R.string.route_delete_named, deleteTarget.name),
                show = true,
                onDismissRequest = onCancelDelete,
            ) {
                TextButton(
                    text = stringResource(R.string.route_item_delete),
                    onClick = { onConfirmDelete(deleteTarget) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
                TextButton(
                    text = stringResource(R.string.route_share_cancel),
                    onClick = onCancelDelete,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun RouteItemCard(
    route: RouteDefinition,
    busy: Boolean,
    onRun: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    val readOnlyPrivacyRoute = route.isDownloadedFromShared && route.isPrivacyProtected
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(16.dp),
        colors = CardDefaults.defaultColors(),
    ) {
        Text(
            text = route.name,
            style = MiuixTheme.textStyles.title4,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = buildMeta(route),
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
                text = stringResource(R.string.route_item_run),
                onClick = onRun,
                enabled = !busy,
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
            TextButton(
                text = stringResource(
                    if (readOnlyPrivacyRoute) R.string.route_item_read_only else R.string.route_item_edit
                ),
                onClick = onEdit,
                enabled = !busy && !readOnlyPrivacyRoute,
            )
            TextButton(
                text = stringResource(R.string.route_item_export),
                onClick = onShare,
                enabled = !busy,
            )
            TextButton(
                text = stringResource(R.string.route_item_delete),
                onClick = onDelete,
                enabled = !busy,
            )
        }
    }
}

private fun buildMeta(route: RouteDefinition): String {
    val shareTag = when {
        route.shouldMaskMapForSimulation() -> "[隐私路线] "
        route.isDownloadedFromShared -> "[共享下载] "
        route.isSharedRoute -> "[已共享] "
        else -> "[本地路线] "
    }
    return String.format(
        Locale.getDefault(),
        "%s%d 点 · %s",
        shareTag,
        route.points.size,
        GoUtils.timeStamp2Date((route.updatedAt / 1000L).toString()),
    )
}