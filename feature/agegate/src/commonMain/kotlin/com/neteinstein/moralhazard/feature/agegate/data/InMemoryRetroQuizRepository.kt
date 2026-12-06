package com.neteinstein.moralhazard.feature.agegate.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroObject
import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroQuestion
import com.neteinstein.moralhazard.feature.agegate.domain.repository.RetroQuizRepository

/** The "What is this?" quiz after the age question. Original writing: the decoys are meant to be wrong. */
class InMemoryRetroQuizRepository : RetroQuizRepository {
    override fun questions(): List<RetroQuestion> = QUESTIONS

    private companion object {
        fun t(en: String, pt: String) = Localized(en = en, pt = pt)

        val QUESTIONS = listOf(
            RetroQuestion(
                RetroObject.FloppyDisk,
                answer = t("A floppy disk", "Uma disquete"),
                decoys = listOf(
                    t("A 3D-printed \"save\" icon", "Um ícone de \"guardar\" impresso em 3D"),
                    t("A coaster for very small drinks", "Uma base para copos muito pequenos"),
                    t("A case for a square phone", "Uma capa para um telemóvel quadrado"),
                ),
            ),
            RetroQuestion(
                RetroObject.Cassette,
                answer = t("A cassette tape", "Uma cassete"),
                decoys = listOf(
                    t("A robot face with two eyes", "A cara de um robô com dois olhos"),
                    t("A machine for sharpening pencils", "Uma máquina de afiar lápis"),
                    t("A USB stick for giants", "Uma pen USB para gigantes"),
                ),
            ),
            RetroQuestion(
                RetroObject.Walkman,
                answer = t("A Walkman", "Um Walkman"),
                decoys = listOf(
                    t("A Bluetooth speaker with a cable", "Uma coluna Bluetooth com fio"),
                    t("A smartphone with a single app", "Um smartphone com uma app só"),
                    t("A portable sandwich toaster", "Uma tostadeira portátil"),
                ),
            ),
            RetroQuestion(
                RetroObject.RotaryPhone,
                answer = t("A rotary phone", "Um telefone de disco"),
                decoys = listOf(
                    t("A finger gym", "Um ginásio para dedos"),
                    t("A safe for receipts", "Um cofre para talões"),
                    t("A turntable for lift music", "Um gira-discos para música de elevador"),
                ),
            ),
            RetroQuestion(
                RetroObject.VhsTape,
                answer = t("A VHS tape", "Uma cassete VHS"),
                decoys = listOf(
                    t("An e-reader with one book on it", "Um e-reader com um livro só"),
                    t("A router without wi-fi", "Um router sem wi-fi"),
                    t("A dark-chocolate bar, not for eating", "Uma tablete de chocolate negro que não se come"),
                ),
            ),
        )
    }
}
