package com.example.ai

import android.util.Log
import com.example.data.scriptures.ScriptureChapter
import com.example.data.scriptures.ScriptureVerseItem
import com.example.data.scriptures.WorldScriptureBook
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "WorldScripturesAi"
private const val PRIMARY_TIMEOUT_MS = 22_000L
private const val FALLBACK_TIMEOUT_MS = 32_000L

class WorldScripturesAiService {

    private val verseBatchSchema = Schema.obj(
        properties = mapOf(
            "summaryBn" to Schema.string(description = "Brief respectful scholarly overview of this chapter/selection in Bengali."),
            "editionNoteBn" to Schema.string(description = "Note clarifying verse/shloka/ang numbers are authoritative and print pages vary by edition."),
            "verses" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "verseRef" to Schema.string(description = "Exact verse/shloka/gatha/ang reference e.g. ঋগ্বেদ ১.১৬৪.৪৬, গীতা ৪.৭, মথি ৫.৯, ধম্মপদ ১, অঙ্গ ১"),
                        "chapterTitleBn" to Schema.string(description = "Chapter/section title in Bengali"),
                        "originalOrTranslit" to Schema.string(description = "Authentic short original quote (Sanskrit/Pali/Hebrew/Greek/Gurmukhi) with Bengali/Latin transliteration when known; keep concise and accurate"),
                        "banglaTranslation" to Schema.string(description = "Clear, faithful Bengali meaning/translation"),
                        "shortExplanationBn" to Schema.string(description = "Concise, respectful Bengali explanation of the verse's message and context"),
                        "islamComparisonBn" to Schema.string(description = "Thoughtful, respectful comparison with Islamic teachings from Quran or Hadith")
                    )
                ),
                description = "Return 6 to 8 authentic, representative verses/shlokas/passages from this exact book and chapter. Never fabricate fake references."
            )
        )
    )

    private fun jsonModel(modelName: String, level: ThinkingLevel, instruction: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = verseBatchSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content { text(instruction) }
        )

    private fun streamModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি আল-হাক্ক অ্যাপের একজন নিরপেক্ষ, শ্রদ্ধাশীল ও প্রাজ্ঞ তুলনামূলক ধর্মতত্ত্ব গবেষক। " +
                        "হিন্দু, বৌদ্ধ, খ্রিস্ট ও শিখ ধর্মগ্রন্থের প্রদত্ত শ্লোক/গাথা/পদ/বাণীর ওপর বিস্তারিত বাংলা ব্যাখ্যা প্রদান করুন। " +
                        "সর্বদা নিচের শিরোনামে সাজান:\n" +
                        "### ১. শ্লোক/পদের মূল প্রেক্ষাপট ও পটভূমি\n" +
                        "### ২. গুরুত্বপূর্ণ শব্দের অর্থ ও সরল বাংলা ভাবার্থ\n" +
                        "### ৩. বিস্তারিত তাৎপর্য ও নৈতিক শিক্ষা\n" +
                        "### ৪. ইসলামের দৃষ্টিতে সম্মানজনক তুলনা (কুরআন ও হাদীস রেফারেন্সসহ)\n" +
                        "কোনো ধর্মকে অবমাননা করবেন না এবং কোনো ভুয়া রেফারেন্স দেবেন না।"
                )
            }
        )

    private val primaryBatchModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            "আপনি একজন নিরপেক্ষ, শ্রদ্ধাশীল তুলনামূলক ধর্মতত্ত্ব গবেষক। প্রদত্ত হিন্দু, বৌদ্ধ, খ্রিস্ট, শিখ, ইহুদি, জৈন, জরথুস্ত্র বা প্রাচ্য ধর্মগ্রন্থের নির্দিষ্ট অধ্যায়/খণ্ড থেকে প্রামাণিক শ্লোক/গাথা/মন্ত্র/আয়াত, তার মূল ভাষা বা উচ্চারণ, সঠিক বাংলা অর্থ, সংক্ষিপ্ত ব্যাখ্যা এবং ইসলামের সাথে সম্মানজনক তুলনা JSON আকারে দিন। প্রথম শ্লোক থেকে ধারাবাহিকভাবে কোনো শ্লোক বাদ না দিয়ে দিন; কখনোই ভুয়া রেফারেন্স বানাবেন না।"
        )
    }

    private val fallbackBatchModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            "আপনি একজন নিরপেক্ষ ও শ্রদ্ধাশীল তুলনামূলক ধর্মতত্ত্ব গবেষক। প্রদত্ত ধর্মগ্রন্থ ও অধ্যায়ের প্রামাণিক শ্লোক/বাণী, বাংলা অর্থ, ব্যাখ্যা ও ইসলামিক তুলনা ধারাবাহিকভাবে JSON আকারে দিন।"
        )
    }

    private val primarySharhModel by lazy { streamModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackSharhModel by lazy { streamModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

    private val enrichVerseSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "verseRef" to Schema.string(description = "Exact verseRef matching input"),
                        "banglaTranslation" to Schema.string(description = "Accurate, clear Bengali translation"),
                        "shortExplanationBn" to Schema.string(description = "Concise Bengali scholarly explanation"),
                        "islamComparisonBn" to Schema.string(description = "Brief respectful Islamic comparison from Quran/Hadith")
                    )
                )
            )
        )
    )

    private val primaryEnrichModel by lazy {
        jsonModelWithSchema(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            enrichVerseSchema,
            "আপনি একজন অভিজ্ঞ ধর্মতত্ত্ব অনুবাদক ও গবেষক। প্রদত্ত ধর্মগ্রন্থের শ্লোক/গাথা/মন্ত্র/বাণীগুলোর প্রতিটির ঠিক তার verseRef অনুযায়ী প্রাঞ্জল বাংলা অনুবাদ, সংক্ষিপ্ত ব্যাখ্যা এবং ইসলামের সাথে সংক্ষিপ্ত সম্মানজনক তুলনা JSON আকারে দিন। কোনো শ্লোক বাদ দেবেন না।"
        )
    }

    private val fallbackEnrichModel by lazy {
        jsonModelWithSchema(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            enrichVerseSchema,
            "প্রদত্ত শ্লোকগুলোর সঠিক বাংলা অনুবাদ, সংক্ষিপ্ত ব্যাখ্যা ও ইসলামিক তুলনা JSON আকারে দিন।"
        )
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "quota", "rate limit", "deadline exceeded").any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun fetchChapterVersesJson(
        book: WorldScriptureBook,
        chapter: ScriptureChapter,
        batchIndex: Int,
        alreadyShownRefs: List<String>
    ): String {
        val excludeNote = if (alreadyShownRefs.isNotEmpty()) {
            "ইতিমধ্যে দেখানো হয়েছে এমন শ্লোক বাদ দিয়ে ঠিক তার পরের ধারাবাহিক ১২–১৫টি শ্লোক দিন (একটিও মাঝখানে বাদ দেবেন না): ${alreadyShownRefs.takeLast(15).joinToString(", ")}"
        } else {
            "এই অধ্যায়ের ১ নম্বর শ্লোক/মন্ত্র/গাথা থেকে ধারাবাহিকভাবে শুরু করে প্রথম ১২–১৫টি শ্লোক দিন, কোনো শ্লোক মাঝখানে বাদ দেবেন না।"
        }
        val prompt = """
            ধর্ম: ${book.religion.labelBn}
            ধর্মগ্রন্থ: ${book.nameBn} (${book.originalName})
            ভাষা: ${book.languageBn}
            অধ্যায়/খণ্ড: ${chapter.titleBn} (${chapter.refRangeNote})
            ব্যাচ নং: $batchIndex
            $excludeNote

            অনুগ্রহ করে ১২–১৫টি ধারাবাহিক শ্লোক/গাথা/পদ/আয়াত তার মূল পাঠ বা উচ্চারণ, প্রাঞ্জল বাংলা অর্থ, সংক্ষিপ্ত ব্যাখ্যা এবং ইসলামের সাথে সম্মানজনক তুলনাসহ JSON আকারে দিন।
        """.trimIndent()
        return runWithFallback(primaryBatchModel, fallbackBatchModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }

    /**
     * Translates & explains a chunk of real Bible verses (e.g. 10 verses at a time)
     * keyed by exact verseRef.
     */
    suspend fun enrichScriptureVersesBn(
        book: WorldScriptureBook,
        items: List<ScriptureVerseItem>
    ): Map<String, Triple<String, String, String>> {
        if (items.isEmpty()) return emptyMap()
        val block = items.joinToString("\n\n") { v ->
            "verseRef: ${v.verseRef}\nText: ${v.originalOrTranslit}"
        }
        val prompt = """
            ধর্মগ্রন্থ: ${book.nameBn} (${book.originalName})
            নিচের ${items.size}টি শ্লোকের প্রতিটির জন্য:
            ১. banglaTranslation (নির্ভুল ও সরল বাংলা অনুবাদ)
            ২. shortExplanationBn (সংক্ষিপ্ত ব্যাখ্যা ও তাৎপর্য)
            ৩. islamComparisonBn (ইসলামের শিক্ষার সাথে সংক্ষিপ্ত সম্মানজনক তুলনা)
            ঠিক একই verseRef রেখে পূরণ করে দিন:

            $block
        """.trimIndent()

        val raw = runWithFallback(primaryEnrichModel, fallbackEnrichModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
        val result = HashMap<String, Triple<String, String, String>>()
        try {
            val s = raw.indexOf('{')
            val e = raw.lastIndexOf('}')
            val cleaned = if (s in 0 until e) raw.substring(s, e + 1) else raw
            val arr = org.json.JSONObject(cleaned).optJSONArray("items") ?: return emptyMap()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val ref = o.optString("verseRef").trim()
                val bn = o.optString("banglaTranslation").trim()
                val exp = o.optString("shortExplanationBn").trim()
                val comp = o.optString("islamComparisonBn").trim()
                if (ref.isNotEmpty() && bn.isNotEmpty()) {
                    result[ref] = Triple(bn, exp, comp)
                }
            }
        } catch (ex: Exception) {
            Log.w(TAG, "Failed parsing Bible enrichment JSON: ${ex.message}")
        }
        return result
    }

    suspend fun searchBookVersesJson(book: WorldScriptureBook, query: String): String {
        val prompt = """
            ধর্ম: ${book.religion.labelBn}
            ধর্মগ্রন্থ: ${book.nameBn} (${book.originalName})
            অনুসন্ধানকৃত অধ্যায়/শ্লোক/বিষয়: $query

            এই ধর্মগ্রন্থে উপরোক্ত বিষয় বা রেফারেন্স সম্পর্কিত প্রামাণিক শ্লোক/গাথা/পদ/আয়াত খুঁজে মূল পাঠ/উচ্চারণ, সঠিক বাংলা অর্থ, সংক্ষিপ্ত ব্যাখ্যা এবং ইসলামের সাথে সম্মানজনক তুলনাসহ JSON আকারে দিন।
        """.trimIndent()
        return runWithFallback(primaryBatchModel, fallbackBatchModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }

    suspend fun streamVerseExplanation(
        book: WorldScriptureBook,
        verse: ScriptureVerseItem,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            ধর্ম: ${book.religion.labelBn}
            ধর্মগ্রন্থ: ${book.nameBn} (${book.originalName})
            রেফারেন্স: ${verse.verseRef}
            অধ্যায়: ${verse.chapterTitleBn}
            মূল পাঠ/উচ্চারণ: ${verse.originalOrTranslit}
            বাংলা অর্থ: ${verse.banglaTranslation}

            অনুগ্রহ করে এই উদ্ধৃতিটির বিস্তারিত, নিরপেক্ষ ও শ্রদ্ধাশীল বাংলা ব্যাখ্যা এবং ইসলামের সাথে তুলনা উপস্থাপন করুন।
        """.trimIndent()
        return runWithFallback(primarySharhModel, fallbackSharhModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buf.append(delta)
                    onChunk(buf.toString())
                }
            }
            buf.toString()
        }
    }

    private val crossRefSchema = Schema.obj(
        properties = mapOf(
            "overviewBn" to Schema.string(description = "Brief balanced summary in Bengali comparing this scripture passage with Quran and Hadith teachings."),
            "hasHadithNoteBn" to Schema.string(description = "Clear honest note stating whether direct authentic hadiths exist on this specific topic/passage; never fabricate fake hadiths."),
            "quranAyahs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "surahNameBn" to Schema.string(description = "Surah name in Bengali"),
                        "surahNumber" to Schema.integer(description = "Surah number 1-114"),
                        "ayahNumber" to Schema.integer(description = "Ayah number"),
                        "arabicText" to Schema.string(description = "Full accurate Arabic text of the Quran ayah"),
                        "banglaTranslation" to Schema.string(description = "Accurate Bengali translation of the ayah"),
                        "tafsirSummaryBn" to Schema.string(description = "Concise authentic Tafsir & explanation (Ibn Kathir / Tabari / Sa'di perspective) in Bengali"),
                        "relationToPassageBn" to Schema.string(description = "How this ayah relates to, confirms, or clarifies the other religion's passage")
                    )
                ),
                description = "Return 3 to 5 closely relevant Quranic ayahs with accurate Surah/Ayah numbers, Arabic, Bengali meaning, and Tafsir explanation."
            ),
            "hadiths" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "bookNameBn" to Schema.string(description = "Hadith book name in Bengali e.g. সহীহ বুখারী, সহীহ মুসলিম, জামে তিরমিযী"),
                        "chapterBn" to Schema.string(description = "Kitab/Chapter name in Bengali"),
                        "hadithNumber" to Schema.string(description = "Hadith number or clear reference"),
                        "narratorBn" to Schema.string(description = "Sahabi narrator name in Bengali"),
                        "gradeCategory" to Schema.string(description = "MUST be one of: SAHIH, HASAN, DAIF, MAWDU"),
                        "gradeBadgeBn" to Schema.string(description = "সহীহ, হাসান, যঈফ, বা জাল/মওযূ"),
                        "arabicText" to Schema.string(description = "Arabic matn of the hadith"),
                        "banglaTranslation" to Schema.string(description = "Accurate Bengali translation"),
                        "explanationBn" to Schema.string(description = "Bengali Sharh/explanation of the hadith"),
                        "relationToPassageBn" to Schema.string(description = "How this hadith illuminates the topic from the other religion's passage")
                    )
                ),
                description = "Return 2 to 5 relevant Hadiths (prioritize Sahih/Hasan; if a famous Daif/Mawdu narration is circulated on this topic, label it clearly with DAIF/MAWDU). Never fabricate fake hadith numbers."
            )
        )
    )

    private val primaryCrossRefModel by lazy {
        jsonModelWithSchema(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            crossRefSchema,
            "আপনি একজন অভিজ্ঞ কুরআন-হাদীস ও তুলনামূলক ধর্মতত্ত্ব গবেষক। অন্য ধর্মের (হিন্দু, বৌদ্ধ, খ্রিস্ট, ইহুদি, শিখ) একটি নির্দিষ্ট শ্লোক/বাণী/আয়াত দেওয়া হলে, সেই একই বিষয়ে কুরআনে কী বলা হয়েছে (সূরা নাম, সূরা ও আয়াত নম্বর, আরবি পাঠ, বাংলা অনুবাদ, সংক্ষিপ্ত তাফসীর ও তুলনা) এবং হাদীসে কী এসেছে (গ্রন্থের নাম, অধ্যায়, হাদীস নম্বর, রাবী, আরবি পাঠ, বাংলা অনুবাদ, মান SAHIH/HASAN/DAIF/MAWDU, ব্যাখ্যা ও সম্পর্ক) তা নির্ভুল JSON আকারে দিন। কখনোই ভুয়া হাদীস নম্বর বা অসত্য আয়াত বানাবেন না।"
        )
    }

    private val fallbackCrossRefModel by lazy {
        jsonModelWithSchema(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            crossRefSchema,
            "আপনি একজন অভিজ্ঞ কুরআন-হাদীস ও তুলনামূলক ধর্মতত্ত্ব গবেষক। প্রদত্ত উদ্ধৃতির পাশে প্রাসঙ্গিক কুরআনের আয়াত (তাফসীরসহ) ও সংশ্লিষ্ট হাদীস (গ্রন্থ, অধ্যায়, নম্বর, মান ও ব্যাখ্যাসহ) JSON আকারে দিন।"
        )
    }

    private fun jsonModelWithSchema(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        instruction: String
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content { text(instruction) }
        )

    suspend fun fetchCrossRefQuranHadithJson(
        sourceReligionBn: String,
        sourceBookBn: String,
        sourceRef: String,
        sourceMeaningBn: String
    ): String {
        val prompt = """
            অন্য ধর্ম: $sourceReligionBn
            গ্রন্থ: $sourceBookBn
            রেফারেন্স: $sourceRef
            বাংলা অর্থ: $sourceMeaningBn

            এই উদ্ধৃতি/বিষয়টির পাশাপাশি কুরআনে কী বলা হয়েছে (সূরা ও আয়াত নম্বর, আরবি, বাংলা অনুবাদ, সংক্ষিপ্ত তাফসীর ও সম্পর্ক) এবং কোনো প্রামাণিক হাদীস আছে কি না (গ্রন্থের নাম, অধ্যায়, হাদীস নম্বর, রাবী, আরবি, বাংলা অনুবাদ, মান ও ব্যাখ্যাসহ) তা স্পষ্টভাবে JSON আকারে দিন। যদি সরাসরি এই শ্লোক নিয়ে হাদীস না থাকে তবে মূল নীতির ওপর সবচেয়ে কাছাকাছি সহীহ হাদীস দিয়ে hasHadithNoteBn-এ বিষয়টি পরিষ্কার করুন।
        """.trimIndent()
        return runWithFallback(primaryCrossRefModel, fallbackCrossRefModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }
}
