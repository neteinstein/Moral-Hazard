package com.neteinstein.moralhazard.feature.dilemma.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Dilemma
import com.neteinstein.moralhazard.feature.dilemma.domain.model.DilemmaOption
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository

/** Original copy, authored in-repo (see AGENTS.md "Content"). All scenarios are fiction. */
class InMemoryDilemmaRepository : DilemmaRepository {
    override fun dilemmas(): List<Dilemma> = DILEMMAS

    private companion object {
        val DILEMMAS = listOf(
            Dilemma(
                id = "trolley-landlord",
                prompt = Localized(
                    en = "A runaway trolley is heading for five people. Pull the lever and it hits one person instead: your landlord.",
                    pt = "Um elétrico desgovernado vai direito a cinco pessoas. Se puxares a alavanca, atinge só uma: o teu senhorio.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Pull the lever. Twice, if possible.", pt = "Puxar a alavanca. Duas vezes, se der."),
                    3,
                    Localized(en = "Rent is now, legally speaking, nobody's problem.", pt = "A renda passou a ser, legalmente, problema de ninguém."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Do nothing. Fate can handle the paperwork.", pt = "Não fazer nada. O destino trata da papelada."),
                    1,
                    Localized(en = "Five funerals. You send one card, signed 'everyone'.", pt = "Cinco funerais. Mandas um só postal, assinado 'todos'."),
                ),
                percentChoosingA = 71,
            ),
            Dilemma(
                id = "grandma-centrepiece",
                prompt = Localized(
                    en = "Grandma leaves you her fortune, on one condition: her urn stays on the dinner table. Forever.",
                    pt = "A avó deixa-te a fortuna dela com uma condição: a urna fica na mesa de jantar. Para sempre.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Take the money. She makes a lovely centrepiece.", pt = "Aceitar o dinheiro. Ela fica um lindo centro de mesa."),
                    2,
                    Localized(en = "She finally gets a seat at the table. Pass her the salt.", pt = "Finalmente tem lugar à mesa. Passa-lhe o sal."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Refuse. Some things money can't buy, like her approval.", pt = "Recusar. Há coisas que o dinheiro não compra, como a aprovação dela."),
                    0,
                    Localized(en = "You never had her approval anyway. Now you don't have the money either.", pt = "Nunca tiveste a aprovação dela. Agora também não tens o dinheiro."),
                ),
                percentChoosingA = 64,
            ),
            Dilemma(
                id = "genie-hunger",
                prompt = Localized(
                    en = "A genie offers to end world hunger, but every time anyone eats, you feel full.",
                    pt = "Um génio oferece-se para acabar com a fome no mundo, mas sempre que alguém come, és tu que ficas cheio.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Accept. Lunch was overrated.", pt = "Aceitar. O almoço era sobrevalorizado."),
                    0,
                    Localized(en = "Eight billion meals a day. You haven't been hungry since. Or comfortable.", pt = "Oito mil milhões de refeições por dia. Nunca mais tiveste fome. Nem conforto."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Decline. You have brunch plans.", pt = "Recusar. Tens um brunch marcado."),
                    3,
                    Localized(en = "The eggs Benedict were excellent. History will be less kind.", pt = "Os ovos Benedict estavam ótimos. A História será menos simpática."),
                ),
                percentChoosingA = 38,
            ),
            Dilemma(
                id = "date-or-cause",
                prompt = Localized(
                    en = "You may learn the exact date of your death or the exact cause. Not both.",
                    pt = "Podes saber a data exata da tua morte ou a causa exata. Não as duas.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "The date. You'll book a nice restaurant.", pt = "A data. Reservas um bom restaurante."),
                    0,
                    Localized(en = "Table for one, the night before. The tiramisu is to die for.", pt = "Mesa para um, na véspera. O tiramisu é de morrer."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "The cause. Then avoid it, smugly, forever.", pt = "A causa. E depois evitá-la, todo convencido, para sempre."),
                    1,
                    Localized(en = "It's 'stepping on a rake'. You've already moved to a city with no gardens.", pt = "É 'pisar um ancinho'. Já te mudaste para uma cidade sem jardins."),
                ),
                percentChoosingA = 52,
            ),
            Dilemma(
                id = "coworker-deadline",
                prompt = Localized(
                    en = "Your coworker passed away at their desk. Nobody has noticed in three days. Their project is due Friday.",
                    pt = "O teu colega morreu à secretária. Ninguém reparou em três dias. O projeto dele é para sexta.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Finish the project and quietly take the credit.", pt = "Acabar o projeto e ficar com os louros, discretamente."),
                    3,
                    Localized(en = "Promoted. Your speech thanked 'the team'. The team was one guy, and he's still at his desk.", pt = "Promovido. No discurso agradeceste à 'equipa'. A equipa era um tipo, e ainda está à secretária."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Tell HR. After lunch.", pt = "Avisar os RH. Depois do almoço."),
                    1,
                    Localized(en = "HR asks if this can wait until Monday. It can, apparently.", pt = "Os RH perguntam se pode esperar até segunda. Pelos vistos, pode."),
                ),
                percentChoosingA = 23,
            ),
            Dilemma(
                id = "immortal-funerals",
                prompt = Localized(
                    en = "You can live forever, but you must attend the funeral of everyone you've ever met.",
                    pt = "Podes viver para sempre, mas tens de ir ao funeral de toda a gente que alguma vez conheceste.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Immortality. Buy a black suit in bulk.", pt = "Imortalidade. Compra fatos pretos por atacado."),
                    2,
                    Localized(en = "By year 300 the florist sends you a Christmas card.", pt = "Ao ano 300, a florista manda-te um postal de Natal."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Mortality. Someone else can do the eulogies.", pt = "Mortalidade. Os elogios fúnebres que os faça outro."),
                    0,
                    Localized(en = "Your own eulogy runs twelve minutes. Seven of them are about your parking.", pt = "O teu elogio fúnebre dura doze minutos. Sete são sobre a forma como estacionavas."),
                ),
                percentChoosingA = 41,
            ),
            Dilemma(
                id = "cult-benefits",
                prompt = Localized(
                    en = "A cult offers free healthcare, a pension and a robe. The only catch: occasional chanting.",
                    pt = "Uma seita oferece seguro de saúde, reforma e uma túnica. O único senão: cânticos de vez em quando.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Join. The dental plan is phenomenal.", pt = "Entrar. O plano dentário é fenomenal."),
                    2,
                    Localized(en = "Your teeth have never been better. You can't remember your last name.", pt = "Os teus dentes nunca estiveram melhores. Já não te lembras do teu apelido."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Decline and pay your own deductible like a sucker.", pt = "Recusar e pagar as tuas franquias como um otário."),
                    0,
                    Localized(en = "Free will: intact. Wisdom teeth: also intact, and furious.", pt = "Livre-arbítrio: intacto. Dentes do siso: também intactos, e furiosos."),
                ),
                percentChoosingA = 66,
            ),
            Dilemma(
                id = "wallet-dog",
                prompt = Localized(
                    en = "You find a wallet holding 500 in cash and a photo of the owner's extremely sad dog.",
                    pt = "Encontras uma carteira com 500 em dinheiro e uma foto do cão extremamente triste do dono.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Return it. That dog has suffered enough.", pt = "Devolver. Aquele cão já sofreu que chegue."),
                    0,
                    Localized(en = "The owner cries. The dog does not. The dog has seen things.", pt = "O dono chora. O cão não. O cão já viu coisas."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Keep the cash. Mail the dog a postcard.", pt = "Ficar com o dinheiro. Mandar um postal ao cão."),
                    3,
                    Localized(en = "'Wish you were here.' The dog was not.", pt = "'Gostava que estivesses aqui.' O cão não estava."),
                ),
                percentChoosingA = 81,
            ),
            Dilemma(
                id = "will-mime",
                prompt = Localized(
                    en = "Your will can be read aloud by a lawyer, or performed live by a mime.",
                    pt = "O teu testamento pode ser lido em voz alta por um advogado, ou interpretado ao vivo por um mimo.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "The lawyer. Dignity matters.", pt = "O advogado. A dignidade importa."),
                    0,
                    Localized(en = "Your family inherits everything, plus a 400-an-hour invoice.", pt = "A família herda tudo, mais uma fatura de 400 à hora."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "The mime. Let them fight over invisible boxes.", pt = "O mimo. Que lutem por caixas invisíveis."),
                    1,
                    Localized(en = "Your cousin is still trapped in the invisible box. It's been a year.", pt = "O teu primo continua preso na caixa invisível. Já lá vai um ano."),
                ),
                percentChoosingA = 34,
            ),
            Dilemma(
                id = "afterlife-office",
                prompt = Localized(
                    en = "The afterlife is real, and it's an open-plan office. Pick your desk for eternity.",
                    pt = "O além existe, e é um open-space. Escolhe a tua secretária para a eternidade.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "By the window. Eternity needs a view.", pt = "À janela. A eternidade precisa de vista."),
                    1,
                    Localized(en = "The view is of another open-plan office. Someone waves. Forever.", pt = "A vista dá para outro open-space. Alguém acena. Para sempre."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "By the exit. Just in case.", pt = "Ao pé da saída. Pelo sim, pelo não."),
                    2,
                    Localized(en = "The exit sign has been flickering for nine thousand years. Facilities is 'on it'.", pt = "A placa da saída pisca há nove mil anos. A manutenção 'está a tratar'."),
                ),
                percentChoosingA = 57,
            ),
            Dilemma(
                id = "billionaire-rocket",
                prompt = Localized(
                    en = "A billionaire offers you ten million to ride their rocket. It was built by the lowest bidder.",
                    pt = "Um bilionário oferece-te dez milhões para ires no foguetão dele. Foi feito por quem fez o orçamento mais barato.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Go. Money is money, even in orbit.", pt = "Ir. Dinheiro é dinheiro, mesmo em órbita."),
                    2,
                    Localized(en = "You are now, technically, the richest satellite.", pt = "És agora, tecnicamente, o satélite mais rico."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Stay and watch the launch. Bring popcorn.", pt = "Ficar a ver o lançamento. Com pipocas."),
                    1,
                    Localized(en = "Best fireworks you've ever seen. You feel a bit bad. A bit.", pt = "O melhor fogo de artifício que já viste. Sentes-te um bocadinho mal. Um bocadinho."),
                ),
                percentChoosingA = 29,
            ),
            Dilemma(
                id = "phone-or-plant",
                prompt = Localized(
                    en = "Your flat is on fire. You can save your phone or your six-year-old houseplant.",
                    pt = "A tua casa está a arder. Podes salvar o telemóvel ou a planta que tens há seis anos.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "The phone. All the photos of the plant are on it.", pt = "O telemóvel. As fotos todas da planta estão lá."),
                    2,
                    Localized(en = "You post a tasteful memorial. It gets 14 likes. The plant would've wanted 15.", pt = "Publicas uma homenagem de bom gosto. Tem 14 gostos. A planta queria 15."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "The plant. It finally knows you care.", pt = "A planta. Finalmente sabe que gostas dela."),
                    0,
                    Localized(en = "It drops a leaf in gratitude. Or smoke inhalation. Hard to say.", pt = "Deixa cair uma folha de gratidão. Ou de fumo inalado. É difícil dizer."),
                ),
                percentChoosingA = 58,
            ),
            Dilemma(
                id = "gym-membership",
                prompt = Localized(
                    en = "Your doctor gives you six months to live. Your gym membership has seven left.",
                    pt = "O médico dá-te seis meses de vida. A inscrição no ginásio ainda tem sete.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Cancel it. Finally, a valid excuse.", pt = "Cancelar. Finalmente, uma desculpa válida."),
                    1,
                    Localized(en = "The gym charges a cancellation fee. Death, it turns out, is not a waiver.", pt = "O ginásio cobra taxa de cancelamento. A morte, afinal, não é isenção."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Go every day. Die with abs nobody asked for.", pt = "Ir todos os dias. Morrer com abdominais que ninguém pediu."),
                    0,
                    Localized(en = "Open casket. Obviously.", pt = "Caixão aberto. Obviamente."),
                ),
                percentChoosingA = 47,
            ),
            Dilemma(
                id = "reaper-game",
                prompt = Localized(
                    en = "The Grim Reaper challenges you to a game for your life. You get to pick the game.",
                    pt = "A Morte desafia-te para um jogo em que está em causa a tua vida. Tu escolhes o jogo.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Monopoly. He'll want to die by the end.", pt = "Monopólio. No fim, quem quer morrer é ela."),
                    1,
                    Localized(en = "Six hours in, Death mortgages Park Lane and storms off. You live, technically, on a technicality.", pt = "Ao fim de seis horas, a Morte hipoteca o Rossio e sai porta fora. Vives, tecnicamente, por uma tecnicalidade."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Rock-paper-scissors. Best of seven thousand.", pt = "Pedra-papel-tesoura. À melhor de sete mil."),
                    2,
                    Localized(en = "Death always picks scissors. He's not great at metaphors.", pt = "A Morte escolhe sempre tesoura. Não é grande coisa em metáforas."),
                ),
                percentChoosingA = 63,
            ),
            Dilemma(
                id = "ex-lifeguard",
                prompt = Localized(
                    en = "Your ex is drowning. You're the only lifeguard on duty. You are also on your break.",
                    pt = "O teu ex está a afogar-se. És o único nadador-salvador de serviço. E estás na tua pausa.",
                ),
                optionA = DilemmaOption(
                    Localized(en = "Save them, then mention it every day for the rest of their life.", pt = "Salvá-lo, e lembrá-lo disso todos os dias até ao fim da vida dele."),
                    1,
                    Localized(en = "They are alive. They wish, occasionally, that they weren't.", pt = "Está vivo. Às vezes, gostava de não estar."),
                ),
                optionB = DilemmaOption(
                    Localized(en = "Breaks are a legal right. Check the union handbook.", pt = "A pausa é um direito legal. Vê o manual do sindicato."),
                    3,
                    Localized(en = "The union backs you completely. The coroner is less enthusiastic.", pt = "O sindicato apoia-te totalmente. O médico-legista está menos entusiasmado."),
                ),
                percentChoosingA = 62,
            ),
        )
    }
}
