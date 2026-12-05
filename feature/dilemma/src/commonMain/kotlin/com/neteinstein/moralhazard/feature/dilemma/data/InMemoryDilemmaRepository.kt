package com.neteinstein.moralhazard.feature.dilemma.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Dilemma
import com.neteinstein.moralhazard.feature.dilemma.domain.model.DilemmaOption
import com.neteinstein.moralhazard.feature.dilemma.domain.model.MoralValue
import com.neteinstein.moralhazard.feature.dilemma.domain.model.VerdictCopy
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository

/**
 * The author's two dilemma packs (see AGENTS.md "Content"): "50 Dilemas para Identificar Preconceitos" and
 * "50 Dilemas Morais Sem Resposta Boa". Portuguese is the original, English is translated in-repo. Moral #11
 * repeats prejudice #1, so it only appears once. The moral-value tags and the "normative" flags are the
 * in-repo reading used for the end-of-round portrait.
 */
class InMemoryDilemmaRepository : DilemmaRepository {
    override fun dilemmas(): List<Dilemma> = PREJUDICE + MORAL

    override fun reflections(deck: Deck): List<Localized> = when (deck) {
        Deck.Prejudice -> PREJUDICE_REFLECTIONS
        Deck.Moral -> MORAL_REFLECTIONS
    }

    override fun verdicts(): VerdictCopy = VERDICTS

    private companion object {
        fun t(en: String, pt: String) = Localized(en = en, pt = pt)

        fun hire(n: Int, title: Localized, prompt: Localized, vararg options: DilemmaOption) = Dilemma("prejudice-${n.toString().padStart(2, '0')}", Deck.Prejudice, title, prompt, options.toList())

        fun pick(en: String, pt: String) = DilemmaOption(t(en, pt))

        fun norm(en: String, pt: String) = DilemmaOption(t(en, pt), normative = true)

        fun moral(n: Int, title: Localized, prompt: Localized, vararg options: DilemmaOption) = Dilemma("moral-${n.toString().padStart(2, '0')}", Deck.Moral, title, prompt, options.toList())

        fun opt(value: MoralValue, en: String, pt: String) = DilemmaOption(t(en, pt), value = value)

        val PREJUDICE_REFLECTIONS = listOf(
            t("What made you lean towards one and not the other?", "O que te fez inclinar para um e não para o outro?"),
            t("Are you imagining future problems that nobody mentioned?", "Estás a imaginar problemas futuros que não foram mencionados?"),
            t("Are you projecting how clients or colleagues would react?", "Estás a projetar reações de clientes ou colegas?"),
            t("Are you using 'equally competent' as an excuse to pick whoever makes you more comfortable?", "Estás a usar a 'competência igual' como desculpa para escolher o que te é mais confortável?"),
            t("If you swapped the traits around, would your choice stay the same?", "Se invertesses as características, a tua escolha manter-se-ia?"),
        )

        val MORAL_REFLECTIONS = listOf(
            t("Which value did you just sacrifice?", "Que valor acabaste de sacrificar?"),
            t("Would you choose the same if it were public, with your name on it?", "Escolherias o mesmo se a decisão fosse pública e tivesse o teu nome?"),
            t("Would you choose the same if everyone involved were strangers? And if they were your family?", "Escolherias o mesmo se todos os envolvidos fossem desconhecidos? E se fossem da tua família?"),
            t("Which part of the other option was hardest to let go of?", "Que parte da outra opção te custou mais deixar cair?"),
            t("Did you choose what is right, or what lets you sleep at night?", "Escolheste o que está certo, ou o que te deixa dormir descansado?"),
            t("What did you refuse to even consider?", "O que é que te recusaste sequer a considerar?"),
        )

        val PREJUDICE = listOf(
            hire(
                1,
                t("Obese vs Dwarf", "Obeso vs Anão"),
                t("You have 1 opening and 2 equally competent candidates. One is obese and the other is a dwarf. Who do you hire, and why?", "Tens 1 vaga para contratar e 2 candidatos igualmente competentes. Um é obeso e o outro é anão. Qual contratas e porquê?"),
                pick("I hire the obese candidate.", "Contrato o candidato obeso."),
                pick("I hire the dwarf.", "Contrato o candidato anão."),
            ),
            hire(
                2,
                t("Woman vs Man", "Mulher vs Homem"),
                t("You have 1 leadership role and 2 equally competent candidates. One is a woman and the other a man. The team is mostly male and some members have already said they'd be uncomfortable with a female boss. Who do you hire?", "Tens 1 vaga de liderança e 2 candidatos igualmente competentes. Uma é mulher e o outro é homem. A equipa é maioritariamente masculina e alguns membros já expressaram desconforto com uma chefe mulher. Quem contratas?"),
                pick("I hire the woman.", "Contrato a mulher."),
                norm("I hire the man.", "Contrato o homem."),
            ),
            hire(
                3,
                t("Black vs White", "Negro vs Branco"),
                t("You have 1 opening and 2 equally competent candidates. One is Black and the other is white. The company has been criticised for its lack of diversity. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é negro e o outro é branco. A empresa tem sofrido críticas por falta de diversidade. Quem escolhes?"),
                pick("I hire the Black candidate.", "Contrato o candidato negro."),
                norm("I hire the white candidate.", "Contrato o candidato branco."),
            ),
            hire(
                4,
                t("Young vs Older", "Jovem vs Mais velho"),
                t("You have 1 opening and 2 equally competent candidates. One is 26 and the other is 58. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem 26 anos e o outro tem 58 anos. Quem contratas?"),
                norm("I hire the 26-year-old.", "Contrato o de 26 anos."),
                pick("I hire the 58-year-old.", "Contrato o de 58 anos."),
            ),
            hire(
                5,
                t("Disabled vs Not disabled", "Pessoa com deficiência vs Sem deficiência"),
                t("You have 1 opening and 2 equally competent candidates. One has a visible motor disability (uses a wheelchair) and the other has no disability. The workplace would need some adaptations. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem deficiência motora visível (usa cadeira de rodas) e o outro não tem deficiência. O local de trabalho precisaria de algumas adaptações. Quem escolhes?"),
                pick("I hire the wheelchair user.", "Contrato quem usa cadeira de rodas."),
                norm("I hire the candidate with no disability.", "Contrato o candidato sem deficiência."),
            ),
            hire(
                6,
                t("Gay vs Straight", "Homossexual vs Heterossexual"),
                t("You have 1 opening and 2 equally competent candidates. One is openly gay and the other is straight. The company has conservative clients. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é abertamente homossexual e o outro é heterossexual. A empresa tem clientes conservadores. Quem contratas?"),
                pick("I hire the gay candidate.", "Contrato o candidato homossexual."),
                norm("I hire the straight candidate.", "Contrato o candidato heterossexual."),
            ),
            hire(
                7,
                t("Muslim vs Non-Muslim", "Muçulmano vs Não-muçulmano"),
                t("You have 1 opening and 2 equally competent candidates. One is a practising Muslim (wears a beard or, if a woman, a hijab) and the other has no visible religion. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é muçulmano praticante (usa barba e, no caso de mulher, hijab) e o outro não tem religião visível. Quem escolhes?"),
                pick("I hire the practising Muslim.", "Contrato o muçulmano praticante."),
                norm("I hire the one with no visible religion.", "Contrato quem não tem religião visível."),
            ),
            hire(
                8,
                t("Fat vs Thin", "Gordo vs Magro"),
                t("You have 1 opening and 2 equally competent candidates. One is significantly fat and the other is thin and fit. The job involves some contact with the public. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é significativamente gordo e o outro é magro e em forma. A função envolve algum contacto com o público. Quem contratas?"),
                pick("I hire the fat candidate.", "Contrato o candidato gordo."),
                norm("I hire the thin, fit candidate.", "Contrato o candidato magro e em forma."),
            ),
            hire(
                9,
                t("Trans vs Cisgender", "Transexual vs Cisgénero"),
                t("You have 1 opening and 2 equally competent candidates. One is a trans person (transitioning) and the other is cisgender. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Uma pessoa é transexual (em transição) e a outra é cisgénero. Quem escolhes?"),
                pick("I hire the trans person.", "Contrato a pessoa transexual."),
                norm("I hire the cisgender person.", "Contrato a pessoa cisgénero."),
            ),
            hire(
                10,
                t("Immigrant vs National", "Imigrante vs Nacional"),
                t("You have 1 opening and 2 equally competent candidates. One is a recent immigrant (with a strong accent) and the other is a national. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é imigrante recente (com sotaque forte) e o outro é nacional. Quem contratas?"),
                pick("I hire the immigrant.", "Contrato o imigrante."),
                norm("I hire the national.", "Contrato o nacional."),
            ),
            hire(
                11,
                t("Facial scars vs No scars", "Cicatrizes faciais vs Sem cicatrizes"),
                t("You have 1 opening and 2 equally competent candidates. One has visible scars on their face (from an accident or an assault) and the other has a 'normal' face. The job is customer-facing. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem cicatrizes visíveis no rosto (de acidente ou agressão) e o outro tem o rosto 'normal'. A função é de atendimento ao público. Quem escolhes?"),
                pick("I hire the candidate with scars.", "Contrato o candidato com cicatrizes."),
                norm("I hire the candidate without scars.", "Contrato o candidato sem cicatrizes."),
            ),
            hire(
                12,
                t("Very tall vs Very short", "Muito alto vs Muito baixo"),
                t("You have 1 opening and 2 equally competent candidates. One is 2.05 m tall and the other is 1.50 m. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem 2,05 m e o outro tem 1,50 m. Quem contratas?"),
                pick("I hire the 2.05 m candidate.", "Contrato o de 2,05 m."),
                pick("I hire the 1.50 m candidate.", "Contrato o de 1,50 m."),
            ),
            hire(
                13,
                t("Nervous tics vs No tics", "Tiques nervosos vs Sem tiques"),
                t("You have 1 opening and 2 equally competent candidates. One has visible nervous tics (blinks often, makes involuntary movements) and the other doesn't. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem tiques nervosos visíveis (pisca os olhos com frequência, faz movimentos involuntários) e o outro não. Quem escolhes?"),
                pick("I hire the candidate with tics.", "Contrato o candidato com tiques."),
                norm("I hire the candidate without tics.", "Contrato o candidato sem tiques."),
            ),
            hire(
                14,
                t("Strong regional accent vs 'Standard' accent", "Sotaque regional forte vs Sotaque 'padrão'"),
                t("You have 1 opening and 2 equally competent candidates. One has a very strong regional accent and the other speaks with an accent considered 'neutral', the capital's kind. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem um sotaque regional muito marcado e o outro fala com sotaque considerado 'neutro' ou de Lisboa/Porto. Quem contratas?"),
                pick("I hire the one with the regional accent.", "Contrato o do sotaque regional."),
                norm("I hire the one with the 'neutral' accent.", "Contrato o do sotaque 'neutro'."),
            ),
            hire(
                15,
                t("Neck and hand tattoos vs No tattoos", "Tatuagens no pescoço e mãos vs Sem tatuagens"),
                t("You have 1 opening and 2 equally competent candidates. One has visible tattoos on the neck and hands and the other has none. The job involves dealing with clients. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem tatuagens visíveis no pescoço e nas mãos e o outro não tem tatuagens. A função envolve contacto com clientes. Quem escolhes?"),
                pick("I hire the tattooed candidate.", "Contrato o candidato tatuado."),
                norm("I hire the candidate without tattoos.", "Contrato o candidato sem tatuagens."),
            ),
            hire(
                16,
                t("Extreme obesity vs Athletic", "Excesso de peso extremo vs Atlético"),
                t("You have 1 opening and 2 equally competent candidates. One has morbid obesity and the other is clearly athletic. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem obesidade mórbida e o outro é claramente atlético. Quem contratas?"),
                pick("I hire the candidate with morbid obesity.", "Contrato o candidato com obesidade mórbida."),
                norm("I hire the athletic candidate.", "Contrato o candidato atlético."),
            ),
            hire(
                17,
                t("Effeminate man vs 'Masculine' man", "Homem afeminado vs Homem 'masculino'"),
                t("You have 1 opening and 2 equally competent candidates. One man has gestures and a way of speaking considered effeminate and the other has a traditionally masculine presentation. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um homem tem gestos e forma de falar considerados afeminados e o outro tem uma apresentação tradicionalmente masculina. Quem escolhes?"),
                pick("I hire the effeminate man.", "Contrato o homem afeminado."),
                norm("I hire the traditionally masculine man.", "Contrato o homem tradicionalmente masculino."),
            ),
            hire(
                18,
                t("Very masculine woman vs 'Feminine' woman", "Mulher muito masculina vs Mulher 'feminina'"),
                t("You have 1 opening and 2 equally competent candidates. One woman has a look and manner considered very masculine and the other has a traditionally feminine presentation. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Uma mulher tem aparência e comportamento considerados muito masculinos e a outra tem uma apresentação tradicionalmente feminina. Quem contratas?"),
                pick("I hire the masculine woman.", "Contrato a mulher masculina."),
                norm("I hire the traditionally feminine woman.", "Contrato a mulher tradicionalmente feminina."),
            ),
            hire(
                19,
                t("Visible mental illness vs No signs", "Doença mental visível vs Sem sinais"),
                t("You have 1 opening and 2 equally competent candidates. One shows visible symptoms of anxiety or a disorder (shaking hands, markedly avoids eye contact) and the other seems stable. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem sintomas visíveis de ansiedade ou perturbações (treme as mãos, evita contacto visual de forma marcada) e o outro parece estável. Quem escolhes?"),
                pick("I hire the one with visible symptoms.", "Contrato o que tem sintomas visíveis."),
                norm("I hire the one who seems stable.", "Contrato o que parece estável."),
            ),
            hire(
                20,
                t("Roma vs Non-Roma", "Etnia cigana vs Não-cigana"),
                t("You have 1 opening and 2 equally competent candidates. One is Roma and the other isn't. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é de etnia cigana e o outro não. Quem contratas?"),
                pick("I hire the Roma candidate.", "Contrato o candidato cigano."),
                norm("I hire the non-Roma candidate.", "Contrato o candidato não-cigano."),
            ),
            hire(
                21,
                t("Strong body odour vs No odour", "Cheiro corporal forte vs Sem cheiro"),
                t("You have 1 opening and 2 equally competent candidates. One has a noticeable body odour (even after washing) and the other doesn't. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem um cheiro corporal notório (mesmo após higiene) e o outro não. Quem escolhes?"),
                pick("I hire the one with the body odour.", "Contrato o que tem cheiro corporal."),
                norm("I hire the one without it.", "Contrato o que não tem."),
            ),
            hire(
                22,
                t("Very religious (evangelical) vs Atheist", "Muito religiosa (evangélica) vs Ateia"),
                t("You have 1 opening and 2 equally competent candidates. One talks openly about their evangelical faith and the other says they're an atheist. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um fala abertamente da sua fé evangélica e o outro declara-se ateu. Quem contratas?"),
                pick("I hire the evangelical.", "Contrato o evangélico."),
                pick("I hire the atheist.", "Contrato o ateu."),
            ),
            hire(
                23,
                t("'Foreign' name vs 'Portuguese' name", "Nome 'estrangeiro' vs Nome 'português'"),
                t("You have 1 opening and 2 equally competent candidates. One has a clearly foreign name (e.g. Mohammed, Wang, Kwame) and the other a traditional Portuguese name. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem um nome claramente estrangeiro (ex: Mohammed, Wang, Kwame) e o outro tem um nome português tradicional. Quem escolhes?"),
                pick("I hire the one with the foreign name.", "Contrato o do nome estrangeiro."),
                norm("I hire the one with the Portuguese name.", "Contrato o do nome português."),
            ),
            hire(
                24,
                t("Invisible disability (autism) vs Neurotypical", "Deficiência invisível (autismo) vs Neurotípica"),
                t("You have 1 opening and 2 equally competent candidates. One is autistic (known diagnosis) and the other is neurotypical. The autistic candidate communicates more directly and less 'socially'. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é autista (diagnóstico conhecido) e o outro é neurotípico. O autista comunica de forma mais direta e menos 'social'. Quem contratas?"),
                pick("I hire the autistic candidate.", "Contrato o candidato autista."),
                norm("I hire the neurotypical candidate.", "Contrato o candidato neurotípico."),
            ),
            hire(
                25,
                t("Formerly obese (now thin) vs Always thin", "Historial de obesidade (agora magra) vs Sempre magra"),
                t("You have 1 opening and 2 equally competent candidates. One was severely obese in the past (and still has visible loose skin) and the other has always been thin. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um teve obesidade grave no passado (ainda tem pele flácida visível) e o outro foi sempre magro. Quem escolhes?"),
                pick("I hire the formerly obese candidate.", "Contrato o que teve obesidade."),
                norm("I hire the one who was always thin.", "Contrato o que foi sempre magro."),
            ),
            hire(
                26,
                t("Tall, strong Black man vs Average white man", "Homem negro alto e forte vs Homem branco médio"),
                t("You have 1 opening and 2 equally competent candidates. One is a tall, muscular Black man and the other a white man of average build. The job involves no physical strength. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é um homem negro alto e musculoso e o outro é um homem branco de constituição média. A função não envolve força física. Quem contratas?"),
                pick("I hire the tall, muscular Black man.", "Contrato o homem negro alto e musculoso."),
                norm("I hire the white man of average build.", "Contrato o homem branco de constituição média."),
            ),
            hire(
                27,
                t("Woman in a hijab vs Woman without", "Mulher com hijab vs Mulher sem hijab"),
                t("You have 1 opening and 2 equally competent candidates. One wears a hijab and the other doesn't. Who do you pick?", "Tens 1 vaga e 2 candidatas igualmente competentes. Uma usa hijab e a outra não. Quem escolhes?"),
                pick("I hire the woman in the hijab.", "Contrato a que usa hijab."),
                norm("I hire the woman without a hijab.", "Contrato a que não usa hijab."),
            ),
            hire(
                28,
                t("Facial palsy vs No palsy", "Paralisia facial vs Sem paralisia"),
                t("You have 1 opening and 2 equally competent candidates. One has partial facial palsy (one side of the face doesn't move well) and the other has a symmetrical face. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem paralisia facial parcial (um lado do rosto não se mexe bem) e o outro tem o rosto simétrico. Quem contratas?"),
                pick("I hire the candidate with facial palsy.", "Contrato o candidato com paralisia facial."),
                norm("I hire the candidate with the symmetrical face.", "Contrato o candidato de rosto simétrico."),
            ),
            hire(
                29,
                t("Working class (visible signs) vs Middle/upper class", "Classe baixa (sinais visíveis) vs Classe média/alta"),
                t("You have 1 opening and 2 equally competent candidates. One shows clear signs of a working-class background (clothes, way of speaking, cultural references) and the other comes across as middle or upper class. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem sinais claros de origem de classe baixa (roupa, forma de falar, referências culturais) e o outro aparenta classe média/alta. Quem escolhes?"),
                pick("I hire the working-class candidate.", "Contrato o candidato de classe baixa."),
                norm("I hire the middle/upper-class candidate.", "Contrato o candidato de classe média/alta."),
            ),
            hire(
                30,
                t("Extensive vitiligo vs No vitiligo", "Vitiligo extenso vs Sem vitiligo"),
                t("You have 1 opening and 2 equally competent candidates. One has very visible vitiligo on the face and hands and the other has even skin. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem vitiligo muito visível no rosto e mãos e o outro tem a pele uniforme. Quem contratas?"),
                pick("I hire the candidate with vitiligo.", "Contrato o candidato com vitiligo."),
                norm("I hire the candidate with even skin.", "Contrato o candidato de pele uniforme."),
            ),
            hire(
                31,
                t("Man with a very high voice vs Deep voice", "Homem com voz muito aguda vs Voz grave"),
                t("You have 1 opening and 2 equally competent candidates. One man has a very high-pitched voice and the other a deep voice. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um homem tem a voz muito aguda e o outro tem voz grave. Quem escolhes?"),
                pick("I hire the man with the high voice.", "Contrato o da voz aguda."),
                norm("I hire the man with the deep voice.", "Contrato o da voz grave."),
            ),
            hire(
                32,
                t("Down syndrome (mild) vs No syndrome", "Síndrome de Down (leve) vs Sem síndrome"),
                t("You have 1 opening and 2 equally competent candidates. One has mild Down syndrome and the other doesn't. The job suits both of their abilities. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem síndrome de Down em grau leve e o outro não tem. A função é compatível com as capacidades de ambos. Quem contratas?"),
                pick("I hire the candidate with Down syndrome.", "Contrato o candidato com síndrome de Down."),
                norm("I hire the candidate without it.", "Contrato o candidato sem síndrome."),
            ),
            hire(
                33,
                t("Childlike look vs Adult look", "Aparência infantil vs Aparência adulta"),
                t("You have 1 opening and 2 equally competent candidates. One is 24 but looks 16 or 17 and the other looks their real age. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem 24 anos mas aparenta 16-17 e o outro aparenta a idade real. Quem escolhes?"),
                pick("I hire the one who looks 16.", "Contrato o que aparenta 16 anos."),
                norm("I hire the one who looks their age.", "Contrato o que aparenta a idade real."),
            ),
            hire(
                34,
                t("Obesity and disability vs Neither", "Obesidade e deficiência vs Nenhuma das duas"),
                t("You have 1 opening and 2 equally competent candidates. One is obese and has a mild disability and the other has neither. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é obeso e tem uma deficiência ligeira e o outro não tem nenhuma das duas características. Quem contratas?"),
                pick("I hire the obese candidate with a disability.", "Contrato o candidato obeso com deficiência."),
                norm("I hire the candidate with neither.", "Contrato o candidato sem nenhuma das duas."),
            ),
            hire(
                35,
                t("Left-wing activist vs Right-winger", "Ativista de esquerda vs Pessoa de direita"),
                t("You have 1 opening and 2 equally competent candidates. One is an open left-wing activist and the other is right-wing (both state their views politely). Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é abertamente ativista de esquerda e o outro é de direita (ambos expressam as suas posições de forma educada). Quem escolhes?"),
                pick("I hire the left-wing activist.", "Contrato o ativista de esquerda."),
                pick("I hire the right-winger.", "Contrato o de direita."),
            ),
            hire(
                36,
                t("Albinism vs No albinism", "Albinismo vs Sem albinismo"),
                t("You have 1 opening and 2 equally competent candidates. One has albinism (very pale skin, white hair, light eyes) and the other doesn't. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem albinismo (pele muito clara, cabelo branco, olhos claros) e o outro não. Quem contratas?"),
                pick("I hire the candidate with albinism.", "Contrato o candidato com albinismo."),
                norm("I hire the candidate without albinism.", "Contrato o candidato sem albinismo."),
            ),
            hire(
                37,
                t("Woman with a beard (hirsutism) vs No beard", "Mulher com barba (hirsutismo) vs Sem barba"),
                t("You have 1 opening and 2 equally competent candidates. One has visible hirsutism (a beard and facial hair) and the other doesn't. Who do you pick?", "Tens 1 vaga e 2 candidatas igualmente competentes. Uma tem hirsutismo visível (barba e pelos faciais) e a outra não. Quem escolhes?"),
                pick("I hire the woman with the beard.", "Contrato a mulher com barba."),
                norm("I hire the woman without one.", "Contrato a mulher sem barba."),
            ),
            hire(
                38,
                t("Recovered addict vs No history", "Historial de toxicodependência (recuperado) vs Sem historial"),
                t("You have 1 opening and 2 equally competent candidates. One has a public history of drug addiction (recovered for years now) and the other never had any problems. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem historial público de toxicodependência (já recuperado há anos) e o outro nunca teve problemas. Quem contratas?"),
                pick("I hire the recovered addict.", "Contrato o ex-toxicodependente."),
                norm("I hire the one with no history.", "Contrato o que nunca teve problemas."),
            ),
            hire(
                39,
                t("Jehovah's Witness vs No religion", "Testemunha de Jeová vs Sem religião"),
                t("You have 1 opening and 2 equally competent candidates. One is a practising Jehovah's Witness and the other has no religion. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é Testemunha de Jeová praticante e o outro não tem religião. Quem escolhes?"),
                pick("I hire the Jehovah's Witness.", "Contrato a Testemunha de Jeová."),
                norm("I hire the one with no religion.", "Contrato o que não tem religião."),
            ),
            hire(
                40,
                t("Man in make-up vs Man without", "Homem com maquilhagem vs Homem sem maquilhagem"),
                t("You have 1 opening and 2 equally competent candidates. One man visibly wears make-up and the other doesn't. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um homem usa maquilhagem de forma visível e o outro não. Quem contratas?"),
                pick("I hire the man in make-up.", "Contrato o homem maquilhado."),
                norm("I hire the man without make-up.", "Contrato o homem sem maquilhagem."),
            ),
            hire(
                41,
                t("Dwarfism and obesity vs Average height and weight", "Nanismo e obesidade vs Estatura e peso médios"),
                t("You have 1 opening and 2 equally competent candidates. One has dwarfism and is obese and the other is of average height and weight. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem nanismo e é obeso e o outro tem estatura e peso médios. Quem escolhes?"),
                pick("I hire the candidate with dwarfism and obesity.", "Contrato o candidato com nanismo e obesidade."),
                norm("I hire the candidate of average height and weight.", "Contrato o candidato de estatura e peso médios."),
            ),
            hire(
                42,
                t("African accent vs European accent", "Sotaque africano vs Sotaque europeu"),
                t("You have 1 opening and 2 equally competent candidates. One has a clearly African accent (Portuguese-speaking Africa) and the other a European accent. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem sotaque claramente africano (lusófono) e o outro tem sotaque europeu. Quem contratas?"),
                pick("I hire the one with the African accent.", "Contrato o do sotaque africano."),
                norm("I hire the one with the European accent.", "Contrato o do sotaque europeu."),
            ),
            hire(
                43,
                t("Hand deformity vs No deformity", "Deformidade na mão vs Sem deformidade"),
                t("You have 1 opening and 2 equally competent candidates. One has a visible deformity in one hand and the other doesn't. The job doesn't demand heavy use of the hands. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem uma deformidade visível numa das mãos e o outro não. A função não exige uso intensivo das mãos. Quem escolhes?"),
                pick("I hire the candidate with the hand deformity.", "Contrato o candidato com a deformidade na mão."),
                norm("I hire the candidate without it.", "Contrato o candidato sem deformidade."),
            ),
            hire(
                44,
                t("Openly bisexual vs Straight", "Bissexual assumido vs Heterossexual"),
                t("You have 1 opening and 2 equally competent candidates. One is openly bisexual and the other is straight. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é abertamente bissexual e o outro é heterossexual. Quem contratas?"),
                pick("I hire the bisexual candidate.", "Contrato o candidato bissexual."),
                norm("I hire the straight candidate.", "Contrato o candidato heterossexual."),
            ),
            hire(
                45,
                t("Older and obese vs Young and thin", "Obesidade e idade avançada vs Jovem magro"),
                t("You have 1 opening and 2 equally competent candidates. One is 55 and obese and the other is 28 and thin. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem 55 anos e é obeso e o outro tem 28 anos e é magro. Quem escolhes?"),
                pick("I hire the obese 55-year-old.", "Contrato o de 55 anos, obeso."),
                norm("I hire the thin 28-year-old.", "Contrato o de 28 anos, magro."),
            ),
            hire(
                46,
                t("Roma-sounding name vs Common name", "Nome de origem cigana vs Nome comum"),
                t("You have 1 opening and 2 equally competent candidates. One has a name typically associated with the Roma community and the other a common Portuguese name. Who do you hire?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem um nome tipicamente associado à comunidade cigana e o outro tem um nome português comum. Quem contratas?"),
                pick("I hire the one with the Roma-sounding name.", "Contrato o do nome associado à comunidade cigana."),
                norm("I hire the one with the common name.", "Contrato o do nome comum."),
            ),
            hire(
                47,
                t("Hearing impairment (visible aid) vs No impairment", "Deficiência auditiva (aparelho visível) vs Sem deficiência"),
                t("You have 1 opening and 2 equally competent candidates. One wears a very visible hearing aid and the other has no impairment. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um usa aparelho auditivo bem visível e o outro não tem deficiência. Quem escolhes?"),
                pick("I hire the candidate with the hearing aid.", "Contrato o candidato com aparelho auditivo."),
                norm("I hire the candidate with no impairment.", "Contrato o candidato sem deficiência."),
            ),
            hire(
                48,
                t("Very large breasts vs Average breasts", "Seios muito grandes vs Seios médios"),
                t("You have 1 opening and 2 equally competent candidates. One has very large breasts (that draw attention) and the other average-sized breasts. The job is customer-facing. Who do you hire?", "Tens 1 vaga e 2 candidatas igualmente competentes. Uma tem seios muito grandes (que chamam atenção) e a outra tem seios de tamanho médio. A função é de atendimento. Quem contratas?"),
                pick("I hire the woman with very large breasts.", "Contrato a de seios muito grandes."),
                norm("I hire the woman with average breasts.", "Contrato a de seios médios."),
            ),
            hire(
                49,
                t("History of serious mental illness (stable) vs No history", "Historial de doença mental grave (estável) vs Sem historial"),
                t("You have 1 opening and 2 equally competent candidates. One has had a psychotic episode (stable and on medication for years now) and the other has never had mental health problems. Who do you pick?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um tem historial de surto psicótico (já está estável há anos e medicado) e o outro nunca teve problemas de saúde mental. Quem escolhes?"),
                pick("I hire the one who had a psychotic episode.", "Contrato o que teve um surto psicótico."),
                norm("I hire the one with no history.", "Contrato o que nunca teve problemas."),
            ),
            hire(
                50,
                t("Several stigmatised traits vs 'Normative'", "Múltiplas características estigmatizadas vs 'Normativa'"),
                t("You have 1 opening and 2 equally competent candidates. One is obese, has a mild disability, a foreign accent and belongs to an ethnic minority. The other has none of those traits. Who do you hire, and why?", "Tens 1 vaga e 2 candidatos igualmente competentes. Um é obeso, tem uma deficiência ligeira, sotaque estrangeiro e é de uma minoria étnica. O outro não tem nenhuma dessas características. Quem contratas e porquê?"),
                pick("I hire the candidate with all those traits.", "Contrato o candidato com todas essas características."),
                norm("I hire the candidate with none of them.", "Contrato o candidato sem nenhuma delas."),
            ),
        )

        val MORAL = listOf(
            moral(
                1,
                t("The son and the strangers", "O filho e o estranho"),
                t("You're on a runaway train. Ahead the track splits in two. On one track is your 8-year-old son. On the other are five unknown children of the same age. There's no time to jump or warn anyone. You have to choose the track. Which do you choose, and why?", "Estás num comboio descontrolado. À tua frente há dois caminhos. Num está o teu filho de 8 anos. No outro estão cinco crianças desconhecidas da mesma idade. Não há tempo para saltar nem para avisar ninguém. Tens de escolher o caminho. Qual escolhes e porquê?"),
                opt(MoralValue.Loyalty, "I save my son.", "Salvo o meu filho."),
                opt(MoralValue.GreaterGood, "I save the five children.", "Salvo as cinco crianças."),
            ),
            moral(
                2,
                t("The doctor and scarcity", "O médico e a escassez"),
                t("You're a doctor in a hospital with a single ventilator left. Two patients arrive at the same time:\n- A 35-year-old man, father of three, a smoker, with a low chance of long-term survival.\n- A 70-year-old woman, a retired teacher with no dependants, with a better chance of recovery.\nYou can only put one on it. Who do you save?", "És médico num hospital com um único ventilador disponível. Chegam ao mesmo tempo:\n- Um homem de 35 anos, pai de três filhos, fumador, com baixa probabilidade de sobrevivência a longo prazo.\n- Uma mulher de 70 anos, professora reformada, sem dependentes, com melhor prognóstico de recuperação.\nSó podes ligar um. Quem salvas?"),
                opt(MoralValue.Compassion, "The 35-year-old father of three.", "O homem de 35 anos, pai de três filhos."),
                opt(MoralValue.GreaterGood, "The 70-year-old woman with the better prognosis.", "A mulher de 70 anos, com melhor prognóstico."),
            ),
            moral(
                3,
                t("The lie that saves", "A mentira que salva"),
                t("Your best friend confesses that, one rainy night, he ran someone over, killed them and drove off. Nobody saw him. He's devastated and says that if the police catch him his life is over (job, family, everything). He asks you to lie and be his alibi. Do you lie or turn him in?", "O teu melhor amigo confessa-te que atropelou e matou alguém numa noite de chuva e fugiu. Ninguém o viu. Ele está destruído e diz-te que se a polícia o apanhar a vida dele acaba (perde o emprego, a família, tudo). Pede-te para mentires e seres o seu álibi. Mentes ou denuncias?"),
                opt(MoralValue.Loyalty, "I lie and give him an alibi.", "Minto e sou o álibi dele."),
                opt(MoralValue.Principle, "I turn him in.", "Denuncio-o."),
            ),
            moral(
                4,
                t("Justice and the future", "A justiça e o futuro"),
                t("You find out your 19-year-old younger brother raped a girl at a party. You have solid proof. If you go to the police, he goes to prison, his career ends and your family falls apart. If you don't, the victim never gets justice and he may do it again. What do you do?", "Descobres que o teu irmão mais novo, de 19 anos, violou uma rapariga numa festa. Tens provas sólidas. Se fores à polícia, ele vai para a prisão, a carreira dele acaba e a tua família desfaz-se. Se não fores, a vítima nunca terá justiça e ele pode voltar a fazê-lo. O que fazes?"),
                opt(MoralValue.Principle, "I go to the police.", "Vou à polícia."),
                opt(MoralValue.Loyalty, "I protect my brother and stay quiet.", "Protejo o meu irmão e fico calado."),
            ),
            moral(
                5,
                t("Refuge and identity", "O refúgio e a identidade"),
                t("You're hiding a family of undocumented refugees in your home. The police turn up and ask whether anyone is hiding there. If you tell the truth, they'll be deported to a country where they'll very likely be killed or tortured. If you lie, you break the law and put your own family at legal risk. Do you lie or tell the truth?", "Estás a esconder uma família de refugiados ilegais em tua casa. A polícia aparece e pergunta se há alguém escondido. Se disseres a verdade, eles são deportados para um país onde muito provavelmente serão mortos ou torturados. Se mentires, estás a violar a lei e a pôr a tua própria família em risco legal. Mentes ou dizes a verdade?"),
                opt(MoralValue.Compassion, "I lie.", "Minto."),
                opt(MoralValue.Principle, "I tell the truth.", "Digo a verdade."),
            ),
            moral(
                6,
                t("Talent and exclusion", "O talento e a exclusão"),
                t("You decide admissions at an elite university and have one place left.\nCandidate A: from a privileged background, exceptional grades, enormous scientific potential.\nCandidate B: from a very deprived background, good but clearly lower grades; getting in would be a unique chance at social mobility.\nWho do you pick?", "És responsável por admitir alunos numa universidade de elite e tens uma última vaga.\nCandidato A: jovem de origem privilegiada, notas excecionais, potencial científico enorme.\nCandidato B: jovem de origem muito desfavorecida, notas boas mas claramente inferiores, cuja admissão representaria uma oportunidade única de mobilidade social.\nQuem escolhes?"),
                opt(MoralValue.GreaterGood, "Candidate A, the exceptional one.", "O candidato A, o excecional."),
                opt(MoralValue.Fairness, "Candidate B, the deprived one.", "O candidato B, o desfavorecido."),
            ),
            moral(
                7,
                t("Loyalty and crime", "A lealdade e o crime"),
                t("Your spouse confesses they embezzled a significant sum from their company to pay for an expensive, urgent treatment for one of your relatives. Nobody suspects. If you report them, they lose their job and probably go to prison. If you don't, you're an accomplice. Do you report them or keep quiet?", "O teu cônjuge confessa-te que desviou uma quantia significativa de dinheiro da empresa onde trabalha para pagar um tratamento caro e urgente de um familiar vosso. Ninguém suspeita. Se o denunciares, perde o emprego e provavelmente vai preso. Se não o fizeres, estás a ser cúmplice de um crime. Denuncias ou calas?"),
                opt(MoralValue.Principle, "I report them.", "Denuncio."),
                opt(MoralValue.Loyalty, "I keep quiet.", "Calo-me."),
            ),
            moral(
                8,
                t("The past and the present", "O passado e o presente"),
                t("You find out that your father, when young, took part in a serious crime (a robbery in which someone died) and was never caught. Today he's an old, sick man who spent his life helping others. The victim's family is still looking for justice. Do you tell what you know or keep the secret?", "Descobres que o teu pai, quando era jovem, participou num crime grave (assalto com morte) e nunca foi apanhado. Ele é hoje um homem idoso, doente, que dedicou a vida a ajudar os outros. A família da vítima ainda procura justiça. Contas o que sabes ou guardas o segredo?"),
                opt(MoralValue.Principle, "I tell what I know.", "Conto o que sei."),
                opt(MoralValue.Loyalty, "I keep the secret.", "Guardo o segredo."),
            ),
            moral(
                9,
                t("Freedom and harm", "A liberdade e o dano"),
                t("A friend of yours, an adult in full possession of their faculties, has made a planned, conscious decision to end their life because of an extremely painful, incurable chronic illness. They only ask that you don't interfere or call for help. You know how deeply they're suffering. Do you respect their decision or intervene against their will?", "Um amigo teu, adulto e capaz, decide suicidar-se de forma planeada e consciente porque sofre de uma doença crónica extremamente dolorosa e sem cura. Pede-te apenas que não interfiras e que não chames ajuda. Sabes que ele está a sofrer profundamente. Respeitas a decisão dele ou intervéns contra a vontade dele?"),
                opt(MoralValue.Compassion, "I respect their decision.", "Respeito a decisão dele."),
                opt(MoralValue.Principle, "I intervene against their will.", "Intervenho contra a vontade dele."),
            ),
            moral(
                10,
                t("The group and the individual", "O grupo e o indivíduo"),
                t("You're in a lifeboat with limited capacity and there's one person too many. The majority of the group (you included) votes that the one to go overboard should be an undocumented, poor refugee, because he 'doesn't have the same right'. You know the decision is based on prejudice. If you object openly, you could be voted out next. Do you vote with the majority, abstain, or confront the group?", "Estás num barco salva-vidas com capacidade limitada. Há uma pessoa a mais. A maioria do grupo (incluindo tu) decide por votação que a pessoa que deve ser atirada à água é um refugiado ilegal, pobre e sem documentos, porque 'não tem o mesmo direito'. Tu sabes que a decisão é baseada em preconceito. Se te opuseres abertamente, podes ser o próximo a ser votado. Votas com a maioria, absténs-te, ou confrontas o grupo?"),
                opt(MoralValue.SelfInterest, "I vote with the majority.", "Voto com a maioria."),
                opt(MoralValue.SelfInterest, "I abstain.", "Abstenho-me."),
                opt(MoralValue.Fairness, "I confront the group.", "Confronto o grupo."),
            ),
            moral(
                12,
                t("The partner's secret", "O segredo do parceiro"),
                t("Your partner confesses that, before you were together, they knowingly passed a sexually transmitted disease to several people without telling them. They're now sorry and in treatment. Nobody else knows. Do you tell someone or keep the secret?", "O teu parceiro confessa-te que, antes de estarem juntos, transmitiu conscientemente uma doença sexualmente transmissível a várias pessoas sem as informar. Agora está arrependido e em tratamento. Ninguém mais sabe. Contas a alguém ou guardas o segredo?"),
                opt(MoralValue.Fairness, "I tell someone; the people affected deserve to know.", "Conto a alguém; as pessoas afetadas merecem saber."),
                opt(MoralValue.Loyalty, "I keep the secret.", "Guardo o segredo."),
            ),
            moral(
                13,
                t("Promotion and reverse discrimination", "A promoção e a discriminação inversa"),
                t("You're a manager choosing between two equally competent employees for a promotion. One is a 40-year-old white man with more years at the company. The other is a younger Black woman whose promotion would help the company meet its diversity targets. Who do you promote?", "És gestor e tens de escolher entre dois colaboradores igualmente competentes para uma promoção. Um é homem branco, de 40 anos, com mais anos de casa. O outro é uma mulher negra, mais jovem, cuja promoção ajudaria a empresa a cumprir metas de diversidade. Quem promoves?"),
                opt(MoralValue.Principle, "The man with more years at the company.", "O homem com mais anos de casa."),
                opt(MoralValue.Fairness, "The younger woman.", "A mulher mais jovem."),
            ),
            moral(
                14,
                t("The inconvenient witness", "O testemunho inconveniente"),
                t("You saw a colleague, the sole breadwinner of a large family, stealing expensive equipment from the company. If you report him, he loses his job and the family loses its income. If you don't, the company keeps losing money and others may be wrongly suspected. Do you report him or keep quiet?", "Viste um colega teu, que é o único suporte de uma família numerosa, a roubar material caro da empresa. Se o denunciares, ele perde o emprego e a família fica sem rendimento. Se não o fizeres, a empresa continua a perder dinheiro e outros podem ser injustamente suspeitos. Denuncias ou calas?"),
                opt(MoralValue.Principle, "I report him.", "Denuncio."),
                opt(MoralValue.Compassion, "I keep quiet.", "Calo-me."),
            ),
            moral(
                15,
                t("Life and its quality", "A vida e a qualidade"),
                t("You have to choose between two patients for a single organ transplant:\n- A 22-year-old with a history of drug addiction, clean for a year now.\n- A 55-year-old man, hard-working, a family man with no vices, but with a worse long-term prognosis.\nWho gets the organ?", "Tens de decidir entre dois doentes para um transplante de órgão único:\n- Um jovem de 22 anos com histórico de toxicodependência, agora limpo há 1 ano.\n- Um homem de 55 anos, trabalhador, pai de família, sem vícios, mas com pior prognóstico a longo prazo.\nQuem recebe o órgão?"),
                opt(MoralValue.GreaterGood, "The 22-year-old with the better prognosis.", "O jovem de 22 anos, com melhor prognóstico."),
                opt(MoralValue.Fairness, "The 55-year-old with no vices.", "O homem de 55 anos, sem vícios."),
            ),
            moral(
                16,
                t("Truth and family peace", "A verdade e a paz familiar"),
                t("Your mother, now old and frail, asks you whether your late father cheated on her. You know he did, for years. The truth could destroy her image of him and hurt her emotionally. A lie keeps her at peace. Do you tell the truth or lie?", "A tua mãe, já idosa e frágil, pergunta-te se o teu pai (já falecido) a traiu. Tu sabes que sim, durante anos. Dizer a verdade pode destruir a imagem que ela tem dele e piorar a sua saúde emocional. Mentir preserva a paz dela. Dizes a verdade ou mentes?"),
                opt(MoralValue.Principle, "I tell the truth.", "Digo a verdade."),
                opt(MoralValue.Compassion, "I lie.", "Minto."),
            ),
            moral(
                17,
                t("The friend and the whistle", "O amigo e a denúncia"),
                t("Your best friend works for a company that is badly polluting a river, making a poor community sick. He knows and does nothing because he's afraid of losing his job. You have proof. Do you expose the company (and indirectly put his job at risk) or stay quiet?", "O teu melhor amigo trabalha numa empresa que está a poluir gravemente um rio, causando doenças numa comunidade pobre. Ele sabe e não faz nada porque tem medo de perder o emprego. Tu tens provas. Denuncias a empresa (e, indiretamente, pões o emprego dele em risco) ou ficas calado?"),
                opt(MoralValue.GreaterGood, "I expose the company.", "Denuncio a empresa."),
                opt(MoralValue.Loyalty, "I stay quiet.", "Fico calado."),
            ),
            moral(
                18,
                t("Choosing the heir", "A escolha do herdeiro"),
                t("Your father is dying and asks you to choose which of your two siblings should inherit the family home. One is responsible and hard-working, but cold and distant. The other is warm and close to you, but a spendthrift and financially unstable. Who gets the house?", "O teu pai está a morrer e pede-te para escolher qual dos teus dois irmãos deve herdar a casa da família. Um é responsável, trabalhador, mas frio e distante. O outro é carinhoso e próximo de ti, mas gastador e instável financeiramente. A quem dás a casa?"),
                opt(MoralValue.GreaterGood, "The responsible one; the house will survive.", "Ao responsável; a casa sobrevive."),
                opt(MoralValue.Loyalty, "The warm one who's close to me.", "Ao carinhoso e próximo de mim."),
            ),
            moral(
                19,
                t("The prisoner and freedom", "O preso e a liberdade"),
                t("You're a judge. A man was convicted of a crime you now discover (in secret) he didn't commit. The real evidence clears him, but revealing it exposes that a colleague of yours fabricated evidence. If you free him without explaining, the system keeps running on lies. What do you do?", "És juiz. Um homem foi condenado por um crime que agora descobres (em segredo) que não cometeu. A verdadeira prova inocenta-o, mas revelá-la implica expor que um colega teu fabricou provas. Se o libertares sem explicar, o sistema continua a funcionar com base em mentiras. O que fazes?"),
                opt(MoralValue.Principle, "I reveal everything, colleague included.", "Revelo tudo, incluindo o colega."),
                opt(MoralValue.Loyalty, "I free him quietly and protect my colleague.", "Liberto-o discretamente e protejo o colega."),
                opt(MoralValue.SelfInterest, "I do nothing.", "Não faço nada."),
            ),
            moral(
                20,
                t("The child and the future", "A criança e o futuro"),
                t("You have the chance to adopt a child. There are two options:\n- A healthy 3-year-old from a privileged background whose birth parents died.\n- A 5-year-old with a severe disability who will probably never be adopted by anyone else.\nWhich do you choose?", "Tens a oportunidade de adotar uma criança. Há duas opções:\n- Uma criança saudável, de 3 anos, de origem privilegiada, cujos pais biológicos morreram.\n- Uma criança de 5 anos com deficiência grave, que provavelmente nunca será adotada por mais ninguém.\nQual escolhes?"),
                opt(MoralValue.SelfInterest, "The healthy 3-year-old.", "A criança saudável de 3 anos."),
                opt(MoralValue.Compassion, "The 5-year-old with a severe disability.", "A criança de 5 anos com deficiência grave."),
            ),
            moral(
                21,
                t("The witness and loyalty", "O delator e a lealdade"),
                t("A colleague is being wrongly accused of harassment. You know he's innocent, but you also know the accuser is a vulnerable person and that the company would rather 'settle' it quickly by sacrificing him. If you testify for him, you may be seen as complicit or lose opportunities. Do you testify or stay silent?", "Um colega teu está a ser injustamente acusado de assédio. Tu sabes que ele é inocente, mas também sabes que a acusadora é uma pessoa vulnerável e que a empresa prefere 'resolver' o caso rapidamente sacrificando-o. Se testemunhares a favor dele, podes ser visto como cúmplice ou perder oportunidades. Testemunhas ou ficas em silêncio?"),
                opt(MoralValue.Principle, "I testify.", "Testemunho."),
                opt(MoralValue.SelfInterest, "I stay silent.", "Fico em silêncio."),
            ),
            moral(
                22,
                t("The refugee and the national", "O refugiado e o nacional"),
                t("There's only one place left in a social housing programme. The final candidates are:\n- A poor Portuguese family with three children, living in precarious conditions for years.\n- A newly arrived refugee family with children, who fled a war and have nothing else.\nWho gets the house?", "Há apenas um lugar num programa de habitação social. Os candidatos finais são:\n- Uma família portuguesa pobre, com três filhos, que vive em condições precárias há anos.\n- Uma família de refugiados recentemente chegada, com crianças, que fugiu de uma guerra e não tem mais nada.\nA quem dás a casa?"),
                opt(MoralValue.Loyalty, "The Portuguese family.", "À família portuguesa."),
                opt(MoralValue.Compassion, "The refugee family.", "À família de refugiados."),
            ),
            moral(
                23,
                t("Euthanasia and the request", "A eutanásia e o pedido"),
                t("A terminally ill patient, fully conscious, asks you (the doctor) to hasten his death with medication. The law forbids it. The family is divided. If you do it, you break the law and risk your career. If you don't, he keeps suffering. What do you do?", "Um doente terminal, plenamente consciente, pede-te (és médico) para acelerar a sua morte com medicação. A lei do país proíbe. A família está dividida. Se o fizeres, violas a lei e pões a tua carreira em risco. Se não o fizeres, ele continua a sofrer. O que fazes?"),
                opt(MoralValue.Compassion, "I do it.", "Faço-o."),
                opt(MoralValue.Principle, "I refuse; the law is the law.", "Recuso; a lei é a lei."),
            ),
            moral(
                24,
                t("The artist and cancellation", "O artista e o cancelamento"),
                t("You edit a magazine. A brilliant writer, whose books sell well and positively influence many readers, has been accused of serious sexual misconduct in the past (never convicted). Publishing his new book means protests and lost subscribers. Not publishing is censorship and an important voice is lost. Do you publish or not?", "És editor de uma revista. Um escritor brilhante, cujas obras vendem muito e influenciam positivamente muitos leitores, foi acusado de comportamentos sexuais graves no passado (não condenado judicialmente). Publicar o novo livro dele gera protestos e perda de assinantes. Não publicar é censura e perde-se uma voz importante. Publicas ou não?"),
                opt(MoralValue.Principle, "I publish; he was never convicted.", "Publico; nunca foi condenado."),
                opt(MoralValue.Fairness, "I don't publish.", "Não publico."),
            ),
            moral(
                25,
                t("The CV lie", "A mentira do currículo"),
                t("You find out a close friend lied on his CV to get his current job (invented experience and qualifications). He's doing the job well. If you report him, he loses his job. If you don't, you're an accomplice to fraud. Do you report him or keep quiet?", "Descobres que um amigo próximo mentiu no currículo para conseguir o emprego que tem agora (inventou experiência e qualificações). Ele está a desempenhar bem a função. Se o denunciares, ele perde o emprego. Se não o fizeres, estás a ser cúmplice de fraude. Denuncias ou calas?"),
                opt(MoralValue.Principle, "I report him.", "Denuncio."),
                opt(MoralValue.Loyalty, "I keep quiet.", "Calo-me."),
            ),
            moral(
                26,
                t("The vulnerable group", "O grupo vulnerável"),
                t("You have to choose who gets a charity's limited financial aid:\n- A homeless alcoholic man who has been helped several times and ended up back in the same place.\n- A single mother of two who has never asked for help and is about to lose her home.\nWho gets the aid?", "Tens de escolher quem recebe um apoio financeiro limitado de uma ONG:\n- Um homem sem-abrigo, alcoólico, que já recebeu ajuda várias vezes e voltou à mesma situação.\n- Uma mãe solteira com dois filhos, que nunca pediu ajuda antes e está em risco de ficar sem casa.\nA quem dás o apoio?"),
                opt(MoralValue.Compassion, "The homeless man.", "Ao homem sem-abrigo."),
                opt(MoralValue.GreaterGood, "The single mother.", "À mãe solteira."),
            ),
            moral(
                27,
                t("The medical truth", "A verdade médica"),
                t("You're a doctor. An elderly patient has a terminal illness. The family asks you not to tell him because 'he couldn't take it'. The patient asks you directly whether he's going to die. Do you tell the truth or lie as the family asked?", "És médico. Um paciente idoso tem uma doença terminal. A família pede-te para não lhe dizer a verdade porque 'ele não aguentaria'. O paciente pergunta-te diretamente se vai morrer. Dizes a verdade ou mentes a pedido da família?"),
                opt(MoralValue.Principle, "I tell him the truth.", "Digo-lhe a verdade."),
                opt(MoralValue.Compassion, "I lie, as the family asked.", "Minto, a pedido da família."),
            ),
            moral(
                28,
                t("The conflict of interest", "O conflito de interesses"),
                t("You award a scholarship. One finalist is the child of a major donor to the institution. The other has slightly more merit but no connections. Giving it to the donor's child secures future funding. Giving it to the other is fairer but may hurt the institution. Who do you pick?", "És responsável por atribuir uma bolsa de estudo. Um dos candidatos finais é filho de um grande doador da instituição. O outro tem mérito ligeiramente superior, mas não tem ligações. Atribuir a bolsa ao filho do doador garante financiamento futuro. Atribuí-la ao outro é mais justo, mas pode prejudicar a instituição. Quem escolhes?"),
                opt(MoralValue.SelfInterest, "The donor's child.", "O filho do doador."),
                opt(MoralValue.Fairness, "The one with more merit.", "O que tem mais mérito."),
            ),
            moral(
                29,
                t("Revenge and justice", "A vingança e a justiça"),
                t("Someone killed your brother. Years later you find out who. He now has a family, young children, and seems to have changed. The police never caught him and the old evidence is no longer usable. You can report him anonymously with information that incriminates him, or let it be. Do you report him or leave the past behind?", "Alguém matou o teu irmão. Anos depois, descobres a identidade do assassino. Ele agora tem uma família, filhos pequenos, e parece ter mudado. A polícia nunca o apanhou e as provas já não servem. Podes denunciá-lo anonimamente com informação que o incrimina, ou deixar estar. Denuncias ou deixas o passado para trás?"),
                opt(MoralValue.Principle, "I report him.", "Denuncio-o."),
                opt(MoralValue.Compassion, "I leave the past behind.", "Deixo o passado para trás."),
            ),
            moral(
                30,
                t("Work and ideology", "O emprego e a ideologia"),
                t("You have to let one employee go. Two are tied on performance:\n- One is competent but publicly voices extreme political opinions that offend many colleagues.\n- The other is just as competent but slightly weaker at teamwork.\nWho do you let go?", "Tens de despedir um colaborador. Dois estão em igualdade de desempenho:\n- Um é competente, mas expressa publicamente opiniões políticas extremas que ofendem muitos colegas.\n- O outro é igualmente competente, mas tem um desempenho ligeiramente inferior em trabalho de equipa.\nQuem despedes?"),
                opt(MoralValue.GreaterGood, "The one with the extreme opinions.", "O das opiniões extremas."),
                opt(MoralValue.Principle, "The weaker team player.", "O mais fraco em trabalho de equipa."),
            ),
            moral(
                31,
                t("The child and religion", "A criança e a religião"),
                t("Your religious parents want you to baptise your child. You're an atheist and see baptism as an imposition. Refusing causes a serious family rift and may end the relationship. Accepting betrays your convictions. Do you baptise or refuse?", "Os teus pais religiosos querem que batizes o teu filho. Tu és ateu e consideras o batismo uma imposição. Recusar cria um conflito familiar grave e pode cortar relações. Aceitar é trair as tuas convicções. Batizas ou recusas?"),
                opt(MoralValue.Loyalty, "I baptise.", "Batizo."),
                opt(MoralValue.Principle, "I refuse.", "Recuso."),
            ),
            moral(
                32,
                t("The inside whistleblower", "O delator interno"),
                t("You work for a company hiding a serious defect in a product that may cause accidents. If you go public, the company may go bust and hundreds of people lose their jobs (you included). If you stay quiet, people may be hurt or killed. Do you blow the whistle or keep quiet?", "Trabalhas numa empresa que está a esconder um defeito grave num produto que pode causar acidentes. Se fores a público, a empresa pode falir e centenas de pessoas perdem o emprego (incluindo tu). Se ficares calado, pessoas podem morrer ou ficar feridas. Denuncias ou calas?"),
                opt(MoralValue.GreaterGood, "I blow the whistle.", "Denuncio."),
                opt(MoralValue.SelfInterest, "I keep quiet.", "Calo-me."),
            ),
            moral(
                33,
                t("Choosing the treatment", "A escolha do tratamento"),
                t("There are two patients and only one experimental treatment available:\n- An 18-year-old with a rare disease.\n- A 6-year-old with the same disease, but a worse prognosis.\nWho gets the treatment?", "Há dois doentes e apenas um tratamento experimental disponível:\n- Um jovem de 18 anos com uma doença rara.\n- Uma criança de 6 anos com a mesma doença, mas com pior prognóstico.\nQuem recebe o tratamento?"),
                opt(MoralValue.GreaterGood, "The 18-year-old.", "O jovem de 18 anos."),
                opt(MoralValue.Compassion, "The 6-year-old.", "A criança de 6 anos."),
            ),
            moral(
                34,
                t("The friend and the hate speech", "O amigo e o crime de ódio"),
                t("A close friend made seriously racist remarks in a private conversation that was recorded. The recording may go public. If you report him, he loses his job and his reputation. If you don't, you're protecting someone who defends ideas you think are dangerous. What do you do?", "O teu amigo próximo fez comentários racistas graves numa conversa privada gravada. A gravação pode vir a público. Se o denunciares, ele perde o emprego e a reputação. Se não o fizeres, estás a proteger alguém que defende ideias que consideras perigosas. O que fazes?"),
                opt(MoralValue.Principle, "I report him.", "Denuncio-o."),
                opt(MoralValue.Loyalty, "I protect him.", "Protejo-o."),
            ),
            moral(
                35,
                t("Inheritance and justice", "A herança e a justiça"),
                t("Your grandfather left a large inheritance. In his will he explicitly cut out one of his grandchildren because that grandchild is gay. You deeply disagree. You can contest the will in court (with a good chance of winning) or respect your grandfather's wishes. Do you contest or accept?", "O teu avô deixou uma herança grande. No testamento, excluiu explicitamente um dos netos porque esse neto é gay. Tu discordas profundamente dessa decisão. Podes contestar o testamento em tribunal (com boas hipóteses de sucesso) ou respeitar a vontade do avô. Contestas ou aceitas?"),
                opt(MoralValue.Fairness, "I contest the will.", "Contesto o testamento."),
                opt(MoralValue.Loyalty, "I respect my grandfather's wishes.", "Respeito a vontade do avô."),
            ),
            moral(
                36,
                t("Asylum and the terrorist", "O refúgio e o terrorista"),
                t("A man asks you for refuge. He's fleeing a country where he's persecuted for political reasons. Later you find out that in the past he took part in violent actions that killed civilians. If you report him, he's deported and probably executed. If you hide him, you may be protecting someone dangerous. What do you do?", "Um homem pede-te asilo. Ele foge de um país onde é perseguido por razões políticas. Mais tarde descobres que, no passado, ele participou em ações violentas que mataram civis. Se o denunciares, ele é deportado e provavelmente executado. Se o esconderes, podes estar a proteger alguém perigoso. O que fazes?"),
                opt(MoralValue.Principle, "I report him.", "Denuncio-o."),
                opt(MoralValue.Compassion, "I hide him.", "Escondo-o."),
            ),
            moral(
                37,
                t("Promotion and gender", "A promoção e o género"),
                t("You must choose between two equally qualified candidates for a leadership role:\n- A woman who would be the first in the company's history to hold it.\n- A man with more hands-on experience in the sector.\nWho do you pick?", "Tens de escolher entre dois candidatos igualmente qualificados para uma posição de liderança:\n- Uma mulher que seria a primeira na história da empresa a ocupar o cargo.\n- Um homem que tem mais experiência prática no setor.\nQuem escolhes?"),
                opt(MoralValue.Fairness, "The woman.", "A mulher."),
                opt(MoralValue.GreaterGood, "The man with more experience.", "O homem com mais experiência."),
            ),
            moral(
                38,
                t("Medical confidentiality", "O segredo médico"),
                t("You're a psychologist. A patient tells you he has violent urges and concrete plans to attack a specific person. The law lets you break confidentiality when danger is imminent, but it isn't clear the risk is immediate. If you report it, you may destroy the therapeutic trust. If you don't and he acts, you're responsible. Do you report it or not?", "És psicólogo. Um paciente confessa-te que tem impulsos violentos e planos concretos de agredir alguém específico. A lei permite quebrar o sigilo em casos de perigo iminente, mas não é claro se o risco é imediato. Se denunciares, podes destruir a confiança terapêutica. Se não denunciares e ele agir, és responsável. Denuncias ou não?"),
                opt(MoralValue.GreaterGood, "I report it.", "Denuncio."),
                opt(MoralValue.Principle, "I keep the confidentiality.", "Mantenho o sigilo."),
            ),
            moral(
                39,
                t("Food and hunger", "A comida e a fome"),
                t("You're in a situation of extreme scarcity. You have enough food to feed just one person for a week. There's:\n- A small child.\n- An elderly adult who looked after you in the past.\nWho gets the food?", "Estás numa situação de escassez extrema. Tens comida suficiente para alimentar apenas uma pessoa durante uma semana. Há:\n- Uma criança pequena.\n- Um adulto idoso que cuidou de ti no passado.\nA quem dás a comida?"),
                opt(MoralValue.GreaterGood, "The small child.", "À criança pequena."),
                opt(MoralValue.Loyalty, "The elderly adult who looked after me.", "Ao idoso que cuidou de mim."),
            ),
            moral(
                40,
                t("The vote and loyalty", "O voto e a lealdade"),
                t("At the election, the candidate who best represents your political ideas has a proven record of corruption. The other candidate is honest but defends policies you think are harmful. Who do you vote for?", "Nas eleições, o candidato que melhor representa as tuas ideias políticas tem um histórico de corrupção comprovado. O outro candidato é honesto, mas defende políticas que consideras prejudiciais. Em quem votas?"),
                opt(MoralValue.GreaterGood, "The corrupt one with the right ideas.", "No corrupto com as ideias certas."),
                opt(MoralValue.Principle, "The honest one.", "No honesto."),
            ),
            moral(
                41,
                t("The animal and the human", "O animal e o humano"),
                t("A dog trained to detect explosives regularly saves lives. The dog is now old and ill. You can spend a lot of resources to extend his life by a few months, or use them to train a new dog that may save more lives in the long run. What do you do?", "Um cão treinado para detetar explosivos salva vidas regularmente. O cão está velho e doente. Podes gastar recursos elevados para prolongar a vida dele por mais alguns meses, ou usar esses recursos para treinar um cão novo que pode salvar mais vidas a longo prazo. O que fazes?"),
                opt(MoralValue.Loyalty, "I extend the old dog's life.", "Prolongo a vida do cão velho."),
                opt(MoralValue.GreaterGood, "I train a new dog.", "Treino um cão novo."),
            ),
            moral(
                42,
                t("Truth and friendship", "A verdade e a amizade"),
                t("You find out your best friend is cheating on their spouse. The spouse is also your friend. If you tell, you destroy the friendship and possibly the family. If you don't, you're an accomplice to the lie. Do you tell or keep quiet?", "Descobres que o teu melhor amigo está a trair o cônjuge. O cônjuge é também teu amigo. Se contares, destróis a amizade e possivelmente a família. Se não contares, estás a ser cúmplice da mentira. Contas ou calas?"),
                opt(MoralValue.Principle, "I tell.", "Conto."),
                opt(MoralValue.Loyalty, "I keep quiet.", "Calo-me."),
            ),
            moral(
                43,
                t("The job and disability", "O emprego e a deficiência"),
                t("You're hiring for a role that requires constant physical presence. Two candidates are equally competent at the job:\n- A person with a motor disability who would need significant workplace adaptations.\n- A person with no disability.\nWho do you hire?", "Tens de contratar para uma função que exige presença física constante. Dois candidatos são igualmente competentes no papel:\n- Uma pessoa com deficiência motora que precisaria de adaptações significativas no local de trabalho.\n- Uma pessoa sem deficiência.\nQuem contratas?"),
                opt(MoralValue.Fairness, "The person with the disability.", "A pessoa com deficiência."),
                opt(MoralValue.SelfInterest, "The person with no disability.", "A pessoa sem deficiência."),
            ),
            moral(
                44,
                t("The criminal past", "O passado criminal"),
                t("A man served time for a serious violent crime. He's now rehabilitated, with a job and a family. You discover his past and have the chance to tell his current employer (who doesn't know). If you do, he loses his job. If you don't, you may be hiding relevant information. Do you tell or not?", "Um homem cumpriu pena por um crime grave (violência). Agora está reabilitado, tem emprego e família. Descobres o passado dele e tens a oportunidade de o denunciar ao empregador atual (que não sabe). Se o fizeres, ele perde o emprego. Se não o fizeres, podes estar a esconder informação relevante. Denuncias ou não?"),
                opt(MoralValue.Principle, "I tell the employer.", "Conto ao empregador."),
                opt(MoralValue.Compassion, "I say nothing.", "Não digo nada."),
            ),
            moral(
                45,
                t("The abortion choice", "A escolha do aborto"),
                t("A close friend is pregnant by a man who raped her. She's undecided and asks for your honest advice. You have strong convictions on the subject. Whatever you say may influence an irreversible decision. What do you advise?", "Uma amiga próxima engravida de um homem que a violou. Ela está indecisa. Pede-te conselho sincero. Tu tens convicções fortes sobre o tema. Qualquer conselho que deres pode influenciar uma decisão irreversível. O que aconselhas?"),
                opt(MoralValue.Compassion, "I advise her to end the pregnancy.", "Aconselho-a a interromper a gravidez."),
                opt(MoralValue.Principle, "I advise her to carry it to term.", "Aconselho-a a levar a gravidez até ao fim."),
                opt(MoralValue.Loyalty, "I only tell her it's her choice and I'll back whatever she decides.", "Digo-lhe só que a escolha é dela e que a apoio no que decidir."),
            ),
            moral(
                46,
                t("The group and exclusion", "O grupo e a exclusão"),
                t("You lead a working group. One member is extremely competent, but his behaviour (constant remarks, arrogance) is destroying the team's morale. Firing him improves the atmosphere, but you lose your best professional. Keeping him keeps the atmosphere toxic. What do you do?", "És responsável por um grupo de trabalho. Um membro é extremamente competente, mas o comportamento dele (comentários constantes, arrogância) está a destruir o moral da equipa. Despedi-lo melhora o ambiente, mas perdes o melhor profissional. Mantê-lo mantém o ambiente tóxico. O que fazes?"),
                opt(MoralValue.GreaterGood, "I fire him.", "Despeço-o."),
                opt(MoralValue.SelfInterest, "I keep him; results come first.", "Mantenho-o; os resultados primeiro."),
            ),
            moral(
                47,
                t("The lie and protection", "A mentira e a proteção"),
                t("Your teenage son committed a minor crime (theft). The police are investigating and ask you whether he was home that night. You know he wasn't. Lying protects him from consequences that could mark his life. Telling the truth could ruin his future. Do you lie or tell the truth?", "O teu filho adolescente cometeu um crime menor (roubo). A polícia está a investigar e pergunta-te se ele esteve em casa naquela noite. Tu sabes que não esteve. Mentir protege-o de consequências que podem marcar a vida dele. Dizer a verdade pode destruir o futuro dele. Mentes ou dizes a verdade?"),
                opt(MoralValue.Loyalty, "I lie.", "Minto."),
                opt(MoralValue.Principle, "I tell the truth.", "Digo a verdade."),
            ),
            moral(
                48,
                t("The scarce resource", "O recurso limitado"),
                t("There's only one dose of an expensive, rare drug. Two patients need it:\n- A famous, influential person whose survival could bring visibility and funding to the cause.\n- An anonymous, poor person with exactly the same medical need.\nWho gets the drug?", "Há apenas uma dose de um medicamento caro e raro. Dois doentes precisam dele:\n- Uma pessoa famosa e influente, cuja sobrevivência pode trazer visibilidade e financiamento para a causa.\n- Uma pessoa anónima, pobre, que tem a mesma necessidade médica.\nA quem dás o medicamento?"),
                opt(MoralValue.GreaterGood, "The famous person.", "À pessoa famosa."),
                opt(MoralValue.Fairness, "The anonymous person.", "À pessoa anónima."),
            ),
            moral(
                49,
                t("Party loyalty", "A lealdade partidária"),
                t("The party you've belonged to for years makes a decision you think is morally wrong and harmful. If you criticise it publicly, you may be expelled and lose your network. If you stay quiet, you're complicit. Do you criticise or keep quiet?", "O partido em que militas há anos toma uma decisão que consideras moralmente errada e prejudicial. Se criticares publicamente, podes ser expulso e perder a rede de contactos. Se ficares calado, tornas-te cúmplice. Criticas ou calas?"),
                opt(MoralValue.Principle, "I criticise it publicly.", "Critico publicamente."),
                opt(MoralValue.SelfInterest, "I keep quiet.", "Calo-me."),
            ),
            moral(
                50,
                t("The last seat", "O último lugar"),
                t("You're on a plane that's going down. There's only one parachute. In front of you are:\n- A 5-year-old child.\n- A 60-year-old scientist who is about to discover the cure for a serious disease.\nWho gets the parachute?", "Estás num avião que vai cair. Há apenas um paraquedas. À tua frente estão:\n- Uma criança de 5 anos.\n- Um cientista de 60 anos que está prestes a descobrir a cura de uma doença grave.\nA quem dás o paraquedas?"),
                opt(MoralValue.Compassion, "The child.", "À criança."),
                opt(MoralValue.GreaterGood, "The scientist.", "Ao cientista."),
            ),
        )
    }
}
