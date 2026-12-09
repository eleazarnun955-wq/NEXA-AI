package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarFaceMeshPolicyTest {
    private val face = AvatarFaceLandmarks(
        mouthCenterX = 0.5f,
        upperLipEdgeY = 0.40f,
        lowerLipEdgeY = 0.405f,
        mouthWidth = 0.12f,
        faceLeft = 0.25f,
        faceRight = 0.75f,
        chinY = 0.72f,
        leftEye = EyeLandmarks(0.40f, 0.30f, 0.12f, 0.035f),
        rightEye = EyeLandmarks(0.60f, 0.30f, 0.12f, 0.035f)
    )

    @Test fun meshHasExpectedVertexCountAndFiniteCoordinates() {
        val mesh = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0.6f, 0f)
        assertEquals((AvatarFaceMeshPolicy.MESH_WIDTH + 1) * (AvatarFaceMeshPolicy.MESH_HEIGHT + 1) * 2, mesh.size)
        assertTrue(mesh.all { it.isFinite() })
    }

    @Test fun speakingSeparatesOriginalUpperAndLowerLipRows() {
        val closed = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0f, 0f)
        val speaking = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 1f, 0f)
        val centerX = face.mouthCenterX * 480f
        val upperY = face.upperLipEdgeY * 717f
        var greatestUpwardMovement = 0f
        for (row in 0..AvatarFaceMeshPolicy.MESH_HEIGHT) {
            for (column in 0..AvatarFaceMeshPolicy.MESH_WIDTH) {
                val x = 480f * column / AvatarFaceMeshPolicy.MESH_WIDTH
                val y = 717f * row / AvatarFaceMeshPolicy.MESH_HEIGHT
                if (kotlin.math.abs(x - centerX) <= 24f && kotlin.math.abs(y - upperY) <= 24f) {
                    val index = (row * (AvatarFaceMeshPolicy.MESH_WIDTH + 1) + column) * 2 + 1
                    greatestUpwardMovement = maxOf(greatestUpwardMovement, closed[index] - speaking[index])
                }
            }
        }
        assertTrue("upper lip contour should move slightly upward while speaking; movement=$greatestUpwardMovement", greatestUpwardMovement > 0.1f)
    }

    @Test fun blinkCompressesEyeRegionButDoesNotMoveMouthCenter() {
        val open = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0f, 0f)
        val blink = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0f, 1f)
        val eye = face.leftEye!!
        val upperLidRow = ((eye.centerY - eye.height * 0.45f) * AvatarFaceMeshPolicy.MESH_HEIGHT).toInt()
        val eyeColumn = (eye.centerX * AvatarFaceMeshPolicy.MESH_WIDTH).toInt()
        val upperLidIndex = (upperLidRow * (AvatarFaceMeshPolicy.MESH_WIDTH + 1) + eyeColumn) * 2 + 1
        assertTrue(blink[upperLidIndex] > open[upperLidIndex])
        assertTrue(blink.indices.all { blink[it].isFinite() })
    }
    @Test fun mouthWarpStaysSubtleAndDoesNotShearTheWholeHead() {
        val closed = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0f, 0f)
        val speaking = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 1f, 0f, AvatarViseme.A)
        var maximumDisplacement = 0f
        var i = 0
        while (i < closed.size) {
            val dx = speaking[i] - closed[i]
            val dy = speaking[i + 1] - closed[i + 1]
            maximumDisplacement = maxOf(maximumDisplacement, kotlin.math.hypot(dx, dy))
            i += 2
        }
        assertTrue("lip movement must remain subtle, not create an oval", maximumDisplacement < 4f)
        val foreheadRow = (0.10f * AvatarFaceMeshPolicy.MESH_HEIGHT).toInt()
        val centerColumn = (0.50f * AvatarFaceMeshPolicy.MESH_WIDTH).toInt()
        val foreheadIndex = (foreheadRow * (AvatarFaceMeshPolicy.MESH_WIDTH + 1) + centerColumn) * 2
        assertEquals(closed[foreheadIndex], speaking[foreheadIndex], 0.001f)
        assertEquals(closed[foreheadIndex + 1], speaking[foreheadIndex + 1], 0.001f)
    }

}
