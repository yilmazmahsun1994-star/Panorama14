package com.pocopano.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.sin
import kotlin.math.cos

class TiltGuidesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var pitchDeg = 0f
    private var rollDeg = 0f
    private var visibleGuides = true
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    fun updatePose(pitchDeg: Float, rollDeg: Float) {
        this.pitchDeg = pitchDeg
        this.rollDeg = rollDeg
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
        val safeRoll = rollDeg.coerceIn(-45f, 45f)
        val pitchOffset = (-pitchDeg * height / 90f).coerceIn(-height * 0.25f, height * 0.25f)
        val angle = Math.toRadians(safeRoll.toDouble())
        val cosA = cos(angle).toFloat()
        val sinA = sin(angle).toFloat()

        // Yatay seviye çizgileri: eğim arttıkça merkez çizgi roll/pitch'ine göre kayar.
        line.color = 0xCCFF6D00.toInt()
        line.strokeWidth = 5f
        drawLine(canvas, cx, cy + pitchOffset, 240f, sinA, cosA)

        line.color = 0x88FFFFFF.toInt()
        line.strokeWidth = 2f
        for (offset in listOf(-140f, -70f, 70f, 140f)) {
            val horizontalY = cy + pitchOffset + offset
            drawLine(canvas, cx, horizontalY, 150f, sinA, cosA)
        }

        // Dikey seviye çizgileri.
        line.color = 0x88FFFFFF.toInt()
        line.strokeWidth = 2f
        for (offset in listOf(-120f, -60f, 60f, 120f)) {
            canvas.drawLine(cx + offset, cy - 220f, cx + offset, cy + 220f, line)
        }
        canvas.drawLine(cx, cy - 220f, cx, cy + 220f, line)

        // Ekranı merkezleyen dairesel yardımcılar.
        line.color = 0x99FFFFFF.toInt()
        line.strokeWidth = 2f
        canvas.drawCircle(cx, cy, 36f, line)
        canvas.drawCircle(cx, cy, 72f, line)
        canvas.drawCircle(cx, cy, 108f, line)

        line.color = 0xAAFFFFFF.toInt()
        canvas.drawLine(cx - 28f, cy, cx - 8f, cy, line)
        canvas.drawLine(cx + 8f, cy, cx + 28f, cy, line)
        canvas.drawLine(cx, cy - 28f, cx, cy - 8f, line)
        canvas.drawLine(cx, cy + 8f, cx, cy + 28f, line)
    }

    private fun drawLine(canvas: Canvas, cx: Float, cy: Float, length: Float, sinA: Float, cosA: Float) {
        val dx = length * cosA
        val dy = length * sinA
        canvas.drawLine(cx - dx, cy - dy, cx + dx, cy + dy, line)
    }
}
