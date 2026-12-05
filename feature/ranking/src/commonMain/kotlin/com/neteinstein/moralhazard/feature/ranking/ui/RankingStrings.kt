package com.neteinstein.moralhazard.feature.ranking.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.ranking.domain.model.RoundLength

/** Every UI string of "Rank them!", in every language. */
object RankingStrings {
    val Title = Localized(en = "Rank them!", pt = "Ordena-os!")
    val SetupHeadline = Localized(en = "Everything is bad. Put it in order.", pt = "Está tudo mal. Põe por ordem.")
    val SetupIntro = Localized(
        en = "Each card deals six things you'd rather not compare. Drag them into your order (or use the arrows), lock it in, then defend it.",
        pt = "Cada carta dá-te seis coisas que preferias não comparar. Arrasta-as para a tua ordem (ou usa as setas), confirma e depois defende-a.",
    )
    val LengthLabel = Localized(en = "Round length", pt = "Duração da ronda")
    val Start = Localized(en = "Deal the cards", pt = "Dar as cartas")
    val Disclaimer = Localized(
        en = "These lists rank disability, race, religion, sex and politics against each other. There's no right order, only yours.",
        pt = "Estas listas comparam deficiência, raça, religião, sexo e política entre si. Não há ordem certa, só a tua.",
    )
    val Progress = Localized(en = "Cards", pt = "Cartas")
    val DragHint = Localized(en = "Drag the handle, or hold a row and drag it.", pt = "Arrasta pela pega, ou mantém uma linha premida e arrasta.")
    val LockIn = Localized(en = "Lock it in", pt = "Confirmar")
    val Justify = Localized(en = "Now justify it", pt = "Agora justifica")
    val NextCard = Localized(en = "Next card", pt = "Próxima carta")
    val SeeVerdict = Localized(en = "See the verdict", pt = "Ver o veredicto")
    val VerdictKicker = Localized(en = "The verdict", pt = "O veredicto")
    val YourRankings = Localized(en = "Your rankings", pt = "As tuas listas")
    val PlayAgain = Localized(en = "Deal again", pt = "Dar outra vez")
    val ChangeLength = Localized(en = "Change round length", pt = "Mudar a duração")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao lobby")
    val MoveUp = Localized(en = "Move up", pt = "Subir")
    val MoveDown = Localized(en = "Move down", pt = "Descer")

    fun cardOf(n: Int, total: Int) = Localized(en = "Card $n of $total", pt = "Carta $n de $total")

    fun cardCount(count: Int) = Localized(en = "$count cards", pt = "$count cartas")

    fun firstPlace(item: Localized) = Localized(en = "First: ${item.en}", pt = "Primeiro: ${item.pt}")

    fun lastPlace(item: Localized) = Localized(en = "Last: ${item.en}", pt = "Último: ${item.pt}")

    fun rearranged(percent: Int) = Localized(
        en = "You changed $percent% of the places you were dealt.",
        pt = "Mudaste $percent% dos lugares que te foram dados.",
    )

    fun roundLength(length: RoundLength) = when (val size = length.size) {
        null -> Localized(en = "All of them", pt = "Todas")
        else -> Localized("$size")
    }
}
