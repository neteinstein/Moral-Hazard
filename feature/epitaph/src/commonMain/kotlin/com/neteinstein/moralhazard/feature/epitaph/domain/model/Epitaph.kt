package com.neteinstein.moralhazard.feature.epitaph.domain.model

import com.neteinstein.moralhazard.core.i18n.Localized

data class Epitaph(
    val heading: Localized,
    val body: Localized,
    val dates: Localized,
    val closer: Localized,
)

/** Building blocks; `{name}` in [openers] is replaced with the deceased-to-be. */
data class EpitaphFragments(
    val openers: List<Localized>,
    val bodies: List<Localized>,
    val dates: List<Localized>,
    val closers: List<Localized>,
)
