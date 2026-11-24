import com.sothengski.myloggiz.convention.libs
import com.sothengski.myloggiz.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** `cmp.library` + presentation stack (Koin, lifecycle, saved state, navigation). */
class CmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.sothengski.myloggiz.convention.cmp.library")
            }

            dependencies {
                "commonMainImplementation"(project(":core:domain"))
                "commonMainImplementation"(project(":core:presentation"))
                "commonMainImplementation"(project(":core:designsystem"))

                "commonMainImplementation"(libs.library("koin-core"))
                "commonMainImplementation"(libs.library("koin-compose"))
                "commonMainImplementation"(libs.library("koin-compose-viewmodel"))

                "commonMainImplementation"(libs.library("jetbrains-lifecycle-viewmodel"))
                "commonMainImplementation"(libs.library("jetbrains-compose-viewmodel"))
                "commonMainImplementation"(libs.library("jetbrains-lifecycle-compose"))
                "commonMainImplementation"(libs.library("jetbrains-lifecycle-viewmodel-savedstate"))
                "commonMainImplementation"(libs.library("jetbrains-savedstate"))
                "commonMainImplementation"(libs.library("jetbrains-bundle"))
                "commonMainImplementation"(libs.library("jetbrains-compose-navigation"))
            }
        }
    }
}
