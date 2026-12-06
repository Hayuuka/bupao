package com.acooldog.toolbox.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.acooldog.toolbox.R
import com.acooldog.toolbox.ui.theme.PaodouTheme
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.theme.MochiTheme

object CreatePanelBinding {
    @JvmStatic
    fun bindBottom(view: ComposeView, state: CreatePanelState) {
        view.setContent {
            PaodouTheme {
                CreateBottomPanel(state)
            }
        }
    }

    @JvmStatic
    fun bindToolbox(view: ComposeView, state: CreatePanelState) {
        view.setContent {
            PaodouTheme {
                CreateToolbox(state)
            }
        }
    }
}

@Composable
private fun CreateBottomPanel(state: CreatePanelState) {
    val colors = MochiTheme.colorScheme
    val textStyles = MochiTheme.textStyles
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.route_record_mode_switch),
                style = textStyles.subhead,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            MochiSwitch(
                checked = state.recordMode,
                onCheckedChange = {
                    state.recordMode = it
                    state.onRecordModeChange?.onValue(it)
                }
            )
            MochiIconButton(
                onClick = { state.onRecordSettings?.run() },
                style = MochiButtonStyle.Text,
                size = 36.dp,
                modifier = Modifier.padding(start = 4.dp),
            ) {
                MochiIonicon(
                    "settings",
                    contentDescription = stringResource(R.string.route_record_setting_title),
                    tint = colors.primary,
                )
            }
            MochiButton(
                onClick = { state.onRecord?.run() },
                enabled = state.recordEnabled,
                style = MochiButtonStyle.Tonal,
                minHeight = 36.dp,
                modifier = Modifier.padding(start = 4.dp),
            ) {
                Text(stringResource(state.recordLabelRes), style = textStyles.subhead)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        ) {
            MochiButton(
                onClick = { state.onClear?.run() },
                enabled = state.clearEnabled,
                style = MochiButtonStyle.Tonal,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.route_clear_button))
            }
            Spacer(Modifier.width(8.dp))
            MochiButton(
                onClick = { state.onSave?.run() },
                enabled = state.saveEnabled,
                style = MochiButtonStyle.Filled,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.route_save_button))
            }
        }
    }
}

@Composable
private fun CreateToolbox(state: CreatePanelState) {
    val colors = MochiTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state.toolboxVisible) {
            MochiListCard(
                modifier = Modifier.width(104.dp),
                showDividers = false,
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ToolButton(R.string.route_tool_draw, state.drawEnabled, state.onDraw)
                    ToolButton(R.string.route_tool_edit, state.editEnabled, state.onEdit)
                    ToolButton(R.string.route_tool_auto_add, state.autoAddEnabled, state.onAutoAdd)
                    ToolButton(R.string.route_tool_auto_reduce, state.autoReduceEnabled, state.onAutoReduce)
                    ToolButton(R.string.route_tool_smooth_corner, state.smoothEnabled, state.onSmooth)
                    ToolButton(R.string.route_tool_snap, state.snapEnabled, state.onSnapToggle, state.snapActive)
                    ToolButton(R.string.route_tool_undo, state.undoEnabled, state.onUndo)
                    ToolButton(R.string.route_tool_redo, state.redoEnabled, state.onRedo)
                    if (state.keepVisible) {
                        ToolButton(R.string.route_tool_keep, true, state.onKeep)
                    }
                    if (state.deleteVisible) {
                        ToolButton(R.string.route_tool_delete, true, state.onDelete)
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        MochiIconButton(
            onClick = { state.onToggleToolbox?.run() },
            style = MochiButtonStyle.Tonal,
            size = 36.dp,
        ) {
            MochiIonicon(
                if (state.toolboxCollapsed) "chevron-forward" else "chevron-back",
                contentDescription = stringResource(R.string.route_tool_toggle),
                tint = colors.primary,
            )
        }
    }
}

@Composable
private fun ToolButton(labelRes: Int, enabled: Boolean, onClick: Runnable?, active: Boolean = false) {
    MochiButton(
        onClick = { onClick?.run() },
        enabled = enabled,
        style = if (active) MochiButtonStyle.Filled else MochiButtonStyle.Text,
        minHeight = 34.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(labelRes), style = MochiTheme.textStyles.footnote)
    }
}