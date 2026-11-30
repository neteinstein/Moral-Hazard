package com.neteinstein.moralhazard.feature.incorrect.ui

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Penalty

/** Every user-facing string in Incorrect Questions that isn't card or dynamic content. */
object IncorrectStrings {
    val Title = Localized(en = "Very Incorrect Questions", pt = "Perguntas Muito Incorrectas")

    // Mode
    val Tagline =
        Localized(en = "Very incorrect questions to play around the table.", pt = "Perguntas muito incorrectas para jogar à mesa.")
    val Audience = Localized(en = "COWORKERS - FRIENDS - WHOEVER CAN TAKE IT", pt = "COLEGAS - AMIGOS - QUEM AGUENTAR")
    val HowToPlay = Localized(en = "HOW DO YOU WANT TO PLAY?", pt = "COMO QUEREM JOGAR?")
    val PhoneMode = Localized(en = "Phone mode", pt = "Modo Telemóvel")
    val PhoneModeBody = Localized(
        en = "One phone passed around. Turns, timer, votes and scores.",
        pt = "Um telemóvel passa de mão em mão. Vez, temporizador, votos e pontuação.",
    )
    val OfflineMode = Localized(en = "Offline mode", pt = "Modo Offline")
    val OfflineModeBody =
        Localized(en = "Just to read the cards. No players, no scores.", pt = "Só para ler as cartas. Sem jogadores, sem pontos.")
    val HouseRules = Localized(en = "HOUSE RULES", pt = "REGRAS DA CASA")
    val NotForTheFaintHearted = Localized(en = "Not for the faint-hearted.", pt = "Não é para coninhas.")

    // Players
    val PlayersTitle = Localized(en = "Who's at the table?", pt = "Quem está na mesa?")
    val PlayersHint = Localized(
        en = "One phone. Pass it to whoever's turn it is; the table votes by show of hands and the phone keeps count.",
        pt = "Um só telemóvel. Passa-o a quem tem a vez; a mesa vota de mão no ar e o telemóvel conta.",
    )
    val AddPlayer = Localized(en = "Add player", pt = "Adicionar jogador")
    val StaysOnPhone =
        Localized(
            en = "Everything stays on this phone. No accounts, no internet.",
            pt = "Tudo fica neste telemóvel. Sem contas, sem internet."
        )
    val PickMode = Localized(en = "Pick a game mode", pt = "Escolher dinâmica")

    // Dynamics
    val DynamicsTitle = Localized(en = "Pick your poison", pt = "Escolhe o teu veneno")

    // Setup
    val SetupTitle = Localized(en = "House rules", pt = "Regras da mesa")
    val PenaltyLabel = Localized(en = "LOSER'S PENALTY", pt = "CASTIGO DE QUEM PERDE")
    val Shuffle = Localized(en = "Shuffle and start", pt = "Baralhar e começar")
    val Consent =
        Localized(en = "If most of the table isn't up for it, don't force it.", pt = "Se a maioria não estiver para isto, não se força.")
    val NoCards = Localized(en = "Turn on at least one card type.", pt = "Liga pelo menos um tipo de carta.")

    // Play
    val UpNext = Localized(en = "Up next", pt = "Vez de")
    val StartTimer = Localized(en = "Start timer", pt = "Iniciar temporizador")
    val AnswerHint = Localized(en = "Answer out loud, no dodging.", pt = "Responde em voz alta, sem rodeios.")
    val HandsUp = Localized(en = "HANDS UP - TAP TO COUNT", pt = "MÃOS NO AR - TOCA PARA CONTAR")
    val Clear = Localized(en = "Clear", pt = "Limpar")
    val Pass = Localized(en = "Pass", pt = "Passar")
    val NextCard = Localized(en = "Next card", pt = "Próxima carta")
    val EndRound = Localized(en = "End round", pt = "Terminar ronda")
    val Rules = Localized(en = "Rules", pt = "Regras")

    // Results
    val RoundOver = Localized(en = "ROUND OVER", pt = "FIM DA RONDA")
    val WorstOfTheNight = Localized(en = "WORST OF THE NIGHT", pt = "O PIOR DA NOITE")
    val NobodyWorst = Localized(en = "Nobody. Suspicious.", pt = "Ninguém. Suspeito.")
    val NobodyWorstBody =
        Localized(
            en = "Not a single damning vote. Play another round and try harder.",
            pt = "Nem um voto condenatório. Joguem outra ronda e esforcem-se mais."
        )
    val Player = Localized(en = "PLAYER", pt = "JOGADOR")
    val AnotherRound = Localized(en = "Another round", pt = "Outra ronda")
    val ChangeMode = Localized(en = "Change game mode", pt = "Mudar de dinâmica")

    // Reader
    val ReaderTitle = Localized(en = "Offline mode", pt = "Modo Offline")
    val TapToAdvance = Localized(en = "TAP THE CARD TO MOVE ON", pt = "TOCA NA CARTA PARA AVANÇAR")
    val ReaderEmpty =
        Localized(en = "No card type selected. Turn at least one on above.", pt = "Nenhum tipo escolhido. Liga pelo menos um em cima.")
    val Previous = Localized(en = "Previous card", pt = "Carta anterior")
    val ShuffleDeck = Localized(en = "Shuffle", pt = "Baralhar")
    val Next = Localized(en = "Next", pt = "Seguinte")

    fun playerName(index: Int, typed: String): Localized =
        if (typed.isBlank()) Localized(en = "Player ${index + 1}", pt = "Jogador ${index + 1}") else Localized(typed.trim())

    fun removePlayer(name: Localized) = Localized(en = "Remove ${name.en}", pt = "Remover ${name.pt}")

    fun playerCount(count: Int) = Localized(en = "PLAYERS - $count", pt = "JOGADORES - $count")

    fun deckCount(count: Int) = Localized(en = "DECK - $count CARDS", pt = "BARALHO - $count CARTAS")

    fun cards(count: Int) = Localized(en = "$count cards", pt = "$count cartas")

    fun play(dynamic: Localized) = Localized(en = "Play: ${dynamic.en}", pt = "Jogar: ${dynamic.pt}")

    fun cardOf(number: Int, total: Int) = Localized(en = "CARD $number/$total", pt = "CARTA $number/$total")

    fun votesCast(cast: Int, voters: Int) = Localized(en = "$cast/$voters votes", pt = "$cast/$voters votos")

    fun worstBody(votes: Int, option: Localized, penalty: Penalty) = Localized(
        en = "$votes '${option.en}' votes. ${penaltyLine(penalty).en}",
        pt = "$votes votos de '${option.pt}'. ${penaltyLine(penalty).pt}",
    )

    fun next(position: Int, total: Int) = Localized(en = "Next - $position/$total", pt = "Seguinte - $position/$total")

    fun type(type: CardType): Localized = when (type) {
        CardType.Situation -> Localized(en = "Situation", pt = "Situação")
        CardType.Question -> Localized(en = "Question", pt = "Pergunta")
        CardType.Ranking -> Localized(en = "Ranking", pt = "Ranking")
        CardType.Jury -> Localized(en = "Jury from Hell", pt = "Júri do Inferno")
        CardType.Confession -> Localized(en = "Confession", pt = "Confissão")
        CardType.Dilemma -> Localized(en = "Dilemma", pt = "Dilema")
    }

    fun penalty(penalty: Penalty): Localized = when (penalty) {
        Penalty.Drink -> Localized(en = "Drink", pt = "Beber")
        Penalty.Dare -> Localized(en = "Dare", pt = "Tarefa")
        Penalty.Silence -> Localized(en = "Silent for 2 rounds", pt = "Calar-se 2 rondas")
    }

    private fun penaltyLine(penalty: Penalty): Localized = when (penalty) {
        Penalty.Drink -> Localized(en = "Drink up.", pt = "Bebe.")
        Penalty.Dare -> Localized(en = "The table picks your dare.", pt = "A mesa escolhe a tua tarefa.")
        Penalty.Silence -> Localized(en = "Not a word for the next 2 rounds.", pt = "Nem uma palavra nas próximas 2 rondas.")
    }
}
