package com.neteinstein.moralhazard.feature.settings.domain.model

import com.neteinstein.moralhazard.core.i18n.AppLanguage

enum class LanguageMode {
    System,
    English,
    Portuguese,
    ;

    /**
     * Resolves the mode against the platform's language. [systemLanguageCode] is an ISO 639 code such as
     * "pt" or "en-GB"; anything that isn't Portuguese falls back to English.
     */
    fun resolve(systemLanguageCode: String): AppLanguage = when (this) {
        English -> AppLanguage.En
        Portuguese -> AppLanguage.Pt
        System -> if (systemLanguageCode.lowercase().startsWith("pt")) AppLanguage.Pt else AppLanguage.En
    }
}
