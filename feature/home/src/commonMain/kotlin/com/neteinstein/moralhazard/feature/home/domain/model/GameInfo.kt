package com.neteinstein.moralhazard.feature.home.domain.model

import com.neteinstein.moralhazard.core.i18n.Localized

/** Every playable game. The app shell maps each id to a navigation destination. */
enum class GameId { LesserEvil, YesOrNo, Ranking, Honest, Judge }

/** Semantic accent (a card-type strip colour); the UI layer maps it to theme colours. */
enum class GameAccent { Red, Yellow, Teal, Violet, Blue, Orange }

data class GameInfo(
    val id: GameId,
    val title: Localized,
    val tagline: Localized,
    val description: Localized,
    val accent: GameAccent,
)
