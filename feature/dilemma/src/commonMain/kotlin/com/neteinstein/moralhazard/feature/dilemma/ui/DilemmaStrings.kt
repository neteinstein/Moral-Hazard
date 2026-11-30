package com.neteinstein.moralhazard.feature.dilemma.ui

import com.neteinstein.moralhazard.core.i18n.Localized

/** Every user-facing string in The Lesser Evil that isn't dilemma content. */
object DilemmaStrings {
    val Title = Localized(en = "The Lesser Evil", pt = "O Mal Menor")
    val Corruption = Localized(en = "Corruption", pt = "Corrupção")
    val YourVerdict = Localized(en = "Your verdict", pt = "O teu veredicto")
    val SinAgain = Localized(en = "Sin again", pt = "Pecar outra vez")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao átrio")
    val FaceJudgement = Localized(en = "Face judgement", pt = "Enfrentar o julgamento")
    val NextDilemma = Localized(en = "Next dilemma", pt = "Próximo dilema")

    fun dilemmaOf(number: Int, total: Int) = Localized(en = "DILEMMA $number OF $total", pt = "DILEMA $number DE $total")

    fun agreed(percent: Int) = Localized(
        en = "$percent% of the damned agreed with you.",
        pt = "$percent% dos condenados concordaram contigo.",
    )
}
