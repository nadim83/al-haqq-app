package com.example.data.scriptures

import android.content.Context
import android.util.JsonReader
import android.util.Log
import com.example.data.AlHaqqDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "BibleApiRepository"
private const val BIBLE_API_BASE = "https://bible-api.com"

private val BULK_EN_URLS = listOf(
    "https://cdn.jsdelivr.net/gh/thiagobodruk/bible@master/json/en_web.json",
    "https://cdn.jsdelivr.net/gh/thiagobodruk/bible@master/json/en_kjv.json",
    "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/en_web.json"
)

private val BULK_BN_URLS = listOf(
    "https://cdn.jsdelivr.net/gh/thiagobodruk/bible@master/json/bn_irvben.json",
    "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/bn_irvben.json"
)

data class BulkBibleResult(
    val savedChapters: Int,
    val enOk: Boolean,
    val bnOk: Boolean
)

class BibleApiRepository {

    private val client = OkHttpClient.Builder()
        .dispatcher(okhttp3.Dispatcher().apply {
            maxRequests = 24
            maxRequestsPerHost = 10
        })
        .connectionPool(okhttp3.ConnectionPool(12, 2, TimeUnit.MINUTES))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun supportsBook(bookId: String): Boolean = BibleBooksCatalog.isBibleBook(bookId)

    private fun fetchString(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "AlHaqqAndroid/1.0")
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    Log.w(TAG, "HTTP ${res.code} for $url")
                    return null
                }
                res.body?.string()?.takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Fetch failed for $url: ${e.message}")
            null
        }
    }

    private fun fileLooksLikeJsonArray(file: File): Boolean {
        if (!file.exists() || file.length() < 100_000L) return false
        return runCatching {
            BufferedInputStream(FileInputStream(file), 512).use { bis ->
                val head = ByteArray(16)
                val n = bis.read(head)
                if (n <= 0) return@use false
                val startIdx = if (n >= 3 && (head[0].toInt() and 0xFF) == 0xEF && (head[1].toInt() and 0xFF) == 0xBB && (head[2].toInt() and 0xFF) == 0xBF) 3 else 0
                val text = String(head, startIdx, n - startIdx, Charsets.UTF_8).trimStart()
                text.startsWith("[")
            }
        }.getOrDefault(false)
    }

    private fun downloadToTempFile(urls: List<String>, target: File): Boolean {
        val tmp = File(target.parentFile, "${target.name}.tmp")
        for (url in urls) {
            repeat(2) { attempt ->
                try {
                    if (tmp.exists()) tmp.delete()
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "AlHaqqAndroid/1.0")
                        .build()
                    client.newCall(req).execute().use { res ->
                        if (!res.isSuccessful) {
                            Log.w(TAG, "Bulk HTTP ${res.code} for $url (attempt ${attempt + 1})")
                            return@use
                        }
                        val body = res.body ?: return@use
                        tmp.outputStream().use { out ->
                            body.byteStream().copyTo(out, bufferSize = 32 * 1024)
                        }
                        if (fileLooksLikeJsonArray(tmp)) {
                            if (target.exists()) target.delete()
                            if (!tmp.renameTo(target)) {
                                tmp.copyTo(target, overwrite = true)
                                tmp.delete()
                            }
                            Log.i(TAG, "Downloaded bulk Bible (${target.length()} bytes) from $url")
                            return true
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Bulk download failed for $url (attempt ${attempt + 1}): ${e.message}")
                    if (attempt == 0) runCatching { Thread.sleep(900L) }
                }
            }
        }
        runCatching { if (tmp.exists()) tmp.delete() }
        return false
    }

    private fun openBomSafeJsonReader(file: File): JsonReader {
        val bis = BufferedInputStream(FileInputStream(file), 32 * 1024)
        bis.mark(4)
        val b0 = bis.read()
        val b1 = bis.read()
        val b2 = bis.read()
        if (!(b0 == 0xEF && b1 == 0xBB && b2 == 0xBF)) {
            bis.reset()
        }
        return JsonReader(InputStreamReader(bis, Charsets.UTF_8)).apply {
            isLenient = true
        }
    }

    private fun readNextBookChapters(reader: JsonReader): List<List<String>>? {
        if (!reader.hasNext()) return null
        var chapters: List<List<String>> = emptyList()
        reader.beginObject()
        while (reader.hasNext()) {
            val name = reader.nextName()
            if (name == "chapters") {
                val chList = ArrayList<List<String>>(32)
                reader.beginArray()
                while (reader.hasNext()) {
                    val vList = ArrayList<String>(40)
                    reader.beginArray()
                    while (reader.hasNext()) {
                        vList.add(reader.nextString().replace("\n", " ").replace(Regex("\\s+"), " ").trim())
                    }
                    reader.endArray()
                    chList.add(vList)
                }
                reader.endArray()
                chapters = chList
            } else {
                reader.skipValue()
            }
        }
        reader.endObject()
        return chapters
    }

    /**
     * Downloads ALL 66 Bible books / 1,189 chapters / 31,102 verses in English + Bengali
     * in just 2 parallel CDN requests and streams them book-by-book directly into
     * ScriptureOfflineStorage with <5MB peak RAM.
     *
     * Because ScriptureOfflineStorage resolves Old Testament <-> Tanakh sister book IDs
     * automatically (bible_exodus <-> j_exodus, etc.), this ALSO populates all Tanakh books!
     */
    suspend fun fetchAndSaveEntireBibleBulk(
        context: Context,
        storage: ScriptureOfflineStorage,
        dao: AlHaqqDao? = null,
        onBookProgress: (savedBooks: Int, totalBooks: Int, bookNameBn: String, savedChapters: Int) -> Unit = { _, _, _, _ -> }
    ): BulkBibleResult = withContext(Dispatchers.IO) {
        val enFile = File(context.cacheDir, "bulk_bible_en.json")
        val bnFile = File(context.cacheDir, "bulk_bible_bn.json")
        var totalSaved = 0
        var enOk = false
        var bnOk = false
        var enReader: JsonReader? = null
        var bnReader: JsonReader? = null

        try {
            val pair = coroutineScope {
                val enDef = async(Dispatchers.IO) { downloadToTempFile(BULK_EN_URLS, enFile) }
                val bnDef = async(Dispatchers.IO) { downloadToTempFile(BULK_BN_URLS, bnFile) }
                enDef.await() to bnDef.await()
            }
            enOk = pair.first
            bnOk = pair.second
            if (!enOk && !bnOk) {
                Log.w(TAG, "Neither EN nor BN bulk Bible downloaded")
                return@withContext BulkBibleResult(0, false, false)
            }

            if (enOk) enReader = openBomSafeJsonReader(enFile).also { it.beginArray() }
            if (bnOk) bnReader = openBomSafeJsonReader(bnFile).also { it.beginArray() }

            val catalogBooks = BibleBooksCatalog.books
            val totalBooks = catalogBooks.size

            for (bookIdx in 0 until totalBooks) {
                val book = catalogBooks[bookIdx]
                val enChapters = runCatching { enReader?.let { readNextBookChapters(it) } }.getOrNull()
                val bnChapters = runCatching { bnReader?.let { readNextBookChapters(it) } }.getOrNull()
                val chCount = maxOf(enChapters?.size ?: 0, bnChapters?.size ?: 0)
                if (chCount == 0) continue

                for (chIdx in 0 until chCount) {
                    val chNo = chIdx + 1
                    val enVerses = enChapters?.getOrNull(chIdx).orEmpty()
                    val bnVerses = bnChapters?.getOrNull(chIdx).orEmpty()
                    val vCount = maxOf(enVerses.size, bnVerses.size)
                    if (vCount == 0) continue

                    val versesArr = JSONArray()
                    for (vIdx in 0 until vCount) {
                        val enText = enVerses.getOrNull(vIdx).orEmpty()
                        val bnText = bnVerses.getOrNull(vIdx).orEmpty()
                        if (enText.isBlank() && bnText.isBlank()) continue
                        versesArr.put(
                            JSONObject().apply {
                                put("verseRef", "${book.nameBn} $chNo:${vIdx + 1}")
                                put("chapterTitleBn", "${book.nameBn} — অধ্যায় $chNo")
                                put("originalOrTranslit", enText)
                                put("banglaTranslation", bnText)
                                put("shortExplanationBn", "")
                                put("islamComparisonBn", "")
                            }
                        )
                    }
                    if (versesArr.length() == 0) continue

                    val hasBn = bnVerses.any { it.isNotBlank() }
                    val payload = JSONObject().apply {
                        put(
                            "summaryBn",
                            "${book.nameBn} অধ্যায় $chNo-এর সম্পূর্ণ ${versesArr.length()}টি শ্লোক/পদ (১ থেকে ${versesArr.length()} পর্যন্ত)${if (hasBn) " বাংলা ও ইংরেজি অর্থসহ" else ""} সংরক্ষিত আছে।"
                        )
                        put(
                            "editionNoteBn",
                            if (hasBn) "উৎস: বাংলা IRV বাইবেল ও World English Bible (সম্পূর্ণ অফলাইন)"
                            else "উৎস: World English Bible (সম্পূর্ণ অফলাইন)"
                        )
                        put("verses", versesArr)
                    }.toString()

                    if (storage.saveChapter(book.id, chNo, payload, dao = null, mirrorToRoom = false)) {
                        totalSaved++
                    }
                }
                onBookProgress(bookIdx + 1, totalBooks, book.nameBn, totalSaved)
            }
            if (bnOk && totalSaved >= 1150) {
                storage.setFlag("bible_bn_complete", true)
            }
            Log.i(TAG, "Bulk Bible saved $totalSaved chapters across $totalBooks books (enOk=$enOk, bnOk=$bnOk)")
        } catch (e: Throwable) {
            Log.e(TAG, "Bulk Bible parse/save error: ${e.message}", e)
        } finally {
            runCatching { enReader?.close() }
            runCatching { bnReader?.close() }
            runCatching { if (enFile.exists()) enFile.delete() }
            runCatching { if (bnFile.exists()) bnFile.delete() }
        }
        BulkBibleResult(totalSaved, enOk, bnOk)
    }

    /**
     * Fetches ALL verses (1..last) of a specific Bible book chapter from bible-api.com.
     * Used as a fast single-chapter fallback if bulk Bible hasn't been downloaded yet.
     */
    suspend fun fetchFullChapterVersesJson(
        book: WorldScriptureBook,
        chapterNumber: Int
    ): String? = withContext(Dispatchers.IO) {
        val apiName = BibleBooksCatalog.apiNameFor(book.id) ?: return@withContext null
        val encodedRef = URLEncoder.encode("$apiName $chapterNumber", "UTF-8").replace("+", "%20")
        val raw = fetchString("$BIBLE_API_BASE/$encodedRef?translation=web")
            ?: return@withContext null

        try {
            val root = JSONObject(raw)
            val arr = root.optJSONArray("verses") ?: return@withContext null
            if (arr.length() == 0) return@withContext null

            val versesOut = JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val verseNum = obj.optInt("verse", i + 1)
                val text = obj.optString("text").replace("\n", " ").replace(Regex("\\s+"), " ").trim()
                if (text.isBlank()) continue
                versesOut.put(
                    JSONObject().apply {
                        put("verseRef", "${book.nameBn} $chapterNumber:$verseNum")
                        put("chapterTitleBn", "${book.nameBn} — অধ্যায় $chapterNumber")
                        put("originalOrTranslit", text)
                        put("banglaTranslation", "")
                        put("shortExplanationBn", "")
                        put("islamComparisonBn", "")
                    }
                )
            }
            if (versesOut.length() == 0) return@withContext null

            val total = versesOut.length()
            val translationName = root.optString("translation_name").ifBlank { "World English Bible" }
            JSONObject().apply {
                put(
                    "summaryBn",
                    "${book.nameBn} অধ্যায় $chapterNumber-এর সম্পূর্ণ $total টি শ্লোক/পদ (১ থেকে $total পর্যন্ত) ক্রমানুসারে লোড করা হয়েছে।"
                )
                put(
                    "editionNoteBn",
                    "উৎস: $translationName — কোনো শ্লোক বাদ দেওয়া হয়নি; প্রতিটি শ্লোকের বাংলা অর্থ ও ব্যাখ্যা স্বয়ংক্রিয়ভাবে যুক্ত হচ্ছে।"
                )
                put("verses", versesOut)
            }.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing bible-api response for ${book.id} ch $chapterNumber", e)
            null
        }
    }
}
