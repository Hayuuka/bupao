package com.acooldog.toolbox.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.preference.PreferenceManager
import com.acooldog.toolbox.R
import com.acooldog.toolbox.utils.GoUtils
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class EditingField(val key: String, val titleResId: Int)

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(context) }
    var revision by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<EditingField?>(null) }
    var editText by remember { mutableStateOf("") }

    fun stringValue(key: String, defaultResId: Int): String {
        @Suppress("UNUSED_EXPRESSION")
        revision
        return prefs.getString(key, context.getString(defaultResId)) ?: context.getString(defaultResId)
    }

    fun boolValue(key: String): Boolean {
        @Suppress("UNUSED_EXPRESSION")
        revision
        return prefs.getBoolean(key, false)
    }

    fun startEditing(key: String, titleResId: Int, defaultResId: Int) {
        editText = stringValue(key, defaultResId)
        editing = EditingField(key, titleResId)
    }

    Scaffold(
        containerColor = MiuixTheme.colorScheme.background,
        topBar = {
            SmallTopAppBar(
                title = stringResource(R.string.app_settings),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.route_share_cancel),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            SmallTitle(text = stringResource(R.string.setting_group_move))
            Card(modifier = Modifier.fillMaxWidth()) {
                ArrowPreference(
                    title = stringResource(R.string.setting_walk),
                    summary = stringResource(R.string.setting_current_value) +
                            stringValue("setting_walk", R.string.setting_walk_default),
                    onClick = { startEditing("setting_walk", R.string.setting_walk, R.string.setting_walk_default) },
                )
                HorizontalDivider()
                ArrowPreference(
                    title = stringResource(R.string.setting_run),
                    summary = stringResource(R.string.setting_current_value) +
                            stringValue("setting_run", R.string.setting_run_default),
                    onClick = { startEditing("setting_run", R.string.setting_run, R.string.setting_run_default) },
                )
                HorizontalDivider()
                ArrowPreference(
                    title = stringResource(R.string.setting_bike),
                    summary = stringResource(R.string.setting_current_value) +
                            stringValue("setting_bike", R.string.setting_bike_default),
                    onClick = { startEditing("setting_bike", R.string.setting_bike, R.string.setting_bike_default) },
                )
            }
            Spacer(Modifier.height(16.dp))
            SmallTitle(text = stringResource(R.string.setting_location))
            Card(modifier = Modifier.fillMaxWidth()) {
                SwitchPreference(
                    title = stringResource(R.string.setting_random_offset),
                    summary = stringResource(R.string.setting_random_offset_summary),
                    checked = boolValue("setting_random_offset"),
                    onCheckedChange = {
                        prefs.edit().putBoolean("setting_random_offset", it).apply()
                        revision++
                    },
                )
                HorizontalDivider()
                ArrowPreference(
                    title = stringResource(R.string.setting_lat_max_offset),
                    summary = stringResource(R.string.setting_current_value) +
                            stringValue("setting_lat_max_offset", R.string.setting_random_offset_default),
                    onClick = {
                        startEditing(
                            "setting_lat_max_offset",
                            R.string.setting_lat_max_offset,
                            R.string.setting_random_offset_default,
                        )
                    },
                )
                HorizontalDivider()
                ArrowPreference(
                    title = stringResource(R.string.setting_lon_max_offset),
                    summary = stringResource(R.string.setting_current_value) +
                            stringValue("setting_lon_max_offset", R.string.setting_random_offset_default),
                    onClick = {
                        startEditing(
                            "setting_lon_max_offset",
                            R.string.setting_lon_max_offset,
                            R.string.setting_random_offset_default,
                        )
                    },
                )
            }
            Spacer(Modifier.height(16.dp))
            SmallTitle(text = stringResource(R.string.setting_group_log))
            Card(modifier = Modifier.fillMaxWidth()) {
                SwitchPreference(
                    title = stringResource(R.string.setting_log_off),
                    checked = boolValue("setting_log_off"),
                    onCheckedChange = {
                        prefs.edit().putBoolean("setting_log_off", it).apply()
                        revision++
                    },
                )
                HorizontalDivider()
                ArrowPreference(
                    title = stringResource(R.string.setting_pos_history),
                    summary = stringResource(R.string.setting_current_value) +
                            stringValue("setting_pos_history", R.string.history_expiration),
                    onClick = {
                        startEditing("setting_pos_history", R.string.setting_pos_history, R.string.history_expiration)
                    },
                )
            }
            Spacer(Modifier.height(16.dp))
            SmallTitle(text = stringResource(R.string.setting_group_about))
            Card(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
                Text(
                    text = stringResource(R.string.setting_version),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = GoUtils.getVersionName(context).orEmpty(),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        val field = editing
        if (field != null) {
            OverlayDialog(
                title = stringResource(field.titleResId),
                show = true,
                onDismissRequest = { editing = null },
            ) {
                TextField(
                    value = editText,
                    onValueChange = { editText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(
                    text = stringResource(R.string.setting_value_confirm),
                    onClick = {
                        val trimmed = editText.trim()
                        if (trimmed.isEmpty()) {
                            GoUtils.DisplayToast(context, context.getString(R.string.app_error_input_null))
                        } else {
                            prefs.edit().putString(field.key, trimmed).apply()
                            revision++
                            editing = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
                TextButton(
                    text = stringResource(R.string.route_share_cancel),
                    onClick = { editing = null },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}