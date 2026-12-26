package com.example.data.scriptures

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

enum class WorldReligion(
    val id: String,
    val labelBn: String,
    val shortBn: String,
    val accentHex: Long
) {
    ALL("all", "সব ধর্ম", "সব", 0xFFE5C158),
    HINDUISM("hindu", "হিন্দুধর্ম", "হিন্দু", 0xFFFB923C),
    BUDDHISM("buddhist", "বৌদ্ধধর্ম", "বৌদ্ধ", 0xFFFBBF24),
    CHRISTIANITY("christian", "খ্রিস্টধর্ম", "খ্রিস্ট", 0xFF38BDF8),
    SIKHISM("sikh", "শিখধর্ম", "শিখ", 0xFFA78BFA),
    JUDAISM("judaism", "ইহুদি ধর্ম", "ইহুদি", 0xFF60A5FA),
    OTHERS("others", "অন্যান্য ধর্ম", "অন্যান্য", 0xFFF472B6)
}

@Immutable
data class ScriptureChapter(
    val id: String,
    val number: Int,
    val titleBn: String,
    val refRangeNote: String
)

@Immutable
data class WorldScriptureBook(
    val id: String,
    val religion: WorldReligion,
    val nameBn: String,
    val originalName: String,
    val searchKeywords: String,
    val languageBn: String,
    val categoryBn: String,
    val totalStructureBn: String,
    val summaryBn: String,
    val chapters: List<ScriptureChapter>
)

@Immutable
data class ScriptureVerseItem(
    val verseRef: String,
    val chapterTitleBn: String,
    val originalOrTranslit: String,
    val banglaTranslation: String,
    val shortExplanationBn: String,
    val islamComparisonBn: String
)

@Immutable
data class ScriptureChapterBatchResult(
    val summaryBn: String,
    val editionNoteBn: String,
    val verses: List<ScriptureVerseItem>
)

object WorldScripturesJsonCodec {
    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else raw.trim()
    }

    fun parseBatch(raw: String): ScriptureChapterBatchResult {
        return try {
            val obj = JSONObject(extractJsonObject(raw))
            val arr = obj.optJSONArray("verses") ?: JSONArray()
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val ref = item.optString("verseRef").trim()
                    val bn = item.optString("banglaTranslation").trim()
                    if (ref.isBlank() && bn.isBlank()) continue
                    add(
                        ScriptureVerseItem(
                            verseRef = ref.ifBlank { "উদ্ধৃতি ${i + 1}" },
                            chapterTitleBn = item.optString("chapterTitleBn").trim(),
                            originalOrTranslit = item.optString("originalOrTranslit").trim(),
                            banglaTranslation = bn,
                            shortExplanationBn = item.optString("shortExplanationBn").trim(),
                            islamComparisonBn = item.optString("islamComparisonBn").trim()
                        )
                    )
                }
            }
            ScriptureChapterBatchResult(
                summaryBn = obj.optString("summaryBn").trim(),
                editionNoteBn = obj.optString("editionNoteBn").trim(),
                verses = list
            )
        } catch (_: Exception) {
            ScriptureChapterBatchResult("", "", emptyList())
        }
    }

    fun serializeBatch(result: ScriptureChapterBatchResult): String {
        val root = JSONObject()
        root.put("summaryBn", result.summaryBn)
        root.put("editionNoteBn", result.editionNoteBn)
        val arr = JSONArray()
        result.verses.forEach { v ->
            val o = JSONObject()
            o.put("verseRef", v.verseRef)
            o.put("chapterTitleBn", v.chapterTitleBn)
            o.put("originalOrTranslit", v.originalOrTranslit)
            o.put("banglaTranslation", v.banglaTranslation)
            o.put("shortExplanationBn", v.shortExplanationBn)
            o.put("islamComparisonBn", v.islamComparisonBn)
            arr.put(o)
        }
        root.put("verses", arr)
        return root.toString()
    }
}

object WorldScripturesCatalog {

    val books: List<WorldScriptureBook> = listOf(
        *HinduScripturesCatalog.books.toTypedArray(),
        *BuddhistScripturesCatalog.books.toTypedArray(),
        *BibleBooksCatalog.books.toTypedArray(),
        *SikhScripturesCatalog.books.toTypedArray(),
        *JudaismAndOtherScripturesCatalog.books.toTypedArray()
    )

    fun filterBooks(religion: WorldReligion, query: String): List<WorldScriptureBook> {
        val byRel = if (religion == WorldReligion.ALL) books else books.filter { it.religion == religion }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return byRel
        return byRel.filter { b ->
            val hay = "${b.nameBn} ${b.originalName} ${b.searchKeywords} ${b.religion.labelBn} ${b.categoryBn} ${b.summaryBn}".lowercase()
            q.split(Regex("\\s+")).all { term -> hay.contains(term) }
        }
    }
}
