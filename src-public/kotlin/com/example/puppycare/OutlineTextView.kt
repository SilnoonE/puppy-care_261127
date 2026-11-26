package com.example.puppycare

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class OutlineTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.textViewStyle
) : AppCompatTextView(context, attrs, defStyleAttr) {

    var strokeColor: Int = Color.parseColor("#4E260A")
    var strokeWidthDp: Float = 5.5f

    override fun onDraw(canvas: Canvas) {
        val originalColor = currentTextColor
        val paint = paint
        val strokePx = strokeWidthDp * resources.displayMetrics.density

        // 1. Draw soft drop shadow slightly below
        canvas.save()
        canvas.translate(0f, 3f * resources.displayMetrics.density)
        paint.style = Paint.Style.STROKE
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = strokePx
        setTextColor(Color.parseColor("#663E1B07"))
        super.onDraw(canvas)
        canvas.restore()

        // 2. Draw crisp dark brown outline
        paint.style = Paint.Style.STROKE
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = strokePx
        setTextColor(strokeColor)
        super.onDraw(canvas)

        // 3. Draw warm golden-orange fill on top
        paint.style = Paint.Style.FILL
        setTextColor(originalColor)
        super.onDraw(canvas)
    }
}
