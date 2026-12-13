package com.clora.rpc.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clora.rpc.R

private enum class Tab(val label: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, Icons.Filled.Home),
    EDITOR(R.string.tab_editor, Icons.Filled.Edit),
    PRESETS(R.string.tab_presets, Icons.Filled.Star),
    HISTORY(R.string.tab_history, Icons.Filled.DateRange),
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings),
}

@Composable
fun AppRoot(vm: MainViewModel) {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    val snackbar = remember { SnackbarHostState() }
    val message by vm.message.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(message) {
        message?.let {
            val text = context.getString(it)
            vm.messageShown()
            snackbar.showSnackbar(text)
        }
    }
    BackHandler(enabled = tab != Tab.HOME) { tab = Tab.HOME }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(
                        selected = tab == it,
                        onClick = { tab = it },
                        icon = { Icon(it.icon, contentDescription = stringResource(it.label)) },
                        label = { Text(stringResource(it.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        alwaysShowLabel = false,
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            AnimatedContent(
                targetState = tab,
                transitionSpec = { (fadeIn() + slideInVertically { it / 24 }) togetherWith fadeOut() },
                label = "tabs",
            ) { current ->
                when (current) {
                    Tab.HOME -> HomeScreen(vm)
                    Tab.EDITOR -> EditorScreen(vm)
                    Tab.PRESETS -> PresetsScreen(vm) { tab = Tab.EDITOR }
                    Tab.HISTORY -> HistoryScreen(vm) { tab = Tab.EDITOR }
                    Tab.SETTINGS -> SettingsScreen(vm)
                }
            }
        }
    }
}
