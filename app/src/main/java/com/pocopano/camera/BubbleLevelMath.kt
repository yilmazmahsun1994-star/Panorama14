package com.pocopano.camera

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

internal const val BUBBLE_GREEN_OVERLAP = 0.8f
internal const val AUTO_CAPTURE_OVERLAP = 0.95f
private const val BUBBLE_RED = 0xFFE53935.toInt()
private const val BUBBLE_GREEN = 0xFF20C050.toInt()

internal fun bubbleOverlapForTilt(pitchDeg: Float, rollDeg: Float): Float {
    val centerDistanceInRadii = kotlin.math.hypot(pitchDeg, rollDeg) * 0.1f
    return equalCircleOverlapFraction(1f, centerDistanceInRadii)
}

internal fun equalCircleOverlapFraction(radius: Float, centerDistance: Float): Float {
    require(radius > 0f)
    val distance = abs(centerDistance)
    if (distance >= 2f * radius) return 0f

    val normalizedDistance = (distance / (2f * radius)).coerceIn(0f, 1f)
    val overlap = (2.0 / PI) * (
        acos(normalizedDistance.toDouble()) -
            normalizedDistance * sqrt(1f - normalizedDistance * normalizedDistance)
        )
    return overlap.toFloat().coerceIn(0f, 1f)
}

internal fun bubbleColorForOverlap(overlapFraction: Float): Int {
    val progress = (overlapFraction / BUBBLE_GREEN_OVERLAP).coerceIn(0f, 1f)
    fun interpolateChannel(shift: Int): Int {
        val start = (BUBBLE_RED ushr shift) and 0xFF
        val end = (BUBBLE_GREEN ushr shift) and 0xFF
        return (start + (end - start) * progress).roundToInt()
    }

    return (0xFF shl 24) or
        (interpolateChannel(16) shl 16) or
        (interpolateChannel(8) shl 8) or
        interpolateChannel(0)
}

/** Hareketli dairenin RGB bileşenlerinin tamamlayıcı (zıt) rengi. */
internal fun contrastingBubbleColor(color: Int): Int {
    val red = 255 - ((color ushr 16) and 0xFF)
    val green = 255 - ((color ushr 8) and 0xFF)
    val blue = 255 - (color and 0xFF)
    return (0xFF shl 24) or (red shl 16) or (green shl 8) or blue
}
