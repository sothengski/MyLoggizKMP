package com.example.myloggizkmp.core.config

object AppConfig {
    var environment: String = ""
    var apiBaseUrl: String = ""
    var apiKey: String = ""

    val isDebug: Boolean get() = environment != "prod"
}
