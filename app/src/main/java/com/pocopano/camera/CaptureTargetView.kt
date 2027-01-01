package com.pocopano.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class CaptureTargetView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var deltaYawDeg = 0f
    private var focalNormalized = 1f
    private val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x55FFD400
    }
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFFFFD400.toInt()
        strokeWidth = 3f
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFFFFD400.toInt()
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFFFD400.toInt()
    }

    fun updateTarget(deltaYawDeg: Float, focalNormalized: Float, visible: Boolean) {
        this.deltaYawDeg = deltaYawDeg
        this.focalNormalized = focalNormalized
        visibility = if (visible) View.VISIBLE else View.GONE
        if (visible) contentDescription = "Sonraki kare hedefi, ${deltaYawDeg.toInt()} derece"
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val cx = width / 2f
        val cy = height / 2f
        val radius = 16f * density
        val margin = radius + 8f * density
        val offsetX = CaptureTargetMath.horizontalOffsetFraction(deltaYawDeg, focalNormalized) * width
        val targetX = (cx + offsetX).coerceIn(margin, width - margin)
        val targetY = cy
        val dx = cx - targetX

        if (kotlin.math.abs(dx) > radius * 1.5f) {
            val startX = targetX + if (dx > 0f) radius else -radius
            val endX = cx - if (dx > 0f) radius * 1.6f else -radius * 1.6f
            canvas.drawLine(startX, cy, endX, cy, arrowPaint)
            val direction = if (dx > 0f) 1f else -1f
            val arrowX = endX
            val arrowY = cy
            val arrowLength = 10f * density
            val arrowAngle = if (direction > 0f) 0f else Math.PI.toFloat()
            val wing = Math.toRadians(28.0).toFloat()
            canvas.drawLine(
                arrowX, arrowY,
                arrowX - cos(arrowAngle - wing) * arrowLength,
                arrowY - sin(arrowAngle - wing) * arrowLength,
                arrowPaint
            )
            canvas.drawLine(
                arrowX, arrowY,
                arrowX - cos(arrowAngle + wing) * arrowLength,
                arrowY - sin(arrowAngle + wing) * arrowLength,
                arrowPaint
            )
        }

        canvas.drawCircle(targetX, targetY, radius, targetPaint)
        canvas.drawCircle(targetX, targetY, radius, outlinePaint)
        canvas.drawCircle(targetX, targetY, 3f * density, centerPaint)
    }
}
