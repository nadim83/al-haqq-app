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

internal fun DrawScope.drawSceneJahiliyyahDesert(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF7C2D12),
        skyBottom = Color(0xFFFB923C),
        hillBack = Color(0xFF451A03).copy(alpha = 0.65f),
        hillMid = Color(0xFF9A3412).copy(alpha = 0.7f),
        groundTop = Color(0xFFD97706),
        groundBottom = Color(0xFF78350F),
        t = t
    )
    drawCartoonKaaba(Offset(w * 0.50f, h * 0.64f), w * 0.16f)
    // Symbolic stone pillars representing ancient deviation (non-humanoid respectful blocks)
    listOf(0.24f, 0.34f, 0.66f, 0.76f).forEachIndexed { i, px ->
        drawRoundRect(
            color = Color(0xFF57534E),
            topLeft = Offset(w * px - w * 0.025f, h * (0.56f + (i % 2) * 0.03f)),
            size = Size(w * 0.05f, h * 0.16f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
    // Single golden ray of hope piercing dark clouds
    val beamA = 0.25f + 0.18f * sin(t * 2.5f)
    val ray = Path().apply {
        moveTo(w * 0.45f, 0f)
        lineTo(w * 0.56f, 0f)
        lineTo(w * 0.62f, h * 0.66f)
        lineTo(w * 0.38f, h * 0.66f)
        close()
    }
    drawPath(ray, Color(0xFFFEF08A).copy(alpha = beamA))
}

internal fun DrawScope.drawSceneHilfulFudul(t: Float, isTalking: Boolean, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))), size = size)
    // Warm sunlit courtyard pillars
    drawRect(Color(0xFF92400E).copy(alpha = 0.35f), Offset(w * 0.08f, 0f), Size(w * 0.07f, h * 0.76f))
    drawRect(Color(0xFF92400E).copy(alpha = 0.35f), Offset(w * 0.85f, 0f), Size(w * 0.07f, h * 0.76f))
    // Agreement table & glowing covenant scroll
    drawRoundRect(Color(0xFF78350F), Offset(w * 0.30f, h * 0.65f), Size(w * 0.40f, h * 0.14f), CornerRadius(12f, 12f))
    drawRoundRect(Color.White, Offset(w * 0.42f, h * 0.58f), Size(w * 0.16f, h * 0.09f), CornerRadius(6f, 6f))
    drawCartoonPerson(Offset(w * 0.24f, h * 0.84f), h * 0.27f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, isTalking = isTalking, armWaveRad = -0.25f, seed = 1)
    drawCartoonPerson(Offset(w * 0.76f, h * 0.84f), h * 0.27f, CartoonCharacterStyle(Color(0xFF1E40AF), Color(0xFFFEF08A)), t, false, isTalking = isTalking, armWaveRad = -0.25f, seed = 3)
    drawCanvasLabelPill(textMeasurer, "হিলফুল ফুজুল • ন্যায়ের চুক্তি", Offset(w * 0.50f, h * 0.18f), Color(0xFF065F46), Color.White, Color(0xFFFDE047), 11.5f)
}

internal fun DrawScope.drawSceneHabashaNegus(t: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFFDBEAFE))), size = size)
    // Arched royal hall windows
    listOf(0.20f, 0.50f, 0.80f).forEach { wx ->
        drawRoundRect(Color(0xFFFEF08A).copy(alpha = 0.75f), Offset(w * (wx - 0.07f), h * 0.14f), Size(w * 0.14f, h * 0.30f), CornerRadius(26f, 26f))
    }
    // Red carpet floor
    drawRect(Color(0xFF991B1B), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
    // Golden throne on right
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.72f, h * 0.44f), Size(w * 0.16f, h * 0.30f), CornerRadius(14f, 14f))
    // Ja'far (RA) speaking respectfully to King Negus
    drawCartoonPerson(Offset(w * 0.28f, h * 0.84f), h * 0.29f, CartoonCharacterStyle(Color(0xFF047857), Color.White), t, true, isTalking = isTalking, armWaveRad = -0.2f, seed = 1)
    drawCartoonPerson(Offset(w * 0.70f, h * 0.82f), h * 0.28f, CartoonCharacterStyle(Color(0xFF7C3AED), Color(0xFFFACC15)), t, false, isTalking = false, seed = 5)
}

internal fun DrawScope.drawSceneShibBoycott(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF475569),
        skyBottom = Color(0xFF94A3B8),
        hillBack = Color(0xFF334155),
        hillMid = Color(0xFF64748B),
        groundTop = Color(0xFFA8A29E),
        groundBottom = Color(0xFF57534E),
        t = t
    )
    // Valley tents
    listOf(0.20f, 0.78f).forEach { tx ->
        val tent = Path().apply {
            moveTo(w * (tx - 0.10f), h * 0.75f)
            lineTo(w * tx, h * 0.52f)
            lineTo(w * (tx + 0.10f), h * 0.75f)
            close()
        }
        drawPath(tent, Color(0xFF78350F))
    }
    // Boycott parchment scroll in center with termite glow
    drawRoundRect(Color(0xFFFFFBEB), Offset(w * 0.39f, h * 0.30f), Size(w * 0.22f, h * 0.28f), CornerRadius(10f, 10f))
    drawCanvasLabelPill(
        textMeasurer, "বিসমিকাল্লাহুম্মা",
        Offset(w * 0.50f, h * 0.42f + sin(t * 2f) * 3f),
        Color(0xFFFEF08A), Color(0xFF78350F), Color(0xFF16A34A), 10.5f
    )
    drawCartoonPerson(Offset(w * 0.36f, h * 0.84f), h * 0.23f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, seed = 2)
    drawCartoonPerson(Offset(w * 0.64f, h * 0.84f), h * 0.23f, CartoonCharacterStyle(Color(0xFF1E3A8A), Color(0xFFE2E8F0)), t, false, seed = 4)
}

internal fun DrawScope.drawSceneTaifPrayer(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0369A1),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF475569).copy(alpha = 0.65f),
        hillMid = Color(0xFF15803D).copy(alpha = 0.5f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF22C55E),
        t = t
    )
    // Lush grape garden trees at Taif
    drawCartoonPalmTree(Offset(w * 0.16f, h * 0.68f), h * 0.26f, sin(t) * 0.03f)
    drawCartoonPalmTree(Offset(w * 0.84f, h * 0.68f), h * 0.26f, sin(t + 1.2f) * 0.03f)
    // Gentle heavenly light descending in mercy
    val glowR = h * (0.28f + 0.05f * sin(t * 2.5f))
    drawCircle(Brush.radialGradient(listOf(Color(0x88FEF08A), Color.Transparent), Offset(w * 0.50f, h * 0.40f), glowR), glowR, Offset(w * 0.50f, h * 0.40f))
    // Soft falling petals of mercy
    for (i in 0..8) {
        val px = w * ((i * 11 + 8) / 100f) + sin(t * 2f + i) * 10f
        val py = ((t * 40f + i * 32f) % (h * 0.85f))
        drawCircle(Color(0xFFFBCFE8), 5f, Offset(px, py))
    }
}

internal fun DrawScope.drawSceneMirajNight(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF020617),
        skyBottom = Color(0xFF312E81),
        hillBack = Color(0xFF1E1B4B),
        hillMid = Color(0xFF312E81),
        groundTop = Color(0xFF0F172A),
        groundBottom = Color(0xFF020617),
        t = t,
        isNight = true
    )
    // Golden Dome of Masjid al-Aqsa silhouette
    drawRect(Color(0xFF334155), Offset(w * 0.30f, h * 0.58f), Size(w * 0.40f, h * 0.20f))
    drawArc(Color(0xFFF59E0B), 180f, 180f, true, Offset(w * 0.40f, h * 0.40f), Size(w * 0.20f, h * 0.24f))
    // Ascending celestial starlight pillar
    val alpha = 0.35f + 0.25f * sin(t * 3f)
    val beam = Path().apply {
        moveTo(w * 0.44f, 0f)
        lineTo(w * 0.56f, 0f)
        lineTo(w * 0.62f, h * 0.44f)
        lineTo(w * 0.38f, h * 0.44f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(Color(0xFFFEF08A).copy(alpha = alpha), Color(0xFF38BDF8).copy(alpha = 0.1f))))
    for (i in 0..5) {
        val sy = h * (0.38f - ((t * 0.14f + i * 0.18f) % 0.38f))
        val sx = w * (0.46f + (i % 3) * 0.04f)
        drawCircle(Color(0xFFFEF08A), 5f, Offset(sx, sy))
    }
}

internal fun DrawScope.drawSceneMasjidBrotherhood(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFF15803D).copy(alpha = 0.4f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.55f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF16A34A),
        t = t
    )
    drawRect(Color(0xFFFEF3C7), Offset(w * 0.22f, h * 0.40f), Size(w * 0.56f, h * 0.24f))
    drawArc(Color(0xFF15803D), 180f, 180f, true, Offset(w * 0.41f, h * 0.22f), Size(w * 0.18f, h * 0.22f))
    drawCartoonPerson(Offset(w * 0.34f, h * 0.84f), h * 0.24f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, armWaveRad = -0.35f, seed = 1)
    drawCartoonPerson(Offset(w * 0.66f, h * 0.84f), h * 0.24f, CartoonCharacterStyle(Color(0xFF2563EB), Color(0xFFFEF08A)), t, false, armWaveRad = -0.35f, seed = 2)
    drawCanvasLabelPill(textMeasurer, "মদীনার সনদ ও ভ্রাতৃত্ব", Offset(w * 0.50f, h * 0.14f), Color(0xFF065F46), Color.White, Color(0xFFFDE047), 11f)
}

internal fun DrawScope.drawSceneUhudArchers(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFFEA580C),
        skyBottom = Color(0xFFFED7AA),
        hillBack = Color(0xFF7C2D12).copy(alpha = 0.7f),
        hillMid = Color(0xFFB45309).copy(alpha = 0.75f),
        groundTop = Color(0xFFFDBA74),
        groundBottom = Color(0xFFC2410C),
        t = t
    )
    // Jabal al-Rumat archers hill mound
    val hill = Path().apply {
        moveTo(w * 0.10f, h * 0.74f)
        quadraticTo(w * 0.34f, h * 0.34f, w * 0.58f, h * 0.74f)
        close()
    }
    drawPath(hill, Color(0xFF92400E))
    drawCartoonPerson(Offset(w * 0.28f, h * 0.57f), h * 0.21f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, seed = 1)
    drawCartoonPerson(Offset(w * 0.42f, h * 0.59f), h * 0.21f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF08A)), t, true, seed = 2)
}

internal fun DrawScope.drawSceneKhandaqTrench(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF92400E).copy(alpha = 0.45f),
        hillMid = Color(0xFFD97706).copy(alpha = 0.55f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    // Deep protective trench curving across center
    drawRoundRect(Color(0xFF451A03), Offset(0f, h * 0.64f), Size(w, h * 0.15f), CornerRadius(18f, 18f))
    drawLine(Color(0xFF78350F), Offset(0f, h * 0.64f), Offset(w, h * 0.64f), strokeWidth = 6f)
    // Companions digging bravely
    drawCartoonPerson(Offset(w * 0.30f, h * 0.66f), h * 0.22f, CartoonCharacterStyle(Color(0xFF047857), Color.White), t, true, isTalking = true, armWaveRad = sin(t * 4f) * 0.35f, seed = 1)
    drawCartoonPerson(Offset(w * 0.65f, h * 0.66f), h * 0.22f, CartoonCharacterStyle(Color(0xFF1E40AF), Color(0xFFFEF08A)), t, false, isTalking = true, armWaveRad = sin(t * 4f + 1f) * 0.35f, seed = 3)
}

internal fun DrawScope.drawSceneLettersEmperors(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF4338CA))), size = size)
    listOf(0.24f to "রোম", 0.50f to "মিসর", 0.76f to "হাবশা").forEachIndexed { idx, (lx, label) ->
        val bob = sin(t * 2.5f + idx) * 6f
        val topLeft = Offset(w * (lx - 0.08f), h * 0.38f + bob)
        drawRoundRect(Color(0xFFFEF9C3), topLeft, Size(w * 0.16f, h * 0.24f), CornerRadius(10f, 10f))
        // Red wax seal with gold ring
        drawCircle(Color(0xFFDC2626), w * 0.025f, Offset(topLeft.x + w * 0.08f, topLeft.y + h * 0.12f))
        drawCanvasLabelPill(textMeasurer, label, Offset(w * lx, h * 0.72f), Color(0xFFF59E0B), Color(0xFF1E1B4B), null, 11f)
    }
    drawCanvasLabelPill(textMeasurer, "মুহাম্মাদুর রাসূলুল্লাহ ﷺ", Offset(w * 0.50f, h * 0.18f), Color(0xFFFEF08A), Color(0xFF451A03), Color(0xFFF59E0B), 12f)
}

internal fun DrawScope.drawSceneKhaybarFortress(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0369A1),
        skyBottom = Color(0xFF7DD3FC),
        hillBack = Color(0xFF78350F).copy(alpha = 0.6f),
        hillMid = Color(0xFFB45309).copy(alpha = 0.7f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    // Stone fortress wall & arched gate
    drawRect(Color(0xFF78716C), Offset(w * 0.22f, h * 0.32f), Size(w * 0.56f, h * 0.38f))
    drawRoundRect(Color(0xFF44403C), Offset(w * 0.42f, h * 0.48f), Size(w * 0.16f, h * 0.22f), CornerRadius(24f, 24f))
    // Fluttering emerald victory banner
    val wave = sin(t * 5f) * 8f
    drawLine(Color(0xFF451A03), Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.34f), strokeWidth = 5f)
    val flag = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        quadraticTo(w * 0.58f, h * 0.10f + wave, w * 0.66f, h * 0.14f - wave)
        lineTo(w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(flag, Color(0xFF16A34A))
}

internal fun DrawScope.drawSceneHunaynTabuk(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFFDE68A),
        hillBack = Color(0xFFD97706).copy(alpha = 0.55f),
        hillMid = Color(0xFFF59E0B).copy(alpha = 0.65f),
        groundTop = Color(0xFFFDE047),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    val shift = (t * 0.04f) % 0.3f
    drawCartoonCamel(Offset(w * (0.20f + shift), h * 0.78f), h * 0.25f, t, true, Color(0xFF16A34A), seed = 1)
    drawCartoonCamel(Offset(w * (0.50f + shift), h * 0.80f), h * 0.27f, t, true, Color(0xFF0284C7), seed = 2)
    drawCartoonPerson(Offset(w * (0.76f - shift * 0.4f), h * 0.80f), h * 0.24f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, false, isTalking = true, seed = 4)
}

internal fun DrawScope.drawSceneFinalMosque(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0F172A),
        skyBottom = Color(0xFF1E3A8A),
        hillBack = Color(0xFF064E3B),
        hillMid = Color(0xFF047857),
        groundTop = Color(0xFF022C22),
        groundBottom = Color(0xFF020617),
        t = t,
        isNight = true
    )
    // Peaceful glowing Green Dome of Masjid an-Nabawi
    val glow = h * (0.26f + 0.03f * sin(t * 2f))
    drawCircle(Brush.radialGradient(listOf(Color(0x664ADE80), Color.Transparent), Offset(w * 0.50f, h * 0.46f), glow), glow, Offset(w * 0.50f, h * 0.46f))
    drawRect(Color(0xFFFEF3C7), Offset(w * 0.24f, h * 0.52f), Size(w * 0.52f, h * 0.26f))
    drawArc(Color(0xFF16A34A), 180f, 180f, true, Offset(w * 0.39f, h * 0.31f), Size(w * 0.22f, h * 0.27f))
    drawRect(Color(0xFFF59E0B), Offset(w * 0.72f, h * 0.24f), Size(w * 0.05f, h * 0.54f))
}

internal fun DrawScope.drawSceneNobleCharacter(t: Float, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF10B981))), size = size)
    // Radiant golden geometric ring of mercy & character
    val c = Offset(w * 0.50f, h * 0.48f)
    val r = h * (0.26f + 0.02f * sin(t * 2.5f))
    drawCircle(Brush.radialGradient(listOf(Color(0xAAFEF08A), Color.Transparent), c, r * 1.45f), r * 1.45f, c)
    for (i in 0..11) {
        val ang = t * 0.35f + i * (PI.toFloat() / 6f)
        drawCircle(Color(0xFFFEF08A), 6f, Offset(c.x + cos(ang) * r, c.y + sin(ang) * r))
    }
    drawCanvasLabelPill(textMeasurer, "রহমাতুল্লিল আলামীন ﷺ", c, Color(0xFFFEF08A), Color(0xFF064E3B), Color(0xFFF59E0B), 13f)
    drawCanvasLabelPill(textMeasurer, "সততা • ক্ষমা • বিনয় • দয়া", Offset(w * 0.50f, h * 0.74f), Color.Black.copy(alpha = 0.45f), Color.White, null, 11f)
}
