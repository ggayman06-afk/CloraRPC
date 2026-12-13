package com.clora.rpc.discord

import android.app.Activity
import com.clora.rpc.domain.PresenceActivity

/** Used when app/libs/discord_partner_sdk.aar is absent. */
object GatewayFactory {
    fun create(): PresenceGateway = object : PresenceGateway {
        override val available = false
        override fun attach(activity: Activity) = Unit
        override fun publish(
            applicationId: String, activity: PresenceActivity, startedAtSeconds: Long, onResult: (String?) -> Unit,
        ) = onResult("Discord Social SDK is not included in this build")
        override fun clear() = Unit
    }
}
