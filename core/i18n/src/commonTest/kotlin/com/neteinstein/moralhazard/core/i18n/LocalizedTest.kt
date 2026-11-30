package com.neteinstein.moralhazard.core.i18n

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalizedTest {
    @Test
    fun picksTheVariantForEachLanguage() {
        val text = Localized(en = "Hell", pt = "Inferno")
        assertEquals("Hell", text[AppLanguage.En])
        assertEquals("Inferno", text[AppLanguage.Pt])
    }

    @Test
    fun singleTextIsTheSameEverywhere() {
        val name = Localized("Moral Hazard")
        AppLanguage.entries.forEach { assertEquals("Moral Hazard", name[it]) }
    }

    @Test
    fun mapTransformsEveryVariant() {
        val heading = Localized(en = "Here lies {name}", pt = "Aqui jaz {name}").map { it.replace("{name}", "Ana") }
        assertEquals(Localized(en = "Here lies Ana", pt = "Aqui jaz Ana"), heading)
    }

    @Test
    fun completenessRequiresEveryVariant() {
        assertTrue(Localized("a", "b").isComplete)
        assertFalse(Localized("a", " ").isComplete)
    }
}
