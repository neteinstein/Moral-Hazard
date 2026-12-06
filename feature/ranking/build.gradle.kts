plugins {
    alias(libs.plugins.moralhazard.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.audience)
        }
    }
}
