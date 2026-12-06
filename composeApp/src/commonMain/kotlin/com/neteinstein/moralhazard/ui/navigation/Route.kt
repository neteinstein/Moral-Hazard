package com.neteinstein.moralhazard.ui.navigation

import com.neteinstein.moralhazard.feature.home.domain.model.GameId

/** Every destination in the app. Keys for the Navigation 3 back stack. */
sealed interface Route {
    /** The 18+ warning shown before anything else until the player confirms they're an adult. */
    data object AgeGate : Route

    /** "Do you want to filter according to your audience?", asked at the start of every session, then the lobby. */
    data object Audience : Route

    /** The same checklist of groups to hide, opened from Settings. */
    data object EditAudience : Route

    data object Home : Route

    data object Settings : Route

    data object LesserEvil : Route

    data object Judge : Route

    data object Honest : Route

    data object Ranking : Route

    data object YesOrNo : Route
}

fun GameId.toRoute(): Route = when (this) {
    GameId.LesserEvil -> Route.LesserEvil
    GameId.Judge -> Route.Judge
    GameId.Honest -> Route.Honest
    GameId.Ranking -> Route.Ranking
    GameId.YesOrNo -> Route.YesOrNo
}
