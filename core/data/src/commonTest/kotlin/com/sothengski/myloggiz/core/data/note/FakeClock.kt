package com.sothengski.myloggiz.core.data.note

import kotlin.time.Clock
import kotlin.time.Instant

/** A [Clock] that reads [now] until a test moves it. */
class FakeClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}
