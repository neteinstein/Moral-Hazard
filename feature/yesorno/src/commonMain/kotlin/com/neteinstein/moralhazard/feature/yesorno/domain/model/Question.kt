package com.neteinstein.moralhazard.feature.yesorno.domain.model

import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.AudienceTagged
import com.neteinstein.moralhazard.core.i18n.Localized

/**
 * One card of the pack. [answers] are the choices on the card (Yes / No, or the alternatives the question
 * names); an empty list means an open question that can only be answered out loud.
 */
data class Question(
    val id: String,
    val text: Localized,
    val answers: List<Localized>,
    /** The groups this card is about, for the session's audience filter. Set by the repository. */
    override val audience: Set<Audience> = emptySet(),
) : AudienceTagged {
    init {
        require(answers.size <= MAX_ANSWERS) { "$id: at most $MAX_ANSWERS answers" }
        require(answers.size != 1) { "$id: a single answer is not a choice" }
    }

    val isOpen: Boolean get() = answers.isEmpty()

    companion object {
        const val MAX_ANSWERS = 4
    }
}

/** A card dealt into a round, with the line that asks the player to justify the answer. */
data class DealtQuestion(val question: Question, val why: Localized)

/** What the player did with a card: picked [answer] (null for an open question answered out loud), or passed. */
data class Response(val question: Question, val answer: Localized?, val passed: Boolean = false) {
    init {
        require(!(passed && answer != null)) { "a pass has no answer" }
        require(answer == null || answer in question.answers) { "${question.id}: answer not on the card" }
    }
}

/** How many cards a round deals. [size] null means the whole pack. */
enum class RoundLength(val size: Int?) {
    Short(5),
    Medium(10),
    Long(20),
    Everything(null),
}

data class Verdict(val title: Localized, val description: Localized)

/** Every verdict the summary can hand out, by how often the player passed. Content, so it lives in the data layer. */
data class VerdictCopy(
    val openBook: Verdict,
    val mostlyHonest: Verdict,
    val selectiveMemory: Verdict,
    val pleadTheFifth: Verdict,
) {
    val all: List<Verdict> get() = listOf(openBook, mostlyHonest, selectiveMemory, pleadTheFifth)
}

/** The end-of-round summary. */
data class Summary(
    val total: Int,
    val answered: Int,
    val passed: Int,
    /** How many times the player said "Yes" to a plain yes/no card, and how many such cards they answered. */
    val yes: Int,
    val yesNoAnswered: Int,
    val verdict: Verdict,
)
