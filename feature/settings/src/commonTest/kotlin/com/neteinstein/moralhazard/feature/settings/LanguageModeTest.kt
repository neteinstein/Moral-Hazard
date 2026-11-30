package com.neteinstein.moralhazard.feature.settings

import com.neteinstein.moralhazard.core.i18n.AppLanguage
import com.neteinstein.moralhazard.feature.settings.data.SettingsPreferencesRepository
import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class LanguageModeTest {
    @Test
    fun defaultsToSystemWhenNothingStored() {
        assertEquals(LanguageMode.System, SettingsPreferencesRepository(MapSettings()).languageMode.value)
    }

    @Test
    fun persistsAndEmitsSelectedLanguage() {
        val settings = MapSettings()
        SettingsPreferencesRepository(settings).setLanguageMode(LanguageMode.Portuguese)
        assertEquals(LanguageMode.Portuguese, SettingsPreferencesRepository(settings).languageMode.value)
    }

    @Test
    fun fallsBackToSystemOnCorruptValue() {
        val settings = MapSettings("settings.language_mode" to "Klingon")
        assertEquals(LanguageMode.System, SettingsPreferencesRepository(settings).languageMode.value)
    }

    @Test
    fun systemFollowsThePlatformLanguage() {
        assertEquals(AppLanguage.Pt, LanguageMode.System.resolve("pt"))
        assertEquals(AppLanguage.Pt, LanguageMode.System.resolve("PT-br"))
        assertEquals(AppLanguage.En, LanguageMode.System.resolve("en-GB"))
        assertEquals(AppLanguage.En, LanguageMode.System.resolve("de"))
    }

    @Test
    fun explicitChoiceIgnoresThePlatform() {
        assertEquals(AppLanguage.En, LanguageMode.English.resolve("pt"))
        assertEquals(AppLanguage.Pt, LanguageMode.Portuguese.resolve("en"))
    }
}
