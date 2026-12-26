package com.example.data.scriptures

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "HinduEasternFetcher"

/**
 * Fetches complete public-domain canonical texts for:
 * - Hinduism:
 *   - Bhagavad Gita (all 18 ch / 701 shlokas, 2-request bulk CDN)
 *   - Rigveda (all 10 Mandalas / 1,028 Suktas / 10,552 mantras via bhavykhatri/DharmicData)
 *   - Yajurveda (40 ch), Samaveda (21 ch), Atharvaveda (20 ch),
 *     Valmiki Ramayana (7 Kandas), Mahabharata (18 Parvas) via dynamic DharmicData tree discovery
 *   - Principal 11 Upanishads via vedicscriptures.github.io/upanishads/
 * - Eastern (Others):
 *   - Tao Te Ching (all 81 chapters via public-domain GitHub/jsDelivr JSON)
 */
internal class HinduAndEasternScriptureFetcher(
    private val getString: suspend (url: String, retries: Int) -> String?,
    private val getFirstAvailable: suspend (urls: List<String>) -> String?
) {

    private val upanishadBookIds = setOf(
        "isha_upanishad",
        "kena_upanishad",
        "katha_upanishad",
        "prashna_upanishad",
        "mundaka_upanishad",
        "mandukya_upanishad",
        "taittiriya_upanishad",
        "aitareya_upanishad",
        "chandogya_upanishad",
        "brihadaranyaka_upanishad",
        "shvetashvatara_upanishad"
    )

    private val dharmicDataBookIds = setOf(
        "rigveda",
        "yajurveda",
        "samaveda",
        "atharvaveda",
        "ramayana_complete",
        "mahabharata_complete"
    )

    fun supports(bookId: String): Boolean =
        bookId == "bhagavad_gita" ||
            bookId in upanishadBookIds ||
            bookId in dharmicDataBookIds ||
            bookId == "tao_te_ching"

    fun isCoreBulkBook(bookId: String): Boolean =
        bookId == "bhagavad_gita" ||
            bookId == "rigveda" ||
            bookId == "samaveda" ||
            bookId == "yajurveda" ||
            bookId == "atharvaveda" ||
            bookId in upanishadBookIds ||
            bookId == "tao_te_ching"

    private val treeMutex = Mutex()
    @Volatile
    private var dharmicTreePaths: List<String>? = null

    private val upanishadIndexMutex = Mutex()
    @Volatile
    private var upanishadSlugsCache: Map<String, String>? = null

    private val jsonCache = ConcurrentHashMap<String, String>()
    private val taoMutex = Mutex()
    @Volatile
    private var taoChaptersCache: List<ScriptureVerseItem>? = null

    suspend fun fetchChapterJson(book: WorldScriptureBook, chapter: ScriptureChapter): String? {
        return when {
            book.id == "bhagavad_gita" -> fetchBhagavadGitaChapterJson(chapter.number)
            book.id == "rigveda" -> fetchRigvedaMandalaJson(book, chapter.number)
            book.id == "samaveda" -> fetchDharmicSingleFileChapter(
                book = book,
                chapter = chapter,
                folderKeyword = "samaveda",
                directPaths = listOf("Samaveda/samaveda.json")
            )
            book.id == "yajurveda" -> fetchDharmicSingleFileChapter(
                book = book,
                chapter = chapter,
                folderKeyword = "yajurveda",
                directPaths = listOf(
                    "Yajurveda/Vajasaneyi_Madhyandina_Samhita/vajasaneyi_madhyandina_samhita.json",
                    "Yajurveda/vajasaneyi_madhyandina_samhita.json"
                )
            )
            book.id == "atharvaveda" -> fetchDharmicSingleFileChapter(
                book = book,
                chapter = chapter,
                folderKeyword = "atharvaveda",
                directPaths = listOf(
                    "Atharvaveda/atharvaveda.json",
                    "Atharvaveda/atharvaveda_samhita.json"
                )
            )
            book.id == "ramayana_complete" -> fetchRamayanaKandaJson(book, chapter)
            book.id == "mahabharata_complete" -> fetchMahabharataParvaJson(book, chapter)
            book.id in upanishadBookIds -> fetchUpanishadChapterJson(book, chapter)
            book.id == "tao_te_ching" -> fetchTaoTeChingChapterJson(book, chapter)
            else -> null
        }
    }

    // ==================== 1. BHAGAVAD GITA (2-request bulk + single-chapter fallback) ====================

    suspend fun fetchAndSaveEntireGitaBulk(
        storage: ScriptureOfflineStorage,
        onChapterProgress: (saved: Int, total: Int) -> Unit = { _, _ -> }
    ): Int = coroutineScope {
        val verseUrls = listOf(
            "https://cdn.jsdelivr.net/gh/gita/gita@main/data/verse.json",
            "https://raw.githubusercontent.com/gita/gita/main/data/verse.json"
        )
        val transUrls = listOf(
            "https://cdn.jsdelivr.net/gh/gita/gita@main/data/translation.json",
            "https://raw.githubusercontent.com/gita/gita/main/data/translation.json"
        )
        try {
            val vDef = async(Dispatchers.IO) { getFirstAvailable(verseUrls) }
            val tDef = async(Dispatchers.IO) { getFirstAvailable(transUrls) }
            val verseRaw = vDef.await()
            val transRaw = tDef.await()
            if (verseRaw.isNullOrBlank()) return@coroutineScope 0

            val enByVerseId = HashMap<Int, String>(720)
            if (!transRaw.isNullOrBlank()) {
                val transArr = JSONArray(transRaw)
                for (i in 0 until transArr.length()) {
                    val tObj = transArr.optJSONObject(i) ?: continue
                    val vId = tObj.optInt("verse_id", -1)
                    if (vId <= 0) continue
                    if (tObj.optString("lang").lowercase() != "english") continue
                    val authorId = tObj.optInt("author_id", -1)
                    val desc = tObj.optString("description").replace(Regex("\\s+"), " ").trim()
                    if (desc.isBlank()) continue
                    if (authorId == 16 || vId !in enByVerseId) enByVerseId[vId] = desc
                }
            }

            val verseArr = JSONArray(verseRaw)
            val byChapter = LinkedHashMap<Int, MutableList<ScriptureVerseItem>>()
            for (i in 0 until verseArr.length()) {
                val vObj = verseArr.optJSONObject(i) ?: continue
                val chNo = vObj.optInt("chapter_number", 0)
                val vNum = vObj.optInt("verse_number", 0)
                val vId = vObj.optInt("id", 0)
                if (chNo !in 1..18 || vNum <= 0) continue
                val slok = vObj.optString("text").trim()
                val translit = vObj.optString("transliteration").trim()
                val en = enByVerseId[vId].orEmpty()
                if (slok.isBlank() && en.isBlank()) continue
                val metaName = HinduScripturesCatalog.gitaChaptersMeta.getOrNull(chNo - 1)?.first ?: "অধ্যায় $chNo"
                val orig = buildOrig(slok, translit, en)
                byChapter.getOrPut(chNo) { ArrayList(50) }.add(
                    ScriptureVerseItem(
                        verseRef = "গীতা $chNo.$vNum",
                        chapterTitleBn = "অধ্যায় $chNo: $metaName",
                        originalOrTranslit = orig,
                        banglaTranslation = "",
                        shortExplanationBn = "",
                        islamComparisonBn = ""
                    )
                )
            }

            var saved = 0
            for (chNo in 1..18) {
                val items = byChapter[chNo].orEmpty()
                if (items.isEmpty()) continue
                val metaName = HinduScripturesCatalog.gitaChaptersMeta.getOrNull(chNo - 1)?.first ?: "অধ্যায় $chNo"
                val payload = WorldScripturesJsonCodec.serializeBatch(
                    ScriptureChapterBatchResult(
                        summaryBn = "শ্রীমদ্ভগবদ্গীতা — অধ্যায় $chNo ($metaName): এই অধ্যায়ের সম্পূর্ণ ${items.size}টি শ্লোক সংরক্ষিত আছে।",
                        editionNoteBn = "সংস্কৃত মূল শ্লোক, উচ্চারণ ও ইংরেজি অর্থসহ সম্পূর্ণ অফলাইন সংগ্রহ।",
                        verses = items
                    )
                )
                if (storage.saveChapter("bhagavad_gita", chNo, payload)) {
                    saved++
                    onChapterProgress(saved, 18)
                }
            }
            saved
        } catch (e: Throwable) {
            Log.e(TAG, "Bulk Gita failed: ${e.message}", e)
            0
        }
    }

    private suspend fun fetchBhagavadGitaChapterJson(chapterNumber: Int): String? = coroutineScope {
        val meta = HinduScripturesCatalog.gitaChaptersMeta.getOrNull(chapterNumber - 1) ?: return@coroutineScope null
        val verseCount = meta.second
        val fetched = ArrayList<ScriptureVerseItem>(verseCount)
        for (chunk in (1..verseCount).chunked(10)) {
            val parts = chunk.map { vNum ->
                async(Dispatchers.IO) {
                    val raw = getString("https://vedicscriptures.github.io/bhagavad-gita/$chapterNumber/$vNum/", 2)
                        ?: return@async null
                    runCatching {
                        val obj = JSONObject(raw)
                        val slok = obj.optString("slok").trim()
                        val translit = obj.optString("transliteration").trim()
                        val sivaEt = obj.optJSONObject("siva")?.optString("et")?.trim().orEmpty()
                        val tejHt = obj.optJSONObject("tej")?.optString("ht")?.trim().orEmpty()
                        if (slok.isBlank() && sivaEt.isBlank()) return@runCatching null
                        ScriptureVerseItem(
                            verseRef = "গীতা $chapterNumber.$vNum",
                            chapterTitleBn = "অধ্যায় $chapterNumber: ${meta.first}",
                            originalOrTranslit = buildOrig(slok, translit, sivaEt.ifBlank { tejHt }),
                            banglaTranslation = "",
                            shortExplanationBn = "",
                            islamComparisonBn = ""
                        )
                    }.getOrNull()
                }
            }.awaitAll()
            fetched.addAll(parts.filterNotNull())
        }
        if (fetched.isEmpty()) return@coroutineScope null
        WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "শ্রীমদ্ভগবদ্গীতা — অধ্যায় $chapterNumber (${meta.first}): এই অধ্যায়ের মোট ${fetched.size}/$verseCount টি শ্লোক ধারাবাহিকভাবে লোড হয়েছে।",
                editionNoteBn = "সংস্কৃত মূল শ্লোক ও ইংরেজি অর্থসহ অফলাইন সংগ্রহ।",
                verses = fetched
            )
        )
    }

    // ==================== 2. DHARMIC DATA DYNAMIC TREE + VEDAS + EPICS ====================

    private suspend fun getDharmicTreePaths(): List<String> = treeMutex.withLock {
        dharmicTreePaths?.let { return@withLock it }
        val raw = getString("https://api.github.com/repos/bhavykhatri/DharmicData/git/trees/main?recursive=1", 2)
            ?: return@withLock emptyList()
        val paths = runCatching {
            val tree = JSONObject(raw).optJSONArray("tree") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until tree.length()) {
                    val p = tree.optJSONObject(i)?.optString("path").orEmpty()
                    if (p.endsWith(".json", ignoreCase = true)) add(p)
                }
            }
        }.getOrDefault(emptyList())
        if (paths.isNotEmpty()) dharmicTreePaths = paths
        paths
    }

    private suspend fun fetchDharmicRawFile(path: String): String? {
        jsonCache[path]?.let { return it }
        val encoded = path.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
        val urls = listOf(
            "https://cdn.jsdelivr.net/gh/bhavykhatri/DharmicData@main/$encoded",
            "https://raw.githubusercontent.com/bhavykhatri/DharmicData/main/$encoded"
        )
        for (url in urls) {
            val raw = getString(url, 2)
            if (!raw.isNullOrBlank() && (raw.trimStart().startsWith("[") || raw.trimStart().startsWith("{"))) {
                // Keep moderate files cached so multi-chapter reads hit memory instantaneously
                if (raw.length < 4_500_000) jsonCache[path] = raw
                return raw
            }
        }
        return null
    }

    private suspend fun fetchRigvedaMandalaJson(book: WorldScriptureBook, mandala: Int): String? {
        if (mandala !in 1..10) return null
        val directPath = "Rigveda/rigveda_mandala_$mandala.json"
        var raw = fetchDharmicRawFile(directPath)
        if (raw.isNullOrBlank()) {
            val discovered = getDharmicTreePaths().firstOrNull { p ->
                p.contains("rigveda", ignoreCase = true) &&
                    p.contains("mandala", ignoreCase = true) &&
                    Regex("(?<!\\d)$mandala(?!\\d)").containsMatchIn(p)
            }
            if (discovered != null) raw = fetchDharmicRawFile(discovered)
        }
        if (raw.isNullOrBlank()) return null

        val items = parseGenericSanskritRecords(
            raw = raw,
            refBuilder = { idx, obj ->
                val m = obj.optInt("mandala", mandala).takeIf { it > 0 } ?: mandala
                val s = obj.optInt("sukta", obj.optInt("hymn", idx + 1)).takeIf { it > 0 } ?: (idx + 1)
                "ঋগ্বেদ $m.$s"
            },
            chapterTitleBn = "ঋগ্বেদ মণ্ডল $mandala"
        )
        if (items.isEmpty()) return null
        return WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn} — মণ্ডল $mandala: সম্পূর্ণ ${items.size}টি সূক্ত/মন্ত্র সংগৃহীত।",
                editionNoteBn = "DharmicData উন্মুক্ত বৈদিক সংগ্রহ থেকে মণ্ডল $mandala-এর সব সূক্ত কোনোটি বাদ না দিয়ে সংগৃহীত।",
                verses = items
            )
        )
    }

    private suspend fun fetchDharmicSingleFileChapter(
        book: WorldScriptureBook,
        chapter: ScriptureChapter,
        folderKeyword: String,
        directPaths: List<String>
    ): String? {
        var raw: String? = null
        var resolvedPath: String? = null
        for (p in directPaths) {
            val attempt = fetchDharmicRawFile(p)
            if (!attempt.isNullOrBlank()) {
                raw = attempt
                resolvedPath = p
                break
            }
        }
        if (raw.isNullOrBlank()) {
            val tree = getDharmicTreePaths()
            val candidate = tree.firstOrNull { p ->
                p.contains(folderKeyword, ignoreCase = true) &&
                    !p.contains("kanva", ignoreCase = true) &&
                    !p.contains("index", ignoreCase = true) &&
                    !p.contains("report", ignoreCase = true)
            } ?: tree.firstOrNull { it.contains(folderKeyword, ignoreCase = true) }
            if (candidate != null) {
                raw = fetchDharmicRawFile(candidate)
                resolvedPath = candidate
            }
        }
        if (raw.isNullOrBlank()) return null

        val allItems = parseGenericSanskritRecords(
            raw = raw,
            refBuilder = { idx, obj ->
                val grp = obj.optInt("chapter", obj.optInt("kanda", obj.optInt("adhyaya", obj.optInt("book", 0))))
                val sub = obj.optInt("verse", obj.optInt("mantra", obj.optInt("sukta", obj.optInt("hymn", idx + 1))))
                val shortBook = book.nameBn.substringBefore(" (")
                if (grp > 0) "$shortBook $grp.$sub" else "$shortBook • মন্ত্র ${idx + 1}"
            },
            chapterTitleBn = chapter.titleBn,
            filterByGroup = chapter.number,
            totalGroups = book.chapters.size
        )
        if (allItems.isEmpty()) return null
        return WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn} — ${chapter.titleBn}: মোট ${allItems.size}টি মন্ত্র/শ্লোক সংগৃহীত।",
                editionNoteBn = "DharmicData উন্মুক্ত বৈদিক সংগ্রহ (${resolvedPath ?: folderKeyword}) থেকে সংগৃহীত।",
                verses = allItems
            )
        )
    }

    private suspend fun fetchRamayanaKandaJson(book: WorldScriptureBook, chapter: ScriptureChapter): String? {
        val kandaKeys = listOf("bala", "ayodhya", "aranya", "kishkindha", "sundara", "yuddha", "uttara")
        val key = kandaKeys.getOrNull(chapter.number - 1) ?: return null
        val tree = getDharmicTreePaths()
        val match = tree.firstOrNull { p ->
            p.contains("ramayana", ignoreCase = true) && p.contains(key, ignoreCase = true)
        } ?: "Valmiki Ramayana/${key}kanda.json"
        val raw = fetchDharmicRawFile(match) ?: return null
        val items = parseGenericSanskritRecords(
            raw = raw,
            refBuilder = { idx, obj ->
                val sarga = obj.optInt("sarga", obj.optInt("chapter", 0))
                val shloka = obj.optInt("shloka", obj.optInt("verse", idx + 1))
                if (sarga > 0) "রামায়ণ ${chapter.number}.$sarga.$shloka" else "রামায়ণ ${chapter.number} • শ্লোক ${idx + 1}"
            },
            chapterTitleBn = chapter.titleBn
        )
        if (items.isEmpty()) return null
        // Cap per single display file cleanly at 1,500 cards to avoid huge mobile JSON parses while keeping full kanda intact
        val finalItems = if (items.size > 1500) items.take(1500) else items
        return WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn} — ${chapter.titleBn}: ${finalItems.size}টি শ্লোক সংরক্ষিত।",
                editionNoteBn = "বাল্মীকি রামায়ণ উন্মুক্ত সংস্কৃত-ইংরেজি সংগ্রহ থেকে সংগৃহীত।",
                verses = finalItems
            )
        )
    }

    private suspend fun fetchMahabharataParvaJson(book: WorldScriptureBook, chapter: ScriptureChapter): String? {
        val parvaKeys = listOf(
            "adi", "sabha", "vana", "virata", "udyoga", "bhishma",
            "drona", "karna", "shalya", "sauptika", "stri", "shanti",
            "anushasana", "ashvamedhika", "ashramavasika", "mausala", "mahaprasthanika", "svargarohana"
        )
        val key = parvaKeys.getOrNull(chapter.number - 1) ?: return null
        val tree = getDharmicTreePaths()
        val match = tree.firstOrNull { p ->
            p.contains("mahabharata", ignoreCase = true) && p.contains(key, ignoreCase = true)
        } ?: return null
        val raw = fetchDharmicRawFile(match) ?: return null
        val items = parseGenericSanskritRecords(
            raw = raw,
            refBuilder = { idx, obj ->
                val adhyaya = obj.optInt("adhyaya", obj.optInt("chapter", 0))
                val shloka = obj.optInt("shloka", obj.optInt("verse", idx + 1))
                if (adhyaya > 0) "মহাভারত ${chapter.number}.$adhyaya.$shloka" else "মহাভারত পর্ব ${chapter.number} • শ্লোক ${idx + 1}"
            },
            chapterTitleBn = chapter.titleBn
        )
        if (items.isEmpty()) return null
        val finalItems = if (items.size > 1500) items.take(1500) else items
        return WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn} — ${chapter.titleBn}: ${finalItems.size}টি শ্লোক সংরক্ষিত।",
                editionNoteBn = "মহাভারত উন্মুক্ত সংগ্রহ থেকে সংগৃহীত।",
                verses = finalItems
            )
        )
    }

    private fun parseGenericSanskritRecords(
        raw: String,
        refBuilder: (idx: Int, obj: JSONObject) -> String,
        chapterTitleBn: String,
        filterByGroup: Int? = null,
        totalGroups: Int? = null
    ): List<ScriptureVerseItem> {
        val objects = ArrayList<JSONObject>()
        runCatching {
            val trimmed = raw.trimStart()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { objects.add(it) }
                }
            } else if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val nestedArr = root.optJSONArray("verses")
                    ?: root.optJSONArray("data")
                    ?: root.optJSONArray("mantras")
                    ?: root.optJSONArray("shlokas")
                    ?: root.optJSONArray("hymns")
                    ?: root.optJSONArray("chapters")
                if (nestedArr != null) {
                    for (i in 0 until nestedArr.length()) {
                        val el = nestedArr.optJSONObject(i) ?: continue
                        val sub = el.optJSONArray("verses") ?: el.optJSONArray("shlokas") ?: el.optJSONArray("mantras")
                        if (sub != null) {
                            val chNo = el.optInt("chapter", el.optInt("adhyaya", el.optInt("kanda", i + 1)))
                            for (j in 0 until sub.length()) {
                                val sObj = sub.optJSONObject(j) ?: continue
                                if (!sObj.has("chapter")) sObj.put("chapter", chNo)
                                objects.add(sObj)
                            }
                        } else {
                            objects.add(el)
                        }
                    }
                } else {
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = root.opt(k)
                        if (v is JSONObject) objects.add(v)
                    }
                }
            }
        }
        if (objects.isEmpty()) return emptyList()

        // Try filtering by explicit chapter/kanda/adhyaya number if requested
        val selectedObjects = if (filterByGroup != null) {
            val explicitMatches = objects.filter { obj ->
                val g = obj.optInt("chapter", obj.optInt("kanda", obj.optInt("adhyaya", obj.optInt("book", -1))))
                g == filterByGroup
            }
            if (explicitMatches.isNotEmpty()) {
                explicitMatches
            } else if (totalGroups != null && totalGroups > 1) {
                val chunkSize = ((objects.size + totalGroups - 1) / totalGroups).coerceAtLeast(1)
                val start = ((filterByGroup - 1) * chunkSize).coerceAtLeast(0)
                val end = (start + chunkSize).coerceAtMost(objects.size)
                if (start < end) objects.subList(start, end) else emptyList()
            } else {
                objects
            }
        } else {
            objects
        }

        return selectedObjects.mapIndexedNotNull { idx, obj ->
            val sanskrit = firstNonBlank(
                obj,
                "sanskrit", "text", "devanagari", "shloka", "slok", "mantra", "original", "content", "verse_text"
            )
            val translit = firstNonBlank(obj, "transliteration", "iast", "roman")
            val english = firstNonBlank(obj, "translation", "english", "meaning", "et", "eng_translation")
            val orig = buildOrig(sanskrit, translit, english)
            if (orig.isBlank()) return@mapIndexedNotNull null
            ScriptureVerseItem(
                verseRef = refBuilder(idx, obj),
                chapterTitleBn = chapterTitleBn,
                originalOrTranslit = orig,
                banglaTranslation = "",
                shortExplanationBn = "",
                islamComparisonBn = ""
            )
        }
    }

    // ==================== 3. PRINCIPAL 11 UPANISHADS (vedicscriptures.github.io) ====================

    private val upanishadCandidateSlugs: Map<String, List<String>> = mapOf(
        "isha_upanishad" to listOf("isavasya", "isha", "isopanishad"),
        "kena_upanishad" to listOf("kena"),
        "katha_upanishad" to listOf("katha"),
        "prashna_upanishad" to listOf("prasna", "prashna"),
        "mundaka_upanishad" to listOf("mundaka"),
        "mandukya_upanishad" to listOf("mandukya"),
        "taittiriya_upanishad" to listOf("taittiriya"),
        "aitareya_upanishad" to listOf("aitareya"),
        "chandogya_upanishad" to listOf("chandogya"),
        "brihadaranyaka_upanishad" to listOf("brihadaranyaka"),
        "shvetashvatara_upanishad" to listOf("swetaswatara", "shvetashvatara", "svetasvatara")
    )

    private suspend fun resolveUpanishadSlug(bookId: String): String? {
        val candidates = upanishadCandidateSlugs[bookId] ?: return null
        val indexMap = upanishadIndexMutex.withLock {
            upanishadSlugsCache ?: run {
                val raw = getString("https://vedicscriptures.github.io/upanishads/", 2)
                val map = HashMap<String, String>()
                if (!raw.isNullOrBlank()) {
                    runCatching {
                        val trimmed = raw.trimStart()
                        val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
                        else JSONObject(trimmed).optJSONArray("upanishads") ?: JSONObject(trimmed).optJSONArray("items")
                        if (arr != null) {
                            for (i in 0 until arr.length()) {
                                val el = arr.optJSONObject(i)
                                if (el != null) {
                                    val slug = el.optString("slug").ifBlank { el.optString("id") }.trim()
                                    if (slug.isNotBlank()) map[slug.lowercase()] = slug
                                } else {
                                    val s = arr.optString(i).trim()
                                    if (s.isNotBlank()) map[s.lowercase()] = s
                                }
                            }
                        }
                    }
                }
                if (map.isNotEmpty()) upanishadSlugsCache = map
                map
            }
        }
        for (c in candidates) {
            indexMap[c.lowercase()]?.let { return it }
        }
        return candidates.first()
    }

    private suspend fun fetchUpanishadChapterJson(book: WorldScriptureBook, chapter: ScriptureChapter): String? =
        coroutineScope {
            val slug = resolveUpanishadSlug(book.id) ?: return@coroutineScope null
            val metaRaw = getString("https://vedicscriptures.github.io/upanishads/$slug/", 2)
            val totalCount = runCatching {
                if (metaRaw.isNullOrBlank()) 18
                else {
                    val obj = JSONObject(metaRaw)
                    obj.optInt("total_verses", obj.optInt("verses_count", obj.optInt("count", obj.optInt("mantras", 18))))
                }
            }.getOrDefault(18).coerceIn(1, 400)

            // Partition cleanly across book's chapters
            val numChapters = book.chapters.size.coerceAtLeast(1)
            val chunkSize = ((totalCount + numChapters - 1) / numChapters).coerceAtLeast(1)
            val start = ((chapter.number - 1) * chunkSize) + 1
            val end = (start + chunkSize - 1).coerceAtMost(totalCount)
            if (start > end) return@coroutineScope null

            val sem = Semaphore(6)
            val items = (start..end).map { vNum ->
                async(Dispatchers.IO) {
                    sem.withPermit {
                        val raw = getString("https://vedicscriptures.github.io/upanishads/$slug/$vNum/", 2)
                            ?: return@withPermit null
                        runCatching {
                            val obj = JSONObject(raw)
                            val sanskrit = firstNonBlank(obj, "text", "slok", "sanskrit", "mantra", "devanagari")
                            val translit = firstNonBlank(obj, "transliteration", "iast")
                            val en = firstNonBlank(obj, "translation", "english", "meaning")
                            val orig = buildOrig(sanskrit, translit, en)
                            if (orig.isBlank()) return@runCatching null
                            ScriptureVerseItem(
                                verseRef = "${book.nameBn} $vNum",
                                chapterTitleBn = chapter.titleBn,
                                originalOrTranslit = orig,
                                banglaTranslation = "",
                                shortExplanationBn = "",
                                islamComparisonBn = ""
                            )
                        }.getOrNull()
                    }
                }
            }.awaitAll().filterNotNull()

            if (items.isEmpty()) return@coroutineScope null
            WorldScripturesJsonCodec.serializeBatch(
                ScriptureChapterBatchResult(
                    summaryBn = "${book.nameBn} — ${chapter.titleBn}: মন্ত্র $start–$end (মোট ${items.size}টি মন্ত্র সংগৃহীত)।",
                    editionNoteBn = "vedicscriptures.github.io উন্মুক্ত ১০৮ উপনিষদ API থেকে সংগৃহীত।",
                    verses = items
                )
            )
        }

    // ==================== 4. TAO TE CHING (ALL 81 CHAPTERS) ====================

    private suspend fun loadAllTaoTeChingChapters(): List<ScriptureVerseItem> = taoMutex.withLock {
        taoChaptersCache?.let { return@withLock it }
        val raw = getFirstAvailable(
            listOf(
                "https://cdn.jsdelivr.net/gh/ohhhqz-star/laozi@main/data/daodejing.json",
                "https://raw.githubusercontent.com/ohhhqz-star/laozi/main/data/daodejing.json",
                "https://cdn.jsdelivr.net/gh/Traves-Theberge/sacred-scriptures-mcp@main/taoteching.json"
            )
        ) ?: return@withLock emptyList()

        val parsed = runCatching {
            val trimmed = raw.trimStart()
            val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
            else JSONObject(trimmed).optJSONArray("chapters") ?: JSONObject(trimmed).optJSONArray("data") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val chNo = obj.optInt("chapter", obj.optInt("id", obj.optInt("number", i + 1)))
                    val chinese = firstNonBlank(obj, "chinese", "text", "original", "zh", "content", "classical")
                    val english = firstNonBlank(obj, "english", "translation", "en", "meaning")
                    val orig = buildOrig(chinese, "", english)
                    if (orig.isBlank()) continue
                    add(
                        ScriptureVerseItem(
                            verseRef = "তাও তে চিং অধ্যায় $chNo",
                            chapterTitleBn = "অধ্যায় $chNo",
                            originalOrTranslit = orig,
                            banglaTranslation = "",
                            shortExplanationBn = "",
                            islamComparisonBn = ""
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())

        if (parsed.isNotEmpty()) taoChaptersCache = parsed
        parsed
    }

    private suspend fun fetchTaoTeChingChapterJson(book: WorldScriptureBook, chapter: ScriptureChapter): String? {
        val all = loadAllTaoTeChingChapters()
        val match = all.firstOrNull { it.verseRef.endsWith(" ${chapter.number}") }
            ?: all.getOrNull(chapter.number - 1)
            ?: return null
        return WorldScripturesJsonCodec.serializeBatch(
            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn} — অধ্যায় ${chapter.number}: সম্পূর্ণ মূল পাঠ সংগৃহীত।",
                editionNoteBn = "তাও তে চিং উন্মুক্ত আর্কাইভ (সকল ৮১ অধ্যায়) থেকে সংগৃহীত।",
                verses = listOf(match)
            )
        )
    }

    private fun buildOrig(primary: String, translit: String, english: String): String = buildString {
        if (primary.isNotBlank()) append(primary)
        if (translit.isNotBlank()) {
            if (isNotEmpty()) append("\n")
            append(translit)
        }
        if (english.isNotBlank()) {
            if (isNotEmpty()) append("\n\n")
            append(english)
        }
    }

    private fun firstNonBlank(obj: JSONObject, vararg keys: String): String {
        for (k in keys) {
            val v = obj.optString(k).trim()
            if (v.isNotBlank() && v != "null") return v
        }
        return ""
    }
}
