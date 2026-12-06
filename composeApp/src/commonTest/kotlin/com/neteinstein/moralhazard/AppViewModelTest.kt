package com.neteinstein.moralhazard

import com.neteinstein.moralhazard.feature.agegate.data.SettingsAgeGateRepository
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.IsAdultConfirmedUseCase
import com.neteinstein.moralhazard.feature.settings.data.SettingsPreferencesRepository
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.neteinstein.moralhazard.ui.AppViewModel
import com.neteinstein.moralhazard.ui.navigation.Route
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class AppViewModelTest {
    private val settings = MapSettings()

    private fun viewModel(): AppViewModel {
        val preferences = SettingsPreferencesRepository(settings)
        return AppViewModel(
            ObserveThemeModeUseCase(preferences),
            ObserveLanguageModeUseCase(preferences),
            IsAdultConfirmedUseCase(SettingsAgeGateRepository(settings)),
        )
    }

    @Test
    fun newPlayersMeetTheAgeGate() {
        assertEquals(Route.AgeGate, viewModel().navigator.current)
    }

    @Test
    fun confirmedAdultsAreAskedAboutTheirAudienceEverySession() {
        SettingsAgeGateRepository(settings).confirmAdult()
        assertEquals(listOf<Route>(Route.Audience), viewModel().navigator.backStack.toList())
    }
}
