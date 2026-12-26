package com.example.ui.components.cartoon

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.sin

internal fun DrawScope.drawKidsWuduSteps(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF38BDF8))), size = size)
    // Friendly basin + animated sparkling blue water droplets!
    drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.58f), Size(w * 0.52f, h * 0.22f), CornerRadius(32f, 32f))
    drawRoundRect(Color(0xFF0284C7), Offset(w * 0.46f, h * 0.32f), Size(w * 0.08f, h * 0.12f), CornerRadius(10f, 10f))
    for (i in 0..4) {
        val dropY = h * 0.44f + ((t * 140f + i * 26f) % (h * 0.20f))
        drawCircle(Color(0xFF0EA5E9), 8f, Offset(w * 0.50f + sin(i * 1.5f) * 14f, dropY))
    }
    drawCanvasLabelPill(textMeasurer, "হাত • কুলি • নাক • মুখ • মাসেহ • পা", Offset(w * 0.50f, h * 0.16f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 11.5f)
}

internal fun DrawScope.drawKidsSalahFiveTimes(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF0284C7), Color(0xFFBAE6FD))), size = size)
    val items = listOf(
        Triple(0.14f, "ফজর\n২", Color(0xFF6366F1)),
        Triple(0.32f, "যোহর\n৪", Color(0xFFF59E0B)),
        Triple(0.50f, "আসর\n৪", Color(0xFFFB923C)),
        Triple(0.68f, "মাগরিব\n৩", Color(0xFFEC4899)),
        Triple(0.86f, "এশা\n৪", Color(0xFF334155))
    )
    items.forEachIndexed { idx, (px, label, bg) ->
        val bounce = sin(t * 3f + idx * 0.9f) * 8f
        drawCircle(bg, h * 0.13f, Offset(w * px, h * 0.52f + bounce))
        drawCanvasLabelPill(textMeasurer, label, Offset(w * px, h * 0.52f + bounce), bg, Color.White, Color.White, 10f)
    }
    drawCanvasLabelPill(textMeasurer, "দৈনিক ৫ ওয়াক্ত নামায", Offset(w * 0.50f, h * 0.18f), Color(0xFFFEF08A), Color(0xFF064E3B), Color(0xFF16A34A), 12f)
}

internal fun DrawScope.drawKidsSalahRukuSujud(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFFA7F3D0))), size = size)
    // Bright patterned prayer mat (Janamaz)
    drawRoundRect(Color(0xFF065F46), Offset(w * 0.22f, h * 0.66f), Size(w * 0.56f, h * 0.20f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.26f, h * 0.69f), Size(w * 0.48f, h * 0.14f), CornerRadius(10f, 10f))
    // Calm child standing respectfully on prayer mat
    drawCartoonPerson(Offset(w * 0.50f, h * 0.72f), h * 0.30f, CartoonCharacterStyle(Color(0xFF2563EB), Color.White, hasBeard = false), t, true, seed = 2)
    drawCanvasLabelPill(textMeasurer, "ক্বিয়াম • রুকু • সিজদা", Offset(w * 0.50f, h * 0.16f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 12f)
}

internal fun DrawScope.drawKidsParentsRespect(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFF7ED), Color(0xFFFED7AA))), size = size)
    drawCartoonPerson(Offset(w * 0.30f, h * 0.84f), h * 0.28f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, seed = 1)
    drawCartoonPerson(Offset(w * 0.70f, h * 0.84f), h * 0.28f, CartoonCharacterStyle(Color(0xFFBE185D), Color(0xFFF9A8D4), isFemaleHijab = true), t, false, seed = 2)
    drawCartoonPerson(Offset(w * 0.50f, h * 0.86f), h * 0.21f, CartoonCharacterStyle(Color(0xFF2563EB), Color(0xFFFEF08A), hasBeard = false), t, true, armWaveRad = -0.35f, seed = 4)
    drawCanvasLabelPill(textMeasurer, "মা-বাবার সম্মান ও দোয়া", Offset(w * 0.50f, h * 0.16f), Color(0xFF065F46), Color.White, Color(0xFFFDE047), 12f)
}

internal fun DrawScope.drawKidsSalamDining(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFEF9C3), Color(0xFFFDE68A))), size = size)
    // Cheerful family table with healthy food bowl
    drawRoundRect(Color(0xFF92400E), Offset(w * 0.22f, h * 0.62f), Size(w * 0.56f, h * 0.18f), CornerRadius(14f, 14f))
    drawOval(Color(0xFF16A34A), Offset(w * 0.42f, h * 0.55f), Size(w * 0.16f, h * 0.10f))
    drawCartoonPerson(Offset(w * 0.32f, h * 0.82f), h * 0.23f, CartoonCharacterStyle(Color(0xFF0EA5E9), Color.White, hasBeard = false), t, true, isTalking = true, seed = 1)
    drawCartoonPerson(Offset(w * 0.68f, h * 0.82f), h * 0.23f, CartoonCharacterStyle(Color(0xFFF97316), Color(0xFFFCE7F3), isFemaleHijab = true), t, false, isTalking = true, seed = 3)
    drawCanvasLabelPill(textMeasurer, "বিসমিল্লাহ • ডান হাত • আলহামদুলিল্লাহ", Offset(w * 0.50f, h * 0.16f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 11f)
}

internal fun DrawScope.drawKidsTruthfulness(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF15803D).copy(0.45f), Color(0xFF22C55E).copy(0.6f), Color(0xFF86EFAC), Color(0xFF16A34A), t)
    val glow = h * (0.20f + 0.03f * sin(t * 3f))
    drawCircle(Brush.radialGradient(listOf(Color(0x99FEF08A), Color.Transparent), Offset(w * 0.50f, h * 0.48f), glow), glow, Offset(w * 0.50f, h * 0.48f))
    drawCanvasLabelPill(textMeasurer, "সত্য বলো • আমানত রাখো", Offset(w * 0.50f, h * 0.48f), Color(0xFFFEF08A), Color(0xFF065F46), Color(0xFF16A34A), 13f)
}

internal fun DrawScope.drawKidsCleanlinessMosque(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0EA5E9), Color(0xFFBAE6FD), Color(0xFF15803D).copy(0.45f), Color(0xFF22C55E).copy(0.55f), Color(0xFFBBF7D0), Color(0xFF16A34A), t)
    drawRect(Color(0xFFFEF3C7), Offset(w * 0.24f, h * 0.42f), Size(w * 0.52f, h * 0.26f))
    drawArc(Color(0xFF15803D), 180f, 180f, true, Offset(w * 0.40f, h * 0.24f), Size(w * 0.20f, h * 0.22f))
    // Clean sparkling stars around mosque
    listOf(0.20f to 0.34f, 0.80f to 0.34f, 0.50f to 0.16f).forEachIndexed { i, (sx, sy) ->
        drawCircle(Color(0xFFFEF08A), 7f + sin(t * 4f + i) * 2f, Offset(w * sx, h * sy))
    }
    drawCanvasLabelPill(textMeasurer, "পবিত্রতা ঈমানের অঙ্গ!", Offset(w * 0.50f, h * 0.82f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 12f)
}

internal fun DrawScope.drawKidsDailyDuaNight(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF0F172A), Color(0xFF020617), t, isNight = true)
    // Cozy sleeping room window with crescent glow
    drawRoundRect(Color(0xFFFDE68A).copy(alpha = 0.22f), Offset(w * 0.22f, h * 0.56f), Size(w * 0.56f, h * 0.24f), CornerRadius(24f, 24f))
    drawCanvasLabelPill(textMeasurer, "ঘুমানোর আগে দোয়া ও তিন কুল", Offset(w * 0.50f, h * 0.68f), Color(0xFFFEF08A), Color(0xFF0F172A), Color(0xFFF59E0B), 12f)
}
