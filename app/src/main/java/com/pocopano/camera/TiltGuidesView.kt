package com.pocopano.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs

class TiltGuidesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var yawDeg = 0f
    private var pitchDeg = 0f
    private var rollDeg = 0f
    private var levelToleranceDeg = 5f
    private var visibleGuides = true
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val bubble = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val fixedBubble = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x80FFFFFF.toInt()
    }

    fun updatePose(yawDeg: Float, pitchDeg: Float, rollDeg: Float) {
        this.yawDeg = yawDeg
        this.pitchDeg = pitchDeg
        this.rollDeg = rollDeg
        invalidate()
    }

    fun setLevelTolerance(toleranceDeg: Float) {
        levelToleranceDeg = toleranceDeg
        invalidate()
    }

    fun setGuidesVisible(visible: Boolean) {
        visibleGuides = visible
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!visibleGuides) return

        val cx = width / 2f
        val cy = height / 2f
        val density = resources.displayMetrics.density
        val outerRadius = 80f * density
        val innerRadius = outerRadius * 0.2f
        val maxOffset = outerRadius - innerRadius
        val bubbleX = cx + (rollDeg / 30f * maxOffset).coerceIn(-maxOffset, maxOffset)
        val bubbleY = cy - (pitchDeg / 30f * maxOffset).coerceIn(-maxOffset, maxOffset)
        val level = abs(yawDeg) <= levelToleranceDeg &&
            abs(pitchDeg) <= levelToleranceDeg &&
            abs(rollDeg) <= levelToleranceDeg

        line.color = 0xFFFFFFFF.toInt()
        line.strokeWidth = 2f * density
        canvas.drawCircle(cx, cy, outerRadius, line)

        // Sabit küçük daire merkeze 20% çaplı kılavuz olarak çizilir.
        canvas.drawCircle(cx, cy, innerRadius, fixedBubble)

        // Hareketli küçük daire eğime göre yer ve renk değiştirir.
        bubble.color = if (level) 0xFF20C050.toInt() else 0xFFE53935.toInt()
        canvas.drawCircle(bubbleX, bubbleY, innerRadius, bubble)
    }
}
