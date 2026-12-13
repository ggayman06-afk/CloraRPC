package com.clora.rpc.ui

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clora.rpc.Language
import com.clora.rpc.R
import com.clora.rpc.domain.Rules

@Composable
fun SettingsScreen(vm: MainViewModel) {
    val data by vm.data.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Screen {
        Field(R.string.app_id, data.applicationId, KeyboardType.Number) { value ->
            vm.setApplicationId(value.filter(Char::isDigit).take(20))
        }
        val bad = data.applicationId.isNotEmpty() && !Rules.isValidApplicationId(data.applicationId)
        Text(
            stringResource(if (bad) R.string.app_id_bad else R.string.app_id_help),
            color = if (bad) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )

        Text(stringResource(R.string.language))
        val systemLabel = stringResource(R.string.lang_system)
        Choices(
            listOf("", "ar", "en"), Language.get(context),
            { when (it) { "ar" -> "العربية"; "en" -> "English"; else -> systemLabel } },
        ) { tag ->
            Language.set(context, tag)
            (context as? Activity)?.recreate()
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.dark_mode), Modifier.weight(1f))
            Switch(checked = data.darkMode, onCheckedChange = vm::setDarkMode)
        }
        HorizontalDivider()
        Text(stringResource(R.string.privacy), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
