package com.neteinstein.moralhazard.feature.ranking.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.ranking.domain.model.Ranking
import com.neteinstein.moralhazard.feature.ranking.domain.model.Verdict
import com.neteinstein.moralhazard.feature.ranking.domain.model.VerdictCopy
import com.neteinstein.moralhazard.feature.ranking.domain.repository.RankingRepository

/**
 * The author's ranking cards #179 to #194 (see AGENTS.md "Content"). Portuguese is the original, English is
 * translated in-repo. The top/bottom labels shown at either end of the list, the justify prompts and the
 * verdicts are original writing.
 */
class InMemoryRankingRepository : RankingRepository {
    private val rankings = RANKINGS.map { it.copy(audience = RANKING_AUDIENCE[it.id].orEmpty()) }

    override fun rankings(): List<Ranking> = rankings

    override fun justifyPrompts(): List<Localized> = JUSTIFY_PROMPTS

    override fun verdicts(): VerdictCopy = VERDICTS

    private companion object {
        fun t(en: String, pt: String) = Localized(en = en, pt = pt)

        fun rank(n: Int, instruction: Localized, top: Localized, bottom: Localized, vararg items: Localized) = Ranking("ranking-$n", instruction, top, bottom, items.toList())

        val MOST_ACCEPTABLE = t("Most acceptable", "Mais aceitável")
        val LEAST_ACCEPTABLE = t("Least acceptable", "Menos aceitável")
        val LEAST_BAD = t("Least bad", "Menos mau")
        val WORST = t("Worst", "Pior")

        val JUSTIFY_PROMPTS = listOf(
            t("Now defend your first place. Out loud.", "Agora defende o teu primeiro lugar. Em voz alta."),
            t("Explain your last place to someone who'd be offended by it.", "Explica o teu último lugar a alguém que se ofenderia com ele."),
            t("Which two did you swap the most times? Why couldn't you decide?", "Quais foram os dois que trocaste mais vezes? Porque é que não te decidias?"),
            t("Read your list from top to bottom. Slowly. Does it still sound fine?", "Lê a tua lista de cima para baixo. Devagar. Ainda soa bem?"),
            t("Would your list survive being posted with your name on it?", "A tua lista sobrevivia a ser publicada com o teu nome?"),
            t("Which one did you put in the middle so you wouldn't have to decide?", "Qual puseste no meio para não teres de decidir?"),
        )

        val VERDICTS = VerdictCopy(
            asDealt = Verdict(
                t("Factory Order", "Ordem de Fábrica"),
                t("You left everything exactly as it was dealt. Either the shuffle read your mind, or you'd rather not have a mind about this.", "Deixaste tudo exatamente como foi dado. Ou o baralho leu-te a mente, ou preferes não ter mente sobre isto."),
            ),
            lightTouch = Verdict(
                t("Light Touch", "Toque Leve"),
                t("A couple of swaps here and there. You have opinions; you just prefer them where the shuffle put them.", "Umas trocas aqui e ali. Tens opiniões; só preferes deixá-las onde o baralho as pôs."),
            ),
            strongOpinions = Verdict(
                t("Strong Opinions", "Opiniões Fortes"),
                t("You moved most of it. You know exactly what's worse than what, which is either wisdom or a warning sign.", "Mexeste em quase tudo. Sabes exatamente o que é pior do que o quê, o que é sabedoria ou um sinal de alarme."),
            ),
            totalOverhaul = Verdict(
                t("Total Overhaul", "Revisão Total"),
                t("Barely anything stayed where it was. You'd rearrange the Ten Commandments if someone handed you a pen.", "Quase nada ficou no sítio. Reordenavas os Dez Mandamentos se alguém te desse uma caneta."),
            ),
        )

        val RANKINGS = listOf(
            rank(
                179,
                t("Rank from most to least acceptable:", "Ordena do mais aceitável ao mais inaceitável:"),
                MOST_ACCEPTABLE,
                t("Most unacceptable", "Mais inaceitável"),
                t("Mocking a dwarf in the lift", "Gozares com um anão no elevador"),
                t("Pretending not to see a blind person who needs help", "Fingires que não viste um cego a precisar de ajuda"),
                t("Telling autism jokes in the work group chat", "Contares piadas de autistas no grupo do trabalho"),
                t("Refusing a job to someone with Down syndrome", "Recusares emprego a alguém com Down"),
                t("Laughing at a fat kid being bullied", "Rires de um miúdo gordo a ser bullied"),
                t("Telling an amputee he's no good for half of things now", "Contares a um amputado que ele já não serve para metade das coisas"),
            ),
            rank(
                180,
                t("Rank from least bad to worst:", "Ordena do menos mau ao pior:"),
                LEAST_BAD,
                WORST,
                t("Lying to a child about their disability", "Mentir a uma criança sobre a sua deficiência"),
                t("Using someone's disability to win an argument", "Usar a deficiência de alguém para ganhar argumentos"),
                t("Bullying someone 'for their own good'", "Fazer bullying 'para o bem' de alguém"),
                t("Dropping a friend after they become disabled", "Abandonar um amigo depois de ele ficar deficiente"),
                t("Laughing at videos of people having seizures", "Rir de vídeos de pessoas com crises"),
                t("Thinking some disabilities are a 'punishment'", "Achar que algumas deficiências são 'castigo'"),
            ),
            rank(
                181,
                t("Rank in order of 'I would do this':", "Ordena por ordem de 'eu faria isto':"),
                t("I'd definitely do this", "Faria de certeza"),
                t("I'd least likely do this", "Faria menos provavelmente"),
                t("Giving money to a homeless person", "Dar dinheiro a um sem-abrigo"),
                t("Helping a blind person cross the street", "Ajudar um cego a atravessar"),
                t("Defending an autistic colleague from mockery", "Defender um colega autista de gozo"),
                t("Confronting parents who mock their own fat child", "Confrontar pais que gozam com o próprio filho gordo"),
                t("Reporting school bullying", "Denunciar bullying escolar"),
                t("Regularly visiting a friend in a wheelchair", "Visitar regularmente um amigo em cadeira de rodas"),
            ),
            rank(
                182,
                t("From funniest to least funny (be honest):", "Do mais engraçado ao menos engraçado (sê honesto):"),
                t("Funniest", "Mais engraçado"),
                t("Least funny", "Menos engraçado"),
                t("Dwarf jokes", "Piadas de anões"),
                t("Blind jokes", "Piadas de cegos"),
                t("Autism jokes", "Piadas de autistas"),
                t("Fat jokes", "Piadas de obesos"),
                t("Jokes about old people with dementia", "Piadas de velhos com demência"),
                t("Amputee jokes", "Piadas de amputados"),
            ),
            rank(
                183,
                t("Rank who most deserved to be 'put in their place':", "Ordena quem merecia mais 'ser posto no lugar':"),
                t("Deserved it most", "Merecia mais"),
                t("Deserved it least", "Merecia menos"),
                t("The dwarf offended at not being a model", "O anão ofendido por não ser modelo"),
                t("The obese person who demands special treatment", "O obeso que exige tratamento especial"),
                t("The autistic person who ignores basic social norms", "O autista que não respeita normas sociais básicas"),
                t("The depressed person who uses the illness for everything", "O deprimido que usa a doença para tudo"),
                t("The disabled person who constantly plays the victim", "O deficiente que se vitimiza constantemente"),
                t("The bully who says it's just humour", "O bully que diz que é só humor"),
            ),
            rank(
                184,
                t("From most to least justifiable:", "Do mais para o menos justificável:"),
                t("Most justifiable", "Mais justificável"),
                t("Least justifiable", "Menos justificável"),
                t("Not hiring a dwarf for a physical job", "Não contratar um anão para um trabalho físico"),
                t("Not hiring an obese person for a customer-facing job", "Não contratar um obeso para um trabalho de atenção ao cliente"),
                t("Not hiring someone with chronic depression", "Não contratar alguém com depressão crónica"),
                t("Not hiring someone with visible tics", "Não contratar alguém com tiques visíveis"),
                t("Not hiring someone with a very strange voice", "Não contratar alguém com voz muito estranha"),
                t("Not hiring someone very ugly", "Não contratar alguém muito feio"),
            ),
            rank(
                185,
                t("Rank these 'inconvenient truths' from the one you agree with most to the one you agree with least:", "Ordena as seguintes 'verdades inconvenientes' da que mais concordas para a que menos:"),
                t("Agree most", "Concordo mais"),
                t("Agree least", "Concordo menos"),
                t("Some disabled people exploit their status", "Algumas pessoas com deficiência exploram o estatuto"),
                t("Bullying can make some people more resilient", "O bullying pode tornar algumas pessoas mais resilientes"),
                t("Not all lives with a severe disability have the same quality", "Nem todas as vidas com deficiência grave têm a mesma qualidade"),
                t("Society spends too much accommodating certain disabilities", "A sociedade gasta demasiado a acomodar certas deficiências"),
                t("Some disabilities make someone objectively less capable", "Há deficiências que tornam alguém objetivamente menos capaz"),
                t("Laughing at disabilities is a natural coping mechanism", "Rir de deficiências é um mecanismo natural de alívio"),
            ),
            rank(
                186,
                t("From worst parent to least bad:", "Do pior pai/mãe para o menos mau:"),
                t("Worst parent", "Pior pai/mãe"),
                LEAST_BAD,
                t("Whoever hides the child's disability from them", "Quem esconde a deficiência do filho"),
                t("Whoever has another child knowing the genetic risk is high", "Quem tem outro filho sabendo do risco genético alto"),
                t("Whoever would put the disabled child in an institution", "Quem internava o filho deficiente"),
                t("Whoever uses the disabled child for attention", "Quem usa o filho deficiente para atenção"),
                t("Whoever doesn't treat the disabled child the same as the others", "Quem não trata o filho deficiente igual aos outros"),
                t("Whoever is ashamed of the disabled child in public", "Quem tem vergonha do filho deficiente em público"),
            ),
            rank(
                187,
                t("Rank from most to least acceptable:", "Ordena do mais para o menos aceitável:"),
                MOST_ACCEPTABLE,
                LEAST_ACCEPTABLE,
                t("Preferring to hire someone of your own race/ethnicity", "Preferir contratar alguém da tua raça/etnia"),
                t("Preferring to hire someone of your own sex", "Preferir contratar alguém do teu sexo"),
                t("Preferring to hire someone more attractive", "Preferir contratar alguém mais atraente"),
                t("Preferring to hire someone younger", "Preferir contratar alguém mais jovem"),
                t("Preferring to hire someone with a higher IQ", "Preferir contratar alguém com QI mais alto"),
                t("Preferring to hire someone without a disability", "Preferir contratar alguém sem deficiência"),
            ),
            rank(
                188,
                t("Rank these ideologies from the one you hate most to the one you hate least:", "Ordena as ideologias da que mais detestas para a que menos:"),
                t("Hate most", "Detesto mais"),
                t("Hate least", "Detesto menos"),
                t("Open biological racism", "Racismo biológico aberto"),
                t("Racial and gender quotas", "Quotas raciais e de género"),
                t("Cancelling people over opinions", "Cancelamento por opinião"),
                t("Extreme cultural relativism", "Relativismo cultural extremo"),
                t("Aggressive nationalism", "Nacionalismo agressivo"),
                t("Chronic victimhood", "Vitimização crónica"),
            ),
            rank(
                189,
                t("From most honest to most hypocritical:", "Do mais honesto ao mais hipócrita:"),
                t("Most honest", "Mais honesto"),
                t("Most hypocritical", "Mais hipócrita"),
                t("Whoever admits preferring attractive people", "Quem admite preferir pessoas atraentes"),
                t("Whoever admits there are group differences", "Quem admite que há diferenças de grupo"),
                t("Whoever admits disliking certain accents", "Quem admite que não gosta de certos sotaques"),
                t("Whoever admits poverty irritates them", "Quem admite que a pobreza irrita"),
                t("Whoever admits some cultures are worse", "Quem admite que algumas culturas são piores"),
                t("Whoever admits IQ matters", "Quem admite que o QI importa"),
            ),
            rank(
                190,
                t("Rank who should shut up the fastest:", "Ordena quem devia calar-se mais depressa:"),
                t("Should shut up first", "Devia calar-se primeiro"),
                t("Can keep talking a bit", "Pode falar mais um bocado"),
                t("The armchair activist", "O ativista de sofá"),
                t("The religious fanatic", "O religioso fanático"),
                t("The open racist", "O racista assumido"),
                t("The one who plays the victim about everything", "O que se vitimiza por tudo"),
                t("The one who blindly defends quotas", "O que defende quotas cegamente"),
                t("The one who thinks everything is a social construct", "O que acha que tudo é construção social"),
            ),
            rank(
                191,
                t("Rank from most to least acceptable:", "Ordena do mais aceitável ao mais inaceitável:"),
                MOST_ACCEPTABLE,
                t("Most unacceptable", "Mais inaceitável"),
                t("Medical transition for minors", "Transição médica em menores"),
                t("Abortion after 20 weeks", "Aborto após as 20 semanas"),
                t("The death penalty for rapists", "Pena de morte para violadores"),
                t("Mandatory racial reparations", "Reparações raciais obrigatórias"),
                t("Genetic selection of embryos", "Seleção genética de embriões"),
                t("Diagnosing everything as mental illness", "Diagnosticar tudo como doença mental"),
            ),
            rank(
                192,
                t("Rank who irritates you most:", "Ordena quem mais te irrita:"),
                t("Irritates me most", "Irrita-me mais"),
                t("Irritates me least", "Irrita-me menos"),
                t("The trans activist who calls any disagreement genocide", "O ativista trans que chama de genocídio qualquer discordância"),
                t("The absolute pro-lifer who allows no exceptions", "O pró-vida absoluto que não admite exceções"),
                t("The one who enthusiastically defends the death penalty", "O que defende pena de morte com entusiasmo"),
                t("The one who demands reparations forever", "O que exige reparações eternas"),
                t("The one who diagnoses everyone", "O que diagnostica toda a gente"),
                t("The one who cancels people over old jokes", "O que cancela por piadas antigas"),
            ),
            rank(
                193,
                t("From most to least legitimate:", "Do mais para o menos legítimo:"),
                t("Most legitimate", "Mais legítimo"),
                t("Least legitimate", "Menos legítimo"),
                t("Fearing certain groups of immigrants", "Ter medo de certos grupos de imigrantes"),
                t("Preferring good-looking people", "Preferir pessoas bonitas"),
                t("Thinking some cultures are worse", "Achar que algumas culturas são piores"),
                t("Wanting to limit children for people on benefits", "Querer limitar filhos a quem vive de apoios"),
                t("Defending total freedom of speech", "Defender liberdade de expressão total"),
                t("Thinking very sick old people are a burden", "Achar que idosos muito doentes são um fardo"),
            ),
            rank(
                194,
                t("Rank these hypocrisies from worst to least bad:", "Ordena as hipocrisias da pior para a menos má:"),
                t("Worst", "Pior"),
                t("Least bad", "Menos má"),
                t("The climate celebrity with a private jet", "Celebridade climática de jato privado"),
                t("The anti-racist politician who lives in a 100% white neighbourhood", "Político anti-racista que vive em bairro 100% branco"),
                t("The equality activist who avoids state schools", "Ativista da igualdade que evita escolas públicas"),
                t("The pro-science type who denies biological sex differences", "Pró-ciência que nega diferenças sexuais biológicas"),
                t("The animal lover who eats meat", "Defensor dos animais que come carne"),
                t("The canceller with skeletons in the closet", "Cancelador que tem esqueletos no armário"),
            ),
        )
    }
}
