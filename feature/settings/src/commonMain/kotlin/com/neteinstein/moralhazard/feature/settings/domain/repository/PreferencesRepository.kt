package com.neteinstein.moralhazard.feature.settings.domain.repository

import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface PreferencesRepository {
    val themeMode: StateFlow<ThemeMode>

    val languageMode: StateFlow<LanguageMode>

    fun setThemeMode(mode: ThemeMode)

    fun setLanguageMode(mode: LanguageMode)
}
