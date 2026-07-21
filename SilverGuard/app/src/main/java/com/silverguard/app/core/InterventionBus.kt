package com.silverguard.app.core

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object InterventionBus {

    private val _events = MutableSharedFlow<InterventionEvent>(
        extraBufferCapacity = 16,
        replay = 0
    )

    val events: SharedFlow<InterventionEvent> = _events.asSharedFlow()

    suspend fun emit(event: InterventionEvent) {
        _events.emit(event)
    }
}
