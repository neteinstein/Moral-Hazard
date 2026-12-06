package com.neteinstein.moralhazard.feature.yesorno.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Question
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Verdict
import com.neteinstein.moralhazard.feature.yesorno.domain.model.VerdictCopy
import com.neteinstein.moralhazard.feature.yesorno.domain.repository.QuestionRepository

/**
 * The author's pack "Perguntas Muito Incorrectas" (see AGENTS.md "Content"), cards #61 to #128. Portuguese is
 * the printed text (only obvious typos corrected), English is translated in-repo. The answer buttons on the
 * cards that aren't a plain yes/no are the in-repo reading of the alternatives each question names. The why
 * prompts and verdicts are original writing.
 */
class InMemoryQuestionRepository : QuestionRepository {
    private val questions = QUESTIONS.map { it.copy(audience = QUESTION_AUDIENCE[it.id].orEmpty()) }

    override fun questions(): List<Question> = questions

    override fun yes(): Localized = YES

    override fun whyPrompts(): List<Localized> = WHY_PROMPTS

    override fun verdicts(): VerdictCopy = VERDICTS

    private companion object {
        fun t(en: String, pt: String) = Localized(en = en, pt = pt)

        val YES = t("Yes", "Sim")
        val NO = t("No", "Não")

        fun id(n: Int) = "question-$n"

        /** A plain yes/no card. */
        fun yn(n: Int, en: String, pt: String) = Question(id(n), t(en, pt), listOf(YES, NO))

        /** An open card: answered out loud. */
        fun open(n: Int, en: String, pt: String) = Question(id(n), t(en, pt), emptyList())

        /** A card that names its own alternatives. */
        fun pick(n: Int, en: String, pt: String, vararg answers: Localized) = Question(id(n), t(en, pt), answers.toList())

        val WHY_PROMPTS = listOf(
            t("Now say why. Out loud. To the room.", "Agora diz porquê. Em voz alta. Para a sala."),
            t("Justify yourself. Take your time; everyone is listening.", "Justifica-te. Com calma; está toda a gente a ouvir."),
            t("Why? And 'because' is not an answer.", "Porquê? E 'porque sim' não é resposta."),
            t("Explain it as if your mother were in the room.", "Explica como se a tua mãe estivesse na sala."),
            t("Why? Bonus points if you don't start with 'I'm not a bad person, but...'", "Porquê? Pontos extra se não começares com 'Eu não sou má pessoa, mas...'"),
            t("Go on. Why? Nobody here is recording. Probably.", "Força. Porquê? Ninguém aqui está a gravar. Provavelmente."),
        )

        val VERDICTS = VerdictCopy(
            openBook = Verdict(
                t("Open Book", "Livro Aberto"),
                t("You answered every single card. Either you have nothing to hide or you've stopped noticing what you should.", "Respondeste a todas as cartas. Ou não tens nada a esconder, ou já deixaste de reparar no que devias."),
            ),
            mostlyHonest = Verdict(
                t("Mostly Honest", "Honesto q.b."),
                t("You answered almost everything and passed on the ones that cut too close. Everyone noticed which ones.", "Respondeste a quase tudo e passaste nas que tocavam demasiado perto. Toda a gente reparou em quais."),
            ),
            selectiveMemory = Verdict(
                t("Selective Memory", "Memória Seletiva"),
                t("A healthy share of passes. Your opinions exist; they're just kept somewhere safe, away from witnesses.", "Uma boa dose de passes. As tuas opiniões existem; estão só guardadas num sítio seguro, longe de testemunhas."),
            ),
            pleadTheFifth = Verdict(
                t("No Comment", "Sem Comentários"),
                t("You passed on everything. Your lawyer would be proud. Your friends now assume the worst.", "Passaste em tudo. O teu advogado ficaria orgulhoso. Os teus amigos agora assumem o pior."),
            ),
        )

        val QUESTIONS = listOf(
            yn(61, "Have you ever looked at a dwarf and thought 'that one belongs in a circus'?", "Já alguma vez olhaste para um anão e pensaste 'aquele ali devia estar num circo'?"),
            open(62, "Which disability seems the most 'funny' to you to see in the street, and why?", "Qual é a deficiência que te parece mais 'engraçada' de ver na rua e porquê?"),
            open(63, "If you could wipe one disability off the planet with a button, which would you remove, and which would you keep because it 'builds character'?", "Se pudesses eliminar uma deficiência do mundo com um botão, qual eliminavas e qual deixavas ficar porque 'dá carácter'?"),
            pick(64, "Have you ever laughed at someone being bullied and then felt guilty... or not?", "Já riste de alguém a ser bullied e depois sentiste culpa... ou não?", t("Yes, and I felt guilty", "Sim, e senti culpa"), t("Yes, and I didn't", "Sim, e não senti"), t("Never", "Nunca")),
            yn(65, "Do you think people with Down syndrome should be allowed to have biological children?", "Achas que pessoas com síndrome de Down deviam poder ter filhos biológicos?"),
            open(66, "What's your favourite disability joke (even if you'd never tell it in public)?", "Qual é a piada de deficiência que mais gostas (mesmo que nunca a contes em público)?"),
            yn(67, "Have you ever pretended not to see someone with reduced mobility who needed help?", "Já alguma vez fingiste que não viste uma pessoa com mobilidade reduzida a precisar de ajuda?"),
            yn(68, "If your child were born with a severe disability, would you consider putting them in an institution?", "Se o teu filho nascesse com uma deficiência grave, consideravas a possibilidade de o internar numa instituição?"),
            pick(69, "Do you think school bullying 'makes some kids stronger people', or is that just bullshit?", "Achas que o bullying escolar 'faz de alguns miúdos pessoas mais fortes' ou é só merda?", t("It makes them stronger", "Torna-os mais fortes"), t("It's bullshit", "É só merda")),
            open(70, "Which racial stereotype do you secretly think has some truth to it?", "Qual é o estereótipo racial que secretamente achas que tem algum fundo de verdade?"),
            yn(71, "Have you ever judged someone for being poor and 'smelling of poverty'?", "Já julgaste alguém por ser pobre e 'ter cheiro a pobreza'?"),
            pick(72, "If you had to choose, would you rather be blind, deaf or quadriplegic? Why?", "Se pudesses escolher, preferias ser cego, surdo ou tetraplégico? Porquê?", t("Blind", "Cego"), t("Deaf", "Surdo"), t("Quadriplegic", "Tetraplégico")),
            yn(73, "Do you think morbidly obese people should pay more for public healthcare / health insurance?", "Achas que pessoas obesas mórbidas deviam pagar mais no SNS / seguros de saúde?"),
            yn(74, "Have you ever thought a colleague is 'just stupid' and beyond help?", "Já alguma vez pensaste que um colega teu é 'simplesmente estúpido' e não tem solução?"),
            open(75, "What's the most incorrect thing you've ever thought about someone with depression?", "Qual é a coisa mais incorrecta que já pensaste sobre alguém com depressão?"),
            yn(76, "If a friend of yours became paraplegic, would you be visiting them less after 6 months?", "Se um amigo teu ficasse paraplégico, visitá-lo-ias menos ao fim de 6 meses?"),
            yn(77, "Do you think some people 'deserve' to be bullied (e.g. arrogant people, liars, etc.)?", "Achas que há pessoas que 'merecem' ser bullied (ex: arrogantes, mentirosas, etc.)?"),
            yn(78, "Have you ever used the expression 'that's retarded' and meant it?", "Já alguma vez usaste a expressão 'isso é de retardado' a sério?"),
            yn(79, "If you could cure your grandfather's dementia but he'd end up with the personality of a complete bastard, would you do it?", "Se pudesses curar a demência do teu avô mas ele ficasse com a personalidade de um completo cabrão, fazia-lo?"),
            open(80, "What's your real opinion on adoption by people with a mild intellectual disability?", "Qual é a tua opinião real sobre a adoção por parte de pessoas com deficiência mental ligeira?"),
            yn(81, "Have you ever looked at a homeless person and thought 'this guy must have brought it on himself'?", "Já olhaste para um sem-abrigo e pensaste 'este gajo deve ter feito por isso'?"),
            yn(82, "Do you think society overprotects people with disabilities and that this harms them?", "Achas que a sociedade protege demasiado as pessoas com deficiência e isso as prejudica?"),
            pick(83, "If your partner were disfigured in an accident, would you stay or leave?", "Se o teu parceiro/a ficasse desfigurado num acidente, ficavas ou saías?", t("I'd stay", "Ficava"), t("I'd leave", "Saía")),
            yn(84, "Have you ever laughed at a video of someone having tics or seizures?", "Já alguma vez riste de um vídeo de uma pessoa com tiques ou convulsões?"),
            open(85, "Where's the line: at what point does a disability justify not hiring someone?", "Qual é o limite: a partir de que ponto uma deficiência justifica não contratar alguém?"),
            pick(86, "Do you think there are innate differences in intelligence between human groups? If so, should that shape policy?", "Achas que existem diferenças inatas de inteligência entre grupos humanos? Se sim, isso devia influenciar políticas?", t("No", "Não"), t("Yes, but it shouldn't shape policy", "Sim, mas não devia influenciar políticas"), t("Yes, and it should", "Sim, e devia")),
            open(87, "Which politically correct lie irritates you most to hear?", "Qual é a mentira politicamente correta que mais te irrita ouvir?"),
            yn(88, "Have you ever thought some cultures are objectively superior to others?", "Já alguma vez pensaste que certas culturas são objetivamente superiores a outras?"),
            pick(89, "Do you think meritocracy is fair, or just a way for the 'privileged' to stay on top?", "Achas que a meritocracia é justa ou que é só uma forma de os 'privilegiados' se manterem no topo?", t("It's fair", "É justa"), t("It keeps the privileged on top", "Mantém os privilegiados no topo")),
            open(90, "If crime statistics by ethnic group were published uncensored, what do you think would happen?", "Se as estatísticas de crime por grupo étnico fossem publicadas sem censura, o que achas que aconteceria?"),
            open(91, "What's your real opinion on gender and race quotas in jobs and universities?", "Qual é a tua opinião real sobre quotas de género e raça no emprego e universidades?"),
            yn(92, "Have you ever cancelled or stopped talking to someone over a political opinion?", "Já cancelaste ou deixaste de falar com alguém por uma opinião política?"),
            yn(93, "Do you think freedom of speech should include the right to offend entire groups?", "Achas que a liberdade de expressão deve incluir o direito a ofender grupos inteiros?"),
            open(94, "Which group (ethnic, religious, social) secretly irritates you most, and why?", "Qual é o grupo (étnico, religioso, social) que secretamente mais te irrita e porquê?"),
            open(95, "If you could wipe one ideology off the planet, which would it be?", "Se pudesses eliminar uma ideologia do mundo, qual seria?"),
            pick(96, "Do you think poverty is more the result of individual choices or of the system?", "Achas que a pobreza é mais resultado de escolhas individuais ou do sistema?", t("Individual choices", "Escolhas individuais"), t("The system", "O sistema")),
            yn(97, "Have you ever lied about your real opinions so you wouldn't get cancelled or judged?", "Já alguma vez mentiste sobre as tuas opiniões reais para não seres cancelado ou mal visto?"),
            open(98, "Which biological difference between men and women do people hate admitting the most?", "Qual é a diferença biológica entre homens e mulheres que mais incomoda as pessoas admitir?"),
            pick(99, "Do you think very religious people are less intelligent on average, or just different?", "Achas que pessoas muito religiosas são em média menos inteligentes ou só diferentes?", t("Less intelligent", "Menos inteligentes"), t("Just different", "Só diferentes")),
            pick(100, "If an IQ test were required to vote, would you support it or call it undemocratic?", "Se um teste de QI fosse obrigatório para votar, apoias ou consideras antidemocrático?", t("I'd support it", "Apoio"), t("It's undemocratic", "É antidemocrático")),
            open(101, "What's the most 'forbidden' thing to say about immigration that you secretly believe?", "Qual é a coisa mais 'proibida' de dizer sobre imigração que secretamente acreditas?"),
            yn(102, "Have you ever looked at someone and thought 'this guy is genetically inferior'?", "Já olhaste para alguém e pensaste 'este gajo é geneticamente inferior'?"),
            yn(103, "Do you think victimhood culture is destroying people's resilience?", "Achas que a cultura da vitimização está a destruir a resiliência das pessoas?"),
            pick(104, "If you could choose your child's IQ, would you pick 100 (normal) or 140 (very high), knowing the possible social problems?", "Se pudesses escolher o QI do teu filho, escolhias 100 (normal) ou 140 (muito alto) sabendo dos possíveis problemas sociais?", t("100", "100"), t("140", "140")),
            open(105, "What's your real opinion on the idea that 'all cultures are equal'?", "Qual é a tua opinião real sobre a ideia de que 'todas as culturas são iguais'?"),
            yn(106, "Have you ever wished certain people couldn't have children?", "Já alguma vez desejaste que certas pessoas não pudessem ter filhos?"),
            pick(107, "Do you think cancelling is social justice or just sophisticated bullying?", "Achas que o cancelamento é justiça social ou só bullying sofisticado?", t("Social justice", "Justiça social"), t("Sophisticated bullying", "Bullying sofisticado")),
            open(108, "Which modern taboo would you most like to see broken in public?", "Qual é o tabu moderno que mais gostavas de ver quebrado em público?"),
            pick(109, "Do you think under-18s should be able to medically transition, with or without their parents' consent?", "Achas que menores de 18 anos deviam poder fazer transição médica com ou sem consentimento dos pais?", t("No", "Não"), t("Yes, with their parents' consent", "Sim, com consentimento dos pais"), t("Yes, even without it", "Sim, mesmo sem ele")),
            open(110, "Up to which week of pregnancy do you think abortion should be allowed without restrictions?", "Até que semana de gravidez achas que o aborto devia ser permitido sem restrições?"),
            open(111, "In which cases (if any) do you support the death penalty?", "Em que casos (se algum) apoias a pena de morte?"),
            yn(112, "Should European countries pay reparations for colonialism forever?", "Os países europeus deviam pagar reparações eternas pelo colonialismo?"),
            yn(113, "If you could choose your child's genetic traits, would you?", "Se pudesses escolher as características genéticas do teu filho, fazias-o?"),
            open(114, "What percentage of anxiety/depression/ADHD diagnoses do you think are exaggerated or made up?", "Qual é a percentagem de diagnósticos de ansiedade/depressão/TDAH que achas que são exagerados ou inventados?"),
            yn(115, "Do you think very ugly people objectively have a worse life, and society should admit it?", "Achas que pessoas muito feias têm objetivamente uma vida pior e a sociedade devia admitir isso?"),
            open(116, "Which example of elite hypocrisy irritates you most?", "Qual é o exemplo de hipocrisia de elite que mais te irrita?"),
            yn(117, "Is it legitimate to fear certain groups of immigrants based on crime statistics?", "É legítimo ter medo de certos grupos de imigrantes com base em estatísticas de crime?"),
            yn(118, "Should freedom of speech include the right to deny the Holocaust or to use hate speech?", "A liberdade de expressão deve incluir o direito a negar o Holocausto ou a fazer discurso de ódio?"),
            yn(119, "Some people just don't want to work, and that's fine?", "Há pessoas que simplesmente não querem trabalhar e está tudo bem com isso?"),
            open(120, "From what age or state of health can society legitimately stop investing heavy resources in a person?", "A partir de que idade ou estado de saúde a sociedade pode legitimamente deixar de investir recursos pesados numa pessoa?"),
            pick(121, "Is it worse to kill a healthy animal or to let a human with zero quality of life suffer?", "É pior matar um animal saudável ou deixar sofrer um humano com qualidade de vida zero?", t("Killing the animal", "Matar o animal"), t("Letting the human suffer", "Deixar sofrer o humano")),
            yn(122, "Should we judge historical figures by today's moral standards?", "Devemos julgar figuras históricas pelos padrões morais de hoje?"),
            pick(123, "Should military service be compulsory for everyone, only for men, or voluntary?", "O serviço militar devia ser obrigatório para todos, só para homens, ou voluntário?", t("Compulsory for everyone", "Obrigatório para todos"), t("Only for men", "Só para homens"), t("Voluntary", "Voluntário")),
            pick(124, "Should drugs like heroin and cocaine be legal, regulated, or stay banned?", "Drogas como heroína e cocaína deviam ser legais, regulamentadas, ou continuar proibidas?", t("Legal", "Legais"), t("Regulated", "Regulamentadas"), t("Banned", "Proibidas")),
            yn(125, "Is having lots of children when you're poor irresponsible?", "Ter muitos filhos quando se é pobre é irresponsável?"),
            pick(126, "What's the expiry date of a 'sin' on social media? 1 year? 5? 20? Never?", "Qual é o prazo de validade de um 'pecado' nas redes sociais? 1 ano? 5? 20? Nunca?", t("1 year", "1 ano"), t("5 years", "5 anos"), t("20 years", "20 anos"), t("Never", "Nunca")),
            yn(127, "Are trans women women? Straight answer.", "Mulheres trans são mulheres? Resposta direta."),
            pick(128, "Do you think the mass gender transition of teenagers is social contagion or liberation?", "Achas que a transição de género em massa de adolescentes é uma contaminação social ou uma libertação?", t("Social contagion", "Contaminação social"), t("Liberation", "Libertação")),
        )
    }
}
