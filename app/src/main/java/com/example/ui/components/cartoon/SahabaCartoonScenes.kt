package com.example.ui.components.cartoon

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.sin

internal fun DrawScope.drawSahabaAbuBakr(t: Float, isTalking: Boolean, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0EA5E9), Color(0xFFBAE6FD), Color(0xFF15803D).copy(0.45f), Color(0xFF22C55E).copy(0.55f), Color(0xFFFDE68A), Color(0xFFD97706), t)
    drawCartoonKaaba(Offset(w * 0.20f, h * 0.62f), w * 0.15f)
    drawCartoonPerson(Offset(w * 0.54f, h * 0.82f), h * 0.29f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, isTalking = isTalking, armWaveRad = -0.25f, seed = 1)
    drawCanvasLabelPill(textMeasurer, "আস-সিদ্দীক • ১ম খলীফা", Offset(w * 0.55f, h * 0.18f), Color(0xFFFEF08A), Color(0xFF064E3B), Color(0xFFF59E0B), 12f)
}

internal fun DrawScope.drawSahabaUmarLamp(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF334155), Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A), t, isNight = true)
    // Glowing golden lantern carried at night checking on citizens
    val lx = w * 0.56f
    val ly = h * 0.50f + sin(t * 2.5f) * 4f
    drawCircle(Brush.radialGradient(listOf(Color(0x99FDE047), Color.Transparent), Offset(lx, ly), h * 0.24f), h * 0.24f, Offset(lx, ly))
    drawRoundRect(Color(0xFFF59E0B), Offset(lx - w * 0.035f, ly - h * 0.06f), Size(w * 0.07f, h * 0.11f), CornerRadius(8f, 8f))
    drawCartoonPerson(Offset(w * 0.42f, h * 0.84f), h * 0.28f, CartoonCharacterStyle(Color(0xFF334155), Color.White), t, true, isWalking = true, seed = 2)
    drawCanvasLabelPill(textMeasurer, "আল-ফারূক • ন্যায়বিচার", Offset(w * 0.50f, h * 0.16f), Color(0xFFFEF08A), Color(0xFF0F172A), Color(0xFFF59E0B), 12f)
}

internal fun DrawScope.drawSahabaUthmanQuranWell(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFF15803D).copy(0.45f), Color(0xFF22C55E).copy(0.55f), Color(0xFFBBF7D0), Color(0xFF16A34A), t)
    // Sparkling Well of Ruma on left + Open glowing Quran Mushaf on right
    drawOval(Color(0xFF06B6D4), Offset(w * 0.16f, h * 0.68f), Size(w * 0.26f, h * 0.14f))
    drawRoundRect(Color(0xFF065F46), Offset(w * 0.56f, h * 0.46f), Size(w * 0.26f, h * 0.22f), CornerRadius(10f, 10f))
    drawRect(Color.White, Offset(w * 0.58f, h * 0.49f), Size(w * 0.10f, h * 0.16f))
    drawRect(Color.White, Offset(w * 0.70f, h * 0.49f), Size(w * 0.10f, h * 0.16f))
    drawCanvasLabelPill(textMeasurer, "রুমা কূপ ও কুরআন সংকলন", Offset(w * 0.50f, h * 0.18f), Color(0xFFFEF08A), Color(0xFF064E3B), Color(0xFFF59E0B), 11.5f)
}

internal fun DrawScope.drawSahabaAliKnowledge(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0EA5E9), Color(0xFFBAE6FD))), size = size)
    // Arched glowing Gate of Knowledge
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.30f, h * 0.24f), Size(w * 0.40f, h * 0.58f), CornerRadius(80f, 80f))
    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.35f, h * 0.31f), Size(w * 0.30f, h * 0.51f), CornerRadius(65f, 65f))
    drawCircle(Brush.radialGradient(listOf(Color(0xAAFEF08A), Color.Transparent), Offset(w * 0.50f, h * 0.52f), h * 0.22f), h * 0.22f, Offset(w * 0.50f, h * 0.52f))
    drawCanvasLabelPill(textMeasurer, "আলী (রা.) • জ্ঞান ও সাহস", Offset(w * 0.50f, h * 0.14f), Color(0xFFFEF08A), Color(0xFF1E3A8A), null, 12f)
}

internal fun DrawScope.drawSahabaKhadijaSupport(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFCE7F3), Color(0xFFFBCFE8), Color(0xFFFDE68A))), size = size)
    drawCircle(Brush.radialGradient(listOf(Color(0x88FEF08A), Color.Transparent), Offset(w * 0.50f, h * 0.46f), h * 0.26f), h * 0.26f, Offset(w * 0.50f, h * 0.46f))
    drawCartoonPerson(Offset(w * 0.50f, h * 0.84f), h * 0.29f, CartoonCharacterStyle(Color(0xFF0F766E), Color(0xFFA7F3D0), isFemaleHijab = true), t, true, armWaveRad = -0.25f, seed = 2)
    drawCanvasLabelPill(textMeasurer, "খাদিজা (রা.) • প্রথম ঈমান", Offset(w * 0.50f, h * 0.16f), Color(0xFFBE185D), Color.White, Color(0xFFFEF08A), 12f)
}

internal fun DrawScope.drawSahabaBilalAdhan(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0284C7), Color(0xFFFDE68A), Color(0xFFD97706).copy(0.5f), Color(0xFFF59E0B).copy(0.6f), Color(0xFFFDE68A), Color(0xFFD97706), t)
    drawCartoonKaaba(Offset(w * 0.50f, h * 0.72f), w * 0.22f)
    // Sound wave arcs radiating from Kaaba rooftop Adhan!
    for (i in 1..3) {
        val r = h * (0.08f + i * 0.06f + ((t * 0.08f) % 0.06f))
        drawArc(Color(0xFFFEF08A).copy(alpha = 0.8f - i * 0.2f), 200f, 140f, false, Offset(w * 0.50f - r, h * 0.36f - r), Size(r * 2f, r * 2f), style = Stroke(4f, cap = StrokeCap.Round))
    }
    drawCanvasLabelPill(textMeasurer, "اللَّهُ أَكْبَرُ • বিলাল (রা.)-এর আযান", Offset(w * 0.50f, h * 0.14f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 11.5f)
}

internal fun DrawScope.drawSahabaSalmanSearch(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFF0EA5E9), Color(0xFFBAE6FD), Color(0xFF15803D).copy(0.45f), Color(0xFFF59E0B).copy(0.55f), Color(0xFFFDE68A), Color(0xFFD97706), t)
    val shift = (t * 0.06f) % 0.4f
    drawCartoonCamel(Offset(w * (0.28f + shift), h * 0.78f), h * 0.28f, t, isWalking = true, cargoColor = Color(0xFF7C3AED), riderStyle = CartoonCharacterStyle(Color(0xFF0F766E), Color.White), seed = 1)
    drawCartoonPalmTree(Offset(w * 0.86f, h * 0.65f), h * 0.26f, sin(t) * 0.03f)
}

internal fun DrawScope.drawSahabaKhalidBanner(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(Color(0xFFEA580C), Color(0xFFFED7AA), Color(0xFF9A3412).copy(0.55f), Color(0xFFD97706).copy(0.65f), Color(0xFFFDBA74), Color(0xFFC2410C), t)
    // Flowing emerald victory flag on hill
    val poleX = w * 0.50f
    drawLine(Color(0xFF451A03), Offset(poleX, h * 0.22f), Offset(poleX, h * 0.78f), strokeWidth = 8f, cap = StrokeCap.Round)
    val wave = sin(t * 5f) * 10f
    drawRoundRect(Color(0xFF15803D), Offset(poleX, h * 0.24f + wave * 0.3f), Size(w * 0.24f, h * 0.16f), CornerRadius(8f, 8f))
    drawCanvasLabelPill(textMeasurer, "সাইফুল্লাহ • খালিদ (রা.)", Offset(w * 0.50f, h * 0.12f), Color(0xFFFEF08A), Color(0xFF451A03), Color(0xFFF59E0B), 12f)
}
