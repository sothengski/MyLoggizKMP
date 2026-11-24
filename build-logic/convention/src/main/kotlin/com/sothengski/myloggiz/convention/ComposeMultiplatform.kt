package com.sothengski.myloggiz.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureComposeMultiplatform() {
    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
            // Required for Compose Multiplatform resources on Android.
            androidResources {
                enable = true
            }
        }
    }

    extensions.configure<ComposeExtension> {
        extensions.configure<ResourcesExtension> {
            // Several modules share a name (presentation, data, …): derive the
            // generated Res package from the full module path so they never clash.
            packageOfResClass = "${pathToPackageName()}.generated.resources"
        }
    }
}
