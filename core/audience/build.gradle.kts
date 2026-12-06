plugins {
    alias(libs.plugins.moralhazard.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Audience labels are Localized, so every module that shows them needs it too.
            api(projects.core.i18n)
        }
    }
}
