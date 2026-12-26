package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.CartoonAiVoiceService
import com.example.ai.CartoonStoryMood
import com.example.ai.CartoonVoiceFetchResult
import com.example.ai.CartoonVoiceRole
import com.example.data.NetworkMonitor
import com.example.data.islamic.CartoonScene
import com.example.data.islamic.CartoonSeries
import com.example.data.islamic.KidsAdabCartoonDataset
import com.example.data.islamic.ProphetCartoonDataset
import com.example.data.islamic.SahabaCartoonDataset
import com.example.data.islamic.SeerahCartoonDataset
import com.example.data.islamic.toCartoonBnDigits
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.cartoon.BengaliVoiceOption
import com.example.ui.components.cartoon.CartoonAudioPlayer
import com.example.ui.components.cartoon.CartoonVoiceController
import com.example.ui.components.cartoon.CartoonVoiceSanitizer
import com.example.ui.components.cartoon.SeerahCartoonStageCanvas
import com.example.ui.components.shareDawahImageCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val GoldCartoon = Color(0xFFF59E0B)
private val GoldBrightCartoon = Color(0xFFFDE68A)
private val CartoonEmerald = Color(0xFF042F20)
private val CinemaDark = Color(0xFF0B1F17)
private val AiVoiceGreen = Color(0xFF22C55E)

private enum class CartoonVoiceMode {
    MUTED,
    LOADING_AI,
    AI_HUMAN,
    DEVICE_FALLBACK
}

@Composable
fun SeerahCartoonScreen(
    initialSeries: CartoonSeries = CartoonSeries.AR_RAHEEQ_FULL,
    initialEpisodeIndex: Int = 0,
    onBack: () -> Unit,
    onOpenArRaheeqChapter: (Int) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSeries by remember(initialSeries) { mutableStateOf(initialSeries) }
    val scenes = remember(activeSeries) {
        when (activeSeries) {
            CartoonSeries.AR_RAHEEQ_FULL -> SeerahCartoonDataset.scenes
            CartoonSeries.PROPHETS_STORIES -> ProphetCartoonDataset.scenes
            CartoonSeries.SAHABA_STORIES -> SahabaCartoonDataset.scenes
            CartoonSeries.KIDS_ADAB_SALAH -> KidsAdabCartoonDataset.scenes
        }
    }

    val safeInitial = if (activeSeries == initialSeries) {
        initialEpisodeIndex.coerceIn(0, scenes.lastIndex)
    } else {
        0
    }

    keyedSeriesPlayer(
        activeSeries = activeSeries,
        scenes = scenes,
        initialIndex = safeInitial,
        onSelectSeries = { activeSeries = it },
        onBack = onBack,
        onOpenArRaheeqChapter = onOpenArRaheeqChapter,
        onToast = onToast,
        modifier = modifier
    )
}

@Composable
private fun keyedSeriesPlayer(
    activeSeries: CartoonSeries,
    scenes: List<CartoonScene>,
    initialIndex: Int,
    onSelectSeries: (CartoonSeries) -> Unit,
    onBack: () -> Unit,
    onOpenArRaheeqChapter: (Int) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, scenes.lastIndex), pageCount = { scenes.size })
    val thumbListState = rememberLazyListState()

    var isPlaying by remember { mutableStateOf(true) }
    var isVoiceEnabled by remember { mutableStateOf(true) }
    var isAiVoiceEnabled by remember { mutableStateOf(true) }
    var isAutoSlide by remember { mutableStateOf(true) }
    var speechSpeed by remember { mutableFloatStateOf(1.0f) }
    val latestSpeechSpeed by rememberUpdatedState(speechSpeed)
    var beatIndex by remember { mutableIntStateOf(0) }
    var beatProgress by remember { mutableFloatStateOf(0f) }
    var sceneClockSeconds by remember { mutableFloatStateOf(0f) }
    var showTapFeedback by remember { mutableStateOf(false) }

    var ttsReady by remember { mutableStateOf(false) }
    val latestTtsReady by rememberUpdatedState(ttsReady)
    var completedToken by remember { mutableIntStateOf(0) }
    var aiCompletedToken by remember { mutableIntStateOf(0) }
    var aiErrorToken by remember { mutableIntStateOf(0) }
    var voiceMode by remember { mutableStateOf(CartoonVoiceMode.LOADING_AI) }
    var activeRoleLabel by remember { mutableStateOf(CartoonVoiceRole.NARRATOR.labelBn) }
    var activeMood by remember { mutableStateOf(CartoonStoryMood.WARM_STORYTELLER) }
    var aiConfigBlocked by remember { mutableStateOf(false) }
    var isQuotaCooldown by remember { mutableStateOf(false) }
    var lastAiErrorReason by remember { mutableStateOf<String?>(null) }
    var lastPlaybackErrorReason by remember { mutableStateOf<String?>(null) }
    var aiRetryCounter by remember { mutableIntStateOf(0) }
    var availablePhoneVoices by remember { mutableStateOf<List<BengaliVoiceOption>>(emptyList()) }
    var selectedPhoneVoiceName by remember { mutableStateOf<String?>(null) }
    var deviceVoiceToken by remember { mutableIntStateOf(0) }
    var deviceVoiceProgress by remember { mutableFloatStateOf(0f) }
    var pausedBeatKey by remember { mutableStateOf<String?>(null) }
    var pausedAiPositionMs by remember { mutableIntStateOf(0) }
    var isFullScriptExpanded by remember { mutableStateOf(false) }
    var showVoicePickerDialog by remember { mutableStateOf(false) }
    var isPreCachingEpisode by remember { mutableStateOf(false) }
    var preCacheDoneCount by remember { mutableIntStateOf(0) }
    var preCacheTotalCount by remember { mutableIntStateOf(0) }
    var cacheRefreshTrigger by remember { mutableIntStateOf(0) }

    val networkMonitor = remember(context) { NetworkMonitor(context) }
    val isDeviceOnline by networkMonitor.isOnline.collectAsStateWithLifecycle()
    DisposableEffect(networkMonitor) {
        onDispose { networkMonitor.unregister() }
    }

    val activePhoneVoice = remember(availablePhoneVoices, selectedPhoneVoiceName) {
        availablePhoneVoices.firstOrNull { it.voiceName == selectedPhoneVoiceName }
            ?: availablePhoneVoices.firstOrNull()
    }
    val isUsingNeuralPhoneVoice = activePhoneVoice?.isNeuralNetwork == true

    // Reset pager cleanly whenever user switches between cartoon series
    LaunchedEffect(activeSeries) {
        beatIndex = 0
        beatProgress = 0f
        pausedBeatKey = null
        pausedAiPositionMs = 0
        pagerState.scrollToPage(initialIndex.coerceIn(0, scenes.lastIndex))
        isPlaying = true
    }

    LaunchedEffect(pagerState.currentPage) {
        beatIndex = 0
        beatProgress = 0f
        pausedBeatKey = null
        pausedAiPositionMs = 0
        thumbListState.animateScrollToItem(pagerState.currentPage.coerceIn(0, scenes.lastIndex))
    }

    val voiceController = remember(context) {
        CartoonVoiceController(
            context = context,
            onReadyChanged = { ready -> ttsReady = ready },
            onVoicesDiscovered = { voices, activeName ->
                availablePhoneVoices = voices
                selectedPhoneVoiceName = activeName
            },
            onUtteranceStarted = { /* Smooth continuous playback */ },
            onBeatProgressFraction = { token, fraction ->
                if (token >= deviceVoiceToken) {
                    deviceVoiceProgress = fraction
                }
            },
            onUtteranceFinished = { finished ->
                if (finished > completedToken) {
                    completedToken = finished
                }
            }
        )
    }

    val audioPlayer = remember {
        CartoonAudioPlayer(
            onPlaybackCompleted = { finished ->
                if (finished > aiCompletedToken) {
                    aiCompletedToken = finished
                }
            },
            onPlaybackError = { failedToken, errorMsg ->
                if (failedToken > aiErrorToken) {
                    lastPlaybackErrorReason = errorMsg.ifBlank { "অডিও প্লেব্যাক সমস্যা" }
                    aiErrorToken = failedToken
                }
            }
        )
    }

    LaunchedEffect(speechSpeed) {
        audioPlayer.applySpeed(speechSpeed)
        voiceController.updateSpeed(speechSpeed)
    }

    DisposableEffect(voiceController, audioPlayer) {
        onDispose {
            audioPlayer.release()
            voiceController.shutdown()
        }
    }

    BackHandler {
        audioPlayer.stop()
        voiceController.stop()
        onBack()
    }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            sceneClockSeconds += dt
        }
    }

    LaunchedEffect(showTapFeedback) {
        if (showTapFeedback) {
            delay(550)
            showTapFeedback = false
        }
    }

    val safePage = pagerState.currentPage.coerceIn(0, scenes.lastIndex)
    val currentScene = scenes[safePage]
    val safeBeatIndex = beatIndex.coerceIn(0, currentScene.beats.lastIndex)
    val currentBeat = currentScene.beats[safeBeatIndex]
    val currentBeatKey = "${activeSeries.name}_${safePage}_${safeBeatIndex}"
    val cachedSceneBeatCount = remember(currentScene.id, cacheRefreshTrigger, aiCompletedToken, safeBeatIndex) {
        CartoonAiVoiceService.countCachedBeats(context, currentScene.beats)
    }
    val allEpisodeVoicesCached = currentScene.beats.isNotEmpty() && cachedSceneBeatCount >= currentScene.beats.size

    LaunchedEffect(
        activeSeries,
        safePage,
        safeBeatIndex,
        isPlaying,
        isVoiceEnabled,
        isAiVoiceEnabled,
        aiConfigBlocked,
        aiRetryCounter
    ) {
        if (!isPlaying) {
            if (voiceMode == CartoonVoiceMode.AI_HUMAN) {
                val pos = audioPlayer.currentPositionMs()
                if (pos > 0) {
                    pausedBeatKey = currentBeatKey
                    pausedAiPositionMs = pos
                }
            }
            audioPlayer.stop()
            voiceController.stop()
            return@LaunchedEffect
        }

        val scene = scenes[safePage]
        val beat = scene.beats[safeBeatIndex]
        val role = CartoonVoiceRole.fromBeat(beat)
        val mood = CartoonStoryMood.fromBeat(beat)
        activeRoleLabel = role.labelBn
        activeMood = mood
        val resumeSeekMs = if (pausedBeatKey == currentBeatKey) pausedAiPositionMs else 0
        if (resumeSeekMs == 0) {
            beatProgress = 0f
        }
        pausedBeatKey = null
        pausedAiPositionMs = 0

        val cleanText = CartoonVoiceSanitizer.sanitize(beat.narratorTextBn)
        val estimatedMs = CartoonVoiceSanitizer.estimateDurationMs(cleanText, latestSpeechSpeed)
            .coerceAtLeast((beat.durationSec * 1000L / latestSpeechSpeed).toLong())
        val maxSafetyMs = CartoonVoiceSanitizer.safetyTimeoutMs(estimatedMs)

        // 1. Try crystal-clear human-like neural AI voice first (cached locally for instant replay)
        var aiToken = 0
        var aiFallbackFileReady = false
        if (isVoiceEnabled && isAiVoiceEnabled && !aiConfigBlocked) {
            voiceController.stop()
            val cached = CartoonAiVoiceService.getCachedAudioIfReady(context, beat)
            val result = when {
                cached != null -> CartoonVoiceFetchResult.Ready(file = cached, role = role, mood = mood, fromCache = true)
                !NetworkMonitor.isDeviceOnline(context) -> CartoonVoiceFetchResult.Failed("অফলাইন মোড — ফোনের পরিষ্কার বাংলা কণ্ঠে চলছে")
                else -> {
                    voiceMode = CartoonVoiceMode.LOADING_AI
                    CartoonAiVoiceService.getOrGenerateAudio(context, beat)
                }
            }

            when (result) {
                is CartoonVoiceFetchResult.Ready -> {
                    activeRoleLabel = result.role.labelBn
                    activeMood = result.mood
                    lastAiErrorReason = null
                    isQuotaCooldown = false
                    voiceMode = CartoonVoiceMode.AI_HUMAN
                    if (!result.fromCache) {
                        cacheRefreshTrigger += 1
                    }
                    aiToken = audioPlayer.playFile(
                        file = result.file,
                        speedMultiplier = latestSpeechSpeed,
                        seekPositionMs = resumeSeekMs
                    )
                    aiFallbackFileReady = true
                }
                is CartoonVoiceFetchResult.Failed -> {
                    lastAiErrorReason = result.reason
                    isQuotaCooldown = result.isQuotaError
                    if (result.isConfigError) {
                        aiConfigBlocked = true
                    }
                    audioPlayer.stop()
                    voiceMode = CartoonVoiceMode.DEVICE_FALLBACK
                }
            }
        } else if (!isVoiceEnabled) {
            audioPlayer.stop()
            voiceController.stop()
            lastAiErrorReason = null
            isQuotaCooldown = false
            voiceMode = CartoonVoiceMode.MUTED
        } else {
            audioPlayer.stop()
            voiceMode = CartoonVoiceMode.DEVICE_FALLBACK
        }

        // 2. Playback loop for AI neural audio (with real progress & automatic fallback if playback fails)
        if (aiFallbackFileReady && aiToken > 0) {
            val playStartNanos = withFrameNanos { it }
            var finishedAtMs = -1L
            var playbackFailed = false

            while (true) {
                val nowNanos = withFrameNanos { it }
                val elapsedMs = (nowNanos - playStartNanos) / 1_000_000L
                if (aiErrorToken >= aiToken) {
                    playbackFailed = true
                    break
                }
                val isDone = aiCompletedToken >= aiToken
                val dur = audioPlayer.durationMs()
                val pos = audioPlayer.currentPositionMs()

                if (isDone) {
                    if (finishedAtMs < 0L) finishedAtMs = elapsedMs
                    beatProgress = 1f
                    if (elapsedMs - finishedAtMs >= 520L) break
                } else if (dur > 0) {
                    beatProgress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 0.99f)
                    if (elapsedMs >= (dur / latestSpeechSpeed).toLong() + 12_000L) break
                } else {
                    beatProgress = (elapsedMs.toFloat() / estimatedMs.toFloat()).coerceIn(0f, 0.95f)
                    if (elapsedMs >= maxSafetyMs) break
                }
            }

            if (playbackFailed) {
                audioPlayer.stop()
                lastAiErrorReason = lastPlaybackErrorReason ?: "অডিও প্লেব্যাক সমস্যা হয়েছে"
                voiceMode = CartoonVoiceMode.DEVICE_FALLBACK
                aiFallbackFileReady = false
            }
        }

        // 3. Expressive clause-by-clause HD Google/Phone Bengali TTS (or silent timed reading if muted)
        if (!aiFallbackFileReady) {
            var currentToken = 0
            deviceVoiceProgress = 0f
            if (isVoiceEnabled && latestTtsReady) {
                voiceMode = CartoonVoiceMode.DEVICE_FALLBACK
                currentToken = voiceController.speakBeat(beat, latestSpeechSpeed)
                deviceVoiceToken = currentToken
            } else {
                voiceController.stop()
                if (!isVoiceEnabled) voiceMode = CartoonVoiceMode.MUTED
            }

            val startNanos = withFrameNanos { it }
            var speechFinishedAtMs = -1L

            while (true) {
                val nowNanos = withFrameNanos { it }
                val elapsedMs = (nowNanos - startNanos) / 1_000_000L

                if (isVoiceEnabled && currentToken == 0 && latestTtsReady) {
                    voiceMode = CartoonVoiceMode.DEVICE_FALLBACK
                    currentToken = voiceController.speakBeat(beat, latestSpeechSpeed)
                    deviceVoiceToken = currentToken
                }

                val voiceActive = isVoiceEnabled && currentToken > 0
                val voiceFinished = !voiceActive || completedToken >= currentToken

                if (voiceActive) {
                    if (voiceFinished && speechFinishedAtMs < 0L) {
                        speechFinishedAtMs = elapsedMs
                    }
                    val timeEstimate = (elapsedMs.toFloat() / estimatedMs.toFloat()).coerceIn(0f, 0.96f)
                    beatProgress = if (voiceFinished) {
                        1f
                    } else {
                        maxOf(deviceVoiceProgress, timeEstimate).coerceIn(0f, 0.96f)
                    }
                    val pauseElapsed = if (speechFinishedAtMs >= 0L) elapsedMs - speechFinishedAtMs else 0L
                    if ((voiceFinished && pauseElapsed >= 600L) || elapsedMs >= maxSafetyMs) {
                        break
                    }
                } else {
                    beatProgress = (elapsedMs.toFloat() / estimatedMs.toFloat()).coerceIn(0f, 1f)
                    if (elapsedMs >= estimatedMs) {
                        break
                    }
                }
            }
        }

        if (safeBeatIndex < scene.beats.lastIndex) {
            beatProgress = 0f
            beatIndex = safeBeatIndex + 1
        } else if (isAutoSlide) {
            val nextPage = (safePage + 1) % scenes.size
            beatProgress = 0f
            beatIndex = 0
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        } else {
            isPlaying = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    audioPlayer.stop()
                    voiceController.stop()
                    onBack()
                },
                modifier = Modifier.testTag("seerah_cartoon_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (activeSeries) {
                        CartoonSeries.AR_RAHEEQ_FULL -> "আর-রাহীকুল মাখতূম ভিডিও সিরিজ"
                        CartoonSeries.PROPHETS_STORIES -> "নবীদের কাহিনী ২ডি কার্টুন"
                        CartoonSeries.SAHABA_STORIES -> "খোলাফা ও সাহাবীদের জীবনী"
                        CartoonSeries.KIDS_ADAB_SALAH -> "নামায, ওযু ও দৈনন্দিন আদব"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "পর্ব ${safePage + 1}/${scenes.size} • ${currentScene.beats.size} দৃশ্য • ~${currentScene.formattedDurationBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldCartoon,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { isVoiceEnabled = !isVoiceEnabled },
                modifier = Modifier.testTag("seerah_cartoon_mute")
            ) {
                Icon(
                    imageVector = if (isVoiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (isVoiceEnabled) "আওয়াজ বন্ধ করুন" else "আওয়াজ চালু করুন",
                    tint = if (isVoiceEnabled) GoldCartoon else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = {
                    shareDawahImageCard(
                        context = context,
                        title = currentScene.episodeTitle,
                        reference = currentScene.eraBn,
                        body = "“${currentBeat.subtitleBn}”\n\n${currentBeat.narratorTextBn}"
                    )
                },
                modifier = Modifier.testTag("seerah_cartoon_share")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", tint = GoldCartoon)
            }
        }

        // Series Switcher Pills (4 complete 2D cartoon series)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CartoonSeries.entries) { series ->
                val selected = activeSeries == series
                val countLabel = when (series) {
                    CartoonSeries.AR_RAHEEQ_FULL -> "পূর্ণ সীরাত (${SeerahCartoonDataset.scenes.size.toCartoonBnDigits()})"
                    CartoonSeries.PROPHETS_STORIES -> "নবীদের কাহিনী (${ProphetCartoonDataset.scenes.size.toCartoonBnDigits()})"
                    CartoonSeries.SAHABA_STORIES -> "খোলাফা ও সাহাবী (${SahabaCartoonDataset.scenes.size.toCartoonBnDigits()})"
                    CartoonSeries.KIDS_ADAB_SALAH -> "নামায-ওযু-আদব (${KidsAdabCartoonDataset.scenes.size.toCartoonBnDigits()})"
                }
                val chipIcon = when (series) {
                    CartoonSeries.AR_RAHEEQ_FULL -> Icons.Rounded.MenuBook
                    CartoonSeries.PROPHETS_STORIES -> Icons.Rounded.AutoAwesome
                    CartoonSeries.SAHABA_STORIES -> Icons.Rounded.Groups
                    CartoonSeries.KIDS_ADAB_SALAH -> Icons.Rounded.SelfImprovement
                }
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            audioPlayer.stop()
                            voiceController.stop()
                            pausedBeatKey = null
                            pausedAiPositionMs = 0
                            onSelectSeries(series)
                        }
                    },
                    label = {
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = chipIcon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldCartoon,
                        selectedLabelColor = CartoonEmerald,
                        selectedLeadingIconColor = CartoonEmerald
                    ),
                    modifier = Modifier.testTag("cartoon_series_tab_${series.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp
                ) { pageIndex ->
                    val scene = scenes[pageIndex]
                    val isCurrent = pageIndex == safePage
                    val activeBeatIdx = if (isCurrent) safeBeatIndex else 0
                    val activeBeatProgress = if (isCurrent) beatProgress else 0f

                    CartoonVideoStageCard(
                        scene = scene,
                        allSceneCount = scenes.size,
                        currentSceneIndex = pageIndex,
                        beatIndex = activeBeatIdx,
                        beatProgress = activeBeatProgress,
                        sceneClockSeconds = sceneClockSeconds,
                        isPlaying = isPlaying && isCurrent,
                        isTalking = isPlaying && isCurrent && isVoiceEnabled && voiceMode != CartoonVoiceMode.LOADING_AI,
                        voiceMode = if (isCurrent) voiceMode else CartoonVoiceMode.MUTED,
                        isUsingNeuralPhoneVoice = isUsingNeuralPhoneVoice,
                        activeMoodLabel = activeMood.labelBn,
                        activeRoleLabel = activeRoleLabel,
                        showTapFeedback = showTapFeedback && isCurrent,
                        onTogglePlay = {
                            isPlaying = !isPlaying
                            showTapFeedback = true
                        }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (safePage > 0) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = safePage - 1,
                                            animationSpec = tween(600, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    isPlaying = true
                                }
                            },
                            enabled = safePage > 0,
                            modifier = Modifier.testTag("seerah_cartoon_prev")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "আগের পর্ব",
                                tint = if (safePage > 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                isPlaying = !isPlaying
                                showTapFeedback = true
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldCartoon,
                                contentColor = CartoonEmerald
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 11.dp),
                            modifier = Modifier.testTag("seerah_cartoon_play_pause")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "বিরতি" else "চালান",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "চলছে..." else "প্লে করুন",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                val next = (safePage + 1) % scenes.size
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        page = next,
                                        animationSpec = tween(650, easing = FastOutSlowInEasing)
                                    )
                                }
                                isPlaying = true
                            },
                            modifier = Modifier.testTag("seerah_cartoon_next")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "পরবর্তী পর্ব",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "দৃশ্য ${safeBeatIndex + 1}/${currentScene.beats.size} • পূর্ণ কাহিনী",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = GoldCartoon,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "~${currentScene.formattedDurationBn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldCartoon,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // YouTube-style clickable Scene Chapter Pills
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            itemsIndexed(currentScene.beats) { idx, sceneBeat ->
                                val isCurrentBeat = idx == safeBeatIndex
                                val chipColor = when {
                                    sceneBeat.isLibraryQa && isCurrentBeat -> Color(0xFF0284C7)
                                    isCurrentBeat -> GoldCartoon
                                    sceneBeat.isLibraryQa -> Color(0xFF38BDF8).copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                                val labelColor = when {
                                    sceneBeat.isLibraryQa && isCurrentBeat -> Color.White
                                    isCurrentBeat -> CartoonEmerald
                                    sceneBeat.isLibraryQa -> Color(0xFF38BDF8)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                FilterChip(
                                    selected = isCurrentBeat,
                                    onClick = {
                                        audioPlayer.stop()
                                        voiceController.stop()
                                        pausedBeatKey = null
                                        pausedAiPositionMs = 0
                                        beatProgress = 0f
                                        beatIndex = idx
                                        isPlaying = true
                                    },
                                    label = {
                                        Text(
                                            text = if (sceneBeat.isLibraryQa) "দৃশ্য ${idx + 1} • প্রশ্নোত্তর" else "দৃশ্য ${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isCurrentBeat) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = chipColor,
                                        labelColor = labelColor,
                                        selectedContainerColor = chipColor,
                                        selectedLabelColor = labelColor
                                    ),
                                    modifier = Modifier.testTag("cartoon_chapter_${idx + 1}")
                                )
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                val aiChipActive = isAiVoiceEnabled && !aiConfigBlocked && voiceMode != CartoonVoiceMode.DEVICE_FALLBACK
                                val aiChipColor = when {
                                    voiceMode == CartoonVoiceMode.AI_HUMAN -> AiVoiceGreen
                                    voiceMode == CartoonVoiceMode.LOADING_AI && isAiVoiceEnabled -> GoldCartoon
                                    voiceMode == CartoonVoiceMode.DEVICE_FALLBACK && isAiVoiceEnabled -> if (isUsingNeuralPhoneVoice) Color(0xFF0EA5E9) else GoldCartoon
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                FilterChip(
                                    selected = aiChipActive || (isAiVoiceEnabled && voiceMode == CartoonVoiceMode.DEVICE_FALLBACK),
                                    onClick = {
                                        if (isAiVoiceEnabled && (aiConfigBlocked || voiceMode == CartoonVoiceMode.DEVICE_FALLBACK)) {
                                            CartoonAiVoiceService.resetPreferredTier()
                                            aiConfigBlocked = false
                                            isQuotaCooldown = false
                                            lastAiErrorReason = null
                                            lastPlaybackErrorReason = null
                                            aiRetryCounter += 1
                                            onToast("মানবসদৃশ AI ভয়েস আবার চেষ্টা করা হচ্ছে...")
                                        } else {
                                            aiConfigBlocked = false
                                            isQuotaCooldown = false
                                            lastAiErrorReason = null
                                            isAiVoiceEnabled = !isAiVoiceEnabled
                                            pausedBeatKey = null
                                            pausedAiPositionMs = 0
                                            onToast(
                                                if (isAiVoiceEnabled) "মানবসদৃশ AI ভয়েস চালু হয়েছে"
                                                else "ফোনের পরিষ্কার বাংলা কণ্ঠ চালু হয়েছে"
                                            )
                                        }
                                    },
                                    label = {
                                        val chipLabel = when {
                                            !isAiVoiceEnabled -> if (isUsingNeuralPhoneVoice) "নিউরাল ফোন কণ্ঠ" else "ফোন ভয়েস"
                                            voiceMode == CartoonVoiceMode.AI_HUMAN -> "AI ভয়েস ✓"
                                            voiceMode == CartoonVoiceMode.LOADING_AI -> "AI তৈরি হচ্ছে..."
                                            else -> "AI + নিউরাল কণ্ঠ"
                                        }
                                        Text(
                                            text = chipLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    },
                                    leadingIcon = {
                                        if (isAiVoiceEnabled && voiceMode == CartoonVoiceMode.LOADING_AI) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(13.dp),
                                                strokeWidth = 1.8.dp,
                                                color = aiChipColor
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (aiChipActive) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = aiChipColor.copy(alpha = 0.2f),
                                        selectedLabelColor = aiChipColor,
                                        selectedLeadingIconColor = aiChipColor
                                    ),
                                    modifier = Modifier.testTag("seerah_cartoon_ai_voice")
                                )
                            }
                            item {
                                val saveChipColor = when {
                                    allEpisodeVoicesCached -> AiVoiceGreen
                                    isPreCachingEpisode -> GoldCartoon
                                    else -> Color(0xFF0EA5E9)
                                }
                                FilterChip(
                                    selected = allEpisodeVoicesCached || isPreCachingEpisode,
                                    onClick = {
                                        if (isPreCachingEpisode) return@FilterChip
                                        if (allEpisodeVoicesCached) {
                                            onToast("এই পর্বের সব (${currentScene.beats.size}) দৃশ্যের মানবসদৃশ AI কণ্ঠ অফলাইনে সেভ আছে")
                                            return@FilterChip
                                        }
                                        if (!isDeviceOnline) {
                                            onToast("মানবসদৃশ AI কণ্ঠ সেভ করতে সাময়িকভাবে ইন্টারনেট চালু করুন, এরপর অফলাইনে শুনতে পারবেন")
                                            return@FilterChip
                                        }
                                        isPreCachingEpisode = true
                                        preCacheDoneCount = cachedSceneBeatCount
                                        preCacheTotalCount = currentScene.beats.size
                                        coroutineScope.launch {
                                            val downloaded = CartoonAiVoiceService.preCacheCartoonBeats(
                                                context = context,
                                                beats = currentScene.beats,
                                                onProgress = { done, total ->
                                                    preCacheDoneCount = done
                                                    preCacheTotalCount = total
                                                    cacheRefreshTrigger += 1
                                                }
                                            )
                                            isPreCachingEpisode = false
                                            cacheRefreshTrigger += 1
                                            if (downloaded >= currentScene.beats.size) {
                                                onToast("দারুণ! পুরো পর্বের মানবসদৃশ কণ্ঠ অফলাইনে সেভ হয়েছে")
                                            } else {
                                                onToast("${downloaded}/${currentScene.beats.size} দৃশ্য অফলাইনে সেভ হয়েছে")
                                            }
                                        }
                                    },
                                    label = {
                                        val labelText = when {
                                            allEpisodeVoicesCached -> "অফলাইন মানব কণ্ঠ ✓"
                                            isPreCachingEpisode -> "সেভ হচ্ছে ${preCacheDoneCount}/${preCacheTotalCount}"
                                            else -> "অফলাইনে সেভ (${cachedSceneBeatCount}/${currentScene.beats.size})"
                                        }
                                        Text(
                                            text = labelText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    },
                                    leadingIcon = {
                                        if (isPreCachingEpisode) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(13.dp),
                                                strokeWidth = 1.8.dp,
                                                color = saveChipColor
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (allEpisodeVoicesCached) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = saveChipColor.copy(alpha = 0.18f),
                                        selectedLabelColor = saveChipColor,
                                        selectedLeadingIconColor = saveChipColor
                                    ),
                                    modifier = Modifier.testTag("seerah_cartoon_offline_save")
                                )
                            }
                            if (isVoiceEnabled) {
                                item {
                                    FilterChip(
                                        selected = availablePhoneVoices.isNotEmpty() && activePhoneVoice?.isCompactOrLegacy != true,
                                        onClick = { showVoicePickerDialog = true },
                                        label = {
                                            val labelText = when {
                                                availablePhoneVoices.isEmpty() -> "HD বাংলা কণ্ঠ ইনস্টল"
                                                activePhoneVoice != null -> "কণ্ঠ: ${activePhoneVoice.labelBn}"
                                                else -> "কণ্ঠ বাছাই (${availablePhoneVoices.size})"
                                            }
                                            Text(
                                                text = labelText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.RecordVoiceOver,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("seerah_cartoon_voice_picker")
                                    )
                                }
                            }
                            item {
                                FilterChip(
                                    selected = true,
                                    onClick = {
                                        speechSpeed = when {
                                            speechSpeed < 0.95f -> 1.0f
                                            speechSpeed < 1.1f -> 1.15f
                                            else -> 0.85f
                                        }
                                    },
                                    label = {
                                        val speedText = when {
                                            speechSpeed < 0.95f -> "0.85x"
                                            speechSpeed < 1.1f -> "1.0x"
                                            else -> "1.15x"
                                        }
                                        Text(
                                            text = "গতি $speedText",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        selectedLabelColor = GoldCartoon
                                    ),
                                    modifier = Modifier.testTag("seerah_cartoon_speed")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = isAutoSlide,
                                    onClick = { isAutoSlide = !isAutoSlide },
                                    label = {
                                        Text(
                                            text = if (isAutoSlide) "অটো-স্লাইড" else "ম্যানুয়াল",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isAutoSlide) Icons.Rounded.Replay else Icons.Rounded.Pause,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldCartoon.copy(alpha = 0.2f),
                                        selectedLabelColor = GoldCartoon,
                                        selectedLeadingIconColor = GoldCartoon
                                    ),
                                    modifier = Modifier.testTag("seerah_cartoon_auto_slide")
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        border = BorderStroke(
                            1.5.dp,
                            if (currentBeat.isLibraryQa) Color(0xFF38BDF8).copy(alpha = 0.65f) else GoldCartoon.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (currentBeat.isLibraryQa) {
                                        Icon(
                                            imageVector = Icons.Rounded.School,
                                            contentDescription = null,
                                            tint = Color(0xFF38BDF8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = "${currentBeat.speaker} • দৃশ্য ${safeBeatIndex + 1}/${currentScene.beats.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (currentBeat.isLibraryQa) Color(0xFF38BDF8) else GoldCartoon,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val badgeColor = when (voiceMode) {
                                    CartoonVoiceMode.AI_HUMAN -> AiVoiceGreen
                                    CartoonVoiceMode.LOADING_AI -> GoldCartoon
                                    CartoonVoiceMode.DEVICE_FALLBACK -> if (isUsingNeuralPhoneVoice) Color(0xFF38BDF8) else GoldCartoon
                                    CartoonVoiceMode.MUTED -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val badgeText = when (voiceMode) {
                                    CartoonVoiceMode.AI_HUMAN -> "${activeMood.labelBn} • $activeRoleLabel"
                                    CartoonVoiceMode.LOADING_AI -> "AI কণ্ঠ প্রস্তুত হচ্ছে..."
                                    CartoonVoiceMode.DEVICE_FALLBACK -> if (isUsingNeuralPhoneVoice) {
                                        "নিউরাল কণ্ঠ • ${activeMood.labelBn}"
                                    } else {
                                        "ফোন কণ্ঠ • ${activeMood.labelBn}"
                                    }
                                    CartoonVoiceMode.MUTED -> "মিউট"
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (voiceMode == CartoonVoiceMode.LOADING_AI) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(11.dp),
                                                strokeWidth = 1.6.dp,
                                                color = badgeColor
                                            )
                                        } else if (voiceMode == CartoonVoiceMode.AI_HUMAN || (voiceMode == CartoonVoiceMode.DEVICE_FALLBACK && isUsingNeuralPhoneVoice)) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = badgeColor,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Text(
                                text = currentBeat.narratorTextBn,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (isVoiceEnabled && voiceMode == CartoonVoiceMode.DEVICE_FALLBACK &&
                        (!isDeviceOnline || (isAiVoiceEnabled && !lastAiErrorReason.isNullOrBlank()))
                    ) {
                        val isOfflineLocal = !isDeviceOnline
                        val isCompactVoice = activePhoneVoice?.isCompactOrLegacy == true || availablePhoneVoices.isEmpty()
                        val noticeTint = when {
                            isOfflineLocal && !isCompactVoice -> Color(0xFF0EA5E9)
                            isQuotaCooldown -> Color(0xFF0EA5E9)
                            else -> GoldCartoon
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = noticeTint.copy(alpha = 0.11f),
                            border = BorderStroke(1.dp, noticeTint.copy(alpha = 0.38f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seerah_cartoon_ai_error_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            isOfflineLocal && isCompactVoice -> "অফলাইন কম্প্যাক্ট কণ্ঠ চলছে • HD বাংলা ভয়েস নিন"
                                            isOfflineLocal -> "অফলাইনে ফোনের স্পষ্ট বাংলা কণ্ঠে চলছে"
                                            isQuotaCooldown && isUsingNeuralPhoneVoice -> "স্পষ্ট বাংলা নিউরাল ফোন কণ্ঠে চলছে"
                                            isQuotaCooldown -> "স্পষ্ট বাংলা ফোন কণ্ঠে চলছে"
                                            else -> "AI কণ্ঠের বদলে স্পষ্ট ফোন কণ্ঠ চলছে"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = noticeTint,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            isOfflineLocal && isCompactVoice -> "আরও স্পষ্ট মানুষের মতো উচ্চারণের জন্য Google HD অফলাইন বাংলা কণ্ঠ ডাউনলোড করুন বা অনলাইনে পর্বটি সেভ করুন।"
                                            isOfflineLocal -> "ইন্টারনেট থাকলে 'অফলাইনে সেভ' চাপলে পুরো পর্বে আসল মানবসদৃশ AI কণ্ঠ অফলাইনেও বাজবে।"
                                            isQuotaCooldown -> "AI কোটা আপাতত পূর্ণ — ফোনের পরিষ্কার উচ্চারণ ও কৌতূহলী স্বরে গল্প চলছে"
                                            else -> lastAiErrorReason.orEmpty()
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (isOfflineLocal) {
                                            showVoicePickerDialog = true
                                        } else {
                                            CartoonAiVoiceService.resetPreferredTier()
                                            aiConfigBlocked = false
                                            isQuotaCooldown = false
                                            lastAiErrorReason = null
                                            lastPlaybackErrorReason = null
                                            aiRetryCounter += 1
                                            onToast("AI মানবসদৃশ ভয়েস পুনরায় চেষ্টা করা হচ্ছে...")
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("seerah_cartoon_ai_retry_btn")
                                ) {
                                    Text(
                                        text = if (isOfflineLocal) "কণ্ঠ ঠিক করুন" else "আবার চেষ্টা",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (activeSeries) {
                            CartoonSeries.AR_RAHEEQ_FULL -> "আর-রাহীকুল মাখতূম (৪২ অধ্যায় • ${SeerahCartoonDataset.scenes.size.toCartoonBnDigits()} কার্টুন পর্ব)"
                            CartoonSeries.PROPHETS_STORIES -> "নবীদের কাহিনী, খিজির ও আসহাবে কাহফ (${ProphetCartoonDataset.scenes.size.toCartoonBnDigits()}টি পর্ব)"
                            CartoonSeries.SAHABA_STORIES -> "খোলাফায়ে রাশেদীন ও সাহাবীদের জীবনী (${SahabaCartoonDataset.scenes.size.toCartoonBnDigits()}টি পর্ব)"
                            CartoonSeries.KIDS_ADAB_SALAH -> "নামায, ওযু ও দৈনন্দিন আদব কার্টুন (${KidsAdabCartoonDataset.scenes.size.toCartoonBnDigits()}টি পর্ব)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        state = thumbListState,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        itemsIndexed(scenes) { index, scene ->
                            CartoonEpisodeThumbnailCard(
                                scene = scene,
                                isSelected = index == safePage,
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = index,
                                            animationSpec = tween(550, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    isPlaying = true
                                }
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentScene.episodeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentScene.summaryBn,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 21.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Expandable Full Story Script Card (all scenes in one readable timeline)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, GoldCartoon.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seerah_cartoon_full_script_card")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isFullScriptExpanded = !isFullScriptExpanded }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = GoldCartoon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "পূর্ণ গল্পের সব দৃশ্য পড়ুন (${currentScene.beats.size} দৃশ্য)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "যেকোনো দৃশ্যে ট্যাপ করলেই কার্টুন সেখান থেকে চালু হবে",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isFullScriptExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (isFullScriptExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                                    tint = GoldCartoon
                                )
                            }

                            if (isFullScriptExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    currentScene.beats.forEachIndexed { idx, sceneBeat ->
                                        val isCurrent = idx == safeBeatIndex
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isCurrent) {
                                                GoldCartoon.copy(alpha = 0.14f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            },
                                            border = if (isCurrent) {
                                                BorderStroke(1.2.dp, GoldCartoon.copy(alpha = 0.65f))
                                            } else {
                                                null
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    audioPlayer.stop()
                                                    voiceController.stop()
                                                    pausedBeatKey = null
                                                    pausedAiPositionMs = 0
                                                    beatProgress = 0f
                                                    beatIndex = idx
                                                    isPlaying = true
                                                }
                                                .testTag("cartoon_script_scene_${idx + 1}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "দৃশ্য ${idx + 1} • ${sceneBeat.speaker}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (sceneBeat.isLibraryQa) Color(0xFF38BDF8) else GoldCartoon,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (isCurrent) {
                                                        Text(
                                                            text = "চলছে",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = AiVoiceGreen,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = sceneBeat.narratorTextBn,
                                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    IslamicOrnamentDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                audioPlayer.stop()
                                voiceController.stop()
                                pausedBeatKey = null
                                pausedAiPositionMs = 0
                                beatIndex = 0
                                beatProgress = 0f
                                isPlaying = true
                                onToast("পর্ব ${safePage + 1} শুরু থেকে চলছে")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার দেখুন", maxLines = 1)
                        }
                        if (activeSeries == CartoonSeries.AR_RAHEEQ_FULL) {
                            Button(
                                onClick = {
                                    audioPlayer.stop()
                                    voiceController.stop()
                                    onOpenArRaheeqChapter(currentScene.arRaheeqChapterStart.coerceAtLeast(1))
                                },
                                modifier = Modifier
                                    .weight(1.35f)
                                    .testTag("seerah_cartoon_open_book"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (currentScene.arRaheeqRangeLabelBn.isNotBlank()) {
                                        "${currentScene.arRaheeqRangeLabelBn} পড়ুন"
                                    } else {
                                        "আর-রাহীকুল মাখতূম"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    audioPlayer.stop()
                                    voiceController.stop()
                                    onSelectSeries(CartoonSeries.AR_RAHEEQ_FULL)
                                },
                                modifier = Modifier
                                    .weight(1.35f)
                                    .testTag("seerah_cartoon_switch_seerah"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("পূর্ণ সীরাত দেখুন", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (showVoicePickerDialog) {
            AlertDialog(
                onDismissRequest = { showVoicePickerDialog = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = GoldCartoon
                        )
                        Text(
                            text = "অফলাইন ও ফোনের বাংলা কণ্ঠ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "আপনার ফোনে থাকা সবচেয়ে স্পষ্ট কণ্ঠটি বেছে নিন। অফলাইনে আসল মানবসদৃশ কণ্ঠ পেতে অনলাইনে থাকাকালীন 'অফলাইনে সেভ' বাটনও ব্যবহার করতে পারেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (availablePhoneVoices.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldCartoon.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, GoldCartoon.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "ফোনে অতিরিক্ত বাংলা অফলাইন ভয়েস পাওয়া যায়নি। নিচের বাটন থেকে Google HD বাংলা ভয়েস ডাউনলোড করুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            availablePhoneVoices.take(6).forEach { option ->
                                val isSelected = option.voiceName == activePhoneVoice?.voiceName
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        GoldCartoon.copy(alpha = 0.15f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) GoldCartoon else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            voiceController.selectVoice(option.voiceName)
                                            selectedPhoneVoiceName = option.voiceName
                                            aiRetryCounter += 1
                                            showVoicePickerDialog = false
                                            onToast("${option.labelBn} নির্বাচিত হয়েছে")
                                        }
                                        .testTag("voice_option_${option.voiceName}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isSelected) GoldCartoon else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = option.labelBn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = when {
                                                    option.isNeuralNetwork -> "নিউরাল নেটওয়ার্ক • ${option.localeTag}"
                                                    option.isCompactOrLegacy -> "বেসিক কম্প্যাক্ট • ${option.localeTag}"
                                                    else -> "স্পষ্ট অফলাইন কণ্ঠ • ${option.localeTag}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = AiVoiceGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val opened = CartoonVoiceController.openInstallOfflineVoiceData(context)
                                if (!opened) {
                                    onToast("Settings > Accessibility / Text-to-speech থেকে বাংলা ভয়েস ডাউনলোড করুন")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seerah_cartoon_install_hd_voice")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Google HD অফলাইন বাংলা কণ্ঠ ডাউনলোড",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showVoicePickerDialog = false }) {
                        Text("বন্ধ করুন")
                    }
                }
            )
        }
    }
}

@Composable
private fun CartoonVideoStageCard(
    scene: CartoonScene,
    allSceneCount: Int,
    currentSceneIndex: Int,
    beatIndex: Int,
    beatProgress: Float,
    sceneClockSeconds: Float,
    isPlaying: Boolean,
    isTalking: Boolean,
    voiceMode: CartoonVoiceMode,
    isUsingNeuralPhoneVoice: Boolean,
    activeMoodLabel: String,
    activeRoleLabel: String,
    showTapFeedback: Boolean,
    onTogglePlay: () -> Unit
) {
    val beat = scene.beats[beatIndex.coerceIn(0, scene.beats.lastIndex)]

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CinemaDark),
        border = BorderStroke(2.dp, GoldCartoon.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onTogglePlay() }
            .testTag("seerah_cartoon_stage_${scene.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SeerahCartoonStageCanvas(
                visualScene = beat.visualScene,
                timeSeconds = sceneClockSeconds,
                beatProgress = beatProgress,
                isTalking = isTalking,
                qaLabel = beat.qaQuestionLabel,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    scene.beats.forEachIndexed { idx, _ ->
                        val fill = when {
                            idx < beatIndex -> 1f
                            idx == beatIndex -> beatProgress
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fill.coerceIn(0f, 1f))
                                    .background(GoldBrightCartoon)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.62f),
                        border = BorderStroke(1.dp, GoldCartoon.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(if (isPlaying) Color(0xFF4ADE80) else GoldCartoon, CircleShape)
                            )
                            Text(
                                text = "পর্ব ${currentSceneIndex + 1}/$allSceneCount • ${scene.shortTitleBn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (beat.isLibraryQa) Color(0xFF0284C7) else GoldCartoon
                    ) {
                        val badgeLabel = when {
                            beat.isLibraryQa -> "প্রশ্নোত্তর"
                            scene.arRaheeqRangeLabelBn.isNotBlank() -> scene.arRaheeqRangeLabelBn
                            isPlaying -> "2D CARTOON"
                            else -> "PAUSED"
                        }
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (beat.isLibraryQa) Color.White else CartoonEmerald,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = !isPlaying || showTapFeedback,
                enter = fadeIn(tween(150)) + scaleIn(tween(150)),
                exit = fadeOut(tween(250)) + scaleOut(tween(250)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.Black.copy(alpha = 0.62f), CircleShape)
                        .border(2.dp, GoldCartoon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "বিরতি" else "চালান",
                        tint = GoldBrightCartoon,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = beat,
                transitionSpec = {
                    (fadeIn(tween(280)) + slideInVertically { it / 3 }) togetherWith
                        (fadeOut(tween(180)) + slideOutVertically { -it / 4 })
                },
                label = "cartoon_subtitle",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) { shownBeat ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (shownBeat.isLibraryQa) Color(0xFF0F172A).copy(alpha = 0.86f) else Color.Black.copy(alpha = 0.78f),
                    border = BorderStroke(
                        1.dp,
                        if (shownBeat.isLibraryQa) Color(0xFF38BDF8).copy(alpha = 0.7f) else GoldCartoon.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = shownBeat.speaker,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (shownBeat.isLibraryQa) Color(0xFF7DD3FC) else GoldBrightCartoon,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            val stageVoiceText = when (voiceMode) {
                                CartoonVoiceMode.AI_HUMAN -> "AI • $activeMoodLabel"
                                CartoonVoiceMode.LOADING_AI -> "AI কণ্ঠ তৈরি হচ্ছে..."
                                CartoonVoiceMode.DEVICE_FALLBACK -> if (isUsingNeuralPhoneVoice) {
                                    "নিউরাল • $activeMoodLabel"
                                } else {
                                    "ফোন • $activeMoodLabel"
                                }
                                CartoonVoiceMode.MUTED -> "মিউট"
                            }
                            val stageVoiceColor = when (voiceMode) {
                                CartoonVoiceMode.AI_HUMAN -> Color(0xFF4ADE80)
                                CartoonVoiceMode.LOADING_AI -> GoldBrightCartoon
                                CartoonVoiceMode.DEVICE_FALLBACK -> if (isUsingNeuralPhoneVoice) Color(0xFF38BDF8) else GoldBrightCartoon
                                CartoonVoiceMode.MUTED -> Color.White.copy(alpha = 0.65f)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (voiceMode == CartoonVoiceMode.AI_HUMAN || (voiceMode == CartoonVoiceMode.DEVICE_FALLBACK && isUsingNeuralPhoneVoice)) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = stageVoiceColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                } else if (voiceMode == CartoonVoiceMode.LOADING_AI) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(10.dp),
                                        strokeWidth = 1.4.dp,
                                        color = stageVoiceColor
                                    )
                                }
                                Text(
                                    text = stageVoiceText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = stageVoiceColor,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = shownBeat.subtitleBn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartoonEpisodeThumbnailCard(
    scene: CartoonScene,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) GoldCartoon else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .width(146.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("seerah_thumb_${scene.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
            ) {
                SeerahCartoonStageCanvas(
                    visualScene = scene.previewScene,
                    timeSeconds = scene.episodeNumber * 0.6f,
                    beatProgress = 0.75f,
                    isTalking = false,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (isSelected) 0.08f else 0.28f))
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) GoldCartoon else Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = if (scene.arRaheeqRangeLabelBn.isNotBlank()) {
                            "পর্ব ${scene.episodeNumber} • ${scene.arRaheeqRangeLabelBn}"
                        } else {
                            "পর্ব ${scene.episodeNumber}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) CartoonEmerald else Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = scene.formattedDurationBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBrightCartoon,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "চলছে",
                            tint = GoldBrightCartoon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Text(
                text = scene.shortTitleBn,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) GoldCartoon else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
            )
        }
    }
}
