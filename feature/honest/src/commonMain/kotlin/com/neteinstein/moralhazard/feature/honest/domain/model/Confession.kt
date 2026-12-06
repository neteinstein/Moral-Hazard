package com.neteinstein.moralhazard.feature.honest.domain.model

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.AudienceTagged
import com.neteinstein.moralhazard.core.i18n.Localized

/** One card: a confession the player has to make out loud. */
data class Confession(
    val id: String,
    val text: Localized,
    /** The groups this card is about, for the session's audience filter. Set by the repository. */
    override val audience: Set<Audience> = emptySet(),
) : AudienceTagged

/** A card dealt into a round, with the line that hands the judgement to the room. */
data class DealtConfession(val confession: Confession, val roomPrompt: Localized)

/** How the room took a confession. */
enum class Reaction {
    /** The room bought it. */
    Believed,

    /** The room thinks it was sanitised, invented or suspiciously convenient. */
    Doubted,

    /** The player pleaded the fifth and confessed nothing. */
    Passed,
}

data class Response(val confession: Confession, val reaction: Reaction)

/** How many cards a round deals. [size] null means the whole pack. */
enum class RoundLength(val size: Int?) {
    Short(5),
    Medium(10),
    Long(20),
    Everything(null),
}

data class Verdict(val title: Localized, val description: Localized)

/** Every verdict the summary can hand out. Content, so it lives in the data layer. */
data class VerdictCopy(
    val brutallyHonest: Verdict,
    val selectivelySincere: Verdict,
    val professionalLiar: Verdict,
    val witnessProtection: Verdict,
) {
    val all: List<Verdict> get() = listOf(brutallyHonest, selectivelySincere, professionalLiar, witnessProtection)
}

data class Summary(
    val total: Int,
    val believed: Int,
    val doubted: Int,
    val passed: Int,
    val verdict: Verdict,
) {
    /** Share of the confessions actually made that the room believed, 0..1. */
    val credibility: Float get() = if (believed + doubted == 0) 0f else believed.toFloat() / (believed + doubted)
}
