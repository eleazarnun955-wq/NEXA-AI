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
        val row = (face.upperLipEdgeY * AvatarFaceMeshPolicy.MESH_HEIGHT).toInt()
        val column = (face.mouthCenterX * AvatarFaceMeshPolicy.MESH_WIDTH).toInt()
        val index = (row * (AvatarFaceMeshPolicy.MESH_WIDTH + 1) + column) * 2 + 1
        assertTrue(speaking[index] < closed[index])
    }

    @Test fun blinkCompressesEyeRegionButDoesNotMoveMouthCenter() {
        val open = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0f, 0f)
        val blink = AvatarFaceMeshPolicy.warpedVertices(480, 717, face, 0f, 1f)
        val eye = face.leftEye!!
        val upperLidRow = ((eye.centerY - eye.height * 0.45f) * AvatarFaceMeshPolicy.MESH_HEIGHT).toInt()
        val eyeColumn = (eye.centerX * AvatarFaceMeshPolicy.MESH_WIDTH).toInt()
        val upperLidIndex = (upperLidRow * (AvatarFaceMeshPolicy.MESH_WIDTH + 1) + eyeColumn) * 2 + 1
        assertTrue(blink[upperLidIndex] > open[upperLidIndex])
        val mouthRow = (face.upperLipEdgeY * AvatarFaceMeshPolicy.MESH_HEIGHT).toInt()
        val mouthColumn = (face.mouthCenterX * AvatarFaceMeshPolicy.MESH_WIDTH).toInt()
        val mouthIndex = (mouthRow * (AvatarFaceMeshPolicy.MESH_WIDTH + 1) + mouthColumn) * 2 + 1
        assertEquals(open[mouthIndex], blink[mouthIndex], 0.001f)
    }
}
