package com.abdurrahman.arguardian.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStream

object GreetingCardMaker {
    fun saveRoyalCardToGallery(
        context: Context,
        title: String,
        subtitle: String,
        footer: String = "SAKINAH (سَكِينَة)"
    ): Boolean {
        return try {
            val size = 1080
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)

            // Matte Black background
            canvas.drawColor(Color.parseColor("#101713"))

            // Subtle inner dark emerald card
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#151F1A")
            }
            canvas.drawRoundRect(RectF(64f, 64f, size - 64f, size - 64f), 42f, 42f, bgPaint)

            // Double Metallic Gold border
            val outerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C6A15B")
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            canvas.drawRoundRect(RectF(64f, 64f, size - 64f, size - 64f), 42f, 42f, outerStroke)

            val innerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E5CD98")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRoundRect(RectF(92f, 92f, size - 92f, size - 92f), 28f, 28f, innerStroke)

            // Ornamental top mark
            val arPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E5CD98")
                textSize = 72f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            canvas.drawText("سَكِينَة", size / 2f, 240f, arPaint)

            // Gold divider line
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C6A15B")
                strokeWidth = 3f
            }
            canvas.drawLine(340f, 290f, size - 340f, 290f, linePaint)

            // Main Title
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E5CD98")
                textSize = 62f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(title, size / 2f, 470f, titlePaint)

            // Subtitle lines (simple wrap)
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F3EBDD")
                textSize = 40f
                textAlign = Paint.Align.CENTER
            }
            val lines = wrapText(subtitle, 28)
            var y = 590f
            lines.forEach { ln ->
                canvas.drawText(ln, size / 2f, y, subPaint)
                y += 62f
            }

            // Footer
            val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C6A15B")
                textSize = 30f
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.08f
            }
            canvas.drawText(footer, size / 2f, size - 150f, footPaint)

            val fileName = "SAKINAH_Card_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SAKINAH")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            val stream: OutputStream? = context.contentResolver.openOutputStream(uri)
            stream?.use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
            bmp.recycle()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val words = text.split(" ")
        val out = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            if (current.length + w.length + 1 > maxChars && current.isNotEmpty()) {
                out.add(current.toString())
                current = StringBuilder(w)
            } else {
                if (current.isNotEmpty()) current.append(" ")
                current.append(w)
            }
        }
        if (current.isNotEmpty()) out.add(current.toString())
        return out.take(4)
    }
}
