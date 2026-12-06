package com.neteinstein.moralhazard.feature.honest

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.feature.honest.data.CONFESSION_AUDIENCE
import com.neteinstein.moralhazard.feature.honest.data.InMemoryConfessionRepository
import com.neteinstein.moralhazard.feature.honest.domain.model.Reaction
import com.neteinstein.moralhazard.feature.honest.domain.model.Response
import com.neteinstein.moralhazard.feature.honest.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.honest.domain.usecase.DealConfessionsUseCase
import com.neteinstein.moralhazard.feature.honest.domain.usecase.SummariseConfessionsUseCase
import com.neteinstein.moralhazard.feature.honest.ui.HonestStrings
import com.neteinstein.moralhazard.feature.honest.ui.screens.HonestPhase
import com.neteinstein.moralhazard.feature.honest.ui.screens.HonestViewModel
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class HonestTest {
    private val repository = InMemoryConfessionRepository()
    private val copy = repository.verdicts()
    private val summarise = SummariseConfessionsUseCase(repository)

    @Test
    fun theWholePackIsImported() {
        assertEquals((195..232).map { "confession-$it" }, repository.confessions().map { it.id })
    }

    @Test
    fun everythingIsTranslated() {
        (
            repository.confessions().map {
                it.text
            } + repository.roomPrompts() + copy.all.flatMap { listOf(it.title, it.description) }
            ).forEach {
            assertTrue(it.isComplete, it.toString())
        }
        assertEquals(copy.all.size, copy.all.map { it.title }.toSet().size)
        Reaction.entries.forEach { assertTrue(HonestStrings.stamp(it).isComplete) }
        RoundLength.entries.forEach { assertTrue(HonestStrings.roundLength(it).isComplete) }
    }

    @Test
    fun dealsDistinctCards() {
        val deal = DealConfessionsUseCase(repository, SessionAudienceRepository(), Random(5))
        val round = deal(size = 10)
        assertEquals(10, round.map { it.confession.id }.toSet().size)
        assertTrue(round.all { it.roomPrompt in repository.roomPrompts() })
        assertEquals(38, deal(size = null).size)
        assertEquals(38, deal.packSize)
    }

    @Test
    fun verdictFollowsCredibilityAndSilence() {
        fun verdictFor(vararg reactions: Reaction) = summarise(reactions.map { Response(repository.confessions().first(), it) }).verdict
        assertEquals(copy.brutallyHonest, verdictFor(Reaction.Believed, Reaction.Believed, Reaction.Believed, Reaction.Doubted))
        assertEquals(copy.selectivelySincere, verdictFor(Reaction.Believed, Reaction.Doubted))
        assertEquals(copy.professionalLiar, verdictFor(Reaction.Believed, Reaction.Doubted, Reaction.Doubted, Reaction.Doubted))
        assertEquals(copy.witnessProtection, verdictFor(Reaction.Passed, Reaction.Passed, Reaction.Believed))
        assertEquals(copy.witnessProtection, verdictFor())
    }

    @Test
    fun summaryCountsReactions() {
        val confession = repository.confessions().first()
        val result =
            summarise(listOf(Reaction.Believed, Reaction.Doubted, Reaction.Passed, Reaction.Believed).map { Response(confession, it) })
        assertEquals(4, result.total)
        assertEquals(2, result.believed)
        assertEquals(1, result.doubted)
        assertEquals(1, result.passed)
        assertEquals(2f / 3, result.credibility)
    }

    @Test
    fun viewModelPlaysAFullRound() {
        val viewModel = HonestViewModel(DealConfessionsUseCase(repository, SessionAudienceRepository(), Random(0)), summarise)
        assertEquals(10, viewModel.state.value.plannedSize)
        viewModel.selectRoundLength(RoundLength.Short)
        viewModel.start()
        assertEquals(HonestPhase.Playing, viewModel.state.value.phase)
        repeat(5) {
            viewModel.next() // ignored: the room hasn't judged yet
            assertEquals(it, viewModel.state.value.index)
            viewModel.react(Reaction.Believed)
            viewModel.react(Reaction.Doubted) // ignored: already judged
            assertEquals(Reaction.Believed, viewModel.state.value.currentReaction)
            viewModel.next()
        }
        val state = viewModel.state.value
        assertEquals(HonestPhase.Summary, state.phase)
        assertEquals(copy.brutallyHonest, assertNotNull(state.summary).verdict)
        viewModel.backToSetup()
        assertEquals(RoundLength.Short, viewModel.state.value.roundLength)
        assertEquals(HonestPhase.Setup, viewModel.state.value.phase)
    }

    // Audience

    @Test
    fun theRepositoryTagsCardsWithTheirAudience() {
        val ids = repository.confessions().map { it.id }.toSet()
        assertTrue(ids.containsAll(CONFESSION_AUDIENCE.keys), "unknown ids: ${CONFESSION_AUDIENCE.keys - ids}")
        assertTrue(CONFESSION_AUDIENCE.values.none { it.isEmpty() })
        assertEquals(setOf(Audience.Obesity), repository.confessions().first { it.id == "confession-202" }.audience)
    }

    @Test
    fun cardsAboutHiddenGroupsAreNeverDealt() {
        val audience = SessionAudienceRepository()
        val deal = DealConfessionsUseCase(repository, audience, Random(6))
        val total = repository.confessions().size
        assertEquals(total, deal.packSize)

        audience.setHidden(setOf(Audience.Dwarfism))
        val aboutDwarfism = repository.confessions().count { Audience.Dwarfism in it.audience }
        assertTrue(aboutDwarfism > 0)
        assertEquals(total - aboutDwarfism, deal.packSize)
        assertEquals(total - aboutDwarfism, deal(size = null).size)
        assertTrue(deal(size = null).none { Audience.Dwarfism in it.confession.audience })

        audience.setHidden(Audience.entries.toSet())
        assertTrue(deal(size = null).all { it.confession.audience.isEmpty() })

        audience.setHidden(emptySet())
        assertEquals(total, deal.packSize)
    }
}
