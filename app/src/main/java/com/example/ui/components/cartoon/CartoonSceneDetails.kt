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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawCanvasLabelPill(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    bgColor: Color,
    textColor: Color,
    borderColor: Color? = null,
    fontSizeSp: Float = 11f
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = textColor,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Bold
        )
    )
    val padX = 14f
    val padY = 8f
    val boxW = result.size.width + padX * 2f
    val boxH = result.size.height + padY * 2f
    val topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f)

    drawRoundRect(
        color = bgColor,
        topLeft = topLeft,
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(boxH / 2f, boxH / 2f)
    )
    if (borderColor != null) {
        drawRoundRect(
            color = borderColor,
            topLeft = topLeft,
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(boxH / 2f, boxH / 2f),
            style = Stroke(width = 2.5f)
        )
    }
    drawText(
        textLayoutResult = result,
        topLeft = Offset(topLeft.x + padX, topLeft.y + padY)
    )
}

internal fun DrawScope.drawSceneMakkahPanorama(t: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF38BDF8),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFFD97706).copy(alpha = 0.45f),
        hillMid = Color(0xFFFBBF24).copy(alpha = 0.55f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFF59E0B),
        t = t
    )
    drawPastelMakkahHouses(startYRatio = 0.36f, houseHeightRatio = 0.19f)
    drawCartoonPalmTree(Offset(w * 0.14f, h * 0.62f), h * 0.25f, sin(t * 1.4f) * 0.04f)
    drawCartoonPalmTree(Offset(w * 0.86f, h * 0.60f), h * 0.27f, sin(t * 1.4f + 1.5f) * 0.04f)
    drawCartoonKaaba(Offset(w * 0.50f, h * 0.66f), w * 0.18f)

    // Cheerful townspeople walking/standing near Kaaba courtyard
    drawCartoonPerson(
        feetPos = Offset(w * 0.27f, h * 0.78f),
        charHeight = h * 0.25f,
        style = CartoonCharacterStyle(Color(0xFF0F766E), Color(0xFFF8FAFC)),
        t = t,
        facingRight = true,
        isWalking = true,
        isTalking = isTalking,
        seed = 1
    )
    drawCartoonPerson(
        feetPos = Offset(w * 0.72f, h * 0.79f),
        charHeight = h * 0.24f,
        style = CartoonCharacterStyle(Color(0xFF9333EA), Color(0xFFFEF08A)),
        t = t,
        facingRight = false,
        isWalking = false,
        isTalking = isTalking,
        seed = 3
    )
}

internal fun DrawScope.drawSceneFamilyTree(
    t: Float,
    beatProgress: Float,
    textMeasurer: TextMeasurer
) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF311068), Color(0xFF4C1D95), Color(0xFF1E1B4B))),
        size = size
    )
    // Twinkling stars in purple sky
    for (i in 0..14) {
        val sx = ((i * 73 + 19) % 94 + 3) / 100f * w
        val sy = ((i * 47 + 11) % 85 + 5) / 100f * h
        val alpha = 0.25f + 0.65f * ((sin(t * 2.5f + i) + 1f) / 2f)
        drawCircle(Color(0xFFFDE68A).copy(alpha = alpha), radius = w * 0.004f, center = Offset(sx, sy))
    }

    // Connecting glowing tree lines
    val lineColor = Color(0xFFFBBF24).copy(alpha = 0.75f)
    val pTop = Offset(w * 0.50f, h * 0.16f)
    val pIsmail = Offset(w * 0.30f, h * 0.36f)
    val pIshaq = Offset(w * 0.72f, h * 0.36f)
    val pHashim = Offset(w * 0.30f, h * 0.54f)
    val pMuttalib = Offset(w * 0.48f, h * 0.68f)
    val pAbdullah = Offset(w * 0.66f, h * 0.68f)
    val pNabi = Offset(w * 0.56f, h * 0.85f)

    drawLine(lineColor, pTop, pIsmail, strokeWidth = 4f)
    drawLine(lineColor, pTop, pIshaq, strokeWidth = 4f)
    drawLine(lineColor, pIsmail, pHashim, strokeWidth = 4f)
    drawLine(lineColor, pHashim, pMuttalib, strokeWidth = 4f)
    drawLine(lineColor, pMuttalib, pAbdullah, strokeWidth = 4f)
    drawLine(lineColor, pAbdullah, pNabi, strokeWidth = 5f)

    val reveal = beatProgress
    drawCanvasLabelPill(
        textMeasurer, "ইব্রাহীম (আ.)", pTop,
        Color(0xFFF59E0B), Color(0xFF1E1B4B), Color.White, 12f
    )
    if (reveal >= 0.08f) {
        drawCanvasLabelPill(textMeasurer, "ইসমাইল (আ.)", pIsmail, Color(0xFF0EA5E9), Color.White, Color(0xFFBAE6FD), 11f)
        drawCanvasLabelPill(textMeasurer, "ইসহাক (আ.)", pIshaq, Color(0xFF6366F1), Color.White, Color(0xFFC7D2FE), 11f)
    }
    if (reveal >= 0.22f) {
        drawCanvasLabelPill(textMeasurer, "হাশিম (প্রপিতামহ)", pHashim, Color(0xFF10B981), Color.White, Color(0xFFA7F3D0), 11f)
    }
    if (reveal >= 0.40f) {
        drawCanvasLabelPill(textMeasurer, "আব্দুল মুত্তালিব", pMuttalib, Color(0xFF14B8A6), Color.White, Color(0xFF99F6E4), 10.5f)
        drawCanvasLabelPill(textMeasurer, "আব্দুল্লাহ", pAbdullah, Color(0xFF0284C7), Color.White, Color(0xFFBAE6FD), 11f)
    }
    // Radiant final node: Muhammad (PBUH)
    val pulseR = w * (0.09f + 0.015f * sin(t * 4f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x99FDE047), Color.Transparent), pNabi, pulseR * 1.4f),
        radius = pulseR * 1.4f,
        center = pNabi
    )
    drawCanvasLabelPill(
        textMeasurer, "★ মুহাম্মদ (সা.) ★", pNabi,
        Color(0xFFFEF08A), Color(0xFF451A03), Color(0xFFF59E0B), 13f
    )
}

internal fun DrawScope.drawSceneCaravanCamels(t: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFFF59E0B).copy(alpha = 0.50f),
        hillMid = Color(0xFFFBBF24).copy(alpha = 0.72f),
        groundTop = Color(0xFFFDE047),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    // Bright cartoon sun
    drawCircle(Color(0xFFFEF08A), radius = h * 0.11f, center = Offset(w * 0.85f, h * 0.16f))
    drawCartoonPalmTree(Offset(w * 0.12f, h * 0.57f), h * 0.22f, sin(t) * 0.03f)
    drawCartoonPalmTree(Offset(w * 0.90f, h * 0.58f), h * 0.24f, sin(t + 1f) * 0.03f)

    // Smooth walking camel caravan loop across desert!
    val shift = (t * 0.055f) % 1.35f
    val camelOffsets = listOf(0.0f, 0.28f, 0.56f)
    val cargoColors = listOf(Color(0xFF16A34A), Color(0xFFDC2626), Color(0xFF2563EB))
    camelOffsets.forEachIndexed { idx, baseOff ->
        val xNorm = ((shift + baseOff) % 1.35f) - 0.18f
        drawCartoonCamel(
            feetPos = Offset(w * xNorm, h * (0.76f + (idx % 2) * 0.04f)),
            camelHeight = h * 0.30f,
            t = t,
            isWalking = true,
            cargoColor = cargoColors[idx % cargoColors.size],
            riderStyle = if (idx == 0) CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF3C7)) else null,
            seed = idx + 2
        )
    }

    // Merchant walking beside caravan
    drawCartoonPerson(
        feetPos = Offset(w * (((shift + 0.14f) % 1.35f) - 0.18f), h * 0.82f),
        charHeight = h * 0.25f,
        style = CartoonCharacterStyle(Color(0xFF047857), Color.White),
        t = t,
        facingRight = true,
        isWalking = true,
        isTalking = isTalking,
        seed = 5
    )
}

internal fun DrawScope.drawSceneZamzamSpring(t: Float, beatProgress: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFFD97706).copy(alpha = 0.45f),
        hillMid = Color(0xFFFBBF24).copy(alpha = 0.6f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFF59E0B),
        t = t
    )
    drawCartoonKaaba(Offset(w * 0.18f, h * 0.60f), w * 0.15f)
    drawCartoonPalmTree(Offset(w * 0.88f, h * 0.59f), h * 0.25f, sin(t * 1.2f) * 0.03f)

    // Sparkling turquoise Zamzam Well rising in center
    val wellCenter = Offset(w * 0.54f, h * 0.77f)
    drawOval(
        color = Color(0xFF78350F),
        topLeft = Offset(wellCenter.x - w * 0.13f, wellCenter.y - h * 0.06f),
        size = Size(w * 0.26f, h * 0.13f)
    )
    drawOval(
        color = Color(0xFF06B6D4),
        topLeft = Offset(wellCenter.x - w * 0.105f, wellCenter.y - h * 0.045f),
        size = Size(w * 0.21f, h * 0.095f)
    )

    // Animated bubbling turquoise fountain splash!
    val sprayH = h * (0.14f + 0.06f * sin(t * 6f))
    val splashPath = Path().apply {
        moveTo(wellCenter.x - w * 0.02f, wellCenter.y)
        quadraticTo(wellCenter.x - w * 0.06f, wellCenter.y - sprayH, wellCenter.x - w * 0.09f, wellCenter.y - sprayH * 0.5f)
        moveTo(wellCenter.x + w * 0.02f, wellCenter.y)
        quadraticTo(wellCenter.x + w * 0.06f, wellCenter.y - sprayH, wellCenter.x + w * 0.09f, wellCenter.y - sprayH * 0.5f)
    }
    drawPath(splashPath, Color(0xFF22D3EE), style = Stroke(width = 6f, cap = StrokeCap.Round))
    for (i in 0..5) {
        val dropY = wellCenter.y - ((t * 90f + i * 24f) % sprayH)
        val dropX = wellCenter.x + sin(i * 1.4f + t * 4f) * (w * 0.06f)
        drawCircle(Color(0xFFA5F3FC), radius = w * 0.009f, center = Offset(dropX, dropY))
    }

    // Comic dream thought cloud showing guidance!
    if (beatProgress < 0.65f) {
        val cloudCenter = Offset(w * 0.72f, h * 0.25f)
        drawCircle(Color.White.copy(alpha = 0.9f), h * 0.02f, Offset(w * 0.66f, h * 0.43f))
        drawCircle(Color.White.copy(alpha = 0.9f), h * 0.032f, Offset(w * 0.68f, h * 0.37f))
        drawOval(Color.White.copy(alpha = 0.95f), Offset(cloudCenter.x - w * 0.12f, cloudCenter.y - h * 0.11f), Size(w * 0.24f, h * 0.20f))
        drawCircle(Color(0xFF06B6D4), h * 0.045f, cloudCenter)
        drawCircle(Color(0xFFA5F3FC), h * 0.022f, Offset(cloudCenter.x - w * 0.01f, cloudCenter.y - h * 0.01f))
    }

    // Abdul Muttalib & Harees beside Zamzam well
    drawCartoonPerson(
        feetPos = Offset(w * 0.37f, h * 0.80f),
        charHeight = h * 0.27f,
        style = CartoonCharacterStyle(Color(0xFF0F766E), Color(0xFFFEF3C7)),
        t = t,
        facingRight = true,
        isTalking = isTalking,
        armWaveRad = 0.35f,
        seed = 1
    )
    drawCartoonPerson(
        feetPos = Offset(w * 0.73f, h * 0.80f),
        charHeight = h * 0.23f,
        style = CartoonCharacterStyle(Color(0xFF1D4ED8), Color.White, hasBeard = false),
        t = t,
        facingRight = false,
        isTalking = false,
        seed = 4
    )
}

internal fun DrawScope.drawSceneLotteryCamels(
    t: Float,
    beatProgress: Float,
    isTalking: Boolean,
    textMeasurer: TextMeasurer
) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF38BDF8),
        skyBottom = Color(0xFFDBEAFE),
        hillBack = Color(0xFFB45309).copy(alpha = 0.45f),
        hillMid = Color(0xFFF59E0B).copy(alpha = 0.55f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    drawCartoonKaaba(Offset(w * 0.16f, h * 0.59f), w * 0.14f)

    // Herd of 100 camels represented on right side
    drawCartoonCamel(Offset(w * 0.68f, h * 0.68f), h * 0.23f, t, isWalking = false, cargoColor = Color(0xFF16A34A), seed = 1)
    drawCartoonCamel(Offset(w * 0.82f, h * 0.74f), h * 0.26f, t, isWalking = false, cargoColor = Color(0xFF0284C7), seed = 2)
    drawCartoonCamel(Offset(w * 0.90f, h * 0.82f), h * 0.25f, t, isWalking = false, cargoColor = Color(0xFFDC2626), seed = 3)

    // Wooden lottery box in center
    val chestTopLeft = Offset(w * 0.38f, h * 0.68f)
    drawRoundRect(
        color = Color(0xFF78350F),
        topLeft = chestTopLeft,
        size = Size(w * 0.16f, h * 0.14f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = chestTopLeft,
        size = Size(w * 0.16f, h * 0.14f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 4f)
    )

    // Animated rising parchment slip showing 100 Camels winning 3 times!
    val lift = sin(t * 2.5f) * 6f
    val roundLabel = when {
        beatProgress < 0.33f -> "১ম বার: ১০০ উট ✓"
        beatProgress < 0.66f -> "২য় বার: ১০০ উট ✓"
        else -> "৩য় বার: ১০০ উট ✓"
    }
    drawCanvasLabelPill(
        textMeasurer = textMeasurer,
        text = roundLabel,
        center = Offset(w * 0.46f, h * 0.56f + lift),
        bgColor = Color(0xFFFEF08A),
        textColor = Color(0xFF78350F),
        borderColor = Color(0xFF16A34A),
        fontSizeSp = 11.5f
    )

    // Abdul Muttalib & young Abdullah saved
    drawCartoonPerson(
        feetPos = Offset(w * 0.29f, h * 0.82f),
        charHeight = h * 0.27f,
        style = CartoonCharacterStyle(Color(0xFF047857), Color.White),
        t = t,
        facingRight = true,
        isTalking = isTalking,
        armWaveRad = 0.4f,
        seed = 2
    )
    drawCartoonPerson(
        feetPos = Offset(w * 0.18f, h * 0.84f),
        charHeight = h * 0.23f,
        style = CartoonCharacterStyle(Color(0xFF2563EB), Color(0xFFFEF3C7), hasBeard = false),
        t = t,
        facingRight = true,
        isTalking = false,
        seed = 6
    )
}

internal fun DrawScope.drawSceneAbrahaMarch(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFFF97316),
        skyBottom = Color(0xFFFED7AA),
        hillBack = Color(0xFF9A3412).copy(alpha = 0.48f),
        hillMid = Color(0xFFEA580C).copy(alpha = 0.55f),
        groundTop = Color(0xFFFDBA74),
        groundBottom = Color(0xFFC2410C),
        t = t
    )
    val marchShift = (t * 0.05f) % 0.25f
    drawCartoonElephant(Offset(w * (0.24f + marchShift), h * 0.72f), h * 0.30f, t, kneeling = false, hasKingCrown = false, seed = 1)
    drawCartoonElephant(Offset(w * (0.50f + marchShift), h * 0.79f), h * 0.34f, t, kneeling = false, hasKingCrown = true, seed = 2)
    drawCartoonElephant(Offset(w * (0.76f + marchShift), h * 0.73f), h * 0.29f, t, kneeling = false, hasKingCrown = false, seed = 3)
}

internal fun DrawScope.drawSceneMakkahHillsPrayer(t: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF92400E).copy(alpha = 0.50f),
        hillMid = Color(0xFFD97706).copy(alpha = 0.60f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFF59E0B),
        t = t
    )
    drawPastelMakkahHouses(startYRatio = 0.38f, houseHeightRatio = 0.17f)
    drawCartoonKaaba(Offset(w * 0.52f, h * 0.66f), w * 0.20f)
    // Abdul Muttalib praying near Kaaba with raised hands
    drawCartoonPerson(
        feetPos = Offset(w * 0.36f, h * 0.77f),
        charHeight = h * 0.27f,
        style = CartoonCharacterStyle(Color(0xFF0F766E), Color.White),
        t = t,
        facingRight = true,
        isTalking = isTalking,
        armWaveRad = -0.65f,
        seed = 1
    )
    drawCartoonPerson(
        feetPos = Offset(w * 0.72f, h * 0.79f),
        charHeight = h * 0.25f,
        style = CartoonCharacterStyle(Color(0xFF475569), Color(0xFFFEF3C7)),
        t = t,
        facingRight = false,
        isTalking = false,
        armWaveRad = -0.55f,
        seed = 4
    )
}

internal fun DrawScope.drawSceneElephantKneelAbabil(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0369A1),
        skyBottom = Color(0xFF7DD3FC),
        hillBack = Color(0xFF92400E).copy(alpha = 0.45f),
        hillMid = Color(0xFFD97706).copy(alpha = 0.55f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    drawCartoonKaaba(Offset(w * 0.15f, h * 0.62f), w * 0.15f)
    // Lead elephant stubbornly kneeling before Makkah + rear elephant
    drawCartoonElephant(Offset(w * 0.44f, h * 0.80f), h * 0.32f, t, kneeling = true, hasKingCrown = true, seed = 1)
    drawCartoonElephant(Offset(w * 0.76f, h * 0.76f), h * 0.28f, t, kneeling = true, hasKingCrown = false, seed = 2)

    // Flock of bright blue Ababil birds flying & dropping hot dark pebbles!
    val birds = listOf(
        Triple(0.22f, 0.16f, 0), Triple(0.40f, 0.12f, 1), Triple(0.58f, 0.18f, 2),
        Triple(0.75f, 0.13f, 3), Triple(0.88f, 0.22f, 4)
    )
    birds.forEach { (bx, by, seed) ->
        val xPos = w * ((bx + t * 0.04f) % 1.08f)
        val yPos = h * (by + sin(t * 2.5f + seed) * 0.025f)
        drawCartoonAbabilBird(Offset(xPos, yPos), birdSize = h * 0.11f, t = t, seed = seed)

        // Falling dark glowing pebble stream toward elephants!
        val fallFrac = (t * 1.15f + seed * 0.23f) % 1f
        val pebbleY = yPos + fallFrac * (h * 0.52f)
        drawCircle(Color(0xFFFB923C), radius = w * 0.011f, center = Offset(xPos + 8f, pebbleY))
        drawCircle(Color(0xFF1F2937), radius = w * 0.007f, center = Offset(xPos + 8f, pebbleY))
    }
}

internal fun DrawScope.drawSceneBlessedBirthNur(t: Float) {
    val w = size.width
    val h = size.height
    // Warm pink & gold celebratory home interior
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFCE7F3), Color(0xFFFBCFE8), Color(0xFFFDE68A))),
        size = size
    )
    // Open window showing bright crescent night/dawn sky & Kaaba silhouette
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(w * 0.68f, h * 0.12f),
        size = Size(w * 0.22f, h * 0.34f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawCircle(Color(0xFFFEF08A), radius = h * 0.045f, center = Offset(w * 0.78f, h * 0.23f))

    // Radiant golden-sky Nur light cradle (respectfully zero face depicted)
    val nurCenter = Offset(w * 0.44f, h * 0.64f)
    val glowR = h * (0.28f + 0.04f * sin(t * 3.5f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xCCFEF08A), Color(0x6638BDF8), Color.Transparent), nurCenter, glowR),
        radius = glowR,
        center = nurCenter
    )
    drawOval(
        color = Color(0xFF78350F),
        topLeft = Offset(nurCenter.x - w * 0.14f, nurCenter.y - h * 0.04f),
        size = Size(w * 0.28f, h * 0.15f)
    )
    drawOval(
        color = Color(0xFFBAE6FD),
        topLeft = Offset(nurCenter.x - w * 0.10f, nurCenter.y - h * 0.08f),
        size = Size(w * 0.20f, h * 0.12f)
    )
    // Sparkling stars around Nur
    for (i in 0..7) {
        val ang = t * 0.9f + i * (PI.toFloat() / 4f)
        val sx = nurCenter.x + cos(ang) * (w * 0.16f)
        val sy = nurCenter.y - h * 0.06f + sin(ang) * (h * 0.14f)
        drawCircle(Color(0xFFF59E0B), radius = w * 0.007f, center = Offset(sx, sy))
    }

    // Mother Aminah smiling lovingly beside cradle
    drawCartoonPerson(
        feetPos = Offset(w * 0.24f, h * 0.84f),
        charHeight = h * 0.28f,
        style = CartoonCharacterStyle(Color(0xFFBE185D), Color(0xFFF9A8D4), isFemaleHijab = true),
        t = t,
        facingRight = true,
        isTalking = false,
        armWaveRad = 0.25f,
        seed = 2
    )
}
