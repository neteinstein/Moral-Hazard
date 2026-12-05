package com.neteinstein.moralhazard.feature.yesorno.domain.repository

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Question
import com.neteinstein.moralhazard.feature.yesorno.domain.model.VerdictCopy

interface QuestionRepository {
    fun questions(): List<Question>

    /** The "Yes" answer of plain yes/no cards, so the summary can count confessions. */
    fun yes(): Localized

    /** Lines that push the player to justify an answer out loud. */
    fun whyPrompts(): List<Localized>

    fun verdicts(): VerdictCopy
}
