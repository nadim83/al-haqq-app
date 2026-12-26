package com.example.ai

import android.content.Context
import android.util.Log
import com.example.data.NetworkMonitor
import com.example.data.islamic.CartoonBeat
import com.example.ui.components.cartoon.CartoonVoiceSanitizer
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "CartoonAiVoiceService"
private const val PRIMARY_TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-tts"
private const val LITE_FALLBACK_TTS_MODEL = "gemini-3.8-flash-lite-tts"
private const val PRIMARY_TIMEOUT_MS = 20_000L
private const val FALLBACK_TIMEOUT_MS = 22_000L
private const val QUOTA_COOLDOWN_MS = 45_000L
private const val CACHE_DIR_NAME = "cartoon_tts"
private const val MAX_CACHE_BYTES = 600L * 1024L * 1024L
private const val DEFAULT_PCM_SAMPLE_RATE = 24000
private const val CACHE_VERSION = "v2_expressive"

private val RATE_REGEX = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE)
private val TRANSIENT_OR_RETIRED_HTTP_REGEX = Regex("\\b(?:404|429|503|504)\\b")
private val NON_RETRYABLE_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "not found",
    "deprecated",
    "retired",
)

enum class CartoonVoiceRole(val prebuiltVoiceName: String, val labelBn: String) {
    /** Warm, rich, crystal-clear human Bengali storyteller voice (consistent host). */
    NARRATOR("Charon", "কথক"),

    /** Calm, trustworthy, clear elder/teacher voice (Luqman Hakim, Ustaad). */
    TEACHER("Orus", "শিক্ষক"),

    /** Bright, genuinely curious, lively student voice for Library Q&A scenes. */
    CURIOUS_BUNNY("Puck", "কৌতূহলী ছাত্র"),

    /** Gentle, friendly, clear young voice for Kids Adab/Salah dialogue scenes. */
    CHILD("Leda", "শিশু চরিত্র");

    companion object {
        fun fromBeat(beat: CartoonBeat): CartoonVoiceRole {
            val speakerLower = beat.speaker.lowercase()
            return when {
                beat.isLibraryQa && (
                    speakerLower.contains("খরগোশ") ||
                        speakerLower.contains("ছানা") ||
                        speakerLower.contains("বন্ধু") ||
                        speakerLower.contains("প্রশ্ন")
                    ) -> CURIOUS_BUNNY
                speakerLower.contains("শিক্ষক") ||
                    speakerLower.contains("লুকমান") ||
                    speakerLower.contains("ওস্তাদ") ||
                    speakerLower.contains("উস্তাদ") -> TEACHER
                speakerLower.contains("শিশু") ||
                    speakerLower.contains("কিশোর") ||
                    speakerLower.contains("বাচ্চা") ||
                    speakerLower.contains("রাফি") ||
                    speakerLower.contains("মরিয়ম") -> CHILD
                else -> NARRATOR
            }
        }
    }
}

/**
 * Automatically detects the storytelling emotion/curiosity mood of each cartoon scene
 * so the AI human voice shifts naturally between intrigued curiosity, suspense, awe, tenderness, and joy.
 */
enum class CartoonStoryMood(
    val labelBn: String,
    val directorStyle: String,
    val leadTag: String
) {
    CURIOUS_HOOK(
        labelBn = "কৌতূহলী কণ্ঠ",
        directorStyle = "Crystal-clear natural human Bangladeshi Bengali storyteller sounding genuinely curious, playful, and intrigued; gently raise inflection on questions and draw listeners in warmly.",
        leadTag = "[curious]"
    ),
    SUSPENSE_DRAMA(
        labelBn = "রোমাঞ্চকর কণ্ঠ",
        directorStyle = "Crystal-clear natural human Bangladeshi Bengali voice-over narrator delivering vivid suspense with steady, engaging cadence, slight tension, and natural breathing pauses.",
        leadTag = "[thoughtful]"
    ),
    WONDER_MIRACLE(
        labelBn = "বিস্ময়ভরা কণ্ঠ",
        directorStyle = "Crystal-clear natural human Bangladeshi Bengali storyteller filled with quiet awe, wonder, and warm amazement; crisp articulation and expressive melody.",
        leadTag = "[amazed]"
    ),
    EMOTIONAL_PRAYER(
        labelBn = "আবেগময় কণ্ঠ",
        directorStyle = "Crystal-clear, deeply tender, humble, and heartfelt human Bangladeshi Bengali narrator; gentle unhurried pace, soothing warmth, and respectful emotion.",
        leadTag = "[gentle]"
    ),
    JOYFUL_VICTORY(
        labelBn = "আনন্দঘন কণ্ঠ",
        directorStyle = "Crystal-clear, warm, smiling human Bangladeshi Bengali storyteller speaking with uplifting joy, bright energy, and natural friendliness.",
        leadTag = "[cheerful]"
    ),
    WISE_TEACHER(
        labelBn = "শান্ত শিক্ষক",
        directorStyle = "Crystal-clear, calm, affectionate human Bangladeshi Bengali teacher guiding listeners warmly with reassuring clarity and natural pauses.",
        leadTag = "[warm]"
    ),
    WARM_STORYTELLER(
        labelBn = "মানবসদৃশ স্পষ্ট",
        directorStyle = "Studio-quality, crystal-clear natural human Bangladeshi Bengali storyteller; warm, expressive, conversational, smooth rhythm, never robotic or flat.",
        leadTag = "[warm]"
    );

    companion object {
        private val wonderKeywords = listOf(
            "অলৌকিক", "মুজিযা", "আবাবীল", "দুভাগ", "শীতল", "নূর", "আলোকিত",
            "উছলে", "আশ্চর্য", "বিস্ময়", "৩০৯ বছর", "তিনশ নয়", "দোলনায়", "ঝরনা"
        )
        private val suspenseKeywords = listOf(
            "হঠাৎ", "ভয়ঙ্কর", "ষড়যন্ত্র", "ঝড়", "আগুন", "অবরোধ", "তলোয়ার",
            "শত্রু", "আক্রমণ", "নিষ্ঠুর", "অত্যাচারী", "লটারি", "কূপ", "গুহা",
            "প্লাবন", "ঢেউ", "হুমকি", "পাথর চাপা", "রক্তাক্ত"
        )
        private val emotionalKeywords = listOf(
            "দোয়া", "অশ্রু", "কাঁদতে", "ক্ষমা", "তাওবা", "রব্বানা", "হে আল্লাহ",
            "ইন্তেকাল", "বিদায়", "শোকের", "কান্না", "ভালোবাসা", "মাফ", "রহমত"
        )
        private val joyfulKeywords = listOf(
            "বিজয়", "আনন্দে", "স্বাগতম", "শাবাশ", "মাশাআল্লাহ", "হাততালি",
            "খুশি", "জান্নাত", "তালাআল বাদরু", "মুক্ত", "হাসিমুখে"
        )
        private val curiousKeywords = listOf(
            "জানো কি", "জানেন কি", "ভাবো তো", "চলো শুনি", "আচ্ছা", "কৌতূহল",
            "প্রশ্ন করল", "জিজ্ঞেস করল", "জানতে চাইল", "কীভাবে", "কেন "
        )

        fun fromBeat(beat: CartoonBeat): CartoonStoryMood {
            val text = "${beat.subtitleBn} ${beat.narratorTextBn} ${beat.qaQuestionLabel}"
            val speakerLower = beat.speaker.lowercase()
            return when {
                beat.isLibraryQa -> CURIOUS_HOOK
                curiousKeywords.any { it in text } && "?" in text -> CURIOUS_HOOK
                wonderKeywords.any { it in text } -> WONDER_MIRACLE
                emotionalKeywords.any { it in text } && ("দোয়া" in text || "অশ্রু" in text || "কাঁদ" in text || "তাওবা" in text || "ক্ষমা" in text || "বিদায়" in text || "ইন্তেকাল" in text) -> EMOTIONAL_PRAYER
                suspenseKeywords.any { it in text } -> SUSPENSE_DRAMA
                joyfulKeywords.any { it in text } -> JOYFUL_VICTORY
                speakerLower.contains("শিক্ষক") || speakerLower.contains("লুকমান") || speakerLower.contains("উস্তাদ") -> WISE_TEACHER
                "?" in text -> CURIOUS_HOOK
                else -> WARM_STORYTELLER
            }
        }
    }
}

sealed interface CartoonVoiceFetchResult {
    data class Ready(
        val file: File,
        val role: CartoonVoiceRole,
        val mood: CartoonStoryMood,
        val fromCache: Boolean
    ) : CartoonVoiceFetchResult

    data class Failed(
        val reason: String,
        val isConfigError: Boolean = false,
        val isQuotaError: Boolean = false
    ) : CartoonVoiceFetchResult
}

data class CartoonVoicePreCacheReport(
    val readyCount: Int,
    val totalCount: Int,
    val hitQuotaLimit: Boolean = false,
    val hitConfigError: Boolean = false
)

/**
 * Generates crystal-clear, human-like expressive Bengali cartoon narration audio via Firebase AI Logic
 * (no API key required). Uses canonical Director's Notes framing WITHOUT systemInstruction
 * (dedicated TTS models reject systemInstruction with HTTP 400) so narration sounds genuinely human,
 * clear, and richly curious without ever reading instructions aloud.
 */
object CartoonAiVoiceService {

    private val primaryModels = ConcurrentHashMap<CartoonVoiceRole, GenerativeModel>()
    private val primaryAutoLangModels = ConcurrentHashMap<CartoonVoiceRole, GenerativeModel>()
    private val fallbackModels = ConcurrentHashMap<CartoonVoiceRole, GenerativeModel>()
    private val liteFallbackModels = ConcurrentHashMap<CartoonVoiceRole, GenerativeModel>()
    private val inFlight = ConcurrentHashMap<String, CompletableDeferred<CartoonVoiceFetchResult>>()

    @Volatile
    private var preferredTier: Int = 0

    @Volatile
    private var quotaCooldownUntilMs: Long = 0L

    fun resetPreferredTier() {
        preferredTier = 0
        quotaCooldownUntilMs = 0L
    }

    @OptIn(PublicPreviewAPI::class)
    private fun buildModel(
        modelName: String,
        role: CartoonVoiceRole,
        explicitLanguageCode: String? = "bn-BD"
    ): GenerativeModel {
        // Dedicated TTS models reject systemInstruction/temperature/topP/topK with HTTP 400.
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = if (explicitLanguageCode.isNullOrBlank()) {
                    SpeechConfig(voice = Voice(role.prebuiltVoiceName))
                } else {
                    SpeechConfig(
                        voice = Voice(role.prebuiltVoiceName),
                        languageCode = explicitLanguageCode
                    )
                }
            }
        )
    }

    private fun primaryModelFor(role: CartoonVoiceRole): GenerativeModel =
        primaryModels.getOrPut(role) { buildModel(PRIMARY_TTS_MODEL, role, "bn-BD") }

    private fun primaryAutoLangModelFor(role: CartoonVoiceRole): GenerativeModel =
        primaryAutoLangModels.getOrPut(role) { buildModel(PRIMARY_TTS_MODEL, role, null) }

    private fun fallbackModelFor(role: CartoonVoiceRole): GenerativeModel =
        fallbackModels.getOrPut(role) { buildModel(FALLBACK_TTS_MODEL, role, null) }

    private fun liteFallbackModelFor(role: CartoonVoiceRole): GenerativeModel =
        liteFallbackModels.getOrPut(role) { buildModel(LITE_FALLBACK_TTS_MODEL, role, null) }

    private fun cacheDir(context: Context): File {
        return File(context.applicationContext.filesDir, CACHE_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    private fun legacyCacheDir(context: Context): File =
        File(context.applicationContext.cacheDir, CACHE_DIR_NAME)

    private fun cacheKey(role: CartoonVoiceRole, mood: CartoonStoryMood, cleanText: String): String {
        val raw = "$CACHE_VERSION|${role.name}|${role.prebuiltVoiceName}|${mood.name}|$cleanText"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    private fun findCachedFile(dir: File, key: String): File? {
        if (!dir.exists()) return null
        val candidates = listOf(".wav", ".mp3", ".ogg")
        for (ext in candidates) {
            val file = File(dir, "$key$ext")
            if (file.exists() && file.length() > 1024L) {
                return file
            }
        }
        return null
    }

    fun getCachedAudioIfReady(context: Context, beat: CartoonBeat): File? {
        val cleanText = CartoonVoiceSanitizer.sanitize(beat.narratorTextBn)
        if (cleanText.isBlank()) return null
        val role = CartoonVoiceRole.fromBeat(beat)
        val mood = CartoonStoryMood.fromBeat(beat)
        val key = cacheKey(role, mood, cleanText)
        return findCachedFile(cacheDir(context), key) ?: findCachedFile(legacyCacheDir(context), key)
    }

    fun countCachedBeats(context: Context, beats: List<CartoonBeat>): Int {
        if (beats.isEmpty()) return 0
        return beats.count { getCachedAudioIfReady(context, it) != null }
    }

    /**
     * Pre-downloads human-like AI narrator audio for all scenes in an episode while online
     * so watching later in offline mode plays crystal-clear human voices instantaneously.
     */
    suspend fun preCacheCartoonBeats(
        context: Context,
        beats: List<CartoonBeat>,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> }
    ): Int = preCacheCartoonBeatsWithReport(context, beats, concurrency = 3, onProgress = onProgress).readyCount

    /**
     * Parallel pre-cacher for full-app AI cartoon narration syncing (Seerah + Prophets + Sahaba + Kids Adab).
     * Automatically handles transient RPM quota cooldowns instead of aborting on the first 429 burst.
     */
    suspend fun preCacheCartoonBeatsWithReport(
        context: Context,
        beats: List<CartoonBeat>,
        concurrency: Int = 3,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> }
    ): CartoonVoicePreCacheReport = withContext(Dispatchers.IO) {
        val uniqueBeats = beats.filter { CartoonVoiceSanitizer.sanitize(it.narratorTextBn).isNotBlank() }
            .distinctBy { beat ->
                val cleanText = CartoonVoiceSanitizer.sanitize(beat.narratorTextBn)
                val role = CartoonVoiceRole.fromBeat(beat)
                val mood = CartoonStoryMood.fromBeat(beat)
                cacheKey(role, mood, cleanText)
            }
        if (uniqueBeats.isEmpty()) {
            return@withContext CartoonVoicePreCacheReport(0, 0)
        }

        val total = uniqueBeats.size
        val readyCounter = AtomicInteger(0)
        val pendingBeats = mutableListOf<CartoonBeat>()
        for (beat in uniqueBeats) {
            currentCoroutineContext().ensureActive()
            if (getCachedAudioIfReady(context, beat) != null) {
                readyCounter.incrementAndGet()
            } else {
                pendingBeats.add(beat)
            }
        }
        val initialReady = readyCounter.get()
        withContext(Dispatchers.Main) { onProgress(initialReady, total) }

        if (pendingBeats.isEmpty()) {
            return@withContext CartoonVoicePreCacheReport(total, total)
        }

        var hitQuotaLimit = false
        var hitConfigError = false
        var consecutiveQuotaBatches = 0

        for (chunk in pendingBeats.chunked(concurrency.coerceIn(1, 4))) {
            currentCoroutineContext().ensureActive()
            if (!NetworkMonitor.isDeviceOnline(context)) break

            var results = coroutineScope {
                chunk.map { beat ->
                    async(Dispatchers.IO) {
                        beat to getOrGenerateAudio(context, beat)
                    }
                }.awaitAll()
            }

            var chunkReady = 0
            var chunkConfigErr = false
            val retryBeats = mutableListOf<CartoonBeat>()
            for ((beat, res) in results) {
                when (res) {
                    is CartoonVoiceFetchResult.Ready -> chunkReady++
                    is CartoonVoiceFetchResult.Failed -> {
                        if (res.isConfigError) chunkConfigErr = true
                        else if (res.isQuotaError) retryBeats.add(beat)
                    }
                }
            }

            if (chunkConfigErr) {
                hitConfigError = true
                readyCounter.addAndGet(chunkReady)
                withContext(Dispatchers.Main) { onProgress(readyCounter.get(), total) }
                break
            }

            // If we hit a burst RPM limit, wait politely once and retry the failed beats in this chunk
            if (retryBeats.isNotEmpty() && NetworkMonitor.isDeviceOnline(context)) {
                delay(12_000L)
                quotaCooldownUntilMs = 0L
                val retryResults = coroutineScope {
                    retryBeats.map { beat ->
                        async(Dispatchers.IO) {
                            beat to getOrGenerateAudio(context, beat)
                        }
                    }.awaitAll()
                }
                var retrySucceeded = 0
                for ((_, r) in retryResults) {
                    if (r is CartoonVoiceFetchResult.Ready) retrySucceeded++
                }
                chunkReady += retrySucceeded
                if (retrySucceeded == 0) {
                    consecutiveQuotaBatches++
                } else {
                    consecutiveQuotaBatches = 0
                }
            } else if (chunkReady > 0) {
                consecutiveQuotaBatches = 0
            }

            val updatedCount = readyCounter.addAndGet(chunkReady)
            withContext(Dispatchers.Main) { onProgress(updatedCount, total) }

            if (consecutiveQuotaBatches >= 2) {
                hitQuotaLimit = true
                break
            }
        }

        val finalReady = uniqueBeats.count { getCachedAudioIfReady(context, it) != null }
        CartoonVoicePreCacheReport(
            readyCount = finalReady,
            totalCount = total,
            hitQuotaLimit = hitQuotaLimit,
            hitConfigError = hitConfigError
        )
    }

    suspend fun getOrGenerateAudio(
        context: Context,
        beat: CartoonBeat
    ): CartoonVoiceFetchResult = withContext(Dispatchers.IO) {
        val cleanText = CartoonVoiceSanitizer.sanitize(beat.narratorTextBn)
        if (cleanText.isBlank()) {
            return@withContext CartoonVoiceFetchResult.Failed("খালি সংলাপ")
        }

        val role = CartoonVoiceRole.fromBeat(beat)
        val mood = CartoonStoryMood.fromBeat(beat)
        val dir = cacheDir(context)
        val key = cacheKey(role, mood, cleanText)

        (findCachedFile(dir, key) ?: findCachedFile(legacyCacheDir(context), key))?.let { cached ->
            cached.setLastModified(System.currentTimeMillis())
            return@withContext CartoonVoiceFetchResult.Ready(
                file = cached,
                role = role,
                mood = mood,
                fromCache = true
            )
        }

        if (!NetworkMonitor.isDeviceOnline(context)) {
            return@withContext CartoonVoiceFetchResult.Failed(
                reason = "অফলাইন মোড — ফোনের পরিষ্কার বাংলা কণ্ঠে চলছে"
            )
        }

        if (System.currentTimeMillis() < quotaCooldownUntilMs) {
            return@withContext CartoonVoiceFetchResult.Failed(
                reason = "AI ভয়েস কোটা সীমা পূর্ণ হয়েছে — পরিষ্কার নিউরাল ফোন কণ্ঠ চলছে",
                isQuotaError = true
            )
        }

        // Deduplicate concurrent calls
        val created = CompletableDeferred<CartoonVoiceFetchResult>()
        val existing = inFlight.putIfAbsent(key, created)
        if (existing != null) {
            return@withContext existing.await()
        }

        try {
            val result = synthesizeAndCache(dir, key, role, mood, cleanText)
            created.complete(result)
            result
        } catch (e: CancellationException) {
            created.cancel(e)
            throw e
        } catch (t: Throwable) {
            val fail = CartoonVoiceFetchResult.Failed(t.localizedMessage ?: "ভয়েস তৈরিতে সমস্যা হয়েছে")
            created.complete(fail)
            fail
        } finally {
            inFlight.remove(key, created)
        }
    }

    /**
     * Formats the canonical Director's Notes + #### TRANSCRIPT prompt for gemini-3.1-flash-tts-preview
     * so style instructions guide natural human prosody and curiosity WITHOUT being read aloud.
     */
    private fun buildPrimaryExpressivePrompt(
        role: CartoonVoiceRole,
        mood: CartoonStoryMood,
        cleanText: String
    ): String {
        val roleDesc = when (role) {
            CartoonVoiceRole.NARRATOR -> "Beloved Bangladeshi Bengali Islamic story narrator in a clean quiet recording studio"
            CartoonVoiceRole.TEACHER -> "Kind, gentle, wise Bengali teacher talking affectionately to attentive listeners"
            CartoonVoiceRole.CURIOUS_BUNNY -> "Lively, bright, genuinely curious young student asking interesting questions"
            CartoonVoiceRole.CHILD -> "Sweet, cheerful, expressive young Bengali speaker in an educational story"
        }
        val expressiveScript = enrichInlineCuriosityTags(cleanText, mood)
        return buildString {
            appendLine("# AUDIO PROFILE: $roleDesc")
            appendLine("Scene: Professional soundproof studio condenser microphone, ultra-clean crystal-clear human speech, zero room echo or hiss, crisp Bangladeshi Bengali (bn-BD) consonant articulation, never rushed or slurred.")
            appendLine("Director's Notes: ${mood.directorStyle} Inflect naturally on questions and surprises, keep commas flowing smoothly, and pause briefly before dramatic moments.")
            appendLine("Read ONLY the Bengali transcript below. Never read these notes aloud.")
            appendLine("#### TRANSCRIPT")
            append(expressiveScript)
        }
    }

    /**
     * Injects tasteful inline emotional tags strictly at natural curiosity/wonder/suspense points
     * for gemini-3.1-flash-tts-preview, using comma cadence rather than choppy periods.
     */
    private fun enrichInlineCuriosityTags(cleanText: String, mood: CartoonStoryMood): String {
        var script = cleanText.trim()

        // Mark dramatic suspense reveals cleanly without breaking sentence rhythm
        script = script
            .replace("হঠাৎ ", "[thoughtful] হঠাৎ ")
            .replace("আর কী আশ্চর্য!", "[amazed] আর কী আশ্চর্য!")
            .replace("কিন্তু আশ্চর্য!", "[amazed] কিন্তু আশ্চর্য!")
            .replace("অবাক কাণ্ড!", "[amazed] অবাক কাণ্ড!")
            .replace("জিজ্ঞেস করল,", "[curious] জিজ্ঞেস করল,")
            .replace("জানতে চাইল,", "[curious] জানতে চাইল,")
            .replace("প্রশ্ন করল,", "[curious] প্রশ্ন করল,")
            .replace("আচ্ছা স্যার,", "[curious] আচ্ছা স্যার,")
            .replace("জানো কি ", "[curious] জানো কি ")
            .replace("জানেন কি ", "[curious] জানেন কি ")

        // Ensure the opening sets the scene mood naturally without duplicating an existing tag
        if (!script.startsWith("[")) {
            script = "${mood.leadTag} $script"
        }
        return script
    }

    /**
     * Clean verbatim prompt tailored for gemini-3.8-flash-tts fallback
     * (uses angle-bracket <short pause> tags rather than square brackets).
     */
    private fun buildFallbackVerbatimPrompt(cleanText: String): String {
        return cleanText
            .replace("হঠাৎ ", "<short pause> হঠাৎ ")
            .replace("কিন্তু আশ্চর্য!", "<short pause> কিন্তু আশ্চর্য!")
            .replace("আর কী আশ্চর্য!", "<short pause> আর কী আশ্চর্য!")
    }

    private suspend fun synthesizeAndCache(
        dir: File,
        key: String,
        role: CartoonVoiceRole,
        mood: CartoonStoryMood,
        cleanText: String
    ): CartoonVoiceFetchResult {
        try {
            val (bytes, mimeType) = generateAudioWithFallback(role, mood, cleanText)
            if (bytes.isEmpty()) {
                return CartoonVoiceFetchResult.Failed("অডিও ডেটা খালি এসেছে")
            }

            val (finalBytes, extension) = normalizePlayableAudio(bytes, mimeType)
            val tmpFile = File(dir, "$key.tmp")
            val targetFile = File(dir, "$key$extension")
            tmpFile.writeBytes(finalBytes)
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.copyTo(targetFile, overwrite = true)
                tmpFile.delete()
            }

            trimCacheIfNeeded(dir)

            return CartoonVoiceFetchResult.Ready(
                file = targetFile,
                role = role,
                mood = mood,
                fromCache = false
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI TTS timed out for role=${role.name} mood=${mood.name}", e)
            return CartoonVoiceFetchResult.Failed("নেটওয়ার্ক ধীর, ফোনের ভয়েস চালু হয়েছে")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            val isConfigError = "app check" in msg || Regex("\\b(?:401|403)\\b").containsMatchIn(msg)
            val isQuotaError = isQuotaException(e)
            if (isQuotaError) {
                quotaCooldownUntilMs = System.currentTimeMillis() + QUOTA_COOLDOWN_MS
            }
            Log.e(TAG, "AI TTS generation failed for role=${role.name} mood=${mood.name}", e)
            return CartoonVoiceFetchResult.Failed(
                reason = if (isQuotaError) {
                    "AI ভয়েস কোটা সীমা পূর্ণ হয়েছে — পরিষ্কার নিউরাল ফোন কণ্ঠ চলছে"
                } else {
                    e.localizedMessage ?: "AI ভয়েস পাওয়া যায়নি"
                },
                isConfigError = isConfigError,
                isQuotaError = isQuotaError
            )
        }
    }

    private suspend fun generateAudioWithFallback(
        role: CartoonVoiceRole,
        mood: CartoonStoryMood,
        cleanText: String
    ): Pair<ByteArray, String> {
        val primaryPrompt = buildPrimaryExpressivePrompt(role, mood, cleanText)
        val fallbackPrompt = buildFallbackVerbatimPrompt(cleanText)

        val tiers = listOf(0, 1, 2, 3)
        val startTier = preferredTier.coerceIn(0, 3)
        val orderedTiers = listOf(startTier) + tiers.filter { it != startTier }
        val errors = mutableListOf<String>()
        var quota31Failed = false
        var quota38Failed = false

        for (tier in orderedTiers) {
            if ((tier == 0 || tier == 1) && quota31Failed) continue
            if ((tier == 2 || tier == 3) && quota38Failed) continue
            currentCoroutineContext().ensureActive()
            val (tierLabel, timeoutMs, model, prompt) = when (tier) {
                0 -> Quad("3.1-expressive", PRIMARY_TIMEOUT_MS, primaryModelFor(role), primaryPrompt)
                1 -> Quad("3.1-clean", PRIMARY_TIMEOUT_MS, primaryAutoLangModelFor(role), cleanText)
                2 -> Quad("3.8-tts", FALLBACK_TIMEOUT_MS, fallbackModelFor(role), fallbackPrompt)
                else -> Quad("3.8-lite-tts", FALLBACK_TIMEOUT_MS, liteFallbackModelFor(role), cleanText)
            }
            try {
                val result = withTimeout(timeoutMs) {
                    requestAudio(model, prompt)
                }
                preferredTier = tier
                quotaCooldownUntilMs = 0L
                Log.i(TAG, "AI TTS succeeded on tier=$tierLabel role=${role.name} mood=${mood.name} bytes=${result.first.size} mime=${result.second}")
                return result
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "TTS tier=$tierLabel timed out", e)
                errors += "$tierLabel: timeout"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = e.message.orEmpty().ifBlank { e::class.java.simpleName }
                Log.w(TAG, "TTS tier=$tierLabel failed: $detail", e)
                errors += "$tierLabel: ${detail.take(90)}"
                if (isAuthOrAppCheckError(e)) {
                    throw e
                }
                if (isQuotaException(e)) {
                    if (tier == 0 || tier == 1) quota31Failed = true else quota38Failed = true
                }
            }
        }

        if (quota31Failed || quota38Failed) {
            throw TtsQuotaException("AI TTS quota exceeded: ${errors.lastOrNull().orEmpty()}")
        }
        throw IllegalStateException(errors.lastOrNull() ?: "কোনো AI TTS মডেল থেকে অডিও পাওয়া যায়নি")
    }

    private class TtsQuotaException(message: String) : IllegalStateException(message)

    private fun isQuotaException(e: Exception): Boolean {
        if (e is QuotaExceededException || e is TtsQuotaException) return true
        val msg = e.message.orEmpty().lowercase()
        return "quota" in msg || "exceeded" in msg || "resource_exhausted" in msg || Regex("\\b429\\b").containsMatchIn(msg)
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private suspend fun requestAudio(
        model: GenerativeModel,
        promptText: String
    ): Pair<ByteArray, String> {
        val response = model.generateContent(promptText)
        val candidate = response.candidates.firstOrNull()

        // Prefer SDK's non-thought inlineDataParts, then fall back to raw candidate parts.
        val rawParts = response.inlineDataParts
            .ifEmpty {
                candidate?.content?.parts?.filterIsInstance<InlineDataPart>().orEmpty()
            }

        val audioParts = rawParts.filter { part ->
            if (part.inlineData.isEmpty()) return@filter false
            val mime = part.mimeType.lowercase()
            mime.isBlank() ||
                mime.startsWith("audio") ||
                "pcm" in mime ||
                "wav" in mime ||
                "mp3" in mime ||
                "mpeg" in mime ||
                "ogg" in mime ||
                "opus" in mime ||
                "octet-stream" in mime
        }

        if (audioParts.isEmpty()) {
            val finish = candidate?.finishReason?.name ?: "UNKNOWN"
            val partSummary = candidate?.content?.parts
                ?.joinToString(",") { p ->
                    if (p is InlineDataPart) "inline:${p.mimeType}(${p.inlineData.size})"
                    else p::class.java.simpleName
                }.orEmpty().ifBlank { "none" }
            throw IllegalStateException("অডিও পার্ট নেই (finish=$finish, parts=$partSummary)")
        }

        val mimeType = audioParts.first().mimeType
        if (audioParts.size == 1) {
            return audioParts.first().inlineData to mimeType
        }

        val merged = ByteArrayOutputStream()
        audioParts.forEach { merged.write(it.inlineData) }
        return merged.toByteArray() to mimeType
    }

    private fun isAuthOrAppCheckError(e: Exception): Boolean {
        val message = e.message.orEmpty().lowercase()
        return "app check" in message || Regex("\\b(?:401|403)\\b").containsMatchIn(message)
    }

    /**
     * Ensures returned audio bytes are directly playable by Android MediaPlayer.
     * Raw PCM (audio/L16 / audio/pcm) is wrapped in a standard 44-byte RIFF/WAVE header.
     */
    private fun normalizePlayableAudio(bytes: ByteArray, mimeType: String): Pair<ByteArray, String> {
        val lowerMime = mimeType.lowercase()
        val isRiffWav = bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()

        if (isRiffWav || lowerMime.contains("wav")) {
            return bytes to ".wav"
        }
        if (lowerMime.contains("mpeg") || lowerMime.contains("mp3")) {
            return bytes to ".mp3"
        }
        if (lowerMime.contains("ogg") || lowerMime.contains("opus")) {
            return bytes to ".ogg"
        }

        val sampleRate = RATE_REGEX.find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?.coerceIn(8000, 48000)
            ?: DEFAULT_PCM_SAMPLE_RATE
        return wrapPcm16MonoAsWav(bytes, sampleRate) to ".wav"
    }

    private fun wrapPcm16MonoAsWav(rawPcmData: ByteArray, sampleRate: Int): ByteArray {
        val pcmData = if (rawPcmData.size % 2 != 0) rawPcmData.copyOf(rawPcmData.size - 1) else rawPcmData
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * (bitsPerSample / 8)
        val blockAlign = channels * (bitsPerSample / 8)
        val totalDataLen = pcmData.size + 36

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put('R'.code.toByte())
            put('I'.code.toByte())
            put('F'.code.toByte())
            put('F'.code.toByte())
            putInt(totalDataLen)
            put('W'.code.toByte())
            put('A'.code.toByte())
            put('V'.code.toByte())
            put('E'.code.toByte())
            put('f'.code.toByte())
            put('m'.code.toByte())
            put('t'.code.toByte())
            put(' '.code.toByte())
            putInt(16) // PCM subchunk1 size
            putShort(1.toShort()) // PCM audio format
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put('d'.code.toByte())
            put('a'.code.toByte())
            put('t'.code.toByte())
            put('a'.code.toByte())
            putInt(pcmData.size)
        }.array()

        return ByteArray(header.size + pcmData.size).also { out ->
            System.arraycopy(header, 0, out, 0, header.size)
            System.arraycopy(pcmData, 0, out, header.size, pcmData.size)
        }
    }

    private fun trimCacheIfNeeded(dir: File) {
        val files = dir.listFiles()?.filter { it.isFile && !it.name.endsWith(".tmp") } ?: return
        var totalSize = files.sumOf { it.length() }
        if (totalSize <= MAX_CACHE_BYTES) return

        val sortedOldestFirst = files.sortedBy { it.lastModified() }
        for (file in sortedOldestFirst) {
            if (totalSize <= MAX_CACHE_BYTES * 0.75) break
            val size = file.length()
            if (file.delete()) {
                totalSize -= size
            }
        }
    }
}
