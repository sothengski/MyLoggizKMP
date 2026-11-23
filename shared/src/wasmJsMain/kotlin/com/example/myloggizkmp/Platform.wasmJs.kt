package com.example.myloggizkmp

import kotlin.random.Random

class WasmPlatform : Platform {
    override val name: String = "Web (Wasm)"
}

actual fun getPlatform(): Platform = WasmPlatform()

actual fun uuid(): String {
    val hex = "0123456789abcdef"
    fun segment(length: Int) = CharArray(length) { hex[Random.nextInt(16)] }.concatToString()
    val variant = hex[Random.nextInt(4) + 8] // one of 8, 9, a, b per RFC 4122
    return "${segment(8)}-${segment(4)}-4${segment(3)}-$variant${segment(3)}-${segment(12)}"
}
