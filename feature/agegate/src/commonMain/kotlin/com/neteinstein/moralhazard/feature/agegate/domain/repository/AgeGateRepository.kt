package com.neteinstein.moralhazard.feature.agegate.domain.repository

interface AgeGateRepository {
    /** True once the player has said they're an adult on this device. */
    fun isAdultConfirmed(): Boolean

    fun confirmAdult()
}
