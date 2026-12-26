package com.example.data.topics

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class QuranAyahEntry(
    val surahNameBn: String,
    val surahNumber: Int,
    val ayahNumber: String,
    val arabicText: String,
    val banglaTranslation: String,
    val relevanceNote: String
)

@Immutable
data class TopicAyahListResult(
    val mentionCountSummary: String,
    val overviewBn: String,
    val ayahs: List<QuranAyahEntry>
)

@Immutable
data class HadithEntry(
    val bookNameBn: String,
    val referenceNumber: String,
    val narratorBn: String,
    val arabicText: String,
    val banglaTranslation: String,
    val gradingBn: String,
    val contextNote: String
)

@Immutable
data class TopicHadithListResult(
    val totalSummaryBn: String,
    val hadiths: List<HadithEntry>
)

@Immutable
data class ReligionStatEntry(
    val religionNameBn: String,
    val mentionCountSummary: String,
    val keyBooksBn: String
)

@Immutable
data class ReligionReferenceEntry(
    val religionNameBn: String,
    val bookNameBn: String,
    val chapterVerseShloka: String,
    val pageOrEditionNote: String,
    val originalOrTranslit: String,
    val banglaMeaning: String,
    val explanationBn: String
)

@Immutable
data class TopicOtherReligionsResult(
    val crossReligionSummaryBn: String,
    val pageNoteBn: String,
    val stats: List<ReligionStatEntry>,
    val references: List<ReligionReferenceEntry>
)

object ResearchJsonCodec {
    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else raw.trim()
    }

    fun parseAyahList(jsonStr: String): TopicAyahListResult {
        val obj = JSONObject(extractJsonObject(jsonStr))
        val arr = obj.optJSONArray("ayahs") ?: JSONArray()
        val ayahs = (0 until arr.length()).mapNotNull { i ->
            val item = arr.optJSONObject(i) ?: return@mapNotNull null
            QuranAyahEntry(
                surahNameBn = item.optString("surahNameBn"),
                surahNumber = item.optInt("surahNumber", 1),
                ayahNumber = item.optString("ayahNumber", "1"),
                arabicText = item.optString("arabicText"),
                banglaTranslation = item.optString("banglaTranslation"),
                relevanceNote = item.optString("relevanceNote")
            )
        }
        return TopicAyahListResult(
            mentionCountSummary = obj.optString("mentionCountSummary"),
            overviewBn = obj.optString("overviewBn"),
            ayahs = ayahs
        )
    }

    fun parseHadithList(jsonStr: String): TopicHadithListResult {
        val obj = JSONObject(extractJsonObject(jsonStr))
        val arr = obj.optJSONArray("hadiths") ?: JSONArray()
        val hadiths = (0 until arr.length()).mapNotNull { i ->
            val item = arr.optJSONObject(i) ?: return@mapNotNull null
            HadithEntry(
                bookNameBn = item.optString("bookNameBn"),
                referenceNumber = item.optString("referenceNumber"),
                narratorBn = item.optString("narratorBn"),
                arabicText = item.optString("arabicText"),
                banglaTranslation = item.optString("banglaTranslation"),
                gradingBn = item.optString("gradingBn"),
                contextNote = item.optString("contextNote")
            )
        }
        return TopicHadithListResult(
            totalSummaryBn = obj.optString("totalSummaryBn"),
            hadiths = hadiths
        )
    }

    fun parseOtherReligions(jsonStr: String): TopicOtherReligionsResult {
        val obj = JSONObject(extractJsonObject(jsonStr))
        val statsArr = obj.optJSONArray("stats") ?: JSONArray()
        val stats = (0 until statsArr.length()).mapNotNull { i ->
            val item = statsArr.optJSONObject(i) ?: return@mapNotNull null
            ReligionStatEntry(
                religionNameBn = item.optString("religionNameBn"),
                mentionCountSummary = item.optString("mentionCountSummary"),
                keyBooksBn = item.optString("keyBooksBn")
            )
        }
        val refsArr = obj.optJSONArray("references") ?: JSONArray()
        val refs = (0 until refsArr.length()).mapNotNull { i ->
            val item = refsArr.optJSONObject(i) ?: return@mapNotNull null
            ReligionReferenceEntry(
                religionNameBn = item.optString("religionNameBn"),
                bookNameBn = item.optString("bookNameBn"),
                chapterVerseShloka = item.optString("chapterVerseShloka"),
                pageOrEditionNote = item.optString("pageOrEditionNote"),
                originalOrTranslit = item.optString("originalOrTranslit"),
                banglaMeaning = item.optString("banglaMeaning"),
                explanationBn = item.optString("explanationBn")
            )
        }
        return TopicOtherReligionsResult(
            crossReligionSummaryBn = obj.optString("crossReligionSummaryBn"),
            pageNoteBn = obj.optString(
                "pageNoteBn",
                "পৃষ্ঠা নম্বর মুদ্রণ সংস্করণভেদে ভিন্ন হতে পারে; তাই অধ্যায়, আয়াত/শ্লোক ও প্রামাণিক গ্রন্থের নাম উল্লেখ করা হয়েছে।"
            ),
            stats = stats,
            references = refs
        )
    }
}
