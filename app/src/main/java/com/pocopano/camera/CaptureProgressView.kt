package com.pocopano.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CaptureProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var completed = 0
    private var total = 1
    private val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xB855554F.toInt()
    }
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0x77645F55
    }
    private val segmentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5F5F5.toInt()
        textAlign = Paint.Align.CENTER
    }
    private val arcBounds = RectF()

    fun setProgress(completed: Int, total: Int) {
        this.total = total.coerceAtLeast(1)
        this.completed = completed.coerceIn(0, this.total)
        contentDescription = "${this.completed} / ${this.total} kare"
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) / 2f - 2f * density

        canvas.drawCircle(cx, cy, radius, discPaint)

        val ringRadius = radius * 0.78f
        trackPaint.strokeWidth = 5f * density
        canvas.drawCircle(cx, cy, ringRadius, trackPaint)

        val segmentWidth = 5f * density
        countPaint.textSize = 10f * density
        val step = 360f / total
        val gap = minOf(5f, step * 0.25f)
        arcBounds.set(
            cx - ringRadius,
            cy - ringRadius,
            cx + ringRadius,
            cy + ringRadius
        )
        segmentPaint.strokeWidth = segmentWidth
        for (index in 0 until total) {
            segmentPaint.color = if (index < completed) 0xFF58D4A7.toInt() else 0xFF8F8D85.toInt()
            canvas.drawArc(arcBounds, -90f + index * step + gap / 2f, step - gap, false, segmentPaint)
        }

        val textBaseline = cy - (countPaint.ascent() + countPaint.descent()) / 2f
        canvas.drawText("$completed/$total", cx, textBaseline, countPaint)
    }
}
