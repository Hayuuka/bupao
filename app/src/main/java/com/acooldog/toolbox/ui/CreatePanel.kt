package com.acooldog.toolbox.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.acooldog.toolbox.R
import com.acooldog.toolbox.ui.theme.PaodouTheme
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.route_record_mode_switch),
                style = textStyles.body2,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = state.recordMode,
                onCheckedChange = {
                    state.recordMode = it
                    state.onRecordModeChange?.onValue(it)
                }
            )
            IconButton(onClick = { state.onRecordSettings?.run() }) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.route_record_setting_title),
                    tint = colors.primary
                )
            }
            Button(
                onClick = { state.onRecord?.run() },
                enabled = state.recordEnabled,
                colors = ButtonDefaults.buttonColors()
            ) {
                Text(stringResource(state.recordLabelRes))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        ) {
            Button(
                onClick = { state.onClear?.run() },
                enabled = state.clearEnabled,
                colors = ButtonDefaults.buttonColors(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.route_clear_button))
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { state.onSave?.run() },
                enabled = state.saveEnabled,
                colors = ButtonDefaults.buttonColorsPrimary(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.route_save_button))
            }
        }
    }
}

@Composable
private fun CreateToolbox(state: CreatePanelState) {
    val colors = MiuixTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state.toolboxVisible) {
            Card(
                modifier = Modifier.width(96.dp),
                colors = CardDefaults.defaultColors(color = colors.surfaceContainer)
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ToolButton(R.string.route_tool_draw, state.drawEnabled, state.onDraw)
                    ToolButton(R.string.route_tool_edit, state.editEnabled, state.onEdit)
                    ToolButton(R.string.route_tool_auto_add, state.autoAddEnabled, state.onAutoAdd)
                    ToolButton(R.string.route_tool_auto_reduce, state.autoReduceEnabled, state.onAutoReduce)
                    ToolButton(R.string.route_tool_smooth_corner, state.smoothEnabled, state.onSmooth)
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
        IconButton(onClick = { state.onToggleToolbox?.run() }) {
            Icon(
                imageVector = if (state.toolboxCollapsed) Icons.Filled.KeyboardArrowRight else Icons.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.route_tool_toggle),
                tint = colors.primary
            )
        }
    }
}

@Composable
private fun ToolButton(labelRes: Int, enabled: Boolean, onClick: Runnable?) {
    Button(
        onClick = { onClick?.run() },
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(),
        minHeight = 36.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(labelRes), style = MiuixTheme.textStyles.footnote1)
    }
}