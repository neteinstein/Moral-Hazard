package com.neteinstein.moralhazard.feature.dilemma.domain.repository

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Dilemma
import com.neteinstein.moralhazard.feature.dilemma.domain.model.VerdictCopy

interface DilemmaRepository {
    fun dilemmas(): List<Dilemma>

    /** Questions to sit with after answering a dilemma from [deck]. Never empty. */
    fun reflections(deck: Deck): List<Localized>

    /** The copy for the end-of-round portrait. */
    fun verdicts(): VerdictCopy
}
