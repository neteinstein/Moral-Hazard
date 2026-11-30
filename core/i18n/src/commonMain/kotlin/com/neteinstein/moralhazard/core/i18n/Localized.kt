package com.neteinstein.moralhazard.core.i18n

/** Languages the app ships. Add a value here and a field to [Localized] to support another one. */
enum class AppLanguage { En, Pt }

/**
 * A piece of user-facing text in every supported language. Plain Kotlin (no Compose), so domain models and
 * content repositories can carry it; the UI picks the variant for the current language.
 */
data class Localized(val en: String, val pt: String) {
    /** Same text in every language, for names, numbers and test fixtures. */
    constructor(text: String) : this(text, text)

    operator fun get(language: AppLanguage): String = when (language) {
        AppLanguage.En -> en
        AppLanguage.Pt -> pt
    }

    /** Applies [transform] to every language variant, e.g. to fill in a placeholder. */
    fun map(transform: (String) -> String): Localized = Localized(transform(en), transform(pt))

    /** True when no language variant is blank. Content repositories assert this. */
    val isComplete: Boolean get() = en.isNotBlank() && pt.isNotBlank()
}
