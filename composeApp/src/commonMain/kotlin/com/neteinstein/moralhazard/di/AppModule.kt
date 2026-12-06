package com.neteinstein.moralhazard.di

import com.neteinstein.moralhazard.core.audience.AudienceRepository
import com.neteinstein.moralhazard.core.audience.ObserveHiddenAudienceUseCase
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.audience.SetHiddenAudienceUseCase
import com.neteinstein.moralhazard.feature.agegate.data.InMemoryRetroQuizRepository
import com.neteinstein.moralhazard.feature.agegate.data.SettingsAgeGateRepository
import com.neteinstein.moralhazard.feature.agegate.domain.repository.AgeGateRepository
import com.neteinstein.moralhazard.feature.agegate.domain.repository.RetroQuizRepository
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.ConfirmAdultUseCase
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.DealRetroQuizUseCase
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.IsAdultConfirmedUseCase
import com.neteinstein.moralhazard.feature.agegate.ui.screens.AgeGateViewModel
import com.neteinstein.moralhazard.feature.audience.ui.screens.AudienceViewModel
import com.neteinstein.moralhazard.feature.dilemma.data.InMemoryDilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.DrawPortraitUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.GetDeckSizesUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.StartRoundUseCase
import com.neteinstein.moralhazard.feature.dilemma.ui.screens.LesserEvilViewModel
import com.neteinstein.moralhazard.feature.home.data.StaticGameCatalogRepository
import com.neteinstein.moralhazard.feature.home.domain.repository.GameCatalogRepository
import com.neteinstein.moralhazard.feature.home.domain.usecase.GetHomeFeedUseCase
import com.neteinstein.moralhazard.feature.home.ui.screens.HomeViewModel
import com.neteinstein.moralhazard.feature.honest.data.InMemoryConfessionRepository
import com.neteinstein.moralhazard.feature.honest.domain.repository.ConfessionRepository
import com.neteinstein.moralhazard.feature.honest.domain.usecase.DealConfessionsUseCase
import com.neteinstein.moralhazard.feature.honest.domain.usecase.SummariseConfessionsUseCase
import com.neteinstein.moralhazard.feature.honest.ui.screens.HonestViewModel
import com.neteinstein.moralhazard.feature.judge.data.InMemoryCaseRepository
import com.neteinstein.moralhazard.feature.judge.domain.repository.CaseRepository
import com.neteinstein.moralhazard.feature.judge.domain.usecase.DealCasesUseCase
import com.neteinstein.moralhazard.feature.judge.domain.usecase.SummariseRulingsUseCase
import com.neteinstein.moralhazard.feature.judge.ui.screens.JudgeViewModel
import com.neteinstein.moralhazard.feature.ranking.data.InMemoryRankingRepository
import com.neteinstein.moralhazard.feature.ranking.domain.repository.RankingRepository
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.DealRankingsUseCase
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.SummariseRankingsUseCase
import com.neteinstein.moralhazard.feature.ranking.ui.screens.RankingViewModel
import com.neteinstein.moralhazard.feature.settings.data.SettingsPreferencesRepository
import com.neteinstein.moralhazard.feature.settings.domain.repository.PreferencesRepository
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.SetLanguageModeUseCase
import com.neteinstein.moralhazard.feature.settings.domain.usecase.SetThemeModeUseCase
import com.neteinstein.moralhazard.feature.settings.ui.screens.SettingsViewModel
import com.neteinstein.moralhazard.feature.yesorno.data.InMemoryQuestionRepository
import com.neteinstein.moralhazard.feature.yesorno.domain.repository.QuestionRepository
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.DealQuestionsUseCase
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.SummariseUseCase
import com.neteinstein.moralhazard.feature.yesorno.ui.screens.YesOrNoViewModel
import com.neteinstein.moralhazard.ui.AppViewModel
import com.russhwolf.settings.Settings
import kotlin.random.Random
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * The single place where every dependency in the app is registered. Platforms only call [initKoin];
 * they never declare modules of their own.
 */
val appModule: Module = module {
    // Core
    single<Settings> { Settings() }
    single<Random> { Random.Default }

    // App shell
    viewModelOf(::AppViewModel)

    // Feature: age gate
    singleOf(::SettingsAgeGateRepository) bind AgeGateRepository::class
    factoryOf(::IsAdultConfirmedUseCase)
    factoryOf(::ConfirmAdultUseCase)
    singleOf(::InMemoryRetroQuizRepository) bind RetroQuizRepository::class
    factoryOf(::DealRetroQuizUseCase)
    viewModelOf(::AgeGateViewModel)

    // Audience: the groups whose cards are hidden this session (core/audience), and the question (feature/audience)
    singleOf(::SessionAudienceRepository) bind AudienceRepository::class
    factoryOf(::ObserveHiddenAudienceUseCase)
    factoryOf(::SetHiddenAudienceUseCase)
    viewModel { (editing: Boolean) -> AudienceViewModel(get(), get(), editing) }

    // Feature: home
    singleOf(::StaticGameCatalogRepository) bind GameCatalogRepository::class
    factoryOf(::GetHomeFeedUseCase)
    viewModelOf(::HomeViewModel)

    // Feature: The Lesser Evil
    singleOf(::InMemoryDilemmaRepository) bind DilemmaRepository::class
    factoryOf(::StartRoundUseCase)
    factoryOf(::GetDeckSizesUseCase)
    factoryOf(::DrawPortraitUseCase)
    viewModelOf(::LesserEvilViewModel)

    // Feature: Yes or No? Why?
    singleOf(::InMemoryQuestionRepository) bind QuestionRepository::class
    factoryOf(::DealQuestionsUseCase)
    factoryOf(::SummariseUseCase)
    viewModelOf(::YesOrNoViewModel)

    // Feature: Rank them!
    singleOf(::InMemoryRankingRepository) bind RankingRepository::class
    factoryOf(::DealRankingsUseCase)
    factoryOf(::SummariseRankingsUseCase)
    viewModelOf(::RankingViewModel)

    // Feature: Are you really honest?
    singleOf(::InMemoryConfessionRepository) bind ConfessionRepository::class
    factoryOf(::DealConfessionsUseCase)
    factoryOf(::SummariseConfessionsUseCase)
    viewModelOf(::HonestViewModel)

    // Feature: You're the judge and jury!
    singleOf(::InMemoryCaseRepository) bind CaseRepository::class
    factoryOf(::DealCasesUseCase)
    factoryOf(::SummariseRulingsUseCase)
    viewModelOf(::JudgeViewModel)

    // Feature: settings
    singleOf(::SettingsPreferencesRepository) bind PreferencesRepository::class
    factoryOf(::ObserveThemeModeUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::ObserveLanguageModeUseCase)
    factoryOf(::SetLanguageModeUseCase)
    viewModelOf(::SettingsViewModel)
}
