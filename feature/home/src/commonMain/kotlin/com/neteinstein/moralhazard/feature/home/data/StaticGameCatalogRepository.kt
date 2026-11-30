package com.neteinstein.moralhazard.feature.home.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.home.domain.model.GameAccent
import com.neteinstein.moralhazard.feature.home.domain.model.GameId
import com.neteinstein.moralhazard.feature.home.domain.model.GameInfo
import com.neteinstein.moralhazard.feature.home.domain.repository.GameCatalogRepository

/** Original copy, authored in-repo (see AGENTS.md "Content"). */
class StaticGameCatalogRepository : GameCatalogRepository {
    override fun games(): List<GameInfo> = listOf(
        GameInfo(
            id = GameId.IncorrectQuestions,
            title = Localized(en = "Very Incorrect Questions", pt = "Perguntas Muito Incorrectas"),
            tagline = Localized(en = "A card game for the table. Not for the faint-hearted.", pt = "Um jogo de cartas para a mesa. Não é para coninhas."),
            description = Localized(en = "272 cards, 12 ways to play. Pass one phone around, or just use it to read the cards.", pt = "272 cartas, 12 dinâmicas. Passa um telemóvel de mão em mão, ou usa-o só para ler as cartas."),
            accent = GameAccent.Violet,
        ),
        GameInfo(
            id = GameId.LesserEvil,
            title = Localized(en = "The Lesser Evil", pt = "O Mal Menor"),
            tagline = Localized(en = "Two bad options. Pick one. Live with it.", pt = "Duas más opções. Escolhe uma. Vive com isso."),
            description = Localized(en = "Absurd moral dilemmas. We keep score of your corruption, and so does someone downstairs.", pt = "Dilemas morais absurdos. Contamos a tua corrupção, e alguém lá em baixo também."),
            accent = GameAccent.Red,
        ),
        GameInfo(
            id = GameId.DevilsDeal,
            title = Localized(en = "Deal With the Devil", pt = "Pacto com o Diabo"),
            tagline = Localized(en = "Read the fine print. Or don't. We prefer don't.", pt = "Lê as letras pequenas. Ou não. Preferimos que não."),
            description = Localized(en = "Trade slices of your soul for perks. Hit zero and the house keeps everything.", pt = "Troca fatias da tua alma por regalias. Chega a zero e a casa fica com tudo."),
            accent = GameAccent.Yellow,
        ),
        GameInfo(
            id = GameId.Epitaph,
            title = Localized(en = "Epitaph Engraver", pt = "Gravador de Epitáfios"),
            tagline = Localized(en = "Pre-write your tombstone. Save your family the trouble.", pt = "Escreve já a tua lápide. Poupa trabalho à família."),
            description = Localized(en = "Generate the last word on your life, carved in stone and unfortunately accurate.", pt = "Gera a última palavra sobre a tua vida, gravada em pedra e infelizmente certeira."),
            accent = GameAccent.Teal,
        ),
    )

    override fun greetings(): List<Localized> = listOf(
        Localized(en = "Welcome back. We kept your seat warm. Very warm.", pt = "Bem-vindo de volta. Guardámos-te o lugar quente. Muito quente."),
        Localized(en = "Your conscience called. We let it go to voicemail.", pt = "A tua consciência ligou. Deixámos ir para o voicemail."),
        Localized(en = "Abandon all hope. Keep the app open, though.", pt = "Abandona toda a esperança. Mas mantém a app aberta."),
        Localized(en = "Today's forecast: 100% chance of poor decisions.", pt = "Previsão para hoje: 100% de probabilidade de más decisões."),
        Localized(en = "Morally flexible? You'll fit right in.", pt = "Moralmente flexível? Vais encaixar na perfeição."),
        Localized(en = "Remember: it's only a sin if someone's watching. Someone is.", pt = "Lembra-te: só é pecado se alguém estiver a ver. Alguém está."),
    )
}
