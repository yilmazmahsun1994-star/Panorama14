package com.pocopano.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class TiltGuidesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var pitchDeg = 0f
    private var rollDeg = 0f
    private var yawDeg = 0f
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
    }
    private val bubbleText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
    }
    private val compassText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCCFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
    }

    fun updatePose(yawDeg: Float, pitchDeg: Float, rollDeg: Float) {
        this.yawDeg = yawDeg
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
        val density = resources.displayMetrics.density
        val outerRadius = 80f * density
        val innerRadius = outerRadius * 0.25f
        val compassRadius = outerRadius * 1.45f
        val maxOffset = outerRadius - innerRadius
        val offsetX = (rollDeg / 30f * maxOffset).coerceIn(-maxOffset, maxOffset)
        val offsetY = (-pitchDeg / 30f * maxOffset).coerceIn(-maxOffset, maxOffset)
        val bubbleX = cx + offsetX
        val bubbleY = cy + offsetY
        val centerDistance = sqrt(offsetX * offsetX + offsetY * offsetY)
        val overlap = equalCircleOverlapFraction(innerRadius, centerDistance)

        // Yaw'a göre dönen pusula benzeri en dış daire.
        line.color = 0xFFFFFFFF.toInt()
        line.strokeWidth = 2f * density
        canvas.drawCircle(cx, cy, compassRadius, line)
        for (tick in 0 until 24) {
            val angle = Math.toRadians((tick * 360f / 24f - yawDeg).toDouble()).toFloat()
            val major = tick % 6 == 0
            val tickInner = compassRadius - (if (major) 13f else 7f) * density
            val startX = cx + sin(angle) * tickInner
            val startY = cy - cos(angle) * tickInner
            val endX = cx + sin(angle) * compassRadius
            val endY = cy - cos(angle) * compassRadius
            line.strokeWidth = if (major) 3f * density else 1.5f * density
            canvas.drawLine(startX, startY, endX, endY, line)
        }
        compassText.textSize = 11f * density
        for ((label, degrees) in listOf("K" to 0f, "D" to 90f, "G" to 180f, "B" to 270f)) {
            val angle = Math.toRadians((degrees - yawDeg).toDouble()).toFloat()
            val labelRadius = compassRadius - 24f * density
            val labelX = cx + sin(angle) * labelRadius
            val labelY = cy - cos(angle) * labelRadius -
                (compassText.ascent() + compassText.descent()) / 2f
            canvas.drawText(label, labelX, labelY, compassText)
        }

        canvas.drawCircle(cx, cy, outerRadius, line)

        // Hareketli dairenin zıt/rengi sabit daireyi belirgin kılar.
        val bubbleColor = bubbleColorForOverlap(overlap)
        fixedBubble.color = contrastingBubbleColor(bubbleColor)
        canvas.drawCircle(cx, cy, innerRadius, fixedBubble)

        // Renk, sabit ve hareketli dairelerin gerçek örtüşme oranına bağlıdır.
        bubble.color = bubbleColor
        canvas.drawCircle(bubbleX, bubbleY, innerRadius, bubble)
        bubbleText.textSize = innerRadius * 0.75f
        val percentage = "${(overlap * 100f).roundToInt()}%"
        val textBaseline = bubbleY - (bubbleText.ascent() + bubbleText.descent()) / 2f
        canvas.drawText(percentage, bubbleX, textBaseline, bubbleText)
    }
}
