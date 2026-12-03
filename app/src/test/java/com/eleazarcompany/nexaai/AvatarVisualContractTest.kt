package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarVisualContractTest {
    @Test
    fun genderPreferenceSelectsStableMaleOrFemaleIdentity() {
        val male = AvatarVisualContract.create(AvatarPersonaRouter.resolve("consulta general"), "Hombre")
        val female = AvatarVisualContract.create(AvatarPersonaRouter.resolve("consulta general"), "Mujer")
        assertEquals(AvatarGender.MALE, male.gender)
        assertEquals(AvatarGender.FEMALE, female.gender)
        assertTrue(male.faceIdentityToken != female.faceIdentityToken)
    }

    @Test
    fun changingProfessionChangesClothingButPreservesFaceIdentity() {
        val initial = AvatarVisualContract.create(AvatarPersonaRouter.resolve("tengo dolor"), "Mujer")
        val nextPersona = AvatarPersonaRouter.resolve("quiero aprender programación")
        val changed = AvatarVisualContract.changeProfession(initial, nextPersona)
        assertEquals(initial.faceIdentityToken, changed.faceIdentityToken)
        assertEquals(nextPersona.assetKey, changed.outfitAssetKey)
        assertEquals(nextPersona.assetKey, changed.backgroundAssetKey)
    }

    @Test
    fun rendererReceivesConversationMotionState() {
        val persona = AvatarPersonaRouter.resolve("hola")
        val spec = AvatarVisualContract.create(persona, "Hombre", AvatarMotionState.SPEAKING)
        assertEquals(AvatarMotionState.SPEAKING, spec.motionState)
    }

    @Test
    fun portraitResourceKeyIsStableAcrossProfessionChanges() {
        val initial = AvatarVisualContract.create(AvatarPersonaRouter.resolve("tengo dolor"), "Hombre")
        val changed = AvatarVisualContract.changeProfession(
            initial,
            AvatarPersonaRouter.resolve("quiero aprender programación")
        )
        assertEquals("avatar_male_primary", initial.portraitResourceName)
        assertEquals(initial.portraitResourceName, changed.portraitResourceName)
        assertEquals(initial.faceIdentityToken, changed.faceIdentityToken)
    }
    @Test
    fun femalePortraitResourceKeyIsStableAcrossProfessionChanges() {
        val initial = AvatarVisualContract.create(AvatarPersonaRouter.resolve("consulta general"), "Mujer")
        val changed = AvatarVisualContract.changeProfession(
            initial,
            AvatarPersonaRouter.resolve("quiero aprender ciencia")
        )
        assertEquals("avatar_female_primary", initial.portraitResourceName)
        assertEquals(initial.portraitResourceName, changed.portraitResourceName)
        assertEquals(initial.faceIdentityToken, changed.faceIdentityToken)
    }

    @Test
    fun conversationalStateDoesNotReplaceSelectedFace() {
        val idle = AvatarVisualContract.create(AvatarPersonaRouter.resolve("hola"), "Hombre", AvatarMotionState.IDLE)
        val speaking = AvatarVisualContract.create(AvatarPersonaRouter.resolve("hola"), "Hombre", AvatarMotionState.SPEAKING)
        assertEquals(idle.faceIdentityToken, speaking.faceIdentityToken)
        assertEquals(idle.portraitResourceName, speaking.portraitResourceName)
    }

    @Test
    fun spanishGenderAliasesResolveConsistently() {
        assertEquals(AvatarGender.MALE, AvatarGender.fromPreference("Masculino"))
        assertEquals(AvatarGender.MALE, AvatarGender.fromPreference("Hombre"))
        assertEquals(AvatarGender.FEMALE, AvatarGender.fromPreference("Femenino"))
        assertEquals(AvatarGender.FEMALE, AvatarGender.fromPreference("Mujer"))
    }

}
