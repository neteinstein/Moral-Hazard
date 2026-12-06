package com.neteinstein.moralhazard.feature.yesorno.data

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.Audience.Addiction
import com.neteinstein.moralhazard.core.audience.Audience.BlindOrDeaf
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
 * The groups each card is about, so the players can hide them for the session (see [Audience]). Keyed by
 * card id; a card about no group in particular is left out. Like the moral-value tags, this is the in-repo
 * reading of each card: when you add or change a card, tag it here too. composeApp's AudienceTagsTest
 * checks the obvious words.
 */
internal val QUESTION_AUDIENCE: Map<String, Set<Audience>> = mapOf(
    "question-61" to setOf(Dwarfism),
    "question-62" to DISABILITY,
    "question-63" to DISABILITY,
    "question-65" to setOf(IntellectualDisability),
    "question-66" to DISABILITY,
    "question-67" to setOf(PhysicalDisability),
    "question-68" to DISABILITY,
    "question-70" to setOf(EthnicMinorities),
    "question-71" to setOf(PoorOrHomeless),
    "question-72" to setOf(PhysicalDisability, BlindOrDeaf),
    "question-73" to setOf(Obesity),
    "question-75" to setOf(MentalHealth),
    "question-76" to setOf(PhysicalDisability),
    "question-78" to setOf(IntellectualDisability),
    "question-79" to setOf(OlderPeople),
    "question-80" to setOf(IntellectualDisability),
    "question-81" to setOf(PoorOrHomeless),
    "question-82" to DISABILITY,
    "question-83" to setOf(VisibleDifferences),
    "question-84" to setOf(PhysicalDisability),
    "question-85" to DISABILITY,
    "question-86" to setOf(EthnicMinorities),
    "question-88" to setOf(EthnicMinorities, Immigrants),
    "question-90" to setOf(EthnicMinorities, Immigrants),
    "question-91" to setOf(EthnicMinorities, Women),
    "question-94" to setOf(EthnicMinorities, Immigrants, ReligiousPeople),
    "question-96" to setOf(PoorOrHomeless),
    "question-98" to setOf(Women),
    "question-99" to setOf(ReligiousPeople),
    "question-100" to setOf(IntellectualDisability),
    "question-101" to setOf(Immigrants),
    "question-102" to setOf(EthnicMinorities),
    "question-105" to setOf(EthnicMinorities, Immigrants),
    "question-109" to setOf(TransPeople),
    "question-112" to setOf(EthnicMinorities),
    "question-114" to setOf(MentalHealth),
    "question-115" to setOf(VisibleDifferences),
    "question-117" to setOf(Immigrants),
    "question-118" to setOf(JewishPeople),
    "question-119" to setOf(PoorOrHomeless),
    "question-120" to DISABILITY + OlderPeople,
    "question-121" to DISABILITY,
    "question-124" to setOf(Addiction),
    "question-125" to setOf(PoorOrHomeless),
    "question-127" to setOf(TransPeople),
    "question-128" to setOf(TransPeople),
)
