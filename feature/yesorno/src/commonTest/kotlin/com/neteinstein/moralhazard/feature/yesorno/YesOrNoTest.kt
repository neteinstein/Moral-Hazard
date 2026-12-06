package com.neteinstein.moralhazard.feature.yesorno

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.yesorno.data.InMemoryQuestionRepository
import com.neteinstein.moralhazard.feature.yesorno.data.QUESTION_AUDIENCE
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Question
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Response
import com.neteinstein.moralhazard.feature.yesorno.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.DealQuestionsUseCase
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.SummariseUseCase
import com.neteinstein.moralhazard.feature.yesorno.ui.YesOrNoStrings
import com.neteinstein.moralhazard.feature.yesorno.ui.screens.YesOrNoPhase
import com.neteinstein.moralhazard.feature.yesorno.ui.screens.YesOrNoViewModel
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class YesOrNoTest {
    private val repository = InMemoryQuestionRepository()
    private val copy = repository.verdicts()
    private val summarise = SummariseUseCase(repository)

    // Content

    @Test
    fun theWholePackIsImported() {
        val questions = repository.questions()
        assertEquals(68, questions.size)
        assertEquals((61..128).map { "question-$it" }, questions.map { it.id })
    }

    @Test
    fun everyCardIsTranslated() {
        repository.questions().forEach { question ->
            (listOf(question.text) + question.answers).forEach { assertTrue(it.isComplete, "${question.id}: $it") }
        }
        (repository.whyPrompts() + copy.all.flatMap { listOf(it.title, it.description) }).forEach {
            assertTrue(it.isComplete, it.toString())
        }
    }

    @Test
    fun answersWithinACardAreDistinct() {
        repository.questions().forEach { assertEquals(it.answers.size, it.answers.toSet().size, it.id) }
    }

    @Test
    fun verdictTitlesAreDistinct() {
        assertEquals(copy.all.size, copy.all.map { it.title }.toSet().size)
    }

    @Test
    fun uiStringsAreTranslated() {
        RoundLength.entries.forEach { assertTrue(YesOrNoStrings.roundLength(it).isComplete) }
        assertTrue(YesOrNoStrings.Title.isComplete && YesOrNoStrings.Disclaimer.isComplete)
    }

    @Test
    fun invalidCardsAndResponsesAreRejected() {
        assertFailsWith<IllegalArgumentException> { Question("one", text("?"), listOf(text("a"))) }
        val card = Question("q", text("?"), listOf(text("a"), text("b")))
        assertFailsWith<IllegalArgumentException> { Response(card, text("c")) }
        assertFailsWith<IllegalArgumentException> { Response(card, text("a"), passed = true) }
    }

    // Dealing

    @Test
    fun dealsDistinctCardsUpToThePackSize() {
        val deal = DealQuestionsUseCase(repository, SessionAudienceRepository(), Random(4))
        val round = deal(size = 10)
        assertEquals(10, round.size)
        assertEquals(10, round.map { it.question.id }.toSet().size)
        assertTrue(round.all { it.why in repository.whyPrompts() })
        assertEquals(68, deal(size = null).size)
        assertEquals(68, deal(size = 500).size)
        assertEquals(68, deal.packSize)
    }

    // Summary

    @Test
    fun summaryCountsAnswersPassesAndYeses() {
        val yesNo = repository.questions().first { repository.yes() in it.answers }
        val open = repository.questions().first { it.isOpen }
        val result = summarise(
            listOf(
                Response(yesNo, repository.yes()),
                Response(yesNo, yesNo.answers[1]),
                Response(open, null),
                Response(open, null, passed = true),
            ),
        )
        assertEquals(4, result.total)
        assertEquals(3, result.answered)
        assertEquals(1, result.passed)
        assertEquals(1, result.yes)
        assertEquals(2, result.yesNoAnswered)
        assertEquals(copy.mostlyHonest, result.verdict)
    }

    @Test
    fun verdictFollowsThePassRate() {
        val open = repository.questions().first { it.isOpen }
        val said = Response(open, null)
        val passed = Response(open, null, passed = true)
        assertEquals(copy.openBook, summarise(listOf(said, said)).verdict)
        assertEquals(copy.mostlyHonest, summarise(listOf(said, said, said, passed)).verdict)
        assertEquals(copy.selectiveMemory, summarise(listOf(said, passed)).verdict)
        assertEquals(copy.pleadTheFifth, summarise(listOf(passed, passed)).verdict)
    }

    // ViewModel

    @Test
    fun plannedSizeFollowsLength() {
        val viewModel = viewModel()
        assertEquals(10, viewModel.state.value.plannedSize)
        viewModel.selectRoundLength(RoundLength.Everything)
        assertEquals(68, viewModel.state.value.plannedSize)
    }

    @Test
    fun viewModelPlaysAFullRound() {
        val viewModel = viewModel()
        viewModel.selectRoundLength(RoundLength.Short)
        viewModel.start()
        assertEquals(YesOrNoPhase.Playing, viewModel.state.value.phase)
        repeat(5) {
            val question = assertNotNull(viewModel.state.value.current).question
            viewModel.next() // ignored: not answered yet
            assertEquals(it, viewModel.state.value.index)
            if (question.isOpen) {
                viewModel.answer(0) // ignored: open cards have no buttons
                assertNull(viewModel.state.value.currentResponse)
                viewModel.answeredOutLoud()
            } else {
                viewModel.answeredOutLoud() // ignored: this card has buttons
                assertNull(viewModel.state.value.currentResponse)
                viewModel.answer(0)
            }
            viewModel.pass() // ignored: already answered
            assertEquals(false, viewModel.state.value.currentResponse?.passed)
            viewModel.next()
        }
        val state = viewModel.state.value
        assertEquals(YesOrNoPhase.Summary, state.phase)
        assertEquals(5, assertNotNull(state.summary).answered)
        assertEquals(copy.openBook, state.summary?.verdict)
        viewModel.backToSetup()
        assertEquals(YesOrNoPhase.Setup, viewModel.state.value.phase)
        assertEquals(RoundLength.Short, viewModel.state.value.roundLength)
    }

    @Test
    fun passingCountsAsAResponse() {
        val viewModel = viewModel()
        viewModel.start()
        viewModel.pass()
        assertEquals(true, viewModel.state.value.currentResponse?.passed)
        viewModel.next()
        assertEquals(1, viewModel.state.value.index)
    }

    private fun viewModel() = YesOrNoViewModel(
        DealQuestionsUseCase(repository, SessionAudienceRepository(), Random(0)),
        SummariseUseCase(repository)
    )

    private fun text(s: String) = Localized(s)

    // Audience

    @Test
    fun theRepositoryTagsCardsWithTheirAudience() {
        val ids = repository.questions().map { it.id }.toSet()
        assertTrue(ids.containsAll(QUESTION_AUDIENCE.keys), "unknown ids: ${QUESTION_AUDIENCE.keys - ids}")
        assertTrue(QUESTION_AUDIENCE.values.none { it.isEmpty() })
        assertEquals(setOf(Audience.Dwarfism), repository.questions().first { it.id == "question-61" }.audience)
    }

    @Test
    fun cardsAboutHiddenGroupsAreNeverDealt() {
        val audience = SessionAudienceRepository()
        val deal = DealQuestionsUseCase(repository, audience, Random(6))
        val total = repository.questions().size
        assertEquals(total, deal.packSize)

        audience.setHidden(setOf(Audience.Dwarfism))
        val aboutDwarfism = repository.questions().count { Audience.Dwarfism in it.audience }
        assertTrue(aboutDwarfism > 0)
        assertEquals(total - aboutDwarfism, deal.packSize)
        assertEquals(total - aboutDwarfism, deal(size = null).size)
        assertTrue(deal(size = null).none { Audience.Dwarfism in it.question.audience })

        audience.setHidden(Audience.entries.toSet())
        assertTrue(deal(size = null).all { it.question.audience.isEmpty() })

        audience.setHidden(emptySet())
        assertEquals(total, deal.packSize)
    }
}
