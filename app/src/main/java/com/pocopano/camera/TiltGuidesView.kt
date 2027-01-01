package com.pocopano.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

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
        val density = resources.displayMetrics.density
        val outerRadius = 80f * density
        val innerRadius = outerRadius * 0.2f
        val maxOffset = outerRadius - innerRadius
        val offsetX = (rollDeg / 30f * maxOffset).coerceIn(-maxOffset, maxOffset)
        val offsetY = (-pitchDeg / 30f * maxOffset).coerceIn(-maxOffset, maxOffset)
        val bubbleX = cx + offsetX
        val bubbleY = cy + offsetY
        val centerDistance = sqrt(offsetX * offsetX + offsetY * offsetY)
        val overlap = equalCircleOverlapFraction(innerRadius, centerDistance)

        line.color = 0xFFFFFFFF.toInt()
        line.strokeWidth = 2f * density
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
