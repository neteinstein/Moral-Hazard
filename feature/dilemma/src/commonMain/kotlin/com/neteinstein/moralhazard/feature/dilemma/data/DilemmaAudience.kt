package com.neteinstein.moralhazard.feature.dilemma.data

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.Audience.Addiction
import com.neteinstein.moralhazard.core.audience.Audience.Autism
import com.neteinstein.moralhazard.core.audience.Audience.BlindOrDeaf
import com.neteinstein.moralhazard.core.audience.Audience.Companion.DISABILITY
import com.neteinstein.moralhazard.core.audience.Audience.Dwarfism
import com.neteinstein.moralhazard.core.audience.Audience.EthnicMinorities
import com.neteinstein.moralhazard.core.audience.Audience.GenderNonConforming
import com.neteinstein.moralhazard.core.audience.Audience.Immigrants
import com.neteinstein.moralhazard.core.audience.Audience.IntellectualDisability
import com.neteinstein.moralhazard.core.audience.Audience.LgbPeople
import com.neteinstein.moralhazard.core.audience.Audience.MentalHealth
import com.neteinstein.moralhazard.core.audience.Audience.Muslims
import com.neteinstein.moralhazard.core.audience.Audience.Obesity
import com.neteinstein.moralhazard.core.audience.Audience.OlderPeople
import com.neteinstein.moralhazard.core.audience.Audience.PhysicalDisability
import com.neteinstein.moralhazard.core.audience.Audience.PoorOrHomeless
import com.neteinstein.moralhazard.core.audience.Audience.ReligiousPeople
import com.neteinstein.moralhazard.core.audience.Audience.Roma
import com.neteinstein.moralhazard.core.audience.Audience.TransPeople
import com.neteinstein.moralhazard.core.audience.Audience.VisibleDifferences
import com.neteinstein.moralhazard.core.audience.Audience.Women

/**
 * The groups each dilemma is about, so the players can hide them for the session (see [Audience]). Keyed by
 * card id; a card about no group in particular is left out. Like the moral-value tags, this is the in-repo
 * reading of each card: when you add or change a card, tag it here too. composeApp's AudienceTagsTest
 * checks the obvious words.
 */
internal val DILEMMA_AUDIENCE: Map<String, Set<Audience>> = mapOf(
    "prejudice-01" to setOf(Dwarfism, Obesity),
    "prejudice-02" to setOf(Women),
    "prejudice-03" to setOf(EthnicMinorities),
    "prejudice-04" to setOf(OlderPeople),
    "prejudice-05" to setOf(PhysicalDisability),
    "prejudice-06" to setOf(LgbPeople),
    "prejudice-07" to setOf(Muslims, ReligiousPeople),
    "prejudice-08" to setOf(Obesity),
    "prejudice-09" to setOf(TransPeople),
    "prejudice-10" to setOf(Immigrants),
    "prejudice-11" to setOf(VisibleDifferences),
    "prejudice-12" to setOf(VisibleDifferences),
    "prejudice-13" to setOf(PhysicalDisability),
    "prejudice-15" to setOf(VisibleDifferences),
    "prejudice-16" to setOf(Obesity),
    "prejudice-17" to setOf(GenderNonConforming),
    "prejudice-18" to setOf(GenderNonConforming),
    "prejudice-19" to setOf(MentalHealth),
    "prejudice-20" to setOf(Roma),
    "prejudice-21" to setOf(VisibleDifferences),
    "prejudice-22" to setOf(ReligiousPeople),
    "prejudice-23" to setOf(EthnicMinorities, Immigrants),
    "prejudice-24" to setOf(Autism),
    "prejudice-25" to setOf(Obesity, VisibleDifferences),
    "prejudice-26" to setOf(EthnicMinorities),
    "prejudice-27" to setOf(Muslims),
    "prejudice-28" to setOf(VisibleDifferences),
    "prejudice-29" to setOf(PoorOrHomeless),
    "prejudice-30" to setOf(VisibleDifferences),
    "prejudice-31" to setOf(GenderNonConforming),
    "prejudice-32" to setOf(IntellectualDisability),
    "prejudice-33" to setOf(VisibleDifferences),
    "prejudice-34" to DISABILITY + Obesity,
    "prejudice-36" to setOf(VisibleDifferences),
    "prejudice-37" to setOf(VisibleDifferences),
    "prejudice-38" to setOf(Addiction),
    "prejudice-39" to setOf(ReligiousPeople),
    "prejudice-40" to setOf(GenderNonConforming),
    "prejudice-41" to setOf(Dwarfism, Obesity),
    "prejudice-42" to setOf(EthnicMinorities, Immigrants),
    "prejudice-43" to setOf(PhysicalDisability, VisibleDifferences),
    "prejudice-44" to setOf(LgbPeople),
    "prejudice-45" to setOf(Obesity, OlderPeople),
    "prejudice-46" to setOf(Roma),
    "prejudice-47" to setOf(BlindOrDeaf),
    "prejudice-48" to setOf(VisibleDifferences, Women),
    "prejudice-49" to setOf(MentalHealth),
    "prejudice-50" to DISABILITY + Obesity + EthnicMinorities + Immigrants,
    "moral-05" to setOf(Immigrants),
    "moral-06" to setOf(PoorOrHomeless),
    "moral-10" to setOf(Immigrants, PoorOrHomeless),
    "moral-13" to setOf(EthnicMinorities, Women),
    "moral-15" to setOf(Addiction),
    "moral-17" to setOf(PoorOrHomeless),
    "moral-20" to DISABILITY,
    "moral-22" to setOf(Immigrants, PoorOrHomeless),
    "moral-26" to setOf(PoorOrHomeless, Addiction),
    "moral-27" to setOf(OlderPeople),
    "moral-31" to setOf(ReligiousPeople),
    "moral-34" to setOf(EthnicMinorities),
    "moral-35" to setOf(LgbPeople),
    "moral-36" to setOf(Immigrants),
    "moral-37" to setOf(Women),
    "moral-38" to setOf(MentalHealth),
    "moral-39" to setOf(OlderPeople),
    "moral-43" to setOf(PhysicalDisability),
    "moral-48" to setOf(PoorOrHomeless),
    "taboo-01" to setOf(Dwarfism),
    "taboo-02" to setOf(Dwarfism, Obesity),
    "taboo-03" to setOf(IntellectualDisability),
    "taboo-04" to setOf(BlindOrDeaf),
    "taboo-05" to setOf(IntellectualDisability),
    "taboo-06" to setOf(Dwarfism),
    "taboo-07" to setOf(Autism),
    "taboo-09" to setOf(PhysicalDisability),
    "taboo-11" to setOf(OlderPeople),
    "taboo-12" to setOf(VisibleDifferences),
    "taboo-14" to DISABILITY + VisibleDifferences,
    "taboo-16" to setOf(Obesity, VisibleDifferences),
    "taboo-17" to setOf(VisibleDifferences),
    "taboo-18" to setOf(Autism),
    "taboo-21" to setOf(EthnicMinorities),
    "taboo-23" to setOf(EthnicMinorities),
    "taboo-24" to setOf(Women),
    "taboo-26" to setOf(Muslims, ReligiousPeople),
    "taboo-27" to setOf(EthnicMinorities, Immigrants),
    "taboo-34" to setOf(EthnicMinorities),
    "taboo-35" to setOf(Obesity),
    "taboo-36" to setOf(MentalHealth),
    "taboo-38" to DISABILITY,
    "taboo-41" to setOf(TransPeople),
    "taboo-46" to setOf(MentalHealth),
    "taboo-47" to setOf(VisibleDifferences),
    "taboo-51" to setOf(PoorOrHomeless),
    "taboo-53" to DISABILITY,
    "taboo-54" to setOf(EthnicMinorities),
    "taboo-57" to setOf(PoorOrHomeless),
    "taboo-59" to setOf(TransPeople, Women),
)
