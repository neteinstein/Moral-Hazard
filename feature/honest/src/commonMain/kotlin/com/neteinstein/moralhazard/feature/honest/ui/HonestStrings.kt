package com.neteinstein.moralhazard.feature.honest.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.honest.domain.model.Reaction
import com.neteinstein.moralhazard.feature.honest.domain.model.RoundLength

/** Every UI string of "Are you really honest?", in every language. */
object HonestStrings {
    val Title = Localized(en = "Are you really honest?", pt = "És mesmo honesto?")
    val SetupHeadline = Localized(en = "Confess. The room decides if it counts.", pt = "Confessa. A sala decide se conta.")
    val SetupIntro = Localized(
        en = "Read the card, confess out loud, then hand the phone to the room. They stamp it Believed or Doubted. You can plead the fifth, but everyone will remember which card it was.",
        pt = "Lê a carta, confessa em voz alta e passa o telemóvel à sala. Eles carimbam Acreditamos ou Duvidamos. Podes recorrer ao silêncio, mas toda a gente vai lembrar-se de qual era a carta.",
    )
    val LengthLabel = Localized(en = "Round length", pt = "Duração da ronda")
    val Start = Localized(en = "Start confessing", pt = "Começar a confessar")
    val Disclaimer = Localized(
        en = "These confessions go to uncomfortable places: disability, race, religion, sexuality, politics. What's said in the room stays in the room. Ideally.",
        pt = "Estas confissões vão a sítios desconfortáveis: deficiência, raça, religião, sexualidade, política. O que se diz na sala fica na sala. Idealmente.",
    )
    val Progress = Localized(en = "Confessions", pt = "Confissões")
    val ConfessHint = Localized(en = "Confess out loud. Then let the room judge.", pt = "Confessa em voz alta. Depois deixa a sala julgar.")
    val Believed = Localized(en = "We believe it", pt = "Acreditamos")
    val Doubted = Localized(en = "Not buying it", pt = "Não convence")
    val PleadTheFifth = Localized(en = "Plead the fifth", pt = "Recorrer ao silêncio")
    val NextCard = Localized(en = "Next confession", pt = "Próxima confissão")
    val SeeVerdict = Localized(en = "See the verdict", pt = "Ver o veredicto")
    val VerdictKicker = Localized(en = "The verdict", pt = "O veredicto")
    val PlayAgain = Localized(en = "Confess again", pt = "Confessar outra vez")
    val ChangeLength = Localized(en = "Change round length", pt = "Mudar a duração")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao lobby")
    val Credibility = Localized(en = "Credibility", pt = "Credibilidade")

    fun stamp(reaction: Reaction) = when (reaction) {
        Reaction.Believed -> Localized(en = "BELIEVED", pt = "ACREDITADO")
        Reaction.Doubted -> Localized(en = "DOUBTED", pt = "DUVIDOSO")
        Reaction.Passed -> Localized(en = "NO COMMENT", pt = "SEM COMENTÁRIOS")
    }

    fun cardOf(n: Int, total: Int) = Localized(en = "Confession $n of $total", pt = "Confissão $n de $total")

    fun cardCount(count: Int) = Localized(en = "$count cards", pt = "$count cartas")

    fun tally(believed: Int, doubted: Int, passed: Int) = Localized(
        en = "Believed $believed, doubted $doubted, no comment $passed.",
        pt = "Acreditados $believed, duvidosos $doubted, sem comentários $passed.",
    )

    fun roundLength(length: RoundLength) = when (val size = length.size) {
        null -> Localized(en = "The whole pack", pt = "O baralho todo")
        else -> Localized("$size")
    }
}
