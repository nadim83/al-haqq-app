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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawProphetAdamParadise(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFCCFBF1),
        hillBack = Color(0xFF15803D).copy(alpha = 0.6f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.72f),
        groundTop = Color(0xFF86EFAC),
        groundBottom = Color(0xFF16A34A),
        t = t
    )
    // Lush Garden of Paradise trees & sparkling river
    drawCartoonPalmTree(Offset(w * 0.16f, h * 0.68f), h * 0.28f, sin(t) * 0.03f)
    drawCartoonPalmTree(Offset(w * 0.84f, h * 0.68f), h * 0.28f, sin(t + 1.2f) * 0.03f)
    drawOval(Color(0xFF38BDF8), Offset(w * 0.28f, h * 0.76f), Size(w * 0.44f, h * 0.16f))
    // Golden floating lights of mercy
    for (i in 0..7) {
        val sx = w * (0.20f + i * 0.09f)
        val sy = h * (0.28f + sin(t * 2f + i) * 0.06f)
        drawCircle(Color(0xFFFEF08A), 6f, Offset(sx, sy))
    }
}

internal fun DrawScope.drawProphetNuhArk(t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF38BDF8), Color(0xFFBAE6FD))), size = size)
    // Rainbow arching peacefully over the Ark
    drawArc(Color(0xFFF59E0B).copy(alpha = 0.6f), 180f, 180f, false, Offset(w * 0.15f, h * 0.10f), Size(w * 0.70f, h * 0.56f), style = Stroke(10f))
    drawArc(Color(0xFF22C55E).copy(alpha = 0.6f), 180f, 180f, false, Offset(w * 0.19f, h * 0.14f), Size(w * 0.62f, h * 0.52f), style = Stroke(10f))

    // Rocking Giant Wooden Ark
    val bob = sin(t * 2.2f) * 10f
    val arkLeft = w * 0.22f
    val arkTop = h * 0.44f + bob
    drawRoundRect(Color(0xFF92400E), Offset(arkLeft + w * 0.12f, arkTop - h * 0.10f), Size(w * 0.32f, h * 0.14f), CornerRadius(10f, 10f))
    val hull = Path().apply {
        moveTo(arkLeft, arkTop)
        lineTo(arkLeft + w * 0.56f, arkTop)
        lineTo(arkLeft + w * 0.48f, arkTop + h * 0.18f)
        lineTo(arkLeft + w * 0.08f, arkTop + h * 0.18f)
        close()
    }
    drawPath(hull, Color(0xFF78350F))

    // Animated rolling ocean waves
    val waveY = h * 0.62f
    val wave = Path().apply {
        moveTo(0f, waveY)
        for (i in 0..8) {
            val wx = w * (i / 8f)
            val wy = waveY + sin(t * 3.5f + i) * 14f
            lineTo(wx, wy)
        }
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(wave, Color(0xFF0284C7))
}

internal fun DrawScope.drawProphetIbrahimFire(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFFB45309).copy(alpha = 0.45f),
        hillMid = Color(0xFFD97706).copy(alpha = 0.55f),
        groundTop = Color(0xFF86EFAC),
        groundBottom = Color(0xFF15803D),
        t = t
    )
    // Outer soft orange flames transforming into cool lush blooming garden inside!
    val center = Offset(w * 0.50f, h * 0.64f)
    for (i in -3..3) {
        val fh = h * (0.24f + 0.05f * abs(sin(t * 6f + i)))
        drawOval(Color(0xFFF97316).copy(alpha = 0.85f), Offset(center.x + i * w * 0.055f - w * 0.04f, center.y - fh), Size(w * 0.08f, fh))
    }
    drawCircle(Color(0xFF22C55E), h * 0.14f, Offset(w * 0.50f, h * 0.60f))
    drawCircle(Color(0xFFFDE047), h * 0.06f, Offset(w * 0.42f, h * 0.62f))
    drawCircle(Color(0xFFF472B6), h * 0.06f, Offset(w * 0.58f, h * 0.62f))
    drawCanvasLabelPill(textMeasurer, "শীতল ও শান্তিময় বাগান!", Offset(w * 0.50f, h * 0.22f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 12f)
}

internal fun DrawScope.drawProphetIbrahimKaaba(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF38BDF8),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFFD97706).copy(alpha = 0.5f),
        hillMid = Color(0xFFF59E0B).copy(alpha = 0.6f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    // Early sandstone Kaaba walls being raised with care
    val kbLeft = w * 0.38f
    val kbTop = h * 0.46f
    drawRect(Color(0xFFA8A29E), Offset(kbLeft, kbTop), Size(w * 0.24f, h * 0.26f))
    drawRect(Color(0xFF78716C), Offset(kbLeft, kbTop + h * 0.13f), Size(w * 0.24f, h * 0.03f))
    // Maqam glow + two respectful silhouette helpers lifting stone
    drawCircle(Color(0x66FEF08A), h * 0.10f, Offset(w * 0.50f, h * 0.54f))
    drawCartoonPerson(Offset(w * 0.26f, h * 0.80f), h * 0.27f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, armWaveRad = -0.4f, seed = 1)
    drawCartoonPerson(Offset(w * 0.74f, h * 0.80f), h * 0.24f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF08A), hasBeard = false), t, false, armWaveRad = -0.4f, seed = 2)
}

internal fun DrawScope.drawProphetYusufWellStars(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF1E1B4B),
        skyBottom = Color(0xFF312E81),
        hillBack = Color(0xFF475569),
        hillMid = Color(0xFF64748B),
        groundTop = Color(0xFF92400E),
        groundBottom = Color(0xFF451A03),
        t = t,
        isNight = true
    )
    // 11 Glowing Dream Stars arranged gracefully around crescent moon
    for (i in 0..10) {
        val ang = -PI.toFloat() * 0.9f + i * (PI.toFloat() * 0.8f / 10f)
        val sx = w * 0.50f + cos(ang) * w * 0.34f
        val sy = h * 0.42f + sin(ang) * h * 0.22f
        val pulse = w * (0.014f + 0.004f * sin(t * 4f + i))
        drawCircle(Color(0xFFFEF08A), pulse, Offset(sx, sy))
    }
    // Stone desert well in foreground
    drawOval(Color(0xFF78716C), Offset(w * 0.38f, h * 0.68f), Size(w * 0.24f, h * 0.14f))
    drawOval(Color(0xFF0F172A), Offset(w * 0.41f, h * 0.70f), Size(w * 0.18f, h * 0.09f))
}

internal fun DrawScope.drawProphetYusufPalace(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFBBF24))), size = size)
    drawRect(Color(0xFFB45309), Offset(w * 0.20f, h * 0.24f), Size(w * 0.60f, h * 0.54f))
    drawRoundRect(Color(0xFF78350F), Offset(w * 0.42f, h * 0.48f), Size(w * 0.16f, h * 0.30f), CornerRadius(24f, 24f))
    drawCanvasLabelPill(textMeasurer, "ক্ষমা ও প্রজ্ঞার বিজয়!", Offset(w * 0.50f, h * 0.14f), Color(0xFF065F46), Color.White, Color(0xFFFEF08A), 12f)
    drawCartoonPerson(Offset(w * 0.30f, h * 0.84f), h * 0.26f, CartoonCharacterStyle(Color(0xFF0F766E), Color(0xFFFEF08A)), t, true, armWaveRad = -0.3f, seed = 1)
    drawCartoonPerson(Offset(w * 0.70f, h * 0.84f), h * 0.26f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color.White), t, false, seed = 3)
}

internal fun DrawScope.drawProphetMusaSea(t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF38BDF8))), size = size)
    // Two towering turquoise water walls parted magically!
    val ripple = sin(t * 4f) * 8f
    drawRoundRect(Color(0xFF06B6D4), Offset(0f, h * 0.26f), Size(w * 0.32f + ripple, h * 0.74f), CornerRadius(28f, 28f))
    drawRoundRect(Color(0xFF06B6D4), Offset(w * 0.68f - ripple, h * 0.26f), Size(w * 0.34f + ripple, h * 0.74f), CornerRadius(28f, 28f))
    // Safe dry sandy path in the center!
    val pathShape = Path().apply {
        moveTo(w * 0.36f, h * 0.30f)
        lineTo(w * 0.64f, h * 0.30f)
        lineTo(w * 0.76f, h)
        lineTo(w * 0.24f, h)
        close()
    }
    drawPath(pathShape, Color(0xFFFDE68A))
    // Rising wooden staff silhouette + golden light
    drawLine(Color(0xFF78350F), Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, h * 0.78f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawCircle(Color(0x88FEF08A), h * 0.08f, Offset(w * 0.50f, h * 0.42f))
}

internal fun DrawScope.drawProphetMusaTur(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0F172A),
        skyBottom = Color(0xFF1E3A8A),
        hillBack = Color(0xFF334155),
        hillMid = Color(0xFF475569),
        groundTop = Color(0xFF1E293B),
        groundBottom = Color(0xFF0F172A),
        t = t,
        isNight = true
    )
    // Radiant golden Nur beam resting on Mount Tur summit
    val summit = Offset(w * 0.50f, h * 0.34f)
    val glowR = h * (0.28f + 0.04f * sin(t * 3f))
    drawCircle(Brush.radialGradient(listOf(Color(0xCCFEF08A), Color.Transparent), summit, glowR), glowR, summit)
    val mountain = Path().apply {
        moveTo(w * 0.14f, h)
        lineTo(summit.x, summit.y)
        lineTo(w * 0.86f, h)
        close()
    }
    drawPath(mountain, Color(0xFF334155))
}

internal fun DrawScope.drawProphetSulaymanKingdom(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF15803D).copy(alpha = 0.45f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.55f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF16A34A),
        t = t
    )
    // Golden domed palace
    drawRect(Color(0xFFFEF3C7), Offset(w * 0.25f, h * 0.42f), Size(w * 0.50f, h * 0.28f))
    drawArc(Color(0xFFF59E0B), 180f, 180f, true, Offset(w * 0.40f, h * 0.24f), Size(w * 0.20f, h * 0.22f))
    // Flying colorful Hoopoe (Hudhud) birds
    drawCartoonAbabilBird(Offset(w * (0.25f + (t * 0.04f) % 0.5f), h * 0.22f), h * 0.10f, t, 1)
    drawCartoonAbabilBird(Offset(w * (0.65f + (t * 0.03f) % 0.35f), h * 0.18f), h * 0.08f, t, 3)
}

internal fun DrawScope.drawProphetYunusWhale(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF0369A1), Color(0xFF0284C7))), size = size)
    // Bright peaceful crescent moon above ocean
    drawCircle(Color(0xFFFEF08A), h * 0.07f, Offset(w * 0.78f, h * 0.18f))
    // Giant gentle blue whale gliding through sea
    val bob = sin(t * 2f) * 10f
    val whaleC = Offset(w * 0.50f, h * 0.62f + bob)
    drawOval(Color(0xFF1D4ED8), Offset(whaleC.x - w * 0.26f, whaleC.y - h * 0.14f), Size(w * 0.52f, h * 0.28f))
    drawCircle(Color.White, h * 0.03f, Offset(whaleC.x + w * 0.16f, whaleC.y - h * 0.03f))
    drawCircle(Color.Black, h * 0.015f, Offset(whaleC.x + w * 0.165f, whaleC.y - h * 0.03f))
    // Glowing prayer bubble rising to heaven
    drawCanvasLabelPill(
        textMeasurer, "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ",
        Offset(w * 0.50f, h * 0.30f + sin(t * 2.5f) * 5f),
        Color(0xFFFEF08A), Color(0xFF0F172A), Color(0xFF38BDF8), 11.5f
    )
}

internal fun DrawScope.drawProphetIsaMiracles(t: Float) {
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
    // Radiant light of mercy & pure white doves taking flight
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Brush.radialGradient(listOf(Color(0xAAFEF08A), Color.Transparent), c, h * 0.26f), h * 0.26f, c)
    listOf(0.28f to 0.34f, 0.52f to 0.22f, 0.72f to 0.30f).forEachIndexed { idx, (dx, dy) ->
        val x = w * ((dx + t * 0.035f) % 1.0f)
        val y = h * (dy + sin(t * 3f + idx) * 0.03f)
        drawOval(Color.White, Offset(x - 16f, y - 8f), Size(32f, 16f))
        drawCircle(Color.White, 8f, Offset(x + 14f, y - 6f))
    }
}

internal fun DrawScope.drawProphetAyyubSpring(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF15803D).copy(alpha = 0.5f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.65f),
        groundTop = Color(0xFF86EFAC),
        groundBottom = Color(0xFF16A34A),
        t = t
    )
    // Healing turquoise spring bubbling with blooming pink & gold flowers
    val well = Offset(w * 0.50f, h * 0.72f)
    drawOval(Color(0xFF06B6D4), Offset(well.x - w * 0.16f, well.y - h * 0.08f), Size(w * 0.32f, h * 0.16f))
    for (i in 0..5) {
        val dropY = well.y - ((t * 80f + i * 24f) % (h * 0.22f))
        drawCircle(Color(0xFFA5F3FC), 7f, Offset(well.x + sin(t * 3f + i) * 24f, dropY))
    }
    listOf(0.22f, 0.30f, 0.70f, 0.78f).forEachIndexed { i, fx ->
        drawCircle(if (i % 2 == 0) Color(0xFFF472B6) else Color(0xFFFDE047), h * 0.032f, Offset(w * fx, h * 0.78f))
    }
}
