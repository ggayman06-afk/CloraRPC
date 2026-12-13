package com.clora.rpc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.clora.rpc.R
import com.clora.rpc.domain.*
import kotlinx.coroutines.delay

fun ActivityType.label() = when (this) {
    ActivityType.PLAYING -> R.string.playing
    ActivityType.WATCHING -> R.string.watching
    ActivityType.LISTENING -> R.string.listening
}

/** A scrollable column used by every screen. */
@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
    ) {
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content) }
    }
}

/** How the activity is expected to look on a Discord profile. */
@Composable
fun PreviewCard(activity: PresenceActivity, startedAtMillis: Long? = null) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val openedAt = remember(activity.timerMode, activity.minutes) { System.currentTimeMillis() }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val passed = (now - (startedAtMillis ?: openedAt)) / 1000

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Box(Modifier.fillMaxWidth().height(4.dp).background(Brush.horizontalGradient(listOf(Electric, Violet))))
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(activity.type.label()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(76.dp)) {
                    ActivityImage(activity.largeImage, 72.dp, Modifier.clip(RoundedCornerShape(14.dp)))
                    if (activity.smallImage.isNotBlank()) {
                        ActivityImage(activity.smallImage, 26.dp, Modifier.align(Alignment.BottomEnd).clip(CircleShape))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Line(activity.name, FontWeight.Bold)
                    if (activity.details.isNotBlank()) Line(activity.details)
                    if (activity.state.isNotBlank()) Line(activity.state)
                    when (activity.timerMode) {
                        TimerMode.NONE -> Unit
                        TimerMode.ELAPSED -> Line(stringResource(R.string.elapsed_fmt, Rules.formatDuration(passed)))
                        TimerMode.REMAINING -> Line(
                            stringResource(R.string.left_fmt, Rules.formatDuration(activity.minutes * 60L - passed)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Line(text: String, weight: FontWeight = FontWeight.Normal) =
    Text(text, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun ActivityImage(value: String, size: Dp, modifier: Modifier) {
    val box = modifier.size(size).background(MaterialTheme.colorScheme.surfaceContainer)
    if (value.startsWith("https://")) {
        AsyncImage(model = value, contentDescription = null, contentScale = ContentScale.Crop, modifier = box)
    } else {
        // Asset keys live in the Developer Portal and cannot be previewed here.
        Box(box, contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Image, contentDescription = value, modifier = Modifier.size(size / 2))
        }
    }
}
