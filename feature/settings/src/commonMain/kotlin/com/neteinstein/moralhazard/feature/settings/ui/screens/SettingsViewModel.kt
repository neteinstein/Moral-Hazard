package com.neteinstein.moralhazard.feature.settings.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.ObserveHiddenAudienceUseCase
import com.neteinstein.moralhazard.core.audience.SetHiddenAudienceUseCase
import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.SetLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.SetThemeModeUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.System,
    val languageMode: LanguageMode = LanguageMode.System,
    /** The groups whose cards are hidden this session, in checklist order. */
    val hiddenAudience: List<Audience> = emptyList(),
)

class SettingsViewModel(
    observeThemeMode: ObserveThemeModeUseCase,
    observeLanguageMode: ObserveLanguageModeUseCase,
    observeHiddenAudience: ObserveHiddenAudienceUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setLanguageMode: SetLanguageModeUseCase,
    private val setHiddenAudience: SetHiddenAudienceUseCase,
) : ViewModel() {
    val state: StateFlow<SettingsUiState> = combine(observeThemeMode(), observeLanguageMode(), observeHiddenAudience(), ::uiState)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            uiState(observeThemeMode().value, observeLanguageMode().value, observeHiddenAudience().value),
        )

    fun onThemeModeSelected(mode: ThemeMode) = setThemeMode(mode)

    fun onLanguageModeSelected(mode: LanguageMode) = setLanguageMode(mode)

    /** Every card can come up again. */
    fun onShowAllAudience() = setHiddenAudience(emptySet())

    private fun uiState(theme: ThemeMode, language: LanguageMode, hidden: Set<Audience>) =
        SettingsUiState(theme, language, Audience.entries.filter { it in hidden })
}
