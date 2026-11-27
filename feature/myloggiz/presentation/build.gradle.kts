plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.files)
            implementation(projects.feature.myloggiz.domain)
            implementation(libs.kotlinx.datetime)
        }
    }
}
