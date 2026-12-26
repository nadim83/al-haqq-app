package com.example.data.scriptures

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class CrossRefQuranAyahItem(
    val surahNameBn: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val banglaTranslation: String,
    val tafsirSummaryBn: String,
    val relationToPassageBn: String
)

@Immutable
data class CrossRefHadithItem(
    val bookNameBn: String,
    val chapterBn: String,
    val hadithNumber: String,
    val narratorBn: String,
    val gradeCategory: String, // SAHIH, HASAN, DAIF, MAWDU
    val gradeBadgeBn: String,
    val arabicText: String,
    val banglaTranslation: String,
    val explanationBn: String,
    val relationToPassageBn: String
)

@Immutable
data class CrossRefQuranHadithResult(
    val overviewBn: String,
    val hasHadithNoteBn: String,
    val quranAyahs: List<CrossRefQuranAyahItem>,
    val hadiths: List<CrossRefHadithItem>
)

object CrossRefJsonCodec {
    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else raw.trim()
    }

    fun parse(raw: String): CrossRefQuranHadithResult {
        return try {
            val obj = JSONObject(extractJsonObject(raw))
            val qArr = obj.optJSONArray("quranAyahs") ?: JSONArray()
            val qList = buildList {
                for (i in 0 until qArr.length()) {
                    val o = qArr.optJSONObject(i) ?: continue
                    val bn = o.optString("banglaTranslation").trim()
                    val ar = o.optString("arabicText").trim()
                    if (bn.isBlank() && ar.isBlank()) continue
                    add(
                        CrossRefQuranAyahItem(
                            surahNameBn = o.optString("surahNameBn").trim(),
                            surahNumber = o.optInt("surahNumber", 0),
                            ayahNumber = o.optInt("ayahNumber", 0),
                            arabicText = ar,
                            banglaTranslation = bn,
                            tafsirSummaryBn = o.optString("tafsirSummaryBn").trim(),
                            relationToPassageBn = o.optString("relationToPassageBn").trim()
                        )
                    )
                }
            }
            val hArr = obj.optJSONArray("hadiths") ?: JSONArray()
            val hList = buildList {
                for (i in 0 until hArr.length()) {
                    val o = hArr.optJSONObject(i) ?: continue
                    val bn = o.optString("banglaTranslation").trim()
                    val book = o.optString("bookNameBn").trim()
                    if (bn.isBlank() && book.isBlank()) continue
                    val gradeCat = o.optString("gradeCategory", "SAHIH").trim().uppercase()
                    add(
                        CrossRefHadithItem(
                            bookNameBn = book,
                            chapterBn = o.optString("chapterBn").trim(),
                            hadithNumber = o.optString("hadithNumber").trim(),
                            narratorBn = o.optString("narratorBn").trim(),
                            gradeCategory = if (gradeCat in setOf("SAHIH", "HASAN", "DAIF", "MAWDU")) gradeCat else "SAHIH",
                            gradeBadgeBn = o.optString("gradeBadgeBn").trim().ifBlank {
                                when (gradeCat) {
                                    "HASAN" -> "হাসান"
                                    "DAIF" -> "যঈফ"
                                    "MAWDU" -> "জাল/মওযূ"
                                    else -> "সহীহ"
                                }
                            },
                            arabicText = o.optString("arabicText").trim(),
                            banglaTranslation = bn,
                            explanationBn = o.optString("explanationBn").trim(),
                            relationToPassageBn = o.optString("relationToPassageBn").trim()
                        )
                    )
                }
            }
            CrossRefQuranHadithResult(
                overviewBn = obj.optString("overviewBn").trim(),
                hasHadithNoteBn = obj.optString("hasHadithNoteBn").trim(),
                quranAyahs = qList,
                hadiths = hList
            )
        } catch (_: Exception) {
            CrossRefQuranHadithResult("", "", emptyList(), emptyList())
        }
    }
}
