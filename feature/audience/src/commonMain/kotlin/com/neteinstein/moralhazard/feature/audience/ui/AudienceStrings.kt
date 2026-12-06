package com.neteinstein.moralhazard.feature.audience.ui

import com.neteinstein.moralhazard.core.i18n.Localized

/** Every UI string of the audience question and checklist, in every language. Original writing. */
object AudienceStrings {
    val Kicker = Localized(en = "Before you play", pt = "Antes de jogar")
    val Title = Localized(en = "Who's in the room?", pt = "Quem está na sala?")
    val Body = Localized(
        en = "Plenty of cards are about specific groups of people: disability, weight, ethnicity, religion, sexuality and more. If someone at the table might not be laughing, you can leave those cards out for this session.",
        pt = "Muitas cartas são sobre grupos específicos de pessoas: deficiência, peso, etnia, religião, sexualidade e mais. Se alguém à mesa não se for rir, podes deixar essas cartas de fora nesta sessão.",
    )
    val Question = Localized(en = "Do you want to filter according to your audience?", pt = "Queres filtrar de acordo com o teu público?")
    val Yes = Localized(en = "Yes, let me choose", pt = "Sim, deixa-me escolher")
    val No = Localized(en = "No, show everything", pt = "Não, mostra tudo")

    val PickKicker = Localized(en = "Your audience", pt = "O teu público")
    val PickTitle = Localized(en = "Hide every card about…", pt = "Esconder todas as cartas sobre…")
    val PickBody = Localized(
        en = "Tick the groups to leave out. Their cards stay out of every game until you close the app, and you can change this in Settings.",
        pt = "Marca os grupos a deixar de fora. As cartas deles ficam fora de todos os jogos até fechares a app, e podes mudar isto nas Definições.",
    )
    val EditBody = Localized(
        en = "Tick the groups to leave out. Their cards stay out of every game until you close the app.",
        pt = "Marca os grupos a deixar de fora. As cartas deles ficam fora de todos os jogos até fechares a app.",
    )
    val EditTitle = Localized(en = "Audience", pt = "Público")
    val ClearAll = Localized(en = "Untick everything", pt = "Desmarcar tudo")
    val Back = Localized(en = "Back to the question", pt = "Voltar à pergunta")

    /** The button that closes the checklist, with how many groups it hides. */
    fun confirm(count: Int, editing: Boolean): Localized = when {
        count == 0 && editing -> Localized(en = "Show everything", pt = "Mostrar tudo")
        count == 0 -> Localized(en = "Continue with everything", pt = "Continuar com tudo")
        editing -> Localized(en = "Hide ${groups(count).en}", pt = "Esconder ${groups(count).pt}")
        else -> Localized(en = "Hide ${groups(count).en} and play", pt = "Esconder ${groups(count).pt} e jogar")
    }

    /** "1 group", "3 groups". */
    fun groups(count: Int): Localized = if (count == 1) {
        Localized(en = "1 group", pt = "1 grupo")
    } else {
        Localized(en = "$count groups", pt = "$count grupos")
    }
}
