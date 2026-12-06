package com.acooldog.toolbox.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

object RunPanelBinding {
    @JvmStatic
    fun bind(view: ComposeView, state: RunPanelState) {
        view.setContent {
            PaodouTheme {
                RunPanel(state)
            }
        }
    }
}

@Composable
fun RunPanel(state: RunPanelState) {
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles
    val dragThresholdPx = with(LocalDensity.current) { 24.dp.toPx() }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(state.collapsed) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            dragAccum += dragAmount
                        },
                        onDragEnd = {
                            if (dragAccum > dragThresholdPx) {
                                state.onCollapseChange?.onValue(true)
                            } else if (dragAccum < -dragThresholdPx) {
                                state.onCollapseChange?.onValue(false)
                            }
                            dragAccum = 0f
                        },
                        onDragCancel = { dragAccum = 0f }
                    )
                }
                .clickable { state.onCollapseToggle?.run() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(width = 48.dp, height = 4.dp)
                    .background(colors.primary.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
            )
            IconButton(onClick = { state.onCollapseToggle?.run() }) {
                Icon(
                    imageVector = if (state.collapsed) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.route_panel_handle_label),
                    tint = colors.onSurfaceContainerVariant
                )
            }
            Spacer(Modifier.weight(1f))
        }

        Text(
            text = state.routeLabel,
            style = textStyles.title4,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.inTransition) {
            Text(
                text = stringResource(R.string.route_switch_transitioning),
                style = textStyles.footnote1,
                color = colors.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (state.queuedCount > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.route_switch_queue_count, state.queuedCount),
                    style = textStyles.footnote1,
                    color = colors.onSurfaceContainerVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = stringResource(R.string.route_switch_clear_queue),
                    onClick = { state.onClearQueue?.run() },
                    colors = ButtonDefaults.textButtonColorsPrimary()
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.mode == 0) {
                Text(
                    text = stringResource(R.string.route_speed_label),
                    style = textStyles.footnote1,
                    color = colors.onSurfaceContainerVariant
                )
                TextField(
                    value = state.speedText,
                    onValueChange = {
                        state.speedText = it
                        state.onSpeedChange?.onValue(it)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .width(84.dp)
                )
                Text(
                    text = stringResource(R.string.route_speed_unit),
                    style = textStyles.footnote1,
                    color = colors.onSurfaceContainerVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.route_cadence_label),
                    style = textStyles.footnote1,
                    color = colors.onSurfaceContainerVariant
                )
                TextField(
                    value = state.cadenceText,
                    onValueChange = {
                        state.cadenceText = it
                        state.onCadenceChange?.onValue(it)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .width(84.dp)
                )
                Text(
                    text = stringResource(R.string.route_cadence_unit),
                    style = textStyles.footnote1,
                    color = colors.onSurfaceContainerVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.route_loop_label),
                style = textStyles.footnote1,
                color = colors.onSurfaceContainerVariant
            )
            TextField(
                value = state.loopText,
                onValueChange = {
                    state.loopText = it
                    state.onLoopChange?.onValue(it)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .padding(start = 4.dp)
                    .width(64.dp)
            )
            Button(
                onClick = { state.onSettings?.run() },
                colors = ButtonDefaults.buttonColors(),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(stringResource(R.string.route_params_button))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        ) {
            Button(
                onClick = { state.onLoad?.run() },
                colors = ButtonDefaults.buttonColors(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.route_pick_button))
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { state.onToggle?.run() },
                colors = ButtonDefaults.buttonColorsPrimary(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(state.toggleLabelRes))
            }
        }

        if (!state.collapsed) {
            Column(Modifier.padding(top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.route_mode_label),
                        style = textStyles.footnote1,
                        color = colors.onSurfaceContainerVariant
                    )
                    Button(
                        onClick = {
                            state.mode = 0
                            state.onModeChange?.onValue(0)
                        },
                        colors = if (state.mode == 0) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(stringResource(R.string.route_mode_speed))
                    }
                    Button(
                        onClick = {
                            state.mode = 1
                            state.onModeChange?.onValue(1)
                        },
                        colors = if (state.mode == 1) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(stringResource(R.string.route_mode_cadence))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.route_speed_float),
                        style = textStyles.body2,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = state.speedFloat,
                        onCheckedChange = {
                            state.speedFloat = it
                            state.onSpeedFloatChange?.onValue(it)
                        }
                    )
                }

                SwitchPreference(
                    title = stringResource(R.string.route_live_edit_switch),
                    checked = state.liveEditChecked,
                    onCheckedChange = {
                        state.liveEditChecked = it
                        state.onLiveEditChange?.onValue(it)
                    }
                )

                Text(
                    text = state.editHint,
                    style = textStyles.footnote1,
                    color = colors.onSurfaceContainerVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Button(
                    onClick = { state.onLink?.run() },
                    enabled = state.linkEnabled,
                    colors = ButtonDefaults.buttonColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(stringResource(state.linkLabelRes))
                }
            }
        }
    }

    if (state.pickerVisible) {
        Dialog(
            onDismissRequest = { state.pickerVisible = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(0.92f),
                colors = CardDefaults.defaultColors(color = colors.surfaceContainer)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(
                            if (state.pickerSwitchMode) R.string.route_switch_pick_title else R.string.route_pick_title
                        ),
                        style = textStyles.title3,
                        color = colors.onSurface
                    )
                    if (state.pickerSwitchMode) {
                        Text(
                            text = stringResource(R.string.route_switch_pick_summary),
                            style = textStyles.footnote1,
                            color = colors.onSurfaceContainerVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Column(
                        Modifier
                            .padding(top = 12.dp)
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        state.pickerRoutes.forEach { route ->
                            if (state.pickerSwitchMode) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = route.label,
                                        style = textStyles.body2,
                                        color = colors.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        text = stringResource(R.string.route_switch_action),
                                        onClick = {
                                            state.pickerVisible = false
                                            state.onSwitchRoute?.onValue(route.id)
                                        },
                                        colors = ButtonDefaults.textButtonColorsPrimary()
                                    )
                                    TextButton(
                                        text = stringResource(R.string.route_enqueue_action),
                                        onClick = {
                                            state.pickerVisible = false
                                            state.onEnqueueRoute?.onValue(route.id)
                                        }
                                    )
                                }
                            } else {
                                Text(
                                    text = route.label,
                                    style = textStyles.body2,
                                    color = colors.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            state.pickerVisible = false
                                            state.onPickRoute?.onValue(route.id)
                                        }
                                        .padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                    TextButton(
                        text = stringResource(R.string.route_share_cancel),
                        onClick = { state.pickerVisible = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                }
            }
        }
    }
}