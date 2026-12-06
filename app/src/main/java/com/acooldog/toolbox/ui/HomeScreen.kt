package com.acooldog.toolbox.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.acooldog.toolbox.R
import com.acooldog.toolbox.ui.theme.saberGold
import com.acooldog.toolbox.update.GiteeReleaseInfo
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
fun HomeScreen(
    mockReady: Boolean,
    locationGranted: Boolean,
    checkingUpdate: Boolean,
    releaseDialog: GiteeReleaseInfo?,
    onOpenCreate: () -> Unit,
    onOpenRun: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    onCheckUpdate: () -> Unit,
    onMockStatusClick: () -> Unit,
    onDismissUpdate: () -> Unit,
    onDownloadUpdate: (GiteeReleaseInfo) -> Unit,
    onIgnoreUpdate: (GiteeReleaseInfo) -> Unit,
) {
    Scaffold(containerColor = MiuixTheme.colorScheme.background) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.home_workspace),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MiuixTheme.textStyles.title1,
                color = MiuixTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.home_intro_detail),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
            Spacer(Modifier.height(4.dp))
            MockStatusCard(
                mockReady = mockReady,
                locationGranted = locationGranted,
                onClick = onMockStatusClick,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.home_intro),
                style = MiuixTheme.textStyles.title3,
                color = MiuixTheme.colorScheme.onBackground,
            )
            EntryCard(
                step = stringResource(R.string.home_step_create),
                title = stringResource(R.string.home_create_action),
                detail = stringResource(R.string.home_create_detail),
                onClick = onOpenCreate,
            )
            EntryCard(
                step = stringResource(R.string.home_step_run),
                title = stringResource(R.string.home_route_run),
                detail = stringResource(R.string.home_run_detail),
                onClick = onOpenRun,
            )
            EntryCard(
                step = stringResource(R.string.home_step_manage),
                title = stringResource(R.string.home_route_library),
                detail = stringResource(R.string.home_library_detail),
                onClick = onOpenLibrary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.home_tools),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
            Button(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(),
            ) {
                Text(stringResource(R.string.app_settings))
            }
            Button(
                onClick = onCheckUpdate,
                modifier = Modifier.fillMaxWidth(),
                enabled = !checkingUpdate,
                colors = ButtonDefaults.buttonColors(),
            ) {
                Text(stringResource(R.string.home_update_title))
            }
        }

        if (releaseDialog != null) {
            OverlayDialog(
                title = stringResource(R.string.update_dialog_title),
                summary = stringResource(R.string.update_dialog_version, releaseDialog.tagName),
                show = true,
                onDismissRequest = onDismissUpdate,
            ) {
                val changelog = releaseDialog.changelog.ifEmpty {
                    stringResource(R.string.update_dialog_empty_log)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = changelog,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                TextButton(
                    text = stringResource(R.string.update_dialog_download),
                    onClick = { onDownloadUpdate(releaseDialog) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
                TextButton(
                    text = stringResource(R.string.update_dialog_acknowledged),
                    onClick = { onIgnoreUpdate(releaseDialog) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MockStatusCard(
    mockReady: Boolean,
    locationGranted: Boolean,
    onClick: () -> Unit,
) {
    val ok = mockReady && locationGranted
    val dark = isSystemInDarkTheme()
    val warnContainer = if (dark) Color(0xFF2E2612) else Color(0xFFF7EBC9)
    val containerColor = if (ok) MiuixTheme.colorScheme.tertiaryContainer else warnContainer
    val titleColor = if (ok) MiuixTheme.colorScheme.primary else saberGold()
    val title: String
    val detail: String
    val action: String?
    when {
        ok -> {
            title = stringResource(R.string.home_mock_on_title)
            detail = stringResource(R.string.home_mock_on_detail)
            action = null
        }
        !locationGranted -> {
            title = stringResource(R.string.home_location_needed)
            detail = stringResource(R.string.home_location_detail)
            action = stringResource(R.string.home_permission_action)
        }
        else -> {
            title = stringResource(R.string.home_mock_off_title)
            detail = stringResource(R.string.home_mock_off_detail)
            action = stringResource(R.string.home_mock_action)
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(18.dp),
        colors = CardDefaults.defaultColors(color = containerColor),
        onClick = if (ok) null else onClick,
        pressFeedbackType = if (ok) PressFeedbackType.None else PressFeedbackType.Sink,
    ) {
        Text(text = title, style = MiuixTheme.textStyles.title4, color = titleColor)
        Spacer(Modifier.height(6.dp))
        Text(
            text = detail,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
        if (action != null) {
            Spacer(Modifier.height(8.dp))
            Text(text = action, style = MiuixTheme.textStyles.body2, color = titleColor)
        }
    }
}

@Composable
private fun EntryCard(step: String, title: String, detail: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(20.dp),
        onClick = onClick,
        pressFeedbackType = PressFeedbackType.Sink,
    ) {
        Text(
            text = step,
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(text = title, style = MiuixTheme.textStyles.title3, color = MiuixTheme.colorScheme.onSurfaceContainer)
        Spacer(Modifier.height(6.dp))
        Text(
            text = detail,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
    }
}