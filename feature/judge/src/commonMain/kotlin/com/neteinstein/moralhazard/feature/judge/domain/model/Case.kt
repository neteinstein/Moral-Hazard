package com.neteinstein.moralhazard.feature.judge.domain.model

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.AudienceTagged
import com.neteinstein.moralhazard.core.i18n.Localized

/** Which of a case's two rulings the player handed down. Neither is the "good" one. */
enum class Side { First, Second }

/** One case on the docket: the dilemma and the two rulings the player can hand down. */
data class Case(
    val id: String,
    val text: Localized,
    val first: Localized,
    val second: Localized,
    /** The groups this card is about, for the session's audience filter. Set by the repository. */
    override val audience: Set<Audience> = emptySet(),
) : AudienceTagged {
    init {
        require(first != second) { "$id: the two rulings must differ" }
    }

    fun ruling(side: Side): Localized = when (side) {
        Side.First -> first
        Side.Second -> second
    }
}

/** A case dealt into a round, with the line the court reads after the ruling. */
data class DealtCase(val case: Case, val aftermath: Localized)

/** What the player did with a case. A null [side] means they recused themselves. */
data class Ruling(val case: Case, val side: Side?) {
    val recused: Boolean get() = side == null
}

/** How many cases a round deals. [size] null means the whole docket. */
enum class RoundLength(val size: Int?) {
    Short(5),
    Medium(10),
    Long(20),
    Everything(null),
}

data class Verdict(val title: Localized, val description: Localized)

/** Every verdict the summary can hand out, by how often the player recused themselves. */
data class VerdictCopy(
    val hangingJudge: Verdict,
    val firmHand: Verdict,
    val conflictOfInterest: Verdict,
    val recusedForLife: Verdict,
) {
    val all: List<Verdict> get() = listOf(hangingJudge, firmHand, conflictOfInterest, recusedForLife)
}

data class Summary(val rulings: List<Ruling>, val recused: Int, val verdict: Verdict) {
    val total: Int get() = rulings.size
    val ruled: Int get() = total - recused
}
