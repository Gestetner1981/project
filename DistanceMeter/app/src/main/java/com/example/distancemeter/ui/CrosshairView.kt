package com.example.distancemeter.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class CrosshairView @JvmOverloads constructor(
	context: Context,
	attrs: AttributeSet? = null,
	defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

	private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = 0x80FFFFFF.toInt()
		strokeWidth = 4f
		style = Paint.Style.STROKE
	}

	override fun onDraw(canvas: Canvas) {
		super.onDraw(canvas)
		val cx = width / 2f
		val cy = height / 2f
		val radius = (minOf(width, height) * 0.06f)

		// Cross lines
		canvas.drawLine(cx - radius, cy, cx + radius, cy, paint)
		canvas.drawLine(cx, cy - radius, cx, cy + radius, paint)

		// Outer circle
		canvas.drawCircle(cx, cy, radius, paint)
	}
}