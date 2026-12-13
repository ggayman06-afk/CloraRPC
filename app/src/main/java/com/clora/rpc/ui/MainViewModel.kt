package com.clora.rpc.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.clora.rpc.CloraApp
import com.clora.rpc.R
import com.clora.rpc.domain.*
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as CloraApp).repository
    val presence = (app as CloraApp).presence

    private val loaded = repository.load()
    private val _data = MutableStateFlow(loaded.first)
    val data: StateFlow<AppData> = _data

    /** A string resource to show once in a snackbar. */
    private val _message = MutableStateFlow(if (loaded.second) R.string.err_data else null)
    val message: StateFlow<Int?> = _message

    /** The preset being edited, if any. */
    private val _editing = MutableStateFlow<Preset?>(null)
    val editing: StateFlow<Preset?> = _editing

    fun messageShown() { _message.value = null }

    private fun change(transform: (AppData) -> AppData): Boolean {
        _data.update(transform)
        val ok = repository.save(_data.value)
        if (!ok) _message.value = R.string.err_save
        return ok
    }

    fun setDraft(activity: PresenceActivity) { change { it.copy(draft = activity) } }
    fun setApplicationId(id: String) { change { it.copy(applicationId = id) } }
    fun setDarkMode(dark: Boolean) { change { it.copy(darkMode = dark) } }

    fun start() {
        val activity = data.value.draft.trimmed()
        if (Rules.validate(activity).isNotEmpty()) return
        presence.start(data.value.applicationId, activity) { sent ->
            val entry = HistoryEntry(System.currentTimeMillis(), sent, activity)
            change { it.copy(history = Rules.addHistory(it.history, entry)) }
        }
    }

    fun stop() = presence.stop()

    fun savePreset(title: String) {
        val id = _editing.value?.id ?: UUID.randomUUID().toString()
        val preset = Preset(id, title.trim(), data.value.draft.trimmed())
        if (change { it.copy(presets = Rules.upsert(it.presets, preset)) }) _message.value = R.string.saved
        _editing.value = null
    }

    fun editPreset(preset: Preset) {
        _editing.value = preset
        setDraft(preset.activity)
    }

    fun usePreset(activity: PresenceActivity) {
        _editing.value = null
        setDraft(activity)
    }

    fun cancelEditing() { _editing.value = null }

    fun deletePreset(id: String) {
        if (_editing.value?.id == id) _editing.value = null
        change { d -> d.copy(presets = d.presets.filterNot { it.id == id }) }
    }

    fun clearHistory() { change { it.copy(history = emptyList()) } }
}
