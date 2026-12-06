package com.neteinstein.moralhazard.core.audience

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AudienceTest {
    private data class Card(val id: String, override val audience: Set<Audience> = emptySet()) : AudienceTagged

    private val cards = listOf(
        Card("nobody"),
        Card("dwarf", setOf(Audience.Dwarfism)),
        Card("dwarf-and-fat", setOf(Audience.Dwarfism, Audience.Obesity)),
        Card("roma", setOf(Audience.Roma)),
    )

    @Test
    fun nothingHiddenKeepsEveryCard() {
        assertSame(cards, cards.visibleTo(emptySet()))
    }

    @Test
    fun aCardIsHiddenWhenAnyOfItsGroupsIs() {
        assertEquals(listOf("nobody", "dwarf", "roma"), cards.visibleTo(setOf(Audience.Obesity)).map { it.id })
        assertEquals(listOf("nobody", "roma"), cards.visibleTo(setOf(Audience.Dwarfism)).map { it.id })
        assertEquals(listOf("nobody"), cards.visibleTo(Audience.entries.toSet()).map { it.id })
    }

    @Test
    fun everyGroupIsWrittenInEveryLanguage() {
        Audience.entries.forEach { audience ->
            assertTrue(audience.label.isComplete, "$audience label")
            audience.examples?.let { assertTrue(it.isComplete, "$audience examples") }
        }
        assertEquals(Audience.entries.size, Audience.entries.map { it.label.en }.toSet().size, "labels are distinct")
    }

    @Test
    fun theGroupsAskedForComeFirst() {
        assertEquals(listOf(Audience.Dwarfism, Audience.Roma, Audience.Obesity), Audience.entries.take(3))
    }

    @Test
    fun theSessionStartsWithEverythingShownAndRemembersTheChoice() {
        val repository = SessionAudienceRepository()
        val observe = ObserveHiddenAudienceUseCase(repository)
        val set = SetHiddenAudienceUseCase(repository)
        assertEquals(emptySet(), observe().value)

        set(setOf(Audience.Roma, Audience.Obesity))
        assertEquals(setOf(Audience.Roma, Audience.Obesity), observe().value)

        set(emptySet())
        assertEquals(emptySet(), observe().value)
    }

    @Test
    fun laterChangesToTheCallersSetDontLeakIn() {
        val repository = SessionAudienceRepository()
        val groups = mutableSetOf(Audience.Roma)
        repository.setHidden(groups)
        groups += Audience.Women
        assertEquals(setOf(Audience.Roma), repository.hidden.value)
    }
}
