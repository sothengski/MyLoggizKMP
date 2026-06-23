package com.example.myloggizkmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
expect fun uuid(): String

fun currentTimeMillis(): Long = kotlin.time.Clock.System.now().toEpochMilliseconds()
