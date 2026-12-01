package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalConceptGraphTest {
    @Test fun recognizesSpanishAccentAndAliasVariants() {
        val ids = LocalConceptGraph.sharedConceptIds(
            "BPM y tempo para mezclar canciones",
            "Los beats por minuto ayudan al beatmatching y la mezcla"
        )
        assertTrue(ids.contains("audio-tempo"))
        assertTrue(ids.contains("audio-mixing"))
    }

    @Test fun linksEquivalentAudioLevelTerms() {
        val ids = LocalConceptGraph.sharedConceptIds(
            "Ganancia y margen digital antes del limitador",
            "Gain staging, headroom y limiter evitan clipping"
        )
        assertTrue(ids.contains("audio-levels"))
    }

    @Test fun linksSexualHealthConceptsWithoutAssumingConsent() {
        val ids = LocalConceptGraph.sharedConceptIds(
            "Consentimiento, permiso y límites personales",
            "El consentimiento debe ser libre y reversible"
        )
        assertTrue(ids.contains("sexual-consent"))
        assertEquals(0, LocalConceptGraph.sharedConceptIds(
            "Consentimiento y límites",
            "Anticoncepción y preservativos"
        ).size)
    }

    @Test fun expandsCrossDomainAliasesForBetterLocalRetrieval() {
        val expanded = LocalConceptGraph.expandTokens(setOf("alternador"))
        assertTrue(expanded.contains("alternador"))
        assertTrue(expanded.contains("bateria"))
        assertTrue(expanded.contains("carga"))
        val software = LocalConceptGraph.expandTokens(setOf("programacion"))
        assertTrue(software.contains("algoritmo"))
        assertTrue(software.contains("codigo"))
    }

    @Test fun multiWordAliasesRequireACompletePhraseToAvoidWeakExpansion() {
        val generic = LocalConceptGraph.expandTokens(setOf("red"))
        assertTrue(generic.contains("red"))
        assertTrue(!generic.contains("cortafuegos"))
        assertTrue(!generic.contains("malware"))

        val specific = LocalConceptGraph.expandTokens(setOf("red", "domestica"))
        assertTrue(specific.contains("cortafuego"))
        assertTrue(specific.contains("malware"))
    }

    @Test fun expandsAliasesContainingSpanishStopWords() {
        val tempo = LocalConceptGraph.expandTokens(setOf("beats", "minuto"))
        assertTrue(tempo.contains("beats"))
        assertTrue(tempo.contains("tempo"))

        val transmission = LocalConceptGraph.expandTokens(setOf("caja", "cambio"))
        assertTrue(transmission.contains("transmision"))
        assertTrue(transmission.contains("engranaje"))
    }

    @Test fun linksAutomotiveAndSafetyConceptsOnlyWhenTheyShareARealDomain() {
        assertTrue(LocalConceptGraph.sharedConceptIds(
            "El alternador recarga la batería del automóvil",
            "La batería recibe carga del alternador"
        ).contains("automotive-charging"))
        assertTrue(LocalConceptGraph.sharedConceptIds(
            "Revisar el sistema ABS y los frenos",
            "Las balatas y discos forman parte de los frenos"
        ).contains("automotive-brakes"))
    }

    @Test fun expandsRenewableEnergyComputerAndWaterAliases() {
        val solar = LocalConceptGraph.expandTokens(setOf("fotovoltaica"))
        assertTrue(solar.contains("panel"))
        assertTrue(solar.contains("solar"))
        val hardware = LocalConceptGraph.expandTokens(setOf("procesador"))
        assertTrue(hardware.contains("cpu"))
        assertTrue(hardware.contains("gpu"))
        val water = LocalConceptGraph.expandTokens(setOf("potabilizacion"))
        assertTrue(water.contains("filtracion"))
        assertTrue(water.contains("desinfeccion"))
        assertTrue(LocalConceptGraph.sharedConceptIds("panel solar fotovoltaico", "energia renovable").contains("renewable-energy"))
        assertTrue(LocalConceptGraph.sharedConceptIds("memoria RAM y procesador", "CPU y GPU").contains("computer-hardware"))
        assertTrue(LocalConceptGraph.sharedConceptIds("agua potable", "potabilizacion y filtracion de agua").contains("water-quality"))
    }

    @Test fun expandsAstronomyPlumbingClimateRoboticsAndScienceDomains() {
        val space = LocalConceptGraph.expandTokens(setOf("astronomia"))
        assertTrue(space.contains("galaxia"))
        assertTrue(space.contains("telescopio"))
        val plumbing = LocalConceptGraph.expandTokens(setOf("plomeria"))
        assertTrue(plumbing.contains("tuberia"))
        assertTrue(plumbing.contains("valvula"))
        val hvac = LocalConceptGraph.expandTokens(setOf("compresor"))
        assertTrue(hvac.contains("evaporador"))
        assertTrue(hvac.contains("termostato"))
        val robotics = LocalConceptGraph.expandTokens(setOf("robotica"))
        assertTrue(robotics.contains("sensor"))
        assertTrue(robotics.contains("microcontrolador"))
        val chemistry = LocalConceptGraph.expandTokens(setOf("quimica"))
        assertTrue(chemistry.contains("molecula"))
        assertTrue(chemistry.contains("reaccion"))
        val geography = LocalConceptGraph.expandTokens(setOf("latitud"))
        assertTrue(geography.contains("longitud"))
        assertTrue(geography.contains("coordenada"))
        val projects = LocalConceptGraph.expandTokens(setOf("cronograma"))
        assertTrue(projects.contains("entregable"))
        val data = LocalConceptGraph.expandTokens(setOf("visualizacion", "dato"))
        assertTrue(data.contains("estadistica"))
        assertTrue(LocalConceptGraph.sharedConceptIds("orbita de un planeta", "astronomia y telescopio").contains("astronomy-space"))
        assertTrue(LocalConceptGraph.sharedConceptIds("aire acondicionado y compresor", "refrigeracion y evaporador").contains("hvac-climate-control"))
    }

    @Test fun doesNotConnectUnrelatedTopics() {
        assertEquals(0, LocalConceptGraph.sharedConceptCount(
            "Cómo ajustar el ecualizador de una mezcladora DJ",
            "Cómo calcular el área de un triángulo"
        ))
    }

    @Test fun detectsMathAndNetworkConcepts() {
        assertTrue(LocalConceptGraph.sharedConceptIds(
            "Calcular porcentaje y descuento",
            "Un descuento se expresa como tanto por ciento"
        ).contains("math-percent"))
        assertTrue(LocalConceptGraph.sharedConceptIds(
            "Configurar wifi y router",
            "La red inalámbrica usa Wi-Fi"
        ).contains("networking"))
    }
}
