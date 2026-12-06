package com.neteinstein.moralhazard.feature.settings.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.settings.domain.model.LanguageMode
import com.neteinstein.moralhazard.feature.settings.domain.model.ThemeMode

/** Every user-facing string on the settings screen. */
object SettingsStrings {
    val Title = Localized(en = "Settings", pt = "Definições")
    val Appearance = Localized(en = "Appearance", pt = "Aspeto")
    val AppearanceHint = Localized(
        en = "Choose how dark you like it. Visually, at least.",
        pt = "Escolhe quão escuro gostas. Visualmente, pelo menos.",
    )
    val Language = Localized(en = "Language", pt = "Idioma")
    val LanguageHint = Localized(
        en = "The games, the cards and the insults, in your language.",
        pt = "Os jogos, as cartas e os insultos, na tua língua.",
    )
    val AudienceTitle = Localized(en = "Audience", pt = "Público")
    val AudienceNothingHidden = Localized(
        en = "Nothing is hidden: any card can come up, whoever it's about.",
        pt = "Nada está escondido: qualquer carta pode sair, seja sobre quem for.",
    )
    val AudienceHidden = Localized(
        en = "Cards about these groups stay out of every game until you close the app:",
        pt = "As cartas sobre estes grupos ficam fora de todos os jogos até fechares a app:",
    )
    val AudienceChoose = Localized(en = "Choose groups to hide", pt = "Escolher grupos a esconder")
    val AudienceChange = Localized(en = "Change", pt = "Alterar")
    val AudienceShowAll = Localized(en = "Show all", pt = "Mostrar tudo")
    val FinePrint = Localized(en = "Fine print", pt = "Letras pequenas")
    val FinePrintBody = Localized(
        en = "Moral Hazard is a collection of dark-humour games. Every scenario is fiction. " +
            "No souls were harmed in the making of this app (contractually, we cannot say the same for yours).",
        pt = "O Moral Hazard é uma coleção de jogos de humor negro. Todos os cenários são ficção. " +
            "Nenhuma alma foi magoada na criação desta app (contratualmente, não podemos dizer o mesmo da tua).",
    )

    fun label(mode: ThemeMode): Localized = when (mode) {
        ThemeMode.System -> Localized(en = "System", pt = "Sistema")
        ThemeMode.Light -> Localized(en = "Light", pt = "Claro")
        ThemeMode.Dark -> Localized(en = "Dark", pt = "Escuro")
    }

    // Language names are shown in their own language so anyone can find theirs.
    fun label(mode: LanguageMode): Localized = when (mode) {
        LanguageMode.System -> Localized(en = "System", pt = "Sistema")
        LanguageMode.English -> Localized("English")
        LanguageMode.Portuguese -> Localized("Português")
    }
}
