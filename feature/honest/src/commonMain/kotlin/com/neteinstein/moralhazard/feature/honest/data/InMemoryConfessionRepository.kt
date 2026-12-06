package com.neteinstein.moralhazard.feature.honest.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.honest.domain.model.Confession
import com.neteinstein.moralhazard.feature.honest.domain.model.Verdict
import com.neteinstein.moralhazard.feature.honest.domain.model.VerdictCopy
import com.neteinstein.moralhazard.feature.honest.domain.repository.ConfessionRepository

/**
 * The author's confession cards #195 to #232 (see AGENTS.md "Content"). Portuguese is the original (only obvious
 * typos corrected), English is translated in-repo. The room prompts and verdicts are original writing.
 */
class InMemoryConfessionRepository : ConfessionRepository {
    private val confessions = CONFESSIONS.map { it.copy(audience = CONFESSION_AUDIENCE[it.id].orEmpty()) }

    override fun confessions(): List<Confession> = confessions

    override fun roomPrompts(): List<Localized> = ROOM_PROMPTS

    override fun verdicts(): VerdictCopy = VERDICTS

    private companion object {
        fun t(en: String, pt: String) = Localized(en = en, pt = pt)

        fun c(n: Int, en: String, pt: String) = Confession("confession-$n", t(en, pt))

        val ROOM_PROMPTS = listOf(
            t("Room: was that the real answer, or the one they rehearsed?", "Sala: foi a resposta verdadeira, ou a que vinha ensaiada?"),
            t("Room: too convenient? Too vague? Too quick?", "Sala: conveniente demais? Vaga demais? Rápida demais?"),
            t("Room: did they look anyone in the eye while saying it?", "Sala: olhou alguém nos olhos enquanto dizia isto?"),
            t("Room: would they say the same thing with their boss here?", "Sala: diria o mesmo com o chefe aqui presente?"),
            t("Room: is that the worst they've got? Really?", "Sala: é o pior que tem? A sério?"),
        )

        val VERDICTS = VerdictCopy(
            brutallyHonest = Verdict(
                t("Brutally Honest", "Brutalmente Honesto"),
                t("The room believed you. That's either admirable or the most worrying thing that happened tonight.", "A sala acreditou em ti. Isso é admirável ou a coisa mais preocupante que aconteceu esta noite."),
            ),
            selectivelySincere = Verdict(
                t("Selectively Sincere", "Sincero Seletivo"),
                t("Some confessions landed, some smelled of air freshener. You're honest the way a press release is honest.", "Algumas confissões convenceram, outras cheiravam a ambientador. És honesto como um comunicado de imprensa é honesto."),
            ),
            professionalLiar = Verdict(
                t("Professional Liar", "Mentiroso Profissional"),
                t("Nobody bought it. Either you're far worse than you admit, or far more boring. The room has decided which.", "Ninguém acreditou. Ou és muito pior do que admites, ou muito mais aborrecido. A sala já decidiu qual."),
            ),
            witnessProtection = Verdict(
                t("Witness Protection", "Proteção de Testemunhas"),
                t("You pleaded the fifth more than you confessed. Your secrets are safe. Your reputation, less so.", "Recorreste ao silêncio mais vezes do que confessaste. Os teus segredos estão seguros. A tua reputação, nem tanto."),
            ),
        )

        val CONFESSIONS = listOf(
            c(195, "Confess the most incorrect thing you've ever thought about a disabled person.", "Confessa a coisa mais incorrecta que já pensaste sobre uma pessoa com deficiência."),
            c(196, "Tell us about the last time you laughed at someone because of a physical or mental trait.", "Conta a última vez que riste de alguém por causa de uma característica física ou mental."),
            c(197, "Have you ever avoided someone just because they had a visible disability? Tell us.", "Já alguma vez evitaste alguém só porque tinha uma deficiência visível? Conta."),
            c(198, "What's the worst bullying or disability joke you've ever told or laughed at?", "Qual foi a pior piada de bullying/deficiência que já contaste ou riste?"),
            c(199, "Have you ever judged the parents of a disabled child? What did you think?", "Já julgaste os pais de uma criança com deficiência? O que pensaste?"),
            c(200, "Tell us about a time you faked empathy for a disabled person while inside you were irritated or judging.", "Conta uma situação em que fingiste empatia por alguém com deficiência mas por dentro estavas irritado ou a julgar."),
            c(201, "Have you ever used someone's disability or looks as an insult (even as a joke)?", "Já alguma vez usaste a deficiência ou o aspecto de alguém como insulto (mesmo que a brincar)?"),
            c(202, "Which prejudice about obesity do you secretly share?", "Qual é o preconceito sobre obesidade que secretamente partilhas?"),
            c(203, "Have you ever thought a colleague or acquaintance 'deserved' the illness or disability they have?", "Já pensaste que um colega ou conhecido 'merecia' a doença ou a deficiência que tem?"),
            c(204, "Tell the cruellest story you've ever heard (or made up) about someone different.", "Conta a história mais cruel que já ouviste (ou inventaste) sobre alguém diferente."),
            c(205, "Confess the most forbidden opinion you hold about race or ethnicity.", "Confessa a opinião mais proibida que tens sobre raça ou etnia."),
            c(206, "Have you ever lied about your political views so you wouldn't be judged? Tell us.", "Já alguma vez mentiste sobre as tuas ideias políticas para não seres mal visto? Conta."),
            c(207, "Which group of people secretly irritates you most, and why?", "Qual é o grupo de pessoas que secretamente mais te irrita e porquê?"),
            c(208, "Have you ever judged someone for being poor and thought they 'brought it on themselves'? Tell us.", "Já julgaste alguém por ser pobre e achaste que 'fez por isso'? Conta."),
            c(209, "Confess whether you've ever wished certain people wouldn't breed.", "Confessa se já desejaste que certas pessoas não procriassem."),
            c(210, "Which politically correct lie is hardest for you to swallow?", "Qual é a mentira politicamente correta que mais te custa engolir?"),
            c(211, "Have you ever thought someone was simply too stupid to have an opinion? Tell us.", "Já alguma vez pensaste que alguém era simplesmente demasiado estúpido para ter opinião? Conta."),
            c(212, "Confess the most incorrect thing you've ever thought about immigration.", "Confessa a coisa mais incorrecta que já pensaste sobre imigração."),
            c(213, "Have you ever avoided someone because of their religion or ideology? Tell us.", "Já evitaste alguém por causa da religião ou ideologia dele? Conta."),
            c(214, "What's your real opinion (not the one you say in public) on quotas?", "Qual é a tua opinião real (não a que dizes em público) sobre quotas?"),
            c(215, "What's your real opinion on people who undergo gender transition?", "Qual é a tua opinião real sobre pessoas que fazem transição de género?"),
            c(216, "Have you ever thought a specific abortion was a selfish or morally wrong decision?", "Já alguma vez achaste que um aborto específico foi uma decisão egoísta ou moralmente errada?"),
            c(217, "In which cases do you secretly support the death penalty?", "Em que casos secretamente apoias a pena de morte?"),
            c(218, "Have you ever thought your country owes nothing to anyone because of its colonial history?", "Já pensaste que o teu país não deve nada a ninguém por causa da história colonial?"),
            c(219, "If you could choose your child's IQ, would you go high even knowing the possible social problems?", "Se pudesses escolher o QI do teu filho, escolhias alto mesmo sabendo dos possíveis problemas sociais?"),
            c(220, "Which mental health diagnosis seems most like an excuse for laziness to you?", "Qual é o diagnóstico de saúde mental que mais te parece desculpa de preguiça?"),
            c(221, "Have you ever judged someone harshly just for being ugly?", "Já julgaste alguém duramente só por ser feio?"),
            c(222, "Which hypocrisy of a famous or powerful person disgusts you most?", "Qual é a hipocrisia de uma pessoa famosa ou poderosa que mais te dá nojo?"),
            c(223, "Have you ever been genuinely afraid of a group of immigrants because of where they're from?", "Já tiveste medo real de um grupo de imigrantes por causa da origem deles?"),
            c(224, "What's the 'hateful' opinion you've had and never said out loud?", "Qual é a opinião 'de ódio' que já tiveste e nunca disseste em voz alta?"),
            c(225, "Have you ever looked at someone living on benefits and thought 'this guy is a parasite'?", "Já olhaste para alguém que vive de apoios e pensaste 'este gajo é um parasita'?"),
            c(226, "Have you ever wished a very sick elderly person would 'pass away peacefully' to relieve the family?", "Já desejaste que um idoso muito doente 'partisse em paz' para aliviar a família?"),
            c(227, "Do you honestly think a dog can be worth more than certain people?", "Achas honestamente que um cão pode valer mais do que certas pessoas?"),
            c(228, "Have you ever defended a 'problematic' historical figure because you admired other things about them?", "Já defendeste alguém histórico 'problemático' porque admiravas outras coisas nele?"),
            c(229, "What's your real opinion on men who refuse to do military service?", "Qual é a tua opinião real sobre homens que se recusam a fazer serviço militar?"),
            c(230, "Have you ever taken or wanted hard drugs, and how do you justify it?", "Já consumiste ou desejaste drogas pesadas e como justificas?"),
            c(231, "Have you ever judged parents for having lots of children?", "Já julgaste pais por terem muitos filhos?"),
            c(232, "Someone you liked got cancelled. Did you keep liking them or change your mind?", "Alguém que tu gostavas foi cancelado. Continuaste a gostar ou mudaste de opinião?"),
        )
    }
}
