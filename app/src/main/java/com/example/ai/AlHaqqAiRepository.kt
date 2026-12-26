package com.example.ai

import android.util.Log
import com.example.data.ComparativeTopic
import com.example.data.DialogueAudience
import com.example.data.DialogueResponse
import com.example.data.DialogueTone
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import org.json.JSONObject

private const val TAG = "AlHaqqAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val SCHOLAR_SYSTEM_PROMPT = """
আপনি 'আল-হাক্ক' (Al-Haqq) অ্যাপের একজন প্রাজ্ঞ, বিনম্র ও যুক্তিনিষ্ঠ তুলনামূলক ধর্মতত্ত্ব গবেষক।
আপনার উত্তর দেওয়ার পদ্ধতি ড. জাকির নায়েক ধাঁচের—তথ্যনির্ভর, যুক্তিপূর্ণ, শ্রদ্ধাশীল এবং সরাসরি মূল ধর্মগ্রন্থের উদ্ধৃতিসমৃদ্ধ।

নিয়মাবলি:
১. সর্বদা স্পষ্ট, প্রাঞ্জল ও মার্জিত বাংলায় উত্তর দিন (প্রয়োজনে আরবি/ইংরেজি রেফারেন্স ব্র্যাকেটে দিন)।
২. প্রতিটি উত্তর সুন্দরভাবে সাজান:
   • সংক্ষিপ্ত ও স্পষ্ট মূল উত্তর
   • ধর্মগ্রন্থের উদ্ধৃতি (কুরআনের সূরা ও আয়াত নম্বর, সহীহ হাদীস, এবং প্রাসঙ্গিক হলে বাইবেল, বেদ/উপনিষদ/গীতা বা ধম্মপদের রেফারেন্স)
   • যৌক্তিক ও বৈজ্ঞানিক ব্যাখ্যা (বাস্তব উপমা বা অ্যানালজি সহ)
   • শান্তিপূর্ণ উপসংহার
৩. কোনো ধর্ম বা ব্যক্তির প্রতি কখনোই অবমাননাকর ভাষা ব্যবহার করবেন না। শ্রদ্ধাশীল ও আন্তঃধর্মীয় সৌহার্দ্যপূর্ণ টোন বজায় রাখুন।
৪. নিশ্চিত না হলে কোনো ভুয়া আয়াত বা শ্লোক নম্বর বানিয়ে লিখবেন না; স্পষ্টভাবে বলুন।
"""

class AlHaqqAiRepository {

    private fun createScholarModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(SCHOLAR_SYSTEM_PROMPT) }
        )

    private val primaryScholarModel by lazy {
        createScholarModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val fallbackScholarModel by lazy {
        createScholarModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val dialogueSchema = Schema.obj(
        properties = mapOf(
            "openingBridge" to Schema.string(
                description = "A respectful, empathetic opening sentence in Bengali finding common ground with the audience."
            ),
            "scripturalReferences" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 relevant verified scripture citations with concise Bengali explanation."
            ),
            "logicalResponse" to Schema.string(
                description = "A clear, logical, Dr. Zakir Naik style response in Bengali addressing the exact statement respectfully."
            ),
            "followUpQuestion" to Schema.string(
                description = "One thoughtful Socratic follow-up question in Bengali to invite further reflection."
            ),
            "etiquetteTip" to Schema.string(
                description = "A short practical interfaith dialogue etiquette tip in Bengali."
            )
        )
    )

    private fun createDialogueModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dialogueSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "আপনি 'আল-হাক্ক' আন্তঃধর্মীয় সংলাপ প্রশিক্ষক। ব্যবহারকারীর নির্বাচিত শ্রোতা ও টোন অনুযায়ী " +
                        "বিনম্র, তথ্যনির্ভর, যুক্তিপূর্ণ এবং শ্রদ্ধাশীল বাংলা সংলাপ উত্তর JSON আকারে তৈরি করুন। " +
                        "ভুয়া উদ্ধৃতি তৈরি করবেন না এবং সবসময় শান্তি ও পারস্পরিক শ্রদ্ধা বজায় রাখুন।"
                )
            }
        )

    private val primaryDialogueModel by lazy {
        createDialogueModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val fallbackDialogueModel by lazy {
        createDialogueModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamScholarlyAnswer(
        history: List<Content>,
        userQuestion: String,
        onChunk: (String) -> Unit
    ): String {
        return runWithFallback(primaryScholarModel, fallbackScholarModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userQuestion).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun streamTopicAnalysis(
        topic: ComparativeTopic,
        onChunk: (String) -> Unit
    ): String {
        val versesBlock = topic.verses.joinToString("\n") { v ->
            "- ${v.tradition.labelBn} (${v.reference}): ${v.bengaliTranslation}"
        }
        val prompt = """
            বিষয়: ${topic.titleBn} (${topic.titleEn})
            উল্লিখিত ধর্মগ্রন্থসমূহ:
            $versesBlock

            অনুগ্রহ করে এই বিষয়ে একটি গভীর, ভারসাম্যপূর্ণ ও শ্রদ্ধাশীল তুলনামূলক স্কলারলি বিশ্লেষণ বাংলায় লিখুন:
            ১. মূল সাধারণ ভিত্তি (Common Ground)
            ২. গুরুত্বপূর্ণ দার্শনিক বা ব্যাখ্যাগত পার্থক্য (ঐতিহাসিক ও ভাষাগত প্রেক্ষাপটসহ)
            ৩. আধুনিক জীবন ও আন্তঃধর্মীয় সংলাপে এর প্রাসঙ্গিকতা
        """.trimIndent()

        return runWithFallback(primaryScholarModel, fallbackScholarModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateDialogueResponse(
        audience: DialogueAudience,
        tone: DialogueTone,
        statement: String
    ): DialogueResponse {
        val prompt = """
            আলাপের সঙ্গী: ${audience.labelBn} (${audience.descriptionBn})
            পছন্দের টোন: ${tone.labelBn}
            তাঁর প্রশ্ন বা বক্তব্য: "$statement"

            এই বক্তব্যের একটি আন্তরিক, যৌক্তিক, প্রমাণভিত্তিক ও শ্রদ্ধাশীল জবাব প্রস্তুত করুন।
        """.trimIndent()

        val jsonString = runWithFallback(primaryDialogueModel, fallbackDialogueModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("মডেল থেকে কোনো উত্তর পাওয়া যায়নি।")
        }

        val json = JSONObject(jsonString)
        val refsArray = json.optJSONArray("scripturalReferences")
        val refs = if (refsArray != null) {
            (0 until refsArray.length()).mapNotNull { i ->
                refsArray.optString(i).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }

        return DialogueResponse(
            openingBridge = json.optString("openingBridge"),
            scripturalReferences = refs,
            logicalResponse = json.optString("logicalResponse"),
            followUpQuestion = json.optString("followUpQuestion"),
            etiquetteTip = json.optString("etiquetteTip")
        )
    }
}
