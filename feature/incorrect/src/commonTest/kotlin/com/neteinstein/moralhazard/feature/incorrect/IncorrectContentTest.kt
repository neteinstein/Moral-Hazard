package com.neteinstein.moralhazard.feature.incorrect

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.data.InMemoryCardRepository
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic
import com.neteinstein.moralhazard.feature.incorrect.domain.model.PlayerTally
import com.neteinstein.moralhazard.feature.incorrect.domain.usecase.BuildDeckUseCase
import com.neteinstein.moralhazard.feature.incorrect.domain.usecase.ScoreboardUseCase
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class IncorrectContentTest {
    private val repository = InMemoryCardRepository()

    @Test
    fun cardIdsAreUniqueAndPositive() {
        val ids = repository.cards().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it > 0 })
    }

    @Test
    fun holdsTheWholePrintedPack() {
        val cards = repository.cards()
        assertEquals((1..272).toList(), cards.map { it.id }.sorted())
        assertEquals(
            mapOf(
                CardType.Situation to 60,
                CardType.Question to 68,
                CardType.Jury to 50,
                CardType.Ranking to 16,
                CardType.Confession to 38,
                CardType.Dilemma to 40,
            ),
            cards.groupingBy { it.type }.eachCount(),
        )
    }

    @Test
    fun rankingCardsListTheSameItemsInEveryLanguage() {
        repository.cards().filter { it.type == CardType.Ranking }.forEach { card ->
            assertTrue('\n' in card.text.pt, "card ${card.id}")
            assertEquals(card.text.pt.lines().size, card.text.en.lines().size, "card ${card.id}")
        }
    }

    @Test
    fun everyTypeHasCards() {
        val types = repository.cards().map { it.type }.toSet()
        assertEquals(CardType.entries.toSet(), types)
    }

    @Test
    fun everyCardIsTranslated() {
        repository.cards().forEach { assertTrue(it.text.isComplete, "card ${it.id}") }
    }

    @Test
    fun everyDynamicIsPlayableAndTranslated() {
        val dynamics = repository.dynamics()
        assertEquals(12, dynamics.size)
        assertEquals(dynamics.size, dynamics.map { it.id }.toSet().size)
        val available = repository.cards().map { it.type }.toSet()
        dynamics.forEach { dynamic ->
            assertTrue(dynamic.cardTypes.any { it in available }, "${dynamic.id} has no cards to deal")
            (listOf(dynamic.name, dynamic.rules) + dynamic.voteOptions).forEach { assertTrue(it.isComplete, dynamic.id) }
        }
    }

    @Test
    fun houseRulesAreTranslated() {
        assertEquals(5, repository.houseRules().size)
        repository.houseRules().forEach { assertTrue(it.isComplete, it.toString()) }
    }

    @Test
    fun dynamicRejectsBadShape() {
        assertFailsWith<IllegalArgumentException> {
            GameDynamic("x", Localized("x"), Localized("x"), emptySet(), List(3) { Localized("v") })
        }
        assertFailsWith<IllegalArgumentException> {
            GameDynamic("x", Localized("x"), Localized("x"), setOf(CardType.Question), List(2) { Localized("v") })
        }
    }

    @Test
    fun deckOnlyHoldsRequestedTypesAndIsSeeded() {
        val build = BuildDeckUseCase(repository, Random(4))
        val deck = build(setOf(CardType.Jury, CardType.Ranking))
        assertTrue(deck.isNotEmpty())
        assertTrue(deck.all { it.type == CardType.Jury || it.type == CardType.Ranking })
        assertEquals(repository.cards().count { it.type == CardType.Jury || it.type == CardType.Ranking }, deck.size)
        assertEquals(deck, BuildDeckUseCase(repository, Random(4))(setOf(CardType.Jury, CardType.Ranking)))
        assertTrue(build(emptySet()).isEmpty())
    }

    @Test
    fun countsByTypeAddUpToTheWholePack() {
        val counts = BuildDeckUseCase(repository, Random(0)).countsByType()
        assertEquals(repository.cards().size, counts.values.sum())
    }

    @Test
    fun scoreboardRanksByWorstVotesAndKeepsTies() {
        val board = ScoreboardUseCase()(
            listOf(
                PlayerTally(0, listOf(3, 0, 1)),
                PlayerTally(1, listOf(0, 0, 2)),
                PlayerTally(2, listOf(0, 1, 2)),
                PlayerTally(3, listOf(5, 0, 0)),
            ),
        )
        assertEquals(listOf(2, 1, 0, 3), board.rows.map { it.player })
        assertEquals(listOf(2, 1), board.worstPlayers)
    }

    @Test
    fun nobodyIsWorstWithoutWorstVotes() {
        val board = ScoreboardUseCase()(listOf(PlayerTally(0, listOf(1, 1, 0)), PlayerTally(1, listOf(0, 0, 0))))
        assertTrue(board.worstPlayers.isEmpty())
    }
}
