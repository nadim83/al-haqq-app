package com.example.data.hadith

import android.content.Context
import android.util.Log
import com.example.data.AlHaqqDao
import com.example.data.CachedResearchEntity
import com.example.data.search.BanglishSearchHelper
import com.example.data.search.NumberSearchHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "HadithOfflineStorage"
private const val ROOM_SAFE_MAX_BYTES = 700_000 // Stay well under Android SQLite 2MB CursorWindow limit

/**
 * File-backed offline storage for Hadith books to completely avoid Android SQLite's
 * 2MB CursorWindow crash (SQLiteBlobTooBigException) when storing or searching full
 * Sihah Sittah books (Bukhari/Muslim/Abu Dawud/Tirmidhi/Nasai/Ibn Majah).
 *
 * Layout inside context.filesDir/offline_hadith/<bookId>/:
 *   - sec_<sectionNumber>.json     : Full Arabic + Bengali JSON batch for that chapter
 *   - single_<hadithNumber>.json   : Cached single hadith from direct number search
 *   - index.txt                    : Lightweight "hadithNumber=sectionNumber" lookup table
 */
class HadithOfflineStorage(context: Context) {

    private val rootDir = File(context.applicationContext.filesDir, "offline_hadith").apply {
        if (!exists()) mkdirs()
    }

    // In-memory index cache per bookId: hadithNumber (normalized ASCII digits) -> sectionNumber
    private val indexCache = ConcurrentHashMap<String, MutableMap<String, Int>>()

    private fun bookDir(bookId: String): File {
        val dir = File(rootDir, bookId.replace(Regex("[^a-zA-Z0-9_-]"), ""))
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun sectionFile(bookId: String, sectionNumber: Int): File =
        File(bookDir(bookId), "sec_$sectionNumber.json")

    private fun singleFile(bookId: String, hadithNumber: Int): File =
        File(bookDir(bookId), "single_$hadithNumber.json")

    private fun indexFile(bookId: String): File =
        File(bookDir(bookId), "index.txt")

    private fun atomicWrite(target: File, content: String): Boolean {
        return try {
            target.parentFile?.let { if (!it.exists()) it.mkdirs() }
            val tmp = File(target.parentFile, "${target.name}.tmp")
            tmp.writeText(content, Charsets.UTF_8)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Failed writing ${target.name}: ${e.message}", e)
            false
        }
    }

    suspend fun saveSection(
        bookId: String,
        sectionNumber: Int,
        jsonPayload: String,
        dao: AlHaqqDao? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (jsonPayload.isBlank()) return@withContext false
        val savedToFile = atomicWrite(sectionFile(bookId, sectionNumber), jsonPayload)

        // Update numeric index so searching any hadith number offline is O(1) instant
        try {
            val batch = HadithJsonCodec.parseBatch(jsonPayload)
            if (batch.hadiths.isNotEmpty()) {
                val map = loadOrCreateIndex(bookId)
                var changed = false
                for (h in batch.hadiths) {
                    val norm = NumberSearchHelper.toAscii(h.hadithNumber).trim()
                    if (norm.isNotEmpty()) {
                        map[norm] = sectionNumber
                        changed = true
                    }
                    val firstInt = NumberSearchHelper.extractSingleNumber(norm)
                    if (firstInt != null) {
                        val key = firstInt.toString()
                        if (map[key] == null) {
                            map[key] = sectionNumber
                            changed = true
                        }
                    }
                }
                if (changed) {
                    persistIndex(bookId, map)
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Index update skipped for $bookId sec $sectionNumber: ${e.message}")
        }

        // Only mirror small sections into Room so CursorWindow never overflows
        if (dao != null && jsonPayload.toByteArray(Charsets.UTF_8).size <= ROOM_SAFE_MAX_BYTES) {
            runCatching {
                dao.putCachedResearch(CachedResearchEntity("HCDN_${bookId}_$sectionNumber", jsonPayload))
            }
        }
        savedToFile
    }

    suspend fun saveSingleHadith(
        bookId: String,
        hadithNumber: Int,
        jsonPayload: String,
        dao: AlHaqqDao? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (jsonPayload.isBlank() || hadithNumber <= 0) return@withContext false
        val saved = atomicWrite(singleFile(bookId, hadithNumber), jsonPayload)
        if (dao != null && jsonPayload.toByteArray(Charsets.UTF_8).size <= ROOM_SAFE_MAX_BYTES) {
            runCatching {
                dao.putCachedResearch(CachedResearchEntity("HNUM_${bookId}_$hadithNumber", jsonPayload))
            }
        }
        saved
    }

    suspend fun getSingleHadithJson(
        bookId: String,
        hadithNumber: Int,
        dao: AlHaqqDao? = null
    ): String? = withContext(Dispatchers.IO) {
        val f = singleFile(bookId, hadithNumber)
        if (f.exists() && f.length() > 30L) {
            runCatching { f.readText(Charsets.UTF_8) }.getOrNull()?.takeIf { it.isNotBlank() }?.let {
                return@withContext it
            }
        }
        if (dao != null) {
            runCatching { dao.getCachedResearch("HNUM_${bookId}_$hadithNumber") }
                .getOrNull()?.takeIf { it.isNotBlank() }?.let { return@withContext it }
            runCatching { dao.getCachedResearch("HSEARCH_${bookId}_$hadithNumber") }
                .getOrNull()?.takeIf { it.isNotBlank() }?.let { return@withContext it }
        }
        null
    }

    suspend fun getSectionJson(
        bookId: String,
        sectionNumber: Int,
        dao: AlHaqqDao? = null
    ): String? = withContext(Dispatchers.IO) {
        val f = sectionFile(bookId, sectionNumber)
        if (f.exists() && f.length() > 30L) {
            runCatching { f.readText(Charsets.UTF_8) }.getOrNull()?.takeIf { it.isNotBlank() }?.let {
                return@withContext it
            }
        }
        if (dao != null) {
            val fromRoom = runCatching { dao.getCachedResearch("HCDN_${bookId}_$sectionNumber") }.getOrNull()
            if (!fromRoom.isNullOrBlank()) {
                // Lazily migrate into safe file storage so future reads & index work reliably
                saveSection(bookId, sectionNumber, fromRoom, dao = null)
                return@withContext fromRoom
            }
        }
        null
    }

    fun hasSection(bookId: String, sectionNumber: Int): Boolean {
        val f = sectionFile(bookId, sectionNumber)
        return f.exists() && f.length() > 30L
    }

    suspend fun getDownloadedSectionKeys(dao: AlHaqqDao? = null): Set<String> = withContext(Dispatchers.IO) {
        val keys = HashSet<String>()
        rootDir.listFiles()?.forEach { dir ->
            if (!dir.isDirectory) return@forEach
            val bookId = dir.name
            dir.listFiles()?.forEach { f ->
                val name = f.name
                if (name.startsWith("sec_") && name.endsWith(".json") && f.length() > 30L) {
                    val secStr = name.removePrefix("sec_").removeSuffix(".json")
                    if (secStr.toIntOrNull() != null) {
                        keys.add("HCDN_${bookId}_$secStr")
                    }
                }
            }
        }
        if (dao != null) {
            runCatching { dao.getCachedKeysWithPrefix("HCDN_%") }
                .getOrNull()
                ?.forEach { keys.add(it) }
        }
        keys
    }

    suspend fun getDownloadedSectionCount(dao: AlHaqqDao? = null): Int =
        getDownloadedSectionKeys(dao).size

    /**
     * Exact, fast, CursorWindow-safe offline lookup by Hadith number.
     */
    suspend fun findHadithByNumberOffline(
        book: HadithBook,
        targetNum: Int,
        dao: AlHaqqDao? = null
    ): List<LibraryHadithItem> = withContext(Dispatchers.IO) {
        val bookId = book.id

        // 1) Direct cached single-hadith lookup (instant, works even if full book not downloaded)
        getSingleHadithJson(bookId, targetNum, dao)?.let { json ->
            val items = runCatching { HadithJsonCodec.parseBatch(json).hadiths }.getOrDefault(emptyList())
            val exact = items.filter { NumberSearchHelper.matchesNumber(it.hadithNumber, targetNum) }
            if (exact.isNotEmpty()) return@withContext exact
            if (items.isNotEmpty()) return@withContext items
        }

        // 2) O(1) lookup via persisted numeric index
        val checkedSections = HashSet<Int>()
        val indexedSec = loadOrCreateIndex(bookId)[targetNum.toString()]
        if (indexedSec != null) {
            checkedSections.add(indexedSec)
            searchSingleSectionForNumber(bookId, indexedSec, targetNum, dao)?.let { found ->
                if (found.isNotEmpty()) return@withContext found
            }
        }

        // 3) O(1) lookup via canonical Sihah Sittah section range index
        val canonicalSec = HadithSectionIndex.findSectionNumber(bookId, targetNum)
        if (canonicalSec != null && canonicalSec !in checkedSections) {
            checkedSections.add(canonicalSec)
            searchSingleSectionForNumber(bookId, canonicalSec, targetNum, dao)?.let { found ->
                if (found.isNotEmpty()) return@withContext found
            }
        }

        // 4) Stream through remaining downloaded section files ONE BY ONE (zero CursorWindow crash!)
        val dir = bookDir(bookId)
        val remainingFiles = dir.listFiles()
            ?.filter { it.name.startsWith("sec_") && it.name.endsWith(".json") && it.length() > 30L }
            ?.sortedBy { it.name.removePrefix("sec_").removeSuffix(".json").toIntOrNull() ?: Int.MAX_VALUE }
            .orEmpty()

        for (f in remainingFiles) {
            val secNo = f.name.removePrefix("sec_").removeSuffix(".json").toIntOrNull() ?: continue
            if (secNo in checkedSections) continue
            checkedSections.add(secNo)
            val found = runCatching {
                val parsed = HadithJsonCodec.parseBatch(f.readText(Charsets.UTF_8))
                parsed.hadiths.filter { NumberSearchHelper.matchesNumber(it.hadithNumber, targetNum) }
            }.getOrDefault(emptyList())
            if (found.isNotEmpty()) {
                // Save to index for instant future lookups
                val map = loadOrCreateIndex(bookId)
                map[targetNum.toString()] = secNo
                persistIndex(bookId, map)
                return@withContext found
            }
        }

        // 5) Check any remaining Room keys ONE BY ONE (safe from CursorWindow overflow!)
        if (dao != null) {
            val roomKeys = runCatching {
                dao.getCachedKeysWithPrefix("HCDN_${bookId}_%") +
                    dao.getCachedKeysWithPrefix("HLIB_${bookId}_%") +
                    dao.getCachedKeysWithPrefix("HSEARCH_${bookId}_%")
            }.getOrDefault(emptyList())

            for (key in roomKeys) {
                val secSuffix = if (key.startsWith("HCDN_${bookId}_")) {
                    key.removePrefix("HCDN_${bookId}_").toIntOrNull()
                } else null
                if (secSuffix != null && secSuffix in checkedSections) continue

                val payload = runCatching { dao.getCachedResearch(key) }.getOrNull() ?: continue
                val found = runCatching {
                    HadithJsonCodec.parseBatch(payload).hadiths
                        .filter { NumberSearchHelper.matchesNumber(it.hadithNumber, targetNum) }
                }.getOrDefault(emptyList())
                if (found.isNotEmpty()) {
                    if (secSuffix != null) {
                        saveSection(bookId, secSuffix, payload, dao = null)
                    }
                    return@withContext found
                }
            }
        }

        // 6) Authentic preloaded classic hadiths fallback (Bukhari 1,2,3,8,10,5027, Muslim 1,1907, Tirmidhi 1956)
        HadithOfflinePreloadData.findHadith(bookId, targetNum)?.let { preloaded ->
            return@withContext listOf(preloaded)
        }

        emptyList()
    }

    /**
     * Streaming, CursorWindow-safe offline keyword search across all downloaded sections of a book.
     */
    suspend fun searchHadithsByKeywordOffline(
        book: HadithBook,
        query: String,
        dao: AlHaqqDao? = null,
        maxResults: Int = 60
    ): List<LibraryHadithItem> = withContext(Dispatchers.IO) {
        val bookId = book.id
        val terms = BanglishSearchHelper.expandSearchTerms(query)
        val results = ArrayList<LibraryHadithItem>(minOf(maxResults, 32))
        val seenNumbers = HashSet<String>()
        val checkedSecs = HashSet<Int>()

        val dir = bookDir(bookId)
        val secFiles = dir.listFiles()
            ?.filter { it.name.startsWith("sec_") && it.name.endsWith(".json") && it.length() > 30L }
            ?.sortedBy { it.name.removePrefix("sec_").removeSuffix(".json").toIntOrNull() ?: Int.MAX_VALUE }
            .orEmpty()

        for (f in secFiles) {
            val secNo = f.name.removePrefix("sec_").removeSuffix(".json").toIntOrNull()
            if (secNo != null) checkedSecs.add(secNo)
            val matches = runCatching {
                val parsed = HadithJsonCodec.parseBatch(f.readText(Charsets.UTF_8))
                parsed.hadiths.filter { h ->
                    BanglishSearchHelper.matches(
                        "${h.hadithNumber} ${h.chapterTitleBn} ${h.narratorBn} ${h.banglaTranslation}",
                        terms
                    )
                }
            }.getOrDefault(emptyList())
            for (h in matches) {
                if (seenNumbers.add(h.hadithNumber)) {
                    results.add(h)
                    if (results.size >= maxResults) return@withContext results
                }
            }
        }

        if (dao != null && results.size < maxResults) {
            val roomKeys = runCatching {
                dao.getCachedKeysWithPrefix("HCDN_${bookId}_%") +
                    dao.getCachedKeysWithPrefix("HLIB_${bookId}_%") +
                    dao.getCachedKeysWithPrefix("HSEARCH_${bookId}_%")
            }.getOrDefault(emptyList())

            for (key in roomKeys) {
                val secSuffix = if (key.startsWith("HCDN_${bookId}_")) {
                    key.removePrefix("HCDN_${bookId}_").toIntOrNull()
                } else null
                if (secSuffix != null && secSuffix in checkedSecs) continue

                val payload = runCatching { dao.getCachedResearch(key) }.getOrNull() ?: continue
                val matches = runCatching {
                    HadithJsonCodec.parseBatch(payload).hadiths.filter { h ->
                        BanglishSearchHelper.matches(
                            "${h.hadithNumber} ${h.chapterTitleBn} ${h.narratorBn} ${h.banglaTranslation}",
                            terms
                        )
                    }
                }.getOrDefault(emptyList())
                for (h in matches) {
                    if (seenNumbers.add(h.hadithNumber)) {
                        results.add(h)
                        if (results.size >= maxResults) return@withContext results
                    }
                }
            }
        }

        results
    }

    private suspend fun searchSingleSectionForNumber(
        bookId: String,
        secNo: Int,
        targetNum: Int,
        dao: AlHaqqDao?
    ): List<LibraryHadithItem>? {
        val json = getSectionJson(bookId, secNo, dao) ?: return null
        return runCatching {
            val batch = HadithJsonCodec.parseBatch(json)
            batch.hadiths.filter { NumberSearchHelper.matchesNumber(it.hadithNumber, targetNum) }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun loadOrCreateIndex(bookId: String): MutableMap<String, Int> {
        indexCache[bookId]?.let { return it }
        val map = HashMap<String, Int>(2048)
        val f = indexFile(bookId)
        if (f.exists() && f.length() > 0L) {
            runCatching {
                f.forEachLine(Charsets.UTF_8) { line ->
                    val eq = line.indexOf('=')
                    if (eq > 0 && eq < line.length - 1) {
                        val k = line.substring(0, eq)
                        val v = line.substring(eq + 1).toIntOrNull()
                        if (v != null) map[k] = v
                    }
                }
            }
        }
        indexCache[bookId] = map
        return map
    }

    private fun persistIndex(bookId: String, map: Map<String, Int>) {
        val sb = StringBuilder(map.size * 10)
        for ((k, v) in map) {
            sb.append(k).append('=').append(v).append('\n')
        }
        atomicWrite(indexFile(bookId), sb.toString())
    }
}
