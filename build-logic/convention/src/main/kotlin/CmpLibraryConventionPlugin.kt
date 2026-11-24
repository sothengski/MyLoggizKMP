import com.sothengski.myloggiz.convention.configureComposeMultiplatform
import com.sothengski.myloggiz.convention.libs
import com.sothengski.myloggiz.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** `kmp.library` + Compose Multiplatform (core:presentation, core:designsystem). */
class CmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.sothengski.myloggiz.convention.kmp.library")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.compose")
            }

            configureComposeMultiplatform()

            dependencies {
                "commonMainImplementation"(libs.library("jetbrains-compose-runtime"))
                "commonMainImplementation"(libs.library("jetbrains-compose-foundation"))
                "commonMainImplementation"(libs.library("jetbrains-compose-ui"))
                "commonMainImplementation"(libs.library("jetbrains-compose-material3"))
                "commonMainImplementation"(libs.library("jetbrains-compose-components-resources"))
                "commonMainImplementation"(libs.library("jetbrains-compose-ui-tooling-preview"))

                // Android previews: KMP modules have no build types, so no debugImplementation.
                "androidMainImplementation"(libs.library("androidx-compose-ui-tooling"))
            }
        }
    }
}
