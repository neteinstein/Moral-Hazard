package com.neteinstein.moralhazard.feature.epitaph.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.epitaph.domain.model.EpitaphFragments
import com.neteinstein.moralhazard.feature.epitaph.domain.repository.EpitaphRepository

/** Original copy, authored in-repo (see AGENTS.md "Content"). */
class InMemoryEpitaphRepository : EpitaphRepository {
    override fun fragments(): EpitaphFragments = FRAGMENTS

    private companion object {
        val FRAGMENTS = EpitaphFragments(
            openers = listOf(
                Localized(en = "Here lies {name}", pt = "Aqui jaz {name}"),
                Localized(en = "In loving memory of {name}", pt = "Em memória de {name}"),
                Localized(en = "Beneath this stone: {name}", pt = "Debaixo desta pedra: {name}"),
                Localized(en = "{name} rests here", pt = "{name} descansa aqui"),
                Localized(en = "Reserved for {name}", pt = "Reservado para {name}"),
            ),
            bodies = listOf(
                Localized(en = "Read the terms and conditions in full. Died of boredom on page 41.", pt = "Leu os termos e condições até ao fim. Morreu de tédio na página 41."),
                Localized(en = "Said 'hold my drink' with total confidence.", pt = "Disse 'segura-me aqui na bebida' com toda a confiança."),
                Localized(en = "Lost a fight with a vending machine. Still owed 50 cents.", pt = "Perdeu uma luta com uma máquina de venda automática. Ainda lhe deviam 50 cêntimos."),
                Localized(en = "Replied all, one time too many.", pt = "Respondeu a todos, uma vez a mais."),
                Localized(en = "Taken too soon by the second-cheapest sushi.", pt = "O segundo sushi mais barato levou-nos esta pessoa cedo demais."),
                Localized(en = "Whose last words were 'I saw this done on YouTube.'", pt = "Cujas últimas palavras foram 'vi fazer isto no YouTube.'"),
                Localized(en = "Tried to pet the 'friendly' goose.", pt = "Tentou fazer festas ao ganso 'simpático'."),
                Localized(en = "Asked the bear for a selfie. The bear said no.", pt = "Pediu uma selfie ao urso. O urso disse que não."),
                Localized(en = "Finally found inner peace. Also the bottom of the lake.", pt = "Finalmente encontrou a paz interior. E o fundo do lago."),
                Localized(en = "Microwaved fish in the office. The office remembered.", pt = "Aqueceu peixe no micro-ondas do escritório. O escritório não esqueceu."),
                Localized(en = "Checked if the stove was hot. Thoroughly.", pt = "Verificou se o fogão estava quente. Com afinco."),
                Localized(en = "Believed the lifeguard would come back from lunch.", pt = "Acreditou que o nadador-salvador voltava do almoço."),
            ),
            dates = listOf(
                Localized(en = "Born: yes. Died: also yes.", pt = "Nasceu: sim. Morreu: também sim."),
                Localized(en = "Too soon - not soon enough", pt = "Cedo demais - tarde demais"),
                Localized(en = "Earlier than planned - right on schedule", pt = "Antes do previsto - mesmo a horas"),
                Localized(en = "Some Tuesday - another Tuesday", pt = "Uma terça qualquer - outra terça"),
                Localized(en = "Limited edition - now discontinued", pt = "Edição limitada - entretanto descontinuada"),
            ),
            closers = listOf(
                Localized(en = "Gone, but not forgiven.", pt = "Partiu, mas não foi perdoado."),
                Localized(en = "Finally on time for something.", pt = "Finalmente a horas para alguma coisa."),
                Localized(en = "Please stop calling.", pt = "Por favor, parem de ligar."),
                Localized(en = "Do not disturb. Seriously.", pt = "Não incomodar. A sério."),
                Localized(en = "Back in five minutes (est. eternity).", pt = "Volto já (est. eternidade)."),
                Localized(en = "At least the houseplants are thriving.", pt = "Ao menos as plantas estão viçosas."),
                Localized(en = "Visiting hours: never.", pt = "Horário de visitas: nunca."),
                Localized(en = "No refunds.", pt = "Não há reembolsos."),
            ),
        )
    }
}
