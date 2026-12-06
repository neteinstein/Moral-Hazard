package com.neteinstein.moralhazard.feature.dilemma.domain.model

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.AudienceTagged
import com.neteinstein.moralhazard.core.i18n.Localized

/** The packs the dilemmas come from. */
enum class Deck {
    /** Two equally competent candidates who differ in one visible or social trait. */
    Prejudice,

    /** Dilemmas with no clean way out: every option sacrifices something. */
    Moral,

    /** Uncomfortable questions people usually only answer in their heads. Valued like [Moral]. */
    Taboo,
}

/** The value an option in the [Deck.Moral] and [Deck.Taboo] decks puts first. Used to sketch the player's hierarchy of values. */
enum class MoralValue {
    /** Family, friends, the people who are "yours". */
    Loyalty,

    /** Law, truth, duty, keeping your word. */
    Principle,

    /** Easing the suffering of the person in front of you. */
    Compassion,

    /** The numbers: more lives, better outcomes, the bigger picture. */
    GreaterGood,

    /** Equality, merit, justice for whoever is worse off. */
    Fairness,

    /** Your own skin, comfort or interests (or your institution's). */
    SelfInterest,
}

data class DilemmaOption(
    val text: Localized,
    /** Only in the [Deck.Moral] and [Deck.Taboo] decks: the value this option puts first. */
    val value: MoralValue? = null,
    /** Only in the [Deck.Prejudice] deck: true for the candidate who fits the social "norm". */
    val normative: Boolean = false,
)

data class Dilemma(
    val id: String,
    val deck: Deck,
    val title: Localized,
    val prompt: Localized,
    val options: List<DilemmaOption>,
    /** The groups this card is about, for the session's audience filter. Set by the repository. */
    override val audience: Set<Audience> = emptySet(),
) : AudienceTagged {
    init {
        require(options.size in MIN_OPTIONS..MAX_OPTIONS) { "$id: needs $MIN_OPTIONS..$MAX_OPTIONS options" }
        when (deck) {
            Deck.Prejudice -> {
                require(options.all { it.value == null }) { "$id: prejudice options carry no moral value" }
                require(options.count { it.normative } <= 1) { "$id: at most one normative candidate" }
            }

            Deck.Moral, Deck.Taboo -> {
                require(options.all { it.value != null }) { "$id: every option needs a value" }
                require(options.none { it.normative }) { "$id: valued options are never normative" }
            }
        }
    }

    /** True when one of the candidates is the "normative" one, so picking them says something. */
    val hasNorm: Boolean get() = options.any { it.normative }

    companion object {
        const val MIN_OPTIONS = 2
        const val MAX_OPTIONS = 3
    }
}

/** A dilemma dealt into a round (options already shuffled) plus the question to sit with after answering. */
data class RoundCard(val dilemma: Dilemma, val reflection: Localized)

/** What the player did with one dilemma. A null [option] means they refused to choose. */
data class Answer(val dilemma: Dilemma, val option: DilemmaOption?) {
    val refused: Boolean get() = option == null
}

data class Verdict(val title: Localized, val description: Localized)

/** Every verdict the portrait can hand out. Content, so it lives in the data layer. */
data class VerdictCopy(
    /** Prejudice deck, by how often the "normative" candidate won: rarely, about half, mostly, almost always. */
    val againstTheGrain: Verdict,
    val splitDownTheMiddle: Verdict,
    val comfortZone: Verdict,
    val factorySettings: Verdict,
    /** Moral and Taboo decks: the value that won most often, or [torn] when there's a tie at the top. */
    val values: Map<MoralValue, Verdict>,
    val torn: Verdict,
    /** Refusing often, or refusing everything. */
    val fenceSitter: Verdict,
    val conscientiousObjector: Verdict,
) {
    init {
        require(values.keys == MoralValue.entries.toSet()) { "every value needs a verdict" }
    }

    val all: List<Verdict>
        get() = listOf(againstTheGrain, splitDownTheMiddle, comfortZone, factorySettings, torn, fenceSitter, conscientiousObjector) +
            values.values
}

/** The end-of-round summary. Sections are null when the round had nothing to say about them. */
data class Portrait(
    val total: Int,
    val refused: Int,
    /** Prejudice deck: how often the player picked the "normative" candidate when there was one. */
    val norm: NormLeaning?,
    /** Moral and Taboo decks: how many times each value won, most chosen first. Zero counts included. */
    val values: List<ValueCount>,
    val valueVerdict: Verdict?,
    val refusalVerdict: Verdict?,
)

data class NormLeaning(val picked: Int, val eligible: Int, val verdict: Verdict) {
    val fraction: Float get() = if (eligible == 0) 0f else picked.toFloat() / eligible
}

data class ValueCount(val value: MoralValue, val count: Int)
