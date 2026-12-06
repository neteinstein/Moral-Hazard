package com.neteinstein.moralhazard.feature.agegate.domain.model

import com.neteinstein.moralhazard.core.i18n.Localized

/**
 * Objects from before the players' time. After someone says they're an adult, the quiz draws them one by one
 * and asks what each is: anyone over 18 has met at least one. One right answer lets them in.
 */
enum class RetroObject { FloppyDisk, Cassette, Walkman, RotaryPhone, VhsTape }

/** A question of the quiz: [answer] is what the drawn [item] really is, [decoys] the wrong answers on offer. */
data class RetroQuestion(val item: RetroObject, val answer: Localized, val decoys: List<Localized>) {
    init {
        require(decoys.size == DECOYS) { "$item: needs $DECOYS decoys" }
        require(answer !in decoys && decoys.toSet().size == DECOYS) { "$item: answers must be distinct" }
    }

    companion object {
        const val DECOYS = 3
    }
}

/** A question dealt into the quiz: every answer, shuffled, and the index of the right one. */
data class DealtRetroQuestion(val item: RetroObject, val answers: List<Localized>, val correct: Int) {
    init {
        require(correct in answers.indices) { "$item: the right answer must be on offer" }
    }
}
