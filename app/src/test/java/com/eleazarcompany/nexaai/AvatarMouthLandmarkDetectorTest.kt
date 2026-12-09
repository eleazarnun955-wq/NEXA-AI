package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AvatarMouthLandmarkDetectorTest {
    @Test fun calculatesNormalizedMouthCenterAndTilt() {
        val result = AvatarMouthLandmarkDetector.fromLandmarks(40f, 50f, 60f, 54f, 50f, 58f, 100f, 100f)
        assertNotNull(result)
        assertEquals(0.5f, result!!.placement.centerX, 0.001f)
        assertEquals(0.535f, result.placement.centerY, 0.001f)
        assertEquals(11.31f, result.tiltDegrees, 0.02f)
    }
    @Test fun rejectsInvalidDimensions() {
        assertNull(AvatarMouthLandmarkDetector.fromLandmarks(1f, 1f, 2f, 2f, 1f, 2f, 0f, 100f))
    }
    @Test fun rejectsImplausibleMouthWidth() {
        assertNull(AvatarMouthLandmarkDetector.fromLandmarks(1f, 1f, 90f, 2f, 45f, 3f, 100f, 100f))
    }
}