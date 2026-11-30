package com.neteinstein.moralhazard.feature.devilsdeal.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.devilsdeal.domain.model.Deal
import com.neteinstein.moralhazard.feature.devilsdeal.domain.repository.DealRepository
import com.neteinstein.moralhazard.feature.devilsdeal.domain.repository.HighScoreRepository
import com.russhwolf.settings.Settings

/** Original copy, authored in-repo (see AGENTS.md "Content"). */
class InMemoryDealRepository : DealRepository {
    override fun deals(): List<Deal> = DEALS

    private companion object {
        val DEALS = listOf(
            Deal(
                "hair",
                Localized(en = "Perfect hair. Forever.", pt = "Cabelo perfeito. Para sempre."),
                Localized(en = "Including in the coffin. Especially in the coffin.", pt = "Incluindo no caixão. Sobretudo no caixão."),
                soulCost = 10,
                reward = 30,
            ),
            Deal(
                "queues",
                Localized(en = "Never wait in a queue again.", pt = "Nunca mais esperar numa fila."),
                Localized(en = "Everyone ahead of you simply stops existing. Don't look back.", pt = "Quem está à tua frente simplesmente deixa de existir. Não olhes para trás."),
                soulCost = 25,
                reward = 60,
            ),
            Deal(
                "arguments",
                Localized(en = "Win every argument.", pt = "Ganhar todas as discussões."),
                Localized(en = "Nobody ever speaks to you again, which technically counts as winning.", pt = "Ninguém volta a falar contigo, o que tecnicamente conta como ganhar."),
                soulCost = 15,
                reward = 40,
            ),
            Deal(
                "followers",
                Localized(en = "A million devoted followers.", pt = "Um milhão de seguidores dedicados."),
                Localized(en = "They follow you. Physically. Everywhere. Especially at night.", pt = "Seguem-te. Fisicamente. Para todo o lado. Sobretudo à noite."),
                soulCost = 20,
                reward = 55,
            ),
            Deal(
                "wifi",
                Localized(en = "Flawless Wi-Fi, anywhere.", pt = "Wi-Fi perfeito, em qualquer lado."),
                Localized(en = "Including Hell. The password changes hourly and is in Latin.", pt = "Incluindo o Inferno. A palavra-passe muda de hora a hora e é em latim."),
                soulCost = 5,
                reward = 15,
            ),
            Deal(
                "enemies",
                Localized(en = "The downfall of all your enemies.", pt = "A queda de todos os teus inimigos."),
                Localized(en = "Delivered gradually over forty years. No refunds on schadenfreude.", pt = "Entregue aos poucos ao longo de quarenta anos. Não se devolve o prazer da desgraça alheia."),
                soulCost = 30,
                reward = 70,
            ),
            Deal(
                "animals",
                Localized(en = "The ability to talk to animals.", pt = "Conseguir falar com os animais."),
                Localized(en = "They have opinions about you. All of them are bad. The cat started it.", pt = "Têm opiniões sobre ti. São todas más. Foi o gato que começou."),
                soulCost = 10,
                reward = 20,
            ),
            Deal(
                "tired",
                Localized(en = "Never feel tired again.", pt = "Nunca mais te sentires cansado."),
                Localized(en = "You also never sleep again. You just lie there. Eight hours. Every night. Thinking.", pt = "Também nunca mais dormes. Ficas só deitado. Oito horas. Todas as noites. A pensar."),
                soulCost = 25,
                reward = 45,
            ),
            Deal(
                "dream-job",
                Localized(en = "Your dream job.", pt = "O emprego dos teus sonhos."),
                Localized(en = "As dreamt by your manager. You're the intern. Eternally.", pt = "Tal como o teu chefe o sonhou. És o estagiário. Eternamente."),
                soulCost = 15,
                reward = 25,
            ),
            Deal(
                "youth",
                Localized(en = "Eternal youth.", pt = "Juventude eterna."),
                Localized(en = "You'll be carded at your own funeral. And at your grandchildren's.", pt = "Vão pedir-te o BI no teu próprio funeral. E no dos teus netos."),
                soulCost = 35,
                reward = 90,
            ),
            Deal(
                "coffee",
                Localized(en = "A lifetime supply of coffee.", pt = "Café para o resto da vida."),
                Localized(en = "Your lifetime is now measured in coffees. Choose your cup size wisely.", pt = "A tua vida passa a medir-se em cafés. Escolhe bem o tamanho da chávena."),
                soulCost = 5,
                reward = 10,
            ),
            Deal(
                "parking",
                Localized(en = "A perfect parking spot, every time.", pt = "Um lugar de estacionamento perfeito, sempre."),
                Localized(en = "Always right outside a cemetery. They're saving you a space.", pt = "Sempre mesmo à porta de um cemitério. Estão a guardar-te um lugar."),
                soulCost = 10,
                reward = 25,
            ),
            Deal(
                "remembered",
                Localized(en = "To be remembered forever.", pt = "Ser recordado para sempre."),
                Localized(en = "As a cautionary tale. With diagrams. Taught in schools.", pt = "Como exemplo do que não fazer. Com esquemas. Ensinado nas escolas."),
                soulCost = 20,
                reward = 50,
            ),
            Deal(
                "money",
                Localized(en = "Infinite money.", pt = "Dinheiro infinito."),
                Localized(en = "In a currency discontinued in 1873. The exchange desk is downstairs.", pt = "Numa moeda que acabou em 1873. O balcão de câmbio é lá em baixo."),
                soulCost = 30,
                reward = 35,
            ),
            Deal(
                "plants",
                Localized(en = "Your houseplants will never die.", pt = "As tuas plantas nunca morrem."),
                Localized(en = "Something has to. Every time a leaf should wilt, you lose a little. You'll barely notice.", pt = "Alguma coisa tem de morrer. Sempre que uma folha devia murchar, perdes um bocadinho. Mal vais notar."),
                soulCost = 15,
                reward = 20,
            ),
            Deal(
                "secrets",
                Localized(en = "Know everyone's secrets.", pt = "Saber os segredos de toda a gente."),
                Localized(en = "Including what your parents really think of you. Starting now. Oh dear.", pt = "Incluindo o que os teus pais pensam mesmo de ti. A partir de agora. Ai, ai."),
                soulCost = 25,
                reward = 65,
            ),
        )
    }
}

/** Best score in platform key-value storage. */
class SettingsHighScoreRepository(private val settings: Settings) : HighScoreRepository {
    override fun bestScore(): Int = settings.getInt(KEY_BEST_SCORE, 0)

    override fun saveBestScore(score: Int) = settings.putInt(KEY_BEST_SCORE, score)

    private companion object {
        const val KEY_BEST_SCORE = "devilsdeal.best_score"
    }
}
