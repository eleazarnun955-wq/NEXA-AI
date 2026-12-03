package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarPersonaRouterTest {
    @Test fun mathematicsSelectsTeacherPresentation() {
        val persona = AvatarPersonaRouter.resolve("¿Qué tanto sabes de matemáticas?")
        assertEquals("Educación y matemáticas", persona.label)
        assertEquals("teacher", persona.assetKey)
        assertTrue(persona.outfitDescription.contains("maestra"))
    }

    @Test fun medicineSelectsDoctorPresentation() {
        val persona = AvatarPersonaRouter.resolve("Explícame qué sabes de medicina")
        assertEquals("Medicina y salud", persona.label)
        assertEquals("doctor", persona.assetKey)
        assertTrue(persona.instruction.contains("no diagnostiques"))
    }

    @Test fun mechanicSelectsWorkshopPresentation() {
        val persona = AvatarPersonaRouter.resolve("Ayúdame con la mecánica de mi carro")
        assertEquals("Mecánica automotriz", persona.label)
        assertEquals("mechanic", persona.assetKey)
        assertTrue(persona.sceneDescription.contains("Taller"))
    }
    @Test fun medicalPersonaSupportsMaleAndFemaleVisualChoices() {
        val persona = AvatarPersonaRouter.resolve("Necesito información de medicina")
        assertEquals("👨‍⚕️", persona.male)
        assertEquals("👩‍⚕️", persona.female)
        assertTrue(persona.instruction.contains("no diagnostiques ni prescribas"))
    }

    @Test fun selectedGenderChoosesMatchingAvatarPresentation() {
        val persona = AvatarPersonaRouter.resolve("Necesito ayuda médica")
        assertEquals(persona.male, AvatarPersonaRouter.displayFor(persona, "Hombre"))
        assertEquals(persona.female, AvatarPersonaRouter.displayFor(persona, "Mujer"))
        assertEquals(persona.female, AvatarPersonaRouter.displayFor(persona, "otro"))
    }

    @Test fun businessAndFinanceQuestionsSelectExecutiveWardrobe() {
        assertEquals("business", AvatarPersonaRouter.resolve("Cómo hago crecer mi negocio").assetKey)
        assertEquals("finance", AvatarPersonaRouter.resolve("Cómo organizar mis finanzas y ahorro").assetKey)
    }

    @Test fun sportsAndTravelQuestionsSelectContextualWardrobe() {
        assertEquals("sports", AvatarPersonaRouter.resolve("Quiero empezar entrenamiento deportivo").assetKey)
        assertEquals("travel", AvatarPersonaRouter.resolve("Ayúdame a planear mis vacaciones").assetKey)
    }

    @Test fun constructionQuestionsSelectSafetyClothing() {
        val persona = AvatarPersonaRouter.resolve("Necesito ayuda con una obra de construcción")
        assertEquals("construction", persona.assetKey)
        assertTrue(persona.outfitDescription.contains("Casco"))
    }
    @Test fun spanishGenderAliasesKeepTheChosenPersonaPresentation() {
        val persona = AvatarPersonaRouter.resolve("Explícame ciencia")
        assertEquals(persona.male, AvatarPersonaRouter.displayFor(persona, "Masculino"))
        assertEquals(persona.male, AvatarPersonaRouter.displayFor(persona, "Hombre"))
        assertEquals(persona.female, AvatarPersonaRouter.displayFor(persona, "Femenino"))
        assertEquals(persona.female, AvatarPersonaRouter.displayFor(persona, "Mujer"))
    }

}
