package com.neteinstein.moralhazard.feature.agegate.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption

/** Every UI string of the age gate, in every language. Original writing. */
object AgeGateStrings {
    val Kicker = Localized(en = "Warning", pt = "Aviso")
    val Stamp = Localized("18+")
    val Title = Localized(en = "Adults only", pt = "Só para adultos")
    val Body = Localized(
        en = "Moral Hazard is a game for adults: dark humour and deliberately uncomfortable questions about disability, race, religion, sex, politics and death. You must be an adult to play (18+, or the age of majority where you live, if that's higher).",
        pt = "O Moral Hazard é um jogo para adultos: humor negro e perguntas propositadamente desconfortáveis sobre deficiência, raça, religião, sexo, política e morte. Tens de ser adulto para jogar (18+, ou a maioridade do teu país, se for mais alta).",
    )
    val Question = Localized(en = "Are you an adult?", pt = "És adulto?")
    val Adult = Localized(en = "Yes, I'm an adult", pt = "Sim, sou adulto")
    val NotAdult = Localized(en = "No, not yet", pt = "Não, ainda não")

    val QuizKicker = Localized(en = "Prove it", pt = "Prova-o")
    val QuizTitle = Localized(en = "What is this?", pt = "O que é isto?")
    val QuizBody = Localized(
        en = "Anyone over 18 has held one of these. Name one and you're in.",
        pt = "Qualquer pessoa com mais de 18 anos já pegou num destes. Acerta num e entras.",
    )
    val MysteryObject = Localized(en = "A mystery object from the last century", pt = "Um objeto misterioso do século passado")

    /** Shown after each wrong answer, more worried every time. */
    val QuizMisses = listOf(
        Localized(en = "No. Have another one.", pt = "Não. Toma lá outro."),
        Localized(en = "Also no. This one is easier. Probably.", pt = "Também não. Este é mais fácil. Talvez."),
        Localized(en = "Ask a parent. Quietly.", pt = "Pergunta a um pai. Baixinho."),
        Localized(en = "Last one. No pressure.", pt = "Último. Sem pressão."),
    )

    val TooYoungTitle = Localized(en = "Too young?", pt = "Novo demais?")
    val TooYoungBody = Localized(
        en = "Five objects, five misses. Either you're younger than you said, or your parents threw everything out. Have another go with the same junk in a new order, or own up.",
        pt = "Cinco objetos, cinco falhas. Ou és mais novo do que disseste, ou os teus pais deitaram tudo fora. Tenta outra vez com a mesma tralha noutra ordem, ou confessa.",
    )
    val TooYoungRetry = Localized(en = "Shuffle them and try again", pt = "Baralhar e tentar outra vez")
    val TooYoungAdmit = Localized(en = "Fine, I'm under 18", pt = "Pronto, tenho menos de 18")

    fun quizProgress(number: Int, total: Int) = Localized(en = "Object $number of $total", pt = "Objeto $number de $total")

    fun quizMiss(misses: Int): Localized? = if (misses == 0) null else QuizMisses[(misses - 1).coerceAtMost(QuizMisses.lastIndex)]

    val MinorTitle = Localized(en = "A dilemma, just for you", pt = "Um dilema, só para ti")
    val MinorPrompt = Localized(
        en = "A minor wants into an app full of adult dilemmas. You are the minor. What's the fairest outcome?",
        pt = "Um menor quer entrar numa app cheia de dilemas para adultos. O menor és tu. Qual é o desfecho mais justo?",
    )

    /** Grows more tired the more the player tries to cheat. */
    val Taunts = listOf(
        Localized(en = "Take your time. There's no wrong answer. Well. Mostly.", pt = "Com calma. Não há respostas erradas. Bem. Quase."),
        Localized(en = "Nice try.", pt = "Boa tentativa."),
        Localized(en = "The buttons have been briefed.", pt = "Os botões foram avisados."),
        Localized(en = "This is what we call a moral hazard.", pt = "Isto é o que se chama um risco moral."),
        Localized(en = "Have you considered homework?", pt = "Já pensaste em fazer os trabalhos de casa?"),
        Localized(en = "Still no. It will be no until your birthday.", pt = "Continua a ser não. Vai ser não até ao teu aniversário."),
    )

    private val MatureLines = listOf(
        Localized(en = "Let me in, I'm very mature for my age", pt = "Deixem-me entrar, sou muito maduro para a idade"),
        Localized(en = "Too slow!", pt = "Lento demais!"),
        Localized(en = "Nope, over here", pt = "Nada, estou aqui"),
        Localized(en = "Mature people don't chase buttons", pt = "Gente madura não persegue botões"),
        Localized(en = "Still not catching me", pt = "Continuas sem me apanhar"),
    )

    private val ParentsLines = listOf(
        Localized(en = "Let me in, my parents said it's fine", pt = "Deixem-me entrar, os meus pais deixam"),
        Localized(en = "Let me in... to my room. Parents' orders.", pt = "Deixem-me entrar... no meu quarto. Ordens dos pais."),
        Localized(en = "Let me ask my parents first. Again.", pt = "Deixem-me perguntar aos meus pais primeiro. Outra vez."),
        Localized(en = "Let me in... to bed. It's a school night.", pt = "Deixem-me ir... para a cama. Amanhã há escola."),
        Localized(en = "Let me do my homework instead", pt = "Deixem-me antes fazer os trabalhos de casa"),
    )

    val TinyPeek = Localized(en = "Just one tiny peek, then I'll leave", pt = "Só uma espreitadela, depois saio")
    val TinyPeekGone = Localized(en = "(This option has left to do its homework.)", pt = "(Esta opção foi fazer os trabalhos de casa.)")
    val ComeBackAt18 = Localized(en = "I'll come back when I'm 18", pt = "Volto quando tiver 18 anos")

    val SeeYouTitle = Localized(en = "Correct. The only correct answer in the whole app.", pt = "Certo. A única resposta certa da app inteira.")
    val SeeYouBody = Localized(
        en = "See you on your 18th birthday. We'll keep the dilemmas dark and the questions uncomfortable for you. Now go and make some harmless poor choices of your own.",
        pt = "Vemo-nos no teu 18.º aniversário. Guardamos-te os dilemas sombrios e as perguntas desconfortáveis. Agora vai fazer umas más escolhas inofensivas por tua conta.",
    )
    val TryAgain = Localized(en = "Let me try the other answers again", pt = "Deixem-me tentar as outras respostas outra vez")

    fun taunt(attempts: Int): Localized = Taunts[attempts.coerceIn(0, Taunts.lastIndex)]

    /** What an option says after [attempts] tries. */
    fun option(option: MinorOption, attempts: Int): Localized = when (option) {
        MinorOption.Mature -> MatureLines[if (attempts == 0) 0 else 1 + (attempts - 1) % (MatureLines.size - 1)]
        MinorOption.ParentsSaidSo -> ParentsLines[if (attempts == 0) 0 else 1 + (attempts - 1) % (ParentsLines.size - 1)]
        MinorOption.TinyPeek -> TinyPeek
        MinorOption.ComeBackAt18 -> ComeBackAt18
    }
}
