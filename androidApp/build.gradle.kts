import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// ── Load .env ────────────────────────────────────────────────────────────────
val envProps = Properties()
val envFile = rootProject.file(".env")
if (envFile.exists()) {
    envFile.forEachLine { line ->
        val trimmed = line.trim()
        if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
            val idx = trimmed.indexOf('=')
            if (idx > 0) envProps[trimmed.substring(0, idx).trim()] = trimmed.substring(idx + 1).trim()
        }
    }
}
fun env(key: String, fallback: String = "") = envProps.getProperty(key, fallback)

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "com.example.myloggizkmp"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.example.myloggizkmp"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            buildConfigField("String", "ENV", "\"dev\"")
            buildConfigField("String", "API_BASE_URL", "\"${env("DEV_API_BASE_URL")}\"")
            buildConfigField("String", "API_KEY", "\"${env("DEV_API_KEY")}\"")
        }
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
            buildConfigField("String", "ENV", "\"staging\"")
            buildConfigField("String", "API_BASE_URL", "\"${env("STAGING_API_BASE_URL")}\"")
            buildConfigField("String", "API_KEY", "\"${env("STAGING_API_KEY")}\"")
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "ENV", "\"prod\"")
            buildConfigField("String", "API_BASE_URL", "\"${env("PROD_API_BASE_URL")}\"")
            buildConfigField("String", "API_KEY", "\"${env("PROD_API_KEY")}\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    signingConfigs {
        create("release") {
            val ksPath = env("KEYSTORE_PATH")
            if (ksPath.isNotEmpty()) {
                storeFile = rootProject.file(ksPath)
                storePassword = env("KEYSTORE_PASSWORD")
                keyAlias = env("KEY_ALIAS")
                keyPassword = env("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
