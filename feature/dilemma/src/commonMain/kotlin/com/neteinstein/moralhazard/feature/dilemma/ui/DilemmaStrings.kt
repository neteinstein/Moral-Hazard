package com.neteinstein.moralhazard.feature.dilemma.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.MoralValue
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundLength

/** Every user-facing string in The Lesser Evil that isn't dilemma content. */
object DilemmaStrings {
    val Title = Localized(en = "The Lesser Evil", pt = "O Mal Menor")

    // Setup
    val SetupHeadline = Localized(en = "There is no right answer.", pt = "Não há resposta certa.")
    val SetupIntro = Localized(
        en = "Every option costs something. What you choose, and above all why, says more about you than about the dilemma. Answer honestly: nobody is watching. Well, almost nobody.",
        pt = "Todas as opções custam alguma coisa. O que escolhes, e sobretudo porquê, diz mais sobre ti do que sobre o dilema. Responde com honestidade: ninguém está a ver. Bem, quase ninguém.",
    )
    val DecksLabel = Localized(en = "Decks", pt = "Baralhos")
    val LengthLabel = Localized(en = "Round length", pt = "Duração da ronda")
    val Start = Localized(en = "Start", pt = "Começar")
    val Disclaimer = Localized(
        en = "These dilemmas touch on disability, race, religion, sexuality and more. They are here to make visible what usually runs on autopilot, not to catch anyone out.",
        pt = "Estes dilemas tocam em deficiência, raça, religião, sexualidade e mais. Servem para tornar visível o que normalmente fica no automático, não para 'apanhar' ninguém.",
    )

    fun deck(deck: Deck) = when (deck) {
        Deck.Prejudice -> Localized(en = "Equally Qualified", pt = "Igualmente Competentes")
        Deck.Moral -> Localized(en = "No Good Answer", pt = "Sem Resposta Boa")
        Deck.Taboo -> Localized(en = "Taboo", pt = "Tabu")
    }

    fun deckBlurb(deck: Deck) = when (deck) {
        Deck.Prejudice -> Localized(en = "One job, two equal candidates. Only one trait tells them apart.", pt = "Uma vaga, dois candidatos iguais. Só uma característica os distingue.")
        Deck.Moral -> Localized(en = "Every way out sacrifices someone or something.", pt = "Todas as saídas sacrificam alguém ou alguma coisa.")
        Deck.Taboo -> Localized(en = "The questions people only ever answer in their heads.", pt = "As perguntas a que só se responde em pensamento.")
    }

    fun dilemmaCount(count: Int) = Localized(en = "$count dilemmas", pt = "$count dilemas")

    fun roundLength(length: RoundLength) = when (val size = length.size) {
        null -> Localized(en = "All of them", pt = "Todos")
        else -> Localized("$size")
    }

    // Playing
    val Progress = Localized(en = "Progress", pt = "Progresso")
    val Refuse = Localized(en = "I refuse to choose", pt = "Recuso-me a escolher")
    val ThinkAboutIt = Localized(en = "Think about it", pt = "Pensa nisto")
    val RefusalReflection = Localized(
        en = "Refusing is also a choice. Someone else gets the job, or the consequences. Who pays for your clean hands?",
        pt = "Recusar também é uma escolha. Alguém fica com a vaga, ou com as consequências. Quem paga pelas tuas mãos limpas?",
    )
    val NextDilemma = Localized(en = "Next dilemma", pt = "Próximo dilema")
    val FaceJudgement = Localized(en = "See your portrait", pt = "Ver o teu retrato")

    fun dilemmaOf(number: Int, total: Int) = Localized(en = "DILEMMA $number OF $total", pt = "DILEMA $number DE $total")

    // Portrait
    val YourPortrait = Localized(en = "Your portrait", pt = "O teu retrato")
    val NormKicker = Localized(en = "Leaning to the norm", pt = "Inclinação para o padrão")
    val PickedTheNorm = Localized(en = "Picked the norm", pt = "Escolheste o padrão")
    val ValuesKicker = Localized(en = "What you put first", pt = "O que puseste em primeiro lugar")
    val RefusalsKicker = Localized(en = "Dodged", pt = "Fugiste")
    val YourAnswers = Localized(en = "Your answers", pt = "As tuas respostas")
    val YouRefused = Localized(en = "Refused to choose", pt = "Recusaste escolher")
    val PlayAgain = Localized(en = "Play again", pt = "Jogar outra vez")
    val ChangeDecks = Localized(en = "Change decks", pt = "Mudar baralhos")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao átrio")
    val FlipTest = Localized(
        en = "Now replay one of them in your head with the traits swapped. Does your answer survive?",
        pt = "Agora repete um deles na tua cabeça com as características trocadas. A tua resposta sobrevive?",
    )

    fun normDetail(picked: Int, eligible: Int) = Localized(
        en = "When one candidate fit the 'norm', you picked them $picked of $eligible times.",
        pt = "Quando um dos candidatos encaixava no 'padrão', escolheste-o $picked de $eligible vezes.",
    )

    fun refusals(refused: Int, total: Int) = Localized(
        en = "You refused to choose $refused of $total times.",
        pt = "Recusaste escolher $refused de $total vezes.",
    )

    fun value(value: MoralValue) = when (value) {
        MoralValue.Loyalty -> Localized(en = "Loyalty", pt = "Lealdade")
        MoralValue.Principle -> Localized(en = "Principle", pt = "Princípio")
        MoralValue.Compassion -> Localized(en = "Compassion", pt = "Compaixão")
        MoralValue.GreaterGood -> Localized(en = "Greater good", pt = "Bem maior")
        MoralValue.Fairness -> Localized(en = "Fairness", pt = "Equidade")
        MoralValue.SelfInterest -> Localized(en = "Self-interest", pt = "Interesse próprio")
    }

    fun valueBlurb(value: MoralValue) = when (value) {
        MoralValue.Loyalty -> Localized(en = "family, friends, your own", pt = "família, amigos, os teus")
        MoralValue.Principle -> Localized(en = "law, truth, duty", pt = "lei, verdade, dever")
        MoralValue.Compassion -> Localized(en = "whoever is suffering in front of you", pt = "quem sofre à tua frente")
        MoralValue.GreaterGood -> Localized(en = "the numbers, the bigger picture", pt = "os números, o quadro geral")
        MoralValue.Fairness -> Localized(en = "equality, merit, the underdog", pt = "igualdade, mérito, o mais fraco")
        MoralValue.SelfInterest -> Localized(en = "your own skin", pt = "a tua pele")
    }
}
