plugins {
    alias(libs.plugins.convention.cmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            // Error messages are UiText, so features can show them from a ViewModel.
            implementation(projects.core.presentation)
            implementation(libs.jetbrains.markdown)
        }
    }
}

// Screens in the feature modules read their copy from this module's strings.
compose.resources {
    publicResClass = true
}
