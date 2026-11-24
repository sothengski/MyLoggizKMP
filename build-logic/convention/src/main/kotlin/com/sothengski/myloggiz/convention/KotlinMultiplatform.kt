package com.sothengski.myloggiz.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Android + iOS targets for every KMP module.
 * Only iosArm64 and iosSimulatorArm64: no x86_64 simulator, no desktop, no web.
 */
internal fun Project.configureKotlinMultiplatform() {
    group = pathToGroup()

    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
            namespace = pathToPackageName()
            compileSdk = libs.versionInt("projectCompileSdkVersion")
            minSdk = libs.versionInt("projectMinSdkVersion")

            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }

            // commonTest + androidHostTest → testAndroidHostTest (JVM, no device)
            withHostTest {}
        }

        iosArm64()
        iosSimulatorArm64()

        compilerOptions {
            freeCompilerArgs.addAll(
                "-Xexpect-actual-classes",
                "-opt-in=kotlin.RequiresOptIn",
                "-opt-in=kotlin.time.ExperimentalTime",
            )
        }
    }
}
