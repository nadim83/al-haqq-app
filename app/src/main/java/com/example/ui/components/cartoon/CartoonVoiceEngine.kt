package com.example.ui.components.cartoon

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.islamic.CartoonBeat
import java.util.Locale

private const val TAG = "CartoonVoiceEngine"
private const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
private const val PREFS_NAME = "cartoon_voice_prefs"
private const val PREF_SELECTED_VOICE = "selected_bn_voice"

data class BengaliVoiceOption(
    val voiceName: String,
    val labelBn: String,
    val isNeuralNetwork: Boolean,
    val isCompactOrLegacy: Boolean,
    val localeTag: String,
    val quality: Int
)

/**
 * Cleans and phonetically polishes Bengali cartoon narration so BOTH neural AI TTS and
 * offline on-device/Google Android TTS pronounce Islamic terms, compound words, suffixes,
 * and breathing pauses with crisp, natural clarity.
 */
object CartoonVoiceSanitizer {

    private val suffixAndHonorificReplacements = listOf(
        // Expand honorifics WITH attached Bengali case endings first so no awkward hyphen/space breaks occur
        "ﷺ" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম ",
        "﷽" to " বিসমিল্লাহির রাহমানির রাহিম ",
        "ؑ" to " আলাইহিস সালাম ",
        "ؓ" to " রাদিয়াল্লাহু আনহু ",
        "(সা.)-এর" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লামের ",
        "(সা.)-কে" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লামকে ",
        "(সা.)-সহ" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম সহ ",
        "(সা.)-ও" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লামও ",
        "(সাঃ)-এর" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লামের ",
        "(সাঃ)-কে" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লামকে ",
        "(আ.)-এর" to " আলাইহিস সালামের ",
        "(আ.)-কে" to " আলাইহিস সালামকে ",
        "(আ.)-কেও" to " আলাইহিস সালামকেও ",
        "(আ.)-সহ" to " আলাইহিস সালাম সহ ",
        "(আ.)-ও" to " আলাইহিস সালামও ",
        "(আঃ)-এর" to " আলাইহিস সালামের ",
        "(আঃ)-কে" to " আলাইহিস সালামকে ",
        "(রা.)-এর" to " রাদিয়াল্লাহু আনহুর ",
        "(রা.)-কে" to " রাদিয়াল্লাহু আনহুকে ",
        "(রা.)-কেই" to " রাদিয়াল্লাহু আনহুকেই ",
        "(রা.)-সহ" to " রাদিয়াল্লাহু আনহু সহ ",
        "(রা.)-ও" to " রাদিয়াল্লাহু আনহুও ",
        "(রাঃ)-এর" to " রাদিয়াল্লাহু আনহুর ",
        "(রাঃ)-কে" to " রাদিয়াল্লাহু আনহুকে ",
        "(রহ.)-এর" to " রাহিমাহুল্লাহর ",
        "(রহ.)-কে" to " রাহিমাহুল্লাহকে ",
        "(রহঃ)-এর" to " রাহিমাহুল্লাহর ",
        "(সা.)" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম ",
        "(সাঃ)" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম ",
        "(স.)" to " সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম ",
        "(আ.)" to " আলাইহিস সালাম ",
        "(আঃ)" to " আলাইহিস সালাম ",
        "(রা.)" to " রাদিয়াল্লাহু আনহু ",
        "(রাঃ)" to " রাদিয়াল্লাহু আনহু ",
        "(রহ.)" to " রাহিমাহুল্লাহ ",
        "(রহঃ)" to " রাহিমাহুল্লাহ ",
        "(র.)" to " রাহিমাহুল্লাহ ",
        "(সু.)" to " সুবহানাহু ওয়া তায়ালা "
    )

    // Normalize apostrophe-glottal spellings BEFORE punctuation stripping drops apostrophes
    private val prePunctuationPhonetics = listOf(
        "দু'আ" to "দোয়া",
        "দু’আ" to "দোয়া",
        "মু'মিন" to "মুমিন",
        "মু’মিন" to "মুমিন",
        "কা'বা" to "কাবা",
        "কা’বা" to "কাবা",
        "কুর'আন" to "কোরআন",
        "কুর’আন" to "কোরআন",
        "মি'রাজ" to "মেরাজ",
        "মি’রাজ" to "মেরাজ",
        "তা'আলা" to "তায়ালা",
        "তা’আলা" to "তায়ালা",
        "না'ত" to "নাত",
        "না’ত" to "নাত",
        "শা'বান" to "শাবান",
        "শা’বান" to "শাবান"
    )

    private val punctuationReplacements = listOf(
        "—" to ", ",
        "–" to ", ",
        "..." to ", ",
        "…" to ", ",
        "•" to "। ",
        "“" to "",
        "”" to "",
        "‘" to "",
        "’" to "",
        "\"" to "",
        "«" to "",
        "»" to "",
        "'" to "",
        ":" to ", ",
        ";" to ", ",
        "/" to " বা ",
        "*" to "",
        "|" to ", ",
        "(" to ", ",
        ")" to ", ",
        "%" to " শতাংশ",
        "&" to " এবং "
    )

    /**
     * Phonetic spelling normalizations strictly for Android TTS pronunciation clarity
     * (never shown in the on-screen UI text). Makes offline Google/Phone bn-BD TTS articulate
     * classical Perso-Arabic letters ('য', 'হজ্ব', 'ক্ব', long vowels, conjuncts) clearly like a natural speaker.
     */
    private val phoneTtsPhoneticFixes = listOf(
        "বিসমিল্লাহির রাহমানির রাহীম" to "বিসমিল্লাহির রাহমানির রাহিম",
        "মুহাম্মাদুর রাসূলুল্লাহ" to "মুহাম্মাদুর রাসুলুল্লাহ",
        "আলহামদুলিল্লাহিল্লাযী" to "আলহামদুলিল্লাহিল্লাজি",
        "আল্লাহুম্মাফতাহ লী" to "আল্লাহুম্মাফতাহ লি",
        "লাইলাতুল ক্বদর" to "লাইলাতুল কদর",
        "মাকামে ইব্রাহীম" to "মাকামে ইব্রাহিম",
        "খালিদ ইবনুল ওয়ালীদ" to "খালিদ ইবনুল ওয়ালিদ",
        "খুলাফায়ে রাশেদীন" to "খোলাফায়ে রাশেদিন",
        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু" to "আস্সালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু",
        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ" to "আস্সালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
        "ওয়া আলাইকুমুস সালাম ওয়া রাহমাতুল্লাহ" to "ওয়া আলাইকুমুস্ সালাম ওয়া রাহমাতুল্লাহ",
        "আসসালামু আলাইকুম" to "আস্সালামু আলাইকুম",
        "আস সালামু আলাইকুম" to "আস্সালামু আলাইকুম",
        "সালামু আলাইকুম" to "আস্সালামু আলাইকুম",
        "ওয়া আলাইকুমুস সালাম" to "ওয়া আলাইকুমুস্ সালাম",
        "ওয়ালাইকুমুস সালাম" to "ওয়ালাইকুমুস্ সালাম",
        "আলাইকুমুস সালাম" to "আলাইকুমুস্ সালাম",
        "আসসালামু" to "আস্সালামু",
        "আলাইহিমুস সালাম" to "আলাইহিমুস্ সালাম",
        "আলাইহিস সালাম" to "আলাইহিস্ সালাম",
        "সাল্লাল্লাহু আলাইহি ওয়া সাল্লামের" to "সাল্লাল্লাহু আলাইহি ওয়াসাল্লামের",
        "সাল্লাল্লাহু আলাইহি ওয়া সাল্লামকে" to "সাল্লাল্লাহু আলাইহি ওয়াসাল্লামকে",
        "সাল্লাল্লাহু আলাইহি ওয়া সাল্লাম" to "সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম",
        "জাবালে নূর" to "জাবালে নুর",
        "শবে ক্বদর" to "শবে কদর",
        "লুকমান হাকীম" to "লুকমান হাকিম",
        "সুব্হানাল্লাহ" to "সুবহানাল্লাহ",
        "আর-রাহীকুল" to "আর রাহিকুল",
        "আস-সালাতু" to "আস সালাতু",
        "আস-সালাত" to "আস সালাত",
        "আল-ফারসী" to "আল ফারসি",
        "আস-সিদ্দীক" to "আস সিদ্দিক",
        "আস-সাদিক" to "আস সাদিক",
        "আল-ফারূক" to "আল ফারুক",
        "আল-আমীন" to "আল আমিন",
        "ইনশাআল্লাহ" to "ইনশা আল্লাহ",
        "মাশাআল্লাহ" to "মাশা আল্লাহ",
        "জাযাকাল্লাহু" to "জাজাকাল্লাহু",
        "জাযাকাল্লাহ" to "জাজাকাল্লাহ",
        "আউযুবিল্লাহ" to "আউজুবিল্লাহ",
        "যুলকারনাইন" to "জুলকারনাইন",
        "মুযদালিফা" to "মুজদালিফা",
        "সুলায়মান" to "সুলাইমান",
        "আওয়ালাহু" to "আউয়ালাহু",
        "নবুওয়াত" to "নবুয়ত",
        "ইস্তিগফার" to "ইসতেগফার",
        "ফিরিশতারা" to "ফেরেশতারা",
        "ফিরিশতা" to "ফেরেশতা",
        "যাকারিয়া" to "জাকারিয়া",
        "বিশ্বনবী" to "বিশ্ব নবী",
        "আমুল ফীল" to "আমুল ফিল",
        "ইসহাক্ব" to "ইসহাক",
        "ইসমাঈল" to "ইসমাইল",
        "ইসরাঈল" to "ইসরাইল",
        "ইব্রাহীম" to "ইব্রাহিম",
        "আলামীন" to "আলামিন",
        "ক্বাসাসুল" to "কাসাসুল",
        "তালবিয়াহ" to "তালবিয়া",
        "ফিরআউন" to "ফেরাউন",
        "খাদীজা" to "খাদিজা",
        "আয়িশা" to "আয়েশা",
        "হুসাইন" to "হোসাইন",
        "ইয়াকূব" to "ইয়াকুব",
        "আইয়ূব" to "আইয়ুব",
        "জিবরীল" to "জিব্রাইল",
        "মীকাঈল" to "মিকাইল",
        "কুরাইশ" to "কোরাইশ",
        "কুরায়শ" to "কোরাইশ",
        "কুরআন" to "কোরআন",
        "মাখতূম" to "মাখতুম",
        "যিলহজ্জ" to "জিলহজ",
        "তাওহীদ" to "তাওহিদ",
        "সাহাবী" to "সাহাবি",
        "তাজবীদ" to "তাজবিদ",
        "সিদ্দীক" to "সিদ্দিক",
        "তাক্বওয়া" to "তাকওয়া",
        "বাইতুল্লাহ" to "বায়তুল্লাহ",
        "আহ্ইয়া" to "আহইয়া",
        "মীকাত" to "মিকাত",
        "রাকআত" to "রাকাত",
        "সুন্নাত" to "সুন্নত",
        "কিয়ামত" to "কেয়ামত",
        "হিকমত" to "হেকমত",
        "তাআলা" to "তায়ালা",
        "মিরাজ" to "মেরাজ",
        "জুমআ" to "জুম্মা",
        "জুমুআ" to "জুম্মা",
        "হযরত" to "হজরত",
        "নবীজী" to "নবীজি",
        "হিজরী" to "হিজরি",
        "নামায" to "নামাজ",
        "যমযম" to "জমজম",
        "যাকাত" to "জাকাত",
        "যিহাদ" to "জিহাদ",
        "যুলুম" to "জুলুম",
        "যালিম" to "জালিম",
        "আহযাব" to "আহজাব",
        "মুজিযা" to "মোজিজা",
        "ক্বাসাস" to "কাসাস",
        "হাদীস" to "হাদিস",
        "শরীফ" to "শরিফ",
        "মদীনা" to "মদিনা",
        "মাক্কী" to "মক্কি",
        "মাদানী" to "মদনি",
        "শহীদ" to "শহিদ",
        "খলীফা" to "খলিফা",
        "হানীফ" to "হানিফ",
        "জাহিলী" to "জাহেলি",
        "হারূন" to "হারুন",
        "ইঞ্জীল" to "ইঞ্জিল",
        "রমযান" to "রমজান",
        "রিযিক" to "রিজিক",
        "মীযান" to "মিজান",
        "ইউনূস" to "ইউনুস",
        "তালূত" to "তালুত",
        "জালূত" to "জালুত",
        "সালিহ" to "সালেহ",
        "উসমান" to "ওসমান",
        "বিলাল" to "বেলাল",
        "শিরক" to "শিরিক",
        "ঠাণ্ডা" to "ঠান্ডা",
        "দুঃখ" to "দুখ",
        "ওযূ" to "অজু",
        "ওযু" to "অজু",
        "হজ্ব" to "হজ",
        "আযান" to "আজান",
        "রোযা" to "রোজা",
        "ফযর" to "ফজর",
        "যোহর" to "জোহর",
        "যুহুর" to "জোহর",
        "আযর" to "আজর",
        "আযীম" to "আজিম",
        "আযহা" to "আজহা",
        "আযাব" to "আজাব",
        "মূসা" to "মুসা",
        "দাঊদ" to "দাউদ",
        "নূহ" to "নুহ",
        "লূত" to "লুত",
        "ঈসা" to "ইসা",
        "উমর" to "ওমর",
        "আলী" to "আলি",
        "খুশূ" to "খুশু",
        "সাঈ" to "সায়ি",
        "দরূদ" to "দরুদ",
        "ফরয" to "ফরজ",
        "রিযক" to "রিজিক",
        "ক্বলব" to "কলব",
        "দুআ" to "দোয়া",
        "সাঃ" to "সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম"
    )

    private val asciiToBanglaDigits = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )

    private val numberRangeRegex = Regex("([০-৯0-9]+)\\s*[–—-]\\s*([০-৯0-9]+)")
    private val banglaHyphenRegex = Regex("([\\u0980-\\u09FF])-([\\u0980-\\u09FF])")

    fun sanitize(raw: String): String {
        var text = raw.trim()
        suffixAndHonorificReplacements.forEach { (from, to) ->
            text = text.replace(from, to)
        }
        prePunctuationPhonetics.forEach { (from, to) ->
            text = text.replace(from, to)
        }
        text = numberRangeRegex.replace(text, "$1 থেকে $2")
        punctuationReplacements.forEach { (from, to) ->
            text = text.replace(from, to)
        }
        text = banglaHyphenRegex.replace(text, "$1 $2")
        text = text
            .replace(Regex("\\s+([,।?!:])"), "$1")
            .replace(Regex("([,।?!:])\\s*[,।?!:]+"), "$1")
            .replace(Regex("^[,\\s]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        return text
    }

    /**
     * Produces ultra-clean phonetically normalized Bengali text tailored for on-device/Google Android TTS
     * so difficult Arabic/classical spellings and numerals are spoken clearly in pure Bengali.
     */
    fun sanitizeForDeviceTts(raw: String): String {
        var text = sanitize(raw)
        phoneTtsPhoneticFixes.forEach { (from, to) ->
            text = text.replace(from, to)
        }
        val sb = StringBuilder(text.length)
        for (ch in text) {
            sb.append(asciiToBanglaDigits[ch] ?: ch)
        }
        text = sb.toString().replace("-", " ")
            .replace(Regex("\\s+([,।?!:])"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
        return text
    }

    fun estimateDurationMs(sanitizedText: String, speedMultiplier: Float): Long {
        val safeSpeed = speedMultiplier.coerceIn(0.7f, 1.4f)
        val baseMs = (sanitizedText.length * 92L).coerceIn(6000L, 62000L)
        return (baseMs / safeSpeed).toLong()
    }

    fun safetyTimeoutMs(estimatedMs: Long): Long = (estimatedMs + 20000L).coerceAtLeast(24000L)
}

private enum class ClauseTone {
    CURIOUS,
    DRAMATIC_WONDER,
    TENDER_DUA,
    WARM_NARRATIVE
}

private data class ExpressiveClause(
    val text: String,
    val tone: ClauseTone,
    val pauseAfterMs: Long
)

private val CLAUSE_SPLIT_REGEX = Regex("(?<=[।?!])\\s+")

private val CONNECTOR_BREAKS = listOf(" এবং ", " কিন্তু ", " তবে ", " কারণ ", " অথবা ", " তাই ", " আর ")

private fun splitClauseCleanly(sentence: String, maxClauseLen: Int): List<Pair<String, Boolean>> {
    if (sentence.length <= maxClauseLen) return listOf(sentence to false)

    val result = mutableListOf<Pair<String, Boolean>>()
    var remaining = sentence.trim()
    while (remaining.length > maxClauseLen) {
        val targetMid = (remaining.length / 2).coerceIn(45, maxClauseLen)
        var bestBreak = -1
        var bestDist = Int.MAX_VALUE

        // 1. Prefer natural comma near target position
        var idx = remaining.indexOf(',')
        while (idx in 28..(remaining.length - 25)) {
            val dist = kotlin.math.abs(idx - targetMid)
            if (idx <= maxClauseLen + 20 && dist < bestDist) {
                bestDist = dist
                bestBreak = idx + 1
            }
            idx = remaining.indexOf(',', idx + 1)
        }

        // 2. Fallback: natural Bengali conjunction break
        if (bestBreak < 0) {
            for (conn in CONNECTOR_BREAKS) {
                var cIdx = remaining.indexOf(conn)
                while (cIdx in 32..(remaining.length - 28)) {
                    val dist = kotlin.math.abs(cIdx - targetMid)
                    if (cIdx <= maxClauseLen + 20 && dist < bestDist) {
                        bestDist = dist
                        bestBreak = cIdx
                    }
                    cIdx = remaining.indexOf(conn, cIdx + conn.length)
                }
            }
        }

        // 3. Last resort: clean space inside window
        if (bestBreak < 0) {
            val windowEnd = maxClauseLen.coerceAtMost(remaining.length - 20)
            bestBreak = remaining.lastIndexOf(' ', windowEnd)
        }

        if (bestBreak <= 20) break
        val firstPart = remaining.substring(0, bestBreak).trim()
        val restPart = remaining.substring(bestBreak).trim()
        if (firstPart.isBlank() || restPart.isBlank()) break
        result += firstPart to true
        remaining = restPart
    }
    if (remaining.isNotBlank()) {
        result += remaining to false
    }
    return result
}

private fun splitIntoExpressiveClauses(
    cleanText: String,
    beat: CartoonBeat,
    maxClauseLen: Int
): List<ExpressiveClause> {
    val rawSentences = CLAUSE_SPLIT_REGEX.split(cleanText)
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (rawSentences.isEmpty()) {
        return listOf(ExpressiveClause(cleanText, ClauseTone.WARM_NARRATIVE, 180L))
    }

    val mergedSentences = mutableListOf<String>()
    for (sentence in rawSentences) {
        if (mergedSentences.isNotEmpty() && sentence.length < 20 && !sentence.endsWith("?") && !mergedSentences.last().endsWith("?")) {
            mergedSentences[mergedSentences.lastIndex] = "${mergedSentences.last()} $sentence"
        } else {
            mergedSentences.add(sentence)
        }
    }

    val balancedClauses = mutableListOf<Pair<String, Boolean>>()
    for (sentence in mergedSentences) {
        balancedClauses += splitClauseCleanly(sentence, maxClauseLen)
    }

    val dramaticMarkers = listOf("হঠাৎ", "আশ্চর্য", "অবাক", "অলৌকিক", "ভয়ঙ্কর", "সাগর দুভাগ", "আগুন শীতল", "আবাবীল")
    val curiousMarkers = listOf("জানো কি", "জানেন কি", "ভাবো তো", "চলো", "জিজ্ঞেস", "প্রশ্ন করল", "জানতে চাইল", "আচ্ছা", "কীভাবে", "কেন ")
    val duaMarkers = listOf("হে আল্লাহ", "দোয়া", "রব্বানা", "ক্ষমা", "তাওবা", "অশ্রু", "কান্না", "সিজদায়", "কাঁদ")

    return balancedClauses.mapIndexed { idx, (s, isCommaSplit) ->
        val tone = when {
            s.endsWith("?") || curiousMarkers.any { it in s } -> ClauseTone.CURIOUS
            beat.isLibraryQa && idx == 0 -> ClauseTone.CURIOUS
            duaMarkers.any { it in s } -> ClauseTone.TENDER_DUA
            s.endsWith("!") || dramaticMarkers.any { it in s } -> ClauseTone.DRAMATIC_WONDER
            else -> ClauseTone.WARM_NARRATIVE
        }
        val pauseMs = when {
            idx == balancedClauses.lastIndex -> 80L
            isCommaSplit -> 115L
            tone == ClauseTone.CURIOUS -> 250L
            tone == ClauseTone.DRAMATIC_WONDER -> 220L
            tone == ClauseTone.TENDER_DUA -> 250L
            else -> 160L
        }
        ExpressiveClause(text = s, tone = tone, pauseAfterMs = pauseMs)
    }
}

/**
 * Keeps pitch locked cleanly at 1.0f (zero vocoder pitch-shifter buzz) and calibrates speech cadence
 * slightly clearer for offline local voices so every Bengali conjunct & word is heard distinctly.
 */
private fun applyCleanStudioProsody(
    tts: TextToSpeech,
    clause: ExpressiveClause,
    activeVoice: Voice?,
    userSpeedMultiplier: Float
) {
    tts.setPitch(1.0f)
    val baseClarityFactor = when {
        activeVoice == null -> 0.90f
        isNeuralNetworkVoice(activeVoice) -> 1.0f
        isCompactOrLegacyVoice(activeVoice) -> 0.87f
        else -> 0.92f
    }
    val toneFactor = when (clause.tone) {
        ClauseTone.TENDER_DUA -> 0.95f
        ClauseTone.CURIOUS -> 0.97f
        ClauseTone.DRAMATIC_WONDER -> 0.98f
        ClauseTone.WARM_NARRATIVE -> 1.0f
    }
    val effectiveRate = (userSpeedMultiplier * baseClarityFactor * toneFactor).coerceIn(0.75f, 1.25f)
    tts.setSpeechRate(effectiveRate)
}

private fun isInternetAvailable(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)
}

private fun isVoiceUsable(voice: Voice): Boolean {
    val features = voice.features ?: emptySet()
    return TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in features
}

private fun isNeuralNetworkVoice(voice: Voice): Boolean {
    return voice.isNetworkConnectionRequired || "network" in voice.name.lowercase()
}

private fun isCompactOrLegacyVoice(voice: Voice): Boolean {
    val lower = voice.name.lowercase()
    return "compact" in lower || "legacy" in lower || "pico" in lower || "espeak" in lower
}

private fun isPreferredMaleStorytellerVoice(voice: Voice): Boolean {
    val lower = voice.name.lowercase()
    return "-bdo-" in lower ||
        "-bnm-" in lower ||
        "-bnd-" in lower ||
        "male" in lower ||
        "wavenet-b" in lower ||
        "wavenet-d" in lower ||
        "neural2-b" in lower
}

/**
 * Ranks installed & network Bengali voices prioritizing offline HD local voices when offline
 * and Google Neural voices when online, avoiding compact voices whenever clear local/HD voices exist.
 */
private fun getRankedBengaliVoices(
    engine: TextToSpeech,
    isOnline: Boolean,
    excludedVoiceNames: Set<String>
): List<Voice> {
    val voices = runCatching { engine.voices }.getOrNull().orEmpty()
    val allBn = voices.filter { voice ->
        val lang = voice.locale?.language.orEmpty()
        lang.equals("bn", ignoreCase = true) &&
            voice.name !in excludedVoiceNames &&
            isVoiceUsable(voice)
    }
    if (allBn.isEmpty()) return emptyList()

    val pool = if (!isOnline) {
        allBn.filter { !it.isNetworkConnectionRequired }.ifEmpty { allBn }
    } else {
        allBn
    }

    return pool.sortedWith(
        compareByDescending<Voice> { !isCompactOrLegacyVoice(it) }
            .thenByDescending { voice ->
                if (isOnline) {
                    isNeuralNetworkVoice(voice) && voice.quality >= Voice.QUALITY_NORMAL
                } else {
                    !voice.isNetworkConnectionRequired && voice.quality >= Voice.QUALITY_HIGH
                }
            }
            .thenByDescending { !isOnline && !it.isNetworkConnectionRequired }
            .thenByDescending { it.quality }
            .thenByDescending { it.locale?.country.equals("BD", ignoreCase = true) }
            .thenByDescending { isPreferredMaleStorytellerVoice(it) }
            .thenBy { it.latency }
    )
}

class CartoonVoiceController(
    context: Context,
    private val onReadyChanged: (Boolean) -> Unit,
    private val onVoicesDiscovered: (List<BengaliVoiceOption>, String?) -> Unit = { _, _ -> },
    private val onUtteranceStarted: (Int) -> Unit,
    private val onBeatProgressFraction: (Int, Float) -> Unit = { _, _ -> },
    private val onUtteranceFinished: (Int) -> Unit
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var isReady = false

    @Volatile
    private var isDisposed = false

    @Volatile
    private var activeToken = 0

    private var activeBeat: CartoonBeat? = null
    private var activeClauses: List<ExpressiveClause> = emptyList()
    private var activeSpeed = 1.0f

    private var rankedVoices: List<Voice> = emptyList()
    private var selectedVoiceName: String? = prefs.getString(PREF_SELECTED_VOICE, null)
    private val failedVoiceNames = mutableSetOf<String>()

    private var ttsEngine: TextToSpeech? = null
    private var usingGoogleEngine = false

    init {
        initEngine(preferGoogleEngine = true)
    }

    private fun initEngine(preferGoogleEngine: Boolean) {
        if (isDisposed) return
        val listener = TextToSpeech.OnInitListener { status ->
            if (isDisposed) return@OnInitListener
            if (status == TextToSpeech.SUCCESS) {
                val engine = ttsEngine ?: return@OnInitListener
                val hasBengali = configureEngine(engine)
                if (!hasBengali && preferGoogleEngine) {
                    runCatching { engine.shutdown() }
                    usingGoogleEngine = false
                    initEngine(preferGoogleEngine = false)
                    return@OnInitListener
                }
                isReady = true
                mainHandler.post { if (!isDisposed) onReadyChanged(true) }
            } else if (preferGoogleEngine) {
                usingGoogleEngine = false
                initEngine(preferGoogleEngine = false)
            } else {
                isReady = false
                mainHandler.post { if (!isDisposed) onReadyChanged(false) }
            }
        }

        usingGoogleEngine = preferGoogleEngine
        val instance = try {
            if (preferGoogleEngine) {
                TextToSpeech(appContext, listener, GOOGLE_TTS_PACKAGE)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Preferred TTS init failed, trying default engine", e)
            usingGoogleEngine = false
            TextToSpeech(appContext, listener)
        }
        ttsEngine = instance
    }

    private fun configureEngine(engine: TextToSpeech): Boolean {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        runCatching { engine.setAudioAttributes(audioAttributes) }

        val bd = Locale.forLanguageTag("bn-BD")
        val inBn = Locale.forLanguageTag("bn-IN")

        refreshRankedVoices(engine)

        val chosen = resolveActiveVoice()
        val languageSupported = if (chosen != null) {
            selectedVoiceName = chosen.name
            runCatching { engine.voice = chosen }.isSuccess
        } else {
            when {
                engine.isLanguageAvailable(bd) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = bd
                    true
                }
                engine.isLanguageAvailable(inBn) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = inBn
                    true
                }
                else -> false
            }
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId) ?: return
                mainHandler.post {
                    if (isDisposed || parsed.token != activeToken) return@post
                    if (parsed.kind == UtteranceKind.DIRECT) {
                        onUtteranceStarted(parsed.token)
                        val total = activeClauses.size.coerceAtLeast(1)
                        val frac = (parsed.clauseIdx.toFloat() / total.toFloat()).coerceIn(0f, 0.96f)
                        onBeatProgressFraction(parsed.token, frac)
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId) ?: return
                mainHandler.post {
                    if (isDisposed || parsed.token != activeToken) return@post
                    if (parsed.kind == UtteranceKind.DIRECT) {
                        handleDirectUtteranceDone(parsed.token, parsed.clauseIdx)
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleErrorCallback(utteranceId)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleErrorCallback(utteranceId)
            }
        })

        return languageSupported || rankedVoices.isNotEmpty()
    }

    private fun resolveActiveVoice(): Voice? {
        val preferred = selectedVoiceName?.let { savedName ->
            rankedVoices.firstOrNull { it.name == savedName }
        }
        return preferred ?: rankedVoices.firstOrNull()
    }

    private fun handleErrorCallback(utteranceId: String?) {
        val parsed = parseUtteranceId(utteranceId) ?: return
        mainHandler.post {
            if (isDisposed || parsed.token != activeToken) return@post

            val engine = ttsEngine
            val currentVoice = runCatching { engine?.voice }.getOrNull()
            if (currentVoice != null && currentVoice.isNetworkConnectionRequired && currentVoice.name !in failedVoiceNames) {
                failedVoiceNames += currentVoice.name
                if (engine != null) {
                    refreshRankedVoices(engine)
                    val fallbackVoice = resolveActiveVoice()
                    if (fallbackVoice != null) {
                        selectedVoiceName = fallbackVoice.name
                        runCatching { engine.voice = fallbackVoice }
                        queueClausesDirectly(parsed.token, parsed.clauseIdx)
                        return@post
                    }
                }
            }
            handleDirectUtteranceDone(parsed.token, parsed.clauseIdx)
        }
    }

    private fun buildVoiceLabel(voice: Voice, index: Int): String {
        val isBd = voice.locale?.country.equals("BD", ignoreCase = true)
        val isNet = isNeuralNetworkVoice(voice)
        val isCompact = isCompactOrLegacyVoice(voice)
        val numSuffix = if (index > 0) " ${index + 1}" else ""
        return when {
            isNet && isBd -> "বাংলাদেশি নিউরাল$numSuffix"
            isNet -> "বাংলা নিউরাল$numSuffix"
            isCompact -> "সাধারণ অফলাইন কণ্ঠ (কম্প্যাক্ট)$numSuffix"
            voice.quality >= Voice.QUALITY_HIGH && isBd -> "বাংলাদেশি HD স্পষ্ট কণ্ঠ$numSuffix"
            isBd -> "বাংলাদেশি স্পষ্ট কণ্ঠ$numSuffix"
            else -> "বাংলা স্পষ্ট কণ্ঠ (IN)$numSuffix"
        }
    }

    private fun refreshRankedVoices(engine: TextToSpeech) {
        val online = isInternetAvailable(appContext)
        rankedVoices = getRankedBengaliVoices(engine, online, failedVoiceNames)

        val options = rankedVoices.mapIndexed { idx, voice ->
            val localeTag = voice.locale?.toLanguageTag().orEmpty().ifBlank { "bn" }
            BengaliVoiceOption(
                voiceName = voice.name,
                labelBn = buildVoiceLabel(voice, idx),
                isNeuralNetwork = isNeuralNetworkVoice(voice),
                isCompactOrLegacy = isCompactOrLegacyVoice(voice),
                localeTag = localeTag,
                quality = voice.quality
            )
        }

        val resolved = resolveActiveVoice()
        val activeName = resolved?.name
        selectedVoiceName = activeName

        mainHandler.post {
            if (!isDisposed) onVoicesDiscovered(options, activeName)
        }
    }

    fun selectVoice(voiceName: String) {
        val engine = ttsEngine ?: return
        val matched = rankedVoices.firstOrNull { it.name == voiceName } ?: return
        selectedVoiceName = matched.name
        prefs.edit().putString(PREF_SELECTED_VOICE, matched.name).apply()
        runCatching { engine.voice = matched }
        refreshRankedVoices(engine)
    }

    private enum class UtteranceKind { DIRECT, SILENT }
    private data class ParsedUtteranceId(val kind: UtteranceKind, val token: Int, val clauseIdx: Int)

    private fun parseUtteranceId(utteranceId: String?): ParsedUtteranceId? {
        val raw = utteranceId ?: return null
        val parts = raw.split("_")
        val prefix = parts.getOrNull(0) ?: return null
        val kind = when (prefix) {
            "direct" -> UtteranceKind.DIRECT
            "silent" -> UtteranceKind.SILENT
            else -> return null
        }
        val token = parts.getOrNull(1)?.toIntOrNull() ?: return null
        val clauseIdx = parts.getOrNull(2)?.toIntOrNull() ?: 0
        return ParsedUtteranceId(kind, token, clauseIdx)
    }

    fun updateSpeed(speedMultiplier: Float) {
        activeSpeed = speedMultiplier.coerceIn(0.75f, 1.3f)
    }

    /**
     * Speaks a cartoon beat directly through Android's clean SPEECH pipeline (`QUEUE_FLUSH` +
     * `playSilentUtterance` + `QUEUE_ADD`) with natural breathing phrases and zero harsh resampling
     * artifacts so offline Bengali voices sound crisp, smooth, and easy to follow.
     */
    fun speakBeat(beat: CartoonBeat, userSpeedMultiplier: Float): Int {
        mainHandler.removeCallbacksAndMessages(null)
        activeToken += 1
        val token = activeToken
        activeBeat = beat
        activeSpeed = userSpeedMultiplier.coerceIn(0.75f, 1.3f)

        val engine = ttsEngine
        if (!isReady || isDisposed || engine == null) return token

        refreshRankedVoices(engine)
        val chosen = resolveActiveVoice()
        if (chosen != null) {
            selectedVoiceName = chosen.name
            runCatching { engine.voice = chosen }
            Log.i(TAG, "Speaking with voice=${chosen.name} quality=${chosen.quality} network=${chosen.isNetworkConnectionRequired} googleEngine=$usingGoogleEngine")
        }

        val cleanText = CartoonVoiceSanitizer.sanitizeForDeviceTts(beat.narratorTextBn)
        if (cleanText.isBlank()) {
            mainHandler.post {
                if (!isDisposed && token == activeToken) onUtteranceFinished(token)
            }
            return token
        }

        val isCloudNeural = chosen != null && isNeuralNetworkVoice(chosen)
        val maxClauseLen = if (isCloudNeural) 240 else 120
        activeClauses = splitIntoExpressiveClauses(cleanText, beat, maxClauseLen)
        queueClausesDirectly(token, 0)
        return token
    }

    /**
     * Gapless multi-clause Android TTS queue (`QUEUE_FLUSH` + `playSilentUtterance` + `QUEUE_ADD`)
     * so both local offline voices and Google Neural TTS keep natural phrasing and clear diction.
     */
    private fun queueClausesDirectly(token: Int, startIdx: Int) {
        val engine = ttsEngine ?: return
        if (isDisposed || token != activeToken) return

        val total = activeClauses.size
        if (startIdx >= total) {
            onUtteranceFinished(token)
            return
        }

        val activeVoice = runCatching { engine.voice }.getOrNull()
        val useNetworkParam = activeVoice != null && isNeuralNetworkVoice(activeVoice)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            if (useNetworkParam) {
                putString(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS, "true")
            }
        }

        // Pre-warm audio stream before clause 0 so the opening "আস্সালামু আলাইকুম" is never clipped
        val warmupMs = if (startIdx == 0) 220L else 120L
        engine.playSilentUtterance(warmupMs, TextToSpeech.QUEUE_FLUSH, "warmup_${token}_$startIdx")

        for (idx in startIdx until total) {
            val clause = activeClauses[idx]
            applyCleanStudioProsody(engine, clause, activeVoice, activeSpeed)
            val result = engine.speak(clause.text, TextToSpeech.QUEUE_ADD, params, "direct_${token}_${idx}")
            if (result == TextToSpeech.ERROR) {
                handleErrorCallback("direct_${token}_${idx}")
                return
            }
            if (idx < total - 1) {
                val pauseMs = (clause.pauseAfterMs / activeSpeed.coerceIn(0.8f, 1.3f)).toLong().coerceIn(80L, 280L)
                engine.playSilentUtterance(pauseMs, TextToSpeech.QUEUE_ADD, "silent_${token}_${idx}")
            }
        }
    }

    private fun handleDirectUtteranceDone(token: Int, clauseIdx: Int) {
        if (isDisposed || token != activeToken) return
        val total = activeClauses.size
        if (total <= 0) {
            onUtteranceFinished(token)
            return
        }
        val nextIdx = clauseIdx + 1
        onBeatProgressFraction(token, (nextIdx.toFloat() / total.toFloat()).coerceIn(0f, 1f))
        if (nextIdx >= total) {
            onUtteranceFinished(token)
        }
    }

    fun stop() {
        activeToken += 1
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { ttsEngine?.stop() }
    }

    fun shutdown() {
        isDisposed = true
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
        }
        ttsEngine = null
    }

    companion object {
        fun openInstallOfflineVoiceData(context: Context): Boolean {
            val candidates = listOf(
                Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                    .setPackage(GOOGLE_TTS_PACKAGE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                Intent("com.android.settings.TTS_SETTINGS")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            for (intent in candidates) {
                val started = runCatching { context.startActivity(intent) }.isSuccess
                if (started) return true
            }
            return false
        }
    }
}
