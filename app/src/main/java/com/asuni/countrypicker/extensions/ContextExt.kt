package com.asuni.countrypicker.extensions

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.content.Context

fun Context.textToDrawable(text: String, textSize: Float = 64f): Drawable {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.textSize = textSize
    paint.textAlign = Paint.Align.LEFT
    paint.color = android.graphics.Color.BLACK

    val baseline = -paint.ascent()
    val width = (paint.measureText(text) + 0.5f).toInt()
    val height = (baseline + paint.descent() + 0.5f).toInt()
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawText(text, 0f, baseline, paint)
    return BitmapDrawable(resources, bitmap)
}
