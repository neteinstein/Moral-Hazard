plugins {
    alias(libs.plugins.moralhazard.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Exposed so every feature can use Localized/AppLanguage in its domain and UI.
            api(projects.core.i18n)
        }
    }
}
