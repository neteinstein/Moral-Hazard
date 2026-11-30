package com.neteinstein.moralhazard.feature.epitaph.domain.usecase

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.epitaph.domain.model.Epitaph
import com.neteinstein.moralhazard.feature.epitaph.domain.repository.EpitaphRepository
import kotlin.random.Random

/** Mad-libs a tombstone. Never repeats the previous body back-to-back, so every tap feels new. */
class GenerateEpitaphUseCase(
    private val repository: EpitaphRepository,
    private val random: Random,
) {
    operator fun invoke(name: String, previous: Epitaph? = null): Epitaph {
        val fragments = repository.fragments()
        val bodies = fragments.bodies.filterNot { it == previous?.body }.ifEmpty { fragments.bodies }
        val cleaned = sanitizeName(name)
        // A blank name gets the polite default in each language; a real name is the same everywhere.
        val shownName = if (cleaned.isEmpty()) DEFAULT_NAME else Localized(cleaned)
        val opener = fragments.openers.random(random)
        return Epitaph(
            heading = Localized(
                en = opener.en.replace(NAME_TOKEN, shownName.en),
                pt = opener.pt.replace(NAME_TOKEN, shownName.pt),
            ),
            body = bodies.random(random),
            dates = fragments.dates.random(random),
            closer = fragments.closers.random(random),
        )
    }

    companion object {
        const val NAME_TOKEN = "{name}"
        const val MAX_NAME_LENGTH = 24
        val DEFAULT_NAME = Localized(en = "Our Dear Player", pt = "O Nosso Querido Jogador")

        /** Trims, collapses whitespace and caps length. Blank names come back empty. */
        fun sanitizeName(raw: String): String {
            val cleaned = raw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ")
            return cleaned.take(MAX_NAME_LENGTH).trimEnd()
        }
    }
}
