package com.neteinstein.moralhazard.feature.dilemma.domain.model

/** How many dilemmas a round deals. [size] null means every dilemma in the chosen decks. */
enum class RoundLength(val size: Int?) {
    Short(5),
    Medium(10),
    Long(20),
    Everything(null),
}
