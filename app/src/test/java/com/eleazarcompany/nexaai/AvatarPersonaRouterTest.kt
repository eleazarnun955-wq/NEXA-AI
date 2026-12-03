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

    @Test fun veterinaryAgricultureBeautyAndMusicChooseContextualOutfits() {
        val vet = AvatarPersonaRouter.resolve("Mi perro necesita información veterinaria")
        assertEquals("veterinary", vet.assetKey)
        assertTrue(vet.outfitDescription.contains("Bata veterinaria"))

        val farm = AvatarPersonaRouter.resolve("Cómo mejorar el riego de mi cultivo")
        assertEquals("agriculture", farm.assetKey)
        assertTrue(farm.outfitDescription.contains("Ropa de campo"))

        val beauty = AvatarPersonaRouter.resolve("Consejos para el cuidado del cabello")
        assertEquals("beauty", beauty.assetKey)
        assertTrue(beauty.sceneDescription.contains("Estudio de belleza"))

        val music = AvatarPersonaRouter.resolve("Quiero aprender guitarra y música")
        assertEquals("musician", music.assetKey)
        assertTrue(music.sceneDescription.contains("Estudio musical"))
    }

    @Test fun photographyAndTransportQuestionsSelectTheirOwnPersonas() {
        val photography = AvatarPersonaRouter.resolve("Consejos de fotografía y cámara")
        assertEquals("photography", photography.assetKey)
        assertTrue(photography.outfitDescription.contains("fotógrafo"))
        assertTrue(photography.sceneDescription.contains("Estudio fotográfico"))

        val transport = AvatarPersonaRouter.resolve("Ayúdame con logística y transporte")
        assertEquals("transport", transport.assetKey)
        assertTrue(transport.instruction.contains("seguridad vial"))
        assertTrue(transport.sceneDescription.contains("logística"))
    }

    @Test fun photographyAndTransportPreserveMaleAndFemaleSelection() {
        val photography = AvatarPersonaRouter.resolve("Quiero aprender fotografía")
        assertEquals("📷", AvatarPersonaRouter.displayFor(photography, "Hombre"))
        assertEquals("📷", AvatarPersonaRouter.displayFor(photography, "Mujer"))

        val transport = AvatarPersonaRouter.resolve("Necesito información de transporte")
        assertEquals("👨‍✈️", transport.male)
        assertEquals("👩‍✈️", transport.female)
    }

    @Test fun newAvatarPersonasKeepMaleAndFemalePresentationChoices() {
        val veterinary = AvatarPersonaRouter.resolve("Necesito información veterinaria")
        assertEquals("👨‍⚕️", veterinary.male)
        assertEquals("👩‍⚕️", veterinary.female)

        val agriculture = AvatarPersonaRouter.resolve("Quiero aprender agricultura")
        assertEquals("👨‍🌾", agriculture.male)
        assertEquals("👩‍🌾", agriculture.female)
    }

}
