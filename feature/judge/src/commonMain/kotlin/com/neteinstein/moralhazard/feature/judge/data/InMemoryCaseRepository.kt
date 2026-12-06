package com.neteinstein.moralhazard.feature.judge.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.judge.domain.model.Case
import com.neteinstein.moralhazard.feature.judge.domain.model.Verdict
import com.neteinstein.moralhazard.feature.judge.domain.model.VerdictCopy
import com.neteinstein.moralhazard.feature.judge.domain.repository.CaseRepository

/**
 * The author's cases #233 to #272 (see AGENTS.md "Content"). Portuguese is the original (only obvious typos
 * corrected), English is translated in-repo. The two ruling labels per case are the in-repo reading of the
 * alternatives each case names; the aftermath lines and verdicts are original writing.
 */
class InMemoryCaseRepository : CaseRepository {
    private val cases = CASES.map { it.copy(audience = CASE_AUDIENCE[it.id].orEmpty()) }

    override fun cases(): List<Case> = cases

    override fun aftermaths(): List<Localized> = AFTERMATHS

    override fun verdicts(): VerdictCopy = VERDICTS

    private companion object {
        fun t(en: String, pt: String) = Localized(en = en, pt = pt)

        fun case(n: Int, en: String, pt: String, first: Localized, second: Localized) = Case("case-$n", t(en, pt), first, second)

        val DO_IT = t("Do it", "Faço")
        val DONT = t("Don't", "Não faço")
        val PRESS = t("Press it", "Carrego")
        val DONT_PRESS = t("Don't press it", "Não carrego")
        val IMPLEMENT = t("Implement it", "Implemento")
        val DONT_IMPLEMENT = t("Don't", "Não implemento")
        val SUPPORT = t("Support", "Apoio")
        val REJECT = t("Reject", "Rejeito")
        val ACCEPT = t("Accept", "Aceito")
        val REFUSE = t("Refuse", "Recuso")

        val AFTERMATHS = listOf(
            t("So ruled. Somebody, somewhere, is already writing a strongly worded letter.", "Decretado. Alguém, algures, já está a escrever uma carta indignada."),
            t("The court has spoken. Now explain it to the losing side. Out loud.", "O tribunal falou. Agora explica ao lado que perdeu. Em voz alta."),
            t("Case closed. The appeal will be heard by your conscience at 3 a.m.", "Caso encerrado. O recurso será ouvido pela tua consciência às 3 da manhã."),
            t("Gavel down. History will judge you. History is very petty.", "Martelo batido. A história vai julgar-te. A história é muito mesquinha."),
            t("Ruling recorded. The other option is now filing for emotional damages.", "Decisão registada. A outra opção está a pedir indemnização por danos morais."),
        )

        val VERDICTS = VerdictCopy(
            hangingJudge = Verdict(
                t("Hanging Judge", "Juiz Implacável"),
                t("You ruled on every single case without blinking. Decisive, efficient and slightly terrifying.", "Decidiste todos os casos sem pestanejar. Decidido, eficiente e ligeiramente assustador."),
            ),
            firmHand = Verdict(
                t("Firm Hand", "Mão Firme"),
                t("You ruled on almost everything and stepped away from the ones that would have followed you home.", "Decidiste quase tudo e afastaste-te dos casos que te iam seguir até casa."),
            ),
            conflictOfInterest = Verdict(
                t("Conflict of Interest", "Conflito de Interesses"),
                t("You recused yourself a lot. Either you're very principled, or very aware of what you'd have said.", "Pediste escusa muitas vezes. Ou tens muitos princípios, ou sabes muito bem o que terias dito."),
            ),
            recusedForLife = Verdict(
                t("Recused for Life", "Escusa Vitalícia"),
                t("You didn't rule on a single case. The court thanks you for your service and asks you to return the robe.", "Não decidiste um único caso. O tribunal agradece os teus serviços e pede-te que devolvas a toga."),
            ),
        )

        val CASES = listOf(
            case(233, "You have a button. Press it and every physical disability in the world is cured, but 5% of people end up with a severe intellectual disability. Do you press it?", "Tens um botão. Se carregares, curas todas as deficiências físicas do mundo, mas 5% das pessoas ficam com deficiência mental grave. Carregas?", PRESS, DONT_PRESS),
            case(234, "You can end school bullying forever, but kids will be less prepared for the cruel adult world. Do you do it?", "Podes eliminar o bullying escolar para sempre, mas as crianças ficam menos preparadas para o mundo adulto cruel. Fazes-o?", DO_IT, DONT),
            case(235, "A doctor tells you your baby will be born with a disability that will leave them dependent for life. Do you abort or go ahead?", "Um médico diz-te que o teu bebé vai nascer com uma deficiência que o vai deixar dependente a vida toda. Abortas ou segues em frente?", t("Abort", "Aborto"), t("Go ahead", "Sigo em frente")),
            case(236, "You can give a person with dwarfism a normal life, but they lose all the personality and humour they developed because of it. Do you make the swap?", "Podes dar uma vida normal a uma pessoa com nanismo, mas ela perde toda a personalidade e humor que desenvolveu por causa disso. Fazes a troca?", t("Make the swap", "Faço a troca"), t("Leave them as they are", "Deixo como está")),
            case(237, "You have to choose: save 10 'normal' people, or 1 person with a severe disability + 5 normal people. Which do you pick?", "Tens de escolher: salvar 10 pessoas 'normais' ou 1 pessoa com deficiência severa + 5 normais. O que escolhes?", t("The 10 'normal' people", "As 10 pessoas 'normais'"), t("1 with a severe disability + 5", "1 com deficiência severa + 5")),
            case(238, "If you could make every person with a mild intellectual disability 'normal', but they'd lose their innocence and typical joy, would you do it?", "Se pudesses tornar todas as pessoas com deficiência mental ligeira 'normais', mas elas perdessem a inocência e a alegria típica, fazia-lo?", DO_IT, DONT),
            case(239, "A friend of yours wants euthanasia because he became quadriplegic. Do you help him or try to convince him to live?", "Um amigo teu quer fazer eutanásia porque ficou tetraplégico. Ajudas-o ou tentas convencê-lo a viver?", t("Help him", "Ajudo-o"), t("Convince him to live", "Convenço-o a viver")),
            case(240, "You can make sure your child is never bullied, but he'll have zero ability to cope with rejection. Do you accept?", "Podes fazer com que o teu filho nunca seja bullied, mas ele fica com zero capacidade de lidar com rejeição. Aceitas?", ACCEPT, REFUSE),
            case(241, "You discover a cure for morbid obesity that works in 100% of cases but causes severe depression in 30%. Do you release it?", "Descobres uma cura para a obesidade mórbida que funciona em 100% dos casos, mas causa depressão severa em 30%. Libertas a cura?", t("Release it", "Liberto"), t("Keep it locked away", "Guardo-a")),
            case(242, "You're setting a company's policy: disability quotas even if they lower productivity, or hiring purely on merit?", "Tens de decidir a política de uma empresa: quotas para deficientes mesmo que baixem a produtividade, ou contratação só por mérito?", t("Disability quotas", "Quotas para deficientes"), t("Merit only", "Só mérito")),
            case(243, "You have a button that erases all IQ differences between human groups, but lowers the global average IQ by 5 points. Do you press it?", "Tens um botão que elimina todas as diferenças de QI entre grupos humanos, mas reduz o QI médio global em 5 pontos. Carregas?", PRESS, DONT_PRESS),
            case(244, "You can end all racial and gender quotas, but you know some minorities will be under-represented for decades. Do you do it?", "Podes acabar com todas as quotas raciais e de género, mas sabes que algumas minorias vão ficar sub-representadas durante décadas. Fazes-o?", DO_IT, DONT),
            case(245, "A genetic test lets parents choose their child's IQ and height. Do you legalise it or ban it?", "Um teste genético permite aos pais escolher o QI e a altura do filho. Legalizas ou proíbes?", t("Legalise it", "Legalizo"), t("Ban it", "Proíbo")),
            case(246, "You can make freedom of speech absolute (hate speech included), knowing there'll be more offence and social tension. Do you accept?", "Podes tornar a liberdade de expressão absoluta (incluindo discurso de ódio), sabendo que vai haver mais ofensas e tensão social. Aceitas?", ACCEPT, REFUSE),
            case(247, "You have to choose the immigration policy: open doors with the risk of social problems, or strict control accused of xenophobia.", "Tens de escolher a política de imigração: portas abertas com risco de problemas sociais, ou controlo rigoroso acusado de xenofobia.", t("Open doors", "Portas abertas"), t("Strict control", "Controlo rigoroso")),
            case(248, "You can wipe organised religion off the planet, but you also lose the social cohesion and charity it creates. Do you do it?", "Podes eliminar a religião organizada do mundo, mas perdes também a coesão social e a caridade que ela gera. Fazes-o?", DO_IT, DONT),
            case(249, "An algorithm predicts with 90% accuracy who will commit violent crimes, based on group data. Do you use it in policing, or ban it as discriminatory?", "Um algoritmo prevê com 90% de precisão quem vai cometer crimes violentos com base em dados de grupo. Usas-o na polícia ou proíbes por ser discriminatório?", t("Use it", "Uso-o"), t("Ban it", "Proíbo-o")),
            case(250, "You can force everyone with an IQ below 85 not to have biological children (with financial compensation). Do you implement it?", "Podes obrigar todas as pessoas com QI abaixo de 85 a não terem filhos biológicos (com compensação económica). Implementas?", IMPLEMENT, DONT_IMPLEMENT),
            case(251, "You have to decide: schools separated by cognitive ability (with a risk of segregation), or everyone mixed (with a risk that nobody learns well).", "Tens de decidir: escolas separadas por capacidade cognitiva (com risco de segregação) ou misturar todos (com risco de ninguém aprender bem).", t("Separate schools", "Escolas separadas"), t("Everyone mixed", "Todos misturados")),
            case(252, "You can end victimhood culture, but some genuinely oppressed people will suffer more. Do you do it?", "Podes acabar com a cultura da vitimização, mas algumas pessoas genuinamente oprimidas vão sofrer mais. Fazes-o?", DO_IT, DONT),
            case(253, "You can end gender dysphoria in teenagers, but 20% of those who would have transitioned successfully stay stuck in their biological sex. Do you do it?", "Podes acabar com a disforia de género em adolescentes, mas 20% dos que teriam feito transição com sucesso ficam presos no sexo biológico. Fazes-o?", DO_IT, DONT),
            case(254, "Abortion freely available up to birth vs a total ban after 12 weeks. Which do you pick if you have to impose one rule?", "Aborto livre até ao nascimento vs proibição total após as 12 semanas. Qual escolhes se tiveres de impor uma regra?", t("Free up to birth", "Livre até ao nascimento"), t("Ban after 12 weeks", "Proibição após as 12 semanas")),
            case(255, "The death penalty for serial killers with 100% DNA proof. Do you implement it?", "Pena de morte para assassinos em série com provas de ADN a 100%. Implementas?", IMPLEMENT, DONT_IMPLEMENT),
            case(256, "Reparations of 50,000€ to every descendant of slaves, paid by all taxpayers. Do you support it?", "Reparações de 50.000€ a cada descendente de escravos, pagas por todos os contribuintes. Apoias?", SUPPORT, REJECT),
            case(257, "Free genetic selection of embryos (IQ, diseases, looks) vs a total ban. Which?", "Seleção genética livre de embriões (QI, doenças, aparência) vs proibição total. Qual?", t("Free selection", "Seleção livre"), t("Total ban", "Proibição total")),
            case(258, "You can eliminate 70% of mild mental health diagnoses, but some people who really need help go without. Do you do it?", "Podes eliminar 70% dos diagnósticos leves de saúde mental, mas algumas pessoas que realmente precisam ficam sem ajuda. Fazes-o?", DO_IT, DONT),
            case(259, "A society that openly admits the beauty hierarchy and stops pretending 'everyone is beautiful'. Better or worse?", "Sociedade que admite abertamente a hierarquia da beleza e deixa de fingir que 'toda a gente é bela'. Melhor ou pior?", t("Better", "Melhor"), t("Worse", "Pior")),
            case(260, "A special tax on private jets and mansions of those who preach equality. Fair, or envy?", "Imposto especial sobre jatos privados e mansões de quem prega igualdade. Justo ou inveja?", t("Fair", "Justo"), t("Envy", "Inveja")),
            case(261, "Mandatory publication of crime statistics by nationality and ethnicity. Do you require it or ban it?", "Publicação obrigatória de estatísticas de crime por nacionalidade e etnia. Fazes ou proíbes?", t("Require it", "Obrigo"), t("Ban it", "Proíbo")),
            case(262, "Total freedom of speech (including hate and denialism) vs limits to protect groups. Which?", "Liberdade de expressão total (incluindo ódio e negacionismo) vs limites para proteger grupos. Qual?", t("Total freedom", "Liberdade total"), t("Limits", "Limites")),
            case(263, "A generous universal basic income vs having to work to receive any support. Choose.", "Rendimento básico universal generoso vs obrigação de trabalhar para receber qualquer apoio. Escolhe.", t("Basic income", "Rendimento básico"), t("Work for support", "Trabalhar para receber")),
            case(264, "An age limit for expensive medical treatment (e.g. 85). Humane or necessary?", "Limite de idade para tratamentos médicos caros (ex: 85 anos). Humano ou necessário?", t("Humane", "Humano"), t("Necessary", "Necessário")),
            case(265, "Giving animals the same rights as humans with severe disabilities. Do you support or reject it?", "Direitos dos animais iguais aos humanos com deficiência severa. Apoias ou rejeitas?", SUPPORT, REJECT),
            case(266, "Keep every historical statue with contextual plaques vs remove the problematic ones. Which?", "Manter todas as estátuas históricas com placas contextuais vs remover as problemáticas. Qual?", t("Keep them, with plaques", "Manter, com placas"), t("Remove the problematic ones", "Remover as problemáticas")),
            case(267, "Compulsory military service for men and women vs voluntary only. Which do you prefer?", "Serviço militar obrigatório para homens e mulheres vs só voluntário. O que preferes?", t("Compulsory for all", "Obrigatório para todos"), t("Voluntary only", "Só voluntário")),
            case(268, "Full legalisation of all drugs with consumption rooms vs strict prohibition. Choose.", "Legalização total de todas as drogas com salas de consumo vs proibição rigorosa. Escolhe.", t("Full legalisation", "Legalização total"), t("Strict prohibition", "Proibição rigorosa")),
            case(269, "A limit on children for people living on benefits (e.g. 2 at most). Authoritarian or responsible?", "Limite de filhos para quem vive de apoios sociais (ex: máximo 2). Autoritário ou responsável?", t("Authoritarian", "Autoritário"), t("Responsible", "Responsável")),
            case(270, "Permanent cancellation vs the right to redemption after X years. What's your rule?", "Cancelamento permanente vs direito à redenção depois de X anos. Qual é a tua regra?", t("Permanent cancellation", "Cancelamento permanente"), t("Right to redemption", "Direito à redenção")),
            case(271, "Sports categories separated by biological sex vs full inclusion. What do you impose?", "Categorias desportivas separadas por sexo biológico vs inclusão total. O que impões?", t("Separate by biological sex", "Separação por sexo biológico"), t("Full inclusion", "Inclusão total")),
            case(272, "You can stop minors from transitioning, knowing some will suffer more because of it. Do you stop it?", "Podes impedir a transição de menores, sabendo que alguns vão sofrer mais por isso. Impedes?", t("Stop it", "Impeço"), t("Allow it", "Não impeço")),
        )
    }
}
