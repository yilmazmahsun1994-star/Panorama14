package com.pocopano.camera

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min

/** Arka kameranın baktığı yön. Sağa dönüş yaw'ı, yukarı bakış pitch'i artırır. */
data class CameraPose(val yawDeg: Float, val pitchDeg: Float, val rollDeg: Float) {
    companion object {
        /**
         * [r], SensorManager'ın 3×3 cihaz->dünya matrisidir (dünya: X doğu, Y kuzey, Z yukarı).
         * SensorManager.getOrientation() burada kullanılamaz: telefon dik tutulduğunda pitch -90°
         * olur ve yaw tanımsızlaşır (gimbal lock). Bunun yerine kameranın baktığı -Z ekseninin
         * dünya yönü doğrudan okunur.
         */
        fun fromRotationMatrix(r: FloatArray): CameraPose = CameraPose(
            yawDeg = degrees(atan2(-r[2], -r[5])),
            pitchDeg = degrees(asin((-r[8]).coerceIn(-1f, 1f))),
            rollDeg = degrees(atan2(-r[6], r[7]))
        )

        private fun degrees(rad: Float) = Math.toDegrees(rad.toDouble()).toFloat()
    }
}

/** Çekilen karelerin kapsadığı açı aralığını izler; sağa ve sola dönüşün ikisini de destekler. */
class PanCoverage {
    private var lastRawYaw: Float? = null
    private var yaw = 0f
    private var minYaw: Float? = null
    private var maxYaw: Float? = null
    private var directionAnchorYaw: Float? = null
    var movementDirection: Float = 1f
        private set

    /** ±180° sınırındaki sıçramayı gidererek sürekli yaw değerini döndürür. */
    fun update(rawYaw: Float): Float {
        lastRawYaw?.let { yaw += normalize(rawYaw - it) }
        lastRawYaw = rawYaw
        val anchor = directionAnchorYaw
        if (anchor == null) {
            directionAnchorYaw = yaw
        } else if (yaw - anchor >= 1f || yaw - anchor <= -1f) {
            movementDirection = if (yaw > anchor) 1f else -1f
            directionAnchorYaw = yaw
        }
        return yaw
    }

    fun resetMovementDirection() {
        movementDirection = 1f
        directionAnchorYaw = yaw
    }

    fun markCaptured(atYaw: Float) {
        minYaw = min(minYaw ?: atYaw, atYaw)
        maxYaw = max(maxYaw ?: atYaw, atYaw)
    }

    fun resetTo(capturedYaws: List<Float>) {
        minYaw = capturedYaws.minOrNull()
        maxYaw = capturedYaws.maxOrNull()
    }

    /** Şu anki yönün, çekilmiş aralığın kaç derece dışında olduğu (+ sağ, - sol, 0 içeride). */
    fun outsideDeg(): Float {
        val lo = minYaw ?: return 0f
        val hi = maxYaw ?: return 0f
        return if (yaw > hi) yaw - hi else if (yaw < lo) yaw - lo else 0f
    }

    fun sweepDeg(): Float = (maxYaw ?: 0f) - (minYaw ?: 0f)

    private fun normalize(angle: Float): Float {
        var a = angle
        while (a > 180f) a -= 360f
        while (a < -180f) a += 360f
        return a
    }
}

class SensorTracker(
    context: Context,
    private val onPose: (pose: CameraPose) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // GAME_ROTATION_VECTOR manyetometre kullanmaz; metal/mıknatıs kaynaklı yaw sıçraması olmaz.
    private val rotationSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private val rotationMatrix = FloatArray(9)
    val coverage = PanCoverage()

    /** Sürekli yaw. Kamera iş parçacığından da okunur. Sensör yoksa null. */
    @Volatile
    var currentYawDeg: Float? = null
        private set

    val isAvailable: Boolean get() = rotationSensor != null

    fun start() {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        val pose = CameraPose.fromRotationMatrix(rotationMatrix)
        currentYawDeg = coverage.update(pose.yawDeg)
        onPose(pose)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
