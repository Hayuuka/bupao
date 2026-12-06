package com.acooldog.toolbox.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class CreatePanelState {
    class PoiItem(
        @JvmField val name: String,
        @JvmField val address: String,
        @JvmField val latitude: Double,
        @JvmField val longitude: Double,
    )

    var searchQuery: String by mutableStateOf("")
    var searchResults: List<PoiItem> by mutableStateOf(emptyList())
    var mapType: Int by mutableIntStateOf(0)
    var hintText: String by mutableStateOf("")
    var selectedPointText: String by mutableStateOf("")
    var closeVisible: Boolean by mutableStateOf(false)

    var recordMode: Boolean by mutableStateOf(false)
    var recordEnabled: Boolean by mutableStateOf(false)
    var recordLabelRes: Int by mutableIntStateOf(0)
    var clearEnabled: Boolean by mutableStateOf(true)
    var saveEnabled: Boolean by mutableStateOf(true)

    var toolboxVisible: Boolean by mutableStateOf(true)
    var toolboxCollapsed: Boolean by mutableStateOf(false)
    var drawEnabled: Boolean by mutableStateOf(false)
    var editEnabled: Boolean by mutableStateOf(false)
    var autoAddEnabled: Boolean by mutableStateOf(false)
    var autoReduceEnabled: Boolean by mutableStateOf(false)
    var smoothEnabled: Boolean by mutableStateOf(false)
    var snapEnabled: Boolean by mutableStateOf(false)
    var snapActive: Boolean by mutableStateOf(false)
    var undoEnabled: Boolean by mutableStateOf(false)
    var redoEnabled: Boolean by mutableStateOf(false)
    var keepVisible: Boolean by mutableStateOf(false)
    var deleteVisible: Boolean by mutableStateOf(false)

    var onClear: Runnable? = null
    var onSave: Runnable? = null
    var onClose: Runnable? = null
    var onLocate: Runnable? = null
    var onSearchQueryChange: RunPanelStringCallback? = null
    var onSearchPick: RunPanelIntCallback? = null
    var onMapTypeChange: RunPanelIntCallback? = null
    var onRecord: Runnable? = null
    var onRecordSettings: Runnable? = null
    var onRecordModeChange: RunPanelBooleanCallback? = null
    var onDraw: Runnable? = null
    var onEdit: Runnable? = null
    var onAutoAdd: Runnable? = null
    var onAutoReduce: Runnable? = null
    var onSmooth: Runnable? = null
    var onSnapToggle: Runnable? = null
    var onUndo: Runnable? = null
    var onRedo: Runnable? = null
    var onKeep: Runnable? = null
    var onDelete: Runnable? = null
    var onToggleToolbox: Runnable? = null
}