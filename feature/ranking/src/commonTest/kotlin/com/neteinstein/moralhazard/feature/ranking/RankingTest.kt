package com.neteinstein.moralhazard.feature.ranking

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.ranking.data.InMemoryRankingRepository
import com.neteinstein.moralhazard.feature.ranking.data.RANKING_AUDIENCE
import com.neteinstein.moralhazard.feature.ranking.domain.model.DealtRanking
import com.neteinstein.moralhazard.feature.ranking.domain.model.Ranking
import com.neteinstein.moralhazard.feature.ranking.domain.model.RankingResult
import com.neteinstein.moralhazard.feature.ranking.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.ranking.domain.model.moved
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.DealRankingsUseCase
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.SummariseRankingsUseCase
import com.neteinstein.moralhazard.feature.ranking.ui.RankingStrings
import com.neteinstein.moralhazard.feature.ranking.ui.screens.RankingPhase
import com.neteinstein.moralhazard.feature.ranking.ui.screens.RankingViewModel
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RankingTest {
    private val repository = InMemoryRankingRepository()
    private val copy = repository.verdicts()
    private val summarise = SummariseRankingsUseCase(repository)

    // Content

    @Test
    fun everyCardIsImported() {
        val rankings = repository.rankings()
        assertEquals((179..194).map { "ranking-$it" }, rankings.map { it.id })
        assertTrue(rankings.all { it.items.size == 6 })
    }

    @Test
    fun everyCardIsTranslated() {
        repository.rankings().forEach { ranking ->
            (listOf(ranking.instruction, ranking.top, ranking.bottom) + ranking.items).forEach {
                assertTrue(it.isComplete, "${ranking.id}: $it")
            }
        }
        (repository.justifyPrompts() + copy.all.flatMap { listOf(it.title, it.description) }).forEach {
            assertTrue(it.isComplete, it.toString())
        }
        assertEquals(copy.all.size, copy.all.map { it.title }.toSet().size)
        RoundLength.entries.forEach { assertTrue(RankingStrings.roundLength(it).isComplete) }
    }

    @Test
    fun invalidCardsAreRejected() {
        assertFailsWith<IllegalArgumentException> { ranking("two", "a", "b") }
        assertFailsWith<IllegalArgumentException> { ranking("dupes", "a", "a", "b") }
        val card = ranking("ok", "a", "b", "c")
        assertFailsWith<IllegalArgumentException> { DealtRanking(card, listOf(0, 0, 1), text("?")) }
        assertFailsWith<IllegalArgumentException> { RankingResult(card, listOf(0, 1, 2), listOf(0, 1)) }
    }

    // Reordering

    @Test
    fun movedShiftsTheItemsInBetween() {
        val list = listOf("a", "b", "c", "d")
        assertEquals(listOf("c", "a", "b", "d"), list.moved(2, 0))
        assertEquals(listOf("b", "c", "a", "d"), list.moved(0, 2))
        assertEquals(list, list.moved(1, 1))
        assertEquals(list, list.moved(-1, 2))
        assertEquals(list, list.moved(1, 9))
    }

    @Test
    fun resultKnowsWhatMovedAndTheEnds() {
        val card = ranking("r", "a", "b", "c", "d")
        val result = RankingResult(card, dealt = listOf(0, 1, 2, 3), order = listOf(3, 1, 2, 0))
        assertEquals(2, result.moved)
        assertEquals(text("d"), result.first)
        assertEquals(text("a"), result.last)
    }

    // Dealing and summary

    @Test
    fun dealsDistinctShuffledCards() {
        val deal = DealRankingsUseCase(repository, SessionAudienceRepository(), Random(2))
        val round = deal(size = 6)
        assertEquals(6, round.size)
        assertEquals(6, round.map { it.ranking.id }.toSet().size)
        assertTrue(round.all { it.justify in repository.justifyPrompts() })
        assertEquals(16, deal(size = null).size)
        assertEquals(16, deal.packSize)
    }

    @Test
    fun verdictFollowsHowMuchWasRearranged() {
        val card = ranking("r", "a", "b", "c")
        val dealt = listOf(0, 1, 2)
        fun verdictFor(vararg order: List<Int>) = summarise(order.map { RankingResult(card, dealt, it) }).verdict
        assertEquals(copy.asDealt, verdictFor(dealt))
        assertEquals(copy.lightTouch, verdictFor(dealt, listOf(1, 0, 2))) // 2 of 6 places
        assertEquals(copy.strongOpinions, verdictFor(listOf(1, 0, 2))) // 2 of 3
        assertEquals(copy.totalOverhaul, verdictFor(listOf(2, 0, 1))) // 3 of 3
        assertEquals(copy.asDealt, summarise(emptyList()).verdict)
    }

    // ViewModel

    @Test
    fun viewModelPlaysAFullRound() {
        val viewModel = viewModel()
        assertEquals(6, viewModel.state.value.plannedSize)
        viewModel.selectRoundLength(RoundLength.Short)
        viewModel.start()
        assertEquals(RankingPhase.Playing, viewModel.state.value.phase)
        repeat(3) {
            val dealt = assertNotNull(viewModel.state.value.current).dealt
            assertEquals(dealt, viewModel.state.value.order)
            viewModel.next() // ignored: not locked in yet
            assertEquals(it, viewModel.state.value.index)
            viewModel.move(0, 5)
            assertEquals(dealt.moved(0, 5), viewModel.state.value.order)
            viewModel.lockIn()
            viewModel.move(0, 1) // ignored: locked
            assertEquals(dealt.moved(0, 5), viewModel.state.value.results.last().order)
            assertEquals(dealt.moved(0, 5), viewModel.state.value.order)
            viewModel.next()
        }
        val state = viewModel.state.value
        assertEquals(RankingPhase.Summary, state.phase)
        assertEquals(3, assertNotNull(state.summary).results.size)
        assertEquals(copy.totalOverhaul, state.summary?.verdict)
        viewModel.backToSetup()
        assertEquals(RankingPhase.Setup, viewModel.state.value.phase)
        assertEquals(RoundLength.Short, viewModel.state.value.roundLength)
    }

    private fun viewModel() = RankingViewModel(
        DealRankingsUseCase(repository, SessionAudienceRepository(), Random(0)),
        SummariseRankingsUseCase(repository)
    )

    private fun text(s: String) = Localized(s)

    private fun ranking(id: String, vararg items: String) = Ranking(id, text(id), text("top"), text("bottom"), items.map(::text))

    // Audience

    @Test
    fun theRepositoryTagsCardsWithTheirAudience() {
        val ids = repository.rankings().map { it.id }.toSet()
        assertTrue(ids.containsAll(RANKING_AUDIENCE.keys), "unknown ids: ${RANKING_AUDIENCE.keys - ids}")
        assertTrue(RANKING_AUDIENCE.values.none { it.isEmpty() })
        assertEquals(setOf(Audience.EthnicMinorities, Audience.Women), repository.rankings().first { it.id == "ranking-188" }.audience)
    }

    @Test
    fun cardsAboutHiddenGroupsAreNeverDealt() {
        val audience = SessionAudienceRepository()
        val deal = DealRankingsUseCase(repository, audience, Random(6))
        val total = repository.rankings().size
        assertEquals(total, deal.packSize)

        audience.setHidden(setOf(Audience.Dwarfism))
        val aboutDwarfism = repository.rankings().count { Audience.Dwarfism in it.audience }
        assertTrue(aboutDwarfism > 0)
        assertEquals(total - aboutDwarfism, deal.packSize)
        assertEquals(total - aboutDwarfism, deal(size = null).size)
        assertTrue(deal(size = null).none { Audience.Dwarfism in it.ranking.audience })

        audience.setHidden(Audience.entries.toSet())
        assertTrue(deal(size = null).all { it.ranking.audience.isEmpty() })

        audience.setHidden(emptySet())
        assertEquals(total, deal.packSize)
    }
}
