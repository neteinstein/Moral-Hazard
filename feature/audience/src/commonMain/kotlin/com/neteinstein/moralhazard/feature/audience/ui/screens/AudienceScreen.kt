package com.neteinstein.moralhazard.feature.audience.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhBackground
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhTopBar
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MoralHazardTheme
import com.neteinstein.moralhazard.feature.audience.ui.AudienceStrings
import com.neteinstein.moralhazard.feature.audience.ui.components.AskStep
import com.neteinstein.moralhazard.feature.audience.ui.components.PickStep
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * "Do you want to filter according to your audience?", then the checklist. [editing] opens the checklist
 * straight away, from Settings. [onDone] fires once the choice is saved; [onBack] is the top bar's back
 * arrow, shown only when [editing].
 */
@Composable
fun AudienceScreen(
    editing: Boolean,
    onDone: () -> Unit,
    onBack: () -> Unit = {},
    viewModel: AudienceViewModel = koinViewModel { parametersOf(editing) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) {
        if (state.done) onDone()
    }
    AudienceContent(
        state = state,
        onYes = viewModel::filter,
        onNo = viewModel::showEverything,
        onToggle = viewModel::toggle,
        onClear = viewModel::clear,
        onBackToQuestion = viewModel::backToQuestion,
        onConfirm = viewModel::confirm,
        onBack = onBack,
    )
}

@Composable
fun AudienceContent(
    state: AudienceUiState,
    onYes: () -> Unit,
    onNo: () -> Unit,
    onToggle: (Audience) -> Unit,
    onClear: () -> Unit,
    onBackToQuestion: () -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { if (state.editing) MhTopBar(title = AudienceStrings.EditTitle.text(), onBack = onBack) },
        ) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    AudiencePhase.Ask -> AskStep(onYes = onYes, onNo = onNo)

                    AudiencePhase.Pick -> PickStep(
                        state = state,
                        onToggle = onToggle,
                        onClear = onClear,
                        onBackToQuestion = onBackToQuestion,
                        onConfirm = onConfirm,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun AudienceAskPreview() {
    MoralHazardTheme(darkTheme = true) {
        AudienceContent(
            state = AudienceUiState(),
            onYes = {},
            onNo = {},
            onToggle = {},
            onClear = {},
            onBackToQuestion = {},
            onConfirm = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun AudiencePickPreview() {
    MoralHazardTheme(darkTheme = true) {
        AudienceContent(
            state = AudienceUiState(phase = AudiencePhase.Pick, selected = setOf(Audience.Dwarfism, Audience.Roma)),
            onYes = {},
            onNo = {},
            onToggle = {},
            onClear = {},
            onBackToQuestion = {},
            onConfirm = {},
            onBack = {},
        )
    }
}
