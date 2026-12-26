package com.example.ai

import android.util.Log
import com.example.data.hadith.HadithBook
import com.example.data.hadith.HadithChapter
import com.example.data.hadith.LibraryHadithItem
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

private const val TAG = "HadithLibraryAiService"
private const val PRIMARY_TIMEOUT_MS = 14_000L
private const val FALLBACK_TIMEOUT_MS = 24_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class HadithLibraryAiService {

    private val hadithBatchSchema = Schema.obj(
        properties = mapOf(
            "summaryBn" to Schema.string(
                description = "Brief scholarly introduction to this book/chapter/query in Bengali."
            ),
            "editionNoteBn" to Schema.string(
                description = "Note in Bengali reminding that hadith numbers can slightly vary between editions like Darussalam, Islamic Foundation Bangladesh, or Musnad Ahmad Al-Risalah/Maymaniyyah."
            ),
            "hadiths" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "hadithNumber" to Schema.string(description = "Authentic hadith number or range indicator if certain"),
                        "chapterTitleBn" to Schema.string(description = "Chapter/sub-heading in Bengali"),
                        "narratorBn" to Schema.string(description = "Companion narrator (Sahabi) name in Bengali"),
                        "arabicText" to Schema.string(description = "Accurate Arabic text of the Hadith with diacritics"),
                        "banglaTranslation" to Schema.string(description = "Clear, faithful Bengali translation"),
                        "gradingBn" to Schema.string(description = "Authenticity grade e.g. সহীহ / হাসান / যঈফ (with scholar note if Musnad Ahmad)"),
                        "shortExplanationBn" to Schema.string(description = "Concise Bengali explanation/sharh and key takeaway (3-5 sentences)")
                    )
                ),
                description = "6 to 8 authentic hadiths matching the requested book/chapter or search query."
            )
        )
    )

    private val enrichSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "hadithNumber" to Schema.string(description = "Exact hadithNumber matching the input"),
                        "banglaTranslation" to Schema.string(description = "Complete Bengali translation ONLY if input was missing/empty, otherwise return empty string"),
                        "arabicText" to Schema.string(description = "Accurate Arabic text ONLY if input was missing/empty, otherwise return empty string"),
                        "explanationBn" to Schema.string(description = "Clear, faithful 2-4 sentence Bengali explanation (ব্যাখ্যা ও মূল শিক্ষা) of this Hadith")
                    )
                ),
                description = "Enriched Bengali explanations for each input hadith."
            )
        )
    )

    private fun enrichModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = enrichSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি একজন নির্ভরযোগ্য হাদীস ব্যাখ্যাকারী। প্রদত্ত প্রতিটি হাদীসের জন্য " +
                        "প্রাঞ্জল, প্রামাণিক ও শিক্ষণীয় ২-৪ বাক্যের সংক্ষিপ্ত বাংলা ব্যাখ্যা (explanationBn) লিখুন। " +
                        "কোনো ইনপুট হাদীসে যদি banglaTranslation বা arabicText ফাঁকা থাকে, তবে সেটি সঠিকভাবে পূরণ করুন; " +
                        "আগে থেকেই থাকলে সেটি ফাঁকা স্ট্রিং রাখুন। কখনোই কোনো হাদীস নম্বর পরিবর্তন করবেন না।"
                )
            }
        )

    private val primaryEnrichModel by lazy { enrichModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackEnrichModel by lazy { enrichModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

    private fun jsonModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = hadithBatchSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি একজন প্রাজ্ঞ হাদীস বিশারদ ও মুহাদ্দিস। ব্যবহারকারীর নির্বাচিত হাদীস গ্রন্থ " +
                        "(সিহাহ সিত্তাহ: সহীহ বুখারী, সহীহ মুসলিম, সুনানে আবু দাউদ, জামে তিরমিযী, সুনানে নাসাঈ, সুনানে ইবনে মাজাহ " +
                        "এবং মুসনাদ আহমদ ইবনে হাম্বল) থেকে প্রামাণিক হাদীস মূল আরবি পাঠ (হরকতসহ), সাহাবীর নাম, " +
                        "সঠিক হাদীস নম্বর (নিশ্চিত না হলে সংস্করণ-নোটসহ আনুমানিক উল্লেখ করুন, বানিয়ে লিখবেন না), " +
                        "হাদীসের মান (সহীহ/হাসান/যঈফ), স্পষ্ট বাংলা অনুবাদ ও সংক্ষিপ্ত ব্যাখ্যাসহ JSON আকারে দিন।"
                )
            }
        )

    private val primaryBatchModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackBatchModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

    private fun sharhModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি আল-হাক্ক অ্যাপের হাদীসের শারহ (ব্যাখ্যা) বিশারদ। নির্বাচিত হাদীসের ওপর " +
                        "ফাতহুল বারী, শরহে নববী, তুহফাতুল আহওয়াযী, আউনুল মা'বূদ ও মুসনাদ আহমদের " +
                        "টীকাগুলোর আলোকে বিস্তারিত, প্রামাণিক ও প্রাঞ্জল বাংলা ব্যাখ্যা দিন। নিচের শিরোনামে সাজান:\n" +
                        "### ১. রাবী (সাহাবী) ও হাদীসের সূত্র-মান\n" +
                        "### ২. গুরুত্বপূর্ণ আরবি শব্দের অর্থ\n" +
                        "### ৩. বিস্তারিত বাংলা ব্যাখ্যা (শারহ)\n" +
                        "### ৪. সংশ্লিষ্ট কুরআনের আয়াত ও অন্যান্য হাদীস\n" +
                        "### ৫. দৈনন্দিন জীবনের শিক্ষা ও আমল\n" +
                        "কোনো ভুয়া সনদ বা অসত্য নম্বর তৈরি করবেন না।"
                )
            }
        )

    private val primarySharhModel by lazy { sharhModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackSharhModel by lazy { sharhModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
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
            Log.w(TAG, "Primary timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun fetchChapterHadithsJson(
        book: HadithBook,
        chapter: HadithChapter,
        batchIndex: Int,
        alreadyShownNumbers: List<String>
    ): String {
        val excludeText = if (alreadyShownNumbers.isNotEmpty()) {
            "\nপূর্বে দেখানো হাদীস নম্বর (এগুলো বাদ দিয়ে নতুন হাদীস দিন): ${alreadyShownNumbers.joinToString(", ")}"
        } else ""

        val prompt = """
            হাদীস গ্রন্থ: ${book.nameBn} (${book.nameAr} / ${book.nameEn})
            সংকলক: ${book.compilerBn}
            অধ্যায় / মুসনাদ: ${chapter.titleBn} (${chapter.titleEn}) — ${chapter.approxRangeNote}
            ব্যাচ নং: $batchIndex$excludeText

            এই অধ্যায়/মুসনাদ থেকে অত্যন্ত প্রামাণিক ও গুরুত্বপূর্ণ ৬ থেকে ৮টি হাদীস দিন—প্রতিটির আরবি মূলপাঠ, সাহাবী রাবীর নাম, হাদীস নম্বর, মান (সহীহ/হাসান/ইত্যাদি), স্পষ্ট বাংলা অনুবাদ ও সংক্ষিপ্ত বাংলা ব্যাখ্যাসহ।
        """.trimIndent()

        return runWithFallback(primaryBatchModel, fallbackBatchModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }

    suspend fun searchBookHadithsJson(
        book: HadithBook,
        query: String
    ): String {
        val prompt = """
            হাদীস গ্রন্থ: ${book.nameBn} (${book.nameAr} / ${book.nameEn})
            ব্যবহারকারীর অনুসন্ধান (হাদীস নম্বর অথবা বিষয়): "$query"

            অনুগ্রহ করে '${book.nameBn}' গ্রন্থের মধ্য থেকে এই নম্বর বা বিষয়ের সাথে সবচেয়ে সরাসরি মিল থাকা প্রামাণিক হাদীসগুলো (নম্বর সার্চ হলে সেই নির্দিষ্ট হাদীসসহ ১–৩টি, বিষয় সার্চ হলে ৫–৬টি) মূল আরবি, রাবীর নাম, হাদীস নম্বর, বিশুদ্ধতার মান, বাংলা অর্থ ও সংক্ষিপ্ত ব্যাখ্যাসহ দিন। যদি নির্দিষ্ট নম্বর নিশ্চিত না হয়, তবে স্পষ্টভাবে নোট দিন।
        """.trimIndent()

        return runWithFallback(primaryBatchModel, fallbackBatchModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }

    suspend fun streamHadithExplanation(
        book: HadithBook,
        hadith: LibraryHadithItem,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            হাদীস গ্রন্থ: ${book.nameBn} (${book.nameEn})
            হাদীস নম্বর: ${hadith.hadithNumber}
            অধ্যায়: ${hadith.chapterTitleBn}
            রাবী: ${hadith.narratorBn}
            মান: ${hadith.gradingBn}
            আরবি পাঠ: ${hadith.arabicText}
            বাংলা অনুবাদ: ${hadith.banglaTranslation}

            অনুগ্রহ করে এই হাদীসটির বিস্তারিত, প্রামাণিক ও সহজবোধ্য বাংলা ব্যাখ্যা (শারহ) উপস্থাপন করুন—রাবী পরিচিতি, শব্দার্থ, বিস্তারিত ব্যাখ্যা, সংশ্লিষ্ট আয়াত-হাদীস ও বাস্তব আমলের শিক্ষাসহ।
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

    /**
     * Generates crisp Bengali explanations (and fills any missing Arabic/Bengali text)
     * for a batch of visible hadiths so every card shows complete Arabic + meaning + explanation.
     */
    suspend fun enrichHadithsWithExplanations(
        book: HadithBook,
        items: List<LibraryHadithItem>
    ): Map<String, Triple<String, String, String>> {
        if (items.isEmpty()) return emptyMap()
        val itemsBlock = items.joinToString("\n\n") { h ->
            buildString {
                appendLine("নম্বর: ${h.hadithNumber}")
                if (h.arabicText.isNotBlank()) {
                    appendLine("আরবি: ${h.arabicText.take(400)}")
                } else {
                    appendLine("আরবি: [ফাঁকা]")
                }
                if (h.banglaTranslation.isNotBlank()) {
                    appendLine("বাংলা: ${h.banglaTranslation.take(500)}")
                } else {
                    appendLine("বাংলা: [ফাঁকা]")
                }
            }.trim()
        }
        val prompt = """
            হাদীস গ্রন্থ: ${book.nameBn}
            নিচের ${items.size}টি হাদীসের প্রতিটির জন্য সংক্ষিপ্ত, স্পষ্ট ও প্রামাণিক বাংলা ব্যাখ্যা (explanationBn) দিন। কোনোটির আরবি বা বাংলা [ফাঁকা] থাকলে সেটিও পূরণ করে দিন:

            $itemsBlock
        """.trimIndent()

        val raw = runWithFallback(primaryEnrichModel, fallbackEnrichModel) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
        val cleaned = com.example.data.hadith.HadithJsonCodec.extractJsonObject(raw)
        val result = HashMap<String, Triple<String, String, String>>()
        try {
            val arr = org.json.JSONObject(cleaned).optJSONArray("items") ?: return emptyMap()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val num = obj.optString("hadithNumber").trim()
                val explanation = obj.optString("explanationBn").trim()
                val bnFill = obj.optString("banglaTranslation").trim()
                val arFill = obj.optString("arabicText").trim()
                if (num.isNotEmpty() && (explanation.isNotEmpty() || bnFill.isNotEmpty() || arFill.isNotEmpty())) {
                    result[num] = Triple(arFill, bnFill, explanation)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed parsing enrichment JSON: ${e.message}")
        }
        return result
    }
}
