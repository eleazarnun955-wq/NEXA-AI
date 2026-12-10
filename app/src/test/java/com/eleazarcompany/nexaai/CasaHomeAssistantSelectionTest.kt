package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class CasaHomeAssistantSelectionTest {
    private val entities = listOf(
        "light.sala" to "Luz sala",
        "light.sala_2" to "Luz sala secundaria",
        "light.cocina" to "Cocina"
    )

    @Test fun exactFriendlyNameSelectsOnlyOneEntity() {
        assertEquals(listOf("light.sala"), selectEntityIds(entities, "Luz sala"))
    }

    @Test fun partialNameDoesNotSelectSeveralDevices() {
        assertEquals(emptyList<String>(), selectEntityIds(entities, "sala"))
    }

    @Test fun ambiguousExactNamesAreRejected() {
        val duplicate = listOf("light.a" to "Sala", "light.b" to "Sala")
        assertEquals(emptyList<String>(), selectEntityIds(duplicate, "Sala"))
    }

    @Test fun explicitAllSelectsEveryEntity() {
        assertEquals(listOf("light.sala", "light.sala_2", "light.cocina"), selectEntityIds(entities, "todas"))
    }
}
