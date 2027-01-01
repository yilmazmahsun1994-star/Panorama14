package com.pocopano.camera

import kotlin.math.PI
import kotlin.math.tan

internal object CaptureTargetMath {
    fun horizontalOffsetFraction(deltaYawDeg: Float, focalNormalized: Float): Float {
        val radians = deltaYawDeg.coerceIn(-89f, 89f) * PI.toFloat() / 180f
        return focalNormalized * tan(radians)
    }
}
