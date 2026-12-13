package com.clora.rpc.domain

enum class ValidationError {
    NAME_REQUIRED, NAME_TOO_LONG, DETAILS_LENGTH, STATE_LENGTH, IMAGE_TOO_LONG, IMAGE_NOT_HTTPS, MINUTES_RANGE
}

object Rules {
    const val HISTORY_LIMIT = 50

    fun validate(input: PresenceActivity): List<ValidationError> {
        val a = input.trimmed()
        return buildList {
            if (a.name.isEmpty()) add(ValidationError.NAME_REQUIRED)
            if (a.name.length > 128) add(ValidationError.NAME_TOO_LONG)
            if (a.details.isNotEmpty() && a.details.length !in 2..128) add(ValidationError.DETAILS_LENGTH)
            if (a.state.isNotEmpty() && a.state.length !in 2..128) add(ValidationError.STATE_LENGTH)
            val images = listOf(a.largeImage, a.smallImage)
            if (images.any { it.length > 256 }) add(ValidationError.IMAGE_TOO_LONG)
            if (images.any { "://" in it && !it.startsWith("https://") }) add(ValidationError.IMAGE_NOT_HTTPS)
            if (a.timerMode == TimerMode.REMAINING && a.minutes !in 1..1440) add(ValidationError.MINUTES_RANGE)
        }
    }

    fun isValidApplicationId(id: String) =
        id.length in 17..20 && id.all { it in '0'..'9' } && id.toULongOrNull() != null

    /** Replaces the preset with the same id, or adds it at the top. */
    fun upsert(presets: List<Preset>, preset: Preset): List<Preset> =
        if (presets.any { it.id == preset.id }) presets.map { if (it.id == preset.id) preset else it }
        else listOf(preset) + presets

    /** Newest first; pressing Update repeatedly on the same activity keeps one entry. */
    fun addHistory(history: List<HistoryEntry>, entry: HistoryEntry): List<HistoryEntry> {
        val rest = if (history.firstOrNull()?.activity == entry.activity) history.drop(1) else history
        return (listOf(entry) + rest).take(HISTORY_LIMIT)
    }

    fun formatDuration(seconds: Long): String {
        val s = seconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        fun two(v: Long) = v.toString().padStart(2, '0')
        return if (h > 0) "$h:${two(m)}:${two(sec)}" else "${two(m)}:${two(sec)}"
    }
}
