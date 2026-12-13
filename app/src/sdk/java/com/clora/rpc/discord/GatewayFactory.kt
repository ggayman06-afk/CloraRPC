package com.clora.rpc.discord

import android.app.Activity
import android.os.Handler
import android.os.Looper
import com.clora.rpc.domain.PresenceActivity
import com.clora.rpc.domain.TimerMode
import com.discord.socialsdk.DiscordSocialSdkInit

object GatewayFactory {
    fun create(): PresenceGateway = SocialSdkGateway()
}

/** Calls the official SDK over RPC to the installed Discord app. No login, token or OAuth. */
private class SocialSdkGateway : PresenceGateway {
    override val available = true
    private val handler = Handler(Looper.getMainLooper())
    private var pumping = false
    private val pump = object : Runnable {
        override fun run() {
            if (!pumping) return
            NativeBridge.runCallbacks()
            handler.postDelayed(this, 100)
        }
    }

    override fun attach(activity: Activity) = DiscordSocialSdkInit.setEngineActivity(activity)

    override fun publish(
        applicationId: String, activity: PresenceActivity, startedAtSeconds: Long, onResult: (String?) -> Unit,
    ) {
        val end = startedAtSeconds + activity.minutes * 60L
        NativeBridge.update(
            applicationId.toULong().toLong(),
            activity.type.ordinal,
            activity.name.bytes(), activity.details.bytes(), activity.state.bytes(),
            activity.largeImage.bytes(), activity.smallImage.bytes(),
            if (activity.timerMode == TimerMode.ELAPSED) startedAtSeconds else 0L,
            if (activity.timerMode == TimerMode.REMAINING) end else 0L,
            NativeBridge.Callback { success, message ->
                onResult(if (success) null else String(message, Charsets.UTF_8))
            },
        )
        if (!pumping) {
            pumping = true
            handler.post(pump)
        }
    }

    override fun clear() {
        if (!pumping) return
        NativeBridge.clear()
        NativeBridge.runCallbacks() // flush the clear request
        pumping = false
        handler.removeCallbacks(pump)
    }

    private fun String.bytes() = toByteArray(Charsets.UTF_8)
}
