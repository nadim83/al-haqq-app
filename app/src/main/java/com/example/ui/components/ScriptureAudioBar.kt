package com.example.ui.components

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import com.example.ui.components.cartoon.CartoonVoiceSanitizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale

data class ScriptureAudioSegment(
    val id: String,
    val label: String,
    val religionHint: String,
    val originalText: String,
    val banglaText: String,
    val explanationText: String = ""
)

@Stable
class ScriptureAudioController(
    context: Context,
    defaultReadExplanation: Boolean = false
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isReady by mutableStateOf(false)
    private var playQueue: List<ScriptureAudioSegment> = emptyList()
    private var currentPartIsBangla: Boolean = false
    private var sessionToken: Int = 0
    private var pendingAutoPlay: List<ScriptureAudioSegment>? = null

    var isPlaying by mutableStateOf(false)
        private set
    var activeSegmentId by mutableStateOf<String?>(null)
        private set
    var activeLabel by mutableStateOf("")
        private set
    var activeIndex by mutableIntStateOf(0)
        private set
    var totalQueueCount by mutableIntStateOf(0)
        private set
    var readBangla by mutableStateOf(true)
    var readExplanation by mutableStateOf(defaultReadExplanation)
    var speechRate by mutableFloatStateOf(0.95f)
        private set
    var statusNote by mutableStateOf("")
        private set

    init {
        tts = TextToSpeech(appContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    tts?.setPitch(1.0f)
                    tts?.setSpeechRate(speechRate)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) {
                            mainHandler.post { handleUtteranceDone(utteranceId) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post { handleUtteranceDone(utteranceId) }
                        }
                    })
                    val queued = pendingAutoPlay
                    if (!queued.isNullOrEmpty()) {
                        pendingAutoPlay = null
                        playList(queued)
                    }
                } else {
                    statusNote = "অডিও ইঞ্জিন চালু করা যায়নি"
                }
            }
        }
    }

    fun cycleSpeechRate() {
        speechRate = when {
            speechRate < 0.90f -> 0.95f
            speechRate < 1.05f -> 1.12f
            else -> 0.85f
        }
        tts?.setSpeechRate(speechRate)
    }

    private fun detectScriptLocaleCandidates(religionHint: String, text: String): List<Locale> {
        val hasArabic = text.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
        val hasDevanagari = text.any { it in '\u0900'..'\u097F' }
        val hasGurmukhi = text.any { it in '\u0A00'..'\u0A7F' }
        val hasBangla = text.any { it in '\u0980'..'\u09FF' }

        return when {
            hasArabic -> listOf(
                Locale.forLanguageTag("ar-SA"),
                Locale.forLanguageTag("ar"),
                Locale.forLanguageTag("bn-BD"),
                Locale.US
            )
            hasDevanagari -> listOf(
                Locale.forLanguageTag("hi-IN"),
                Locale.forLanguageTag("bn-BD"),
                Locale.US
            )
            hasGurmukhi -> listOf(
                Locale.forLanguageTag("pa-IN"),
                Locale.forLanguageTag("hi-IN"),
                Locale.forLanguageTag("bn-BD"),
                Locale.US
            )
            hasBangla -> listOf(
                Locale.forLanguageTag("bn-BD"),
                Locale.forLanguageTag("bn-IN"),
                Locale.US
            )
            religionHint.contains("ইসলাম") || religionHint.contains("islam", ignoreCase = true) -> listOf(
                Locale.forLanguageTag("ar-SA"),
                Locale.forLanguageTag("en-US"),
                Locale.forLanguageTag("bn-BD")
            )
            religionHint.contains("হিন্দু") || religionHint.contains("hindu", ignoreCase = true) ||
                religionHint.contains("বৌদ্ধ") || religionHint.contains("buddh", ignoreCase = true) -> listOf(
                Locale.forLanguageTag("hi-IN"),
                Locale.forLanguageTag("en-IN"),
                Locale.forLanguageTag("bn-BD"),
                Locale.US
            )
            religionHint.contains("শিখ") || religionHint.contains("sikh", ignoreCase = true) -> listOf(
                Locale.forLanguageTag("pa-IN"),
                Locale.forLanguageTag("hi-IN"),
                Locale.forLanguageTag("bn-BD"),
                Locale.US
            )
            else -> listOf(Locale.forLanguageTag("en-US"), Locale.forLanguageTag("bn-BD"), Locale.US)
        }
    }

    private fun bestLocaleForOriginal(religionHint: String, text: String): Locale {
        val engine = tts ?: return Locale.US
        val candidates = detectScriptLocaleCandidates(religionHint, text)
        return candidates.firstOrNull { loc ->
            engine.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE
        } ?: Locale.getDefault()
    }

    private fun bestLocaleForBangla(): Locale {
        val engine = tts ?: return Locale.forLanguageTag("bn-BD")
        val candidates = listOf(Locale.forLanguageTag("bn-BD"), Locale.forLanguageTag("bn-IN"))
        return candidates.firstOrNull { engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
            ?: Locale.getDefault()
    }

    private fun applyBestVoice(engine: TextToSpeech, targetLocale: Locale) {
        engine.language = targetLocale
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        if (voices.isEmpty()) return
        val matching = voices.filter { v ->
            v.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in v.features
        }
        val preferred = matching.maxByOrNull { v ->
            var score = 0
            if (v.locale.country.equals(targetLocale.country, ignoreCase = true)) score += 30
            if (!v.isNetworkConnectionRequired) score += 20
            if (v.quality >= Voice.QUALITY_HIGH) score += 15
            if (v.latency <= Voice.LATENCY_NORMAL) score += 5
            score
        }
        if (preferred != null) {
            runCatching { engine.voice = preferred }
        }
    }

    private fun splitIntoSpeakableChunks(
        text: String,
        maxLen: Int = 1200,
        isBangla: Boolean = false
    ): List<String> {
        val rawCleaned = text
            .replace("###", "")
            .replace("**", "")
            .replace("•", "। ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val cleaned = if (isBangla) CartoonVoiceSanitizer.sanitizeForDeviceTts(rawCleaned) else rawCleaned
        if (cleaned.length <= maxLen) return listOf(cleaned)
        val chunks = mutableListOf<String>()
        var remaining = cleaned
        while (remaining.length > maxLen) {
            val window = remaining.substring(0, maxLen)
            val breakIdx = maxOf(
                window.lastIndexOf('।'),
                window.lastIndexOf('.'),
                window.lastIndexOf('?'),
                window.lastIndexOf('\n'),
                window.lastIndexOf(' ')
            ).let { if (it > maxLen / 3) it + 1 else maxLen }
            chunks += remaining.substring(0, breakIdx).trim()
            remaining = remaining.substring(breakIdx).trim()
        }
        if (remaining.isNotBlank()) chunks += remaining
        return chunks.filter { it.isNotBlank() }
    }

    private fun speakCurrentStep(token: Int) {
        if (token != sessionToken) return
        val engine = tts ?: run {
            stop()
            return
        }
        val seg = playQueue.getOrNull(activeIndex) ?: run {
            stop()
            return
        }
        activeSegmentId = seg.id
        activeLabel = seg.label
        totalQueueCount = playQueue.size
        isPlaying = true
        engine.setSpeechRate(speechRate)

        if (!currentPartIsBangla && seg.originalText.isNotBlank()) {
            statusNote = "মূল পাঠ শোনানো হচ্ছে..."
            val targetLocale = bestLocaleForOriginal(seg.religionHint, seg.originalText)
            applyBestVoice(engine, targetLocale)
            val chunks = splitIntoSpeakableChunks(seg.originalText, maxLen = 1000, isBangla = false)
            if (chunks.isNotEmpty()) {
                engine.playSilentUtterance(140L, TextToSpeech.QUEUE_FLUSH, "origwarm_${token}_$activeIndex")
                chunks.forEachIndexed { idx, chunk ->
                    val isLast = idx == chunks.lastIndex
                    val uttId = if (isLast) "origlast_${token}_$activeIndex" else "origmid_${token}_${activeIndex}_$idx"
                    engine.speak(chunk, TextToSpeech.QUEUE_ADD, null, uttId)
                }
            }
        } else {
            val hasBanglaOrExplanation = (readBangla && seg.banglaText.isNotBlank()) ||
                (readExplanation && seg.explanationText.isNotBlank())
            if (hasBanglaOrExplanation) {
                val bnPayload = buildString {
                    if (seg.label.isNotBlank() && playQueue.size > 1) {
                        append(seg.label)
                        append("। ")
                    }
                    if (readBangla && seg.banglaText.isNotBlank()) {
                        append("বাংলা অর্থ: ")
                        append(seg.banglaText)
                    }
                    if (readExplanation && seg.explanationText.isNotBlank()) {
                        if (isNotEmpty()) append("। ")
                        append("বিস্তারিত ব্যাখ্যা ও তুলনা: ")
                        append(seg.explanationText)
                    }
                }.trim()
                statusNote = if (readExplanation && seg.explanationText.isNotBlank()) {
                    "বাংলা অর্থ ও ব্যাখ্যা শোনানো হচ্ছে..."
                } else {
                    "বাংলা অর্থ শোনানো হচ্ছে..."
                }
                applyBestVoice(engine, bestLocaleForBangla())
                val chunks = splitIntoSpeakableChunks(bnPayload, maxLen = 1200, isBangla = true)
                if (chunks.isNotEmpty()) {
                    engine.playSilentUtterance(160L, TextToSpeech.QUEUE_FLUSH, "bnwarm_${token}_$activeIndex")
                    chunks.forEachIndexed { idx, chunk ->
                        val isLast = idx == chunks.lastIndex
                        val uttId = if (isLast) "bnlast_${token}_$activeIndex" else "bnmid_${token}_${activeIndex}_$idx"
                        engine.speak(chunk, TextToSpeech.QUEUE_ADD, null, uttId)
                    }
                }
            } else {
                activeIndex++
                currentPartIsBangla = false
                speakCurrentStep(token)
            }
        }
    }

    private fun handleUtteranceDone(utteranceId: String?) {
        if (utteranceId.isNullOrBlank()) return
        if (!utteranceId.startsWith("origlast_") && !utteranceId.startsWith("bnlast_")) {
            return
        }
        val parts = utteranceId.split("_")
        val token = parts.getOrNull(1)?.toIntOrNull() ?: return
        if (token != sessionToken) return

        val isOrigDone = utteranceId.startsWith("origlast_")
        if (isOrigDone) {
            val seg = playQueue.getOrNull(activeIndex)
            val shouldReadBn = seg != null && (
                (readBangla && seg.banglaText.isNotBlank()) ||
                    (readExplanation && seg.explanationText.isNotBlank())
                )
            if (shouldReadBn) {
                currentPartIsBangla = true
                speakCurrentStep(token)
                return
            }
        }
        activeIndex++
        currentPartIsBangla = false
        speakCurrentStep(token)
    }

    fun playSingle(segment: ScriptureAudioSegment) {
        if (isPlaying && activeSegmentId == segment.id) {
            stop()
            return
        }
        playList(listOf(segment))
    }

    fun playList(segments: List<ScriptureAudioSegment>, startIndex: Int = 0) {
        if (segments.isEmpty()) return
        if (!isReady) {
            pendingAutoPlay = segments
            statusNote = "অডিও ইঞ্জিন প্রস্তুত হচ্ছে..."
            return
        }
        sessionToken++
        playQueue = segments
        activeIndex = startIndex.coerceIn(0, segments.lastIndex)
        totalQueueCount = segments.size
        currentPartIsBangla = segments[activeIndex].originalText.isBlank()
        speakCurrentStep(sessionToken)
    }

    fun skipNext() {
        if (!isPlaying || playQueue.isEmpty()) return
        if (activeIndex < playQueue.lastIndex) {
            sessionToken++
            activeIndex++
            currentPartIsBangla = playQueue[activeIndex].originalText.isBlank()
            speakCurrentStep(sessionToken)
        }
    }

    fun skipPrevious() {
        if (!isPlaying || playQueue.isEmpty()) return
        if (activeIndex > 0) {
            sessionToken++
            activeIndex--
            currentPartIsBangla = playQueue[activeIndex].originalText.isBlank()
            speakCurrentStep(sessionToken)
        }
    }

    fun stop() {
        sessionToken++
        pendingAutoPlay = null
        tts?.stop()
        isPlaying = false
        activeSegmentId = null
        activeLabel = ""
        activeIndex = 0
        totalQueueCount = 0
        statusNote = ""
        playQueue = emptyList()
    }

    fun shutdown() {
        sessionToken++
        pendingAutoPlay = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

@Composable
fun rememberScriptureAudioController(
    defaultReadExplanation: Boolean = false
): ScriptureAudioController {
    val context = LocalContext.current
    val controller = remember { ScriptureAudioController(context, defaultReadExplanation) }
    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }
    return controller
}

@Composable
fun ScriptureAudioToolbar(
    controller: ScriptureAudioController,
    accent: Color,
    allSegments: List<ScriptureAudioSegment>,
    modifier: Modifier = Modifier,
    idleTitle: String = "অডিও শুনুন",
    showExplanationToggle: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (controller.isPlaying) MaterialTheme.colorScheme.error else accent
                ) {
                    IconButton(
                        onClick = {
                            if (controller.isPlaying) controller.stop()
                            else controller.playList(allSegments)
                        },
                        modifier = Modifier.testTag("scripture_audio_play_all")
                    ) {
                        Icon(
                            imageVector = if (controller.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = if (controller.isPlaying) "থামান" else "অডিও চালান",
                            tint = Color(0xFF0A1612)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (controller.isPlaying) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            val countTag = if (controller.totalQueueCount > 1) {
                                "(${controller.activeIndex + 1}/${controller.totalQueueCount}) "
                            } else ""
                            Text(
                                text = countTag + controller.activeLabel.ifBlank { controller.statusNote },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (controller.statusNote.isNotBlank()) {
                            Text(
                                text = controller.statusNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            text = controller.statusNote.ifBlank { idleTitle },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (allSegments.size > 1) {
                            Text(
                                text = "মোট ${allSegments.size}টি অংশ একটানা অডিওতে শুনুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (controller.isPlaying && controller.totalQueueCount > 1) {
                    IconButton(
                        onClick = { controller.skipPrevious() },
                        enabled = controller.activeIndex > 0,
                        modifier = Modifier.testTag("scripture_audio_prev")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "পূর্ববর্তী",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { controller.skipNext() },
                        enabled = controller.activeIndex < controller.totalQueueCount - 1,
                        modifier = Modifier.testTag("scripture_audio_next")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "পরবর্তী",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = controller.readBangla,
                    onClick = { controller.readBangla = !controller.readBangla },
                    label = {
                        Text(
                            text = "বাংলা অর্থসহ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF34D399).copy(alpha = 0.22f),
                        selectedLabelColor = Color(0xFF34D399)
                    ),
                    modifier = Modifier.testTag("scripture_audio_bangla_toggle")
                )
                if (showExplanationToggle) {
                    FilterChip(
                        selected = controller.readExplanation,
                        onClick = { controller.readExplanation = !controller.readExplanation },
                        label = {
                            Text(
                                text = "বিস্তারিত ব্যাখ্যাসহ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent
                        ),
                        modifier = Modifier.testTag("scripture_audio_explanation_toggle")
                    )
                }
                val speedLabel = when {
                    controller.speechRate < 0.90f -> "গতি ০.৮৫x"
                    controller.speechRate > 1.05f -> "গতি ১.১২x"
                    else -> "গতি ১.০x"
                }
                FilterChip(
                    selected = false,
                    onClick = { controller.cycleSpeechRate() },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = {
                        Text(
                            text = speedLabel,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.testTag("scripture_audio_speed_toggle")
                )
            }
        }
    }
}
