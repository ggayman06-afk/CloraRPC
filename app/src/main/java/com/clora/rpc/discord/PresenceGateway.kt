package com.clora.rpc.discord

import android.app.Activity
import com.clora.rpc.domain.PresenceActivity

/** The only door to Discord. Implementations use the official Social SDK or do nothing. */
interface PresenceGateway {
    /** False when the build has no official SDK: the app then runs as a local preview. */
    val available: Boolean
    fun attach(activity: Activity)
    /** [onResult] receives null on success, or Discord's error message. Main thread only. */
    fun publish(applicationId: String, activity: PresenceActivity, startedAtSeconds: Long, onResult: (String?) -> Unit)
    fun clear()
}
