package com.sothengski.myloggiz.convention

import org.gradle.api.Project
import java.io.File
import java.util.Properties

/** The upload key that signs Play release builds. Never committed. */
internal data class ReleaseSigning(
    val storeFile: File,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

/**
 * Reads the upload key from `keystore.properties` at the repo root (local builds) or, when that
 * file is missing, from the `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`,
 * `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` environment variables (CI).
 *
 * Returns null when neither is complete, so release builds stay unsigned and debug builds and CI
 * jobs without the secrets keep working.
 */
internal fun Project.releaseSigning(): ReleaseSigning? {
    val propertiesFile = rootProject.file("keystore.properties")
    val properties: Properties? = if (propertiesFile.isFile) {
        Properties().apply { propertiesFile.inputStream().use { load(it) } }
    } else {
        null
    }

    fun values(key: String, env: String): String? {
        val value = if (properties != null) {
            properties.getProperty(key)
        } else {
            providers.environmentVariable(env).orNull
        }
        return value?.takeIf { it.isNotBlank() }
    }

    val storePath = values("storeFile", "ANDROID_KEYSTORE_PATH") ?: return null
    return ReleaseSigning(
        storeFile = rootProject.file(storePath),
        storePassword = values("storePassword", "ANDROID_KEYSTORE_PASSWORD") ?: return null,
        keyAlias = values("keyAlias", "ANDROID_KEY_ALIAS") ?: return null,
        keyPassword = values("keyPassword", "ANDROID_KEY_PASSWORD") ?: return null,
    )
}
