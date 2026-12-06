package com.acooldog.toolbox.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.acooldog.toolbox.R
import com.acooldog.toolbox.update.GiteeReleaseInfo
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiLargeTitleScaffold
import ui.feice.mochi.theme.MochiTheme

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
    MochiLargeTitleScaffold(
        title = stringResource(R.string.app_name),
        subtitle = stringResource(R.string.home_intro_detail),
    ) {
        MockStatusCard(
            mockReady = mockReady,
            locationGranted = locationGranted,
            onClick = onMockStatusClick,
        )
        MochiListSection {
            MochiListRow(
                title = stringResource(R.string.home_create_action),
                subtitle = stringResource(R.string.home_create_detail),
                leading = { MochiIonicon("create") },
                chevron = true,
                onClick = onOpenCreate,
            )
            MochiListRow(
                title = stringResource(R.string.home_route_run),
                subtitle = stringResource(R.string.home_run_detail),
                leading = { MochiIonicon("navigate") },
                chevron = true,
                onClick = onOpenRun,
            )
            MochiListRow(
                title = stringResource(R.string.home_route_library),
                subtitle = stringResource(R.string.home_library_detail),
                leading = { MochiIonicon("folder-open") },
                chevron = true,
                onClick = onOpenLibrary,
            )
        }
        MochiListSection {
            MochiListRow(
                title = stringResource(R.string.app_settings),
                leading = { MochiIonicon("settings") },
                chevron = true,
                onClick = onOpenSettings,
            )
            MochiListRow(
                title = stringResource(R.string.home_update_title),
                leading = { MochiIonicon("refresh") },
                loading = checkingUpdate,
                enabled = !checkingUpdate,
                onClick = onCheckUpdate,
            )
        }
    }

    val release = releaseDialog
    if (release != null) {
        MochiDialog(
            visible = true,
            onDismissRequest = onDismissUpdate,
            title = stringResource(R.string.update_dialog_title),
            message = stringResource(R.string.update_dialog_version, release.tagName),
            actions = persistentListOf(
                MochiDialogAction(
                    label = stringResource(R.string.update_dialog_acknowledged),
                    role = MochiDialogActionRole.Cancel,
                    onClick = { onIgnoreUpdate(release) },
                ),
                MochiDialogAction(
                    label = stringResource(R.string.update_dialog_download),
                    role = MochiDialogActionRole.Primary,
                    onClick = { onDownloadUpdate(release) },
                ),
            ),
        ) {
            val changelog = release.changelog.ifEmpty {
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
                    style = MochiTheme.textStyles.subhead,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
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
    val colors = MochiTheme.colorScheme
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
    val titleColor = when {
        ok -> colors.primary
        !locationGranted -> colors.error
        else -> colors.tertiary
    }
    MochiListCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !ok, onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MochiTheme.textStyles.titleMedium,
                color = titleColor,
            )
            Text(
                text = detail,
                style = MochiTheme.textStyles.subhead,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            if (action != null) {
                Text(
                    text = action,
                    style = MochiTheme.textStyles.subhead,
                    color = titleColor,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}