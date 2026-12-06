package com.neteinstein.moralhazard.feature.agegate

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.agegate.data.InMemoryRetroQuizRepository
import com.neteinstein.moralhazard.feature.agegate.data.SettingsAgeGateRepository
import com.neteinstein.moralhazard.feature.agegate.domain.model.DealtRetroQuestion
import com.neteinstein.moralhazard.feature.agegate.domain.model.Dodge
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption
import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroObject
import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroQuestion
import com.neteinstein.moralhazard.feature.agegate.domain.model.SHRINK_STEPS
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.ConfirmAdultUseCase
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.DealRetroQuizUseCase
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.IsAdultConfirmedUseCase
import com.neteinstein.moralhazard.feature.agegate.ui.AgeGateStrings
import com.neteinstein.moralhazard.feature.agegate.ui.screens.AgeGatePhase
import com.neteinstein.moralhazard.feature.agegate.ui.screens.AgeGateViewModel
import com.russhwolf.settings.MapSettings
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AgeGateTest {
    private val settings = MapSettings()
    private val repository = SettingsAgeGateRepository(settings)
    private val quizRepository = InMemoryRetroQuizRepository()
    private val viewModel = AgeGateViewModel(ConfirmAdultUseCase(repository), DealRetroQuizUseCase(quizRepository, Random(0)))

    private fun AgeGateViewModel.answerRight() = answer(assertNotNull(state.value.currentQuestion).correct)

    private fun AgeGateViewModel.answerWrong() = answer((assertNotNull(state.value.currentQuestion).correct + 1) % 4)

    @Test
    fun adultsAreLetInAfterNamingAnObjectAndRemembered() {
        assertFalse(IsAdultConfirmedUseCase(repository)())
        viewModel.iAmAnAdult()
        assertEquals(AgeGatePhase.Quiz, viewModel.state.value.phase)
        assertFalse(repository.isAdultConfirmed(), "saying so isn't enough")

        viewModel.answerRight()
        assertEquals(AgeGatePhase.Admitted, viewModel.state.value.phase)
        assertTrue(IsAdultConfirmedUseCase(SettingsAgeGateRepository(settings))())
    }

    // Quiz

    @Test
    fun theQuizShowsEveryObjectOnceWithItsAnswersShuffled() {
        viewModel.iAmAnAdult()
        val quiz = viewModel.state.value.quiz
        assertEquals(RetroObject.entries.toSet(), quiz.map { it.item }.toSet())
        assertEquals(RetroObject.entries.size, quiz.size)
        val byItem = quizRepository.questions().associateBy { it.item }
        quiz.forEach { dealt ->
            val question = byItem.getValue(dealt.item)
            assertEquals((question.decoys + question.answer).toSet(), dealt.answers.toSet())
            assertEquals(question.answer, dealt.answers[dealt.correct])
        }
        assertEquals(0, viewModel.state.value.quizIndex)
    }

    @Test
    fun aWrongAnswerMovesOnToTheNextObject() {
        viewModel.iAmAnAdult()
        val first = viewModel.state.value.currentQuestion
        viewModel.answerWrong()
        val state = viewModel.state.value
        assertEquals(AgeGatePhase.Quiz, state.phase)
        assertEquals(1, state.quizIndex)
        assertEquals(1, state.misses)
        assertNotEquals(first, state.currentQuestion)
        assertFalse(repository.isAdultConfirmed())

        viewModel.answerRight() // the second object counts just the same
        assertEquals(AgeGatePhase.Admitted, viewModel.state.value.phase)
        assertTrue(repository.isAdultConfirmed())
    }

    @Test
    fun missingEveryObjectAsksIfTheyreTooYoungAndOffersAReshuffledRetry() {
        viewModel.iAmAnAdult()
        val firstRound = viewModel.state.value.quiz
        repeat(RetroObject.entries.size) { viewModel.answerWrong() }
        assertEquals(AgeGatePhase.TooYoung, viewModel.state.value.phase)
        assertEquals(RetroObject.entries.size, viewModel.state.value.misses)
        assertFalse(repository.isAdultConfirmed())
        viewModel.answer(0) // ignored: no quiz on screen
        assertEquals(AgeGatePhase.TooYoung, viewModel.state.value.phase)

        viewModel.retryQuiz()
        val state = viewModel.state.value
        assertEquals(AgeGatePhase.Quiz, state.phase)
        assertEquals(0, state.quizIndex)
        assertEquals(0, state.misses)
        assertNotEquals(firstRound, state.quiz)
        viewModel.answerRight()
        assertTrue(repository.isAdultConfirmed())
    }

    @Test
    fun admittingToBeingTooYoungLeadsToTheMinorPage() {
        viewModel.iAmAnAdult()
        repeat(RetroObject.entries.size) { viewModel.answerWrong() }
        viewModel.admitTooYoung()
        assertEquals(AgeGatePhase.Minor, viewModel.state.value.phase)
        assertFalse(repository.isAdultConfirmed())
    }

    @Test
    fun quizActionsOutsideTheQuizAreIgnored() {
        viewModel.answer(0)
        viewModel.retryQuiz()
        viewModel.admitTooYoung()
        assertEquals(AgeGatePhase.Ask, viewModel.state.value.phase)
        viewModel.iAmAnAdult()
        viewModel.answer(-1)
        viewModel.answer(99)
        assertEquals(0, viewModel.state.value.quizIndex)
        assertEquals(AgeGatePhase.Quiz, viewModel.state.value.phase)
    }

    @Test
    fun quizContentIsCompleteAndValid() {
        val questions = quizRepository.questions()
        assertEquals(RetroObject.entries, questions.map { it.item })
        questions.forEach { question ->
            (question.decoys + question.answer).forEach { assertTrue(it.isComplete, "${question.item}: $it") }
        }
        assertFailsWith<IllegalArgumentException> {
            RetroQuestion(RetroObject.Walkman, Localized("a"), listOf(Localized("a"), Localized("b"), Localized("c")))
        }
        assertFailsWith<IllegalArgumentException> { RetroQuestion(RetroObject.Walkman, Localized("a"), listOf(Localized("b"))) }
        assertFailsWith<IllegalArgumentException> { DealtRetroQuestion(RetroObject.Walkman, listOf(Localized("a")), correct = 1) }
    }

    @Test
    fun minorsAreNeverLetIn() {
        viewModel.iAmNotAnAdult()
        assertEquals(AgeGatePhase.Minor, viewModel.state.value.phase)
        viewModel.iAmAnAdult() // ignored: no way back from the minor page
        assertEquals(AgeGatePhase.Minor, viewModel.state.value.phase)
        repeat(50) {
            MinorOption.entries.filter { it.dodge != Dodge.None }.forEach(viewModel::choose)
            assertEquals(AgeGatePhase.Minor, viewModel.state.value.phase)
        }
        assertFalse(repository.isAdultConfirmed())
    }

    @Test
    fun everySneakyOptionDodges() {
        viewModel.iAmNotAnAdult()
        viewModel.choose(MinorOption.Mature)
        viewModel.choose(MinorOption.ParentsSaidSo)
        viewModel.choose(MinorOption.ParentsSaidSo)
        val state = viewModel.state.value
        assertEquals(1, state.attemptsOf(MinorOption.Mature))
        assertEquals(2, state.attemptsOf(MinorOption.ParentsSaidSo))
        assertEquals(3, state.totalAttempts)
        // The rewritten text is never the original "let me in" line.
        (1..12).forEach {
            assertNotEquals(AgeGateStrings.option(MinorOption.ParentsSaidSo, 0), AgeGateStrings.option(MinorOption.ParentsSaidSo, it))
        }
        (1..12).forEach { assertNotEquals(AgeGateStrings.option(MinorOption.Mature, 0), AgeGateStrings.option(MinorOption.Mature, it)) }
    }

    @Test
    fun theShrinkingOptionEventuallyLeaves() {
        viewModel.iAmNotAnAdult()
        repeat(SHRINK_STEPS) { viewModel.choose(MinorOption.TinyPeek) }
        assertTrue(viewModel.state.value.isGone(MinorOption.TinyPeek))
        viewModel.choose(MinorOption.TinyPeek) // ignored: it's gone
        assertEquals(SHRINK_STEPS, viewModel.state.value.attemptsOf(MinorOption.TinyPeek))
    }

    @Test
    fun onlyComingBackAt18Works() {
        viewModel.iAmNotAnAdult()
        viewModel.choose(MinorOption.ComeBackAt18)
        assertEquals(AgeGatePhase.SeeYouLater, viewModel.state.value.phase)
        viewModel.tryAgain()
        assertEquals(AgeGatePhase.Minor, viewModel.state.value.phase)
        assertFalse(repository.isAdultConfirmed())
    }

    @Test
    fun stringsAreTranslated() {
        val all = listOf(
            AgeGateStrings.Title, AgeGateStrings.Body, AgeGateStrings.Adult, AgeGateStrings.NotAdult, AgeGateStrings.MinorPrompt,
            AgeGateStrings.TinyPeekGone, AgeGateStrings.SeeYouTitle, AgeGateStrings.SeeYouBody, AgeGateStrings.TryAgain,
            AgeGateStrings.QuizKicker, AgeGateStrings.QuizTitle, AgeGateStrings.QuizBody, AgeGateStrings.MysteryObject,
            AgeGateStrings.TooYoungTitle, AgeGateStrings.TooYoungBody, AgeGateStrings.TooYoungRetry, AgeGateStrings.TooYoungAdmit,
            AgeGateStrings.quizProgress(2, 5),
        ) + AgeGateStrings.QuizMisses + AgeGateStrings.Taunts +
            MinorOption.entries.flatMap { option -> (0..6).map { AgeGateStrings.option(option, it) } }
        all.forEach { assertTrue(it.isComplete, it.toString()) }
        assertEquals(AgeGateStrings.Taunts.last(), AgeGateStrings.taunt(999))
        assertNull(AgeGateStrings.quizMiss(0))
        assertEquals(AgeGateStrings.QuizMisses.first(), AgeGateStrings.quizMiss(1))
        assertEquals(AgeGateStrings.QuizMisses.last(), AgeGateStrings.quizMiss(999))
    }
}
