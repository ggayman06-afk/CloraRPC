package com.clora.rpc.discord

internal object NativeBridge {
    fun interface Callback {
        fun onResult(success: Boolean, message: ByteArray)
    }

    init {
        System.loadLibrary("clora_presence")
    }

    external fun update(
        applicationId: Long, type: Int,
        name: ByteArray, details: ByteArray, state: ByteArray,
        largeImage: ByteArray, smallImage: ByteArray,
        start: Long, end: Long, callback: Callback,
    )
    external fun clear()
    external fun runCallbacks()
}
