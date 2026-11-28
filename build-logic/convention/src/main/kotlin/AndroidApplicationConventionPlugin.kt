import com.android.build.api.dsl.ApplicationExtension
import com.sothengski.myloggiz.convention.BASE_PACKAGE
import com.sothengski.myloggiz.convention.libs
import com.sothengski.myloggiz.convention.releaseSigning
import com.sothengski.myloggiz.convention.versionInt
import com.sothengski.myloggiz.convention.versionString
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/** The thin `:androidApp` shell. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
            }

            extensions.configure<ApplicationExtension> {
                namespace = BASE_PACKAGE
                compileSdk = libs.versionInt("projectCompileSdkVersion")

                defaultConfig {
                    applicationId = libs.versionString("projectApplicationId")
                    minSdk = libs.versionInt("projectMinSdkVersion")
                    targetSdk = libs.versionInt("projectTargetSdkVersion")
                    versionCode = libs.versionInt("projectVersionCode")
                    versionName = libs.versionString("projectVersionName")
                }
                packaging {
                    resources {
                        excludes += "/META-INF/{AL2.0,LGPL2.1}"
                    }
                }
                val signing = releaseSigning()
                if (signing != null) {
                    signingConfigs {
                        create("release") {
                            storeFile = signing.storeFile
                            storePassword = signing.storePassword
                            keyAlias = signing.keyAlias
                            keyPassword = signing.keyPassword
                        }
                    }
                }
                buildTypes {
                    getByName("release") {
                        isMinifyEnabled = true
                        isShrinkResources = true
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro",
                        )
                        if (signing != null) {
                            signingConfig = signingConfigs.getByName("release")
                        }
                    }
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
            }

            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
        }
    }
}
