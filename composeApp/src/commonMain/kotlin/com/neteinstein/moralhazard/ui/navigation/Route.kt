package com.neteinstein.moralhazard.ui.navigation

import com.neteinstein.moralhazard.feature.home.domain.model.GameId

/** Every destination in the app. Keys for the Navigation 3 back stack. */
sealed interface Route {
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
