package com.clora.rpc.discord

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.clora.rpc.domain.PresenceActivity
import com.clora.rpc.domain.Rules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class Status { IDLE, CONNECTING, ACTIVE, PREVIEW, ERROR }
enum class PresenceError { NO_APP_ID, NO_DISCORD, TIMEOUT, LOAD_FAILED, REJECTED }

data class PresenceState(
    val status: Status = Status.IDLE,
    val activity: PresenceActivity? = null,
    val startedAtMillis: Long = 0,
    val error: PresenceError? = null,
    val errorDetail: String = "",
) {
    val running get() = status == Status.ACTIVE || status == Status.PREVIEW || status == Status.CONNECTING
}

/** Process-wide owner of the presence session. */
class PresenceController(private val context: Context) {
    private val gateway: PresenceGateway = GatewayFactory.create()
    private val handler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(PresenceState())
    val state: StateFlow<PresenceState> = _state
    val sdkAvailable get() = gateway.available
    private var request = 0

    fun attach(activity: Activity) {
        runCatching { gateway.attach(activity) }
    }

    /** [onStarted] runs only when the activity is really running; its argument says if Discord got it. */
    fun start(applicationId: String, activity: PresenceActivity, onStarted: (sent: Boolean) -> Unit) {
        val id = ++request
        handler.removeCallbacksAndMessages(TIMEOUT)
        val now = System.currentTimeMillis()
        val startedAt = _state.value.takeIf { it.running }?.startedAtMillis ?: now

        if (!gateway.available) {
            _state.value = PresenceState(Status.PREVIEW, activity, startedAt)
            onStarted(false)
            return
        }
        if (!Rules.isValidApplicationId(applicationId)) return fail(PresenceError.NO_APP_ID)
        if (!discordInstalled()) return fail(PresenceError.NO_DISCORD)

        _state.value = PresenceState(Status.CONNECTING, activity, startedAt)
        handler.postAtTime(
            { if (id == request) { request++; fail(PresenceError.TIMEOUT) } },
            TIMEOUT, android.os.SystemClock.uptimeMillis() + 15_000,
        )
        try {
            gateway.publish(applicationId, activity, startedAt / 1000) { error ->
                if (id != request) return@publish // stopped or replaced meanwhile
                handler.removeCallbacksAndMessages(TIMEOUT)
                if (error == null) {
                    _state.value = PresenceState(Status.ACTIVE, activity, startedAt)
                    runCatching {
                        ContextCompat.startForegroundService(context, Intent(context, PresenceService::class.java))
                    }
                    onStarted(true)
                } else {
                    fail(PresenceError.REJECTED, error)
                }
            }
        } catch (e: UnsatisfiedLinkError) {
            fail(PresenceError.LOAD_FAILED)
        } catch (e: Exception) {
            fail(PresenceError.REJECTED, e.message.orEmpty())
        }
    }

    fun stop() {
        reset()
        _state.value = PresenceState()
    }

    private fun fail(error: PresenceError, detail: String = "") {
        reset()
        _state.value = PresenceState(Status.ERROR, error = error, errorDetail = detail)
    }

    private fun reset() {
        request++
        handler.removeCallbacksAndMessages(TIMEOUT)
        runCatching { gateway.clear() }
        context.stopService(Intent(context, PresenceService::class.java))
    }

    private fun discordInstalled(): Boolean = try {
        context.packageManager.getPackageInfo("com.discord", 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    private companion object { val TIMEOUT = Any() }
}
