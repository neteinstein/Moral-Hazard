package com.neteinstein.moralhazard.feature.honest.data

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.Audience.Addiction
import com.neteinstein.moralhazard.core.audience.Audience.Companion.DISABILITY
import com.neteinstein.moralhazard.core.audience.Audience.EthnicMinorities
import com.neteinstein.moralhazard.core.audience.Audience.Immigrants
import com.neteinstein.moralhazard.core.audience.Audience.MentalHealth
import com.neteinstein.moralhazard.core.audience.Audience.Obesity
import com.neteinstein.moralhazard.core.audience.Audience.OlderPeople
import com.neteinstein.moralhazard.core.audience.Audience.PoorOrHomeless
import com.neteinstein.moralhazard.core.audience.Audience.ReligiousPeople
import com.neteinstein.moralhazard.core.audience.Audience.TransPeople
import com.neteinstein.moralhazard.core.audience.Audience.VisibleDifferences
import com.neteinstein.moralhazard.core.audience.Audience.Women

/**
 * The groups each confession is about, so the players can hide them for the session (see [Audience]). Keyed by
 * card id; a card about no group in particular is left out. Like the moral-value tags, this is the in-repo
 * reading of each card: when you add or change a card, tag it here too. composeApp's AudienceTagsTest
 * checks the obvious words.
 */
internal val CONFESSION_AUDIENCE: Map<String, Set<Audience>> = mapOf(
    "confession-195" to DISABILITY,
    "confession-196" to DISABILITY + MentalHealth + VisibleDifferences,
    "confession-197" to DISABILITY,
    "confession-198" to DISABILITY,
    "confession-199" to DISABILITY,
    "confession-200" to DISABILITY,
    "confession-201" to DISABILITY + VisibleDifferences,
    "confession-202" to setOf(Obesity),
    "confession-203" to DISABILITY,
    "confession-205" to setOf(EthnicMinorities),
    "confession-207" to setOf(EthnicMinorities, Immigrants, ReligiousPeople),
    "confession-208" to setOf(PoorOrHomeless),
    "confession-212" to setOf(Immigrants),
    "confession-213" to setOf(ReligiousPeople),
    "confession-214" to setOf(EthnicMinorities, Women),
    "confession-215" to setOf(TransPeople),
    "confession-218" to setOf(EthnicMinorities),
    "confession-220" to setOf(MentalHealth),
    "confession-221" to setOf(VisibleDifferences),
    "confession-223" to setOf(Immigrants),
    "confession-225" to setOf(PoorOrHomeless),
    "confession-226" to setOf(OlderPeople),
    "confession-230" to setOf(Addiction),
)
