package com.neteinstein.moralhazard.feature.settings.data

import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode
import com.neteinstein.moralhazard.feature.settings.domain.repository.PreferencesRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persists preferences in platform key-value storage (SharedPreferences / NSUserDefaults / localStorage). */
class SettingsPreferencesRepository(private val settings: Settings) : PreferencesRepository {
    private val _themeMode = MutableStateFlow(read(KEY_THEME_MODE, ThemeMode.entries, ThemeMode.System))
    override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _languageMode = MutableStateFlow(read(KEY_LANGUAGE_MODE, LanguageMode.entries, LanguageMode.System))
    override val languageMode: StateFlow<LanguageMode> = _languageMode.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        settings.putString(KEY_THEME_MODE, mode.name)
        _themeMode.value = mode
    }

    override fun setLanguageMode(mode: LanguageMode) {
        settings.putString(KEY_LANGUAGE_MODE, mode.name)
        _languageMode.value = mode
    }

    /** Unknown or corrupt values fall back to [default] rather than crashing on start-up. */
    private fun <T : Enum<T>> read(key: String, entries: List<T>, default: T): T {
        val stored = settings.getStringOrNull(key) ?: return default
        return entries.firstOrNull { it.name == stored } ?: default
    }

    private companion object {
        const val KEY_THEME_MODE = "settings.theme_mode"
        const val KEY_LANGUAGE_MODE = "settings.language_mode"
    }
}
