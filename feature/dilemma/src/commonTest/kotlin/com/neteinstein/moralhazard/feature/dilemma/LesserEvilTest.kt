package com.neteinstein.moralhazard.feature.dilemma

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.data.InMemoryDilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Dilemma
import com.neteinstein.moralhazard.feature.dilemma.domain.model.DilemmaOption
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Side
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.JudgeSoulUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.StartDilemmaRoundUseCase
import com.neteinstein.moralhazard.feature.dilemma.ui.screens.LesserEvilViewModel
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LesserEvilTest {
    private val repository = InMemoryDilemmaRepository()

    @Test
    fun contentHasUniqueIdsAndEnoughForARound() {
        val dilemmas = repository.dilemmas()
        assertEquals(dilemmas.size, dilemmas.map { it.id }.toSet().size)
        assertTrue(dilemmas.size >= StartDilemmaRoundUseCase.ROUND_SIZE)
    }

    @Test
    fun everyDilemmaIsTranslated() {
        repository.dilemmas().forEach { dilemma ->
            val texts = listOf(dilemma.prompt) + Side.entries.flatMap { listOf(dilemma.option(it).text, dilemma.option(it).aftermath) }
            texts.forEach { assertTrue(it.isComplete, "${dilemma.id}: $it") }
        }
    }

    @Test
    fun verdictsAreTranslated() {
        val judge = JudgeSoulUseCase()
        listOf(0, 2, 4, 6, 10).map { judge(it, 10) }.forEach { verdict ->
            assertTrue(verdict.title.isComplete && verdict.description.isComplete, verdict.toString())
        }
    }

    @Test
    fun roundIsDistinctAndSized() {
        val round = StartDilemmaRoundUseCase(repository, Random(42))()
        assertEquals(StartDilemmaRoundUseCase.ROUND_SIZE, round.size)
        assertEquals(round.size, round.toSet().size)
    }

    @Test
    fun roundIsDeterministicForSeed() {
        assertEquals(
            StartDilemmaRoundUseCase(repository, Random(3))(),
            StartDilemmaRoundUseCase(repository, Random(3))(),
        )
    }

    @Test
    fun percentagesAreComplementary() {
        repository.dilemmas().forEach { dilemma ->
            assertEquals(100, dilemma.percentChoosing(Side.A) + dilemma.percentChoosing(Side.B))
        }
    }

    @Test
    fun invalidDilemmaIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            Dilemma("x", text("?"), DilemmaOption(text("a"), 9, text("")), DilemmaOption(text("b"), 0, text("")), percentChoosingA = 50)
        }
    }

    @Test
    fun verdictScalesWithCorruption() {
        val judge = JudgeSoulUseCase()
        assertEquals("Suspiciously Saintly", judge(0, 10).title.en)
        assertEquals("Mostly Harmless", judge(2, 10).title.en)
        assertEquals("Morally Flexible", judge(4, 10).title.en)
        assertEquals("HR Has Been Notified", judge(6, 10).title.en)
        assertEquals("Management Material", judge(10, 10).title.en)
        assertEquals("Suspiciously Saintly", judge(0, 0).title.en)
    }

    @Test
    fun viewModelPlaysAFullRound() {
        val viewModel = LesserEvilViewModel(StartDilemmaRoundUseCase(fixedRepository, Random(0)), JudgeSoulUseCase())

        viewModel.next() // ignored: nothing chosen yet
        assertEquals(0, viewModel.state.value.index)

        viewModel.choose(Side.A)
        viewModel.choose(Side.B) // ignored: already chosen
        assertEquals(Side.A, viewModel.state.value.chosen)
        assertEquals(3, viewModel.state.value.corruption)

        viewModel.next()
        assertEquals(1, viewModel.state.value.index)
        assertNull(viewModel.state.value.chosen)

        viewModel.choose(Side.B)
        viewModel.next()

        val finished = viewModel.state.value
        assertEquals(3, finished.corruption)
        assertEquals(6, finished.worstPossible)
        assertEquals("HR Has Been Notified", assertNotNull(finished.verdict).title.en)

        viewModel.restart()
        assertNull(viewModel.state.value.verdict)
        assertEquals(0, viewModel.state.value.corruption)
    }

    private fun text(value: String) = Localized(value)

    private val fixedRepository = object : DilemmaRepository {
        override fun dilemmas() = listOf(
            Dilemma(
                "one",
                text("?"),
                DilemmaOption(text("bad"), 3, text("")),
                DilemmaOption(text("good"), 0, text("")),
                percentChoosingA = 50
            ),
            Dilemma(
                "two",
                text("?"),
                DilemmaOption(text("bad"), 3, text("")),
                DilemmaOption(text("good"), 0, text("")),
                percentChoosingA = 50
            ),
        )
    }
}
