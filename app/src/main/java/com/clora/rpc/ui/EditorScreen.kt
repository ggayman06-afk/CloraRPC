package com.clora.rpc.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clora.rpc.R
import com.clora.rpc.domain.*

private fun ValidationError.message() = when (this) {
    ValidationError.NAME_REQUIRED -> R.string.v_name_required
    ValidationError.NAME_TOO_LONG -> R.string.v_name_long
    ValidationError.DETAILS_LENGTH -> R.string.v_details_len
    ValidationError.STATE_LENGTH -> R.string.v_state_len
    ValidationError.IMAGE_TOO_LONG -> R.string.v_image_long
    ValidationError.IMAGE_NOT_HTTPS -> R.string.v_image_http
    ValidationError.MINUTES_RANGE -> R.string.v_minutes
}

@Composable
fun EditorScreen(vm: MainViewModel) {
    val data by vm.data.collectAsStateWithLifecycle()
    val editing by vm.editing.collectAsStateWithLifecycle()
    val draft = data.draft
    val errors = Rules.validate(draft)
    var naming by rememberSaveable { mutableStateOf(false) }

    Screen {
        Text(stringResource(R.string.preview), style = MaterialTheme.typography.titleMedium)
        PreviewCard(draft)

        Text(stringResource(R.string.type))
        Choices(ActivityType.entries, draft.type, { stringResource(it.label()) }) { vm.setDraft(draft.copy(type = it)) }
        if (draft.type != ActivityType.PLAYING) {
            Text(stringResource(R.string.type_note), style = MaterialTheme.typography.bodySmall)
        }
        Field(R.string.name, draft.name) { vm.setDraft(draft.copy(name = it)) }
        Field(R.string.details, draft.details) { vm.setDraft(draft.copy(details = it)) }
        Field(R.string.state, draft.state) { vm.setDraft(draft.copy(state = it)) }
        Field(R.string.large_image, draft.largeImage) { vm.setDraft(draft.copy(largeImage = it)) }
        Field(R.string.small_image, draft.smallImage) { vm.setDraft(draft.copy(smallImage = it)) }

        Text(stringResource(R.string.timer))
        Choices(
            TimerMode.entries, draft.timerMode,
            {
                stringResource(
                    when (it) {
                        TimerMode.NONE -> R.string.timer_none
                        TimerMode.ELAPSED -> R.string.timer_elapsed
                        TimerMode.REMAINING -> R.string.timer_remaining
                    },
                )
            },
        ) { vm.setDraft(draft.copy(timerMode = it)) }
        if (draft.timerMode == TimerMode.REMAINING) {
            Field(R.string.minutes, if (draft.minutes == 0) "" else draft.minutes.toString(), KeyboardType.Number) {
                vm.setDraft(draft.copy(minutes = it.filter(Char::isDigit).take(4).toIntOrNull() ?: 0))
            }
        }

        errors.forEach { Text(stringResource(it.message()), color = MaterialTheme.colorScheme.error) }

        Button(onClick = { naming = true }, enabled = errors.isEmpty(), modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (editing != null) R.string.update_preset else R.string.save_preset))
        }
        if (editing != null) {
            TextButton(onClick = vm::cancelEditing) { Text(stringResource(R.string.cancel)) }
        }
    }

    if (naming) {
        var title by rememberSaveable { mutableStateOf(editing?.title ?: draft.name) }
        AlertDialog(
            onDismissRequest = { naming = false },
            title = { Text(stringResource(R.string.preset_name)) },
            text = { OutlinedTextField(title, { title = it.take(60) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = { vm.savePreset(title); naming = false }, enabled = title.isNotBlank()) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = { TextButton(onClick = { naming = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
fun Field(label: Int, value: String, keyboard: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Wrapping chips, so long Arabic labels fit on narrow screens. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Choices(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
        }
    }
}
