package com.neteinstein.moralhazard.ui

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.IsAdultConfirmedUseCase
import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.neteinstein.moralhazard.ui.navigation.AppNavigator
import com.neteinstein.moralhazard.ui.navigation.Route
import kotlinx.coroutines.flow.StateFlow

class AppViewModel(
    observeThemeMode: ObserveThemeModeUseCase,
    observeLanguageMode: ObserveLanguageModeUseCase,
    isAdultConfirmed: IsAdultConfirmedUseCase,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = observeThemeMode()
    val languageMode: StateFlow<LanguageMode> = observeLanguageMode()

    /**
     * Adults who already confirmed skip the age gate, but every session starts by asking who's in the room
     * (the hidden groups only last for the session); everyone else meets the age gate first.
     */
    val navigator = AppNavigator(start = if (isAdultConfirmed()) Route.Audience else Route.AgeGate)
}
