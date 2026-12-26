package com.example.ai

import android.util.Log
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.QuranTopicItem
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

private const val TAG = "TopicResearchAiService"
private const val PRIMARY_TIMEOUT_MS = 22_000L
private const val FALLBACK_TIMEOUT_MS = 32_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class TopicResearchAiService {

    private val ayahListSchema = Schema.obj(
        properties = mapOf(
            "mentionCountSummary" to Schema.string(
                description = "How many times or in roughly how many verses/surahs this topic is discussed in the Quran, in Bengali."
            ),
            "overviewBn" to Schema.string(
                description = "Concise scholarly overview of how the Quran treats this topic, in Bengali."
            ),
            "ayahs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "surahNameBn" to Schema.string(description = "Surah name in Bengali"),
                        "surahNumber" to Schema.integer(description = "Surah number 1..114"),
                        "ayahNumber" to Schema.string(description = "Ayah number or range like 255 or 1-4"),
                        "arabicText" to Schema.string(description = "Accurate Arabic text of the ayah with diacritics"),
                        "banglaTranslation" to Schema.string(description = "Clear authentic Bengali translation"),
                        "relevanceNote" to Schema.string(description = "Short note explaining how it relates to the topic")
                    )
                ),
                description = "8 to 12 most important Quranic ayahs for this topic."
            )
        )
    )

    private val hadithListSchema = Schema.obj(
        properties = mapOf(
            "totalSummaryBn" to Schema.string(
                description = "Summary of how extensively this topic appears in authentic Hadith literature, in Bengali."
            ),
            "hadiths" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "bookNameBn" to Schema.string(description = "Hadith book name in Bengali e.g. সহীহ বুখারী"),
                        "referenceNumber" to Schema.string(description = "Hadith number / chapter reference"),
                        "narratorBn" to Schema.string(description = "Companion narrator name in Bengali"),
                        "arabicText" to Schema.string(description = "Authentic Arabic text of the Hadith"),
                        "banglaTranslation" to Schema.string(description = "Clear accurate Bengali translation"),
                        "gradingBn" to Schema.string(description = "Authenticity grade e.g. সহীহ / হাসান"),
                        "contextNote" to Schema.string(description = "Detailed Bengali explanation (ব্যাখ্যা) and key lesson (3-4 sentences)")
                    )
                ),
                description = "7 to 10 authentic Hadiths from Sihah Sittah and Musnad Ahmad on this topic with Arabic, Bengali translation, and Bengali explanation."
            )
        )
    )

    private val otherReligionsSchema = Schema.obj(
        properties = mapOf(
            "crossReligionSummaryBn" to Schema.string(
                description = "Overview comparing how frequently and where this concept appears across major world religions, in Bengali."
            ),
            "pageNoteBn" to Schema.string(
                description = "Transparent note in Bengali stating that print page numbers vary by edition so chapter/verse/shloka references are authoritative."
            ),
            "stats" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "religionNameBn" to Schema.string(description = "Religion name in Bengali e.g. খ্রিস্টধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম, ইহুদিধর্ম, শিখধর্ম"),
                        "mentionCountSummary" to Schema.string(description = "Approximate number of places/mentions in Bengali"),
                        "keyBooksBn" to Schema.string(description = "Main books where it appears")
                    )
                ),
                description = "Summary counts across 4 to 5 religions."
            ),
            "references" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "religionNameBn" to Schema.string(description = "Religion name in Bengali"),
                        "bookNameBn" to Schema.string(description = "Scripture/book name in Bengali"),
                        "chapterVerseShloka" to Schema.string(description = "Exact Book, Chapter, Verse/Shloka/Mantra reference"),
                        "pageOrEditionNote" to Schema.string(description = "Common standard edition/volume/section/approximate page range note in Bengali"),
                        "originalOrTranslit" to Schema.string(description = "Key original phrase or transliteration if known, otherwise empty string"),
                        "banglaMeaning" to Schema.string(description = "Accurate Bengali translation/meaning"),
                        "explanationBn" to Schema.string(description = "Scholarly comparative explanation with Quran in Bengali")
                    )
                ),
                description = "8 to 12 verified cross-religious scriptural references."
            )
        )
    )

    private fun jsonModel(modelName: String, level: ThinkingLevel, schema: Schema, instruction: String): GenerativeModel =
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

    private val primaryAyahModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            ayahListSchema,
            "আপনি একজন নির্ভরযোগ্য কুরআন গবেষক। প্রদত্ত বিষয়ের ওপর কুরআনে মোট আনুমানিক কতবার/কতটি আয়াতে আলোচনা হয়েছে তা উল্লেখ করে সর্বাধিক গুরুত্বপূর্ণ ৮-১২টি প্রামাণিক আয়াত আরবি হরকতসহ ও স্পষ্ট বাংলা অর্থসহ JSON আকারে দিন। কখনোই ভুয়া সূরা বা আয়াত নম্বর বানাবেন না।"
        )
    }

    private val fallbackAyahModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            ayahListSchema,
            "আপনি একজন নির্ভরযোগ্য কুরআন গবেষক। প্রদত্ত বিষয়ের ওপর কুরআনে মোট আনুমানিক কতবার/কতটি আয়াতে আলোচনা হয়েছে তা উল্লেখ করে সর্বাধিক গুরুত্বপূর্ণ ৮-১২টি প্রামাণিক আয়াত আরবি হরকতসহ ও স্পষ্ট বাংলা অর্থসহ JSON আকারে দিন। কখনোই ভুয়া সূরা বা আয়াত নম্বর বানাবেন না।"
        )
    }

    private val primaryHadithModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            hadithListSchema,
            "আপনি একজন নির্ভরযোগ্য হাদীস গবেষক। প্রদত্ত বিষয়ের ওপর সিহাহ সিত্তাহ (সহীহ বুখারী, সহীহ মুসলিম, সুনানে আবু দাউদ, জামে তিরমিযী, সুনানে নাসাঈ, সুনানে ইবনে মাজাহ) এবং মুসনাদ আহমদ ইবনে হাম্বল থেকে প্রামাণিক ৬-৮টি হাদীস দিন। প্রতিটি হাদীসে অবশ্যই পূর্ণাঙ্গ আরবি মূলপাঠ (arabicText), সাহাবী রাবীর নাম, রেফারেন্স নম্বর, সহীহ/হাসান মান, স্পষ্ট বাংলা অনুবাদ (banglaTranslation) এবং বিস্তারিত বাংলা ব্যাখ্যা ও শিক্ষা (contextNote) থাকতে হবে—কোনো ঘর ফাঁকা রাখবেন না।"
        )
    }

    private val fallbackHadithModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            hadithListSchema,
            "আপনি একজন নির্ভরযোগ্য হাদীস গবেষক। প্রদত্ত বিষয়ের ওপর সিহাহ সিত্তাহ (সহীহ বুখারী, সহীহ মুসলিম, সুনানে আবু দাউদ, জামে তিরমিযী, সুনানে নাসাঈ, সুনানে ইবনে মাজাহ) এবং মুসনাদ আহমদ ইবনে হাম্বল থেকে প্রামাণিক ৬-৮টি হাদীস দিন। প্রতিটি হাদীসে অবশ্যই পূর্ণাঙ্গ আরবি মূলপাঠ (arabicText), সাহাবী রাবীর নাম, রেফারেন্স নম্বর, সহীহ/হাসান মান, স্পষ্ট বাংলা অনুবাদ (banglaTranslation) এবং বিস্তারিত বাংলা ব্যাখ্যা ও শিক্ষা (contextNote) থাকতে হবে—কোনো ঘর ফাঁকা রাখবেন না।"
        )
    }

    private val primaryReligionModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            otherReligionsSchema,
            "আপনি একজন নিরপেক্ষ, শ্রদ্ধাশীল ও প্রাজ্ঞ তুলনামূলক ধর্মতত্ত্ব গবেষক (ড. জাকির নায়েক ধাঁচে তথ্যনির্ভর)। প্রদত্ত কুরআনিক বিষয়টি বাইবেল (পুরাতন ও নতুন নিয়ম), হিন্দু ধর্মগ্রন্থ (বেদ, উপনিষদ, গীতা, পুরাণ), বৌদ্ধ ধর্মগ্রন্থ (ত্রিপিটক, ধম্মপদ), ইহুদি ধর্মগ্রন্থ (তওরাত/তালমুদ) ও শিখ গুরু গ্রন্থ সাহিবে কোথায় ও কতবার আলোচিত হয়েছে তার প্রামাণিক তালিকা JSON আকারে দিন। পৃষ্ঠা নম্বর মুদ্রণ সংস্করণভেদে বদলায়—তাই সঠিক অধ্যায়, আয়াত/শ্লোক ও সাধারণ খণ্ড/অংশ উল্লেখ করে স্বচ্ছ নোট দিন।"
        )
    }

    private val fallbackReligionModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            otherReligionsSchema,
            "আপনি একজন নিরপেক্ষ, শ্রদ্ধাশীল ও প্রাজ্ঞ তুলনামূলক ধর্মতত্ত্ব গবেষক (ড. জাকির নায়েক ধাঁচে তথ্যনির্ভর)। প্রদত্ত কুরআনিক বিষয়টি বাইবেল (পুরাতন ও নতুন নিয়ম), হিন্দু ধর্মগ্রন্থ (বেদ, উপনিষদ, গীতা, পুরাণ), বৌদ্ধ ধর্মগ্রন্থ (ত্রিপিটক, ধম্মপদ), ইহুদি ধর্মগ্রন্থ (তওরাত/তালমুদ) ও শিখ গুরু গ্রন্থ সাহিবে কোথায় ও কতবার আলোচিত হয়েছে তার প্রামাণিক তালিকা JSON আকারে দিন। পৃষ্ঠা নম্বর মুদ্রণ সংস্করণভেদে বদলায়—তাই সঠিক অধ্যায়, আয়াত/শ্লোক ও সাধারণ খণ্ড/অংশ উল্লেখ করে স্বচ্ছ নোট দিন।"
        )
    }

    private fun tafsirModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি আল-হাক্ক অ্যাপের তাফসীর বিশারদ। ব্যবহারকারীর নির্বাচিত কুরআনিক আয়াতের ওপর " +
                        "ইমাম ইবনে কাসীর (রহ.)-এর প্রসিদ্ধ 'তাফসীর ইবনে কাসীর'-এর আলোকে বিস্তারিত, প্রামাণিক ও " +
                        "প্রাঞ্জল বাংলা ব্যাখ্যা প্রদান করুন। প্রতিটি তাফসীর নিচের শিরোনামে সাজান:\n" +
                        "### ১. আয়াতের শানে নুযূল ও প্রেক্ষাপট\n" +
                        "### ২. গুরুত্বপূর্ণ শব্দের অর্থ\n" +
                        "### ৩. বিস্তারিত তাফসীর ইবনে কাসীর (সংশ্লিষ্ট অন্যান্য আয়াত, হাদীস ও সাহাবী-তাবেঈদের মতামতসহ)\n" +
                        "### ৪. আয়াত থেকে প্রাপ্ত শিক্ষা ও দৈনন্দিন আমল\n" +
                        "কোনো ভুয়া হাদীস নম্বর বা অসত্য বর্ণনা যোগ করবেন না।"
                )
            }
        )

    private val primaryTafsirModel by lazy { tafsirModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackTafsirModel by lazy { tafsirModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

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

    suspend fun fetchAyahListJson(topic: QuranTopicItem): String {
        val prompt = """
            কুরআনিক বিষয় #${topic.number}: ${topic.titleBn} (${topic.titleEn})
            বিভাগ: ${topic.category.labelBn}
            প্রধান সূত্র: সূরা ${topic.keyRef}

            এই বিষয়টি পবিত্র কুরআনে মোট আনুমানিক কতবার বা কতটি আয়াতে আলোচিত হয়েছে তা উল্লেখ করুন এবং সবচেয়ে গুরুত্বপূর্ণ ৮ থেকে ১২টি আয়াত (আরবি ও বাংলা অর্থসহ) দিন।
        """.trimIndent()
        return runWithFallback(primaryAyahModel, fallbackAyahModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
    }

    suspend fun fetchHadithListJson(topic: QuranTopicItem): String {
        val prompt = """
            কুরআনিক বিষয় #${topic.number}: ${topic.titleBn} (${topic.titleEn})
            বিভাগ: ${topic.category.labelBn}

            এই বিষয়ের ওপর সিহাহ সিত্তাহ (বুখারী, মুসলিম, আবু দাউদ, তিরমিযী, নাসাঈ, ইবনে মাজাহ) ও মুসনাদ আহমদ থেকে সবচেয়ে নির্ভরযোগ্য ও প্রাসঙ্গিক ৭ থেকে ১০টি সহীহ/হাসান হাদীস মূল আরবি পাঠ, সাহাবীর নাম, গ্রন্থের নাম, হাদীস নম্বর, বিশুদ্ধতার মান, বাংলা অনুবাদ ও বাংলা ব্যাখ্যাসহ দিন।
        """.trimIndent()
        return runWithFallback(primaryHadithModel, fallbackHadithModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
    }

    suspend fun fetchOtherReligionsJson(topic: QuranTopicItem): String {
        val prompt = """
            কুরআনিক বিষয় #${topic.number}: ${topic.titleBn} (${topic.titleEn})
            কুরআনের প্রধান সূত্র: সূরা ${topic.keyRef}

            এই একই শিক্ষা বা বক্তব্য বিশ্বের অন্যান্য প্রধান ধর্মগ্রন্থগুলোতে (বাইবেল, বেদ/উপনিষদ/গীতা/পুরাণ, বৌদ্ধ ত্রিপিটক/ধম্মপদ, ইহুদি তওরাত/তালমুদ, শিখ গুরু গ্রন্থ সাহিব) কোথায় এবং আনুমানিক কতবার উল্লেখ করা হয়েছে তার বিস্তারিত তালিকা দিন—গ্রন্থের নাম, অধ্যায়, আয়াত/শ্লোক, প্রচলিত সংস্করণ/খণ্ড/পৃষ্ঠা নোট, অর্থ ও ব্যাখ্যাসহ।
        """.trimIndent()
        return runWithFallback(primaryReligionModel, fallbackReligionModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
    }

    suspend fun streamTafsirIbnKathir(
        topicTitle: String,
        ayah: QuranAyahEntry,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            বিষয়: $topicTitle
            সূরা: ${ayah.surahNameBn} (সূরা নং ${ayah.surahNumber}), আয়াত: ${ayah.ayahNumber}
            আরবি আয়াত: ${ayah.arabicText}
            বাংলা অনুবাদ: ${ayah.banglaTranslation}

            অনুগ্রহ করে এই আয়াতের পূর্ণাঙ্গ ও বিস্তারিত 'তাফসীর ইবনে কাসীর' (বাংলায়) উপস্থাপন করুন—শানে নুযূল, শব্দার্থ, ইবনে কাসীরের মূল ব্যাখ্যা, সংশ্লিষ্ট আয়াত-হাদীস, সাহাবীদের মতামত এবং বাস্তব জীবনের শিক্ষাসহ।
        """.trimIndent()
        return runWithFallback(primaryTafsirModel, fallbackTafsirModel) { model ->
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
}
