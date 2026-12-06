package com.neteinstein.moralhazard

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.feature.dilemma.data.InMemoryDilemmaRepository
import com.neteinstein.moralhazard.feature.honest.data.InMemoryConfessionRepository
import com.neteinstein.moralhazard.feature.judge.data.InMemoryCaseRepository
import com.neteinstein.moralhazard.feature.ranking.data.InMemoryRankingRepository
import com.neteinstein.moralhazard.feature.yesorno.data.InMemoryQuestionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Catches a card that names a group but wasn't tagged with it, so hiding that group would still deal it. The
 * tags are a reading of each card and go further than these words (e.g. "group data" in a crime-prediction
 * case); this only checks the words that leave no doubt.
 */
class AudienceTagsTest {
    private class Card(val id: String, val text: String, val audience: Set<Audience>)

    private val cards: List<Card> =
        InMemoryDilemmaRepository().dilemmas().map { dilemma ->
            Card(
                dilemma.id,
                (
                    listOf(dilemma.title, dilemma.prompt) + dilemma.options.map {
                        it.text
                    }
                    ).joinToString(" ") { it.en },
                dilemma.audience
            )
        } +
            InMemoryQuestionRepository().questions().map { q ->
                Card(q.id, (listOf(q.text) + q.answers).joinToString(" ") { it.en }, q.audience)
            } +
            InMemoryRankingRepository().rankings().map { r ->
                Card(r.id, (listOf(r.instruction) + r.items).joinToString(" ") { it.en }, r.audience)
            } +
            InMemoryConfessionRepository().confessions().map { c -> Card(c.id, c.text.en, c.audience) } +
            InMemoryCaseRepository().cases().map { c ->
                Card(c.id, listOf(c.text, c.first, c.second).joinToString(" ") { it.en }, c.audience)
            }

    /** A card whose English text matches the pattern must be hidden when any of the groups is. */
    private val rules: List<Pair<Regex, Set<Audience>>> = listOf(
        "\\bdwarf" to setOf(Audience.Dwarfism),
        "\\broma\\b" to setOf(Audience.Roma),
        "\\bobes|\\bfat\\b" to setOf(Audience.Obesity),
        "wheelchair|amputee|paraplegic|quadriplegic|lost a leg|reduced mobility|motor disability|seizure|\\btics\\b" to
            setOf(Audience.PhysicalDisability),
        "\\bblind\\b|\\bdeaf\\b|hearing (aid|impairment)" to setOf(Audience.BlindOrDeaf),
        "down syndrome|intellectual disability|retarded|iq below" to setOf(Audience.IntellectualDisability),
        "autis" to setOf(Audience.Autism),
        "depress|anxiety|burnout|adhd|psychotic|mental (illness|health)" to setOf(Audience.MentalHealth),
        "disabilit|disabled" to Audience.DISABILITY,
        "\\bugl(y|ier)|\\bscars?\\b|vitiligo|albinism|palsy|deformit|disfigured|attractive|good-looking" to
            setOf(Audience.VisibleDifferences),
        "dementia|elderly|old people" to setOf(Audience.OlderPeople),
        "\\bblack\\b|racis|racial|\\brace\\b|ethnic|colonial|slaves" to setOf(Audience.EthnicMinorities),
        "immigra|refugee|asylum|undocumented|foreign" to setOf(Audience.Immigrants),
        "muslim|hijab|islam" to setOf(Audience.Muslims),
        "holocaust" to setOf(Audience.JewishPeople),
        "religio|evangelical|jehovah|baptis" to setOf(Audience.ReligiousPeople),
        "\\bgay\\b|lesbian|bisexual" to setOf(Audience.LgbPeople),
        "\\btrans\\b|transition|gender dysphoria|puberty blockers" to setOf(Audience.TransPeople),
        "effeminate|masculine|feminine|make-up" to setOf(Audience.GenderNonConforming),
        "female|women's|gender (and race )?quotas|gender balance" to setOf(Audience.Women),
        "homeless|poverty|\\bpoor\\b|benefits|working.class|deprived" to setOf(Audience.PoorOrHomeless),
        "drugs|addict|alcoholic|heroin" to setOf(Audience.Addiction),
    ).map { (pattern, groups) -> Regex(pattern, RegexOption.IGNORE_CASE) to groups }

    @Test
    fun everyCardIsRead() {
        assertEquals(135 + 68 + 16 + 38 + 40, cards.size)
        assertEquals(cards.size, cards.map { it.id }.toSet().size)
    }

    @Test
    fun cardsThatNameAGroupAreTaggedWithIt() {
        val missing = cards.flatMap { card ->
            rules.filter { (pattern, groups) -> pattern.containsMatchIn(card.text) && card.audience.none { it in groups } }
                .map { (pattern, _) -> "${card.id} matches /${pattern.pattern}/ but is tagged ${card.audience}" }
        }
        assertTrue(missing.isEmpty(), missing.joinToString("\n"))
    }

    @Test
    fun theGroupsAskedForHaveCardsToHide() {
        val tagged = cards.flatMap { it.audience }.toSet()
        assertEquals(Audience.entries.toSet(), tagged, "every group in the checklist hides at least one card")
    }
}
