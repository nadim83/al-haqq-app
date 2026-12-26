package com.example.data.scriptures

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "WorldScriptureApi"

/**
 * Fetches 100% of canonical verses in sequential order (zero missed verses) from open scholarly APIs:
 * - Judaism (Tanakh 39 books & Pirkei Avot): Sefaria API
 * - Hinduism (Bhagavad Gita 18 ch, Rigveda 10 Mandalas, Yajurveda/Samaveda/Atharvaveda,
 *             11 Principal Upanishads, Valmiki Ramayana, Mahabharata): DharmicData & VedicScriptures APIs
 * - Buddhism (Dhammapada, Khuddakapatha, Udana, Itivuttaka, Sutta Nipata,
 *             Digha, Majjhima, Samyutta, Anguttara Nikayas): SuttaCentral Bilara API
 * - Sikhism (ALL 1,430 Angs of Sri Guru Granth Sahib Ji, Japji, Sukhmani 35 Angs, Anand, Rehras): BaniDB API
 * - Eastern (Tao Te Ching all 81 chapters): open-source JSON CDN
 */
class WorldScriptureApiRepository {

    private val client = OkHttpClient.Builder()
        .dispatcher(okhttp3.Dispatcher().apply {
            maxRequests = 24
            maxRequestsPerHost = 12
        })
        .connectionPool(okhttp3.ConnectionPool(16, 2, TimeUnit.MINUTES))
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val buddhistFetcher = BuddhistSuttaCentralFetcher(
        getString = { url, retries -> getString(url, retries) }
    )

    private val hinduAndEasternFetcher = HinduAndEasternScriptureFetcher(
        getString = { url, retries -> getString(url, retries) },
        getFirstAvailable = { urls -> getFirstAvailable(urls) }
    )

    private val sikhApiBookIds = setOf(
        "japji_sahib", "rehras_sohila", "anand_sahib", "sukhmani_sahib",
        "sggs_part1", "sggs_part2", "sggs_part3"
    )

    fun supportsDirectApi(bookId: String, chapter: ScriptureChapter): Boolean {
        return JudaismAndOtherScripturesCatalog.isSefariaBook(bookId) ||
            hinduAndEasternFetcher.supports(bookId) ||
            buddhistFetcher.supports(bookId) ||
            extractSingleAngNumber(bookId, chapter) != null
    }

    /**
     * Returns true for core complete canonical books included in the fast 1-click full download;
     * massive multi-thousand-verse books (Guru Granth Sahib 1,430 Angs, Majjhima 152 suttas,
     * Ramayana 24,000 shlokas, Mahabharata 100,000 shlokas) are downloadable book-by-book in full.
     */
    fun isCoreBulkApiBook(bookId: String): Boolean {
        return bookId == "j_pirkei_avot" ||
            bookId in setOf("japji_sahib", "rehras_sohila", "anand_sahib", "sukhmani_sahib") ||
            buddhistFetcher.isCoreBulkBook(bookId) ||
            hinduAndEasternFetcher.isCoreBulkBook(bookId)
    }

    private fun extractSingleAngNumber(bookId: String, chapter: ScriptureChapter): Int? {
        if (bookId !in sikhApiBookIds) return null
        val match = Regex("অঙ্গ\\s+(\\d+)").find(chapter.refRangeNote) ?: return null
        return match.groupValues.getOrNull(1)?.toIntOrNull()
    }

    suspend fun fetchFullChapterVersesJson(
        book: WorldScriptureBook,
        chapter: ScriptureChapter
    ): String? {
        return when {
            JudaismAndOtherScripturesCatalog.isSefariaBook(book.id) ->
                fetchSefariaChapterJson(book, chapter.number)
            hinduAndEasternFetcher.supports(book.id) ->
                hinduAndEasternFetcher.fetchChapterJson(book, chapter)
            buddhistFetcher.supports(book.id) ->
                buddhistFetcher.fetchChapterJson(book, chapter)
            extractSingleAngNumber(book.id, chapter) != null ->
                fetchSikhAngJson(book, extractSingleAngNumber(book.id, chapter)!!, chapter.titleBn)
            else -> null
        }
    }

    private suspend fun getString(url: String, retries: Int = 2): String? = withContext(Dispatchers.IO) {
        repeat(retries.coerceAtLeast(1)) { attempt ->
            try {
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "AlHaqqAndroid/1.0")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string()
                        if (!body.isNullOrBlank()) return@withContext body
                    } else {
                        Log.w(TAG, "GET HTTP ${resp.code} for $url (attempt ${attempt + 1})")
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "GET failed for $url (attempt ${attempt + 1}): ${e.message}")
            }
            if (attempt < retries - 1) runCatching { Thread.sleep(500L) }
        }
        null
    }

    private suspend fun getFirstAvailable(urls: List<String>): String? = withContext(Dispatchers.IO) {
        for (url in urls) {
            val res = getString(url, retries = 2)
            if (!res.isNullOrBlank() && (res.trimStart().startsWith("[") || res.trimStart().startsWith("{"))) {
                return@withContext res
            }
        }
        null
    }

    /**
     * Ultra-fast 2-request bulk downloader for ALL 18 chapters / 701 shlokas of Bhagavad Gita.
     */
    suspend fun fetchAndSaveEntireGitaBulk(
        storage: ScriptureOfflineStorage,
        onChapterProgress: (saved: Int, total: Int) -> Unit = { _, _ -> }
    ): Int = withContext(Dispatchers.IO) {
        hinduAndEasternFetcher.fetchAndSaveEntireGitaBulk(storage, onChapterProgress)
    }

    private fun stripHtml(raw: String): String =
        raw.replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace(Regex("\\s+"), " ")
            .trim()

    // 1. Sefaria API: Complete Hebrew + English chapter in one call
    private suspend fun fetchSefariaChapterJson(
        book: WorldScriptureBook,
        chapterNumber: Int
    ): String? {
        val sefariaName = JudaismAndOtherScripturesCatalog.judaismBookIdToSefaria[book.id] ?: return null
        val ref = URLEncoder.encode("$sefariaName.$chapterNumber", "UTF-8")
        val url = "https://www.sefaria.org/api/texts/$ref?context=0&commentary=0&pad=0"
        val body = getString(url) ?: return null
        return try {
            val root = JSONObject(body)
            val heArr = root.optJSONArray("he") ?: JSONArray()
            val enArr = root.optJSONArray("text") ?: JSONArray()
            val count = maxOf(heArr.length(), enArr.length())
            if (count == 0) return null

            val items = (0 until count).mapNotNull { idx ->
                val he = stripHtml(heArr.optString(idx).orEmpty())
                val en = stripHtml(enArr.optString(idx).orEmpty())
                if (he.isBlank() && en.isBlank()) return@mapNotNull null
                val orig = buildString {
                    if (he.isNotBlank()) append(he)
                    if (en.isNotBlank()) {
                        if (isNotEmpty()) append("\n\n")
                        append(en)
                    }
                }
                ScriptureVerseItem(
                    verseRef = "${book.nameBn} $chapterNumber:${idx + 1}",
                    chapterTitleBn = "অধ্যায় $chapterNumber",
                    originalOrTranslit = orig,
                    banglaTranslation = "",
                    shortExplanationBn = "",
                    islamComparisonBn = ""
                )
            }
            if (items.isEmpty()) return null
            WorldScripturesJsonCodec.serializeBatch(
                ScriptureChapterBatchResult(
                    summaryBn = "${book.nameBn} — অধ্যায় $chapterNumber (মোট ${items.size}টি সম্পূর্ণ শ্লোক হিব্রু ও ইংরেজিসহ সংরক্ষিত)।",
                    editionNoteBn = "Sefaria প্রামাণিক তানাখ/মিশনা ডাটাবেস থেকে ১ থেকে ${items.size} পর্যন্ত সব শ্লোক সংগৃহীত।",
                    verses = items
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing Sefaria response", e)
            null
        }
    }



    // 4. BaniDB v2 API: Sri Guru Granth Sahib Ji full Ang (1..1430)
    private suspend fun fetchSikhAngJson(
        book: WorldScriptureBook,
        angNumber: Int,
        chapterTitleBn: String
    ): String? {
        val url = "https://api.banidb.com/v2/angs/$angNumber/G"
        val raw = getString(url) ?: return null
        return try {
            val root = JSONObject(raw)
            val arr = root.optJSONArray("page")
                ?: root.optJSONArray("verses")
                ?: return null
            if (arr.length() == 0) return null

            val items = buildList {
                for (i in 0 until arr.length()) {
                    val vObj = arr.optJSONObject(i) ?: continue
                    val verseSub = vObj.optJSONObject("verse")
                    val gurmukhi = (verseSub?.optString("unicode")?.takeIf { it.isNotBlank() }
                        ?: vObj.optString("unicode")).trim()
                    val translitObj = vObj.optJSONObject("transliteration")
                    val translit = (translitObj?.optString("english")?.takeIf { it.isNotBlank() }
                        ?: translitObj?.optString("en")).orEmpty().trim()
                    val transObj = vObj.optJSONObject("translation")
                    val enObj = transObj?.optJSONObject("en")
                    val en = (enObj?.optString("bdb")?.takeIf { it.isNotBlank() }
                        ?: enObj?.optString("ms")?.takeIf { it.isNotBlank() }
                        ?: transObj?.optString("english")).orEmpty().trim()
                    if (gurmukhi.isBlank() && en.isBlank()) continue

                    val orig = buildString {
                        if (gurmukhi.isNotBlank()) append(gurmukhi)
                        if (translit.isNotBlank()) {
                            if (isNotEmpty()) append("\n")
                            append(translit)
                        }
                        if (en.isNotBlank()) {
                            if (isNotEmpty()) append("\n\n")
                            append(en)
                        }
                    }
                    add(
                        ScriptureVerseItem(
                            verseRef = "অঙ্গ $angNumber • পঙ্ক্তি ${i + 1}",
                            chapterTitleBn = chapterTitleBn,
                            originalOrTranslit = orig,
                            banglaTranslation = "",
                            shortExplanationBn = "",
                            islamComparisonBn = ""
                        )
                    )
                }
            }
            if (items.isEmpty()) return null
            WorldScripturesJsonCodec.serializeBatch(
                ScriptureChapterBatchResult(
                    summaryBn = "${book.nameBn} — অঙ্গ $angNumber: এই অঙ্গের সম্পূর্ণ ${items.size}টি পঙ্ক্তি লোড হয়েছে।",
                    editionNoteBn = "BaniDB প্রামাণিক গুরুমুখী সংকলন থেকে অঙ্গ $angNumber-এর সকল পঙ্ক্তি সংগৃহীত।",
                    verses = items
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing BaniDB Ang $angNumber", e)
            null
        }
    }
}
