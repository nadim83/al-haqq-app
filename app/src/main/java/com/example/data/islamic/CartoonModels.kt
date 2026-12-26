package com.example.data.islamic

import androidx.compose.runtime.Immutable

enum class CartoonSeries(val labelBn: String, val shortBn: String) {
    AR_RAHEEQ_FULL("আর-রাহীকুল মাখতূম (পূর্ণ সীরাত)", "পূর্ণ সীরাত"),
    PROPHETS_STORIES("নবীদের কাহিনী (ক্বাসাসুল আম্বিয়া)", "নবীদের কাহিনী"),
    SAHABA_STORIES("খোলাফায়ে রাশেদীন ও সাহাবী", "খোলাফা ও সাহাবী"),
    KIDS_ADAB_SALAH("নামায, ওযু ও দৈনন্দিন আদব", "নামায ও আদব")
}

enum class CartoonVisualScene {
    MAKKA_PANORAMA_INTRO,
    FAMILY_TREE_LINEAGE,
    CARAVAN_CAMELS_DESERT,
    ZAMZAM_DREAM_SPRING,
    LOTTERY_BOX_CAMELS,
    ABRAHA_THRONE_MARCH,
    MAKKAH_HILLS_PRAYER,
    ELEPHANT_KNEEL_ABABIL,
    BLESSED_BIRTH_NUR,
    HALIMA_PASTURE_BLESSING,
    BLACK_STONE_CLOTH,
    HIRA_CAVE_DIVINE_LIGHT,
    WARAQAH_SCROLL_HOME,
    SAFA_CALL_PATIENCE,
    THAWRA_CAVE_SPIDER_DOVE,
    MADINAH_ANSAR_MASJID,
    BADR_RAIN_VICTORY,
    HUDAYBIYYAH_PEACE_TREE,
    MAKKAH_CAMPFIRES_CONQUEST,
    ARAFAT_FAREWELL_DOVES,
    LIBRARY_BUNNIES_QA,

    // Additional Ar-Raheeq Al-Makhtum Full Seerah scenes
    JAHILIYYAH_IDOLS_DESERT,
    HILFUL_FUDUL_COUNCIL,
    HABASHA_KING_NEGUS_COURT,
    SHIB_ABI_TALIB_BOYCOTT,
    TAIF_PRAYER_ANGELS,
    MIRAJ_NIGHT_STARS_MASJID,
    MASJID_NABAWI_BROTHERHOOD,
    UHUD_ARCHERS_HILL,
    KHANDAQ_TRENCH_DIGGING,
    LETTERS_TO_EMPERORS,
    KHAYBAR_FORTRESS_GATE,
    HUNAYN_TABUK_CARAVAN,
    FINAL_FAREWELL_MOSQUE,
    NOBLE_CHARACTER_SUNNAH,

    // Stories of the Prophets (Qasas al-Anbiya) scenes
    PROPHET_ADAM_PARADISE,
    PROPHET_NUH_ARK_FLOOD,
    PROPHET_IBRAHIM_COOL_FIRE,
    PROPHET_IBRAHIM_KAABA_BUILD,
    PROPHET_YUSUF_WELL_STARS,
    PROPHET_YUSUF_EGYPT_PALACE,
    PROPHET_MUSA_STAFF_SEA,
    PROPHET_MUSA_TUR_LIGHT,
    PROPHET_SULAYMAN_BIRDS_KINGDOM,
    PROPHET_YUNUS_WHALE_SEA,
    PROPHET_ISA_MIRACLES_DOVE,
    PROPHET_AYYUB_PATIENCE_SPRING,

    // More Prophets & Quranic Wisdom scenes
    PROPHET_HUD_WIND_AD,
    PROPHET_SALEH_CAMEL_MOUNTAIN,
    PROPHET_LUT_DAWN_ESCAPE,
    PROPHET_SHUAIB_SCALES_JUSTICE,
    PROPHET_IDRIS_STARS_PEN,
    LUQMAN_WISE_ADVICE,
    ASHABUL_KAHF_CAVE_SLEEP,

    // Khulafa-e-Rashideen & Sahaba scenes
    SAHABA_ABU_BAKR_TRUTH,
    SAHABA_UMAR_JUSTICE_LAMP,
    SAHABA_UTHMAN_QURAN_WELL,
    SAHABA_ALI_KNOWLEDGE_COURAGE,
    SAHABA_KHADIJA_SUPPORT,
    SAHABA_BILAL_ADHAN_MINARET,
    SAHABA_SALMAN_TRUTH_SEARCH,
    SAHABA_KHALID_DESERT_BANNER,

    // Kids Wudu, Salah & Daily Adab scenes
    KIDS_WUDU_WATER_STEPS,
    KIDS_SALAH_FIVE_TIMES,
    KIDS_SALAH_RUKU_SUJUD,
    KIDS_PARENTS_RESPECT_HOME,
    KIDS_SALAM_DINING_ADAB,
    KIDS_TRUTHFULNESS_HONESTY,
    KIDS_CLEANLINESS_MOSQUE,
    KIDS_DAILY_DUA_NIGHT,

    // Additional Prophets & Expanded Seerah scenes
    PROPHET_ZAKARIYA_MIHRAB,
    PROPHET_ILIYAS_MOUNTAIN_RAIN,
    PROPHET_KHIDR_TWO_SEAS,
    TABUK_CARAVAN_DESERT,
    PROPHET_FAMILY_LANTERNS
}

@Immutable
data class CartoonBeat(
    val id: String,
    val visualScene: CartoonVisualScene,
    val speaker: String,
    val subtitleBn: String,
    val narratorTextBn: String,
    val durationSec: Int = 6,
    val isLibraryQa: Boolean = false,
    val qaQuestionLabel: String = ""
)

@Immutable
data class CartoonScene(
    val id: String,
    val episodeNumber: Int,
    val shortTitleBn: String,
    val episodeTitle: String,
    val eraBn: String,
    val summaryBn: String,
    val previewScene: CartoonVisualScene,
    val beats: List<CartoonBeat>,
    val series: CartoonSeries = CartoonSeries.AR_RAHEEQ_FULL,
    val arRaheeqChapterStart: Int = 0,
    val arRaheeqChapterEnd: Int = 0
) {
    val arRaheeqRangeLabelBn: String
        get() = when {
            arRaheeqChapterStart <= 0 -> ""
            arRaheeqChapterEnd <= arRaheeqChapterStart -> "অধ্যায় $arRaheeqChapterStart"
            else -> "অধ্যায় $arRaheeqChapterStart–$arRaheeqChapterEnd"
        }

    val estimatedTotalDurationSec: Int
        get() = beats.sumOf { beat ->
            val byChars = (beat.narratorTextBn.length / 11).coerceAtLeast(8)
            maxOf(beat.durationSec, byChars)
        }

    val formattedDurationBn: String
        get() {
            val totalSec = estimatedTotalDurationSec
            val mins = totalSec / 60
            val secs = totalSec % 60
            return if (mins > 0) {
                "${mins.toCartoonBnDigits()}:${secs.toCartoonBnDigits().padStart(2, '০')} মি."
            } else {
                "${secs.toCartoonBnDigits()} সে."
            }
        }
}

fun Int.toCartoonBnDigits(): String = toString().map { ch ->
    when (ch) {
        '0' -> '০'; '1' -> '১'; '2' -> '২'; '3' -> '৩'; '4' -> '৪'
        '5' -> '৫'; '6' -> '৬'; '7' -> '৭'; '8' -> '৮'; '9' -> '৯'
        else -> ch
    }
}.joinToString("")
