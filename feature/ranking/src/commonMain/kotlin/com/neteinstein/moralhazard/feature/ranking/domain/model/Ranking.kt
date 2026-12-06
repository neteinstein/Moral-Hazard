package com.neteinstein.moralhazard.feature.ranking.domain.model

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.AudienceTagged
import com.neteinstein.moralhazard.core.i18n.Localized

/**
 * One card: an [instruction] and the [items] to put in order, from [top] (first place) to [bottom] (last
 * place). The order the items are listed in means nothing; there is no right ranking.
 */
data class Ranking(
    val id: String,
    val instruction: Localized,
    val top: Localized,
    val bottom: Localized,
    val items: List<Localized>,
    /** The groups this card is about, for the session's audience filter. Set by the repository. */
    override val audience: Set<Audience> = emptySet(),
) : AudienceTagged {
    init {
        require(items.size in MIN_ITEMS..MAX_ITEMS) { "$id: needs $MIN_ITEMS..$MAX_ITEMS items" }
        require(items.toSet().size == items.size) { "$id: items must be distinct" }
    }

    companion object {
        const val MIN_ITEMS = 3
        const val MAX_ITEMS = 8
    }
}

/** A card dealt into a round: the items in the shuffled order they were dealt, and the line asking you to justify. */
data class DealtRanking(val ranking: Ranking, val dealt: List<Int>, val justify: Localized) {
    init {
        require(dealt.sorted() == ranking.items.indices.toList()) { "${ranking.id}: dealt order must be a permutation" }
    }
}

/** What the player locked in: [order] holds indices into the ranking's items, first place first. */
data class RankingResult(val ranking: Ranking, val dealt: List<Int>, val order: List<Int>) {
    init {
        require(order.sorted() == ranking.items.indices.toList()) { "${ranking.id}: order must be a permutation" }
        require(dealt.size == order.size) { "${ranking.id}: dealt and final orders differ in size" }
    }

    /** How many places hold a different item than when the card was dealt. */
    val moved: Int get() = order.indices.count { order[it] != dealt[it] }

    val first: Localized get() = ranking.items[order.first()]
    val last: Localized get() = ranking.items[order.last()]
}

/** Moves the element at [from] to [to], shifting the ones in between. Out-of-range moves return the list as is. */
fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices || from == to) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

/** How many cards a round deals. [size] null means every card. */
enum class RoundLength(val size: Int?) {
    Short(3),
    Medium(6),
    Everything(null),
}

data class Verdict(val title: Localized, val description: Localized)

/** Every verdict the summary can hand out, by how much the player rearranged what they were dealt. */
data class VerdictCopy(
    val asDealt: Verdict,
    val lightTouch: Verdict,
    val strongOpinions: Verdict,
    val totalOverhaul: Verdict,
) {
    val all: List<Verdict> get() = listOf(asDealt, lightTouch, strongOpinions, totalOverhaul)
}

data class Summary(
    val results: List<RankingResult>,
    /** Share of all places the player changed, 0..1. */
    val rearranged: Float,
    val verdict: Verdict,
)
