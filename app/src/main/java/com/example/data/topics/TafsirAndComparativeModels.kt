package com.example.data.topics

import android.util.Log
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "TafsirCompModels"

@Immutable
data class TafsirScholar(
    val id: String,
    val nameBn: String,
    val authorBn: String,
    val styleBn: String
)

val TAFSIR_SCHOLARS: List<TafsirScholar> = listOf(
    TafsirScholar("ibn_kathir", "ইবনে কাসীর", "ইমাম ইবনে কাসীর (রহ.)", "কুরআন-হাদীস ও আসরভিত্তিক প্রসিদ্ধ তাফসীর"),
    TafsirScholar("tabari", "আত-তাবারী", "ইমাম ইবনে জারীর আত-তাবারী (রহ.)", "প্রাচীনতম সনদভিত্তিক ও ভাষাতাত্ত্বিক তাফসীর"),
    TafsirScholar("qurtubi", "আল-কুরতুবী", "ইমাম আল-কুরতুবী (রহ.)", "ফিকহী বিধান, আইন ও জীবনমুখী তাফসীর"),
    TafsirScholar("jalalayn", "আল-জালালাইন", "জালালুদ্দীন মহল্লী ও সুয়ূতী (রহ.)", "সংক্ষিপ্ত, সহজ ও স্পষ্ট শব্দার্থভিত্তিক তাফসীর"),
    TafsirScholar("sadi", "আস-সা‘দী", "শায়খ আব্দুর রহমান আস-সা‘দী (রহ.)", "আত্মশুদ্ধি, হিকমাহ ও সহজ সমকালীন তাফসীর")
)

@Immutable
data class GradedHadithItem(
    val bookNameBn: String,
    val chapterBn: String,
    val hadithNumber: String,
    val narratorBn: String,
    val gradeCategory: String, // SAHIH, HASAN, DAIF, MAWDU
    val gradeBadgeBn: String,
    val arabicText: String,
    val banglaTranslation: String,
    val gradingReasonBn: String,
    val explanationBn: String
)

@Immutable
data class GradedHadithResult(
    val summaryBn: String,
    val cautionNoteBn: String,
    val hadiths: List<GradedHadithItem>
)

@Immutable
data class AllReligionReferenceItem(
    val religionBn: String,
    val scriptureNameBn: String,
    val chapterVerseShloka: String,
    val editionPageNote: String,
    val originalOrTranslit: String,
    val banglaMeaning: String,
    val detailedExplanationBn: String,
    val islamComparisonBn: String
)

@Immutable
data class AllReligionMentionCount(
    val religionBn: String,
    val mentionCountBn: String,
    val mentionCountNumeric: Int,
    val accuracyTypeBn: String,
    val primaryScripturesBn: String,
    val locationsSummaryBn: String
)

@Immutable
data class AllReligionSearchResult(
    val topicTitleBn: String,
    val overviewBn: String,
    val countNoteBn: String = "",
    val pageNoteBn: String,
    val mentionCounts: List<AllReligionMentionCount> = emptyList(),
    val references: List<AllReligionReferenceItem>
)

@Immutable
data class ReligionDeepDiveResult(
    val topicTitleBn: String,
    val religionBn: String,
    val mentionCountBn: String,
    val accuracyTypeBn: String,
    val scripturesOverviewBn: String,
    val chapterBreakdownSummaryBn: String,
    val occurrences: List<AllReligionReferenceItem>
)

object ScholarlySearchJsonCodec {
    private fun extractJsonObject(raw: String): String {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        return if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
    }

    private fun normalizeGradeCategory(rawCat: String, badge: String): String {
        val combined = "$rawCat $badge".lowercase()
        return when {
            "mawdu" in combined || "জাল" in combined || "মওযূ" in combined || "বানোয়াট" in combined -> "MAWDU"
            "daif" in combined || "যঈফ" in combined || "দুর্বল" in combined || "জঈফ" in combined -> "DAIF"
            "hasan" in combined || "হাসান" in combined -> "HASAN"
            else -> "SAHIH"
        }
    }

    fun parseGradedHadiths(rawJson: String): GradedHadithResult {
        return try {
            val obj = JSONObject(extractJsonObject(rawJson))
            val arr = obj.optJSONArray("hadiths") ?: JSONArray()
            val list = (0 until arr.length()).mapNotNull { i ->
                val h = arr.optJSONObject(i) ?: return@mapNotNull null
                val book = h.optString("bookNameBn").trim()
                val bn = h.optString("banglaTranslation").trim()
                if (book.isBlank() && bn.isBlank()) return@mapNotNull null
                val rawCat = h.optString("gradeCategory").trim()
                val badge = h.optString("gradeBadgeBn").trim().ifBlank { "সহীহ" }
                GradedHadithItem(
                    bookNameBn = book,
                    chapterBn = h.optString("chapterBn").trim(),
                    hadithNumber = h.optString("hadithNumber").trim(),
                    narratorBn = h.optString("narratorBn").trim(),
                    gradeCategory = normalizeGradeCategory(rawCat, badge),
                    gradeBadgeBn = badge,
                    arabicText = h.optString("arabicText").trim(),
                    banglaTranslation = bn,
                    gradingReasonBn = h.optString("gradingReasonBn").trim(),
                    explanationBn = h.optString("explanationBn").trim()
                )
            }
            GradedHadithResult(
                summaryBn = obj.optString("summaryBn").trim(),
                cautionNoteBn = obj.optString("cautionNoteBn").trim()
                    .ifBlank { "সতর্কতা: আমল ও আকীদার দলিল হিসেবে কেবল সহীহ ও হাসান হাদীস গ্রহণযোগ্য; যঈফ ও জাল বর্ণনাগুলো কেবল সতর্কতা ও গবেষণার জন্য চিহ্নিত করা হয়েছে।" },
                hadiths = list
            )
        } catch (e: Exception) {
            Log.w(TAG, "parseGradedHadiths failed: ${e.message}")
            GradedHadithResult("", "", emptyList())
        }
    }

    fun parseAllReligionsSearch(rawJson: String): AllReligionSearchResult {
        return try {
            val obj = JSONObject(extractJsonObject(rawJson))
            val arr = obj.optJSONArray("references") ?: JSONArray()
            val refs = (0 until arr.length()).mapNotNull { i ->
                val r = arr.optJSONObject(i) ?: return@mapNotNull null
                val rel = r.optString("religionBn").trim()
                val ref = r.optString("chapterVerseShloka").trim()
                val meaning = r.optString("banglaMeaning").trim()
                if (rel.isBlank() && meaning.isBlank()) return@mapNotNull null
                AllReligionReferenceItem(
                    religionBn = rel,
                    scriptureNameBn = r.optString("scriptureNameBn").trim(),
                    chapterVerseShloka = ref,
                    editionPageNote = r.optString("editionPageNote").trim(),
                    originalOrTranslit = r.optString("originalOrTranslit").trim(),
                    banglaMeaning = meaning,
                    detailedExplanationBn = r.optString("detailedExplanationBn").trim(),
                    islamComparisonBn = r.optString("islamComparisonBn").trim()
                )
            }
            val countsArr = obj.optJSONArray("mentionCounts") ?: JSONArray()
            val counts = (0 until countsArr.length()).mapNotNull { i ->
                val c = countsArr.optJSONObject(i) ?: return@mapNotNull null
                val rel = c.optString("religionBn").trim()
                val countLabel = c.optString("mentionCountBn").trim()
                if (rel.isBlank() || countLabel.isBlank()) return@mapNotNull null
                AllReligionMentionCount(
                    religionBn = rel,
                    mentionCountBn = countLabel,
                    mentionCountNumeric = c.optInt("mentionCountNumeric", 0).coerceAtLeast(0),
                    accuracyTypeBn = c.optString("accuracyTypeBn").trim().ifBlank { "আনুমানিক" },
                    primaryScripturesBn = c.optString("primaryScripturesBn").trim(),
                    locationsSummaryBn = c.optString("locationsSummaryBn").trim()
                )
            }
            AllReligionSearchResult(
                topicTitleBn = obj.optString("topicTitleBn").trim(),
                overviewBn = obj.optString("overviewBn").trim(),
                countNoteBn = obj.optString("countNoteBn").trim()
                    .ifBlank { "গণনা নোট: আরবি, হিব্রু, সংস্কৃত, পালি ও পাঞ্জাবি মূল শব্দ ও অনুবাদভেদে প্রকৃত সংখ্যা সামান্য ভিন্ন হতে পারে; যেখানে সুনিশ্চিত গণনা প্রসিদ্ধ সেখানে 'সঠিক গণনা' এবং বাকি ক্ষেত্রে 'আনুমানিক' উল্লেখ করা হয়েছে।" },
                pageNoteBn = obj.optString("pageNoteBn").trim()
                    .ifBlank { "নোট: মুদ্রণ সংস্করণভেদে পৃষ্ঠা নম্বর ভিন্ন হতে পারে; তাই অধ্যায় ও আয়াত/শ্লোক নম্বরই প্রামাণিক রেফারেন্স।" },
                mentionCounts = counts,
                references = refs
            )
        } catch (e: Exception) {
            Log.w(TAG, "parseAllReligionsSearch failed: ${e.message}")
            AllReligionSearchResult("", "", "", "", emptyList(), emptyList())
        }
    }

    fun encodeAllReligionsSearch(result: AllReligionSearchResult): String {
        val root = JSONObject()
        root.put("topicTitleBn", result.topicTitleBn)
        root.put("overviewBn", result.overviewBn)
        root.put("countNoteBn", result.countNoteBn)
        root.put("pageNoteBn", result.pageNoteBn)
        val cArr = JSONArray()
        result.mentionCounts.forEach { c ->
            cArr.put(
                JSONObject().apply {
                    put("religionBn", c.religionBn)
                    put("mentionCountBn", c.mentionCountBn)
                    put("mentionCountNumeric", c.mentionCountNumeric)
                    put("accuracyTypeBn", c.accuracyTypeBn)
                    put("primaryScripturesBn", c.primaryScripturesBn)
                    put("locationsSummaryBn", c.locationsSummaryBn)
                }
            )
        }
        root.put("mentionCounts", cArr)
        val rArr = JSONArray()
        result.references.forEach { r ->
            rArr.put(
                JSONObject().apply {
                    put("religionBn", r.religionBn)
                    put("scriptureNameBn", r.scriptureNameBn)
                    put("chapterVerseShloka", r.chapterVerseShloka)
                    put("editionPageNote", r.editionPageNote)
                    put("originalOrTranslit", r.originalOrTranslit)
                    put("banglaMeaning", r.banglaMeaning)
                    put("detailedExplanationBn", r.detailedExplanationBn)
                    put("islamComparisonBn", r.islamComparisonBn)
                }
            )
        }
        root.put("references", rArr)
        return root.toString()
    }

    fun parseReligionDeepDive(rawJson: String, fallbackReligionBn: String = ""): ReligionDeepDiveResult? {
        return try {
            val obj = JSONObject(extractJsonObject(rawJson))
            val arr = obj.optJSONArray("occurrences") ?: JSONArray()
            val relName = obj.optString("religionBn").trim().ifBlank { fallbackReligionBn }
            val occurrences = (0 until arr.length()).mapNotNull { i ->
                val r = arr.optJSONObject(i) ?: return@mapNotNull null
                val meaning = r.optString("banglaMeaning").trim()
                val ref = r.optString("chapterVerseShloka").trim()
                if (meaning.isBlank() && ref.isBlank()) return@mapNotNull null
                AllReligionReferenceItem(
                    religionBn = r.optString("religionBn").trim().ifBlank { relName },
                    scriptureNameBn = r.optString("scriptureNameBn").trim(),
                    chapterVerseShloka = ref,
                    editionPageNote = r.optString("editionPageNote").trim(),
                    originalOrTranslit = r.optString("originalOrTranslit").trim(),
                    banglaMeaning = meaning,
                    detailedExplanationBn = r.optString("detailedExplanationBn").trim(),
                    islamComparisonBn = r.optString("islamComparisonBn").trim()
                )
            }
            ReligionDeepDiveResult(
                topicTitleBn = obj.optString("topicTitleBn").trim(),
                religionBn = relName,
                mentionCountBn = obj.optString("mentionCountBn").trim(),
                accuracyTypeBn = obj.optString("accuracyTypeBn").trim().ifBlank { "প্রামাণিক সংকলন" },
                scripturesOverviewBn = obj.optString("scripturesOverviewBn").trim(),
                chapterBreakdownSummaryBn = obj.optString("chapterBreakdownSummaryBn").trim(),
                occurrences = occurrences
            )
        } catch (e: Exception) {
            Log.w(TAG, "parseReligionDeepDive failed: ${e.message}")
            null
        }
    }
}
