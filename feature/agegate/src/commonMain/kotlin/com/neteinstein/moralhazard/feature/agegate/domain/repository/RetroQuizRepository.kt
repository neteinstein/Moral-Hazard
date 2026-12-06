package com.neteinstein.moralhazard.feature.agegate.domain.repository

import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroQuestion

interface RetroQuizRepository {
    /** One question per [com.neteinstein.moralhazard.feature.agegate.domain.model.RetroObject]. */
    fun questions(): List<RetroQuestion>
}
