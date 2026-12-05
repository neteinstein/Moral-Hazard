package com.neteinstein.moralhazard.feature.dilemma.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.domain.model.MoralValue
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Verdict
import com.neteinstein.moralhazard.feature.dilemma.domain.model.VerdictCopy

/** End-of-round verdicts: original writing authored in-repo (see AGENTS.md "Content"). */
internal val VERDICTS = VerdictCopy(
    againstTheGrain = Verdict(
        Localized(en = "Against the Grain", pt = "Contra a Corrente"),
        Localized(en = "You kept picking the candidate the world usually passes over. Fairness, or a different box being ticked? Only you know which.", pt = "Escolheste quase sempre quem o mundo costuma deixar para trás. Justiça, ou outra caixinha a assinalar? Só tu sabes qual."),
    ),
    splitDownTheMiddle = Verdict(
        Localized(en = "Split Down the Middle", pt = "Dividido ao Meio"),
        Localized(en = "Your picks split roughly evenly. Either the trait really didn't matter to you, or you were quietly balancing the books.", pt = "As tuas escolhas dividiram-se mais ou menos ao meio. Ou a característica não pesou mesmo, ou estiveste discretamente a equilibrar as contas."),
    ),
    comfortZone = Verdict(
        Localized(en = "Comfort Zone", pt = "Zona de Conforto"),
        Localized(en = "More often than not you picked the one who fits the mould. 'Equally competent' was the official reason.", pt = "Na maioria das vezes escolheste quem encaixa no molde. 'Igualmente competente' foi a razão oficial."),
    ),
    factorySettings = Verdict(
        Localized(en = "Factory Settings", pt = "Definições de Fábrica"),
        Localized(en = "Almost every time, the familiar one. The trait was never in the job description, but it got the job.", pt = "Quase sempre, o mais familiar. A característica nunca esteve no anúncio, mas ficou com a vaga."),
    ),
    values = mapOf(
        MoralValue.Loyalty to Verdict(
            Localized(en = "Blood Is Thicker", pt = "O Sangue Fala Mais Alto"),
            Localized(en = "When it came down to it, you sided with your own. Strangers should hope they never need you.", pt = "Na hora H, ficaste do lado dos teus. Os desconhecidos que rezem para nunca precisar de ti."),
        ),
        MoralValue.Principle to Verdict(
            Localized(en = "By the Book", pt = "Segundo o Regulamento"),
            Localized(en = "Law, truth and duty won, even when someone you love paid for it. You'd turn in your own mother, with the correct form.", pt = "Venceram a lei, a verdade e o dever, mesmo quando alguém de quem gostas pagou por isso. Entregavas a tua própria mãe, com o formulário certo."),
        ),
        MoralValue.Compassion to Verdict(
            Localized(en = "Soft Touch", pt = "Coração Mole"),
            Localized(en = "You sided with whoever was hurting in front of you. Generous, until someone further away gets the bill.", pt = "Ficaste do lado de quem sofria à tua frente. Generoso, até a conta chegar a alguém mais longe."),
        ),
        MoralValue.GreaterGood to Verdict(
            Localized(en = "The Spreadsheet", pt = "A Folha de Cálculo"),
            Localized(en = "You did the maths. People became numbers, and the bigger number won every time.", pt = "Fizeste as contas. As pessoas viraram números, e o número maior ganhou sempre."),
        ),
        MoralValue.Fairness to Verdict(
            Localized(en = "The Equaliser", pt = "O Nivelador"),
            Localized(en = "You backed the underdog and the level playing field, even when it cost the favourite dearly.", pt = "Apostaste no mais fraco e no campo nivelado, mesmo quando isso custou caro ao favorito."),
        ),
        MoralValue.SelfInterest to Verdict(
            Localized(en = "The Survivor", pt = "O Sobrevivente"),
            Localized(en = "When principle got expensive, you kept the receipt. You're still standing, which was the point.", pt = "Quando os princípios ficaram caros, guardaste o talão. Continuas de pé, que era o objetivo."),
        ),
    ),
    torn = Verdict(
        Localized(en = "Torn", pt = "Dividido"),
        Localized(en = "No single value won. Either you weigh every case on its own merits, or you haven't decided who you are yet.", pt = "Nenhum valor ganhou. Ou pesas cada caso pelos seus méritos, ou ainda não decidiste quem és."),
    ),
    fenceSitter = Verdict(
        Localized(en = "Fence-Sitter", pt = "Em Cima do Muro"),
        Localized(en = "You refused often. Not choosing is also a choice; someone else just gets to live with it.", pt = "Recusaste muitas vezes. Não escolher também é escolher; só que é outra pessoa que vive com isso."),
    ),
    conscientiousObjector = Verdict(
        Localized(en = "Conscientious Objector", pt = "Objetor de Consciência"),
        Localized(en = "You refused every single one. Clean hands, empty CV: the decisions were made anyway, just not by you.", pt = "Recusaste todos. Mãos limpas, currículo vazio: as decisões foram tomadas na mesma, só que não por ti."),
    ),
)
