package com.clora.rpc.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clora.rpc.R
import com.clora.rpc.domain.PresenceActivity
import com.clora.rpc.domain.Preset
import java.text.DateFormat
import java.util.Date

@Composable
fun PresetsScreen(vm: MainViewModel, openEditor: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<Preset?>(null) }
    Screen {
        if (data.presets.isEmpty()) Text(stringResource(R.string.no_presets))
        data.presets.forEach { preset ->
            ItemCard(preset.title, preset.activity) {
                TextButton(onClick = { vm.usePreset(preset.activity); openEditor() }) { Text(stringResource(R.string.load)) }
                TextButton(onClick = { vm.editPreset(preset); openEditor() }) { Text(stringResource(R.string.edit)) }
                TextButton(onClick = { deleting = preset }) { Text(stringResource(R.string.delete)) }
            }
        }
    }
    deleting?.let { preset ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.delete_q)) },
            text = { Text(preset.title) },
            confirmButton = {
                TextButton(onClick = { vm.deletePreset(preset.id); deleting = null }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
fun HistoryScreen(vm: MainViewModel, openEditor: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    Screen {
        if (data.history.isEmpty()) {
            Text(stringResource(R.string.no_history))
        } else {
            TextButton(onClick = vm::clearHistory) { Text(stringResource(R.string.clear_history)) }
        }
        val format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        data.history.forEach { entry ->
            val kind = stringResource(if (entry.sent) R.string.sent else R.string.not_sent)
            ItemCard("${format.format(Date(entry.timeMillis))} · $kind", entry.activity) {
                TextButton(onClick = { vm.usePreset(entry.activity); openEditor() }) { Text(stringResource(R.string.load)) }
            }
        }
    }
}

@Composable
private fun ItemCard(title: String, activity: PresenceActivity, actions: @Composable RowScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text("${stringResource(activity.type.label())} · ${activity.name}")
            if (activity.details.isNotBlank()) Text(activity.details, style = MaterialTheme.typography.bodySmall)
            Row(content = actions)
        }
    }
}
