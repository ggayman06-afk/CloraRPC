package com.clora.rpc.data

import android.content.Context
import com.clora.rpc.domain.*
import org.json.JSONArray
import org.json.JSONObject

/** Local persistence: one JSON document in private SharedPreferences. */
class AppRepository(context: Context) {
    private val prefs = context.getSharedPreferences("clora", Context.MODE_PRIVATE)

    /** Returns the data and whether a corrupt document had to be reset. */
    fun load(): Pair<AppData, Boolean> {
        val raw = prefs.getString(KEY, null) ?: return AppData() to false
        return try {
            decode(JSONObject(raw)) to false
        } catch (e: Exception) {
            prefs.edit().putString("${KEY}_backup", raw).remove(KEY).apply()
            AppData() to true
        }
    }

    fun save(data: AppData): Boolean = prefs.edit().putString(KEY, encode(data).toString()).commit()

    private fun encode(d: AppData) = JSONObject()
        .put("draft", encode(d.draft))
        .put("applicationId", d.applicationId)
        .put("darkMode", d.darkMode)
        .put("presets", JSONArray(d.presets.map {
            JSONObject().put("id", it.id).put("title", it.title).put("activity", encode(it.activity))
        }))
        .put("history", JSONArray(d.history.map {
            JSONObject().put("time", it.timeMillis).put("sent", it.sent).put("activity", encode(it.activity))
        }))

    private fun encode(a: PresenceActivity) = JSONObject()
        .put("type", a.type.name).put("name", a.name).put("details", a.details).put("state", a.state)
        .put("largeImage", a.largeImage).put("smallImage", a.smallImage)
        .put("timerMode", a.timerMode.name).put("minutes", a.minutes)

    private fun decode(o: JSONObject) = AppData(
        draft = activity(o.getJSONObject("draft")),
        applicationId = o.optString("applicationId"),
        darkMode = o.optBoolean("darkMode", true),
        presets = o.getJSONArray("presets").objects().map {
            Preset(it.getString("id"), it.getString("title"), activity(it.getJSONObject("activity")))
        },
        history = o.getJSONArray("history").objects().map {
            HistoryEntry(it.getLong("time"), it.getBoolean("sent"), activity(it.getJSONObject("activity")))
        },
    )

    private fun activity(o: JSONObject) = PresenceActivity(
        type = ActivityType.valueOf(o.getString("type")),
        name = o.getString("name"),
        details = o.optString("details"),
        state = o.optString("state"),
        largeImage = o.optString("largeImage"),
        smallImage = o.optString("smallImage"),
        timerMode = TimerMode.valueOf(o.getString("timerMode")),
        minutes = o.optInt("minutes", 30),
    )

    private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }

    private companion object { const val KEY = "data" }
}
