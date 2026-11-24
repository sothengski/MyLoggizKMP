plugins {
    alias(libs.plugins.convention.cmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(libs.jetbrains.lifecycle.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
