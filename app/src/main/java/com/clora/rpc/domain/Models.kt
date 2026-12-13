package com.clora.rpc.domain

enum class ActivityType { PLAYING, WATCHING, LISTENING }
enum class TimerMode { NONE, ELAPSED, REMAINING }

data class PresenceActivity(
    val type: ActivityType = ActivityType.PLAYING,
    val name: String = "Clora RPC",
    val details: String = "",
    val state: String = "",
    val largeImage: String = "",
    val smallImage: String = "",
    val timerMode: TimerMode = TimerMode.ELAPSED,
    val minutes: Int = 30,
) {
    fun trimmed() = copy(
        name = name.trim(), details = details.trim(), state = state.trim(),
        largeImage = largeImage.trim(), smallImage = smallImage.trim(),
    )
}

data class Preset(val id: String, val title: String, val activity: PresenceActivity)

data class HistoryEntry(val timeMillis: Long, val sent: Boolean, val activity: PresenceActivity)

data class AppData(
    val draft: PresenceActivity = PresenceActivity(),
    val presets: List<Preset> = emptyList(),
    val history: List<HistoryEntry> = emptyList(),
    val applicationId: String = "",
    val darkMode: Boolean = true,
)
