package com.neteinstein.moralhazard.feature.incorrect.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic

// The 12 ways to play and the house rules, from the author's "Perguntas Muito Incorrectas" pack (PT original),
// with English translations. Vote options run mildest first; the last one is what the end-of-round title counts.

internal val ALL_TYPES: Set<CardType> = CardType.entries.toSet()

internal val DYNAMICS: List<GameDynamic> = listOf(
    GameDynamic(
        id = "what-would-you-do",
        name = Localized(en = "What would you do? (cruel version)", pt = "O que farias tu? (versão cruel)"),
        rules = Localized(
            en = "Draw a SITUATION card. You have 30 seconds to answer out loud, no dodging. The table votes: Brutally honest, Liar or Psycho. Three Psycho votes and you drink or do an embarrassing dare.",
            pt = "Tira uma carta de SITUAÇÃO. Tens 30 segundos para responder em voz alta, sem rodeios. O grupo vota: Honestíssimo, Mentiroso ou Psicopata. Quem levar 3 'Psicopata' bebe ou faz uma tarefa embaraçosa.",
        ),
        cardTypes = setOf(CardType.Situation),
        voteOptions = listOf(
            Localized(en = "Brutally honest", pt = "Honestíssimo"),
            Localized(en = "Liar", pt = "Mentiroso"),
            Localized(en = "Psycho", pt = "Psicopata"),
        ),
    ),
    GameDynamic(
        id = "ranking-of-disgrace",
        name = Localized(en = "Ranking of Disgrace", pt = "Ranking de Desgraças"),
        rules = Localized(
            en = "Use RANKING cards. Everyone orders the situations from most to least acceptable, then compare and defend your order. Whoever is furthest from the table's average explains themselves or drinks.",
            pt = "Usem as cartas de RANKING. Cada jogador ordena as situações do 'mais aceitável' ao 'mais inaceitável'. Depois comparam e defendem a ordem. Quem tiver a ordem mais diferente da média do grupo tem de justificar ou beber.",
        ),
        cardTypes = setOf(CardType.Ranking),
        voteOptions = listOf(
            Localized(en = "Close to average", pt = "Na média"),
            Localized(en = "Questionable", pt = "Duvidoso"),
            Localized(en = "Way off", pt = "Fora da média"),
        ),
        timerSeconds = 60,
    ),
    GameDynamic(
        id = "jury-from-hell",
        name = Localized(en = "The Jury from Hell", pt = "O Júri do Inferno"),
        rules = Localized(
            en = "Someone reads a JURY card. Everyone else votes in secret (paper or fingers): Maximum sentence, Understandable or Served them right. The majority decides. The accused (whoever read it) accepts the verdict and gives a 20-second speech.",
            pt = "Uma pessoa lê uma carta de JÚRI. O resto vota secretamente (papel ou dedos): Pena Máxima / Compreensão / Bem Feito. A maioria decide. O acusado (quem leu) tem de aceitar o veredito e fazer um discurso de 20 segundos.",
        ),
        cardTypes = setOf(CardType.Jury),
        voteOptions = listOf(
            Localized(en = "Served them right", pt = "Bem feito"),
            Localized(en = "Understandable", pt = "Compreensão"),
            Localized(en = "Maximum sentence", pt = "Pena máxima"),
        ),
        timerSeconds = 20,
    ),
    GameDynamic(
        id = "forced-confession",
        name = Localized(en = "Forced Confession", pt = "Confissão Forçada"),
        rules = Localized(
            en = "CONFESSION cards. Answer with brutal honesty. If the table thinks you're lying or chickening out, it can demand proof or make you tell a related true story.",
            pt = "Cartas de CONFISSÃO. O jogador tem de responder com honestidade brutal. Se o grupo achar que está a mentir ou a ser 'coninhas', pode pedir prova ou obrigar a contar uma história real relacionada.",
        ),
        cardTypes = setOf(CardType.Confession),
        voteOptions = listOf(
            Localized(en = "Honest", pt = "Honesto"),
            Localized(en = "Chicken", pt = "Coninhas"),
            Localized(en = "Lying", pt = "Mentira"),
        ),
    ),
    GameDynamic(
        id = "shit-scale",
        name = Localized(en = "The Shit Scale (1-10)", pt = "Escala de Merda (1-10)"),
        rules = Localized(
            en = "Use DILEMMA or QUESTION cards. Everyone gives a score from 1 to 10 (1 = totally acceptable, 10 = should be a crime), then justifies it. Whoever gives the most extreme score has to explain why.",
            pt = "Usem as cartas de DILEMA ou PERGUNTA. Cada um dá uma nota de 1 a 10 (1 = totalmente aceitável, 10 = devia ser crime). Depois justificam. Quem der a nota mais extrema tem de explicar porquê.",
        ),
        cardTypes = setOf(CardType.Dilemma, CardType.Question),
        voteOptions = listOf(
            Localized(en = "1-3 Fine", pt = "1-3 Aceitável"),
            Localized(en = "4-7 Iffy", pt = "4-7 Duvidoso"),
            Localized(en = "8-10 A crime", pt = "8-10 Devia ser crime"),
        ),
    ),
    GameDynamic(
        id = "worst-person",
        name = Localized(en = "Who's the worst person here?", pt = "Quem é o pior da mesa?"),
        rules = Localized(
            en = "A scenario is read out. Everyone secretly points at whoever at the table would most likely do the worst thing. Reveal. The most-voted person defends themselves or accepts the title for the round.",
            pt = "Apresenta-se um cenário. Cada jogador aponta secretamente para quem na mesa acha que faria a coisa mais má. Revelam. Quem for mais votado tem de defender-se ou aceitar o título da ronda.",
        ),
        cardTypes = setOf(CardType.Situation),
        voteOptions = listOf(
            Localized(en = "Innocent", pt = "Inocente"),
            Localized(en = "Suspect", pt = "Suspeito"),
            Localized(en = "Guilty", pt = "Culpado"),
        ),
    ),
    GameDynamic(
        id = "alternate-endings",
        name = Localized(en = "Alternate Endings", pt = "Histórias Alternativas"),
        rules = Localized(
            en = "Someone tells a real (or made-up) story involving the card's theme. Everyone else has to invent a worse, more incorrect ending. Vote for the cruellest, funniest ending.",
            pt = "Alguém conta uma história real (ou inventada) envolvendo um dos temas. Os outros têm de inventar um final pior e mais incorrecto. Vota-se no final mais cruel e engraçado.",
        ),
        cardTypes = ALL_TYPES,
        voteOptions = listOf(
            Localized(en = "Weak", pt = "Fraco"),
            Localized(en = "Good", pt = "Bom"),
            Localized(en = "Cruellest", pt = "O mais cruel"),
        ),
        timerSeconds = 60,
    ),
    GameDynamic(
        id = "devils-advocate",
        name = Localized(en = "Devil's Advocate", pt = "O Advogado do Diabo"),
        rules = Localized(
            en = "You get an unpopular position (e.g. 'bullying is good for some people'). Defend it for one minute as if you truly believed it. The table tries to destroy the argument. Best defence wins the round.",
            pt = "Uma pessoa recebe uma posição impopular (ex: 'bullying faz bem a algumas pessoas'). Tem de defendê-la durante 1 minuto como se acreditasse mesmo. O grupo tenta destruir o argumento. Quem defender melhor ganha a ronda.",
        ),
        cardTypes = setOf(CardType.Dilemma, CardType.Jury),
        voteOptions = listOf(
            Localized(en = "Destroyed", pt = "Destruído"),
            Localized(en = "Decent", pt = "Razoável"),
            Localized(en = "Scarily convincing", pt = "Assustadoramente convincente"),
        ),
        timerSeconds = 60,
    ),
    GameDynamic(
        id = "swap-cards",
        name = Localized(en = "Swap Cards", pt = "Cartas Troca-Troca"),
        rules = Localized(
            en = "Everyone gets three cards and may swap one with their neighbour. Then each reads the one they kept and answers it. Whoever ends up with the card they least want to answer has to answer two.",
            pt = "Cada um recebe 3 cartas. Pode trocar uma com o vizinho. Depois cada um lê a que ficou e responde. Quem ficar com a carta que menos gosta tem de responder a duas.",
        ),
        cardTypes = ALL_TYPES,
        voteOptions = listOf(
            Localized(en = "Brutally honest", pt = "Honestíssimo"),
            Localized(en = "Liar", pt = "Mentiroso"),
            Localized(en = "Psycho", pt = "Psicopata"),
        ),
    ),
    GameDynamic(
        id = "last-to-laugh",
        name = Localized(en = "Last to Laugh", pt = "O Último a Rir"),
        rules = Localized(
            en = "Read an especially heavy card. The first person to laugh loses the round and drinks or does a dare. Whoever keeps a straight face the longest wins. Best with JURY and SITUATION cards.",
            pt = "Lê-se uma carta especialmente pesada. Quem rir primeiro perde a ronda e bebe / faz tarefa. Quem conseguir manter a cara séria mais tempo ganha. Ideal para cartas de JÚRI e SITUAÇÃO.",
        ),
        cardTypes = setOf(CardType.Jury, CardType.Situation),
        voteOptions = listOf(
            Localized(en = "Straight face", pt = "Cara séria"),
            Localized(en = "Almost", pt = "Quase"),
            Localized(en = "Laughed", pt = "Riu-se"),
        ),
    ),
    GameDynamic(
        id = "lie-or-truth",
        name = Localized(en = "Lie or Brutal Truth", pt = "Mentira ou Verdade Brutal"),
        rules = Localized(
            en = "Answer a QUESTION. The table then decides whether it believes you. If most think you lied, you have to tell a worse true story on the same theme.",
            pt = "O jogador responde a uma PERGUNTA. Depois o grupo decide se acreditam ou não. Se a maioria achar que mentiu, o jogador tem de contar uma história real pior sobre o mesmo tema.",
        ),
        cardTypes = setOf(CardType.Question),
        voteOptions = listOf(
            Localized(en = "True", pt = "Verdade"),
            Localized(en = "Doubtful", pt = "Duvidoso"),
            Localized(en = "Lie", pt = "Mentira"),
        ),
    ),
    GameDynamic(
        id = "hypocrisy-tribunal",
        name = Localized(en = "The Hypocrisy Tribunal", pt = "O Tribunal da Hipocrisia"),
        rules = Localized(
            en = "Someone accuses another player of hypocrisy based on an earlier answer ('You said X, now you say Y'). The accused defends themselves. The table votes on whether they're a hypocrite. The loser drinks.",
            pt = "Alguém acusa outro jogador de hipocrisia com base numa resposta anterior ('Tu disseste X mas agora dizes Y'). O acusado defende-se. O grupo vota se é hipócrita ou não. Perdedor bebe.",
        ),
        cardTypes = ALL_TYPES,
        voteOptions = listOf(
            Localized(en = "Innocent", pt = "Inocente"),
            Localized(en = "Dubious", pt = "Dúbio"),
            Localized(en = "Hypocrite", pt = "Hipócrita"),
        ),
    ),
)

internal val HOUSE_RULES: List<Localized> = listOf(
    Localized(
        en = "Nobody has to answer anything that touches on real personal experiences of people at the table. Minimum respect still exists.",
        pt = "Ninguém é obrigado a responder a nada que toque em experiências pessoais reais do grupo. Respeito mínimo ainda existe.",
    ),
    Localized(
        en = "If someone is genuinely hurt, stop and change the subject. No activist apologies needed: just move on.",
        pt = "Se alguém ficar genuinamente ofendido, para-se e muda-se de assunto. Não se pede desculpa de ativista: muda-se e pronto.",
    ),
    Localized(
        en = "The goal is to laugh at hypocrisy and inconvenient truths, not to humiliate anyone at the table on purpose.",
        pt = "O objetivo é rir da hipocrisia e das verdades inconvenientes, não humilhar ninguém à mesa de propósito.",
    ),
    Localized(
        en = "Anyone who keeps being 'politically correct' can be penalised by the table (drink, a dare, or silence for 2 rounds).",
        pt = "Quem tentar ser 'politicamente correto' a toda a hora pode ser penalizado pelo grupo (beber, tarefa, ou calar-se 2 rondas).",
    ),
    Localized(
        en = "Group consent: if most of the table isn't up for this, don't force it. There are board games for that.",
        pt = "Consentimento do grupo: se a maioria não estiver para isto, não se força. Há jogos de tabuleiro para isso.",
    ),
)
