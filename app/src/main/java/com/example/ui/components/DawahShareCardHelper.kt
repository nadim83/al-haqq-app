package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

private const val TAG = "DawahShareCardHelper"

/**
 * Generates an emerald-and-gold PNG Dawah Reference Card and opens Android Share Sheet.
 * Falls back gracefully to plain-text share if bitmap creation or FileProvider fails.
 */
fun shareDawahImageCard(
    context: Context,
    title: String,
    reference: String,
    arabicText: String = "",
    body: String
) {
    try {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Emerald Obsidian gradient background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#061310"), Color.parseColor("#0E2922"), Color.parseColor("#061310")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Antique gold double frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#E5C158")
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 36f, 36f, borderPaint)
        borderPaint.alpha = 90
        borderPaint.strokeWidth = 2f
        canvas.drawRoundRect(RectF(62f, 62f, width - 62f, height - 62f), 26f, 26f, borderPaint)

        val bnTypeface = runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
        val arTypeface = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull()

        var y = 130f
        val contentWidth = width - 192

        // Brand Header
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5C158")
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = bnTypeface
            isFakeBoldText = true
        }
        canvas.drawText("আল-হাক্ক  •  প্রামাণিক রেফারেন্স কার্ড", width / 2f, y, brandPaint)
        y += 58f

        // Title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = bnTypeface
            isFakeBoldText = true
        }
        val titleLayout = StaticLayout.Builder.obtain(title.take(120), 0, title.take(120).length, titlePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1.15f)
            .setMaxLines(3)
            .build()
        canvas.save()
        canvas.translate(96f, y)
        titleLayout.draw(canvas)
        canvas.restore()
        y += titleLayout.height + 28f

        // Reference pill
        if (reference.isNotBlank()) {
            val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E5C158")
                textSize = 30f
                typeface = bnTypeface
                isFakeBoldText = true
            }
            val refLayout = StaticLayout.Builder.obtain(reference.take(90), 0, reference.take(90).length, refPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(2)
                .build()
            canvas.save()
            canvas.translate(96f, y)
            refLayout.draw(canvas)
            canvas.restore()
            y += refLayout.height + 34f
        }

        // Arabic block if provided
        if (arabicText.isNotBlank()) {
            val trimmedAr = arabicText.take(260)
            val arPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5DF90")
                textSize = 42f
                typeface = arTypeface
            }
            val arLayout = StaticLayout.Builder.obtain(trimmedAr, 0, trimmedAr.length, arPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(10f, 1.25f)
                .setMaxLines(4)
                .build()
            canvas.save()
            canvas.translate(96f, y)
            arLayout.draw(canvas)
            canvas.restore()
            y += arLayout.height + 36f
        }

        // Subtle divider line
        val divPaint = Paint().apply {
            color = Color.parseColor("#E5C158")
            alpha = 110
            strokeWidth = 2f
        }
        canvas.drawLine(180f, y, width - 180f, y, divPaint)
        y += 40f

        // Body text
        val maxBodyLen = ((height - y - 160f) / 1.5f).toInt().coerceIn(220, 620)
        val bodyTrimmed = if (body.length > maxBodyLen) body.take(maxBodyLen).trimEnd() + "..." else body
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6F2EE")
            textSize = 33f
            typeface = bnTypeface
        }
        val bodyLayout = StaticLayout.Builder.obtain(bodyTrimmed, 0, bodyTrimmed.length, bodyPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(8f, 1.28f)
            .setMaxLines(14)
            .build()
        canvas.save()
        canvas.translate(96f, y)
        bodyLayout.draw(canvas)
        canvas.restore()

        // Footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9DC0B5")
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = bnTypeface
        }
        canvas.drawText("“প্রজ্ঞা ও উত্তম উপদেশের মাধ্যমে তোমার রবের পথে আহ্বান করো” — সূরা নাহল ১৬:১২৫", width / 2f, height - 116f, footerPaint)
        footerPaint.color = Color.parseColor("#E5C158")
        footerPaint.isFakeBoldText = true
        canvas.drawText("Al-Haqq • সত্য ও তুলনামূলক ধর্মতত্ত্ব স্টুডিও", width / 2f, height - 76f, footerPaint)

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val outFile = File(dir, "dawah_card_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$title ($reference)\n\n$body\n\n— আল-হাক্ক (Al-Haqq)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "দাওয়াহ রেফারেন্স কার্ড শেয়ার করুন"))
    } catch (e: Exception) {
        Log.w(TAG, "Image card share failed, falling back to text share", e)
        shareText(context, "$title ($reference)", "$arabicText\n\n$body".trim())
    }
}
