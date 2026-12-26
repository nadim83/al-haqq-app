package com.example.ui.components.cartoon

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawProphetHudWind(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF475569),
        skyBottom = Color(0xFFCBD5E1),
        hillBack = Color(0xFF78350F).copy(alpha = 0.55f),
        hillMid = Color(0xFFB45309).copy(alpha = 0.65f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    // Tall ancient sand pillars of Ad bending slightly + rushing wind streaks
    listOf(0.24f, 0.72f).forEach { px ->
        drawRoundRect(Color(0xFFA8A29E), Offset(w * px, h * 0.36f), Size(w * 0.08f, h * 0.34f), CornerRadius(8f, 8f))
    }
    for (i in 0..7) {
        val wy = h * (0.18f + i * 0.09f)
        val wx = ((t * 220f + i * 85f) % (w * 1.2f)) - w * 0.2f
        drawLine(Color.White.copy(alpha = 0.65f), Offset(wx, wy), Offset(wx + w * 0.18f, wy + sin(t + i) * 6f), strokeWidth = 4f, cap = StrokeCap.Round)
    }
    // Calm believers protected in soft emerald glow
    drawCircle(Brush.radialGradient(listOf(Color(0x664ADE80), Color.Transparent), Offset(w * 0.50f, h * 0.74f), h * 0.22f), h * 0.22f, Offset(w * 0.50f, h * 0.74f))
    drawCartoonPerson(Offset(w * 0.50f, h * 0.82f), h * 0.24f, CartoonCharacterStyle(Color(0xFF065F46), Color.White), t, true, armWaveRad = -0.3f, seed = 1)
}

internal fun DrawScope.drawProphetSalehCamel(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF9A3412).copy(alpha = 0.65f),
        hillMid = Color(0xFFD97706).copy(alpha = 0.7f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    // Carved sandstone rock mountain
    val rock = Path().apply {
        moveTo(0f, h * 0.68f)
        lineTo(w * 0.14f, h * 0.26f)
        lineTo(w * 0.34f, h * 0.32f)
        lineTo(w * 0.42f, h * 0.68f)
        close()
    }
    drawPath(rock, Color(0xFF92400E))
    drawRoundRect(Color(0xFF451A03), Offset(w * 0.17f, h * 0.48f), Size(w * 0.10f, h * 0.20f), CornerRadius(14f, 14f))
    // Miraculous glowing camel walking peacefully!
    val cx = w * (0.58f + sin(t * 0.8f) * 0.06f)
    drawCircle(Brush.radialGradient(listOf(Color(0x66FEF08A), Color.Transparent), Offset(cx, h * 0.64f), h * 0.24f), h * 0.24f, Offset(cx, h * 0.64f))
    drawCartoonCamel(Offset(cx, h * 0.78f), h * 0.30f, t, isWalking = true, cargoColor = Color(0xFF0EA5E9), seed = 2)
}

internal fun DrawScope.drawProphetLutDawn(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF1E3A8A),
        skyBottom = Color(0xFFFDBA74),
        hillBack = Color(0xFF475569),
        hillMid = Color(0xFF64748B),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t,
        isNight = true
    )
    // Rising peaceful dawn sun guiding safe departure
    drawCircle(Color(0xFFFEF08A), h * 0.11f, Offset(w * 0.82f, h * 0.46f))
    drawCartoonPerson(Offset(w * 0.38f, h * 0.82f), h * 0.25f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, isWalking = true, seed = 1)
    drawCartoonPerson(Offset(w * 0.56f, h * 0.82f), h * 0.23f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFE0F2FE)), t, true, isWalking = true, seed = 3)
}

internal fun DrawScope.drawProphetShuaibScales(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))), size = size)
    // Perfectly balanced golden Justice Scale!
    val pivot = Offset(w * 0.50f, h * 0.32f)
    drawLine(Color(0xFF78350F), pivot, Offset(w * 0.50f, h * 0.72f), strokeWidth = 10f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFF78350F), Offset(w * 0.36f, h * 0.70f), Size(w * 0.28f, h * 0.08f), CornerRadius(12f, 12f))
    val tilt = sin(t * 2f) * 8f
    val leftPan = Offset(w * 0.26f, h * 0.42f + tilt)
    val rightPan = Offset(w * 0.74f, h * 0.42f - tilt)
    drawLine(Color(0xFFD97706), leftPan, rightPan, strokeWidth = 8f, cap = StrokeCap.Round)
    drawArc(Color(0xFFF59E0B), 0f, 180f, true, Offset(leftPan.x - w * 0.08f, leftPan.y + h * 0.08f), Size(w * 0.16f, h * 0.10f))
    drawArc(Color(0xFFF59E0B), 0f, 180f, true, Offset(rightPan.x - w * 0.08f, rightPan.y + h * 0.08f), Size(w * 0.16f, h * 0.10f))
    drawLine(Color(0xFF92400E), leftPan, Offset(leftPan.x, leftPan.y + h * 0.13f), strokeWidth = 3f)
    drawLine(Color(0xFF92400E), rightPan, Offset(rightPan.x, rightPan.y + h * 0.13f), strokeWidth = 3f)
    drawCanvasLabelPill(textMeasurer, "সঠিক ওজন • সৎ ব্যবসা", Offset(w * 0.50f, h * 0.16f), Color(0xFF065F46), Color.White, Color(0xFFFDE047), 12f)
}

internal fun DrawScope.drawProphetIdrisStars(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF1E3A8A))), size = size)
    for (i in 0..14) {
        val sx = ((i * 61 + 17) % 92 + 4) / 100f * w
        val sy = ((i * 43 + 9) % 72 + 6) / 100f * h
        val twinkle = 0.4f + 0.6f * ((sin(t * 3f + i) + 1f) / 2f)
        drawCircle(Color(0xFFFEF08A).copy(alpha = twinkle), 5f, Offset(sx, sy))
    }
    // Glowing golden book & writing quill pen
    drawRoundRect(Color(0xFFFEF9C3), Offset(w * 0.34f, h * 0.52f), Size(w * 0.32f, h * 0.22f), CornerRadius(12f, 12f))
    drawLine(Color(0xFF334155), Offset(w * 0.40f, h * 0.58f), Offset(w * 0.60f, h * 0.58f), strokeWidth = 3f)
    drawLine(Color(0xFF334155), Offset(w * 0.40f, h * 0.65f), Offset(w * 0.56f, h * 0.65f), strokeWidth = 3f)
    drawLine(Color(0xFFF59E0B), Offset(w * 0.62f, h * 0.58f), Offset(w * 0.72f, h * 0.30f + sin(t * 2f) * 6f), strokeWidth = 7f, cap = StrokeCap.Round)
    drawCanvasLabelPill(textMeasurer, "জ্ঞান • কলম • সত্যবাদিতা", Offset(w * 0.50f, h * 0.18f), Color(0xFFF59E0B), Color(0xFF0F172A), null, 12f)
}

internal fun DrawScope.drawLuqmanAdvice(t: Float, isTalking: Boolean, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF38BDF8),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFF15803D).copy(alpha = 0.45f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.55f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF16A34A),
        t = t
    )
    drawCartoonPalmTree(Offset(w * 0.15f, h * 0.65f), h * 0.26f, sin(t) * 0.03f)
    drawCartoonPerson(Offset(w * 0.36f, h * 0.82f), h * 0.28f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White, hairColor = Color(0xFFE2E8F0)), t, true, isTalking = isTalking, armWaveRad = -0.2f, seed = 1)
    drawCartoonPerson(Offset(w * 0.62f, h * 0.82f), h * 0.20f, CartoonCharacterStyle(Color(0xFF2563EB), Color(0xFFFEF08A), hasBeard = false), t, false, seed = 4)
    drawCanvasLabelPill(textMeasurer, "নামায • মা-বাবার সেবা • বিনয়", Offset(w * 0.50f, h * 0.18f), Color(0xFFFEF08A), Color(0xFF065F46), Color(0xFF16A34A), 11.5f)
}

internal fun DrawScope.drawAshabulKahfCave(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0F172A),
        skyBottom = Color(0xFF1E3A8A),
        hillBack = Color(0xFF334155),
        hillMid = Color(0xFF475569),
        groundTop = Color(0xFF15803D),
        groundBottom = Color(0xFF064E3B),
        t = t,
        isNight = true
    )
    val caveArch = Path().apply {
        moveTo(w * 0.20f, h)
        lineTo(w * 0.34f, h * 0.28f)
        quadraticTo(w * 0.50f, h * 0.16f, w * 0.66f, h * 0.28f)
        lineTo(w * 0.80f, h)
        close()
    }
    drawPath(caveArch, Color(0xFF334155))
    drawOval(Color(0xFF020617), Offset(w * 0.35f, h * 0.38f), Size(w * 0.30f, h * 0.48f))
    // Gentle curved golden sunlight arching safely past cave entrance
    val rayAlpha = 0.35f + 0.15f * sin(t * 2f)
    val ray = Path().apply {
        moveTo(w * 0.80f, 0f)
        lineTo(w * 0.94f, 0f)
        lineTo(w * 0.72f, h * 0.80f)
        lineTo(w * 0.62f, h * 0.80f)
        close()
    }
    drawPath(ray, Color(0xFFFEF08A).copy(alpha = rayAlpha))
    drawCanvasLabelPill(textMeasurer, "৩০৯ বছরের নিরাপদ ঘুম", Offset(w * 0.50f, h * 0.18f), Color(0xFFFEF08A), Color(0xFF0F172A), Color(0xFFF59E0B), 11.5f)
}

internal fun DrawScope.drawProphetZakariyaMihrab(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF0F766E), Color(0xFF1E293B))), size = size)
    // Peaceful arched Mihrab sanctuary
    val arch = Path().apply {
        moveTo(w * 0.25f, h * 0.85f)
        lineTo(w * 0.25f, h * 0.42f)
        quadraticTo(w * 0.50f, h * 0.14f, w * 0.75f, h * 0.42f)
        lineTo(w * 0.75f, h * 0.85f)
        close()
    }
    drawPath(arch, Color(0xFF022C22))
    drawPath(arch, Color(0xFFF59E0B), style = Stroke(width = 5f))
    // Hanging golden lantern + warm prayer glow
    val sway = sin(t * 1.6f) * 6f
    drawLine(Color(0xFFFDE68A), Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f + sway, h * 0.35f), strokeWidth = 3f)
    drawCircle(Brush.radialGradient(listOf(Color(0xAAFEF08A), Color.Transparent), Offset(w * 0.50f + sway, h * 0.38f), h * 0.20f), h * 0.20f, Offset(w * 0.50f + sway, h * 0.38f))
    drawCircle(Color(0xFFF59E0B), 10f, Offset(w * 0.50f + sway, h * 0.38f))
    drawCartoonPerson(Offset(w * 0.44f, h * 0.84f), h * 0.25f, CartoonCharacterStyle(Color(0xFF047857), Color.White, hairColor = Color(0xFFE2E8F0)), t, true, armWaveRad = -0.45f, seed = 2)
    drawCartoonPerson(Offset(w * 0.60f, h * 0.85f), h * 0.18f, CartoonCharacterStyle(Color(0xFF0284C7), Color(0xFFFEF08A), hasBeard = false), t, false, seed = 5)
    drawCanvasLabelPill(textMeasurer, "মেহরাবের দোয়া • ইয়াহইয়া (আ.)-এর সুসংবাদ", Offset(w * 0.50f, h * 0.15f), Color(0xFFFEF08A), Color(0xFF064E3B), Color(0xFFF59E0B), 11f)
}

internal fun DrawScope.drawProphetIliyasRain(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0369A1),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF15803D).copy(alpha = 0.60f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.72f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF15803D),
        t = t
    )
    // Gentle mercy raindrops
    for (i in 0..14) {
        val rx = ((i * 59 + 13) % 90 + 5) / 100f * w
        val ry = ((t * 140f + i * 47f) % (h * 0.75f))
        drawLine(Color(0xFFE0F2FE).copy(alpha = 0.75f), Offset(rx, ry), Offset(rx - 4f, ry + 14f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    drawCartoonPalmTree(Offset(w * 0.18f, h * 0.66f), h * 0.25f, sin(t) * 0.03f)
    drawCartoonPerson(Offset(w * 0.50f, h * 0.82f), h * 0.24f, CartoonCharacterStyle(Color(0xFF065F46), Color.White), t, true, armWaveRad = -0.35f, seed = 1)
    drawCanvasLabelPill(textMeasurer, "তাওহীদ • দোয়া ও রহমতের বৃষ্টি", Offset(w * 0.50f, h * 0.16f), Color(0xFF065F46), Color.White, Color(0xFFFDE047), 11.5f)
}

internal fun DrawScope.drawProphetKhidrTwoSeas(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFF0F766E).copy(alpha = 0.45f),
        hillMid = Color(0xFF0D9488).copy(alpha = 0.55f),
        groundTop = Color(0xFF0EA5E9),
        groundBottom = Color(0xFF1E3A8A),
        t = t
    )
    // Gentle rolling sea waves + wooden boat of wisdom
    val bob = sin(t * 2.2f) * 6f
    val boatY = h * 0.68f + bob
    val boat = Path().apply {
        moveTo(w * 0.30f, boatY)
        lineTo(w * 0.70f, boatY)
        lineTo(w * 0.62f, boatY + h * 0.11f)
        lineTo(w * 0.38f, boatY + h * 0.11f)
        close()
    }
    drawPath(boat, Color(0xFF78350F))
    drawCartoonPerson(Offset(w * 0.43f, boatY + 6f), h * 0.19f, CartoonCharacterStyle(Color(0xFF065F46), Color.White), t, true, seed = 1)
    drawCartoonPerson(Offset(w * 0.57f, boatY + 6f), h * 0.19f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF08A)), t, false, seed = 3)
    drawCanvasLabelPill(textMeasurer, "দুই সমুদ্রের মিলন • জ্ঞান ও হিকমত", Offset(w * 0.50f, h * 0.16f), Color(0xFFFEF08A), Color(0xFF0F172A), Color(0xFF0284C7), 11.5f)
}

internal fun DrawScope.drawTabukCaravanDesert(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFFB45309),
        skyBottom = Color(0xFFFDE68A),
        hillBack = Color(0xFF92400E).copy(alpha = 0.55f),
        hillMid = Color(0xFFD97706).copy(alpha = 0.65f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFB45309),
        t = t
    )
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0x00F59E0B)), Offset(w * 0.80f, h * 0.24f), h * 0.20f), h * 0.20f, Offset(w * 0.80f, h * 0.24f))
    val shift = (t * 20f) % (w * 0.18f)
    drawCartoonCamel(Offset(w * 0.28f + shift, h * 0.78f), h * 0.24f, t, isWalking = true, cargoColor = Color(0xFF0F766E), seed = 1)
    drawCartoonCamel(Offset(w * 0.62f + shift * 0.7f, h * 0.80f), h * 0.22f, t + 1f, isWalking = true, cargoColor = Color(0xFFD97706), seed = 2)
    drawCanvasLabelPill(textMeasurer, "তাবূক সফর • দান ও সত্যের তাওবা", Offset(w * 0.50f, h * 0.16f), Color(0xFF064E3B), Color.White, Color(0xFFFDE047), 11.5f)
}

internal fun DrawScope.drawProphetFamilyLanterns(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF042F20), Color(0xFF065F46), Color(0xFF022C22))), size = size)
    for (i in 0..10) {
        val sx = ((i * 73 + 11) % 90 + 5) / 100f * w
        val sy = ((i * 41 + 15) % 45 + 6) / 100f * h
        val alpha = 0.45f + 0.55f * ((sin(t * 2.5f + i) + 1f) / 2f)
        drawCircle(Color(0xFFFEF08A).copy(alpha = alpha), 4f, Offset(sx, sy))
    }
    listOf(0.26f, 0.50f, 0.74f).forEachIndexed { idx, lx ->
        val ly = h * (0.44f + if (idx == 1) -0.05f else 0.03f) + sin(t * 1.8f + idx) * 6f
        drawLine(Color(0xFFFDE68A), Offset(w * lx, 0f), Offset(w * lx, ly - h * 0.08f), strokeWidth = 2.5f)
        drawCircle(Brush.radialGradient(listOf(Color(0xAAFEF08A), Color.Transparent), Offset(w * lx, ly), h * 0.16f), h * 0.16f, Offset(w * lx, ly))
        drawRoundRect(Color(0xFFF59E0B), Offset(w * lx - 14f, ly - 18f), Size(28f, 36f), CornerRadius(8f, 8f))
    }
    drawCanvasLabelPill(textMeasurer, "নবুওয়াত পরিবার ও শামায়েলে মুহাম্মাদিয়া", Offset(w * 0.50f, h * 0.78f), Color(0xFFFEF08A), Color(0xFF064E3B), Color(0xFFF59E0B), 11.5f)
}
