plugins {
    alias(libs.plugins.convention.cmp.application)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.files)

            implementation(projects.feature.myloggiz.domain)
            implementation(projects.feature.myloggiz.data)
            implementation(projects.feature.myloggiz.presentation)

            implementation(projects.feature.search.domain)
            implementation(projects.feature.search.data)
            implementation(projects.feature.search.presentation)
        }
    }
}
