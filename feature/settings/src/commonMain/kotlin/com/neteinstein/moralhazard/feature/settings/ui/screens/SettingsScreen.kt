package com.neteinstein.moralhazard.feature.settings.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhBackground
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhTopBar
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.KickerTextStyle
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MoralHazardTheme
import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode
import com.neteinstein.moralhazard.feature.settings.ui.SettingsStrings
import org.koin.compose.viewmodel.koinViewModel

/** [onChangeAudience] opens the audience checklist, to change which groups' cards are hidden. */
@Composable
fun SettingsScreen(onBack: () -> Unit, onChangeAudience: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onBack = onBack,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onLanguageModeSelected = viewModel::onLanguageModeSelected,
        onChangeAudience = onChangeAudience,
        onShowAllAudience = viewModel::onShowAllAudience,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onLanguageModeSelected: (LanguageMode) -> Unit,
    onChangeAudience: () -> Unit,
    onShowAllAudience: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = SettingsStrings.Title.text(), onBack = onBack) },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(PaddingValues(horizontal = 20.dp, vertical = 12.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AudienceSection(
                    hidden = state.hiddenAudience,
                    onChange = onChangeAudience,
                    onShowAll = onShowAllAudience,
                    modifier = Modifier.widthIn(max = 560.dp),
                )
                Section(title = SettingsStrings.Appearance.text(), modifier = Modifier.widthIn(max = 560.dp)) {
                    Text(
                        SettingsStrings.AppearanceHint.text(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        ThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = state.themeMode == mode,
                                onClick = { onThemeModeSelected(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                                label = { Text(SettingsStrings.label(mode).text()) },
                            )
                        }
                    }
                }
                Section(title = SettingsStrings.Language.text(), modifier = Modifier.widthIn(max = 560.dp)) {
                    Text(
                        SettingsStrings.LanguageHint.text(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        LanguageMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = state.languageMode == mode,
                                onClick = { onLanguageModeSelected(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index, LanguageMode.entries.size),
                                label = { Text(SettingsStrings.label(mode).text()) },
                            )
                        }
                    }
                }
                Section(title = SettingsStrings.FinePrint.text(), modifier = Modifier.widthIn(max = 560.dp)) {
                    Text(
                        SettingsStrings.FinePrintBody.text(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Which groups' cards are hidden this session, with a way to change that or show everything again. */
@Composable
private fun AudienceSection(hidden: List<Audience>, onChange: () -> Unit, onShowAll: () -> Unit, modifier: Modifier = Modifier) {
    Section(title = SettingsStrings.AudienceTitle.text(), modifier = modifier) {
        Text(
            (if (hidden.isEmpty()) SettingsStrings.AudienceNothingHidden else SettingsStrings.AudienceHidden).text(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (hidden.isNotEmpty()) {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                hidden.forEach { group ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(MhTheme.accents.teal))
                        Text(group.label.text(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 10.dp))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onChange,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text((if (hidden.isEmpty()) SettingsStrings.AudienceChoose else SettingsStrings.AudienceChange).text())
            }
            if (hidden.isNotEmpty()) {
                Button(onClick = onShowAll, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(SettingsStrings.AudienceShowAll.text())
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(title.uppercase(), style = KickerTextStyle, color = MaterialTheme.colorScheme.primary)
            Column(Modifier.padding(top = 8.dp)) { content() }
        }
    }
}

@Preview
@Composable
private fun SettingsContentPreview() {
    MoralHazardTheme(darkTheme = true) {
        SettingsContent(
            state = SettingsUiState(ThemeMode.Dark, LanguageMode.Portuguese, listOf(Audience.Dwarfism, Audience.Roma)),
            onBack = {},
            onThemeModeSelected = {},
            onLanguageModeSelected = {},
            onChangeAudience = {},
            onShowAllAudience = {},
        )
    }
}
