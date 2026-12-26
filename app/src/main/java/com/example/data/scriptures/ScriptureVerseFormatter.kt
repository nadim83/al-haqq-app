package com.example.data.scriptures

import androidx.compose.runtime.Immutable

@Immutable
data class OriginalTextSection(
    val labelBn: String,
    val content: String
)

/**
 * Structures raw scripture verse payloads (Bible WEB+BN, Gita Sanskrit+Translit+EN,
 * Dhammapada Pali+EN, Sefaria Hebrew+EN, BaniDB Gurmukhi+Translit+EN, and local books)
 * into clean, clearly labeled, easy-to-read sections identical to online refreshed formatting —
 * 100% offline, with zero extra network requests.
 */
object ScriptureVerseFormatter {

    /**
     * Splits a packed `originalOrTranslit` string into labeled sub-sections
     * so offline verses never render as a messy wall of mixed scripts.
     */
    fun parseOriginalSections(
        religion: WorldReligion,
        rawText: String,
        hasBenglaTranslation: Boolean = false
    ): List<OriginalTextSection> {
        val cleaned = rawText.trim()
        if (cleaned.isBlank()) return emptyList()

        val parts = cleaned.split(Regex("\\n\\s*\\n"))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        // Special handling for single-block text
        if (parts.size == 1) {
            val single = parts[0]
            val lines = single.split('\n').map { it.trim() }.filter { it.isNotBlank() }
            if (lines.size >= 2 && containsNonLatinScript(lines.first()) && !containsNonLatinScript(lines.last())) {
                val scriptLines = lines.takeWhile { containsNonLatinScript(it) }
                val latinLines = lines.drop(scriptLines.size)
                return buildList {
                    if (scriptLines.isNotEmpty()) {
                        add(OriginalTextSection(primaryScriptLabel(religion), scriptLines.joinToString("\n")))
                    }
                    if (latinLines.isNotEmpty()) {
                        add(OriginalTextSection("উচ্চারণ / ইংরেজি", latinLines.joinToString("\n")))
                    }
                }
            }
            val label = when {
                religion == WorldReligion.CHRISTIANITY && hasBenglaTranslation -> "ইংরেজি মূল পাঠ (WEB)"
                religion == WorldReligion.CHRISTIANITY -> "ইংরেজি মূল পাঠ"
                containsNonLatinScript(single) -> primaryScriptLabel(religion)
                else -> "মূল পাঠ / রেফারেন্স"
            }
            return listOf(OriginalTextSection(label, single))
        }

        // Two or more paragraph blocks (e.g., Script+Translit \n\n English)
        val firstBlock = parts[0]
        val restEnglish = parts.drop(1).joinToString("\n\n")
        val firstLines = firstBlock.split('\n').map { it.trim() }.filter { it.isNotBlank() }

        val sections = mutableListOf<OriginalTextSection>()
        val scriptLines = firstLines.takeWhile { containsNonLatinScript(it) }
        val translitLines = firstLines.drop(scriptLines.size)

        if (scriptLines.isNotEmpty()) {
            sections.add(OriginalTextSection(primaryScriptLabel(religion), scriptLines.joinToString("\n")))
        }
        if (translitLines.isNotEmpty()) {
            sections.add(OriginalTextSection("উচ্চারণ (Transliteration)", translitLines.joinToString("\n")))
        }
        if (scriptLines.isEmpty() && translitLines.isEmpty()) {
            sections.add(OriginalTextSection(primaryScriptLabel(religion), firstBlock))
        }
        if (restEnglish.isNotBlank()) {
            val secondLabel = when {
                religion == WorldReligion.CHRISTIANITY -> "ইংরেজি মূল পাঠ"
                hasBenglaTranslation -> "ইংরেজি অর্থ"
                else -> "ইংরেজি অনুবাদ (সহজ পাঠ)"
            }
            sections.add(OriginalTextSection(secondLabel, restEnglish))
        }
        return sections
    }

    private fun primaryScriptLabel(religion: WorldReligion): String = when (religion) {
        WorldReligion.HINDUISM -> "মূল সংস্কৃত শ্লোক"
        WorldReligion.BUDDHISM -> "মূল পালি গাথা"
        WorldReligion.JUDAISM -> "মূল হিব্রু পাঠ"
        WorldReligion.SIKHISM -> "মূল গুরুমুখী বাণী"
        WorldReligion.CHRISTIANITY -> "মূল ইংরেজি পাঠ"
        WorldReligion.OTHERS, WorldReligion.ALL -> "মূল গ্রন্থ পাঠ"
    }

    private fun containsNonLatinScript(text: String): Boolean {
        for (ch in text) {
            val block = Character.UnicodeBlock.of(ch)
            if (block == Character.UnicodeBlock.DEVANAGARI ||
                block == Character.UnicodeBlock.HEBREW ||
                block == Character.UnicodeBlock.GURMUKHI ||
                block == Character.UnicodeBlock.ARABIC ||
                block == Character.UnicodeBlock.BENGALI ||
                block == Character.UnicodeBlock.GREEK ||
                block == Character.UnicodeBlock.THAI ||
                block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
            ) {
                return true
            }
        }
        return false
    }

    /**
     * Produces a crisp, structured Bengali explanation when an offline verse does not yet have
     * a custom AI explanation cached, ensuring every single verse card looks complete and organized.
     */
    fun fallbackShortExplanationBn(book: WorldScriptureBook, verse: ScriptureVerseItem): String {
        if (verse.shortExplanationBn.isNotBlank()) return verse.shortExplanationBn
        val chPart = verse.chapterTitleBn.ifBlank { book.nameBn }
        return when (book.religion) {
            WorldReligion.CHRISTIANITY ->
                "$chPart-এর এই বাণীটি বাইবেলের মূল পাঠ থেকে সংরক্ষিত। নিচে পবিত্র কুরআন ও সহীহ হাদীসের আলোকে এর নির্ভুল তুলনা দেখুন।"
            WorldReligion.JUDAISM ->
                "$chPart-এর এই শ্লোকটি তাওরাত/তানাখ থেকে ধারাবাহিকভাবে সংরক্ষিত। নিচে কুরআন ও হাদীসের প্রামাণিক তুলনা দেওয়া হয়েছে।"
            WorldReligion.HINDUISM ->
                "$chPart-এর এই শ্লোকটি মূল সংস্কৃত ও অর্থসহ সংরক্ষিত। বিস্তারিত বাংলা ভাবার্থ ও কুরআন-হাদীসের তুলনা নিচে দেখুন।"
            WorldReligion.BUDDHISM ->
                "$chPart-এর এই গাথাটি পালি ত্রিপিটক থেকে সংরক্ষিত। আত্মসংযম, করুণা ও কুরআন-হাদীসের সাথে তুলনা নিচে দেখুন।"
            WorldReligion.SIKHISM ->
                "$chPart-এর এই পঙ্ক্তিটি গুরুমুখী মূল সংকলন থেকে সংরক্ষিত। একত্ববাদ ও ইসলামের সাথে তুলনা নিচে দেখুন।"
            else ->
                "$chPart-এর প্রামাণিক উদ্ধৃতি ও ইসলামের সাথে সম্মানজনক তুলনা নিচে সাজিয়ে দেওয়া হয়েছে।"
        }
    }

    /**
     * Enriches a chapter batch right before saving during download so offline JSON files
     * are already clean, titled, and paired with authentic Quran & Hadith comparisons.
     */
    fun enrichBatchForOfflineSave(
        book: WorldScriptureBook,
        chapter: ScriptureChapter,
        batch: ScriptureChapterBatchResult
    ): ScriptureChapterBatchResult {
        val enrichedVerses = batch.verses.map { v ->
            val ref = v.verseRef.trim().ifBlank { "${book.nameBn} ${chapter.number}" }
            val chTitle = v.chapterTitleBn.trim().ifBlank { chapter.titleBn }
            val comp = v.islamComparisonBn.trim().ifBlank {
                OfflineCrossRefEngine.shortComparisonBn(
                    sourceReligionBn = book.religion.labelBn,
                    sourceBookBn = book.nameBn,
                    sourceRef = ref,
                    sourceMeaningBn = v.banglaTranslation,
                    sourceOriginalText = v.originalOrTranslit
                )
            }
            v.copy(
                verseRef = ref,
                chapterTitleBn = chTitle,
                shortExplanationBn = v.shortExplanationBn.trim().ifBlank {
                    fallbackShortExplanationBn(book, v.copy(verseRef = ref, chapterTitleBn = chTitle))
                },
                islamComparisonBn = comp
            )
        }
        return batch.copy(
            summaryBn = batch.summaryBn.trim().ifBlank {
                "${book.nameBn} — ${chapter.titleBn} (${enrichedVerses.size}টি শ্লোক/পদ সম্পূর্ণ অফলাইনে সাজানো আছে)।"
            },
            editionNoteBn = batch.editionNoteBn.trim().ifBlank {
                "${book.languageBn} • মূল পাঠ, অর্থ ও কুরআন-হাদীস তুলনাসহ অফলাইন সংস্করণ"
            },
            verses = enrichedVerses
        )
    }
}
