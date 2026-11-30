package com.neteinstein.moralhazard.feature.settings.domain.usecase

import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveLanguageModeUseCase(private val repository: PreferencesRepository) {
    operator fun invoke(): StateFlow<LanguageMode> = repository.languageMode
}

class SetLanguageModeUseCase(private val repository: PreferencesRepository) {
    operator fun invoke(mode: LanguageMode) = repository.setLanguageMode(mode)
}
