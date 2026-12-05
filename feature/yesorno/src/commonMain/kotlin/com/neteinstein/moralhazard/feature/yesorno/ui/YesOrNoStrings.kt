package com.neteinstein.moralhazard.feature.yesorno.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.yesorno.domain.model.RoundLength

/** Every UI string of "Yes or No? Why?", in every language. */
object YesOrNoStrings {
    val Title = Localized(en = "Yes or No? Why?", pt = "Sim ou Não? Porquê?")
    val SetupHeadline = Localized(en = "Answer. Then justify yourself.", pt = "Responde. Depois justifica-te.")
    val SetupIntro = Localized(
        en = "Read each card out loud, give your answer, then explain why to whoever is in the room. Passing is allowed. It is also noted.",
        pt = "Lê cada carta em voz alta, dá a tua resposta e depois explica porquê a quem estiver na sala. Podes passar. Também fica registado.",
    )
    val LengthLabel = Localized(en = "Round length", pt = "Duração da ronda")
    val Start = Localized(en = "Deal the cards", pt = "Dar as cartas")
    val Disclaimer = Localized(
        en = "These questions are deliberately incorrect: disability, race, religion, sexuality, politics. Play with people who know you, and who will still know you afterwards.",
        pt = "Estas perguntas são incorretas de propósito: deficiência, raça, religião, sexualidade, política. Joga com quem te conhece, e que vai continuar a conhecer-te depois.",
    )
    val Progress = Localized(en = "Cards", pt = "Cartas")
    val AnsweredOutLoud = Localized(en = "I answered out loud", pt = "Respondi em voz alta")
    val OpenHint = Localized(en = "No buttons for this one. Answer out loud.", pt = "Esta não tem botões. Responde em voz alta.")
    val Pass = Localized(en = "Pass", pt = "Passo")
    val Why = Localized(en = "Why?", pt = "Porquê?")
    val YouPassed = Localized(en = "You passed", pt = "Passaste")
    val PassReflection = Localized(
        en = "Fine. Now explain why this is the one you couldn't answer.",
        pt = "Está bem. Agora explica porque é que foi esta que não conseguiste responder.",
    )
    val NextCard = Localized(en = "Next card", pt = "Próxima carta")
    val SeeVerdict = Localized(en = "See the verdict", pt = "Ver o veredicto")
    val VerdictKicker = Localized(en = "The verdict", pt = "O veredicto")
    val PlayAgain = Localized(en = "Deal again", pt = "Dar outra vez")
    val ChangeLength = Localized(en = "Change round length", pt = "Mudar a duração")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao lobby")

    fun cardOf(n: Int, total: Int) = Localized(en = "Card $n of $total", pt = "Carta $n de $total")

    fun cardCount(count: Int) = Localized(en = "$count cards", pt = "$count cartas")

    fun tally(answered: Int, passed: Int) = Localized(
        en = "Answered $answered, passed $passed.",
        pt = "Respondeste a $answered, passaste $passed.",
    )

    fun yesTally(yes: Int, of: Int) = Localized(
        en = "You said 'Yes' to $yes of the $of yes-or-no cards you answered.",
        pt = "Disseste 'Sim' a $yes das $of cartas de sim ou não a que respondeste.",
    )

    fun roundLength(length: RoundLength) = when (val size = length.size) {
        null -> Localized(en = "The whole pack", pt = "O baralho todo")
        else -> Localized("$size")
    }
}
