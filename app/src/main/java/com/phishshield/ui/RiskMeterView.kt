package com.phishshield.ui

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.ContextCompat
import com.phishshield.R

class RiskMeterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var score: Int = 0
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 40f
        strokeCap = Paint.Cap.ROUND
    }
    
    // Reuse objects to avoid allocation in onDraw
    private val rect = RectF()

    fun setScore(value: Int) {
        this.score = value
        invalidate() // Trigger redraw
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val w = width.toFloat()
        val h = height.toFloat()
        val center = w / 2f
        val radius = (w / 2f) - 40f
        
        rect.set(center - radius, center - radius, center + radius, center + radius)

        // Background arc
        paint.color = ContextCompat.getColor(context, R.color.card_bg)
        canvas.drawArc(rect, 135f, 270f, false, paint)

        // Progress arc
        paint.color = when {
            score <= 30 -> ContextCompat.getColor(context, R.color.safe_green)
            score <= 60 -> ContextCompat.getColor(context, R.color.warning_yellow)
            else -> ContextCompat.getColor(context, R.color.danger_red)
        }
        
        // Calculate sweep angle based on 270 degree total arc
        val sweepAngle = (score / 100f) * 270f
        canvas.drawArc(rect, 135f, sweepAngle, false, paint)
    }
}
