package com.neteinstein.moralhazard.core.audience

import com.neteinstein.moralhazard.core.i18n.Localized

/**
 * The groups of people the cards talk about. After the age gate (and from Settings) the players can hide
 * every card about some of them for the rest of the session, e.g. because someone at the table belongs to
 * one. The checklist shows them in this order. [examples] says what falls under a group whose name alone
 * doesn't, and is null when the name says it all.
 *
 * The tags themselves are content: each game's data layer maps its card ids to the groups they're about.
 */
enum class Audience(val label: Localized, val examples: Localized? = null) {
    Dwarfism(Localized(en = "People with dwarfism", pt = "Pessoas com nanismo")),
    Roma(Localized(en = "Roma people", pt = "Pessoas ciganas")),
    Obesity(Localized(en = "Fat or obese people", pt = "Pessoas gordas ou obesas")),
    PhysicalDisability(
        Localized(en = "People with physical disabilities", pt = "Pessoas com deficiência física"),
        Localized(en = "Wheelchair users, amputees, tics, seizures", pt = "Cadeira de rodas, amputações, tiques, convulsões"),
    ),
    BlindOrDeaf(Localized(en = "Blind or deaf people", pt = "Pessoas cegas ou surdas")),
    IntellectualDisability(
        Localized(en = "People with intellectual disabilities", pt = "Pessoas com deficiência intelectual"),
        Localized(en = "Down syndrome, low IQ", pt = "Síndrome de Down, QI baixo"),
    ),
    Autism(Localized(en = "Autistic people", pt = "Pessoas autistas")),
    MentalHealth(
        Localized(en = "People with mental illness", pt = "Pessoas com doença mental"),
        Localized(en = "Depression, anxiety, burnout, ADHD, psychosis", pt = "Depressão, ansiedade, burnout, PHDA, psicose"),
    ),
    VisibleDifferences(
        Localized(en = "People who look different", pt = "Pessoas com aparência diferente"),
        Localized(
            en = "Scars, facial palsy, vitiligo, albinism, height, tattoos, 'ugliness'",
            pt = "Cicatrizes, paralisia facial, vitiligo, albinismo, altura, tatuagens, 'fealdade'",
        ),
    ),
    OlderPeople(
        Localized(en = "Older people", pt = "Pessoas idosas"),
        Localized(en = "Old age, dementia", pt = "Velhice, demência"),
    ),
    EthnicMinorities(
        Localized(en = "Black people and ethnic minorities", pt = "Pessoas negras e minorias étnicas"),
        Localized(en = "Race, racism, racial quotas, colonialism", pt = "Raça, racismo, quotas raciais, colonialismo"),
    ),
    Immigrants(
        Localized(en = "Immigrants and refugees", pt = "Imigrantes e refugiados"),
        Localized(en = "Foreign accents and names, asylum", pt = "Sotaques e nomes estrangeiros, asilo"),
    ),
    Muslims(Localized(en = "Muslims", pt = "Muçulmanos")),
    JewishPeople(
        Localized(en = "Jewish people", pt = "Pessoas judias"),
        Localized(en = "The Holocaust", pt = "O Holocausto"),
    ),
    ReligiousPeople(
        Localized(en = "Religious people", pt = "Pessoas religiosas"),
        Localized(en = "Evangelicals, Jehovah's Witnesses, faith in general", pt = "Evangélicos, Testemunhas de Jeová, a fé em geral"),
    ),
    LgbPeople(Localized(en = "Gay, lesbian and bisexual people", pt = "Pessoas gays, lésbicas e bissexuais")),
    TransPeople(
        Localized(en = "Trans people", pt = "Pessoas trans"),
        Localized(en = "Transition, puberty blockers, trans athletes", pt = "Transição, bloqueadores da puberdade, atletas trans"),
    ),
    GenderNonConforming(
        Localized(en = "Gender non-conforming people", pt = "Pessoas de género não conforme"),
        Localized(
            en = "Effeminate men, masculine women, men in make-up",
            pt = "Homens efeminados, mulheres masculinas, homens maquilhados"
        ),
    ),
    Women(
        Localized(en = "Women", pt = "Mulheres"),
        Localized(en = "Women bosses, gender quotas, sex differences", pt = "Mulheres chefes, quotas de género, diferenças entre sexos"),
    ),
    PoorOrHomeless(
        Localized(en = "Poor or homeless people", pt = "Pessoas pobres ou sem-abrigo"),
        Localized(en = "Poverty, benefits, working class", pt = "Pobreza, subsídios, classe trabalhadora"),
    ),
    Addiction(
        Localized(en = "People with addictions", pt = "Pessoas com dependências"),
        Localized(en = "Drugs, alcohol, recovery", pt = "Drogas, álcool, recuperação"),
    ),
    ;

    companion object {
        /**
         * For cards about disability in general ("your favourite disability joke"): they are hidden as soon as
         * any of these groups is.
         */
        val DISABILITY: Set<Audience> = setOf(Dwarfism, PhysicalDisability, BlindOrDeaf, IntellectualDisability, Autism)
    }
}

/** A card that can be about some [Audience]s. Cards about nobody in particular have an empty [audience]. */
interface AudienceTagged {
    val audience: Set<Audience>
}

/** The cards that are about none of the [hidden] groups. */
fun <T : AudienceTagged> List<T>.visibleTo(hidden: Set<Audience>): List<T> =
    if (hidden.isEmpty()) this else filter { card -> card.audience.none { it in hidden } }
