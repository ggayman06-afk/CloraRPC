package com.clora.rpc.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clora.rpc.R
import com.clora.rpc.discord.PresenceError
import com.clora.rpc.discord.PresenceState
import com.clora.rpc.discord.Status
import com.clora.rpc.domain.Rules

@Composable
fun HomeScreen(vm: MainViewModel) {
    val data by vm.data.collectAsStateWithLifecycle()
    val state by vm.presence.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // The service still runs if the notification is refused, so start either way.
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.start() }
    val start = {
        val needsPermission = Build.VERSION.SDK_INT >= 33 && vm.presence.sdkAvailable &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.start()
    }
    val valid = Rules.validate(data.draft).isEmpty()

    Screen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(56.dp))
            Text("Clora RPC", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        StatusCard(state)
        if (!vm.presence.sdkAvailable) {
            Text(stringResource(R.string.preview_explain), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = start,
                enabled = valid && state.status != Status.CONNECTING,
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text(stringResource(if (state.running) R.string.update else R.string.start)) }
            OutlinedButton(
                onClick = vm::stop,
                enabled = state.running,
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text(stringResource(R.string.stop)) }
        }
        Text(
            stringResource(if (state.activity != null) R.string.current else R.string.draft),
            style = MaterialTheme.typography.titleMedium,
        )
        PreviewCard(state.activity ?: data.draft, state.startedAtMillis.takeIf { state.activity != null })
    }
}

@Composable
private fun StatusCard(state: PresenceState) {
    val color by animateColorAsState(
        when (state.status) {
            Status.ACTIVE -> Color(0xFF22C55E)
            Status.CONNECTING -> Electric
            Status.PREVIEW -> Violet
            Status.ERROR -> MaterialTheme.colorScheme.error
            Status.IDLE -> MaterialTheme.colorScheme.outline
        },
        label = "status",
    )
    Card(Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.status), style = MaterialTheme.typography.labelMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(
                        when (state.status) {
                            Status.IDLE -> R.string.st_idle
                            Status.CONNECTING -> R.string.st_connecting
                            Status.ACTIVE -> R.string.st_active
                            Status.PREVIEW -> R.string.st_preview
                            Status.ERROR -> R.string.st_error
                        },
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            state.error?.let { error ->
                val text = when (error) {
                    PresenceError.NO_APP_ID -> stringResource(R.string.err_no_app_id)
                    PresenceError.NO_DISCORD -> stringResource(R.string.err_no_discord)
                    PresenceError.TIMEOUT -> stringResource(R.string.err_timeout)
                    PresenceError.LOAD_FAILED -> stringResource(R.string.err_load)
                    PresenceError.REJECTED -> stringResource(R.string.err_sdk, state.errorDetail)
                }
                Text(text, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
