package com.example.myloggizkmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform