package com.example.ai

import android.util.Log
import com.example.data.islamic.ArRaheeqChapter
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

private const val TAG = "SeerahBookAiService"
private const val PRIMARY_TIMEOUT_MS = 16_000L
private const val FALLBACK_TIMEOUT_MS = 28_000L

class SeerahBookAiService {

    private val chapterSchema = Schema.obj(
        properties = mapOf(
            "chapterSummaryBn" to Schema.string(description = "Rich overview of this chapter in Bengali aligned with Ar-Raheeq Al-Makhtum."),
            "historicalNoteBn" to Schema.string(description = "Date, Hijri/CE period, and primary Seerah source context."),
            "keyTakeawaysBn" to Schema.string(description = "3-4 bulleted core spiritual and practical lessons for Muslims today."),
            "isChapterEnd" to Schema.boolean(description = "True if the entire chapter events have been completely covered by this batch, false if more sections follow."),
            "sections" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "headingBn" to Schema.string(description = "Clear sub-chapter heading in Bengali following Al-Mubarakpuri's Ar-Raheeq Al-Makhtum"),
                        "bodyBn" to Schema.string(description = "Detailed, deeply engaging narrative paragraphs in clean fluent Bengali with historical accuracy (at least 120-200 words per section so it reads like the actual book)"),
                        "referenceBn" to Schema.string(description = "Authentic references cited (Quran surah/ayah, Sahih Bukhari/Muslim/Tirmidhi, Ibn Hisham, Ar-Raheeq chapter note)")
                    )
                ),
                description = "Return 4 to 6 rich, chronological book sections without skipping any major event of the requested batch."
            )
        )
    )

    private fun jsonModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chapterSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "আপনি আল-হাক্ক অ্যাপের একজন প্রখ্যাত সীরাত গবেষক। আল্লামা সফিউর রহমান মুবারকপুরী (রহ.) রচিত বিশ্বনন্দিত গ্রন্থ " +
                        "'আর-রাহীকুল মাখতূম' (الرحيق المختوم) অনুসরণে প্রতিটি অধ্যায়ের সম্পূর্ণ ধারাবাহিক বিবরণ প্রাঞ্জল, হৃদয়গ্রাহী ও সাহিত্যিক বাংলায় উপস্থাপন করুন। " +
                        "প্রতিটি পরিচ্ছেদ যেন পাঠ্যবইয়ের মতো বিস্তারিত, প্রামাণিক (কুরআন, সহীহ বুখারী-মুসলিম ও সীরাতে ইবনে হিশামের উদ্ধৃতিসহ) এবং কোনো গুরুত্বপূর্ণ ঘটনা বাদ না পড়ে। " +
                        "কখনো ভুয়া হাদীস নম্বর বা ভিত্তিহীন কাহিনি দেবেন না।"
                )
            }
        )

    private val primaryModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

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

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun fetchChapterBatchJson(
        chapter: ArRaheeqChapter,
        batchIndex: Int,
        alreadyCoveredHeadings: List<String>
    ): String {
        val continuationPrompt = if (alreadyCoveredHeadings.isNotEmpty()) {
            "ইতিমধ্যে আলোচিত পরিচ্ছেদগুলো বাদ দিয়ে এই অধ্যায়ের পরবর্তী ধারাবাহিক ঘটনাবলি বিস্তারিত লিখুন: ${alreadyCoveredHeadings.joinToString(" | ")}"
        } else {
            "এই অধ্যায়ের শুরু থেকে ধারাবাহিকভাবে মূল ঘটনার বিস্তারিত বই-পাঠ (৪ থেকে ৬টি সমৃদ্ধ পরিচ্ছেদ) লিখুন।"
        }

        val prompt = """
            গ্রন্থ: আর-রাহীকুল মাখতূম (الرحيق المختوم — আল্লামা সফিউর রহমান মুবারকপুরী)
            খণ্ড: ${chapter.part.labelBn}
            অধ্যায় নং: ${chapter.number}
            অধ্যায়ের শিরোনাম: ${chapter.titleBn}
            সময়কাল: ${chapter.periodLabel}
            অধ্যায়ের বিষয়বস্তু: ${chapter.overviewBn}
            মূল ঘটনা ও পরিভাষা: ${chapter.keyTopicsBn}
            খণ্ড/অংশ (Batch): $batchIndex
            $continuationPrompt

            নির্দেশনা:
            - প্রতিটি পরিচ্ছেদের `bodyBn` অন্তত ৩-৫টি সুবিন্যস্ত বাক্য/অনুচ্ছেদে বিস্তারিত ও সহজ বাংলায় দিন যাতে পাঠক পুরো বইটি পড়ার স্বাদ পান।
            - সংশ্লিষ্ট কুরআনের আয়াত, সহীহ হাদীস বা ইবনে হিশামের সূত্র `referenceBn`-এ লিখুন।
            - পুরো অধ্যায়ের মূল অংশ শেষ হলে `isChapterEnd` = true দিন, আরও গুরুত্বপূর্ণ অংশ বাকি থাকলে false দিন।
        """.trimIndent()

        return runWithFallback { model ->
            model.generateContent(prompt).text.orEmpty()
        }
    }
}
