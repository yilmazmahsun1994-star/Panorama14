package com.pocopano.camera

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.tan

class CaptureTargetMathTest {
    @Test
    fun targetAdvancesPastAReachedCapturePoint() {
        assertEquals(54f, CaptureTargetMath.nextTargetYaw(0f, 27.4f, 27f, 1f), 0.0001f)
    }

    @Test
    fun targetUsesTheNextCaptureGridPointBeforeReachingIt() {
        assertEquals(27f, CaptureTargetMath.nextTargetYaw(0f, 26f, 27f, 1f), 0.0001f)
    }

    @Test
    fun targetAdvancesInReverseDirection() {
        assertEquals(-54f, CaptureTargetMath.nextTargetYaw(0f, -27.4f, 27f, -1f), 0.0001f)
    }

    @Test
    fun zeroYawOffsetPlacesTargetAtPreviewCenter() {
        assertEquals(0f, CaptureTargetMath.horizontalOffsetFraction(0f, 1.2f), 0.0001f)
    }

    @Test
    fun yawOffsetProjectsToTheCorrespondingSideOfThePreview() {
        val expected = 1.2f * tan(Math.toRadians(20.0).toFloat())
        assertEquals(expected, CaptureTargetMath.horizontalOffsetFraction(20f, 1.2f), 0.0001f)
        assertEquals(-expected, CaptureTargetMath.horizontalOffsetFraction(-20f, 1.2f), 0.0001f)
    }
}
