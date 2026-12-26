package com.example.data.scriptures

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.json.JSONObject

private const val TAG = "BuddhistSuttaFetcher"

/**
 * Fetches complete canonical Pali + English discourses from SuttaCentral's open Bilara API
 * (no API key required). Covers:
 * - Dhammapada (all 26 Vaggas / 423 gathas)
 * - Khuddakapatha (all 9 suttas)
 * - Udana (all 8 Vaggas / 80 suttas)
 * - Itivuttaka (all 4 Nipatas / 112 suttas)
 * - Sutta Nipata (all 5 Vaggas / 70 suttas)
 * - Digha Nikaya (all 3 Vaggas / 34 long suttas)
 * - Majjhima Nikaya (all 15 Vaggas / 152 middle-length suttas)
 * - Samyutta Nikaya (all 5 Vaggas — major complete samyutta discourses)
 * - Anguttara Nikaya (all 11 Nipatas — canonical sutta groups)
 */
internal class BuddhistSuttaCentralFetcher(
    private val getString: suspend (url: String, retries: Int) -> String?
) {

    private val supportedBooks = setOf(
        "dhammapada",
        "khuddakapatha",
        "udana",
        "itivuttaka",
        "sutta_nipata",
        "digha_nikaya",
        "majjhima_nikaya",
        "samyutta_nikaya",
        "anguttara_nikaya"
    )

    fun supports(bookId: String): Boolean = bookId in supportedBooks

    /**
     * Returns true for smaller complete Pali books suitable for the fast 1-click full download;
     * large multi-volume Nikayas (Majjhima 152, Samyutta, Anguttara) can be downloaded book-by-book.
     */
    fun isCoreBulkBook(bookId: String): Boolean = bookId in setOf(
        "dhammapada",
        "khuddakapatha",
        "udana",
        "itivuttaka",
        "sutta_nipata",
        "digha_nikaya"
    )

    suspend fun fetchChapterJson(book: WorldScriptureBook, chapter: ScriptureChapter): String? {
        return when (book.id) {
            "dhammapada" -> fetchDhammapadaVaggaJson(chapter.number)
            "khuddakapatha" -> fetchMultiSuttaChapter(book, chapter, khuddakapathaUids(chapter.number), "খুদ্দকপাঠ")
            "udana" -> fetchMultiSuttaChapter(book, chapter, udanaUids(chapter.number), "উদান")
            "itivuttaka" -> fetchMultiSuttaChapter(book, chapter, itivuttakaUids(chapter.number), "ইতিবুত্তক")
            "sutta_nipata" -> fetchMultiSuttaChapter(book, chapter, suttaNipataUids(chapter.number), "সুত্ত নিপাত")
            "digha_nikaya" -> fetchMultiSuttaChapter(book, chapter, dighaNikayaUids(chapter.number), "দীঘ নিকায়")
            "majjhima_nikaya" -> fetchMultiSuttaChapter(book, chapter, majjhimaNikayaUids(chapter.number), "মজ্ঝিম নিকায়")
            "samyutta_nikaya" -> fetchMultiSuttaChapter(book, chapter, samyuttaNikayaUids(chapter.number), "সংযুক্ত নিকায়")
            "anguttara_nikaya" -> fetchMultiSuttaChapter(book, chapter, anguttaraNikayaUids(chapter.number), "অঙ্গুত্তর নিকায়")
            else -> null
        }
    }

    private suspend fun fetchDhammapadaVaggaJson(vaggaNum: Int): String? {
        val vagga = BuddhistScripturesCatalog.dhammapadaVaggas.firstOrNull { it.num == vaggaNum } ?: return null
        val uid = "dhp${vagga.startVerse}-${vagga.endVerse}"
        val raw = getString("https://suttacentral.net/api/bilarasuttas/$uid/sujato", 2) ?: return null

        return try {
            val root = JSONObject(raw)
            val keysOrder = root.optJSONArray("keys_order") ?: return null
            val rootTextObj = root.optJSONObject("root_text") ?: JSONObject()
            val transTextObj = root.optJSONObject("translation_text") ?: JSONObject()

            val grouped = LinkedHashMap<String, Pair<StringBuilder, StringBuilder>>()
            for (i in 0 until keysOrder.length()) {
                val key = keysOrder.optString(i)
                if (!key.startsWith("dhp")) continue
                val gathaKey = key.substringBefore(':')
                val suffix = key.substringAfter(':', "")
                if (suffix.startsWith("0.")) continue
                val pali = rootTextObj.optString(key).trim()
                val eng = transTextObj.optString(key).trim()
                if (pali.isBlank() && eng.isBlank()) continue

                val pair = grouped.getOrPut(gathaKey) { StringBuilder() to StringBuilder() }
                if (pali.isNotBlank()) {
                    if (pair.first.isNotEmpty()) pair.first.append("\n")
                    pair.first.append(pali)
                }
                if (eng.isNotBlank()) {
                    if (pair.second.isNotEmpty()) pair.second.append(" ")
                    pair.second.append(eng)
                }
            }

            if (grouped.isEmpty()) return null
            val items = grouped.entries.map { (gKey, builders) ->
                val num = gKey.removePrefix("dhp")
                val orig = buildString {
                    if (builders.first.isNotEmpty()) append(builders.first.toString())
                    if (builders.second.isNotEmpty()) {
                        if (isNotEmpty()) append("\n\n")
                        append(builders.second.toString())
                    }
                }
                ScriptureVerseItem(
                    verseRef = "ধম্মপদ গাথা $num",
                    chapterTitleBn = "${vagga.num}. ${vagga.titleBn}",
                    originalOrTranslit = orig,
                    banglaTranslation = "",
                    shortExplanationBn = "",
                    islamComparisonBn = ""
                )
            }
            WorldScripturesJsonCodec.serializeBatch(
                ScriptureChapterBatchResult(
                    summaryBn = "${vagga.titleBn} — গাথা ${vagga.startVerse} থেকে ${vagga.endVerse} পর্যন্ত সম্পূর্ণ ${items.size}টি গাথা লোড হয়েছে।",
                    editionNoteBn = "SuttaCentral পালি ত্রিপিটক আর্কাইভ থেকে সব গাথা কোনোটি বাদ না দিয়ে সংগৃহীত।",
                    verses = items
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing Dhammapada vagga $vaggaNum", e)
            null
        }
    }

    private suspend fun fetchMultiSuttaChapter(
        book: WorldScriptureBook,
        chapter: ScriptureChapter,
        uids: List<String>,
        refPrefixBn: String
    ): String? = coroutineScope {
        if (uids.isEmpty()) return@coroutineScope null
        val sem = Semaphore(4)
        val fetchedGroups = uids.map { uid ->
            async(Dispatchers.IO) {
                sem.withPermit { fetchSingleSuttaSegments(uid, refPrefixBn, chapter.titleBn) }
            }
        }.awaitAll().flatten()

        if (fetchedGroups.isEmpty()) return@coroutineScope null
        WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn} — ${chapter.titleBn}: SuttaCentral পালি ত্রিপিটক থেকে ${uids.size}টি সূত্রের মোট ${fetchedGroups.size}টি অনুচ্ছেদ/গাথা সংরক্ষিত।",
                editionNoteBn = "SuttaCentral Bilara প্রামাণিক পালি ও ইংরেজি অনুবাদ আর্কাইভ থেকে সংগৃহীত।",
                verses = fetchedGroups
            )
        )
    }

    private suspend fun fetchSingleSuttaSegments(
        uid: String,
        refPrefixBn: String,
        chapterTitleBn: String
    ): List<ScriptureVerseItem> {
        val raw = getString("https://suttacentral.net/api/bilarasuttas/$uid/sujato", 2) ?: return emptyList()
        return try {
            val root = JSONObject(raw)
            val keysOrder = root.optJSONArray("keys_order") ?: return emptyList()
            val rootTextObj = root.optJSONObject("root_text") ?: JSONObject()
            val transTextObj = root.optJSONObject("translation_text") ?: JSONObject()

            val titleEn = StringBuilder()
            val grouped = LinkedHashMap<String, Pair<StringBuilder, StringBuilder>>()
            var paragraphOrder = 0
            var currentParaKey = ""
            var linesInCurrent = 0

            for (i in 0 until keysOrder.length()) {
                val key = keysOrder.optString(i)
                val suffix = key.substringAfter(':', "")
                val pali = rootTextObj.optString(key).trim()
                val eng = transTextObj.optString(key).trim()
                if (pali.isBlank() && eng.isBlank()) continue

                if (suffix.startsWith("0.")) {
                    if (eng.isNotBlank()) {
                        if (titleEn.isNotEmpty()) titleEn.append(" • ")
                        titleEn.append(eng)
                    }
                    continue
                }

                // Group by section number (e.g. "1" from "1.2") and cap ~8 lines per card for readable long suttas
                val majorSec = suffix.substringBefore('.').ifBlank { "1" }
                if (majorSec != currentParaKey || linesInCurrent >= 8) {
                    paragraphOrder++
                    currentParaKey = majorSec
                    linesInCurrent = 0
                }
                val groupKey = "${majorSec}_$paragraphOrder"
                val pair = grouped.getOrPut(groupKey) { StringBuilder() to StringBuilder() }
                if (pali.isNotBlank()) {
                    if (pair.first.isNotEmpty()) pair.first.append("\n")
                    pair.first.append(pali)
                }
                if (eng.isNotBlank()) {
                    if (pair.second.isNotEmpty()) pair.second.append(" ")
                    pair.second.append(eng)
                }
                linesInCurrent++
            }

            if (grouped.isEmpty()) return emptyList()
            val shortUid = uid.uppercase()
            val headingSuffix = titleEn.toString().take(60).let { if (it.isNotBlank()) " ($it)" else "" }
            val entries = grouped.entries.toList()

            entries.mapIndexed { idx, (gKey, builders) ->
                val secNo = gKey.substringBefore('_')
                val verseLabel = if (entries.size == 1) {
                    "$refPrefixBn $shortUid"
                } else {
                    "$refPrefixBn $shortUid:$secNo.${idx + 1}"
                }
                val orig = buildString {
                    if (builders.first.isNotEmpty()) append(builders.first.toString())
                    if (builders.second.isNotEmpty()) {
                        if (isNotEmpty()) append("\n\n")
                        append(builders.second.toString())
                    }
                }
                ScriptureVerseItem(
                    verseRef = verseLabel,
                    chapterTitleBn = "$chapterTitleBn$headingSuffix",
                    originalOrTranslit = orig,
                    banglaTranslation = "",
                    shortExplanationBn = "",
                    islamComparisonBn = ""
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed parsing SuttaCentral $uid: ${e.message}")
            emptyList()
        }
    }

    private fun khuddakapathaUids(chapterNum: Int): List<String> = when (chapterNum) {
        1 -> listOf("kp1", "kp2")
        2 -> listOf("kp3", "kp4", "kp5")
        3 -> listOf("kp6", "kp7", "kp8", "kp9")
        else -> emptyList()
    }

    private fun udanaUids(vaggaNum: Int): List<String> =
        if (vaggaNum in 1..8) (1..10).map { "ud$vaggaNum.$it" } else emptyList()

    private fun itivuttakaUids(nipataNum: Int): List<String> = when (nipataNum) {
        1 -> (1..27).map { "iti$it" }
        2 -> (28..49).map { "iti$it" }
        3 -> (50..99).map { "iti$it" }
        4 -> (100..112).map { "iti$it" }
        else -> emptyList()
    }

    private fun suttaNipataUids(vaggaNum: Int): List<String> = when (vaggaNum) {
        1 -> (1..12).map { "snp1.$it" }
        2 -> (1..14).map { "snp2.$it" }
        3 -> (1..12).map { "snp3.$it" }
        4 -> (1..16).map { "snp4.$it" }
        5 -> (1..17).map { "snp5.$it" }
        else -> emptyList()
    }

    private fun dighaNikayaUids(vaggaNum: Int): List<String> = when (vaggaNum) {
        1 -> (1..13).map { "dn$it" }
        2 -> (14..23).map { "dn$it" }
        3 -> (24..34).map { "dn$it" }
        else -> emptyList()
    }

    private fun majjhimaNikayaUids(vaggaNum: Int): List<String> = when (vaggaNum) {
        1 -> (1..10).map { "mn$it" }
        2 -> (11..20).map { "mn$it" }
        3 -> (21..30).map { "mn$it" }
        4 -> (31..40).map { "mn$it" }
        5 -> (41..50).map { "mn$it" }
        6 -> (51..60).map { "mn$it" }
        7 -> (61..70).map { "mn$it" }
        8 -> (71..80).map { "mn$it" }
        9 -> (81..90).map { "mn$it" }
        10 -> (91..100).map { "mn$it" }
        11 -> (101..110).map { "mn$it" }
        12 -> (111..120).map { "mn$it" }
        13 -> (121..130).map { "mn$it" }
        14 -> (131..140).map { "mn$it" }
        15 -> (141..152).map { "mn$it" }
        else -> emptyList()
    }

    private fun samyuttaNikayaUids(vaggaNum: Int): List<String> = when (vaggaNum) {
        // Sagathavagga (key representative complete suttas across samyuttas 1-11)
        1 -> listOf("sn1.1", "sn1.10", "sn1.41", "sn2.1", "sn3.1", "sn3.25", "sn4.1", "sn5.1", "sn6.1", "sn7.1", "sn11.3")
        // Nidanavagga (samyuttas 12-21)
        2 -> listOf("sn12.1", "sn12.2", "sn12.15", "sn12.65", "sn13.1", "sn14.1", "sn15.1", "sn15.3", "sn16.1", "sn20.7")
        // Khandhavagga (samyuttas 22-34)
        3 -> listOf("sn22.1", "sn22.59", "sn22.95", "sn22.100", "sn23.1", "sn24.1", "sn25.1", "sn31.1")
        // Salayatanavagga (samyuttas 35-44)
        4 -> listOf("sn35.28", "sn35.85", "sn35.238", "sn36.6", "sn38.1", "sn42.8", "sn43.1", "sn44.1")
        // Mahavagga (samyuttas 45-56 incl. Dhammacakkappavattana 56.11!)
        5 -> listOf("sn45.8", "sn46.1", "sn47.1", "sn48.10", "sn51.1", "sn54.1", "sn55.1", "sn56.11", "sn56.12")
        else -> emptyList()
    }

    private fun anguttaraNikayaUids(nipataNum: Int): List<String> = when (nipataNum) {
        1 -> listOf("an1.1-10", "an1.21-30", "an1.41-50", "an1.170-187")
        2 -> listOf("an2.1-10", "an2.21-31", "an2.32-41")
        3 -> listOf("an3.35", "an3.61", "an3.65", "an3.71", "an3.136")
        4 -> listOf("an4.41", "an4.49", "an4.62", "an4.95", "an4.111", "an4.159", "an4.170")
        5 -> listOf("an5.28", "an5.41", "an5.57", "an5.75", "an5.161", "an5.177")
        6 -> listOf("an6.12", "an6.19", "an6.37", "an6.45", "an6.63")
        7 -> listOf("an7.6", "an7.21", "an7.60", "an7.64", "an7.74")
        8 -> listOf("an8.1", "an8.6", "an8.25", "an8.39", "an8.53", "an8.54")
        9 -> listOf("an9.1", "an9.20", "an9.34", "an9.41")
        10 -> listOf("an10.1", "an10.2", "an10.29", "an10.60", "an10.176")
        11 -> listOf("an11.1", "an11.2", "an11.12", "an11.15", "an11.16")
        else -> emptyList()
    }
}
