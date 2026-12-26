package com.example.ui.components.cartoon

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

data class CartoonCharacterStyle(
    val robeColor: Color,
    val turbanColor: Color,
    val agalColor: Color = Color(0xFFB45309),
    val hairColor: Color = Color(0xFF4A2511),
    val skinColor: Color = Color(0xFFF3C6A5),
    val irisColor: Color = Color(0xFF1F2937),
    val hasBeard: Boolean = true,
    val isFemaleHijab: Boolean = false
)

fun DrawScope.drawCartoonSkyAndHills(
    skyTop: Color,
    skyBottom: Color,
    hillBack: Color,
    hillMid: Color,
    groundTop: Color,
    groundBottom: Color,
    t: Float,
    isNight: Boolean = false
) {
    val w = size.width
    val h = size.height

    // Sky gradient
    drawRect(
        brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
        size = Size(w, h * 0.62f)
    )

    if (isNight) {
        // Stars & Crescent Moon
        val starOffsets = listOf(
            0.12f to 0.10f, 0.28f to 0.18f, 0.44f to 0.08f, 0.63f to 0.15f,
            0.78f to 0.09f, 0.90f to 0.21f, 0.20f to 0.27f, 0.52f to 0.24f
        )
        starOffsets.forEachIndexed { idx, (sx, sy) ->
            val tw = 0.4f + 0.6f * ((sin(t * 3.1f + idx * 1.4f) + 1f) / 2f)
            drawCircle(
                color = Color(0xFFFFFBEB).copy(alpha = tw),
                radius = w * 0.0045f,
                center = Offset(w * sx, h * sy)
            )
        }
        val moonCenter = Offset(w * 0.25f, h * 0.20f)
        drawCircle(color = Color(0xFFFFFDE7), radius = h * 0.085f, center = moonCenter)
        drawCircle(color = skyTop, radius = h * 0.072f, center = Offset(moonCenter.x + h * 0.032f, moonCenter.y - h * 0.01f))
    } else {
        // Soft cartoon clouds drifting slowly
        val cloudDrift = ((t * 0.015f) % 1.3f) - 0.15f
        drawCartoonCloud(Offset(w * ((cloudDrift + 0.2f) % 1.2f - 0.1f), h * 0.13f), w * 0.14f)
        drawCartoonCloud(Offset(w * ((cloudDrift * 0.7f + 0.72f) % 1.2f - 0.1f), h * 0.20f), w * 0.11f)
    }

    // Back mountain range (smooth triangle peaks like Iqra Cartoon)
    val backPath = Path().apply {
        moveTo(0f, h * 0.55f)
        lineTo(w * 0.14f, h * 0.34f)
        lineTo(w * 0.30f, h * 0.47f)
        lineTo(w * 0.48f, h * 0.30f)
        lineTo(w * 0.68f, h * 0.46f)
        lineTo(w * 0.86f, h * 0.32f)
        lineTo(w, h * 0.45f)
        lineTo(w, h * 0.62f)
        lineTo(0f, h * 0.62f)
        close()
    }
    drawPath(backPath, color = hillBack)

    // Mid soft desert dunes
    val midPath = Path().apply {
        moveTo(0f, h * 0.56f)
        quadraticTo(w * 0.25f, h * 0.43f, w * 0.52f, h * 0.53f)
        quadraticTo(w * 0.78f, h * 0.61f, w, h * 0.47f)
        lineTo(w, h * 0.65f)
        lineTo(0f, h * 0.65f)
        close()
    }
    drawPath(midPath, color = hillMid)

    // Sandy valley floor
    drawRect(
        brush = Brush.verticalGradient(listOf(groundTop, groundBottom)),
        topLeft = Offset(0f, h * 0.54f),
        size = Size(w, h * 0.46f)
    )
}

private fun DrawScope.drawCartoonCloud(center: Offset, cloudW: Float) {
    val c = Color.White.copy(alpha = 0.86f)
    val r = cloudW * 0.24f
    drawCircle(c, r, Offset(center.x - r * 1.1f, center.y + r * 0.25f))
    drawCircle(c, r * 1.25f, Offset(center.x, center.y - r * 0.1f))
    drawCircle(c, r, Offset(center.x + r * 1.15f, center.y + r * 0.25f))
    drawRoundRect(
        color = c,
        topLeft = Offset(center.x - r * 1.5f, center.y + r * 0.05f),
        size = Size(r * 3.0f, r * 0.9f),
        cornerRadius = CornerRadius(r * 0.5f, r * 0.5f)
    )
}

fun DrawScope.drawPastelMakkahHouses(startYRatio: Float = 0.37f, houseHeightRatio: Float = 0.18f) {
    val w = size.width
    val h = size.height
    val baseY = h * (startYRatio + houseHeightRatio)
    val houseColors = listOf(
        Color(0xFFF9A8D4),
        Color(0xFF93C5FD),
        Color(0xFFA7F3D0),
        Color(0xFFFDE68A),
        Color(0xFFDDD6FE),
        Color(0xFFFDBA74),
        Color(0xFFA5F3FC),
        Color(0xFFFECDD3)
    )
    val count = 9
    val slotW = w / count
    for (i in 0 until count) {
        val hw = slotW * (0.85f + (i % 2) * 0.14f)
        val hh = h * (houseHeightRatio * (0.82f + (i % 3) * 0.14f))
        val hx = i * slotW + slotW * 0.04f
        val hy = baseY - hh
        val wallColor = houseColors[i % houseColors.size]
        drawRect(wallColor, topLeft = Offset(hx, hy), size = Size(hw, hh))
        drawRect(Color(0xFF78350F).copy(alpha = 0.65f), topLeft = Offset(hx - 2f, hy), size = Size(hw + 4f, hh * 0.08f))
        // Arched doorway
        drawRoundRect(
            color = Color(0xFF451A03),
            topLeft = Offset(hx + hw * 0.36f, baseY - hh * 0.44f),
            size = Size(hw * 0.28f, hh * 0.44f),
            cornerRadius = CornerRadius(hw * 0.14f, hw * 0.14f)
        )
        // Little window
        drawRect(
            color = Color(0xFF334155),
            topLeft = Offset(hx + hw * 0.20f, hy + hh * 0.22f),
            size = Size(hw * 0.18f, hh * 0.18f)
        )
        drawRect(
            color = Color(0xFF334155),
            topLeft = Offset(hx + hw * 0.62f, hy + hh * 0.22f),
            size = Size(hw * 0.18f, hh * 0.18f)
        )
    }
}

fun DrawScope.drawCartoonPalmTree(base: Offset, trunkHeight: Float, swayRad: Float = 0f) {
    withTransform({ rotate(degrees = swayRad * 57.3f, pivot = base) }) {
        // Curved trunk segments
        val top = Offset(base.x + trunkHeight * 0.06f, base.y - trunkHeight)
        val trunkPath = Path().apply {
            moveTo(base.x - trunkHeight * 0.055f, base.y)
            quadraticTo(base.x - trunkHeight * 0.01f, base.y - trunkHeight * 0.5f, top.x - trunkHeight * 0.03f, top.y)
            lineTo(top.x + trunkHeight * 0.03f, top.y)
            quadraticTo(base.x + trunkHeight * 0.05f, base.y - trunkHeight * 0.5f, base.x + trunkHeight * 0.055f, base.y)
            close()
        }
        drawPath(trunkPath, color = Color(0xFF8B5A2B))

        // Lush green feathery fronds
        val frondAngles = listOf(-145f, -105f, -65f, -25f, 15f, 55f)
        val frondLen = trunkHeight * 0.44f
        frondAngles.forEachIndexed { idx, deg ->
            withTransform({ rotate(deg, pivot = top) }) {
                val frond = Path().apply {
                    moveTo(top.x, top.y)
                    quadraticTo(top.x + frondLen * 0.5f, top.y - frondLen * 0.24f, top.x + frondLen, top.y + frondLen * 0.12f)
                    quadraticTo(top.x + frondLen * 0.5f, top.y + frondLen * 0.06f, top.x, top.y)
                    close()
                }
                drawPath(frond, color = if (idx % 2 == 0) Color(0xFF15803D) else Color(0xFF22C55E))
            }
        }
    }
}

fun DrawScope.drawCartoonKaaba(centerBottom: Offset, width: Float) {
    val height = width * 0.88f
    val left = centerBottom.x - width / 2f
    val top = centerBottom.y - height

    // Golden warm subtle halo behind Kaaba
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x55FDE047), Color.Transparent),
            center = Offset(centerBottom.x, centerBottom.y - height * 0.5f),
            radius = width * 0.95f
        ),
        radius = width * 0.95f,
        center = Offset(centerBottom.x, centerBottom.y - height * 0.5f)
    )

    // Brick base shadow
    drawRoundRect(
        color = Color(0xFF78350F),
        topLeft = Offset(left - width * 0.06f, centerBottom.y - height * 0.10f),
        size = Size(width * 1.12f, height * 0.12f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Main black Kiswah cube
    drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(left, top),
        size = Size(width, height * 0.92f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Subtle side shading for 2.5D depth
    drawRect(
        color = Color(0xFF1F2937),
        topLeft = Offset(left + width * 0.72f, top),
        size = Size(width * 0.28f, height * 0.92f)
    )

    // Golden Kiswah embroidery band
    drawRect(
        color = Color(0xFFF59E0B),
        topLeft = Offset(left, top + height * 0.20f),
        size = Size(width, height * 0.12f)
    )
    // Ornate dashes on band
    for (i in 0..5) {
        drawRect(
            color = Color(0xFFFEF08A),
            topLeft = Offset(left + width * (0.08f + i * 0.15f), top + height * 0.23f),
            size = Size(width * 0.08f, height * 0.055f)
        )
    }

    // Golden Kaaba door
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(left + width * 0.22f, top + height * 0.44f),
        size = Size(width * 0.16f, height * 0.34f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // White Ihram-like lower draped folds (matching the reference video's iconic Kaaba!)
    val drapeY = top + height * 0.74f
    val drapePath = Path().apply {
        moveTo(left, drapeY)
        val folds = 4
        val foldW = width / folds
        for (i in 0 until folds) {
            quadraticTo(
                left + i * foldW + foldW * 0.5f,
                drapeY + height * 0.14f,
                left + (i + 1) * foldW,
                drapeY
            )
        }
        lineTo(left + width, top + height * 0.92f)
        lineTo(left, top + height * 0.92f)
        close()
    }
    drawPath(drapePath, color = Color(0xFFF8FAFC))
}

fun DrawScope.drawCartoonPerson(
    feetPos: Offset,
    charHeight: Float,
    style: CartoonCharacterStyle,
    t: Float,
    facingRight: Boolean = true,
    isWalking: Boolean = false,
    isTalking: Boolean = false,
    armWaveRad: Float = 0f,
    seed: Int = 0
) {
    val scaleXDir = if (facingRight) 1f else -1f
    val bob = if (isWalking) abs(sin(t * 7.5f + seed)) * (charHeight * 0.035f) else sin(t * 2.2f + seed) * (charHeight * 0.01f)
    val base = Offset(feetPos.x, feetPos.y - bob)

    withTransform({
        scale(scaleXDir, 1f, pivot = base)
    }) {
        val headR = charHeight * 0.23f
        val bodyH = charHeight * 0.46f
        val legH = charHeight * 0.20f

        // Walking legs
        val legSwing = if (isWalking) sin(t * 7.5f + seed) * (charHeight * 0.09f) else 0f
        // Back leg
        drawLine(
            color = style.skinColor.copy(alpha = 0.85f),
            start = Offset(base.x - headR * 0.18f, base.y - legH),
            end = Offset(base.x - headR * 0.25f - legSwing, base.y),
            strokeWidth = charHeight * 0.06f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = Color(0xFF451A03),
            topLeft = Offset(base.x - headR * 0.35f - legSwing, base.y - charHeight * 0.03f),
            size = Size(charHeight * 0.11f, charHeight * 0.05f)
        )
        // Front leg
        drawLine(
            color = style.skinColor,
            start = Offset(base.x + headR * 0.18f, base.y - legH),
            end = Offset(base.x + headR * 0.25f + legSwing, base.y),
            strokeWidth = charHeight * 0.06f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = Color(0xFF451A03),
            topLeft = Offset(base.x + headR * 0.16f + legSwing, base.y - charHeight * 0.03f),
            size = Size(charHeight * 0.11f, charHeight * 0.05f)
        )

        // Robe torso
        val torsoTop = base.y - legH - bodyH
        val robePath = Path().apply {
            moveTo(base.x - headR * 0.50f, torsoTop)
            lineTo(base.x + headR * 0.50f, torsoTop)
            lineTo(base.x + headR * 0.72f, base.y - legH * 0.65f)
            lineTo(base.x - headR * 0.72f, base.y - legH * 0.65f)
            close()
        }
        drawPath(robePath, color = style.robeColor)

        // Animated front arm
        val armAngle = armWaveRad * 57.3f + if (isTalking) sin(t * 6.5f + seed) * 16f else if (isWalking) -sin(t * 7.5f + seed) * 18f else 0f
        val shoulder = Offset(base.x + headR * 0.12f, torsoTop + bodyH * 0.20f)
        withTransform({ rotate(armAngle, pivot = shoulder) }) {
            drawLine(
                color = style.robeColor,
                start = shoulder,
                end = Offset(shoulder.x + headR * 0.78f, shoulder.y + bodyH * 0.28f),
                strokeWidth = charHeight * 0.075f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = style.skinColor,
                radius = charHeight * 0.042f,
                center = Offset(shoulder.x + headR * 0.85f, shoulder.y + bodyH * 0.30f)
            )
        }

        // Head
        val headCenter = Offset(base.x, torsoTop - headR * 0.72f)
        if (style.isFemaleHijab) {
            drawCircle(color = style.turbanColor, radius = headR * 1.15f, center = Offset(headCenter.x - headR * 0.08f, headCenter.y))
            // Hijab shoulder drape
            drawRoundRect(
                color = style.turbanColor,
                topLeft = Offset(headCenter.x - headR * 1.05f, headCenter.y + headR * 0.25f),
                size = Size(headR * 1.7f, bodyH * 0.62f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }

        drawCircle(color = style.skinColor, radius = headR, center = headCenter)

        // Hair / Turban / Beard
        if (!style.isFemaleHijab) {
            // Beard
            if (style.hasBeard) {
                val beardPath = Path().apply {
                    moveTo(headCenter.x - headR * 0.82f, headCenter.y + headR * 0.12f)
                    quadraticTo(headCenter.x, headCenter.y + headR * 1.38f, headCenter.x + headR * 0.90f, headCenter.y + headR * 0.22f)
                    lineTo(headCenter.x + headR * 0.70f, headCenter.y + headR * 0.55f)
                    quadraticTo(headCenter.x, headCenter.y + headR * 0.82f, headCenter.x - headR * 0.65f, headCenter.y + headR * 0.48f)
                    close()
                }
                drawPath(beardPath, color = style.hairColor)
            }
            // Traditional Arabic headscarf / turban wrap
            drawArc(
                color = style.turbanColor,
                startAngle = 172f,
                sweepAngle = 205f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headR * 1.10f, headCenter.y - headR * 1.16f),
                size = Size(headR * 2.20f, headR * 1.65f)
            )
            // Draped tail behind neck
            drawRoundRect(
                color = style.turbanColor,
                topLeft = Offset(headCenter.x - headR * 1.08f, headCenter.y - headR * 0.35f),
                size = Size(headR * 0.65f, headR * 1.45f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Golden/Dark Agal band
            drawRoundRect(
                color = style.agalColor,
                topLeft = Offset(headCenter.x - headR * 1.0f, headCenter.y - headR * 0.72f),
                size = Size(headR * 2.0f, headR * 0.24f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        } else {
            // Hijab top frame over forehead
            drawArc(
                color = style.turbanColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headR * 1.04f, headCenter.y - headR * 1.08f),
                size = Size(headR * 2.08f, headR * 1.25f)
            )
        }

        // Big expressive cartoon eyes with periodic blink
        val blinkCycle = (t * 0.9f + seed * 0.7f) % 3.4f
        val isBlinking = blinkCycle > 3.22f
        val eyeY = headCenter.y - headR * 0.08f
        val eyePositions = listOf(headCenter.x - headR * 0.05f, headCenter.x + headR * 0.48f)
        eyePositions.forEach { ex ->
            if (isBlinking) {
                drawLine(
                    color = Color(0xFF1F2937),
                    start = Offset(ex - headR * 0.16f, eyeY),
                    end = Offset(ex + headR * 0.16f, eyeY),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            } else {
                drawOval(
                    color = Color.White,
                    topLeft = Offset(ex - headR * 0.19f, eyeY - headR * 0.22f),
                    size = Size(headR * 0.36f, headR * 0.44f)
                )
                drawCircle(color = style.irisColor, radius = headR * 0.11f, center = Offset(ex + headR * 0.03f, eyeY))
                drawCircle(color = Color.White, radius = headR * 0.04f, center = Offset(ex + headR * 0.06f, eyeY - headR * 0.05f))
            }
        }

        // Lip-syncing cartoon mouth!
        val mouthCenter = Offset(headCenter.x + headR * 0.22f, headCenter.y + headR * 0.42f)
        if (isTalking) {
            val openH = headR * (0.10f + 0.14f * ((sin(t * 14f + seed) + 1f) / 2f))
            drawOval(
                color = Color(0xFF7F1D1D),
                topLeft = Offset(mouthCenter.x - headR * 0.16f, mouthCenter.y - openH * 0.5f),
                size = Size(headR * 0.32f, openH)
            )
        } else {
            drawArc(
                color = Color(0xFF9A3412),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(mouthCenter.x - headR * 0.16f, mouthCenter.y - headR * 0.10f),
                size = Size(headR * 0.32f, headR * 0.18f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }
    }
}

fun DrawScope.drawCartoonCamel(
    feetPos: Offset,
    camelHeight: Float,
    t: Float,
    isWalking: Boolean = true,
    cargoColor: Color = Color(0xFF16A34A),
    riderStyle: CartoonCharacterStyle? = null,
    seed: Int = 0
) {
    val walk = if (isWalking) sin(t * 6.5f + seed) else 0f
    val bob = if (isWalking) abs(walk) * camelHeight * 0.03f else 0f
    val base = Offset(feetPos.x, feetPos.y - bob)
    val bodyColor = Color(0xFFF59E0B)
    val humpColor = Color(0xFF92400E)

    val bodyW = camelHeight * 0.88f
    val bodyH = camelHeight * 0.34f
    val legTop = base.y - camelHeight * 0.38f

    // 4 animated walking legs
    val legXs = listOf(-0.34f, -0.20f, 0.22f, 0.36f)
    legXs.forEachIndexed { idx, xRatio ->
        val swing = (if (idx % 2 == 0) walk else -walk) * camelHeight * 0.08f
        val startX = base.x + bodyW * xRatio
        drawLine(
            color = if (idx % 2 == 0) bodyColor else Color(0xFFD97706),
            start = Offset(startX, legTop),
            end = Offset(startX + swing, base.y),
            strokeWidth = camelHeight * 0.075f,
            cap = StrokeCap.Round
        )
    }

    // Rider sitting behind hump if present
    if (riderStyle != null) {
        drawCartoonPerson(
            feetPos = Offset(base.x, legTop - bodyH * 0.45f),
            charHeight = camelHeight * 0.65f,
            style = riderStyle,
            t = t,
            isWalking = false,
            isTalking = false,
            seed = seed
        )
    }

    // Hump & cargo sack
    drawCircle(humpColor, radius = bodyW * 0.24f, center = Offset(base.x, legTop - bodyH * 0.72f))
    drawRoundRect(
        color = cargoColor,
        topLeft = Offset(base.x - bodyW * 0.22f, legTop - bodyH * 0.95f),
        size = Size(bodyW * 0.44f, bodyH * 0.68f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Torso
    drawOval(
        color = bodyColor,
        topLeft = Offset(base.x - bodyW * 0.50f, legTop - bodyH * 0.65f),
        size = Size(bodyW, bodyH)
    )

    // Curved neck + smiling face + blue eyes
    val neckBase = Offset(base.x + bodyW * 0.36f, legTop - bodyH * 0.25f)
    val headCenter = Offset(base.x + bodyW * 0.56f, legTop - camelHeight * 0.46f + walk * camelHeight * 0.02f)
    val neckPath = Path().apply {
        moveTo(neckBase.x, neckBase.y)
        quadraticTo(base.x + bodyW * 0.52f, legTop - bodyH * 0.05f, headCenter.x - bodyW * 0.06f, headCenter.y + bodyH * 0.10f)
    }
    drawPath(neckPath, color = bodyColor, style = Stroke(width = camelHeight * 0.14f, cap = StrokeCap.Round))

    // Camel head
    drawOval(
        color = bodyColor,
        topLeft = Offset(headCenter.x - camelHeight * 0.12f, headCenter.y - camelHeight * 0.10f),
        size = Size(camelHeight * 0.28f, camelHeight * 0.20f)
    )
    // Cute blue eye
    drawCircle(Color.White, camelHeight * 0.055f, Offset(headCenter.x + camelHeight * 0.03f, headCenter.y - camelHeight * 0.02f))
    drawCircle(Color(0xFF0284C7), camelHeight * 0.03f, Offset(headCenter.x + camelHeight * 0.04f, headCenter.y - camelHeight * 0.02f))
}

fun DrawScope.drawCartoonElephant(
    feetPos: Offset,
    elephantH: Float,
    t: Float,
    kneeling: Boolean = false,
    howdahColor: Color = Color(0xFFB45309),
    hasKingCrown: Boolean = false,
    seed: Int = 0
) {
    val walk = if (!kneeling) sin(t * 5.0f + seed) else 0f
    val drop = if (kneeling) elephantH * 0.20f else abs(walk) * elephantH * 0.02f
    val bodyColor = Color(0xFF93C5FD)
    val earColor = Color(0xFF60A5FA)
    val baseY = feetPos.y + drop * 0.3f

    val bodyW = elephantH * 0.92f
    val bodyH = elephantH * 0.54f
    val bodyTop = baseY - elephantH * 0.78f + drop

    // Legs
    if (!kneeling) {
        val legs = listOf(-0.32f, -0.14f, 0.16f, 0.34f)
        legs.forEachIndexed { idx, xR ->
            val swing = (if (idx % 2 == 0) walk else -walk) * elephantH * 0.06f
            drawRoundRect(
                color = if (idx % 2 == 0) bodyColor else earColor,
                topLeft = Offset(feetPos.x + bodyW * xR - elephantH * 0.08f + swing, bodyTop + bodyH * 0.65f),
                size = Size(elephantH * 0.16f, elephantH * 0.38f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }
    }

    // Royal Howdah with rider on top
    val howdahX = feetPos.x - bodyW * 0.18f
    val howdahY = bodyTop - elephantH * 0.36f
    drawRoundRect(
        color = Color(0xFF991B1B),
        topLeft = Offset(howdahX, howdahY + elephantH * 0.12f),
        size = Size(bodyW * 0.42f, elephantH * 0.30f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Canopy pillars & roof
    drawRect(howdahColor, Offset(howdahX, howdahY), Size(bodyW * 0.42f, elephantH * 0.08f))
    drawCircle(
        color = if (hasKingCrown) Color(0xFF3F2316) else Color(0xFFF3C6A5),
        radius = elephantH * 0.08f,
        center = Offset(howdahX + bodyW * 0.21f, howdahY + elephantH * 0.12f)
    )
    if (hasKingCrown) {
        drawRoundRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(howdahX + bodyW * 0.13f, howdahY + elephantH * 0.02f),
            size = Size(bodyW * 0.16f, elephantH * 0.07f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    // Elephant body
    drawOval(
        color = bodyColor,
        topLeft = Offset(feetPos.x - bodyW * 0.50f, bodyTop),
        size = Size(bodyW, bodyH)
    )

    // Head + big floppy ear + trunk
    val headCenter = Offset(feetPos.x + bodyW * 0.40f, bodyTop + bodyH * 0.36f)
    drawCircle(bodyColor, radius = elephantH * 0.24f, center = headCenter)
    drawOval(
        color = earColor,
        topLeft = Offset(headCenter.x - elephantH * 0.28f, headCenter.y - elephantH * 0.18f),
        size = Size(elephantH * 0.22f, elephantH * 0.34f)
    )
    // Trunk
    val trunkCurl = if (kneeling) elephantH * 0.08f else sin(t * 3.5f + seed) * elephantH * 0.05f
    val trunkPath = Path().apply {
        moveTo(headCenter.x + elephantH * 0.16f, headCenter.y + elephantH * 0.05f)
        quadraticTo(
            headCenter.x + elephantH * 0.34f,
            headCenter.y + elephantH * 0.26f,
            headCenter.x + elephantH * 0.28f + trunkCurl,
            headCenter.y + elephantH * 0.36f
        )
    }
    drawPath(trunkPath, color = bodyColor, style = Stroke(width = elephantH * 0.11f, cap = StrokeCap.Round))

    // Expressive cartoon eye
    drawCircle(Color.White, elephantH * 0.075f, Offset(headCenter.x + elephantH * 0.06f, headCenter.y - elephantH * 0.06f))
    drawCircle(Color(0xFF1E293B), elephantH * 0.042f, Offset(headCenter.x + elephantH * 0.08f, headCenter.y - elephantH * 0.06f))
    drawCircle(Color.White, elephantH * 0.015f, Offset(headCenter.x + elephantH * 0.09f, headCenter.y - elephantH * 0.08f))
}

fun DrawScope.drawCartoonAbabilBird(
    center: Offset,
    birdSize: Float,
    t: Float,
    seed: Int = 0
) {
    val flap = sin(t * 14f + seed) * birdSize * 0.45f
    val birdBlue = Color(0xFF0EA5E9)
    val darkTip = Color(0xFF0369A1)

    // Flapping upper wing
    val wingPath = Path().apply {
        moveTo(center.x - birdSize * 0.1f, center.y)
        quadraticTo(center.x - birdSize * 0.4f, center.y - birdSize * 0.55f - flap, center.x - birdSize * 0.65f, center.y - flap * 0.8f)
        quadraticTo(center.x - birdSize * 0.2f, center.y - birdSize * 0.15f, center.x + birdSize * 0.1f, center.y)
        close()
    }
    drawPath(wingPath, color = darkTip)

    // Body + tail
    drawOval(
        color = birdBlue,
        topLeft = Offset(center.x - birdSize * 0.42f, center.y - birdSize * 0.24f),
        size = Size(birdSize * 0.68f, birdSize * 0.48f)
    )
    // Head
    val headC = Offset(center.x + birdSize * 0.30f, center.y - birdSize * 0.10f)
    drawCircle(birdBlue, radius = birdSize * 0.22f, center = headC)
    // Orange beak holding dark pebble
    val beakPath = Path().apply {
        moveTo(headC.x + birdSize * 0.16f, headC.y - birdSize * 0.04f)
        lineTo(headC.x + birdSize * 0.38f, headC.y + birdSize * 0.04f)
        lineTo(headC.x + birdSize * 0.16f, headC.y + birdSize * 0.11f)
        close()
    }
    drawPath(beakPath, color = Color(0xFFF97316))
    drawCircle(Color(0xFF1F2937), radius = birdSize * 0.07f, center = Offset(headC.x + birdSize * 0.38f, headC.y + birdSize * 0.08f))

    // Expressive big eye
    drawCircle(Color.White, birdSize * 0.08f, Offset(headC.x + birdSize * 0.05f, headC.y - birdSize * 0.05f))
    drawCircle(Color.Black, birdSize * 0.045f, Offset(headC.x + birdSize * 0.06f, headC.y - birdSize * 0.05f))

    // Claws holding 2 pebbles
    drawCircle(Color(0xFF1F2937), radius = birdSize * 0.065f, center = Offset(center.x - birdSize * 0.06f, center.y + birdSize * 0.29f))
    drawCircle(Color(0xFF1F2937), radius = birdSize * 0.065f, center = Offset(center.x + birdSize * 0.10f, center.y + birdSize * 0.29f))
}

fun DrawScope.drawCartoonBunnyStudent(
    centerBottom: Offset,
    bunnyH: Float,
    furColor: Color,
    bowColor: Color?,
    t: Float,
    isAsking: Boolean,
    seed: Int
) {
    val bob = sin(t * 2.6f + seed) * bunnyH * 0.02f
    val headCenter = Offset(centerBottom.x, centerBottom.y - bunnyH * 0.42f - bob)
    val headR = bunnyH * 0.26f

    // Body / shoulders behind table
    drawOval(
        color = furColor,
        topLeft = Offset(centerBottom.x - headR * 0.9f, headCenter.y + headR * 0.5f),
        size = Size(headR * 1.8f, bunnyH * 0.40f)
    )

    // Long floppy ears
    val earWobble = sin(t * 3.5f + seed) * 5f
    listOf(-1f, 1f).forEach { side ->
        val earPivot = Offset(headCenter.x + side * headR * 0.48f, headCenter.y - headR * 0.72f)
        withTransform({ rotate(side * 12f + earWobble * side, pivot = earPivot) }) {
            drawOval(
                color = furColor,
                topLeft = Offset(earPivot.x - headR * 0.24f, earPivot.y - headR * 1.15f),
                size = Size(headR * 0.48f, headR * 1.25f)
            )
            drawOval(
                color = Color(0xFFF9A8D4),
                topLeft = Offset(earPivot.x - headR * 0.13f, earPivot.y - headR * 0.95f),
                size = Size(headR * 0.26f, headR * 0.90f)
            )
        }
    }

    // Cute hair bow on top if present
    if (bowColor != null) {
        drawCircle(bowColor, headR * 0.22f, Offset(headCenter.x - headR * 0.20f, headCenter.y - headR * 0.95f))
        drawCircle(bowColor, headR * 0.22f, Offset(headCenter.x + headR * 0.20f, headCenter.y - headR * 0.95f))
    }

    // Round fluffy head & cheeks
    drawOval(
        color = furColor,
        topLeft = Offset(headCenter.x - headR * 1.08f, headCenter.y - headR * 0.92f),
        size = Size(headR * 2.16f, headR * 1.85f)
    )

    // Big sparkling eyes + periodic blink
    val blink = ((t * 1.1f + seed * 0.8f) % 3.2f) > 3.04f
    listOf(-0.42f, 0.42f).forEach { exR ->
        val ex = headCenter.x + exR * headR
        val ey = headCenter.y - headR * 0.08f
        if (blink) {
            drawLine(Color.Black, Offset(ex - headR * 0.20f, ey), Offset(ex + headR * 0.20f, ey), strokeWidth = 3f)
        } else {
            drawOval(Color.White, Offset(ex - headR * 0.24f, ey - headR * 0.30f), Size(headR * 0.48f, headR * 0.58f))
            drawCircle(Color(0xFF0284C7), headR * 0.16f, Offset(ex, ey))
            drawCircle(Color.Black, headR * 0.09f, Offset(ex, ey))
            drawCircle(Color.White, headR * 0.05f, Offset(ex + headR * 0.05f, ey - headR * 0.08f))
        }
    }

    // Pink nose
    drawCircle(Color(0xFFF472B6), headR * 0.12f, Offset(headCenter.x, headCenter.y + headR * 0.24f))

    // Animated mouth when asking question!
    val mouthY = headCenter.y + headR * 0.52f
    if (isAsking) {
        val mH = headR * (0.14f + 0.16f * ((sin(t * 13f) + 1f) / 2f))
        drawOval(Color(0xFF9F1239), Offset(headCenter.x - headR * 0.18f, mouthY - mH * 0.5f), Size(headR * 0.36f, mH))
    } else {
        drawArc(
            color = Color(0xFF475569),
            startAngle = 15f, sweepAngle = 150f, useCenter = false,
            topLeft = Offset(headCenter.x - headR * 0.18f, mouthY - headR * 0.10f),
            size = Size(headR * 0.36f, headR * 0.18f),
            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
        )
    }
}
