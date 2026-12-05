package com.neteinstein.moralhazard.feature.agegate.data

import com.neteinstein.moralhazard.feature.agegate.domain.repository.AgeGateRepository
import com.russhwolf.settings.Settings

/** Remembers the adult confirmation in platform key-value storage, so adults are only asked once per device. */
class SettingsAgeGateRepository(private val settings: Settings) : AgeGateRepository {
    override fun isAdultConfirmed(): Boolean = settings.getBoolean(KEY_ADULT, false)

    override fun confirmAdult() = settings.putBoolean(KEY_ADULT, true)

    private companion object {
        const val KEY_ADULT = "agegate.adult_confirmed"
    }
}
