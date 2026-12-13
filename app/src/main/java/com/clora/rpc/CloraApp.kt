package com.clora.rpc

import android.app.Application
import com.clora.rpc.data.AppRepository
import com.clora.rpc.discord.PresenceController

class CloraApp : Application() {
    val repository by lazy { AppRepository(this) }
    val presence by lazy { PresenceController(this) }
}
