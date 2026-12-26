package com.example.data.hadith

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "HadithCdnRepository"
private const val CDN_BASE = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1"

private val CDN_BOOK_KEYS = mapOf(
    "bukhari" to "bukhari",
    "muslim" to "muslim",
    "abudawud" to "abudawud",
    "tirmidhi" to "tirmidhi",
    "nasai" to "nasai",
    "ibnmajah" to "ibnmajah"
)

class HadithCdnRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    fun supportsCdn(bookId: String): Boolean = CDN_BOOK_KEYS.containsKey(bookId)

    @Volatile
    private var cachedInfoJson: String? = null

    private fun fetchString(url: String, retries: Int = 2): String? {
        repeat(retries) { attempt ->
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "AlHaqqAndroid/1.0")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string()?.takeIf { it.isNotBlank() }
                        if (body != null) return body
                    } else {
                        Log.w(TAG, "CDN HTTP ${response.code} for $url (attempt ${attempt + 1})")
                        if (response.code == 404) return null
                    }
                }
            } catch (e: Throwable) {
                Log.w(TAG, "CDN fetch failed for $url (attempt ${attempt + 1}): ${e.message}")
            }
            if (attempt + 1 < retries) {
                runCatching { Thread.sleep(300L * (attempt + 1)) }
            }
        }
        return null
    }

    /**
     * Fetches the REAL full section/chapter index for any of the 6 Sihah Sittah books
     * from info.json (cached in Room by the caller).
     */
    suspend fun fetchAllChaptersJson(bookId: String): String? = withContext(Dispatchers.IO) {
        val key = CDN_BOOK_KEYS[bookId] ?: return@withContext null
        val infoRaw = cachedInfoJson ?: fetchString("$CDN_BASE/info.json")?.also { cachedInfoJson = it }
            ?: return@withContext null
        try {
            val root = JSONObject(infoRaw)
            val bookObj = root.optJSONObject(key) ?: return@withContext null
            val meta = bookObj.optJSONObject("metadata") ?: return@withContext null
            val sectionsObj = meta.optJSONObject("sections") ?: return@withContext null
            val detailsObj = meta.optJSONObject("section_details") ?: JSONObject()

            val keys = sectionsObj.keys().asSequence()
                .mapNotNull { it.toIntOrNull() }
                .sorted()
                .toList()

            val arr = JSONArray()
            for (secNo in keys) {
                val titleEn = sectionsObj.optString(secNo.toString()).trim()
                if (titleEn.isEmpty() && secNo == 0) continue
                val detail = detailsObj.optJSONObject(secNo.toString())
                val first = detail?.optInt("hadithnumber_first", 0) ?: 0
                val last = detail?.optInt("hadithnumber_last", 0) ?: 0
                val rangeNote = if (first > 0 && last >= first) {
                    "হাদীস $first–$last"
                } else {
                    "অধ্যায় $secNo"
                }
                arr.put(
                    JSONObject().apply {
                        put("id", "${bookId}_sec_$secNo")
                        put("number", secNo)
                        put("titleBn", if (titleEn.isNotBlank()) translateCommonTitle(titleEn) else "অধ্যায় $secNo")
                        put("titleEn", titleEn.ifBlank { "Section $secNo" })
                        put("approxRangeNote", rangeNote)
                    }
                )
            }
            if (arr.length() == 0) null else arr.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing info.json for $bookId", e)
            null
        }
    }

    /**
     * Fetches ALL real Arabic + Bengali hadiths of a chapter section in parallel over jsDelivr CDN.
     * Returns serialized HadithChapterBatchResult JSON compatible with HadithJsonCodec.parseBatch().
     */
    suspend fun fetchSectionHadithsJson(
        book: HadithBook,
        sectionNumber: Int,
        chapterTitleBn: String
    ): String? = withContext(Dispatchers.IO) {
        val key = CDN_BOOK_KEYS[book.id] ?: return@withContext null
        val (benRaw, araRaw) = coroutineScope {
            val benDeferred = async { fetchString("$CDN_BASE/editions/ben-$key/sections/$sectionNumber.json") }
            val araDeferred = async { fetchString("$CDN_BASE/editions/ara-$key/sections/$sectionNumber.json") }
            Pair(benDeferred.await(), araDeferred.await())
        }

        if (benRaw == null && araRaw == null) return@withContext null

        try {
            val benObj = benRaw?.let { JSONObject(it) }
            val araObj = araRaw?.let { JSONObject(it) }

            val benArr = benObj?.optJSONArray("hadiths") ?: JSONArray()
            val araArr = araObj?.optJSONArray("hadiths") ?: JSONArray()

            // Build primary & fallback maps for Arabic and Bengali texts so pairing never misses
            val arabicByNum = HashMap<String, String>(araArr.length())
            val arabicByArNum = HashMap<String, String>(araArr.length())
            val arabicByRef = HashMap<String, String>(araArr.length())
            for (i in 0 until araArr.length()) {
                val h = araArr.optJSONObject(i) ?: continue
                val text = h.optString("text").trim()
                if (text.isEmpty()) continue
                val num = normalizeNumber(h.opt("hadithnumber"))
                val arNum = normalizeNumber(h.opt("arabicnumber"))
                val refH = normalizeNumber(h.optJSONObject("reference")?.opt("hadith"))
                if (num.isNotEmpty()) arabicByNum[num] = text
                if (arNum.isNotEmpty()) arabicByArNum[arNum] = text
                if (refH.isNotEmpty()) arabicByRef[refH] = text
            }

            val banglaByNum = HashMap<String, String>(benArr.length())
            val banglaByArNum = HashMap<String, String>(benArr.length())
            val banglaByRef = HashMap<String, String>(benArr.length())
            for (i in 0 until benArr.length()) {
                val h = benArr.optJSONObject(i) ?: continue
                val text = h.optString("text").trim()
                if (text.isEmpty()) continue
                val num = normalizeNumber(h.opt("hadithnumber"))
                val arNum = normalizeNumber(h.opt("arabicnumber"))
                val refH = normalizeNumber(h.optJSONObject("reference")?.opt("hadith"))
                if (num.isNotEmpty()) banglaByNum[num] = text
                if (arNum.isNotEmpty()) banglaByArNum[arNum] = text
                if (refH.isNotEmpty()) banglaByRef[refH] = text
            }

            val outArr = JSONArray()
            val sourceArr = if (benArr.length() > 0) benArr else araArr
            val isBenPrimary = benArr.length() > 0

            for (i in 0 until sourceArr.length()) {
                val h = sourceArr.optJSONObject(i) ?: continue
                val num = normalizeNumber(h.opt("hadithnumber"))
                val arNum = normalizeNumber(h.opt("arabicnumber"))
                val refH = normalizeNumber(h.optJSONObject("reference")?.opt("hadith"))
                val displayNum = num.ifBlank { arNum.ifBlank { "${i + 1}" } }
                val primaryText = h.optString("text").trim()

                val arabicText = if (isBenPrimary) {
                    arabicByNum[num]
                        ?: arabicByArNum[arNum]
                        ?: arabicByRef[refH]
                        ?: araArr.optJSONObject(i)?.optString("text")?.trim().orEmpty()
                } else {
                    primaryText
                }
                val banglaText = if (isBenPrimary) {
                    primaryText
                } else {
                    banglaByNum[num]
                        ?: banglaByArNum[arNum]
                        ?: banglaByRef[refH]
                        ?: ""
                }
                if (arabicText.isEmpty() && banglaText.isEmpty()) continue

                val grade = extractGradeBn(h.optJSONArray("grades"), book.isSihahSittah, book.id)
                outArr.put(
                    JSONObject().apply {
                        put("hadithNumber", displayNum)
                        put("chapterTitleBn", chapterTitleBn)
                        put("narratorBn", "")
                        put("arabicText", arabicText)
                        put("banglaTranslation", banglaText)
                        put("gradingBn", grade)
                        put("shortExplanationBn", "")
                    }
                )
            }

            if (outArr.length() == 0) return@withContext null

            JSONObject().apply {
                put("summaryBn", "${book.nameBn} — '$chapterTitleBn' অধ্যায়ের মোট ${outArr.length()}টি প্রামাণিক হাদীস মূল আরবি ও বাংলা অর্থসহ লোড করা হয়েছে। প্রতিটি হাদীসের নিচে সংক্ষিপ্ত ব্যাখ্যা স্বয়ংক্রিয়ভাবে যুক্ত হচ্ছে।")
                put("editionNoteBn", book.editionNoteBn)
                put("hadiths", outArr)
            }.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing section $sectionNumber for ${book.id}", e)
            null
        }
    }

    /**
     * Downloads the ENTIRE Bengali + Arabic JSON edition of a Sihah Sittah book sequentially
     * (parse Arabic into compact maps first, release DOM memory, then parse Bengali) and splits
     * all hadiths by canonical section number for safe file-backed offline storage.
     */
    suspend fun fetchEntireBookSectionsMap(
        book: HadithBook,
        chapters: List<HadithChapter>
    ): Map<Int, String> = withContext(Dispatchers.IO) {
        val key = CDN_BOOK_KEYS[book.id] ?: return@withContext emptyMap()
        try {
            // 1) Download & index Arabic edition first, then release raw JSON + DOM immediately
            val arabicByNum = HashMap<String, String>(4096)
            val arabicByArNum = HashMap<String, String>(4096)
            val arabicByBookRef = HashMap<String, String>(4096)
            run {
                val araRaw = fetchString("$CDN_BASE/editions/ara-$key.min.json")
                    ?: fetchString("$CDN_BASE/editions/ara-$key.json")
                if (araRaw != null) {
                    val araArr = JSONObject(araRaw).optJSONArray("hadiths") ?: JSONArray()
                    for (i in 0 until araArr.length()) {
                        val h = araArr.optJSONObject(i) ?: continue
                        val text = h.optString("text").trim()
                        if (text.isEmpty()) continue
                        val num = normalizeNumber(h.opt("hadithnumber"))
                        val arNum = normalizeNumber(h.opt("arabicnumber"))
                        val refObj = h.optJSONObject("reference")
                        val refBook = refObj?.optInt("book", -1) ?: -1
                        val refHadith = normalizeNumber(refObj?.opt("hadith"))
                        if (num.isNotEmpty()) arabicByNum[num] = text
                        if (arNum.isNotEmpty()) arabicByArNum[arNum] = text
                        if (refBook >= 0 && refHadith.isNotEmpty()) {
                            arabicByBookRef["$refBook:$refHadith"] = text
                        }
                    }
                }
            }

            // 2) Download Bengali edition next (peak RAM is halved compared to parallel 25MB DOMs)
            val benRaw = fetchString("$CDN_BASE/editions/ben-$key.min.json")
                ?: fetchString("$CDN_BASE/editions/ben-$key.json")

            if (benRaw == null && arabicByNum.isEmpty()) return@withContext emptyMap()

            val chapterTitleByNum = chapters.associate { it.number to it.titleBn }
            val defaultSecNo = chapters.firstOrNull()?.number ?: 1
            val perSectionArrays = LinkedHashMap<Int, JSONArray>()
            var totalCount = 0

            if (benRaw != null) {
                val benArr = JSONObject(benRaw).optJSONArray("hadiths") ?: JSONArray()
                for (i in 0 until benArr.length()) {
                    val h = benArr.optJSONObject(i) ?: continue
                    val num = normalizeNumber(h.opt("hadithnumber"))
                    val arNum = normalizeNumber(h.opt("arabicnumber"))
                    val refObj = h.optJSONObject("reference")
                    val refBook = refObj?.optInt("book", -1) ?: -1
                    val refHadith = normalizeNumber(refObj?.opt("hadith"))
                    val displayNum = num.ifBlank { arNum.ifBlank { "${i + 1}" } }
                    val numInt = displayNum.substringBefore('.').toIntOrNull()

                    val secNo = when {
                        refBook > 0 -> refBook
                        refBook == 0 && chapterTitleByNum.containsKey(0) -> 0
                        numInt != null -> HadithSectionIndex.findSectionNumber(book.id, numInt) ?: defaultSecNo
                        else -> defaultSecNo
                    }

                    val banglaText = h.optString("text").trim()
                    val arabicText = (if (refBook >= 0 && refHadith.isNotEmpty()) arabicByBookRef["$refBook:$refHadith"] else null)
                        ?: arabicByNum[num]
                        ?: arabicByArNum[arNum]
                        ?: ""
                    if (arabicText.isEmpty() && banglaText.isEmpty()) continue

                    val chapterTitle = chapterTitleByNum[secNo] ?: "অধ্যায় $secNo"
                    val grade = extractGradeBn(h.optJSONArray("grades"), book.isSihahSittah, book.id)
                    val secArr = perSectionArrays.getOrPut(secNo) { JSONArray() }
                    secArr.put(
                        JSONObject().apply {
                            put("hadithNumber", displayNum)
                            put("chapterTitleBn", chapterTitle)
                            put("narratorBn", "")
                            put("arabicText", arabicText)
                            put("banglaTranslation", banglaText)
                            put("gradingBn", grade)
                            put("shortExplanationBn", "")
                        }
                    )
                    totalCount++
                }
            } else {
                // Fallback if Bengali edition is temporarily unreachable: still preserve Arabic hadiths
                for ((num, arabicText) in arabicByNum) {
                    val numInt = num.substringBefore('.').toIntOrNull()
                    val secNo = if (numInt != null) {
                        HadithSectionIndex.findSectionNumber(book.id, numInt) ?: defaultSecNo
                    } else defaultSecNo
                    val chapterTitle = chapterTitleByNum[secNo] ?: "অধ্যায় $secNo"
                    val secArr = perSectionArrays.getOrPut(secNo) { JSONArray() }
                    secArr.put(
                        JSONObject().apply {
                            put("hadithNumber", num)
                            put("chapterTitleBn", chapterTitle)
                            put("narratorBn", "")
                            put("arabicText", arabicText)
                            put("banglaTranslation", "")
                            put("gradingBn", if (book.id == "bukhari" || book.id == "muslim") "সহীহ" else "")
                            put("shortExplanationBn", "")
                        }
                    )
                    totalCount++
                }
            }

            val result = LinkedHashMap<Int, String>(perSectionArrays.size)
            for ((secNo, hadithArr) in perSectionArrays) {
                if (hadithArr.length() == 0) continue
                val chapterTitle = chapterTitleByNum[secNo] ?: "অধ্যায় $secNo"
                result[secNo] = JSONObject().apply {
                    put(
                        "summaryBn",
                        "${book.nameBn} — '$chapterTitle' অধ্যায়ের সম্পূর্ণ ${hadithArr.length()}টি প্রামাণিক হাদীস মূল আরবি ও বাংলা অর্থসহ অফলাইনে সংরক্ষিত আছে।"
                    )
                    put("editionNoteBn", book.editionNoteBn)
                    put("hadiths", hadithArr)
                }.toString()
            }
            Log.i(TAG, "Bulk downloaded ${book.id}: ${result.size} sections ($totalCount total entries)")
            result
        } catch (e: Throwable) {
            Log.e(TAG, "Failed bulk parsing book ${book.id}: ${e.message}", e)
            emptyMap()
        }
    }

    /**
     * Instantly fetches a single exact real Arabic + Bengali hadith by number from jsDelivr CDN.
     */
    suspend fun fetchSingleHadithByNumberJson(
        book: HadithBook,
        hadithNumber: Int
    ): String? = withContext(Dispatchers.IO) {
        val key = CDN_BOOK_KEYS[book.id] ?: return@withContext null
        val (benRaw, araRaw) = coroutineScope {
            val benDeferred = async { fetchString("$CDN_BASE/editions/ben-$key/$hadithNumber.json") }
            val araDeferred = async { fetchString("$CDN_BASE/editions/ara-$key/$hadithNumber.json") }
            Pair(benDeferred.await(), araDeferred.await())
        }
        if (benRaw == null && araRaw == null) return@withContext null

        try {
            val benHadith = benRaw?.let { JSONObject(it).optJSONArray("hadiths")?.optJSONObject(0) }
            val araHadith = araRaw?.let { JSONObject(it).optJSONArray("hadiths")?.optJSONObject(0) }
            val banglaText = benHadith?.optString("text")?.trim().orEmpty()
            val arabicText = araHadith?.optString("text")?.trim().orEmpty()
            if (banglaText.isEmpty() && arabicText.isEmpty()) return@withContext null

            val refBook = benHadith?.optJSONObject("reference")?.optInt("book", 0) ?: 0
            val grade = extractGradeBn(
                benHadith?.optJSONArray("grades") ?: araHadith?.optJSONArray("grades"),
                book.isSihahSittah,
                book.id
            )

            val outArr = JSONArray().apply {
                put(
                    JSONObject().apply {
                        put("hadithNumber", hadithNumber.toString())
                        put("chapterTitleBn", if (refBook > 0) "অধ্যায় $refBook" else book.nameBn)
                        put("narratorBn", "")
                        put("arabicText", arabicText)
                        put("banglaTranslation", banglaText)
                        put("gradingBn", grade)
                        put("shortExplanationBn", "")
                    }
                )
            }

            JSONObject().apply {
                put("summaryBn", "${book.nameBn} — হাদীস নম্বর $hadithNumber সরাসরি প্রামাণিক গ্রন্থের ডাটাবেস থেকে পাওয়া গেছে। বিস্তারিত বাংলা ব্যাখ্যা দেখতে কার্ডে ট্যাপ করুন।")
                put("editionNoteBn", book.editionNoteBn)
                put("hadiths", outArr)
            }.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing single hadith #$hadithNumber for ${book.id}", e)
            null
        }
    }

    private fun normalizeNumber(value: Any?): String {
        if (value == null) return ""
        val str = value.toString().trim()
        return if (str.endsWith(".0")) str.dropLast(2) else str
    }

    private fun extractGradeBn(grades: JSONArray?, isSihah: Boolean, bookId: String): String {
        if (grades != null && grades.length() > 0) {
            val raw = grades.optJSONObject(0)?.optString("grade")?.trim().orEmpty()
            val lower = raw.lowercase()
            return when {
                "sahih" in lower -> "সহীহ"
                "hasan" in lower -> "হাসান"
                "daif" in lower || "da'if" in lower -> "যঈফ"
                "mawdu" in lower -> "মাওযূ"
                raw.isNotBlank() -> raw
                else -> if (bookId == "bukhari" || bookId == "muslim") "সহীহ" else ""
            }
        }
        return if (bookId == "bukhari" || bookId == "muslim") "সহীহ" else if (isSihah) "তাহকীক দেখুন" else ""
    }

    private fun translateCommonTitle(en: String): String {
        val lower = en.lowercase()
        return when {
            "revelation" in lower -> "ওহীর সূচনা"
            "belief" in lower || "faith" in lower -> "ঈমান"
            "knowledge" in lower -> "ইলম (জ্ঞান)"
            "ablution" in lower || "wudu" in lower -> "ওযু ও পবিত্রতা"
            "purification" in lower -> "পবিত্রতা (তাহারাত)"
            "bathing" in lower || "ghusl" in lower -> "গোসল"
            "menstruation" in lower || "haid" in lower -> "হায়েয"
            "tayammum" in lower -> "তায়াম্মুম"
            "call to prayers" in lower || "adhan" in lower -> "আযান"
            "friday" in lower || "jumu" in lower -> "জুমআ"
            "fear prayer" in lower -> "ভয়ের সালাত"
            "eids" in lower || "eid" in lower -> "ঈদ"
            "witr" in lower -> "বিতর"
            "eclipse" in lower -> "কুসূফ ও খূসূফ"
            "prostration" in lower -> "সিজদা"
            "shortening" in lower -> "কসর সালাত"
            "night" in lower || "tahajjud" in lower -> "তাহাজ্জুদ ও রাতের সালাত"
            "mosque" in lower -> "মসজিদ"
            "prayer" in lower || "salat" in lower -> "সালাত (নামায)"
            "funeral" in lower -> "জানাযা"
            "zakat" in lower || "zakah" in lower -> "যাকাত"
            "hajj" in lower || "pilgrimage" in lower -> "হজ্জ"
            "umra" in lower -> "উমরাহ"
            "fasting" in lower || "sawm" in lower -> "সিয়াম (রোযা)"
            "tarawih" in lower -> "তারাবীহ"
            "i'tikaf" in lower || "itikaf" in lower -> "ইতিকাফ"
            "sales" in lower || "trade" in lower || "business" in lower || "transaction" in lower -> "ক্রয়-বিক্রয় ও ব্যবসা"
            "debt" in lower || "loan" in lower -> "ঋণ ও লেনদেন"
            "oppression" in lower -> "যুলুম"
            "partnership" in lower -> "অংশীদারিত্ব"
            "gift" in lower -> "হাদিয়া ও দান"
            "witness" in lower -> "সাক্ষ্য"
            "peacemaking" in lower || "reconciliation" in lower -> "সন্ধি ও মীমাংসা"
            "will" in lower -> "ওয়াসিয়াত"
            "jihad" in lower || "fighting" in lower -> "জিহাদ ও সিয়ার"
            "creation" in lower -> "সৃষ্টির সূচনা"
            "prophet" in lower -> "নবী-রাসূলগণ"
            "companion" in lower -> "সাহাবীদের মর্যাদা"
            "expedition" in lower || "maghazi" in lower -> "মাগাযী"
            "tafsir" in lower || "commentary" in lower -> "কুরআনের তাফসীর"
            "virtues of the qur" in lower -> "কুরআনের ফযীলত"
            "wedlock" in lower || "marriage" in lower || "nikah" in lower -> "বিবাহ"
            "divorce" in lower || "talaq" in lower -> "তালাক"
            "food" in lower -> "খাদ্য"
            "sacrifice" in lower || "qurbani" in lower -> "কুরবানী ও আকীকা"
            "drink" in lower -> "পানীয়"
            "patient" in lower || "sick" in lower -> "রোগী ও অসুস্থতা"
            "medicine" in lower -> "চিকিৎসা"
            "dress" in lower || "cloth" in lower || "adorn" in lower -> "পোশাক ও সাজসজ্জা"
            "good manners" in lower || "adab" in lower || "etiquette" in lower -> "আদব ও শিষ্টাচার"
            "invocation" in lower || "supplication" in lower -> "দোয়া"
            "heart tender" in lower || "riqaq" in lower || "asceticism" in lower || "zuhd" in lower -> "রিকাক ও আত্মশুদ্ধি"
            "divine will" in lower || "destiny" in lower || "qadr" in lower -> "তাকদীর"
            "oath" in lower || "vow" in lower -> "শপথ ও মানত"
            "inheritance" in lower || "faraid" in lower -> "মীরাস (উত্তরাধিকার)"
            "affliction" in lower || "tribulation" in lower || "fitan" in lower -> "ফিতনা ও পরীক্ষা"
            "judgment" in lower || "judge" in lower || "ruling" in lower -> "বিচার ও রায়"
            "oneness" in lower || "tawheed" in lower || "tawhid" in lower -> "তাওহীদ"
            "paradise" in lower -> "জান্নাত"
            "hell" in lower -> "জাহান্নাম"
            "dream" in lower -> "স্বপ্নের ব্যাখ্যা"
            "hunting" in lower -> "শিকার ও যবেহ"
            "sunnah" in lower -> "সুন্নাহর অনুসরণ"
            "remembrance" in lower -> "যিকর ও তাসবীহ"
            "repentance" in lower -> "তাওবা"
            "introduction" in lower -> "ভূমিকা"
            else -> en
        }
    }
}
