package com.capma.bus

import com.capma.data.NetworkEvent
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * Global runtime event bus.
 * VPN emits → processors consume.
 */
object CapmaRuntimeBus {

    private val _networkEvents = MutableSharedFlow<NetworkEvent>(
        replay = 0,
        extraBufferCapacity = 512,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val networkEvents: SharedFlow<NetworkEvent> = _networkEvents

    fun emit(event: NetworkEvent) {
        _networkEvents.tryEmit(event)
    }
}