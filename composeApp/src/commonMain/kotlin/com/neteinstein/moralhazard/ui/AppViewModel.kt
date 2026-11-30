package com.neteinstein.moralhazard.ui

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.neteinstein.moralhazard.ui.navigation.AppNavigator
import kotlinx.coroutines.flow.StateFlow

class AppViewModel(
    observeThemeMode: ObserveThemeModeUseCase,
    observeLanguageMode: ObserveLanguageModeUseCase,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = observeThemeMode()
    val languageMode: StateFlow<LanguageMode> = observeLanguageMode()
    val navigator = AppNavigator()
}
