package com.pocopano.camera

import kotlin.math.PI
import kotlin.math.tan

internal object CaptureTargetMath {
    fun nextTargetYaw(firstCapturedYaw: Float, currentYaw: Float, stepAngleDeg: Float, direction: Float): Float {
        val safeStep = stepAngleDeg.coerceAtLeast(1f)
        val directedProgress = ((currentYaw - firstCapturedYaw) * direction).coerceAtLeast(0f)
        val nextStep = kotlin.math.floor(directedProgress / safeStep).toInt() + 1
        return firstCapturedYaw + direction * nextStep * safeStep
    }

    fun horizontalOffsetFraction(deltaYawDeg: Float, focalNormalized: Float): Float {
        val radians = deltaYawDeg.coerceIn(-89f, 89f) * PI.toFloat() / 180f
        return focalNormalized * tan(radians)
    }
}
