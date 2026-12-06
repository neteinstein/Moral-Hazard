package com.neteinstein.moralhazard.feature.dilemma

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.data.DILEMMA_AUDIENCE
import com.neteinstein.moralhazard.feature.dilemma.data.InMemoryDilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Answer
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Dilemma
import com.neteinstein.moralhazard.feature.dilemma.domain.model.DilemmaOption
import com.neteinstein.moralhazard.feature.dilemma.domain.model.MoralValue
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.DrawPortraitUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.GetDeckSizesUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.StartRoundUseCase
import com.neteinstein.moralhazard.feature.dilemma.ui.DilemmaStrings
import com.neteinstein.moralhazard.feature.dilemma.ui.screens.LesserEvilViewModel
import com.neteinstein.moralhazard.feature.dilemma.ui.screens.Phase
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LesserEvilTest {
    private val repository = InMemoryDilemmaRepository()

    // Content

    @Test
    fun everyPackIsImported() {
        val sizes = GetDeckSizesUseCase(repository, SessionAudienceRepository())()
        assertEquals(50, sizes[Deck.Prejudice])
        // Moral #11 repeats prejudice #1, so it is only kept once.
        assertEquals(49, sizes[Deck.Moral])
        assertEquals(36, sizes[Deck.Taboo])
    }

    @Test
    fun idsAreUnique() {
        val ids = repository.dilemmas().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyDilemmaIsTranslated() {
        repository.dilemmas().forEach { dilemma ->
            (listOf(dilemma.title, dilemma.prompt) + dilemma.options.map { it.text }).forEach {
                assertTrue(it.isComplete, "${dilemma.id}: $it")
            }
        }
    }

    @Test
    fun optionsWithinADilemmaAreDistinct() {
        repository.dilemmas().forEach { dilemma ->
            assertEquals(dilemma.options.size, dilemma.options.toSet().size, dilemma.id)
        }
    }

    @Test
    fun mostPrejudiceDilemmasHaveANorm() {
        val prejudice = repository.dilemmas().filter { it.deck == Deck.Prejudice }
        // Only the pairs where neither trait is "the norm" (obese vs dwarf, tall vs short, faith vs atheism,
        // left vs right) have none.
        assertEquals(46, prejudice.count { it.hasNorm })
    }

    @Test
    fun reflectionsAreTranslated() {
        Deck.entries.forEach { deck ->
            val reflections = repository.reflections(deck)
            assertTrue(reflections.isNotEmpty(), deck.name)
            reflections.forEach { assertTrue(it.isComplete, it.toString()) }
        }
    }

    @Test
    fun uiStringsAreTranslated() {
        Deck.entries.forEach { assertTrue(DilemmaStrings.deck(it).isComplete && DilemmaStrings.deckBlurb(it).isComplete) }
        MoralValue.entries.forEach { assertTrue(DilemmaStrings.value(it).isComplete && DilemmaStrings.valueBlurb(it).isComplete) }
        RoundLength.entries.forEach { assertTrue(DilemmaStrings.roundLength(it).isComplete) }
    }

    @Test
    fun invalidDilemmasAreRejected() {
        assertFailsWith<IllegalArgumentException> { moral("one-option", valued(MoralValue.Loyalty)) }
        assertFailsWith<IllegalArgumentException> { moral("untagged", valued(MoralValue.Loyalty), plain()) }
        assertFailsWith<IllegalArgumentException> {
            moral("normative", valued(MoralValue.Loyalty), normative().copy(value = MoralValue.Fairness))
        }
        assertFailsWith<IllegalArgumentException> { prejudice("tagged", valued(MoralValue.Loyalty), plain()) }
        assertFailsWith<IllegalArgumentException> { prejudice("two-norms", normative(), normative()) }
    }

    // Dealing

    @Test
    fun roundIsFilteredDistinctAndSized() {
        val round = StartRoundUseCase(repository, SessionAudienceRepository(), Random(42))(setOf(Deck.Prejudice), size = 10)
        assertEquals(10, round.size)
        assertEquals(10, round.map { it.dilemma.id }.toSet().size)
        assertTrue(round.all { it.dilemma.deck == Deck.Prejudice })
        assertTrue(round.all { it.reflection in repository.reflections(Deck.Prejudice) })
    }

    @Test
    fun nullSizeDealsEverything() {
        val round = StartRoundUseCase(repository, SessionAudienceRepository(), Random(1))(Deck.entries.toSet(), size = null)
        assertEquals(repository.dilemmas().size, round.size)
    }

    @Test
    fun sizeIsCappedByTheDeck() {
        assertEquals(49, StartRoundUseCase(repository, SessionAudienceRepository(), Random(1))(setOf(Deck.Moral), size = 500).size)
    }

    @Test
    fun optionsAreShuffledNotChanged() {
        val original = repository.dilemmas().associateBy { it.id }
        StartRoundUseCase(repository, SessionAudienceRepository(), Random(9))(Deck.entries.toSet(), size = null).forEach { card ->
            assertEquals(original.getValue(card.dilemma.id).options.toSet(), card.dilemma.options.toSet())
        }
    }

    @Test
    fun roundIsDeterministicForSeed() {
        assertEquals(
            StartRoundUseCase(repository, SessionAudienceRepository(), Random(3))(Deck.entries.toSet(), size = 10),
            StartRoundUseCase(repository, SessionAudienceRepository(), Random(3))(Deck.entries.toSet(), size = 10),
        )
    }

    // Portrait

    private val portrait = DrawPortraitUseCase(repository)
    private val copy = repository.verdicts()

    @Test
    fun emptyRoundHasAnEmptyPortrait() {
        val result = portrait(emptyList())
        assertEquals(0, result.total)
        assertNull(result.norm)
        assertTrue(result.values.isEmpty())
        assertNull(result.valueVerdict)
        assertNull(result.refusalVerdict)
    }

    @Test
    fun normLeaningCountsOnlyDilemmasWithANorm() {
        val withNorm = prejudice("p1", normative(), plain())
        val withoutNorm = prejudice("p2", plain("a"), plain("b"))
        val answers = listOf(
            Answer(withNorm, withNorm.options[0]),
            Answer(withNorm, withNorm.options[1]),
            Answer(withNorm, withNorm.options[0]),
            Answer(withoutNorm, withoutNorm.options[0]),
            Answer(withNorm, null),
        )
        val norm = assertNotNull(portrait(answers).norm)
        assertEquals(2, norm.picked)
        assertEquals(3, norm.eligible)
    }

    @Test
    fun normVerdictScalesWithLeaning() {
        assertEquals("Against the Grain", normVerdict(picked = 0, of = 4))
        assertEquals("Split Down the Middle", normVerdict(picked = 2, of = 4))
        assertEquals("Comfort Zone", normVerdict(picked = 3, of = 4))
        assertEquals("Factory Settings", normVerdict(picked = 4, of = 4))
    }

    @Test
    fun valuesAreCountedAndRanked() {
        val dilemma = moral("m", valued(MoralValue.Fairness), valued(MoralValue.Loyalty))
        val result = portrait(
            listOf(
                Answer(dilemma, dilemma.options[0]),
                Answer(dilemma, dilemma.options[0]),
                Answer(dilemma, dilemma.options[1]),
            ),
        )
        assertEquals(MoralValue.entries.size, result.values.size)
        assertEquals(MoralValue.Fairness, result.values[0].value)
        assertEquals(2, result.values[0].count)
        assertEquals(MoralValue.Loyalty, result.values[1].value)
        assertEquals(copy.values[MoralValue.Fairness], result.valueVerdict)
    }

    @Test
    fun tabooValuesCountTowardsThePortrait() {
        val dilemma = Dilemma("t", Deck.Taboo, text("t"), text("?"), listOf(valued(MoralValue.Compassion), valued(MoralValue.Principle)))
        val result = portrait(listOf(Answer(dilemma, dilemma.options[0])))
        assertEquals(copy.values[MoralValue.Compassion], result.valueVerdict)
    }

    @Test
    fun tiedValuesAreTorn() {
        val dilemma = moral("m", valued(MoralValue.Principle), valued(MoralValue.Compassion))
        val result = portrait(listOf(Answer(dilemma, dilemma.options[0]), Answer(dilemma, dilemma.options[1])))
        assertEquals(copy.torn, result.valueVerdict)
    }

    @Test
    fun everyValueHasATranslatedVerdict() {
        assertEquals(MoralValue.entries.toSet(), copy.values.keys)
        copy.all.forEach { assertTrue(it.title.isComplete && it.description.isComplete, it.toString()) }
        assertEquals(copy.all.size, copy.all.map { it.title.en }.toSet().size)
    }

    @Test
    fun refusalsAreJudged() {
        val dilemma = moral("m", valued(MoralValue.Principle), valued(MoralValue.Compassion))
        val chose = Answer(dilemma, dilemma.options[0])
        val refused = Answer(dilemma, null)
        assertNull(portrait(listOf(chose, chose, chose, chose)).refusalVerdict)
        assertNull(portrait(listOf(chose, chose, chose, chose, refused)).refusalVerdict)
        assertEquals("Fence-Sitter", portrait(listOf(chose, chose, refused)).refusalVerdict?.title?.en)
        val allRefused = portrait(listOf(refused, refused))
        assertEquals("Conscientious Objector", allRefused.refusalVerdict?.title?.en)
        assertEquals(2, allRefused.refused)
        assertNull(allRefused.valueVerdict)
    }

    // ViewModel

    @Test
    fun setupKeepsAtLeastOneDeck() {
        val viewModel = viewModel()
        assertEquals(Deck.entries.toSet(), viewModel.state.value.decks)
        viewModel.toggleDeck(Deck.Moral)
        viewModel.toggleDeck(Deck.Taboo)
        assertEquals(setOf(Deck.Prejudice), viewModel.state.value.decks)
        viewModel.toggleDeck(Deck.Prejudice) // ignored: last deck
        assertEquals(setOf(Deck.Prejudice), viewModel.state.value.decks)
        viewModel.toggleDeck(Deck.Moral)
        viewModel.toggleDeck(Deck.Taboo)
        assertEquals(Deck.entries.toSet(), viewModel.state.value.decks)
    }

    @Test
    fun plannedSizeFollowsDecksAndLength() {
        val viewModel =
            LesserEvilViewModel(
                StartRoundUseCase(repository, SessionAudienceRepository(), Random(0)),
                DrawPortraitUseCase(repository),
                GetDeckSizesUseCase(repository, SessionAudienceRepository())
            )
        assertEquals(10, viewModel.state.value.plannedSize)
        viewModel.selectRoundLength(RoundLength.Everything)
        assertEquals(135, viewModel.state.value.plannedSize)
        viewModel.toggleDeck(Deck.Prejudice)
        assertEquals(85, viewModel.state.value.plannedSize)
    }

    @Test
    fun viewModelPlaysAFullRound() {
        val viewModel = viewModel()
        viewModel.selectRoundLength(RoundLength.Everything)
        viewModel.start()
        assertEquals(Phase.Playing, viewModel.state.value.phase)
        assertEquals(3, viewModel.state.value.round.size)

        viewModel.next() // ignored: nothing chosen yet
        assertEquals(0, viewModel.state.value.index)

        val first = viewModel.state.value.current!!.dilemma
        viewModel.choose(0)
        viewModel.choose(1) // ignored: already answered
        viewModel.refuse() // ignored: already answered
        assertEquals(first.options[0], viewModel.state.value.currentAnswer?.option)
        assertEquals(1, viewModel.state.value.answers.size)

        viewModel.next()
        assertEquals(1, viewModel.state.value.index)
        assertNull(viewModel.state.value.currentAnswer)

        viewModel.choose(7) // ignored: no such option
        assertNull(viewModel.state.value.currentAnswer)
        viewModel.refuse()
        assertTrue(viewModel.state.value.currentAnswer!!.refused)
        viewModel.next()

        viewModel.choose(1)
        assertTrue(viewModel.state.value.isLast)
        viewModel.next()

        val finished = viewModel.state.value
        assertEquals(Phase.Portrait, finished.phase)
        val result = assertNotNull(finished.portrait)
        assertEquals(3, result.total)
        assertEquals(1, result.refused)

        viewModel.selectRoundLength(RoundLength.Short) // ignored outside setup
        assertEquals(RoundLength.Everything, viewModel.state.value.roundLength)

        viewModel.start() // play again
        assertEquals(Phase.Playing, viewModel.state.value.phase)
        assertTrue(viewModel.state.value.answers.isEmpty())
        assertNull(viewModel.state.value.portrait)

        viewModel.backToSetup()
        assertEquals(Phase.Setup, viewModel.state.value.phase)
        assertEquals(RoundLength.Everything, viewModel.state.value.roundLength)
        assertTrue(viewModel.state.value.round.isEmpty())
    }

    @Test
    fun answersAreIgnoredOutsideARound() {
        val viewModel = viewModel()
        viewModel.choose(0)
        viewModel.refuse()
        viewModel.next()
        assertEquals(Phase.Setup, viewModel.state.value.phase)
        assertTrue(viewModel.state.value.answers.isEmpty())
    }

    // Helpers

    private fun normVerdict(picked: Int, of: Int): String? {
        val dilemma = prejudice("p", normative(), plain())
        val answers = List(of) { Answer(dilemma, if (it < picked) dilemma.options[0] else dilemma.options[1]) }
        return portrait(answers).norm?.verdict?.title?.en
    }

    private fun viewModel() = LesserEvilViewModel(
        StartRoundUseCase(fixedRepository, SessionAudienceRepository(), Random(0)),
        DrawPortraitUseCase(fixedRepository),
        GetDeckSizesUseCase(fixedRepository, SessionAudienceRepository()),
    )

    private fun text(value: String) = Localized(value)

    private fun plain(label: String = "plain") = DilemmaOption(text(label))

    private fun normative() = DilemmaOption(text("norm"), normative = true)

    private fun valued(value: MoralValue) = DilemmaOption(text(value.name), value = value)

    private fun prejudice(id: String, vararg options: DilemmaOption) = Dilemma(id, Deck.Prejudice, text(id), text("?"), options.toList())

    private fun moral(id: String, vararg options: DilemmaOption) = Dilemma(id, Deck.Moral, text(id), text("?"), options.toList())

    private val fixedRepository = object : DilemmaRepository {
        override fun dilemmas() = listOf(
            prejudice("p1", normative(), plain()),
            moral("m1", valued(MoralValue.Loyalty), valued(MoralValue.Principle)),
            moral("m2", valued(MoralValue.Fairness), valued(MoralValue.GreaterGood), valued(MoralValue.SelfInterest)),
        )

        override fun reflections(deck: Deck) = listOf(text("think"))

        override fun verdicts() = repository.verdicts()
    }

    // Audience

    @Test
    fun theRepositoryTagsDilemmasWithTheirAudience() {
        val ids = repository.dilemmas().map { it.id }.toSet()
        assertTrue(ids.containsAll(DILEMMA_AUDIENCE.keys), "unknown ids: ${DILEMMA_AUDIENCE.keys - ids}")
        assertTrue(DILEMMA_AUDIENCE.values.none { it.isEmpty() })
        assertEquals(setOf(Audience.Roma), repository.dilemmas().first { it.id == "prejudice-20" }.audience)
    }

    @Test
    fun dilemmasAboutHiddenGroupsAreNeverDealtNorCounted() {
        val audience = SessionAudienceRepository()
        val start = StartRoundUseCase(repository, audience, Random(6))
        val sizes = GetDeckSizesUseCase(repository, audience)
        val all = sizes()

        audience.setHidden(setOf(Audience.Roma, Audience.Obesity))
        val hidden = repository.dilemmas().filter { it.audience.any { group -> group in audience.hidden.value } }
        assertTrue(hidden.isNotEmpty())
        val round = start(Deck.entries.toSet(), size = null)
        assertEquals(repository.dilemmas().size - hidden.size, round.size)
        assertTrue(round.none { card -> card.dilemma.audience.any { it == Audience.Roma || it == Audience.Obesity } })
        Deck.entries.forEach { deck ->
            assertEquals(all.getValue(deck) - hidden.count { it.deck == deck }, sizes().getValue(deck), deck.name)
        }

        audience.setHidden(Audience.entries.toSet())
        assertTrue(start(Deck.entries.toSet(), size = null).all { it.dilemma.audience.isEmpty() })
        assertEquals(Deck.entries.toSet(), sizes().keys)
    }
}
