package com.example.ai

import android.util.Log
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.TafsirScholar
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

private const val TAG = "ScholarlySearchAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

class ScholarlySearchAiService {

    private val gradedHadithSchema = Schema.obj(
        properties = mapOf(
            "summaryBn" to Schema.string(description = "Summary of how authentic and weak/fabricated narrations relate to this ayah, in Bengali."),
            "cautionNoteBn" to Schema.string(description = "Clear warning noting that only Sahih and Hasan are binding proofs; Daif and Mawdu are listed purely for awareness and verification."),
            "hadiths" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "bookNameBn" to Schema.string(description = "Hadith book name in Bengali e.g. সহীহ বুখারী, জামে তিরমিযী, তাফসীর ইবনে কাসীর / মুসনাদ আহমদ"),
                        "chapterBn" to Schema.string(description = "Chapter/Kitab name in Bengali"),
                        "hadithNumber" to Schema.string(description = "Hadith number or reference note"),
                        "narratorBn" to Schema.string(description = "Narrator/Sahabi name in Bengali"),
                        "gradeCategory" to Schema.string(description = "MUST be one of: SAHIH, HASAN, DAIF, MAWDU"),
                        "gradeBadgeBn" to Schema.string(description = "Bengali grade label e.g. সহীহ, হাসান, যঈফ, জাল/মওযূ"),
                        "arabicText" to Schema.string(description = "Arabic matn of the narration (or short authentic Arabic segment if long)"),
                        "banglaTranslation" to Schema.string(description = "Accurate Bengali translation"),
                        "gradingReasonBn" to Schema.string(description = "Why scholars graded it Sahih, Hasan, Daif, or Mawdu (e.g. chain issue or authenticity source)"),
                        "explanationBn" to Schema.string(description = "Bengali explanation showing how it connects to this ayah")
                    )
                ),
                description = "Include 4-6 authentic (SAHIH/HASAN) related hadiths. If genuinely well-known weak (DAIF) or fabricated (MAWDU) narrations are circulated about this ayah/topic, include 1-3 clearly labeled with DAIF or MAWDU and explain why; NEVER fabricate fake hadith numbers."
            )
        )
    )

    private val allReligionsSchema = Schema.obj(
        properties = mapOf(
            "topicTitleBn" to Schema.string(description = "Clear normalized Bengali topic title"),
            "overviewBn" to Schema.string(description = "Concise balanced 2-3 sentence overview in Bengali comparing how this concept appears across Islam and major world religions."),
            "countNoteBn" to Schema.string(description = "Concise 1-2 sentence Bengali note explaining exact vs approximate counts and original-language root/translation variations."),
            "pageNoteBn" to Schema.string(description = "One-sentence Bengali note explaining print pages vary by edition so chapter/verse/shloka references are authoritative."),
            "mentionCounts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "religionBn" to Schema.string(description = "MUST be one of: ইসলাম, খ্রিস্টধর্ম, ইহুদিধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম, শিখধর্ম"),
                        "mentionCountBn" to Schema.string(description = "Short Bengali count label, e.g. '৬৯ বার', 'প্রায় ১৪৫+ বার', or 'ধারণাগত উল্লেখ'"),
                        "mentionCountNumeric" to Schema.integer(description = "Non-negative integer representing the exact or conservative approximate count for bars (0 if none or purely conceptual)"),
                        "accuracyTypeBn" to Schema.string(description = "MUST be one of: সঠিক গণনা, আনুমানিক, ধারণাগত উল্লেখ, সরাসরি উল্লেখ নেই"),
                        "primaryScripturesBn" to Schema.string(description = "Short scripture breakdown, e.g. 'কুরআন (~৬৭) • হাদীস (বহু)'"),
                        "locationsSummaryBn" to Schema.string(description = "Concise Bengali list (max 12 words) of key books/surahs/chapters where this topic appears")
                    )
                ),
                description = "EXACTLY 6 concise items in order: ইসলাম, খ্রিস্টধর্ম, ইহুদিধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম, শিখধর্ম. Use 'সঠিক গণনা' only for well-established counts; otherwise honestly use 'আনুমানিক' or 'ধারণাগত উল্লেখ'."
            ),
            "references" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "religionBn" to Schema.string(description = "ইসলাম, খ্রিস্টধর্ম, ইহুদিধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম, বা শিখধর্ম"),
                        "scriptureNameBn" to Schema.string(description = "Exact scripture/book name in Bengali"),
                        "chapterVerseShloka" to Schema.string(description = "Exact book, chapter, verse/shloka/mantra reference"),
                        "editionPageNote" to Schema.string(description = "Brief edition/section/chapter context in Bengali"),
                        "originalOrTranslit" to Schema.string(description = "Short original Arabic/Hebrew/Sanskrit/Pali/Punjabi phrase or transliteration"),
                        "banglaMeaning" to Schema.string(description = "Concise accurate Bengali translation"),
                        "detailedExplanationBn" to Schema.string(description = "Concise 1-2 sentence respectful scholarly explanation in Bengali"),
                        "islamComparisonBn" to Schema.string(description = "Concise 1 sentence comparison with Islamic teaching from Quran & Sunnah")
                    )
                ),
                description = "6 to 8 concise authentic references total: 2-3 from Islam (Quran/Hadith) and 1 each from Christianity, Judaism, Hinduism, Buddhism, and Sikhism."
            )
        )
    )

    private val religionDeepDiveSchema = Schema.obj(
        properties = mapOf(
            "topicTitleBn" to Schema.string(description = "Clear normalized Bengali topic title"),
            "religionBn" to Schema.string(description = "Target religion name in Bengali"),
            "mentionCountBn" to Schema.string(description = "Mention count summary in Bengali"),
            "accuracyTypeBn" to Schema.string(description = "সঠিক গণনা, আনুমানিক, বা ধারণাগত উল্লেখ"),
            "scripturesOverviewBn" to Schema.string(description = "Comprehensive 3-5 sentence scholarly overview in Bengali explaining where and how this topic appears across all primary scriptures of this religion."),
            "chapterBreakdownSummaryBn" to Schema.string(description = "Detailed book/surah/chapter-wise count & location breakdown in Bengali."),
            "occurrences" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "religionBn" to Schema.string(description = "Target religion name in Bengali"),
                        "scriptureNameBn" to Schema.string(description = "Specific scripture/book/surah name in Bengali"),
                        "chapterVerseShloka" to Schema.string(description = "Exact book, chapter, surah, ayah/verse/shloka reference"),
                        "editionPageNote" to Schema.string(description = "Chapter/theme or edition note in Bengali"),
                        "originalOrTranslit" to Schema.string(description = "Authentic original script (Arabic/Hebrew/Sanskrit/Pali/Gurmukhi) or transliteration"),
                        "banglaMeaning" to Schema.string(description = "Full accurate Bengali translation of the verse/hadith/passage"),
                        "detailedExplanationBn" to Schema.string(description = "Rich 2-4 sentence detailed explanation & context in Bengali so the reader understands every nuance."),
                        "islamComparisonBn" to Schema.string(description = "Respectful 1-2 sentence comparative insight with Quran and Sunnah.")
                    )
                ),
                description = "Provide 8 to 14 distinct, authentic key occurrences across this religion's primary scriptures where the topic appears, covering different books/surahs/chapters with rich Bengali translation and detailed explanation."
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

    private fun tafsirScholarModel(modelName: String, level: ThinkingLevel, scholar: TafsirScholar): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি আল-হাক্ক অ্যাপের অভিজ্ঞ তাফসীর বিশারদ। ব্যবহারকারীর নির্বাচিত কুরআনিক আয়াতের ওপর " +
                        "${scholar.authorBn}-এর প্রসিদ্ধ 'তাফসীর ${scholar.nameBn}' (${scholar.styleBn})-এর আলোকে " +
                        "বিস্তারিত, প্রামাণিক ও প্রাঞ্জল বাংলা ব্যাখ্যা প্রদান করুন। প্রতিটি তাফসীর নিচের শিরোনামে সাজান:\n" +
                        "### ১. আয়াতের শানে নুযূল ও প্রেক্ষাপট\n" +
                        "### ২. গুরুত্বপূর্ণ শব্দের অর্থ\n" +
                        "### ৩. বিস্তারিত তাফসীর ${scholar.nameBn}\n" +
                        "### ৪. আয়াত থেকে প্রাপ্ত শিক্ষা ও দৈনন্দিন আমল\n" +
                        "কখনোই ভুয়া হাদীস নম্বর বা অসত্য বর্ণনা যোগ করবেন না।"
                )
            }
        )

    private val primaryGradedHadithModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            gradedHadithSchema,
            "আপনি একজন সতর্ক ও নিরপেক্ষ হাদীস গবেষক (মুহাদ্দিস দৃষ্টিভঙ্গি)। প্রদত্ত কুরআনিক আয়াতটি সম্পর্কে সংশ্লিষ্ট হাদীসগুলো গ্রন্থের নাম, অধ্যায়, হাদীস নম্বর, সাহাবী রাবী, আরবি পাঠ, বাংলা অনুবাদ, ব্যাখ্যা এবং স্পষ্ট মানসহ (SAHIH / HASAN / DAIF / MAWDU) JSON আকারে দিন। বিশেষভাবে: কোনো সহীহ/হাসান হাদীসকে ভুল মান দেবেন না এবং কোনো যঈফ বা জাল বর্ণনা কেবল তখনই উল্লেখ করবেন যখন সেটি সত্যিই এই আয়াত বা প্রসঙ্গে সমাজে/তাফসীরে প্রচলিত থাকে—তাতে অবশ্যই স্পষ্টভাবে DAIF বা MAWDU লিখে তার দুর্বলতা/জাল হওয়ার কারণ উল্লেখ করবেন। যদি এই আয়াত সম্পর্কে কোনো জাল হাদীস প্রসিদ্ধ না থাকে, তবে জোর করে বানাবেন না।"
        )
    }

    private val fallbackGradedHadithModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            gradedHadithSchema,
            "আপনি একজন সতর্ক ও নিরপেক্ষ হাদীস গবেষক। প্রদত্ত কুরআনিক আয়াত সম্পর্কে সংশ্লিষ্ট সহীহ, হাসান এবং প্রচলিত থাকলে সতর্কতামূলকভাবে যঈফ বা জাল বর্ণনাগুলো স্পষ্ট সনদ-বিশ্লেষণসহ JSON আকারে দিন। কখনোই ভুয়া হাদীস বানাবেন না।"
        )
    }

    private val primaryAllRelModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            allReligionsSchema,
            "আপনি একজন নিরপেক্ষ, শ্রদ্ধাশীল ও প্রাজ্ঞ তুলনামূলক ধর্মতত্ত্ব গবেষক। ব্যবহারকারী যেকোনো ইসলামি বা ধর্মতাত্ত্বিক বিষয় বাংলা, ইংরেজি, আরবি বা বাংলিশে লিখলে সেই বিষয়টি ইসলাম (কুরআন ও হাদীস), খ্রিস্টধর্ম (বাইবেল), ইহুদিধর্ম (তাওরাত/তানাখ), হিন্দুধর্ম (বেদ, উপনিষদ, গীতা), বৌদ্ধধর্ম (ত্রিপিটক/ধম্মপদ) ও শিখধর্ম (গুরু গ্রন্থ সাহিব)—প্রতিটিতে মোট কতবার (সঠিক বা আনুমানিক গণনা) এবং কোথায় কোথায় বলা হয়েছে তার প্রামাণিক পরিসংখ্যান, রেফারেন্স, অর্থ, ব্যাখ্যা ও ইসলামের সাথে তুলনা JSON আকারে দিন। কখনোই অজানা সংখ্যায় মিথ্যা 'সঠিক গণনা' দাবি করবেন না—সুনিশ্চিত কনকরড্যান্স/কুরআনের প্রসিদ্ধ সংখ্যা ছাড়া সততার সাথে 'আনুমানিক' বা 'ধারণাগত উল্লেখ' লিখবেন।"
        )
    }

    private val fallbackAllRelModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            allReligionsSchema,
            "আপনি একজন নিরপেক্ষ ও শ্রদ্ধাশীল তুলনামূলক ধর্মতত্ত্ব গবেষক। প্রদত্ত বিষয়টি ইসলামসহ বিশ্বের প্রধান ৬টি ধর্মগ্রন্থে কতবার (সঠিক/আনুমানিক) ও কোথায় কোথায় বর্ণিত হয়েছে তার প্রামাণিক গণনা ও রেফারেন্স তালিকা JSON আকারে দিন। অসত্য সংখ্যা বানাবেন না।"
        )
    }

    private val primaryDeepDiveModel by lazy {
        jsonModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            religionDeepDiveSchema,
            "আপনি আল-হাক্ক অ্যাপের একজন অভিজ্ঞ ও নিরপেক্ষ তুলনামূলক ধর্মতত্ত্ব গবেষক। ব্যবহারকারী একটি নির্দিষ্ট ধর্মের ওপর ক্লিক করে জানতে চেয়েছেন: সেই ধর্মের ধর্মগ্রন্থগুলোতে (যেমন ইসলামের জন্য কুরআন ও হাদীস, খ্রিস্টধর্মের জন্য ওল্ড ও নিউ টেস্টামেন্ট/বাইবেল, ইহুদিধর্মের জন্য তানাখ/তাওরাত, হিন্দুধর্মের জন্য বেদ-উপনিষদ-গীতা-পুরাণ, বৌদ্ধধর্মের জন্য ত্রিপিটক-ধম্মপদ, শিখধর্মের জন্য গুরু গ্রন্থ সাহিব) প্রদত্ত বিষয়টি কোথায় কোথায় কতবার এসেছে—তার সব গুরুত্বপূর্ণ উদ্ধৃতি, মূল পাঠ, পূর্ণাঙ্গ বাংলা অনুবাদ, বিস্তারিত ২–৪ বাক্যের ব্যাখ্যা ও ইসলামের সাথে তুলনা JSON আকারে দিন। কখনোই ভুয়া বা মনগড়া শ্লোক/আয়াত নম্বর বানাবেন না।"
        )
    }

    private val fallbackDeepDiveModel by lazy {
        jsonModel(
            "gemini-4-hydrogen",
            ThinkingLevel.LOW,
            religionDeepDiveSchema,
            "আপনি একজন প্রাজ্ঞ তুলনামূলক ধর্মতত্ত্ব গবেষক। প্রদত্ত ধর্মগ্রন্থসমূহে নির্ধারিত বিষয়টি কোথায় কোথায় এসেছে তার ৮–১২টি প্রামাণিক উদ্ধৃতি, মূল পাঠ, বাংলা অনুবাদ, বিস্তারিত ব্যাখ্যা ও ইসলামের সাথে তুলনা JSON আকারে দিন।"
        )
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf(
                    "unavailable",
                    "overloaded",
                    "high demand",
                    "resource exhausted",
                    "resource_exhausted",
                    "quota",
                    "rate limit",
                    "too many requests",
                    "deadline exceeded"
                ).any { it in msg }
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
            Log.w(TAG, "Primary transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(model: GenerativeModel, prompt: String): String {
        val buf = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buf.append(delta)
            }
        }
        return buf.toString()
    }

    suspend fun streamTafsirByScholar(
        scholar: TafsirScholar,
        topicTitle: String,
        ayah: QuranAyahEntry,
        onChunk: (String) -> Unit
    ): String {
        val primary = tafsirScholarModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, scholar)
        val fallback = tafsirScholarModel("gemini-4-hydrogen", ThinkingLevel.LOW, scholar)
        val prompt = """
            তাফসীর গ্রন্থ: তাফসীর ${scholar.nameBn} (${scholar.authorBn})
            বিষয়: $topicTitle
            সূরা: ${ayah.surahNameBn} (সূরা নং ${ayah.surahNumber}), আয়াত: ${ayah.ayahNumber}
            আরবি আয়াত: ${ayah.arabicText}
            বাংলা অনুবাদ: ${ayah.banglaTranslation}

            অনুগ্রহ করে এই আয়াতের পূর্ণাঙ্গ ও প্রামাণিক 'তাফসীর ${scholar.nameBn}' বাংলায় উপস্থাপন করুন।
        """.trimIndent()
        return runWithFallback(primary, fallback) { model ->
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

    suspend fun fetchAyahGradedHadithsJson(ayah: QuranAyahEntry): String {
        val prompt = """
            সূরা: ${ayah.surahNameBn} (সূরা নং ${ayah.surahNumber}), আয়াত: ${ayah.ayahNumber}
            আরবি আয়াত: ${ayah.arabicText}
            বাংলা অনুবাদ: ${ayah.banglaTranslation}

            এই আয়াতটি (এবং এর মূল শিক্ষা/শানে নুযূল) সম্পর্কে সংশ্লিষ্ট হাদীসগুলো দিন—গ্রন্থের নাম, অধ্যায়, হাদীস নম্বর, সাহাবী রাবী, পূর্ণাঙ্গ আরবি পাঠ, বাংলা অনুবাদ, ব্যাখ্যা এবং বিশুদ্ধতার মানসহ (SAHIH / HASAN এবং সত্যিই প্রচলিত থাকলে সতর্কতামূলক DAIF বা MAWDU বর্ণনা কারণসহ)।
        """.trimIndent()
        return runWithFallback(primaryGradedHadithModel, fallbackGradedHadithModel) { model ->
            streamJson(model, prompt)
        }
    }

    suspend fun fetchAllReligionsSearchJson(query: String): String {
        val prompt = """
            বিষয়: $query

            এই বিষয়টি ইসলাম (কুরআন ও হাদীস) সহ বিশ্বের প্রধান ৬টি ধর্মে (ইসলাম, খ্রিস্টধর্ম, ইহুদিধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম ও শিখধর্ম) কোথায় কোথায় ও কতবার বলা হয়েছে তা সংক্ষিপ্ত কিন্তু প্রামাণিকভাবে দিন:
            ১) mentionCounts: ঠিক ৬টি ধর্মের প্রতিটিতেই কতবার উল্লেখ আছে (বাংলায় + সংখ্যার মান), মানের ধরন ('সঠিক গণনা' / 'আনুমানিক' / 'ধারণাগত উল্লেখ' / 'সরাসরি উল্লেখ নেই'), সংক্ষিপ্ত গ্রন্থভিত্তিক বিভাজন ও মূল সূরা/অধ্যায়/গ্রন্থের নাম (সর্বোচ্চ ১২ শব্দ)।
            ২) countNoteBn ও overviewBn: সংক্ষিপ্ত ও স্পষ্ট (১–৩ বাক্য)।
            ৩) references: মোট ৬–৮টি প্রামাণিক ও সংক্ষিপ্ত রেফারেন্স (ইসলামের ২–৩টি কুরআন/হাদীস এবং বাকি ৫টি ধর্ম থেকে ১টি করে)। প্রতিটি ব্যাখ্যা ১–২ বাক্য ও তুলনা ১ বাক্যের মধ্যে রাখুন।
        """.trimIndent()
        return runWithFallback(primaryAllRelModel, fallbackAllRelModel) { model ->
            streamJson(model, prompt)
        }
    }

    suspend fun fetchAyahOtherReligionsJson(ayah: QuranAyahEntry, topicTitle: String): String {
        val prompt = """
            পবিত্র কুরআনের আয়াত: সূরা ${ayah.surahNameBn} (${ayah.surahNumber}:${ayah.ayahNumber})
            আরবি: ${ayah.arabicText}
            বাংলা অনুবাদ: ${ayah.banglaTranslation}
            প্রসঙ্গ: $topicTitle

            এই আয়াতটির মূল শিক্ষা/বিষয়বস্তু অন্যান্য প্রধান ধর্মগুলোতে (খ্রিস্টধর্ম, ইহুদিধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম, শিখধর্ম ও ইসলামসহ মোট ৬টি ধর্ম) কোথায় কোথায় ও কতবার বলা হয়েছে তা সম্পূর্ণ প্রামাণিক ও সম্মানজনকভাবে দিন:
            ১) topicTitleBn: আয়াতটির মূল শিক্ষার সংক্ষিপ্ত বাংলা শিরোনাম (যেমন: "${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber} — মূল শিক্ষা")।
            ২) mentionCounts: ঠিক ৬টি ধর্মের প্রতিটিতেই (ইসলাম, খ্রিস্টধর্ম, ইহুদিধর্ম, হিন্দুধর্ম, বৌদ্ধধর্ম, শিখধর্ম) কতবার উল্লেখ আছে (বাংলায় + সংখ্যার মান), মানের ধরন ('সঠিক গণনা' / 'আনুমানিক' / 'ধারণাগত উল্লেখ' / 'সরাসরি উল্লেখ নেই'), মূল গ্রন্থের নাম এবং কোন কোন অধ্যায়/শ্লোক/সূরায় উল্লেখ আছে।
            ৩) countNoteBn ও overviewBn: স্পষ্ট ও সংক্ষিপ্ত (১–৩ বাক্য)।
            ৪) references: মোট ৬–১০টি প্রামাণিক উদ্ধৃতি (ইসলামের এই আয়াত ও সংশ্লিষ্ট ১টি হাদীসসহ খ্রিস্ট, ইহুদি, হিন্দু, বৌদ্ধ ও শিখ ধর্ম থেকে ১–২টি করে)। প্রতিটি উদ্ধৃতিতে মূল পাঠ/ইংরেজি, পূর্ণাঙ্গ বাংলা অর্থ, ২ বাক্যের বাংলা ব্যাখ্যা ও ইসলামের সাথে তুলনা অবশ্যই দেবেন।
        """.trimIndent()
        return runWithFallback(primaryAllRelModel, fallbackAllRelModel) { model ->
            streamJson(model, prompt)
        }
    }

    suspend fun fetchReligionDeepDiveJson(
        query: String,
        religionBn: String,
        mentionCountHint: String,
        locationsHint: String
    ): String {
        val prompt = """
            বিষয়: $query
            নির্বাচিত ধর্ম: $religionBn
            পূর্ববর্তী উল্লেখ সংখ্যা: $mentionCountHint
            প্রাথমিক সূত্র: $locationsHint

            অনুগ্রহ করে শুধুমাত্র '$religionBn'-এর প্রামাণিক ধর্মগ্রন্থগুলোতে '$query' বিষয়টি কোথায় কোথায়, কোন কোন সূরা/গ্রন্থ/অধ্যায়/আয়াত/শ্লোকে কতবার আলোচিত হয়েছে তার পূর্ণাঙ্গ ও বিস্তারিত সংকলন দিন:
            ১) scripturesOverviewBn: এই ধর্মে বিষয়টি কীভাবে ও কোন কোন মূল গ্রন্থে কতবার আলোচিত হয়েছে তার ৩–৫ বাক্যের প্রাঞ্জল ও প্রামাণিক বিশ্লেষণ।
            ২) chapterBreakdownSummaryBn: অধ্যায়, সূরা বা গ্রন্থভিত্তিক উল্লেখের সংক্ষিপ্ত বিন্যাস (যেমন কোন সূরা/অধ্যায়ে কতবার বা কোন কোন স্থানে)।
            ৩) occurrences: ৮ থেকে ১৪টি ভিন্ন ভিন্ন প্রামাণিক উদ্ধৃতি (সূরা/অধ্যায়/আয়াত/শ্লোক নম্বর, মূল আরবি/হিব্রু/সংস্কৃত/পালি/গুরুমুখী বা ইংরেজি পাঠ, পূর্ণাঙ্গ বাংলা অনুবাদ, ২–৪ বাক্যের বিস্তারিত ব্যাখ্যা ও প্রেক্ষাপট, এবং ইসলামের সাথে তুলনা)।
        """.trimIndent()
        return runWithFallback(primaryDeepDiveModel, fallbackDeepDiveModel) { model ->
            streamJson(model, prompt)
        }
    }
}
