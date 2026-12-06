package com.neteinstein.moralhazard.feature.audience

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.ObserveHiddenAudienceUseCase
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.audience.SetHiddenAudienceUseCase
import com.neteinstein.moralhazard.feature.audience.ui.AudienceStrings
import com.neteinstein.moralhazard.feature.audience.ui.screens.AudiencePhase
import com.neteinstein.moralhazard.feature.audience.ui.screens.AudienceViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AudienceViewModelTest {
    private val repository = SessionAudienceRepository()

    private fun viewModel(editing: Boolean = false) =
        AudienceViewModel(ObserveHiddenAudienceUseCase(repository), SetHiddenAudienceUseCase(repository), editing)

    @Test
    fun startsWithTheQuestion() {
        val state = viewModel().state.value
        assertEquals(AudiencePhase.Ask, state.phase)
        assertFalse(state.done)
        assertEquals(Audience.entries, state.groups)
    }

    @Test
    fun noShowsEverythingAndMovesOn() {
        repository.setHidden(setOf(Audience.Roma))
        val viewModel = viewModel()
        viewModel.showEverything()
        assertTrue(viewModel.state.value.done)
        assertEquals(emptySet(), repository.hidden.value)
    }

    @Test
    fun yesOpensTheChecklistAndConfirmHidesTheTickedGroups() {
        val viewModel = viewModel()
        viewModel.toggle(Audience.Dwarfism) // ignored: still on the question
        viewModel.filter()
        assertEquals(AudiencePhase.Pick, viewModel.state.value.phase)
        assertEquals(emptySet(), viewModel.state.value.selected)

        viewModel.toggle(Audience.Dwarfism)
        viewModel.toggle(Audience.Roma)
        viewModel.toggle(Audience.Obesity)
        viewModel.toggle(Audience.Roma)
        assertEquals(setOf(Audience.Dwarfism, Audience.Obesity), viewModel.state.value.selected)
        assertEquals(emptySet(), repository.hidden.value, "nothing is saved before confirming")

        viewModel.confirm()
        assertTrue(viewModel.state.value.done)
        assertEquals(setOf(Audience.Dwarfism, Audience.Obesity), repository.hidden.value)
    }

    @Test
    fun confirmingWithNothingTickedShowsEverything() {
        repository.setHidden(setOf(Audience.Women))
        val viewModel = viewModel(editing = true)
        viewModel.clear()
        viewModel.confirm()
        assertEquals(emptySet(), repository.hidden.value)
    }

    @Test
    fun backToTheQuestionKeepsTheTicks() {
        val viewModel = viewModel()
        viewModel.filter()
        viewModel.toggle(Audience.TransPeople)
        viewModel.backToQuestion()
        assertEquals(AudiencePhase.Ask, viewModel.state.value.phase)
        viewModel.filter()
        assertEquals(setOf(Audience.TransPeople), viewModel.state.value.selected)
    }

    @Test
    fun editingOpensTheChecklistWithTheCurrentChoice() {
        repository.setHidden(setOf(Audience.Roma, Audience.Muslims))
        val viewModel = viewModel(editing = true)
        val state = viewModel.state.value
        assertEquals(AudiencePhase.Pick, state.phase)
        assertTrue(state.editing)
        assertEquals(setOf(Audience.Roma, Audience.Muslims), state.selected)

        viewModel.backToQuestion() // Settings has its own back
        assertEquals(AudiencePhase.Pick, viewModel.state.value.phase)
        viewModel.showEverything() // only from the question
        assertFalse(viewModel.state.value.done)

        viewModel.toggle(Audience.Muslims)
        viewModel.confirm()
        assertEquals(setOf(Audience.Roma), repository.hidden.value)
    }

    @Test
    fun nothingChangesOnceDone() {
        val viewModel = viewModel()
        viewModel.filter()
        viewModel.toggle(Audience.Autism)
        viewModel.confirm()
        viewModel.toggle(Audience.Women)
        viewModel.clear()
        viewModel.backToQuestion()
        viewModel.confirm()
        assertEquals(setOf(Audience.Autism), viewModel.state.value.selected)
        assertEquals(AudiencePhase.Pick, viewModel.state.value.phase)
        assertEquals(setOf(Audience.Autism), repository.hidden.value)
    }

    @Test
    fun stringsAreTranslated() {
        listOf(
            AudienceStrings.Kicker, AudienceStrings.Title, AudienceStrings.Body, AudienceStrings.Question,
            AudienceStrings.Yes, AudienceStrings.No, AudienceStrings.PickKicker, AudienceStrings.PickTitle,
            AudienceStrings.PickBody, AudienceStrings.EditBody, AudienceStrings.EditTitle, AudienceStrings.ClearAll, AudienceStrings.Back,
        ).forEach { assertTrue(it.isComplete, it.toString()) }
        listOf(0, 1, 2, 21).forEach { count ->
            assertTrue(AudienceStrings.confirm(count, editing = false).isComplete)
            assertTrue(AudienceStrings.confirm(count, editing = true).isComplete)
        }
        assertEquals("Hide 1 group and play", AudienceStrings.confirm(1, editing = false).en)
        assertEquals("Esconder 3 grupos", AudienceStrings.confirm(3, editing = true).pt)
    }
}
