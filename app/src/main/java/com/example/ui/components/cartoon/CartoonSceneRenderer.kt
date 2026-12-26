package com.example.ui.components.cartoon

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.data.islamic.CartoonVisualScene
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SeerahCartoonStageCanvas(
    visualScene: CartoonVisualScene,
    timeSeconds: Float,
    beatProgress: Float,
    isTalking: Boolean,
    qaLabel: String = "",
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        when (visualScene) {
            CartoonVisualScene.MAKKA_PANORAMA_INTRO ->
                drawSceneMakkahPanorama(timeSeconds, isTalking)
            CartoonVisualScene.FAMILY_TREE_LINEAGE ->
                drawSceneFamilyTree(timeSeconds, beatProgress, textMeasurer)
            CartoonVisualScene.CARAVAN_CAMELS_DESERT ->
                drawSceneCaravanCamels(timeSeconds, isTalking)
            CartoonVisualScene.ZAMZAM_DREAM_SPRING ->
                drawSceneZamzamSpring(timeSeconds, beatProgress, isTalking)
            CartoonVisualScene.LOTTERY_BOX_CAMELS ->
                drawSceneLotteryCamels(timeSeconds, beatProgress, isTalking, textMeasurer)
            CartoonVisualScene.ABRAHA_THRONE_MARCH ->
                drawSceneAbrahaMarch(timeSeconds)
            CartoonVisualScene.MAKKAH_HILLS_PRAYER ->
                drawSceneMakkahHillsPrayer(timeSeconds, isTalking)
            CartoonVisualScene.ELEPHANT_KNEEL_ABABIL ->
                drawSceneElephantKneelAbabil(timeSeconds)
            CartoonVisualScene.BLESSED_BIRTH_NUR ->
                drawSceneBlessedBirthNur(timeSeconds)
            CartoonVisualScene.HALIMA_PASTURE_BLESSING ->
                drawSceneHalimaPasture(timeSeconds)
            CartoonVisualScene.BLACK_STONE_CLOTH ->
                drawSceneBlackStoneCloth(timeSeconds, isTalking)
            CartoonVisualScene.HIRA_CAVE_DIVINE_LIGHT ->
                drawSceneHiraCave(timeSeconds, textMeasurer)
            CartoonVisualScene.WARAQAH_SCROLL_HOME ->
                drawSceneWaraqahHome(timeSeconds, isTalking)
            CartoonVisualScene.SAFA_CALL_PATIENCE ->
                drawSceneSafaPatience(timeSeconds, isTalking, textMeasurer)
            CartoonVisualScene.THAWRA_CAVE_SPIDER_DOVE ->
                drawSceneThawraCave(timeSeconds)
            CartoonVisualScene.MADINAH_ANSAR_MASJID ->
                drawSceneMadinahMasjid(timeSeconds)
            CartoonVisualScene.BADR_RAIN_VICTORY ->
                drawSceneBadrRain(timeSeconds)
            CartoonVisualScene.HUDAYBIYYAH_PEACE_TREE ->
                drawSceneHudaybiyyahTree(timeSeconds)
            CartoonVisualScene.MAKKAH_CAMPFIRES_CONQUEST ->
                drawSceneMakkahCampfires(timeSeconds)
            CartoonVisualScene.ARAFAT_FAREWELL_DOVES ->
                drawSceneArafatDoves(timeSeconds)
            CartoonVisualScene.LIBRARY_BUNNIES_QA ->
                drawSceneLibraryBunniesQa(timeSeconds, isTalking, qaLabel, textMeasurer)
            CartoonVisualScene.JAHILIYYAH_IDOLS_DESERT ->
                drawSceneJahiliyyahDesert(timeSeconds)
            CartoonVisualScene.HILFUL_FUDUL_COUNCIL ->
                drawSceneHilfulFudul(timeSeconds, isTalking, textMeasurer)
            CartoonVisualScene.HABASHA_KING_NEGUS_COURT ->
                drawSceneHabashaNegus(timeSeconds, isTalking)
            CartoonVisualScene.SHIB_ABI_TALIB_BOYCOTT ->
                drawSceneShibBoycott(timeSeconds, textMeasurer)
            CartoonVisualScene.TAIF_PRAYER_ANGELS ->
                drawSceneTaifPrayer(timeSeconds)
            CartoonVisualScene.MIRAJ_NIGHT_STARS_MASJID ->
                drawSceneMirajNight(timeSeconds)
            CartoonVisualScene.MASJID_NABAWI_BROTHERHOOD ->
                drawSceneMasjidBrotherhood(timeSeconds, textMeasurer)
            CartoonVisualScene.UHUD_ARCHERS_HILL ->
                drawSceneUhudArchers(timeSeconds)
            CartoonVisualScene.KHANDAQ_TRENCH_DIGGING ->
                drawSceneKhandaqTrench(timeSeconds)
            CartoonVisualScene.LETTERS_TO_EMPERORS ->
                drawSceneLettersEmperors(timeSeconds, textMeasurer)
            CartoonVisualScene.KHAYBAR_FORTRESS_GATE ->
                drawSceneKhaybarFortress(timeSeconds)
            CartoonVisualScene.HUNAYN_TABUK_CARAVAN ->
                drawSceneHunaynTabuk(timeSeconds)
            CartoonVisualScene.FINAL_FAREWELL_MOSQUE ->
                drawSceneFinalMosque(timeSeconds)
            CartoonVisualScene.NOBLE_CHARACTER_SUNNAH ->
                drawSceneNobleCharacter(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_ADAM_PARADISE ->
                drawProphetAdamParadise(timeSeconds)
            CartoonVisualScene.PROPHET_NUH_ARK_FLOOD ->
                drawProphetNuhArk(timeSeconds)
            CartoonVisualScene.PROPHET_IBRAHIM_COOL_FIRE ->
                drawProphetIbrahimFire(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_IBRAHIM_KAABA_BUILD ->
                drawProphetIbrahimKaaba(timeSeconds)
            CartoonVisualScene.PROPHET_YUSUF_WELL_STARS ->
                drawProphetYusufWellStars(timeSeconds)
            CartoonVisualScene.PROPHET_YUSUF_EGYPT_PALACE ->
                drawProphetYusufPalace(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_MUSA_STAFF_SEA ->
                drawProphetMusaSea(timeSeconds)
            CartoonVisualScene.PROPHET_MUSA_TUR_LIGHT ->
                drawProphetMusaTur(timeSeconds)
            CartoonVisualScene.PROPHET_SULAYMAN_BIRDS_KINGDOM ->
                drawProphetSulaymanKingdom(timeSeconds)
            CartoonVisualScene.PROPHET_YUNUS_WHALE_SEA ->
                drawProphetYunusWhale(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_ISA_MIRACLES_DOVE ->
                drawProphetIsaMiracles(timeSeconds)
            CartoonVisualScene.PROPHET_AYYUB_PATIENCE_SPRING ->
                drawProphetAyyubSpring(timeSeconds)
            CartoonVisualScene.PROPHET_HUD_WIND_AD ->
                drawProphetHudWind(timeSeconds)
            CartoonVisualScene.PROPHET_SALEH_CAMEL_MOUNTAIN ->
                drawProphetSalehCamel(timeSeconds)
            CartoonVisualScene.PROPHET_LUT_DAWN_ESCAPE ->
                drawProphetLutDawn(timeSeconds)
            CartoonVisualScene.PROPHET_SHUAIB_SCALES_JUSTICE ->
                drawProphetShuaibScales(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_IDRIS_STARS_PEN ->
                drawProphetIdrisStars(timeSeconds, textMeasurer)
            CartoonVisualScene.LUQMAN_WISE_ADVICE ->
                drawLuqmanAdvice(timeSeconds, isTalking, textMeasurer)
            CartoonVisualScene.ASHABUL_KAHF_CAVE_SLEEP ->
                drawAshabulKahfCave(timeSeconds, textMeasurer)
            CartoonVisualScene.SAHABA_ABU_BAKR_TRUTH ->
                drawSahabaAbuBakr(timeSeconds, isTalking, textMeasurer)
            CartoonVisualScene.SAHABA_UMAR_JUSTICE_LAMP ->
                drawSahabaUmarLamp(timeSeconds, textMeasurer)
            CartoonVisualScene.SAHABA_UTHMAN_QURAN_WELL ->
                drawSahabaUthmanQuranWell(timeSeconds, textMeasurer)
            CartoonVisualScene.SAHABA_ALI_KNOWLEDGE_COURAGE ->
                drawSahabaAliKnowledge(timeSeconds, textMeasurer)
            CartoonVisualScene.SAHABA_KHADIJA_SUPPORT ->
                drawSahabaKhadijaSupport(timeSeconds, textMeasurer)
            CartoonVisualScene.SAHABA_BILAL_ADHAN_MINARET ->
                drawSahabaBilalAdhan(timeSeconds, textMeasurer)
            CartoonVisualScene.SAHABA_SALMAN_TRUTH_SEARCH ->
                drawSahabaSalmanSearch(timeSeconds)
            CartoonVisualScene.SAHABA_KHALID_DESERT_BANNER ->
                drawSahabaKhalidBanner(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_WUDU_WATER_STEPS ->
                drawKidsWuduSteps(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_SALAH_FIVE_TIMES ->
                drawKidsSalahFiveTimes(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_SALAH_RUKU_SUJUD ->
                drawKidsSalahRukuSujud(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_PARENTS_RESPECT_HOME ->
                drawKidsParentsRespect(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_SALAM_DINING_ADAB ->
                drawKidsSalamDining(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_TRUTHFULNESS_HONESTY ->
                drawKidsTruthfulness(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_CLEANLINESS_MOSQUE ->
                drawKidsCleanlinessMosque(timeSeconds, textMeasurer)
            CartoonVisualScene.KIDS_DAILY_DUA_NIGHT ->
                drawKidsDailyDuaNight(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_ZAKARIYA_MIHRAB ->
                drawProphetZakariyaMihrab(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_ILIYAS_MOUNTAIN_RAIN ->
                drawProphetIliyasRain(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_KHIDR_TWO_SEAS ->
                drawProphetKhidrTwoSeas(timeSeconds, textMeasurer)
            CartoonVisualScene.TABUK_CARAVAN_DESERT ->
                drawTabukCaravanDesert(timeSeconds, textMeasurer)
            CartoonVisualScene.PROPHET_FAMILY_LANTERNS ->
                drawProphetFamilyLanterns(timeSeconds, textMeasurer)
        }
    }
}

private fun DrawScope.drawSceneHalimaPasture(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF15803D).copy(alpha = 0.55f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.65f),
        groundTop = Color(0xFF86EFAC),
        groundBottom = Color(0xFF16A34A),
        t = t
    )
    drawCartoonPalmTree(Offset(w * 0.16f, h * 0.58f), h * 0.25f, sin(t) * 0.03f)
    drawCartoonPalmTree(Offset(w * 0.85f, h * 0.59f), h * 0.24f, sin(t + 1.3f) * 0.03f)

    // Happy white fluffy sheep grazing on blessed green pasture
    listOf(0.28f to 0.76f, 0.45f to 0.82f, 0.64f to 0.75f).forEachIndexed { idx, (sx, sy) ->
        val hop = abs(sin(t * 2.5f + idx)) * h * 0.015f
        val sc = Offset(w * sx, h * sy - hop)
        drawCircle(Color.White, h * 0.06f, sc)
        drawCircle(Color.White, h * 0.048f, Offset(sc.x - h * 0.045f, sc.y + h * 0.008f))
        drawCircle(Color.White, h * 0.048f, Offset(sc.x + h * 0.045f, sc.y + h * 0.008f))
        drawCircle(Color(0xFF334155), h * 0.032f, Offset(sc.x + h * 0.07f, sc.y))
        drawCircle(Color.White, h * 0.01f, Offset(sc.x + h * 0.08f, sc.y - h * 0.008f))
    }

    drawCartoonPerson(
        feetPos = Offset(w * 0.77f, h * 0.83f),
        charHeight = h * 0.26f,
        style = CartoonCharacterStyle(Color(0xFF0F766E), Color(0xFFFDE68A), isFemaleHijab = true),
        t = t,
        facingRight = false,
        armWaveRad = -0.2f,
        seed = 3
    )
}

private fun DrawScope.drawSceneBlackStoneCloth(t: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF38BDF8),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFFD97706).copy(alpha = 0.45f),
        hillMid = Color(0xFFF59E0B).copy(alpha = 0.55f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    drawCartoonKaaba(Offset(w * 0.50f, h * 0.60f), w * 0.19f)

    // 4 Clan elders holding the corners of the white peace cloth
    drawCartoonPerson(Offset(w * 0.24f, h * 0.82f), h * 0.25f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, isTalking = isTalking, armWaveRad = -0.3f, seed = 1)
    drawCartoonPerson(Offset(w * 0.76f, h * 0.82f), h * 0.25f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF08A)), t, false, isTalking = isTalking, armWaveRad = -0.3f, seed = 2)

    // Stretched white cloth with radiant Black Stone in center
    val clothY = h * 0.66f + sin(t * 2.5f) * 4f
    val clothPath = Path().apply {
        moveTo(w * 0.30f, clothY)
        quadraticTo(w * 0.50f, clothY + h * 0.08f, w * 0.70f, clothY)
        lineTo(w * 0.66f, clothY + h * 0.11f)
        quadraticTo(w * 0.50f, clothY + h * 0.17f, w * 0.34f, clothY + h * 0.11f)
        close()
    }
    drawPath(clothPath, Color(0xFFF8FAFC))
    val stoneCenter = Offset(w * 0.50f, clothY + h * 0.08f)
    drawCircle(Color(0x55FDE047), radius = h * 0.09f, center = stoneCenter)
    drawCircle(Color(0xFF1E293B), radius = h * 0.045f, center = stoneCenter)
    drawCircle(Color(0xFF94A3B8), radius = h * 0.015f, center = Offset(stoneCenter.x - 4f, stoneCenter.y - 4f))
}

private fun DrawScope.drawSceneHiraCave(t: Float, textMeasurer: TextMeasurer) {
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
    // Jabal al-Noor Cave entrance arch on right-center
    val caveArch = Path().apply {
        moveTo(w * 0.25f, h)
        lineTo(w * 0.38f, h * 0.26f)
        quadraticTo(w * 0.56f, h * 0.14f, w * 0.75f, h * 0.28f)
        lineTo(w * 0.88f, h)
        close()
    }
    drawPath(caveArch, Color(0xFF334155))
    drawOval(Color(0xFF020617), Offset(w * 0.39f, h * 0.35f), Size(w * 0.30f, h * 0.52f))

    // Golden-Sky Revelation Light Beam pouring into the Cave!
    val beamAlpha = 0.45f + 0.25f * sin(t * 3.5f)
    val beam = Path().apply {
        moveTo(w * 0.72f, 0f)
        lineTo(w * 0.90f, 0f)
        lineTo(w * 0.62f, h * 0.75f)
        lineTo(w * 0.43f, h * 0.75f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(Color(0xFFFEF08A).copy(alpha = beamAlpha), Color(0xFF38BDF8).copy(alpha = 0.12f))))

    drawCanvasLabelPill(
        textMeasurer = textMeasurer,
        text = "اقْرَأْ بِاسْمِ رَبِّكَ",
        center = Offset(w * 0.54f, h * 0.52f + sin(t * 2f) * 5f),
        bgColor = Color(0xFFFEF08A),
        textColor = Color(0xFF451A03),
        borderColor = Color(0xFFF59E0B),
        fontSizeSp = 13f
    )
}

private fun DrawScope.drawSceneWaraqahHome(t: Float, isTalking: Boolean) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))), size = size)
    // Glowing hanging golden lantern
    drawLine(Color(0xFF78350F), Offset(w * 0.50f, 0f), Offset(w * 0.50f, h * 0.18f), strokeWidth = 4f)
    drawCircle(Color(0x55F59E0B), h * 0.14f, Offset(w * 0.50f, h * 0.24f))
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.46f, h * 0.17f), Size(w * 0.08f, h * 0.12f), CornerRadius(10f, 10f))

    // Khadijah (RA) & wise scholar Waraqah holding scripture scroll
    drawCartoonPerson(Offset(w * 0.30f, h * 0.84f), h * 0.28f, CartoonCharacterStyle(Color(0xFF0F766E), Color(0xFFA7F3D0), isFemaleHijab = true), t, true, isTalking = isTalking, seed = 2)
    drawCartoonPerson(Offset(w * 0.68f, h * 0.84f), h * 0.29f, CartoonCharacterStyle(Color(0xFF334155), Color.White, hairColor = Color(0xFFE2E8F0)), t, false, isTalking = isTalking, armWaveRad = 0.2f, seed = 5)
    // Ancient scroll in Waraqah's hand
    drawRoundRect(Color(0xFFFFFBEB), Offset(w * 0.50f, h * 0.55f), Size(w * 0.12f, h * 0.14f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawSceneSafaPatience(t: Float, isTalking: Boolean, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFFB45309).copy(alpha = 0.5f),
        hillMid = Color(0xFFF59E0B).copy(alpha = 0.6f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFD97706),
        t = t
    )
    drawCartoonPerson(Offset(w * 0.36f, h * 0.80f), h * 0.28f, CartoonCharacterStyle(Color(0xFF047857), Color.White, skinColor = Color(0xFF8D5524)), t, true, isTalking = isTalking, armWaveRad = -0.55f, seed = 1)
    drawCartoonPerson(Offset(w * 0.64f, h * 0.80f), h * 0.28f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF3C7)), t, false, isTalking = false, seed = 3)
    drawCanvasLabelPill(
        textMeasurer, "أَحَدٌ • আল্লাহ এক!",
        Offset(w * 0.40f, h * 0.34f + sin(t * 3f) * 4f),
        Color(0xFFFEF08A), Color(0xFF451A03), Color(0xFFF59E0B), 12f
    )
}

private fun DrawScope.drawSceneThawraCave(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0F172A),
        skyBottom = Color(0xFF1E3A8A),
        hillBack = Color(0xFF475569),
        hillMid = Color(0xFF64748B),
        groundTop = Color(0xFFD97706),
        groundBottom = Color(0xFF92400E),
        t = t,
        isNight = true
    )
    // Mountain cave mouth
    val caveX = w * 0.45f
    val caveY = h * 0.56f
    drawOval(Color(0xFF020617), Offset(caveX - w * 0.16f, caveY - h * 0.22f), Size(w * 0.32f, h * 0.44f))

    // Animated radial silver Spiderweb across cave opening!
    val webC = Offset(caveX, caveY)
    val webR = w * 0.14f
    for (i in 0..7) {
        val ang = i * (PI.toFloat() / 4f)
        drawLine(Color(0xFFE2E8F0).copy(alpha = 0.8f), webC, Offset(webC.x + cos(ang) * webR, webC.y + sin(ang) * webR), strokeWidth = 2f)
    }
    listOf(0.35f, 0.65f, 0.92f).forEach { rFrac ->
        drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.7f), radius = webR * rFrac, center = webC, style = Stroke(width = 2f))
    }

    // Gentle white peace Dove in nest beside cave mouth
    val doveC = Offset(w * 0.63f, h * 0.68f + sin(t * 2.5f) * 3f)
    drawOval(Color(0xFF78350F), Offset(doveC.x - w * 0.06f, doveC.y + h * 0.02f), Size(w * 0.12f, h * 0.05f))
    drawOval(Color.White, Offset(doveC.x - w * 0.045f, doveC.y - h * 0.03f), Size(w * 0.09f, h * 0.065f))
    drawCircle(Color.White, h * 0.035f, Offset(doveC.x + w * 0.04f, doveC.y - h * 0.03f))
    drawCircle(Color.Black, h * 0.008f, Offset(doveC.x + w * 0.048f, doveC.y - h * 0.035f))
}

private fun DrawScope.drawSceneMadinahMasjid(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF0EA5E9),
        skyBottom = Color(0xFFBAE6FD),
        hillBack = Color(0xFF15803D).copy(alpha = 0.4f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.5f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF4ADE80),
        t = t
    )
    // Masjid al-Nabawi early sunlit walls + green dome
    drawRect(Color(0xFFFEF3C7), Offset(w * 0.25f, h * 0.44f), Size(w * 0.50f, h * 0.20f))
    drawArc(Color(0xFF15803D), 180f, 180f, true, Offset(w * 0.41f, h * 0.26f), Size(w * 0.18f, h * 0.22f))
    drawCartoonPalmTree(Offset(w * 0.14f, h * 0.64f), h * 0.28f, sin(t * 1.4f) * 0.04f)
    drawCartoonPalmTree(Offset(w * 0.86f, h * 0.64f), h * 0.28f, sin(t * 1.4f + 1.4f) * 0.04f)

    // Happy Ansar welcoming with raised hands
    listOf(0.24f, 0.42f, 0.60f, 0.78f).forEachIndexed { idx, xPos ->
        drawCartoonPerson(
            feetPos = Offset(w * xPos, h * 0.83f),
            charHeight = h * 0.22f,
            style = CartoonCharacterStyle(
                robeColor = if (idx % 2 == 0) Color(0xFF16A34A) else Color(0xFF0284C7),
                turbanColor = Color.White
            ),
            t = t,
            facingRight = idx < 2,
            isTalking = true,
            armWaveRad = sin(t * 5f + idx) * 0.4f - 0.35f,
            seed = idx + 1
        )
    }
}

private fun DrawScope.drawSceneBadrRain(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF1E3A8A),
        skyBottom = Color(0xFF38BDF8),
        hillBack = Color(0xFF334155),
        hillMid = Color(0xFF047857),
        groundTop = Color(0xFF6EE7B7),
        groundBottom = Color(0xFF059669),
        t = t
    )
    // Gentle diagonal peaceful rain streaks!
    for (i in 0..22) {
        val rx = ((i * 53 + (t * 80f).toInt()) % 100) / 100f * w
        val ry = ((i * 37 + (t * 180f).toInt()) % 100) / 100f * h
        drawLine(Color(0xFFE0F2FE).copy(alpha = 0.65f), Offset(rx, ry), Offset(rx - 8f, ry + 18f), strokeWidth = 2.5f)
    }
    drawCartoonPerson(Offset(w * 0.35f, h * 0.80f), h * 0.25f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, armWaveRad = -0.3f, seed = 1)
    drawCartoonPerson(Offset(w * 0.56f, h * 0.82f), h * 0.25f, CartoonCharacterStyle(Color(0xFF1D4ED8), Color(0xFFFEF08A)), t, true, armWaveRad = -0.25f, seed = 2)
    drawCartoonPerson(Offset(w * 0.75f, h * 0.79f), h * 0.24f, CartoonCharacterStyle(Color(0xFF047857), Color.White), t, false, seed = 4)
}

private fun DrawScope.drawSceneHudaybiyyahTree(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF38BDF8),
        skyBottom = Color(0xFFE0F2FE),
        hillBack = Color(0xFF15803D).copy(alpha = 0.45f),
        hillMid = Color(0xFF22C55E).copy(alpha = 0.55f),
        groundTop = Color(0xFFBBF7D0),
        groundBottom = Color(0xFF22C55E),
        t = t
    )
    // Lush green Ridwan shade tree in center
    drawRect(Color(0xFF78350F), Offset(w * 0.47f, h * 0.42f), Size(w * 0.06f, h * 0.28f))
    drawCircle(Color(0xFF15803D), h * 0.20f, Offset(w * 0.50f, h * 0.33f))
    drawCircle(Color(0xFF22C55E), h * 0.16f, Offset(w * 0.39f, h * 0.38f))
    drawCircle(Color(0xFF22C55E), h * 0.16f, Offset(w * 0.61f, h * 0.38f))

    // Glowing Treaty scroll under shade tree
    drawRoundRect(Color(0xFFFFFBEB), Offset(w * 0.43f, h * 0.66f), Size(w * 0.14f, h * 0.11f), CornerRadius(8f, 8f))
    drawCartoonPerson(Offset(w * 0.27f, h * 0.80f), h * 0.25f, CartoonCharacterStyle(Color(0xFF0F766E), Color.White), t, true, isTalking = true, seed = 1)
    drawCartoonPerson(Offset(w * 0.73f, h * 0.80f), h * 0.25f, CartoonCharacterStyle(Color(0xFF1E40AF), Color(0xFFFEF08A)), t, false, isTalking = true, seed = 3)
}

private fun DrawScope.drawSceneMakkahCampfires(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFF020617),
        skyBottom = Color(0xFF1E1B4B),
        hillBack = Color(0xFF334155),
        hillMid = Color(0xFF475569),
        groundTop = Color(0xFF1E293B),
        groundBottom = Color(0xFF0F172A),
        t = t,
        isNight = true
    )
    drawCartoonKaaba(Offset(w * 0.50f, h * 0.76f), w * 0.16f)
    // 10,000 flickering golden campfires along the mountain ridge
    for (i in 0..14) {
        val fx = w * (0.07f + i * 0.062f)
        val fy = h * (0.44f + sin(i * 1.1f) * 0.05f)
        val flicker = h * (0.022f + 0.008f * sin(t * 8f + i))
        drawCircle(Color(0x55FB923C), flicker * 2.2f, Offset(fx, fy))
        drawCircle(Color(0xFFFDE047), flicker, Offset(fx, fy))
    }
}

private fun DrawScope.drawSceneArafatDoves(t: Float) {
    val w = size.width
    val h = size.height
    drawCartoonSkyAndHills(
        skyTop = Color(0xFFF59E0B),
        skyBottom = Color(0xFFFEF08A),
        hillBack = Color(0xFFD97706).copy(alpha = 0.55f),
        hillMid = Color(0xFFB45309).copy(alpha = 0.65f),
        groundTop = Color(0xFFFDE68A),
        groundBottom = Color(0xFFF59E0B),
        t = t
    )
    // Sunlit Arafat hill in center
    val hill = Path().apply {
        moveTo(w * 0.20f, h * 0.74f)
        quadraticTo(w * 0.50f, h * 0.28f, w * 0.80f, h * 0.74f)
        close()
    }
    drawPath(hill, Color(0xFFD97706))
    // White ihram pilgrims gathered harmoniously
    listOf(0.24f, 0.36f, 0.48f, 0.60f, 0.72f).forEachIndexed { idx, xPos ->
        drawCartoonPerson(
            feetPos = Offset(w * xPos, h * 0.84f),
            charHeight = h * 0.20f,
            style = CartoonCharacterStyle(Color.White, Color.White),
            t = t,
            facingRight = idx < 3,
            armWaveRad = -0.35f,
            seed = idx
        )
    }
    // White peace doves flying upward in sunset sky
    listOf(0.28f to 0.20f, 0.52f to 0.14f, 0.76f to 0.22f).forEachIndexed { idx, (dx, dy) ->
        val cx = w * ((dx + t * 0.03f) % 1.05f)
        val cy = h * (dy + sin(t * 3f + idx) * 0.02f)
        drawOval(Color.White, Offset(cx - 12f, cy - 6f), Size(24f, 12f))
        drawCircle(Color.White, 6f, Offset(cx + 12f, cy - 4f))
    }
}

private fun DrawScope.drawSceneLibraryBunniesQa(
    t: Float,
    isTalking: Boolean,
    qaLabel: String,
    textMeasurer: TextMeasurer
) {
    val w = size.width
    val h = size.height

    // Salmon-pink Library Classroom wall matching Iqra Cartoon style!
    drawRect(Color(0xFFF3B199), size = size)

    // Left & Right colorful filled Bookshelves
    listOf(0.03f, 0.79f).forEach { shelfX ->
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(w * shelfX, h * 0.08f),
            size = Size(w * 0.18f, h * 0.62f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        val shelfColors = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFA855F7))
        for (row in 0..3) {
            val ry = h * (0.12f + row * 0.13f)
            for (b in 0..4) {
                drawRect(
                    color = shelfColors[(row + b) % shelfColors.size],
                    topLeft = Offset(w * (shelfX + 0.015f + b * 0.03f), ry),
                    size = Size(w * 0.024f, h * 0.09f)
                )
            }
        }
    }

    // Blue sunny classroom window behind Teacher
    drawRoundRect(
        color = Color(0xFFBAE6FD),
        topLeft = Offset(w * 0.34f, h * 0.08f),
        size = Size(w * 0.32f, h * 0.32f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFF78350F),
        topLeft = Offset(w * 0.34f, h * 0.08f),
        size = Size(w * 0.32f, h * 0.32f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 6f)
    )

    // Warm friendly Teacher in orange sweater in center!
    drawCartoonPerson(
        feetPos = Offset(w * 0.50f, h * 0.72f),
        charHeight = h * 0.38f,
        style = CartoonCharacterStyle(
            robeColor = Color(0xFFF97316),
            turbanColor = Color(0xFFF8FAFC),
            hasBeard = true
        ),
        t = t,
        facingRight = true,
        isWalking = false,
        isTalking = isTalking,
        armWaveRad = 0.25f,
        seed = 7
    )

    // Semi-circular wooden classroom table + open green Islamic book
    drawOval(
        color = Color(0xFFB45309),
        topLeft = Offset(w * 0.16f, h * 0.58f),
        size = Size(w * 0.68f, h * 0.36f)
    )
    drawOval(
        color = Color(0xFFD97706),
        topLeft = Offset(w * 0.18f, h * 0.59f),
        size = Size(w * 0.64f, h * 0.28f)
    )
    drawRoundRect(
        color = Color(0xFF16A34A),
        topLeft = Offset(w * 0.43f, h * 0.62f),
        size = Size(w * 0.14f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRect(Color.White, Offset(w * 0.44f, h * 0.625f), Size(w * 0.055f, h * 0.068f))
    drawRect(Color.White, Offset(w * 0.505f, h * 0.625f), Size(w * 0.055f, h * 0.068f))

    // 4 Cute Bunny Students sitting around the foreground desk!
    drawCartoonBunnyStudent(Offset(w * 0.19f, h * 0.96f), h * 0.36f, Color(0xFF1F2937), null, t, isAsking = false, seed = 1)
    drawCartoonBunnyStudent(Offset(w * 0.39f, h * 0.98f), h * 0.35f, Color(0xFFE2E8F0), Color(0xFFEF4444), t, isAsking = isTalking, seed = 2)
    drawCartoonBunnyStudent(Offset(w * 0.61f, h * 0.98f), h * 0.35f, Color(0xFFD6B48F), null, t, isAsking = false, seed = 3)
    drawCartoonBunnyStudent(Offset(w * 0.81f, h * 0.96f), h * 0.36f, Color(0xFF92400E), Color(0xFFA855F7), t, isAsking = false, seed = 4)

    if (qaLabel.isNotBlank()) {
        drawCanvasLabelPill(
            textMeasurer = textMeasurer,
            text = qaLabel,
            center = Offset(w * 0.50f, h * 0.15f),
            bgColor = Color(0xFFFEF08A),
            textColor = Color(0xFF78350F),
            borderColor = Color(0xFFF59E0B),
            fontSizeSp = 10.5f
        )
    }
}
