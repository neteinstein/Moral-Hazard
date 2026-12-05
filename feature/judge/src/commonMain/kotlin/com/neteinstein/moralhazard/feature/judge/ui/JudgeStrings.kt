package com.neteinstein.moralhazard.feature.judge.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.judge.domain.model.RoundLength

/** Every UI string of "You're the judge and jury!", in every language. */
object JudgeStrings {
    val Title = Localized(en = "You're the judge and jury!", pt = "És juiz e júri!")
    val SetupHeadline = Localized(en = "All rise. You're in charge now.", pt = "Todos de pé. Agora mandas tu.")
    val SetupIntro = Localized(
        en = "Each case ends with two rulings. Neither is the good one. Slam a button, hear the gavel, live with it. Recusing yourself is allowed. It's also on the record.",
        pt = "Cada caso acaba em duas decisões. Nenhuma é a boa. Carrega num botão, ouve o martelo, vive com isso. Podes pedir escusa. Também fica registado.",
    )
    val LengthLabel = Localized(en = "Docket size", pt = "Tamanho da agenda")
    val Start = Localized(en = "Open the court", pt = "Abrir a sessão")
    val Disclaimer = Localized(
        en = "These cases go where the law fears to tread: disability, race, religion, sexuality, life and death. There's no right ruling, only yours.",
        pt = "Estes casos vão onde a lei tem medo de ir: deficiência, raça, religião, sexualidade, vida e morte. Não há decisão certa, só a tua.",
    )
    val Progress = Localized(en = "Docket", pt = "Agenda")
    val Recuse = Localized(en = "Recuse myself", pt = "Peço escusa")
    val SoRuled = Localized(en = "SO RULED", pt = "DECRETADO")
    val Recused = Localized(en = "RECUSED", pt = "ESCUSA")
    val RecusedAftermath = Localized(
        en = "The judge has left the room. The case remains. It always does.",
        pt = "O juiz saiu da sala. O caso fica. Fica sempre.",
    )
    val NextCase = Localized(en = "Next case", pt = "Próximo caso")
    val SeeVerdict = Localized(en = "Adjourn", pt = "Encerrar a sessão")
    val VerdictKicker = Localized(en = "Your judicial record", pt = "O teu registo judicial")
    val YourRulings = Localized(en = "Your rulings", pt = "As tuas decisões")
    val PlayAgain = Localized(en = "New docket", pt = "Nova agenda")
    val ChangeLength = Localized(en = "Change docket size", pt = "Mudar o tamanho da agenda")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao lobby")

    fun caseOf(n: Int, total: Int) = Localized(en = "Case $n of $total", pt = "Caso $n de $total")

    fun caseCount(count: Int) = Localized(en = "$count cases", pt = "$count casos")

    fun tally(ruled: Int, recused: Int) = Localized(en = "Ruled $ruled, recused $recused.", pt = "Decidiste $ruled, pediste escusa em $recused.")

    fun roundLength(length: RoundLength) = when (val size = length.size) {
        null -> Localized(en = "The whole docket", pt = "A agenda toda")
        else -> Localized("$size")
    }
}
