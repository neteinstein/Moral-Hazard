package com.neteinstein.moralhazard.feature.agegate.domain.usecase

import com.neteinstein.moralhazard.feature.agegate.domain.repository.AgeGateRepository

class IsAdultConfirmedUseCase(private val repository: AgeGateRepository) {
    operator fun invoke(): Boolean = repository.isAdultConfirmed()
}

class ConfirmAdultUseCase(private val repository: AgeGateRepository) {
    operator fun invoke() = repository.confirmAdult()
}
