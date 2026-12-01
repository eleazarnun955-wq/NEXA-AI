package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class ExplicitMemoryMatcherTest {
    @Test fun retrievesOnlyMemoriesRelatedToTheCurrentQuestion() {
        val memories = listOf(
            "Mi ciudad es Juárez",
            "Mi color favorito es azul",
            "Tengo un perro llamado Max"
        )
        assertEquals(
            listOf("Mi ciudad es Juárez"),
            ExplicitMemoryMatcher.relevant("¿Cuál es mi ciudad?", memories)
        )
    }

    @Test fun ranksMoreRelevantMemoriesBeforePartialMatches() {
        val memories = listOf(
            "Mi carro es un Nissan",
            "Mi carro Nissan Versa es color gris y es modelo 2018"
        )
        assertEquals(
            "Mi carro Nissan Versa es color gris y es modelo 2018",
            ExplicitMemoryMatcher.relevant("¿De qué color es mi carro Nissan?", memories).first()
        )
    }

    @Test fun ignoresGenericQuestionsAndHonorsTheResultLimit() {
        val memories = listOf("Mi ciudad es Juárez", "Mi ciudad tiene clima seco")
        assertEquals(emptyList<String>(), ExplicitMemoryMatcher.relevant("¿Qué puedes hacer?", memories))
        assertEquals(1, ExplicitMemoryMatcher.relevant("Háblame de mi ciudad", memories, limit = 1).size)
        assertEquals(emptyList<String>(), ExplicitMemoryMatcher.relevant("mi ciudad", memories, limit = 0))
    }
}
