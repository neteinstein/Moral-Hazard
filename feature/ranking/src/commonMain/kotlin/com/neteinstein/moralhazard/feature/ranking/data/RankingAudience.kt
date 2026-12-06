package com.neteinstein.moralhazard.feature.ranking.data

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.Audience.Autism
import com.neteinstein.moralhazard.core.audience.Audience.BlindOrDeaf
import com.neteinstein.moralhazard.core.audience.Audience.Companion.DISABILITY
import com.neteinstein.moralhazard.core.audience.Audience.Dwarfism
import com.neteinstein.moralhazard.core.audience.Audience.EthnicMinorities
import com.neteinstein.moralhazard.core.audience.Audience.Immigrants
import com.neteinstein.moralhazard.core.audience.Audience.MentalHealth
import com.neteinstein.moralhazard.core.audience.Audience.Obesity
import com.neteinstein.moralhazard.core.audience.Audience.OlderPeople
import com.neteinstein.moralhazard.core.audience.Audience.PhysicalDisability
import com.neteinstein.moralhazard.core.audience.Audience.PoorOrHomeless
import com.neteinstein.moralhazard.core.audience.Audience.ReligiousPeople
import com.neteinstein.moralhazard.core.audience.Audience.TransPeople
import com.neteinstein.moralhazard.core.audience.Audience.VisibleDifferences
import com.neteinstein.moralhazard.core.audience.Audience.Women

/**
 * The groups each card is about, so the players can hide them for the session (see [Audience]). Keyed by
 * card id; a card about no group in particular is left out. Like the moral-value tags, this is the in-repo
 * reading of each card: when you add or change a card, tag it here too. composeApp's AudienceTagsTest
 * checks the obvious words.
 */
internal val RANKING_AUDIENCE: Map<String, Set<Audience>> = mapOf(
    "ranking-179" to DISABILITY + Obesity,
    "ranking-180" to DISABILITY,
    "ranking-181" to setOf(Obesity, PhysicalDisability, BlindOrDeaf, Autism, PoorOrHomeless),
    "ranking-182" to setOf(Dwarfism, Obesity, PhysicalDisability, BlindOrDeaf, Autism, OlderPeople),
    "ranking-183" to setOf(Dwarfism, Obesity, PhysicalDisability, Autism, MentalHealth),
    "ranking-184" to setOf(Dwarfism, Obesity, PhysicalDisability, MentalHealth, VisibleDifferences),
    "ranking-185" to DISABILITY,
    "ranking-186" to DISABILITY,
    "ranking-187" to DISABILITY + VisibleDifferences + OlderPeople + EthnicMinorities + Women,
    "ranking-188" to setOf(EthnicMinorities, Women),
    "ranking-189" to setOf(VisibleDifferences, EthnicMinorities, Immigrants, PoorOrHomeless),
    "ranking-190" to setOf(EthnicMinorities, ReligiousPeople),
    "ranking-191" to setOf(MentalHealth, EthnicMinorities, TransPeople),
    "ranking-192" to setOf(MentalHealth, EthnicMinorities, TransPeople),
    "ranking-193" to setOf(VisibleDifferences, OlderPeople, EthnicMinorities, Immigrants, PoorOrHomeless),
    "ranking-194" to setOf(EthnicMinorities),
)
