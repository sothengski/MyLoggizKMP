plugins {
    alias(libs.plugins.convention.cmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.markdown)
        }
    }
}

// Screens in the feature modules read their copy from this module's strings.
compose.resources {
    publicResClass = true
}
