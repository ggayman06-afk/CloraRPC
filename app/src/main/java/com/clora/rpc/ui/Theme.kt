package com.clora.rpc.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Electric = Color(0xFF2E7BFF)
val Violet = Color(0xFF8B5CF6)

private val Dark = darkColorScheme(
    primary = Electric, onPrimary = Color.White,
    secondary = Violet, onSecondary = Color.White,
    secondaryContainer = Color(0xFF2A1F52), onSecondaryContainer = Color(0xFFE6DEFF),
    background = Color.Black, onBackground = Color(0xFFEDEDF5),
    surface = Color(0xFF07070D), onSurface = Color(0xFFEDEDF5),
    surfaceVariant = Color(0xFF151522), onSurfaceVariant = Color(0xFFA9A9C0),
    surfaceContainer = Color(0xFF0E0E18), surfaceContainerHighest = Color(0xFF181828),
    outline = Color(0xFF34344A),
)

private val Light = lightColorScheme(primary = Color(0xFF1458D9), secondary = Color(0xFF6D3BD9))

@Composable
fun CloraTheme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
