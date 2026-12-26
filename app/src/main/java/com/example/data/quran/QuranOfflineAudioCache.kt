package com.example.data.quran

import android.content.Context
import android.util.Log
import com.example.data.AlHaqqDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

private const val TAG = "QuranOfflineAudioCache"
private const val AUDIO_DIR_NAME = "quran_audio"
private const val MIN_VALID_MP3_BYTES = 1024L

object QuranOfflineAudioCache {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun reciterSurahDir(context: Context, reciterId: String, surahNumber: Int): File {
        val safeReciter = reciterId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(
            File(File(context.applicationContext.filesDir, AUDIO_DIR_NAME), safeReciter),
            surahNumber.toString()
        )
    }

    fun getCachedAyahAudioFile(
        context: Context,
        reciterId: String,
        surahNumber: Int,
        ayahNumberInSurah: Int
    ): File? {
        val file = File(reciterSurahDir(context, reciterId, surahNumber), "$ayahNumberInSurah.mp3")
        return if (file.exists() && file.length() >= MIN_VALID_MP3_BYTES) file else null
    }

    /**
     * Checks any locally cached reciter MP3 for an ayah so offline playback still plays real
     * Qari Tilawat even if the user switched reciters offline.
     */
    fun getBestCachedAyahAudioFile(
        context: Context,
        preferredReciterId: String,
        surahNumber: Int,
        ayahNumberInSurah: Int
    ): File? {
        getCachedAyahAudioFile(context, preferredReciterId, surahNumber, ayahNumberInSurah)?.let {
            return it
        }
        val root = File(context.applicationContext.filesDir, AUDIO_DIR_NAME)
        val reciterDirs = root.listFiles()?.filter { it.isDirectory }.orEmpty()
        for (reciterDir in reciterDirs) {
            val candidate = File(File(reciterDir, surahNumber.toString()), "$ayahNumberInSurah.mp3")
            if (candidate.exists() && candidate.length() >= MIN_VALID_MP3_BYTES) {
                return candidate
            }
        }
        return null
    }

    fun countCachedAyahsForSurah(
        context: Context,
        reciterId: String,
        surahNumber: Int,
        totalAyahs: Int
    ): Int {
        if (totalAyahs <= 0) return 0
        val dir = reciterSurahDir(context, reciterId, surahNumber)
        if (!dir.exists()) return 0
        return (1..totalAyahs).count { ayahNo ->
            val f = File(dir, "$ayahNo.mp3")
            f.exists() && f.length() >= MIN_VALID_MP3_BYTES
        }
    }

    suspend fun ensureAyahAudioCached(
        context: Context,
        reciterId: String,
        surahNumber: Int,
        ayahNumberInSurah: Int,
        audioUrl: String
    ): File? = withContext(Dispatchers.IO) {
        getCachedAyahAudioFile(context, reciterId, surahNumber, ayahNumberInSurah)?.let { existing ->
            return@withContext existing
        }
        if (audioUrl.isBlank()) return@withContext null

        val dir = reciterSurahDir(context, reciterId, surahNumber).apply {
            if (!exists()) mkdirs()
        }
        val finalFile = File(dir, "$ayahNumberInSurah.mp3")
        val tmpFile = File(dir, "$ayahNumberInSurah.mp3.tmp")

        try {
            val req = Request.Builder().url(audioUrl).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    Log.w(TAG, "MP3 HTTP ${resp.code} for $audioUrl")
                    return@withContext null
                }
                val bytes = resp.body?.bytes() ?: return@withContext null
                if (bytes.size < MIN_VALID_MP3_BYTES) return@withContext null
                tmpFile.writeBytes(bytes)
                if (finalFile.exists()) finalFile.delete()
                if (tmpFile.renameTo(finalFile)) {
                    finalFile
                } else {
                    finalFile.writeBytes(bytes)
                    tmpFile.delete()
                    finalFile
                }
            }
        } catch (e: CancellationException) {
            tmpFile.delete()
            throw e
        } catch (e: Exception) {
            tmpFile.delete()
            Log.w(TAG, "Failed downloading ayah MP3 $surahNumber:$ayahNumberInSurah: ${e.message}")
            null
        }
    }

    /**
     * Downloads real Qari Tilawat MP3s for an entire list of Ayahs in fast parallel batches of 8.
     */
    suspend fun preCacheSurahAyahs(
        context: Context,
        reciter: QuranReciter,
        ayahs: List<QuranReaderAyah>,
        audioMap: Map<Int, String> = emptyMap(),
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Int = withContext(Dispatchers.IO) {
        if (ayahs.isEmpty()) return@withContext 0
        val total = ayahs.size
        var doneCount = countCachedAyahsForSurah(context, reciter.id, ayahs.first().surahNumber, total)
        withContext(Dispatchers.Main) { onProgress(doneCount, total) }

        val missing = ayahs.filter { ayah ->
            getCachedAyahAudioFile(context, reciter.id, ayah.surahNumber, ayah.numberInSurah) == null
        }
        if (missing.isEmpty()) return@withContext doneCount

        for (batch in missing.chunked(8)) {
            val results = coroutineScope {
                batch.map { ayah ->
                    async(Dispatchers.IO) {
                        val url = audioMap[ayah.numberInSurah]?.takeIf { it.isNotBlank() }
                            ?: if (reciter.id == "ar.alafasy" && ayah.audioUrl.isNotBlank()) {
                                ayah.audioUrl
                            } else {
                                QuranApiCodec.buildFallbackAyahAudioUrl(reciter, ayah.globalNumber)
                            }
                        ensureAyahAudioCached(
                            context = context,
                            reciterId = reciter.id,
                            surahNumber = ayah.surahNumber,
                            ayahNumberInSurah = ayah.numberInSurah,
                            audioUrl = url
                        ) != null
                    }
                }.awaitAll()
            }
            doneCount += results.count { it }
            withContext(Dispatchers.Main) { onProgress(doneCount.coerceAtMost(total), total) }
        }
        doneCount
    }

    /**
     * Convenience helper for background/startup sync: reads Surah JSON from Room DAO
     * and caches all Mishary Alafasy Ayah MP3s for that Surah.
     */
    suspend fun preCacheSurahFromDao(
        context: Context,
        dao: AlHaqqDao,
        surahNumber: Int,
        reciter: QuranReciter = QURAN_RECITERS.first()
    ): Int {
        val raw = dao.getCachedResearch("QURAN_SURAH_$surahNumber") ?: return 0
        val ayahs = QuranApiCodec.parseSurahAyahs(raw, surahNameBn(surahNumber))
        if (ayahs.isEmpty()) return 0
        return preCacheSurahAyahs(context, reciter, ayahs)
    }
}
