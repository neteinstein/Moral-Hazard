package com.neteinstein.moralhazard.feature.incorrect.ui.components

import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Penalty

/** Every event the game's screens can send. Built once from the ViewModel; previews pass no-ops. */
class IncorrectActions(
    val back: () -> Unit = {},
    val choosePhoneMode: () -> Unit = {},
    val chooseOfflineMode: () -> Unit = {},
    val addPlayer: () -> Unit = {},
    val removePlayer: (Int) -> Unit = {},
    val renamePlayer: (Int, String) -> Unit = { _, _ -> },
    val confirmPlayers: () -> Unit = {},
    val selectDynamic: (String) -> Unit = {},
    val confirmDynamic: () -> Unit = {},
    val toggleType: (CardType) -> Unit = {},
    val selectPenalty: (Penalty) -> Unit = {},
    val startGame: () -> Unit = {},
    val startTimer: () -> Unit = {},
    val vote: (Int) -> Unit = {},
    val clearVotes: () -> Unit = {},
    val nextCard: () -> Unit = {},
    val passCard: () -> Unit = {},
    val finishRound: () -> Unit = {},
    val playAgain: () -> Unit = {},
    val changeDynamic: () -> Unit = {},
    val toggleReaderType: (CardType) -> Unit = {},
    val readerNext: () -> Unit = {},
    val readerPrevious: () -> Unit = {},
    val readerShuffle: () -> Unit = {},
)
