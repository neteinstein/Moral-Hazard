package com.neteinstein.moralhazard.feature.judge

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.judge.data.CASE_AUDIENCE
import com.neteinstein.moralhazard.feature.judge.data.InMemoryCaseRepository
import com.neteinstein.moralhazard.feature.judge.domain.model.Case
import com.neteinstein.moralhazard.feature.judge.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.judge.domain.model.Ruling
import com.neteinstein.moralhazard.feature.judge.domain.model.Side
import com.neteinstein.moralhazard.feature.judge.domain.usecase.DealCasesUseCase
import com.neteinstein.moralhazard.feature.judge.domain.usecase.SummariseRulingsUseCase
import com.neteinstein.moralhazard.feature.judge.ui.JudgeStrings
import com.neteinstein.moralhazard.feature.judge.ui.screens.JudgePhase
import com.neteinstein.moralhazard.feature.judge.ui.screens.JudgeViewModel
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class JudgeTest {
    private val repository = InMemoryCaseRepository()
    private val copy = repository.verdicts()
    private val summarise = SummariseRulingsUseCase(repository)

    @Test
    fun theWholeDocketIsImported() {
        assertEquals((233..272).map { "case-$it" }, repository.cases().map { it.id })
    }

    @Test
    fun everythingIsTranslated() {
        repository.cases().forEach { case ->
            listOf(case.text, case.first, case.second).forEach { assertTrue(it.isComplete, "${case.id}: $it") }
        }
        (
            repository.aftermaths() + copy.all.flatMap {
                listOf(it.title, it.description)
            }
            ).forEach { assertTrue(it.isComplete, it.toString()) }
        assertEquals(copy.all.size, copy.all.map { it.title }.toSet().size)
        RoundLength.entries.forEach { assertTrue(JudgeStrings.roundLength(it).isComplete) }
    }

    @Test
    fun aCaseNeedsTwoDifferentRulings() {
        assertFailsWith<IllegalArgumentException> { Case("same", Localized("?"), Localized("a"), Localized("a")) }
        val case = Case("ok", Localized("?"), Localized("a"), Localized("b"))
        assertEquals(Localized("a"), case.ruling(Side.First))
        assertEquals(Localized("b"), case.ruling(Side.Second))
    }

    @Test
    fun dealsDistinctCases() {
        val deal = DealCasesUseCase(repository, SessionAudienceRepository(), Random(8))
        val round = deal(size = 10)
        assertEquals(10, round.map { it.case.id }.toSet().size)
        assertTrue(round.all { it.aftermath in repository.aftermaths() })
        assertEquals(40, deal(size = null).size)
        assertEquals(40, deal.packSize)
    }

    @Test
    fun verdictFollowsRecusals() {
        val case = repository.cases().first()
        val ruled = Ruling(case, Side.First)
        val recused = Ruling(case, null)
        assertEquals(copy.hangingJudge, summarise(listOf(ruled, ruled)).verdict)
        assertEquals(copy.firmHand, summarise(listOf(ruled, ruled, ruled, recused)).verdict)
        assertEquals(copy.conflictOfInterest, summarise(listOf(ruled, recused)).verdict)
        assertEquals(copy.recusedForLife, summarise(listOf(recused, recused)).verdict)
        assertEquals(copy.recusedForLife, summarise(emptyList()).verdict)
        val summary = summarise(listOf(ruled, recused, ruled))
        assertEquals(3, summary.total)
        assertEquals(2, summary.ruled)
        assertEquals(1, summary.recused)
    }

    @Test
    fun viewModelRunsADocket() {
        val viewModel = JudgeViewModel(DealCasesUseCase(repository, SessionAudienceRepository(), Random(0)), summarise)
        assertEquals(10, viewModel.state.value.plannedSize)
        viewModel.selectRoundLength(RoundLength.Short)
        viewModel.start()
        assertEquals(JudgePhase.Playing, viewModel.state.value.phase)
        repeat(5) {
            viewModel.next() // ignored: no ruling yet
            assertEquals(it, viewModel.state.value.index)
            if (it == 0) viewModel.recuse() else viewModel.rule(Side.Second)
            viewModel.rule(Side.First) // ignored: already ruled
            assertEquals(if (it == 0) null else Side.Second, viewModel.state.value.currentRuling?.side)
            viewModel.next()
        }
        val state = viewModel.state.value
        assertEquals(JudgePhase.Summary, state.phase)
        assertEquals(copy.firmHand, assertNotNull(state.summary).verdict)
        viewModel.backToSetup()
        assertEquals(RoundLength.Short, viewModel.state.value.roundLength)
    }

    // Audience

    @Test
    fun theRepositoryTagsCardsWithTheirAudience() {
        val ids = repository.cases().map { it.id }.toSet()
        assertTrue(ids.containsAll(CASE_AUDIENCE.keys), "unknown ids: ${CASE_AUDIENCE.keys - ids}")
        assertTrue(CASE_AUDIENCE.values.none { it.isEmpty() })
        assertEquals(setOf(Audience.Dwarfism), repository.cases().first { it.id == "case-236" }.audience)
    }

    @Test
    fun cardsAboutHiddenGroupsAreNeverDealt() {
        val audience = SessionAudienceRepository()
        val deal = DealCasesUseCase(repository, audience, Random(6))
        val total = repository.cases().size
        assertEquals(total, deal.packSize)

        audience.setHidden(setOf(Audience.Dwarfism))
        val aboutDwarfism = repository.cases().count { Audience.Dwarfism in it.audience }
        assertTrue(aboutDwarfism > 0)
        assertEquals(total - aboutDwarfism, deal.packSize)
        assertEquals(total - aboutDwarfism, deal(size = null).size)
        assertTrue(deal(size = null).none { Audience.Dwarfism in it.case.audience })

        audience.setHidden(Audience.entries.toSet())
        assertTrue(deal(size = null).all { it.case.audience.isEmpty() })

        audience.setHidden(emptySet())
        assertEquals(total, deal.packSize)
    }
}
