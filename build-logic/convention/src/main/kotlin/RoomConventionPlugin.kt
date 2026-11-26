import androidx.room.gradle.RoomExtension
import com.sothengski.myloggiz.convention.libs
import com.sothengski.myloggiz.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Room KMP with KSP for a database module. Apply together with `kmp.library`.
 * Room's compiler runs per target: Android, iosArm64 and iosSimulatorArm64
 * (the only targets this project has). Exported schemas go to `schemas/`.
 */
class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.google.devtools.ksp")
                apply("androidx.room")
            }

            extensions.configure<RoomExtension> {
                schemaDirectory("$projectDir/schemas")
            }

            dependencies {
                "commonMainApi"(libs.library("androidx-room-runtime"))
                "commonMainApi"(libs.library("androidx-sqlite-bundled"))

                listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64").forEach { configuration ->
                    configuration(libs.library("androidx-room-compiler"))
                }
            }
        }
    }
}
