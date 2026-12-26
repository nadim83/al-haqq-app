package com.example.data.quran

import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "QuranApiRepository"
private const val BASE_URL = "https://api.alquran.cloud/v1"

@Immutable
data class SurahMeta(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val ayahCount: Int,
    val revelationType: String // Meccan / Medinan
) {
    val revelationBn: String
        get() = if (revelationType.equals("Meccan", ignoreCase = true)) "মাক্কী" else "মাদানী"
}

@Immutable
data class QuranReciter(
    val id: String,
    val nameBn: String,
    val styleBn: String,
    val fallbackBitrate: Int = 128
)

val QURAN_RECITERS: List<QuranReciter> = listOf(
    QuranReciter("ar.alafasy", "মিশারী রাশিদ আল-আফাসী", "সুললিত মুরাত্তাল", 128),
    QuranReciter("ar.abdurrahmaansudais", "আবদুর রহমান আস-সুদাইস", "মসজিদুল হারাম (মক্কা)", 192),
    QuranReciter("ar.husary", "মাহমুদ খলিল আল-হুসারী", "তাজবীদসহ ধীরপাঠ", 128),
    QuranReciter("ar.abdulbasitmurattal", "আব্দুল বাসিত আব্দুস সামাদ", "ক্লাসিক মুরাত্তাল", 192),
    QuranReciter("ar.mahermuaiqly", "মাহের আল-মুয়াইকলি", "মসজিদুল হারাম (মক্কা)", 128),
    QuranReciter("ar.shaatree", "আবু বকর আশ-শাতরী", "হৃদয়স্পর্শী মুরাত্তাল", 128),
    QuranReciter("ar.minshawi", "মুহাম্মদ সিদ্দীক আল-মিনশাভী", "গভীর আবেগঘন পাঠ", 128)
)

@Immutable
data class QuranReaderAyah(
    val numberInSurah: Int,
    val surahNumber: Int,
    val surahNameBn: String,
    val arabicText: String,
    val banglaText: String,
    val audioUrl: String,
    val globalNumber: Int = 0
)

object QuranApiCodec {
    fun parseSurahList(jsonStr: String): List<SurahMeta> {
        return try {
            val arr = JSONObject(jsonStr).optJSONArray("data") ?: return emptyList()
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                SurahMeta(
                    number = obj.optInt("number", i + 1),
                    nameArabic = obj.optString("name"),
                    nameEnglish = obj.optString("englishName"),
                    meaningEnglish = obj.optString("englishNameTranslation"),
                    ayahCount = obj.optInt("numberOfAyahs", 0),
                    revelationType = obj.optString("revelationType", "Meccan")
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "parseSurahList failed: ${e.message}")
            emptyList()
        }
    }

    fun parseSurahAyahs(jsonStr: String, surahNameBn: String): List<QuranReaderAyah> {
        return try {
            val dataArr = JSONObject(jsonStr).optJSONArray("data") ?: return emptyList()
            if (dataArr.length() < 2) return emptyList()
            val arEd = dataArr.optJSONObject(0) ?: return emptyList()
            val bnEd = dataArr.optJSONObject(1) ?: return emptyList()
            val auEd = if (dataArr.length() >= 3) dataArr.optJSONObject(2) else null

            val surahNo = arEd.optInt("number", 1)
            val arAyahs = arEd.optJSONArray("ayahs") ?: JSONArray()
            val bnAyahs = bnEd.optJSONArray("ayahs") ?: JSONArray()
            val auAyahs = auEd?.optJSONArray("ayahs") ?: JSONArray()

            val count = minOf(arAyahs.length(), bnAyahs.length())
            (0 until count).mapNotNull { i ->
                val ar = arAyahs.optJSONObject(i) ?: return@mapNotNull null
                val bn = bnAyahs.optJSONObject(i) ?: return@mapNotNull null
                val au = if (i < auAyahs.length()) auAyahs.optJSONObject(i) else null
                QuranReaderAyah(
                    numberInSurah = ar.optInt("numberInSurah", i + 1),
                    surahNumber = surahNo,
                    surahNameBn = surahNameBn,
                    arabicText = ar.optString("text").trim(),
                    banglaText = bn.optString("text").trim(),
                    audioUrl = au?.optString("audio")?.trim().orEmpty(),
                    globalNumber = ar.optInt("number", 0)
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "parseSurahAyahs failed: ${e.message}")
            emptyList()
        }
    }

    fun parseAudioEditionUrls(jsonStr: String): Map<Int, String> {
        return try {
            val ayahs = JSONObject(jsonStr)
                .optJSONObject("data")
                ?.optJSONArray("ayahs") ?: return emptyMap()
            val map = LinkedHashMap<Int, String>(ayahs.length())
            for (i in 0 until ayahs.length()) {
                val obj = ayahs.optJSONObject(i) ?: continue
                val numInSurah = obj.optInt("numberInSurah", i + 1)
                val url = obj.optString("audio").trim()
                if (url.isNotBlank()) {
                    map[numInSurah] = url
                }
            }
            map
        } catch (e: Exception) {
            Log.w(TAG, "parseAudioEditionUrls failed: ${e.message}")
            emptyMap()
        }
    }

    fun buildFallbackAyahAudioUrl(reciter: QuranReciter, globalNumber: Int): String {
        if (globalNumber <= 0) return ""
        return "https://cdn.islamic.network/quran/audio/${reciter.fallbackBitrate}/${reciter.id}/$globalNumber.mp3"
    }
}

class QuranApiRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun fetchString(url: String): String? {
        return try {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()?.takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Quran API failed for $url: ${e.message}")
            null
        }
    }

    suspend fun fetchAllSurahsJson(): String? = withContext(Dispatchers.IO) {
        fetchString("$BASE_URL/surah")
    }

    suspend fun fetchSurahWithTranslationAndAudioJson(surahNumber: Int): String? = withContext(Dispatchers.IO) {
        fetchString("$BASE_URL/surah/$surahNumber/editions/quran-uthmani,bn.bengali,ar.alafasy")
    }

    suspend fun fetchSurahAudioEditionJson(surahNumber: Int, editionId: String): String? = withContext(Dispatchers.IO) {
        fetchString("$BASE_URL/surah/$surahNumber/$editionId")
    }
}

val SURAH_NAMES_BN: List<String> = listOf(
    "আল-ফাতিহা", "আল-বাকারা", "আলে ইমরান", "আন-নিসা", "আল-মায়িদাহ", "আল-আনআম", "আল-আরাফ",
    "আল-আনফাল", "আত-তাওবাহ", "ইউনুস", "হুদ", "ইউসুফ", "আর-রাদ", "ইবরাহীম", "আল-হিজর",
    "আন-নাহল", "আল-ইসরা", "আল-কাহফ", "মারইয়াম", "ত্বা-হা", "আল-আম্বিয়া", "আল-হজ্জ",
    "আল-মুমিনূন", "আন-নূর", "আল-ফুরকান", "আশ-শুআরা", "আন-নামল", "আল-কাসাস", "আল-আনকাবূত",
    "আর-রূম", "লুকমান", "আস-সাজদাহ", "আল-আহযাব", "সাবা", "ফাতির", "ইয়াসীন", "আস-সাফফাত",
    "সোয়াদ", "আয-যুমার", "গাফির", "ফুসসিলাত", "আশ-শূরা", "আয-যুখরুফ", "আদ-দুখান", "আল-জাসিয়াহ",
    "আল-আহকাফ", "মুহাম্মদ", "আল-ফাতহ", "আল-হুজুরাত", "ক্বাফ", "আয-যারিয়াত", "আত-তূর",
    "আন-নাজম", "আল-কামার", "আর-রহমান", "আল-ওয়াকিয়াহ", "আল-হাদীদ", "আল-মুজাদালাহ",
    "আল-হাশর", "আল-মুমতাহিনাহ", "আস-সাফ", "আল-জুমুআহ", "আল-মুনাফিকূন", "আত-তাগাবুন",
    "আত-তালাক", "আত-তাহরীম", "আল-মুলক", "আল-কলম", "আল-হাক্কাহ", "আল-মাআরিজ", "নূহ",
    "আল-জ্বিন", "আল-মুযযাম্মিল", "আল-মুদ্দাসসির", "আল-কিয়ামাহ", "আল-ইনসান", "আল-মুরসালাত",
    "আন-নাবা", "আন-নাযিয়াত", "আবাসা", "আত-তাকভীর", "আল-ইনফিতার", "আল-মুতাফফিফীন",
    "আল-ইনশিকাক", "আল-বুরূজ", "আত-তারিক", "আল-আ'লা", "আল-গাশিয়াহ", "আল-ফাজর", "আল-বালাদ",
    "আশ-শামস", "আল-লাইল", "আদ-দুহা", "আল-ইনশিরাহ", "আত-তীন", "আল-আলাক", "আল-কদর",
    "আল-বাইয়্যিনাহ", "আয-যিলযাল", "আল-আদিয়াত", "আল-কারিআহ", "আত-তাকাসুর", "আল-আসর",
    "আল-হুমাযাহ", "আল-ফীল", "কুরাইশ", "আল-মাউন", "আল-কাওসার", "আল-কাফিরূন", "আন-নাসর",
    "আল-লাহাব", "আল-ইখলাস", "আল-ফালাক", "আন-নাস"
)

fun surahNameBn(number: Int): String = SURAH_NAMES_BN.getOrElse(number - 1) { "সূরা $number" }
