package com.neteinstein.moralhazard.feature.judge.data

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.Audience.Addiction
import com.neteinstein.moralhazard.core.audience.Audience.Companion.DISABILITY
import com.neteinstein.moralhazard.core.audience.Audience.Dwarfism
import com.neteinstein.moralhazard.core.audience.Audience.EthnicMinorities
import com.neteinstein.moralhazard.core.audience.Audience.Immigrants
import com.neteinstein.moralhazard.core.audience.Audience.IntellectualDisability
import com.neteinstein.moralhazard.core.audience.Audience.JewishPeople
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
 * The groups each case is about, so the players can hide them for the session (see [Audience]). Keyed by
 * card id; a card about no group in particular is left out. Like the moral-value tags, this is the in-repo
 * reading of each card: when you add or change a card, tag it here too. composeApp's AudienceTagsTest
 * checks the obvious words.
 */
internal val CASE_AUDIENCE: Map<String, Set<Audience>> = mapOf(
    "case-233" to setOf(PhysicalDisability, IntellectualDisability),
    "case-235" to DISABILITY,
    "case-236" to setOf(Dwarfism),
    "case-237" to DISABILITY,
    "case-238" to setOf(IntellectualDisability),
    "case-239" to setOf(PhysicalDisability),
    "case-241" to setOf(Obesity, MentalHealth),
    "case-242" to DISABILITY,
    "case-243" to setOf(EthnicMinorities),
    "case-244" to setOf(EthnicMinorities, Women),
    "case-247" to setOf(Immigrants),
    "case-248" to setOf(ReligiousPeople),
    "case-249" to setOf(EthnicMinorities),
    "case-250" to setOf(IntellectualDisability),
    "case-251" to setOf(IntellectualDisability),
    "case-253" to setOf(TransPeople),
    "case-256" to setOf(EthnicMinorities),
    "case-257" to setOf(VisibleDifferences),
    "case-258" to setOf(MentalHealth),
    "case-259" to setOf(VisibleDifferences),
    "case-261" to setOf(EthnicMinorities, Immigrants),
    "case-262" to setOf(JewishPeople),
    "case-263" to setOf(PoorOrHomeless),
    "case-264" to setOf(OlderPeople),
    "case-265" to DISABILITY,
    "case-266" to setOf(EthnicMinorities),
    "case-268" to setOf(Addiction),
    "case-269" to setOf(PoorOrHomeless),
    "case-271" to setOf(TransPeople, Women),
    "case-272" to setOf(TransPeople),
)
