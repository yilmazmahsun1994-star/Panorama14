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

        // Tam olarak iki yatay ve iki dikey kılavuz çizgisi.
        line.color = 0xCCFFFFFF.toInt()
        line.strokeWidth = 2f * density
        val horizontalHalfLength = minOf(width * 0.42f, 180f * density)
        val verticalHalfLength = minOf(height * 0.32f, 260f * density)
        for (offset in listOf(-120f, 120f)) {
            val y = cy + offset * density
            canvas.drawLine(cx - horizontalHalfLength, y, cx + horizontalHalfLength, y, line)
        }
        for (offset in listOf(-120f, 120f)) {
            val x = cx + offset * density
            canvas.drawLine(x, cy - verticalHalfLength, x, cy + verticalHalfLength, line)
        }

        line.color = 0xFFFFFFFF.toInt()
        line.strokeWidth = 2f * density
        canvas.drawCircle(cx, cy, outerRadius, line)
        bubble.color = if (level) 0xFF20C050.toInt() else 0xFFE53935.toInt()
        canvas.drawCircle(bubbleX, bubbleY, innerRadius, bubble)
    }
}
