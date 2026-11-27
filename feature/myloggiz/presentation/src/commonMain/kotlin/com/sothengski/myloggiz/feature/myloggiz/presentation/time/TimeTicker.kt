package com.sothengski.myloggiz.feature.myloggiz.presentation.time

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Tells screens when to refresh relative times such as "12 min ago". */
fun interface TimeTicker {
    /** Emits periodically, starting one period after collection begins. */
    fun ticks(): Flow<Unit>
}

/** Ticks once a minute, the finest unit the time labels show. */
class MinuteTicker : TimeTicker {
    override fun ticks(): Flow<Unit> = flow {
        while (true) {
            delay(60_000)
            emit(Unit)
        }
    }
}
