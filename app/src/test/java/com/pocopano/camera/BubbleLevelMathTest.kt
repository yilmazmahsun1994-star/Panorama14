package com.pocopano.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleLevelMathTest {
    @Test
    fun `automatic capture overlap threshold rejects less than ninety five percent`() {
        assertTrue(bubbleOverlapForTilt(1.2f, 0f) < AUTO_CAPTURE_OVERLAP)
        assertTrue(bubbleOverlapForTilt(0.5f, 0f) >= AUTO_CAPTURE_OVERLAP)
    }

    @Test
    fun `automatic capture overlap uses both tilt axes`() {
        assertTrue(bubbleOverlapForTilt(0.7f, 0.7f) < AUTO_CAPTURE_OVERLAP)
        assertTrue(bubbleOverlapForTilt(0f, 0f) >= AUTO_CAPTURE_OVERLAP)
    }

    @Test
    fun `concentric circles have complete overlap`() {
        assertEquals(1f, equalCircleOverlapFraction(10f, 0f), 0.0001f)
    }

    @Test
    fun `circles have no overlap when separated by their diameter`() {
        assertEquals(0f, equalCircleOverlapFraction(10f, 20f), 0f)
    }

    @Test
    fun `color transitions gradually and reaches green at eighty percent overlap`() {
        val red = bubbleColorForOverlap(0f)
        val intermediate = bubbleColorForOverlap(0.4f)
        val atThreshold = bubbleColorForOverlap(BUBBLE_GREEN_OVERLAP)
        val aboveThreshold = bubbleColorForOverlap(1f)

        assertEquals(0xFFE53935.toInt(), red)
        assertTrue(intermediate != red)
        assertTrue(intermediate != atThreshold)
        assertEquals(0xFF20C050.toInt(), atThreshold)
        assertEquals(atThreshold, aboveThreshold)
    }

    @Test
    fun `fixed bubble uses complementary color`() {
        assertEquals(0xFF1AC6CA.toInt(), contrastingBubbleColor(0xFFE53935.toInt()))
        assertEquals(0xFFDF3FAF.toInt(), contrastingBubbleColor(0xFF20C050.toInt()))
    }
}
