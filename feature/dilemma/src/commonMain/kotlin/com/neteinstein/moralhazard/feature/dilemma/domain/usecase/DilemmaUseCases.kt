package com.neteinstein.moralhazard.feature.dilemma.domain.usecase

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Dilemma
import com.neteinstein.moralhazard.feature.dilemma.domain.model.SoulVerdict
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository
import kotlin.random.Random

/** Deals a shuffled round of distinct dilemmas. */
class StartDilemmaRoundUseCase(
    private val repository: DilemmaRepository,
    private val random: Random,
) {
    operator fun invoke(size: Int = ROUND_SIZE): List<Dilemma> = repository.dilemmas().shuffled(random).take(size)

    companion object {
        const val ROUND_SIZE = 8
    }
}

/** Turns accumulated corruption into a verdict, relative to the worst you could have done. */
class JudgeSoulUseCase {
    operator fun invoke(corruption: Int, maxCorruption: Int): SoulVerdict {
        val ratio = if (maxCorruption <= 0) 0f else corruption.toFloat() / maxCorruption
        return when {
            corruption <= 0 -> SoulVerdict(
                Localized(en = "Suspiciously Saintly", pt = "Suspeitamente Santo"),
                Localized(
                    en = "Not one bad choice. Either you're a saint or you're lying. Heaven has opened an investigation.",
                    pt = "Nem uma má escolha. Ou és santo ou estás a mentir. O Céu abriu um inquérito.",
                ),
            )

            ratio < 0.25f -> SoulVerdict(
                Localized(en = "Mostly Harmless", pt = "Quase Inofensivo"),
                Localized(
                    en = "A few smudges on an otherwise clean soul. You'd return a shopping trolley, probably.",
                    pt = "Umas manchas numa alma de resto limpa. Devolverias o carrinho das compras, provavelmente.",
                ),
            )

            ratio < 0.5f -> SoulVerdict(
                Localized(en = "Morally Flexible", pt = "Moralmente Flexível"),
                Localized(
                    en = "You bend, you don't break. Ethically, you're a yoga instructor.",
                    pt = "Dobras, mas não partes. Eticamente, és instrutor de ioga.",
                ),
            )

            ratio < 0.75f -> SoulVerdict(
                Localized(en = "HR Has Been Notified", pt = "Os RH Foram Notificados"),
                Localized(
                    en = "Your choices have been forwarded to several departments, one of them below ground level.",
                    pt = "As tuas escolhas foram reencaminhadas para vários departamentos, um deles abaixo do rés-do-chão.",
                ),
            )

            else -> SoulVerdict(
                Localized(en = "Management Material", pt = "Material de Chefia"),
                Localized(
                    en = "Downstairs has reviewed your application and would like to offer you a corner office. It's warm.",
                    pt = "Lá em baixo analisaram a tua candidatura e querem oferecer-te um gabinete de canto. É quentinho.",
                ),
            )
        }
    }
}
