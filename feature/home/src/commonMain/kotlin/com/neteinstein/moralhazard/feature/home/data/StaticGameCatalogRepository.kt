package com.neteinstein.moralhazard.feature.home.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.home.domain.model.GameAccent
import com.neteinstein.moralhazard.feature.home.domain.model.GameId
import com.neteinstein.moralhazard.feature.home.domain.model.GameInfo
import com.neteinstein.moralhazard.feature.home.domain.repository.GameCatalogRepository

/** Lobby copy, original writing authored in-repo (see AGENTS.md "Content"). */
class StaticGameCatalogRepository : GameCatalogRepository {
    override fun games(): List<GameInfo> = listOf(
        GameInfo(
            id = GameId.LesserEvil,
            title = Localized(en = "The Lesser Evil", pt = "O Mal Menor"),
            tagline = Localized(en = "No right answers. Only revealing ones.", pt = "Não há respostas certas. Só reveladoras."),
            description = Localized(en = "135 dilemmas with no clean way out: who you hire, who you save, who you betray. Your choices say more about you than about the dilemma.", pt = "135 dilemas sem saída limpa: quem contratas, quem salvas, quem trais. As tuas escolhas dizem mais sobre ti do que sobre o dilema."),
            accent = GameAccent.Red,
        ),
        GameInfo(
            id = GameId.YesOrNo,
            title = Localized(en = "Yes or No? Why?", pt = "Sim ou Não? Porquê?"),
            tagline = Localized(en = "Answering is easy. Justifying it isn't.", pt = "Responder é fácil. Justificar já não."),
            description = Localized(en = "68 very incorrect questions to answer out loud, in company. Then everyone gets to ask why.", pt = "68 perguntas muito incorretas para responder em voz alta, em companhia. Depois toda a gente pode perguntar porquê."),
            accent = GameAccent.Yellow,
        ),
        GameInfo(
            id = GameId.Ranking,
            title = Localized(en = "Rank them!", pt = "Ordena-os!"),
            tagline = Localized(en = "Everything is bad. Put it in order.", pt = "Está tudo mal. Põe por ordem."),
            description = Localized(en = "16 lists of things you'd rather not compare. Drag them into your order, then defend it out loud.", pt = "16 listas de coisas que preferias não comparar. Arrasta-as para a tua ordem e depois defende-a em voz alta."),
            accent = GameAccent.Teal,
        ),
        GameInfo(
            id = GameId.Honest,
            title = Localized(en = "Are you really honest?", pt = "És mesmo honesto?"),
            tagline = Localized(en = "Confess. The room decides if it counts.", pt = "Confessa. A sala decide se conta."),
            description = Localized(en = "38 confessions to make out loud. Your friends stamp each one Believed or Doubted.", pt = "38 confissões para fazer em voz alta. Os teus amigos carimbam cada uma: Acreditamos ou Não convence."),
            accent = GameAccent.Violet,
        ),
        GameInfo(
            id = GameId.Judge,
            title = Localized(en = "You're the judge and jury!", pt = "És juiz e júri!"),
            tagline = Localized(en = "Two rulings. Neither is the good one.", pt = "Duas decisões. Nenhuma é a boa."),
            description = Localized(en = "40 cases with no clean verdict. Slam one of two huge buttons and live with the ruling.", pt = "40 casos sem veredicto limpo. Carrega num de dois botões enormes e vive com a decisão."),
            accent = GameAccent.Blue,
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
