package com.neteinstein.moralhazard.feature.settings.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
)

class SettingsViewModel(
    observeThemeMode: ObserveThemeModeUseCase,
    observeLanguageMode: ObserveLanguageModeUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setLanguageMode: SetLanguageModeUseCase,
) : ViewModel() {
    val state: StateFlow<SettingsUiState> = combine(observeThemeMode(), observeLanguageMode(), ::SettingsUiState)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            SettingsUiState(observeThemeMode().value, observeLanguageMode().value),
        )

    fun onThemeModeSelected(mode: ThemeMode) = setThemeMode(mode)

    fun onLanguageModeSelected(mode: LanguageMode) = setLanguageMode(mode)
}
