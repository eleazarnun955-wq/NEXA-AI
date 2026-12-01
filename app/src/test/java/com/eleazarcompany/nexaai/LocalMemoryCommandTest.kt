package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalMemoryCommandTest {
    @Test fun parsesSpanishForgetCommands() {
        assertEquals("mi color favorito es azul", LocalMemoryCommand.forgetTarget("NEXA, olvida que mi color favorito es azul"))
        assertEquals("mi ciudad es Juárez", LocalMemoryCommand.forgetTarget("borra recuerdo mi ciudad es Juárez"))
        assertEquals("mi apodo es Alex", LocalMemoryCommand.forgetTarget("quita de mi memoria mi apodo es Alex"))
    }

    @Test fun parsesSpecificMemorySearchRequests() {
        assertEquals("mi color favorito", LocalMemoryCommand.searchTarget("NEXA, busca en mis recuerdos mi color favorito"))
        assertEquals("mi ciudad", LocalMemoryCommand.searchTarget("¿Qué recuerdas sobre mi ciudad?"))
        assertEquals(null, LocalMemoryCommand.searchTarget("¿Qué recuerdas?"))
        assertEquals(null, LocalMemoryCommand.searchTarget("¿Cómo funciona la memoria?"))
    }

    @Test fun leavesOrdinaryQuestionsAlone() {
        assertNull(LocalMemoryCommand.forgetTarget("¿Qué recuerdas de mi?"))
        assertNull(LocalMemoryCommand.forgetTarget("Olvida mis recuerdos"))
        assertNull(LocalMemoryCommand.forgetTarget("¿Cómo funciona la memoria?"))
    }

    @Test fun incompleteForgetCommandDoesNotProduceAnEmptyTarget() {
        assertNull(LocalMemoryCommand.forgetTarget("NEXA, olvida que"))
    }

    @Test fun clearAllRequiresAnExplicitConfirmationPhrase() {
        assertEquals(true, LocalMemoryCommand.isClearAllRequest("NEXA, olvida mis recuerdos"))
        assertEquals(false, LocalMemoryCommand.isClearAllRequest("No quiero que olvides mis recuerdos"))
        assertEquals(false, LocalMemoryCommand.isClearAllRequest("¿Por qué NEXA olvida mis recuerdos?"))
        assertEquals(true, LocalMemoryCommand.isClearAllConfirmation("confirmo borrar todos mis recuerdos"))
        assertEquals(false, LocalMemoryCommand.isClearAllConfirmation("si"))
        assertEquals(true, LocalMemoryCommand.isClearAllCancellation("NEXA, cancelar borrado de memoria"))
    }
}
