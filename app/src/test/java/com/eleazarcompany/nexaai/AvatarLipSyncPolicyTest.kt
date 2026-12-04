package com.eleazarcompany.nexaai

import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarLipSyncPolicyTest {
    @Test fun femaleMouthPlacementFitsPortrait() {
        val p = AvatarLipSyncPolicy.placement(AvatarGender.FEMALE)
        assertTrue(p.centerX in 0f..1f && p.centerY in 0f..1f)
        assertTrue(p.openHeight > p.closedHeight)
    }

    @Test fun maleMouthPlacementFitsPortrait() {
        val p = AvatarLipSyncPolicy.placement(AvatarGender.MALE)
        assertTrue(p.centerX in 0f..1f && p.centerY in 0f..1f)
        assertTrue(p.openHeight > p.closedHeight)
    }
}
