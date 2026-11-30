package com.neteinstein.moralhazard.feature.devilsdeal.ui

import com.neteinstein.moralhazard.core.i18n.Localized

/** Every user-facing string in Deal With the Devil that isn't contract content. */
object DevilsDealStrings {
    val Title = Localized(en = "Deal With the Devil", pt = "Pacto com o Diabo")
    val NewBest = Localized(en = "New personal best", pt = "Novo recorde pessoal")
    val AccountSettled = Localized(en = "Account settled", pt = "Conta saldada")
    val SoulForeclosed = Localized(en = "Soul foreclosed", pt = "Alma penhorada")
    val HaggleAgain = Localized(en = "Haggle again", pt = "Regatear outra vez")
    val BackToLobby = Localized(en = "Back to the lobby", pt = "Voltar ao átrio")
    val SoulRemaining = Localized(en = "Soul remaining", pt = "Alma restante")
    val Refuse = Localized(en = "Refuse", pt = "Recusar")
    val SignInBlood = Localized(en = "Sign in blood", pt = "Assinar com sangue")
    val MeetLandlord = Localized(en = "Meet your new landlord", pt = "Conhecer o teu novo senhorio")
    val SettleAccount = Localized(en = "Settle the account", pt = "Saldar a conta")
    val NextOffer = Localized(en = "Next offer", pt = "Próxima oferta")
    val Signed = Localized(en = "Signed. Pleasure doing business.", pt = "Assinado. Foi um prazer fazer negócio.")
    val Refused = Localized(en = "Refused. The devil makes a note.", pt = "Recusado. O diabo toma nota.")
    val Price = Localized(en = "Price", pt = "Preço")
    val Pays = Localized(en = "Pays", pt = "Paga")
    val FinePrint = Localized(en = "FINE PRINT", pt = "LETRAS PEQUENAS")
    val FinePrintHidden = Localized(en = "Fine print hidden until you decide", pt = "Letras pequenas escondidas até decidires")

    fun points(score: Int) = Localized(en = "$score points", pt = "$score pontos")

    fun perksHoarded(perks: Int) = Localized(en = "Perks hoarded: $perks", pt = "Regalias acumuladas: $perks")

    fun best(score: Int) = Localized(en = "Best: $score", pt = "Recorde: $score")

    fun contractOf(number: Int, total: Int) = Localized(en = "CONTRACT $number OF $total", pt = "CONTRATO $number DE $total")

    fun soulCost(percent: Int) = Localized(en = "$percent% of soul", pt = "$percent% da alma")

    fun perks(reward: Int) = Localized(en = "$reward perks", pt = "$reward regalias")

    fun damnedBody(signed: Int) = Localized(
        en = "You signed $signed contracts and ran out of soul. The house keeps everything. It always does.",
        pt = "Assinaste $signed contratos e ficaste sem alma. A casa fica com tudo. Fica sempre.",
    )

    val RefusedAllBody = Localized(
        en = "You refused every offer. Your soul is pristine and your life is unchanged. The devil calls you 'a tough room'.",
        pt = "Recusaste todas as ofertas. A tua alma está imaculada e a tua vida igual. O diabo diz que és 'um público difícil'.",
    )

    fun scoreBody(perks: Int, soul: Int, best: Int) = Localized(
        en = "$perks perks plus $soul% soul retained. Best so far: $best.",
        pt = "$perks regalias mais $soul% de alma guardada. Recorde até agora: $best.",
    )
}
