package com.neteinstein.moralhazard.feature.agegate

import com.neteinstein.moralhazard.feature.agegate.data.SettingsAgeGateRepository
import com.neteinstein.moralhazard.feature.agegate.domain.model.Dodge
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption
import com.neteinstein.moralhazard.feature.agegate.domain.model.SHRINK_STEPS
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.ConfirmAdultUseCase
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.IsAdultConfirmedUseCase
import com.neteinstein.moralhazard.feature.agegate.ui.AgeGateStrings
import com.neteinstein.moralhazard.feature.agegate.ui.screens.AgeGatePhase
import com.neteinstein.moralhazard.feature.agegate.ui.screens.AgeGateViewModel
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class AgeGateTest {
    private val settings = MapSettings()
    private val repository = SettingsAgeGateRepository(settings)
    private val viewModel = AgeGateViewModel(ConfirmAdultUseCase(repository))

    @Test
    fun adultsAreLetInAndRemembered() {
        assertFalse(IsAdultConfirmedUseCase(repository)())
        viewModel.iAmAnAdult()
        assertEquals(AgeGatePhase.Admitted, viewModel.state.value.phase)
        assertTrue(IsAdultConfirmedUseCase(SettingsAgeGateRepository(settings))())
    }

    @Test
    fun minorsAreNeverLetIn() {
        viewModel.iAmNotAnAdult()
        assertEquals(AgeGatePhase.Minor, viewModel.state.value.phase)
        viewModel.iAmAnAdult() // ignored: no way back from the minor page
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
        ) + AgeGateStrings.Taunts + MinorOption.entries.flatMap { option -> (0..6).map { AgeGateStrings.option(option, it) } }
        all.forEach { assertTrue(it.isComplete, it.toString()) }
        assertEquals(AgeGateStrings.Taunts.last(), AgeGateStrings.taunt(999))
    }
}
