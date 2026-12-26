package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AlHaqqDatabase
import com.example.data.CachedResearchEntity
import com.example.data.NetworkMonitor
import com.example.data.quran.OfflineQuranFallbackCatalog
import com.example.data.quran.QURAN_RECITERS
import com.example.data.quran.QuranApiCodec
import com.example.data.quran.QuranApiRepository
import com.example.data.quran.QuranOfflineAudioCache
import com.example.data.quran.QuranReaderAyah
import com.example.data.quran.QuranReciter
import com.example.data.quran.SurahMeta
import com.example.data.quran.surahNameBn
import com.example.data.topics.QuranAyahEntry
import com.example.ui.components.cartoon.CartoonVoiceSanitizer
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareDawahImageCard
import com.example.ui.theme.AmiriArabicFamily
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

private const val AUDIO_PREFS_CACHE_KEY = "QURAN_AUDIO_PREFS"

@Composable
fun QuranSurahListScreen(
    onBack: () -> Unit,
    onOpenTafsir: (QuranAyahEntry) -> Unit,
    onOpenOtherReligions: (QuranAyahEntry) -> Unit = onOpenTafsir,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AlHaqqDatabase.getInstance(context).alHaqqDao() }
    val repo = remember { QuranApiRepository() }

    var surahs by remember { mutableStateOf<List<SurahMeta>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var selectedSurah by remember { mutableStateOf<SurahMeta?>(null) }
    var selectedReciter by remember { mutableStateOf(QURAN_RECITERS.first()) }
    var withBanglaMeaning by remember { mutableStateOf(false) }
    var offlineSurahNumbers by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var isDownloadingOfflinePack by remember { mutableStateOf(false) }
    var downloadProgressNum by remember { mutableIntStateOf(0) }

    fun saveAudioPrefs(reciter: QuranReciter, banglaOn: Boolean) {
        scope.launch {
            val json = JSONObject()
                .put("reciterId", reciter.id)
                .put("banglaMeaning", banglaOn)
                .toString()
            dao.putCachedResearch(CachedResearchEntity(AUDIO_PREFS_CACHE_KEY, json))
        }
    }

    suspend fun refreshOfflineSurahSet() {
        val keys = runCatching { dao.getCachedKeysWithPrefix("QURAN_SURAH_%") }.getOrDefault(emptyList())
        val cachedNums = keys.mapNotNull { k ->
            k.removePrefix("QURAN_SURAH_").toIntOrNull()
        }.toSet()
        offlineSurahNumbers = cachedNums
    }

    fun startOfflineQuranPackDownload() {
        if (isDownloadingOfflinePack) return
        if (!NetworkMonitor.isDeviceOnline(context)) {
            onToast("অফলাইন প্যাক ডাউনলোড করতে সাময়িকভাবে ইন্টারনেট চালু করুন; বিল্ট-ইন সূরাগুলো এখনই অফলাইনে চলবে।")
            return
        }
        scope.launch {
            isDownloadingOfflinePack = true
            downloadProgressNum = 0
            try {
                for (num in 1..114) {
                    val key = "QURAN_SURAH_$num"
                    val exists = dao.getCachedResearch(key)
                    if (exists.isNullOrBlank()) {
                        val raw = repo.fetchSurahWithTranslationAndAudioJson(num)
                        if (!raw.isNullOrBlank()) {
                            dao.putCachedResearch(CachedResearchEntity(key, raw))
                        }
                    }
                    downloadProgressNum = num
                    if (num % 5 == 0) refreshOfflineSurahSet()
                }
                refreshOfflineSurahSet()
                onToast("আলহামদুলিল্লাহ! সম্পূর্ণ ১১৪ সূরা অফলাইনের জন্য সংরক্ষিত হয়েছে।")
            } finally {
                isDownloadingOfflinePack = false
            }
        }
    }

    fun loadSurahsAndPrefs() {
        scope.launch {
            isLoading = true
            errorMsg = null
            val prefsRaw = dao.getCachedResearch(AUDIO_PREFS_CACHE_KEY)
            if (!prefsRaw.isNullOrBlank()) {
                runCatching {
                    val obj = JSONObject(prefsRaw)
                    val rid = obj.optString("reciterId")
                    QURAN_RECITERS.find { it.id == rid }?.let { selectedReciter = it }
                    withBanglaMeaning = obj.optBoolean("banglaMeaning", false)
                }
            }
            refreshOfflineSurahSet()
            val cached = dao.getCachedResearch("QURAN_SURAH_LIST")
            if (!cached.isNullOrBlank()) {
                val parsed = QuranApiCodec.parseSurahList(cached)
                if (parsed.isNotEmpty()) {
                    surahs = parsed
                    isLoading = false
                    return@launch
                }
            }
            if (NetworkMonitor.isDeviceOnline(context)) {
                val raw = repo.fetchAllSurahsJson()
                if (!raw.isNullOrBlank()) {
                    val parsed = QuranApiCodec.parseSurahList(raw)
                    if (parsed.isNotEmpty()) {
                        dao.putCachedResearch(CachedResearchEntity("QURAN_SURAH_LIST", raw))
                        surahs = parsed
                        isLoading = false
                        return@launch
                    }
                }
            }
            // Guaranteed instant offline 114-Surah metadata catalog
            surahs = OfflineQuranFallbackCatalog.BUNDLED_114_SURAH_META
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadSurahsAndPrefs() }

    val activeSurah = selectedSurah
    if (activeSurah != null) {
        QuranSurahReaderScreen(
            surah = activeSurah,
            repo = repo,
            selectedReciter = selectedReciter,
            withBanglaMeaning = withBanglaMeaning,
            onSelectReciter = { reciter ->
                selectedReciter = reciter
                saveAudioPrefs(reciter, withBanglaMeaning)
            },
            onToggleBanglaMeaning = {
                val next = !withBanglaMeaning
                withBanglaMeaning = next
                saveAudioPrefs(selectedReciter, next)
            },
            onBack = { selectedSurah = null },
            onOpenTafsir = onOpenTafsir,
            onOpenOtherReligions = onOpenOtherReligions,
            onToast = onToast
        )
        return
    }

    BackHandler { onBack() }

    val filtered = remember(surahs, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) surahs else surahs.filter {
            it.number.toString() == q ||
                surahNameBn(it.number).lowercase().contains(q) ||
                it.nameEnglish.lowercase().contains(q) ||
                it.nameArabic.contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 780.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("quran_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("আল-কুরআনুল কারীম", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "১১৪ সূরা • ৭ কারীর তিলাওয়াত • বাংলা অর্থসহ অডিও",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("সূরার নাম বা নম্বর (১–১১৪) লিখুন...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("quran_search_input")
        )

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            errorMsg != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
                    Text(errorMsg.orEmpty(), textAlign = TextAlign.Center)
                    Button(onClick = { loadSurahsAndPrefs() }) { Text("আবার চেষ্টা করুন") }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    val totalOfflineReady = (1..114).count {
                        it in offlineSurahNumbers || OfflineQuranFallbackCatalog.hasBundledText(it)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.OfflinePin,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "অফলাইন কুরআন প্রস্তুত: $totalOfflineReady / ১১৪ সূরা",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (totalOfflineReady < 114) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(enabled = !isDownloadingOfflinePack) {
                                                startOfflineQuranPackDownload()
                                            }
                                            .testTag("quran_download_all_offline")
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                            Text(
                                                text = if (isDownloadingOfflinePack) "$downloadProgressNum/১১৪..." else "সব সেভ করুন",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            if (isDownloadingOfflinePack) {
                                LinearProgressIndicator(
                                    progress = { (downloadProgressNum / 114f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                itemsIndexed(filtered, key = { _, it -> it.number }) { _, surah ->
                    val isOfflineReady = surah.number in offlineSurahNumbers ||
                        OfflineQuranFallbackCatalog.hasBundledText(surah.number)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("surah_card_${surah.number}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedSurah = surah },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${surah.number}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(surahNameBn(surah.number), style = MaterialTheme.typography.titleMedium)
                                    if (isOfflineReady) {
                                        Icon(
                                            imageVector = Icons.Rounded.OfflinePin,
                                            contentDescription = "অফলাইনে উপলব্ধ",
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${surah.nameEnglish} • ${surah.revelationBn} • ${surah.ayahCount} আয়াত",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = surah.nameArabic,
                                fontFamily = AmiriArabicFamily,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranSurahReaderScreen(
    surah: SurahMeta,
    repo: QuranApiRepository,
    selectedReciter: QuranReciter,
    withBanglaMeaning: Boolean,
    onSelectReciter: (QuranReciter) -> Unit,
    onToggleBanglaMeaning: () -> Unit,
    onBack: () -> Unit,
    onOpenTafsir: (QuranAyahEntry) -> Unit,
    onOpenOtherReligions: (QuranAyahEntry) -> Unit = onOpenTafsir,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AlHaqqDatabase.getInstance(context).alHaqqDao() }
    val listState = rememberLazyListState()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var ayahs by remember { mutableStateOf<List<QuranReaderAyah>>(emptyList()) }
    var reciterAudioMap by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingReciterAudio by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var playingAyah by remember { mutableIntStateOf(-1) }
    var isFullSurahMode by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var isPreparingAudio by remember { mutableStateOf(false) }
    var isSpeakingBangla by remember { mutableStateOf(false) }
    var isSpeakingArabicTts by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var banglaTtsAvailable by remember { mutableStateOf(false) }
    var arabicTtsAvailable by remember { mutableStateOf(false) }
    var offlineAudioCount by remember { mutableIntStateOf(0) }
    var isDownloadingSurahAudio by remember { mutableStateOf(false) }

    val latestAyahs by rememberUpdatedState(ayahs)
    val latestFullSurah by rememberUpdatedState(isFullSurahMode)
    val latestWithBangla by rememberUpdatedState(withBanglaMeaning)
    val latestReciter by rememberUpdatedState(selectedReciter)
    val latestAudioMap by rememberUpdatedState(reciterAudioMap)
    val latestPaused by rememberUpdatedState(isPaused)
    val latestSpeakingBangla by rememberUpdatedState(isSpeakingBangla)
    val latestSpeakingArabicTts by rememberUpdatedState(isSpeakingArabicTts)
    val latestBanglaTtsAvailable by rememberUpdatedState(banglaTtsAvailable)
    val latestArabicTtsAvailable by rememberUpdatedState(arabicTtsAvailable)

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlayerPrepared by remember { mutableStateOf(false) }
    var playbackSessionId by remember { mutableIntStateOf(0) }
    var ttsRef by remember { mutableStateOf<TextToSpeech?>(null) }

    fun refreshOfflineAudioCount() {
        offlineAudioCount = QuranOfflineAudioCache.countCachedAyahsForSurah(
            context = context,
            reciterId = selectedReciter.id,
            surahNumber = surah.number,
            totalAyahs = ayahs.size
        )
    }

    fun startDownloadSurahAudio(showToastWhenDone: Boolean = true) {
        if (isDownloadingSurahAudio || ayahs.isEmpty()) return
        if (!NetworkMonitor.isDeviceOnline(context)) {
            if (showToastWhenDone) {
                onToast("এই সূরার কারী তিলাওয়াত অডিও সেভ করতে সাময়িকভাবে ইন্টারনেট চালু করুন।")
            }
            return
        }
        scope.launch {
            isDownloadingSurahAudio = true
            try {
                val targetReciter = selectedReciter
                val saved = QuranOfflineAudioCache.preCacheSurahAyahs(
                    context = context,
                    reciter = targetReciter,
                    ayahs = ayahs,
                    audioMap = reciterAudioMap
                ) { done, _ ->
                    offlineAudioCount = done
                }
                offlineAudioCount = saved
                if (showToastWhenDone && saved >= ayahs.size) {
                    onToast("আলহামদুলিল্লাহ! সূরা ${surahNameBn(surah.number)}-এর সম্পূর্ণ তিলাওয়াত অফলাইনে সেভ হয়েছে।")
                }
            } finally {
                isDownloadingSurahAudio = false
            }
        }
    }

    fun applyTtsLocalePreferOffline(engine: TextToSpeech, preferredTags: List<String>): Boolean {
        val online = NetworkMonitor.isDeviceOnline(context)
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        for (tag in preferredTags) {
            val loc = Locale.forLanguageTag(tag)
            if (engine.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE) {
                val bestVoice = voices
                    .filter { v ->
                        v.locale?.language.equals(loc.language, ignoreCase = true) &&
                            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in v.features
                    }
                    .sortedWith(
                        compareByDescending<Voice> { !online && !it.isNetworkConnectionRequired }
                            .thenByDescending { it.locale?.country.equals(loc.country, ignoreCase = true) }
                            .thenByDescending { it.quality }
                    )
                    .firstOrNull()
                if (bestVoice != null) {
                    runCatching { engine.voice = bestVoice }
                } else {
                    runCatching { engine.language = loc }
                }
                return true
            }
        }
        return false
    }

    fun releaseMediaPlayer() {
        val mp = mediaPlayerRef
        mediaPlayerRef = null
        val wasPrepared = isPlayerPrepared
        isPlayerPrepared = false
        if (mp != null) {
            runCatching {
                mp.setOnPreparedListener(null)
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
                if (wasPrepared && mp.isPlaying) {
                    mp.stop()
                }
            }
            runCatching { mp.release() }
        }
    }

    val playAyahRef = remember { mutableStateOf<(QuranReaderAyah, Boolean) -> Unit>({ _, _ -> }) }
    val stopPlaybackRef = remember { mutableStateOf<() -> Unit>({}) }

    fun resolveAudioUrl(ayah: QuranReaderAyah): String {
        val fromMap = latestAudioMap[ayah.numberInSurah]
        if (!fromMap.isNullOrBlank()) return fromMap
        if (latestReciter.id == "ar.alafasy" && ayah.audioUrl.isNotBlank()) return ayah.audioUrl
        return QuranApiCodec.buildFallbackAyahAudioUrl(latestReciter, ayah.globalNumber)
    }

    fun speakBanglaOrAdvance(ayah: QuranReaderAyah) {
        val currentList = latestAyahs
        val idx = currentList.indexOfFirst { it.numberInSurah == ayah.numberInSurah }
        val nextAyah = if (latestFullSurah && idx >= 0 && idx + 1 < currentList.size) currentList[idx + 1] else null

        if (latestPaused) return

        val engine = ttsRef
        if (latestWithBangla && engine != null && ttsReady && latestBanglaTtsAvailable && ayah.banglaText.isNotBlank()) {
            applyTtsLocalePreferOffline(engine, listOf("bn-BD", "bn-IN"))
            engine.setSpeechRate(0.95f)
            isSpeakingArabicTts = false
            isSpeakingBangla = true
            isPreparingAudio = false
            val uttId = "ayah_bn_${ayah.surahNumber}_${ayah.numberInSurah}"
            val spokenBn = CartoonVoiceSanitizer.sanitizeForDeviceTts(ayah.banglaText)
            engine.playSilentUtterance(160L, TextToSpeech.QUEUE_FLUSH, "ayahwarm_${ayah.numberInSurah}")
            engine.speak(spokenBn, TextToSpeech.QUEUE_ADD, null, uttId)
        } else {
            if (latestWithBangla && !latestBanglaTtsAvailable) {
                onToast("বাংলা ভয়েস (TTS) এই ডিভাইসে ইনস্টল নেই; আরবি তিলাওয়াত চলছে")
            }
            isSpeakingBangla = false
            isSpeakingArabicTts = false
            if (nextAyah != null) {
                playAyahRef.value(nextAyah, true)
            } else {
                stopPlaybackRef.value()
            }
        }
    }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            mainHandler.post {
                val initializedEngine = engine ?: return@post
                if (status == TextToSpeech.SUCCESS) {
                    val bd = Locale.forLanguageTag("bn-BD")
                    val ind = Locale.forLanguageTag("bn-IN")
                    val arSa = Locale.forLanguageTag("ar-SA")
                    val arGen = Locale.forLanguageTag("ar")
                    val hasBn = initializedEngine.isLanguageAvailable(bd) >= TextToSpeech.LANG_AVAILABLE ||
                        initializedEngine.isLanguageAvailable(ind) >= TextToSpeech.LANG_AVAILABLE
                    val hasAr = initializedEngine.isLanguageAvailable(arSa) >= TextToSpeech.LANG_AVAILABLE ||
                        initializedEngine.isLanguageAvailable(arGen) >= TextToSpeech.LANG_AVAILABLE
                    if (hasBn) {
                        applyTtsLocalePreferOffline(initializedEngine, listOf("bn-BD", "bn-IN"))
                    }
                    initializedEngine.setSpeechRate(0.95f)
                    banglaTtsAvailable = hasBn
                    arabicTtsAvailable = hasAr
                    ttsReady = true
                    initializedEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (latestPaused) return@post
                                val id = utteranceId ?: return@post
                                if (id.startsWith("ayah_ar_") && latestSpeakingArabicTts) {
                                    isSpeakingArabicTts = false
                                    val curAyahNum = id.substringAfterLast('_').toIntOrNull() ?: return@post
                                    val curAyah = latestAyahs.firstOrNull { it.numberInSurah == curAyahNum }
                                    if (curAyah != null) {
                                        if (latestWithBangla && latestBanglaTtsAvailable) {
                                            speakBanglaOrAdvance(curAyah)
                                        } else {
                                            val list = latestAyahs
                                            val idx = list.indexOfFirst { it.numberInSurah == curAyahNum }
                                            if (latestFullSurah && idx >= 0 && idx + 1 < list.size) {
                                                playAyahRef.value(list[idx + 1], true)
                                            } else {
                                                stopPlaybackRef.value()
                                            }
                                        }
                                    }
                                    return@post
                                }
                                if (id.startsWith("ayah_bn_") && latestSpeakingBangla) {
                                    isSpeakingBangla = false
                                    val curAyahNum = id.substringAfterLast('_').toIntOrNull() ?: return@post
                                    if (latestFullSurah) {
                                        val list = latestAyahs
                                        val idx = list.indexOfFirst { it.numberInSurah == curAyahNum }
                                        if (idx >= 0 && idx + 1 < list.size) {
                                            playAyahRef.value(list[idx + 1], true)
                                        } else {
                                            stopPlaybackRef.value()
                                        }
                                    } else {
                                        stopPlaybackRef.value()
                                    }
                                }
                            }
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                val id = utteranceId.orEmpty()
                                isSpeakingBangla = false
                                isSpeakingArabicTts = false
                                if (latestFullSurah && !latestPaused) {
                                    val curAyahNum = id.substringAfterLast('_').toIntOrNull()
                                    val list = latestAyahs
                                    val idx = list.indexOfFirst { it.numberInSurah == curAyahNum }
                                    if (idx >= 0 && idx + 1 < list.size) {
                                        playAyahRef.value(list[idx + 1], true)
                                    } else {
                                        stopPlaybackRef.value()
                                    }
                                }
                            }
                        }
                    })
                }
            }
        }
        ttsRef = engine

        onDispose {
            playbackSessionId += 1
            runCatching {
                ttsRef?.stop()
                ttsRef?.shutdown()
            }
            releaseMediaPlayer()
        }
    }

    stopPlaybackRef.value = {
        playbackSessionId += 1
        runCatching { ttsRef?.stop() }
        releaseMediaPlayer()
        playingAyah = -1
        isFullSurahMode = false
        isPaused = false
        isPreparingAudio = false
        isSpeakingBangla = false
        isSpeakingArabicTts = false
    }

    fun speakOfflineAyah(ayah: QuranReaderAyah, keepFullMode: Boolean) {
        val engine = ttsRef
        if (engine != null && ttsReady && latestArabicTtsAvailable && ayah.arabicText.isNotBlank()) {
            applyTtsLocalePreferOffline(engine, listOf("ar-SA", "ar"))
            engine.setSpeechRate(0.90f)
            isPreparingAudio = false
            isFullSurahMode = keepFullMode
            playingAyah = ayah.numberInSurah
            isPaused = false
            isSpeakingBangla = false
            isSpeakingArabicTts = true
            val uttId = "ayah_ar_${ayah.surahNumber}_${ayah.numberInSurah}"
            engine.playSilentUtterance(160L, TextToSpeech.QUEUE_FLUSH, "arwarm_${ayah.numberInSurah}")
            engine.speak(ayah.arabicText, TextToSpeech.QUEUE_ADD, null, uttId)
            return
        }
        if (engine != null && ttsReady && latestBanglaTtsAvailable && ayah.banglaText.isNotBlank()) {
            applyTtsLocalePreferOffline(engine, listOf("bn-BD", "bn-IN"))
            engine.setSpeechRate(0.95f)
            isPreparingAudio = false
            isFullSurahMode = keepFullMode
            playingAyah = ayah.numberInSurah
            isPaused = false
            isSpeakingArabicTts = false
            isSpeakingBangla = true
            val uttId = "ayah_bn_${ayah.surahNumber}_${ayah.numberInSurah}"
            val spokenBn = CartoonVoiceSanitizer.sanitizeForDeviceTts(ayah.banglaText)
            engine.playSilentUtterance(160L, TextToSpeech.QUEUE_FLUSH, "ayahwarm_${ayah.numberInSurah}")
            engine.speak(spokenBn, TextToSpeech.QUEUE_ADD, null, uttId)
        } else {
            stopPlaybackRef.value()
            onToast("অফলাইনে কুরআন তিলাওয়াত শুনতে অনলাইনে একবার এই সূরার অডিও সেভ করুন")
        }
    }

    playAyahRef.value = { ayah, keepFullMode ->
        val cachedMp3 = QuranOfflineAudioCache.getBestCachedAyahAudioFile(
            context = context,
            preferredReciterId = latestReciter.id,
            surahNumber = ayah.surahNumber,
            ayahNumberInSurah = ayah.numberInSurah
        )
        val isOnlineNow = NetworkMonitor.isDeviceOnline(context)

        if (cachedMp3 == null && !isOnlineNow) {
            onToast("অফলাইন ভয়েসে তিলাওয়াত চলছে (কারী তিলাওয়াতের জন্য অনলাইনে 'অডিও অফলাইন সেভ' করুন)")
            speakOfflineAyah(ayah, keepFullMode)
        } else {
            val url = if (cachedMp3 == null) resolveAudioUrl(ayah) else ""
            if (cachedMp3 == null && url.isBlank()) {
                speakOfflineAyah(ayah, keepFullMode)
            } else {
                val session = playbackSessionId + 1
                playbackSessionId = session
                runCatching { ttsRef?.stop() }
                releaseMediaPlayer()
                isSpeakingBangla = false
                isSpeakingArabicTts = false
                isPaused = false
                isFullSurahMode = keepFullMode
                playingAyah = ayah.numberInSurah
                isPreparingAudio = cachedMp3 == null

                if (cachedMp3 == null && isOnlineNow && url.isNotBlank()) {
                    val reciterIdToCache = latestReciter.id
                    scope.launch {
                        val saved = QuranOfflineAudioCache.ensureAyahAudioCached(
                            context = context,
                            reciterId = reciterIdToCache,
                            surahNumber = ayah.surahNumber,
                            ayahNumberInSurah = ayah.numberInSurah,
                            audioUrl = url
                        )
                        if (saved != null) {
                            refreshOfflineAudioCount()
                        }
                    }
                }

                try {
                    val mp = MediaPlayer()
                    mediaPlayerRef = mp
                    mp.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    if (cachedMp3 != null) {
                        mp.setDataSource(cachedMp3.absolutePath)
                    } else {
                        mp.setDataSource(url)
                    }
                    mp.setOnPreparedListener { preparedMp ->
                        mainHandler.post {
                            if (session != playbackSessionId || mediaPlayerRef !== preparedMp) {
                                runCatching { preparedMp.release() }
                                return@post
                            }
                            isPlayerPrepared = true
                            isPreparingAudio = false
                            if (!latestPaused) {
                                runCatching { preparedMp.start() }
                            }
                        }
                    }
                    mp.setOnCompletionListener { completedMp ->
                        mainHandler.post {
                            if (session != playbackSessionId || mediaPlayerRef !== completedMp) return@post
                            releaseMediaPlayer()
                            speakBanglaOrAdvance(ayah)
                        }
                    }
                    mp.setOnErrorListener { errorMp, _, _ ->
                        mainHandler.post {
                            if (session != playbackSessionId || mediaPlayerRef !== errorMp) return@post
                            isPreparingAudio = false
                            releaseMediaPlayer()
                            speakOfflineAyah(ayah, latestFullSurah)
                        }
                        true
                    }
                    mp.prepareAsync()
                } catch (_: Exception) {
                    speakOfflineAyah(ayah, keepFullMode)
                }
            }
        }
    }

    // Auto-scroll smoothly when playingAyah advances
    LaunchedEffect(playingAyah, ayahs.size) {
        if (playingAyah > 0 && ayahs.isNotEmpty()) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == playingAyah }
            if (idx >= 0) {
                val hasBismillah = surah.number != 1 && surah.number != 9
                val targetIndex = if (hasBismillah) idx + 1 else idx
                runCatching { listState.animateScrollToItem(targetIndex) }
            }
        }
    }

    fun loadReciterUrls(reciter: QuranReciter, autoResumeAyah: Int? = null, keepFullMode: Boolean = false) {
        scope.launch {
            isLoadingReciterAudio = true
            val cacheKey = "QURAN_AUDIO_${surah.number}_${reciter.id}"
            var map: Map<Int, String> = emptyMap()
            val cached = dao.getCachedResearch(cacheKey)
            if (!cached.isNullOrBlank()) {
                map = QuranApiCodec.parseAudioEditionUrls(cached)
            }
            if (map.isEmpty()) {
                val raw = repo.fetchSurahAudioEditionJson(surah.number, reciter.id)
                if (!raw.isNullOrBlank()) {
                    val parsed = QuranApiCodec.parseAudioEditionUrls(raw)
                    if (parsed.isNotEmpty()) {
                        dao.putCachedResearch(CachedResearchEntity(cacheKey, raw))
                        map = parsed
                    }
                }
            }
            reciterAudioMap = map
            isLoadingReciterAudio = false
            refreshOfflineAudioCount()
            if (autoResumeAyah != null) {
                val target = ayahs.firstOrNull { it.numberInSurah == autoResumeAyah }
                if (target != null) {
                    playAyahRef.value(target, keepFullMode)
                }
            }
        }
    }

    fun togglePauseOrResume() {
        if (playingAyah <= 0) return
        val curAyah = ayahs.firstOrNull { it.numberInSurah == playingAyah } ?: return
        if (!isPaused) {
            isPaused = true
            if (isSpeakingBangla || isSpeakingArabicTts) {
                runCatching { ttsRef?.stop() }
            } else {
                val mp = mediaPlayerRef
                if (mp != null && isPlayerPrepared) {
                    runCatching { if (mp.isPlaying) mp.pause() }
                }
            }
        } else {
            isPaused = false
            if (isSpeakingBangla) {
                speakBanglaOrAdvance(curAyah)
            } else if (isSpeakingArabicTts) {
                speakOfflineAyah(curAyah, isFullSurahMode)
            } else {
                val mp = mediaPlayerRef
                if (mp != null && isPlayerPrepared) {
                    runCatching { mp.start() }.onFailure {
                        playAyahRef.value(curAyah, isFullSurahMode)
                    }
                } else if (!isPreparingAudio) {
                    playAyahRef.value(curAyah, isFullSurahMode)
                }
            }
        }
    }

    fun toggleFullSurah() {
        if (ayahs.isEmpty()) return
        if (isFullSurahMode && playingAyah > 0) {
            togglePauseOrResume()
        } else {
            val start = ayahs.firstOrNull { it.numberInSurah == playingAyah } ?: ayahs.first()
            playAyahRef.value(start, true)
        }
    }

    fun loadSurah() {
        scope.launch {
            isLoading = true
            errorMsg = null
            val cacheKey = "QURAN_SURAH_${surah.number}"
            val bnName = surahNameBn(surah.number)
            val cached = dao.getCachedResearch(cacheKey)
            if (!cached.isNullOrBlank()) {
                val parsed = QuranApiCodec.parseSurahAyahs(cached, bnName)
                if (parsed.isNotEmpty()) {
                    ayahs = parsed
                    isLoading = false
                    refreshOfflineAudioCount()
                    loadReciterUrls(selectedReciter)
                    if (NetworkMonitor.isDeviceOnline(context) && parsed.size <= 35) {
                        startDownloadSurahAudio(showToastWhenDone = false)
                    }
                    return@launch
                }
            }
            if (NetworkMonitor.isDeviceOnline(context)) {
                val raw = repo.fetchSurahWithTranslationAndAudioJson(surah.number)
                if (!raw.isNullOrBlank()) {
                    val parsed = QuranApiCodec.parseSurahAyahs(raw, bnName)
                    if (parsed.isNotEmpty()) {
                        dao.putCachedResearch(CachedResearchEntity(cacheKey, raw))
                        ayahs = parsed
                        isLoading = false
                        refreshOfflineAudioCount()
                        loadReciterUrls(selectedReciter)
                        if (parsed.size <= 35) {
                            startDownloadSurahAudio(showToastWhenDone = false)
                        }
                        return@launch
                    }
                }
            }
            val bundled = OfflineQuranFallbackCatalog.getBundledSurahAyahs(surah.number)
            if (bundled.isNotEmpty()) {
                ayahs = bundled
                isLoading = false
                refreshOfflineAudioCount()
                onToast("অফলাইন সংরক্ষিত সূরা থেকে প্রদর্শিত হচ্ছে")
                return@launch
            }
            errorMsg = "সূরা ${surahNameBn(surah.number)} এখনো অফলাইনে ডাউনলোড করা হয়নি। সূরা তালিকা থেকে 'সব সেভ করুন' বা একবার ইন্টারনেট চালু করে খুললে চিরস্থায়ীভাবে অফলাইনে সেভ হয়ে যাবে।"
            isLoading = false
        }
    }

    LaunchedEffect(surah.number) { loadSurah() }

    BackHandler {
        stopPlaybackRef.value()
        onBack()
    }

    if (showReciterSheet) {
        ReciterPickerBottomSheet(
            selectedReciter = selectedReciter,
            onSelect = { newReciter ->
                showReciterSheet = false
                if (newReciter.id != selectedReciter.id) {
                    val resumeAyah = if (playingAyah > 0) playingAyah else null
                    val keepFull = isFullSurahMode
                    onSelectReciter(newReciter)
                    onToast("কারী পরিবর্তিত হয়েছে: ${newReciter.nameBn}")
                    loadReciterUrls(newReciter, autoResumeAyah = resumeAyah, keepFullMode = keepFull)
                }
            },
            onDismiss = { showReciterSheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 780.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    stopPlaybackRef.value()
                    onBack()
                },
                modifier = Modifier.testTag("quran_reader_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("সূরা ${surahNameBn(surah.number)}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${surah.revelationBn} • ${surah.ayahCount} আয়াত • ${selectedReciter.nameBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                surah.nameArabic,
                fontFamily = AmiriArabicFamily,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 12.dp)
            )
        }

        if (!isLoading && errorMsg == null && ayahs.isNotEmpty()) {
            QuranAudioControlBar(
                selectedReciter = selectedReciter,
                withBanglaMeaning = withBanglaMeaning,
                isFullSurahPlaying = isFullSurahMode && playingAyah > 0 && !isPaused,
                isLoadingReciter = isLoadingReciterAudio,
                offlineCachedAyahsCount = offlineAudioCount,
                totalAyahsCount = ayahs.size,
                isCachingSurahAudio = isDownloadingSurahAudio,
                onToggleFullSurah = { toggleFullSurah() },
                onOpenReciterPicker = { showReciterSheet = true },
                onToggleBanglaMeaning = {
                    onToggleBanglaMeaning()
                    val msg = if (!withBanglaMeaning) {
                        if (ttsReady && !banglaTtsAvailable) {
                            "বাংলা অর্থসহ চালু (ডিভাইসে বাংলা ভয়েস ডাউনলোড করা প্রয়োজন)"
                        } else {
                            "এখন প্রতিটি আয়াতের আরবি তিলাওয়াতের পর বাংলা অর্থ শোনানো হবে"
                        }
                    } else {
                        "শুধু আরবি তিলাওয়াত চালু করা হয়েছে"
                    }
                    onToast(msg)
                },
                onDownloadSurahAudioOffline = { startDownloadSurahAudio(showToastWhenDone = true) }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                errorMsg != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
                        Text(errorMsg.orEmpty(), textAlign = TextAlign.Center)
                        Button(onClick = { loadSurah() }) { Text("আবার চেষ্টা করুন") }
                    }
                }
                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 10.dp,
                        bottom = if (playingAyah > 0) 24.dp else 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (surah.number != 1 && surah.number != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriArabicFamily,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            )
                        }
                    }
                    itemsIndexed(ayahs, key = { _, it -> it.numberInSurah }) { _, ayah ->
                        val isActive = playingAyah == ayah.numberInSurah
                        val isCurrentlySpeakingBn = isActive && isSpeakingBangla
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) MaterialTheme.colorScheme.surfaceContainerHigh
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = BorderStroke(
                                if (isActive) 1.5.dp else 1.dp,
                                when {
                                    isCurrentlySpeakingBn -> MaterialTheme.colorScheme.secondary
                                    isActive -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "${surah.number}:${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (isCurrentlySpeakingBn) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                                    Text("বাংলা অর্থ চলছে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                }
                                            }
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            if (isActive) {
                                                togglePauseOrResume()
                                            } else {
                                                playAyahRef.value(ayah, false)
                                            }
                                        }) {
                                            if (isActive && isPreparingAudio && !isPaused) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(
                                                    imageVector = if (isActive && !isPaused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = "তিলাওয়াত শুনুন",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        IconButton(onClick = {
                                            copyToClipboard(context, "সূরা ${ayah.surahNameBn} (${surah.number}:${ayah.numberInSurah})", "${ayah.arabicText}\n\n${ayah.banglaText}")
                                            onToast("আয়াত কপি করা হয়েছে")
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = {
                                            shareDawahImageCard(
                                                context = context,
                                                title = "সূরা ${ayah.surahNameBn}",
                                                reference = "কুরআন ${surah.number}:${ayah.numberInSurah}",
                                                arabicText = ayah.arabicText,
                                                body = ayah.banglaText
                                            )
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ayah.arabicText,
                                        fontFamily = AmiriArabicFamily,
                                        fontSize = 23.sp,
                                        lineHeight = 40.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Text(ayah.banglaText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                val entry = QuranAyahEntry(
                                    surahNameBn = ayah.surahNameBn,
                                    surahNumber = ayah.surahNumber,
                                    ayahNumber = ayah.numberInSurah.toString(),
                                    arabicText = ayah.arabicText,
                                    banglaTranslation = ayah.banglaText,
                                    relevanceNote = "পূর্ণ তাফসীর ও তুলনামূলক ধর্মতত্ত্ব"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = {
                                            stopPlaybackRef.value()
                                            onOpenTafsir(entry)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(5.dp))
                                            Text("তাফসীর পড়ুন", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            stopPlaybackRef.value()
                                            onOpenOtherReligions(entry)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF38BDF8).copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(5.dp))
                                            Text("অন্য ধর্মে তুলনা", style = MaterialTheme.typography.labelMedium, color = Color(0xFF38BDF8), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (playingAyah > 0 && ayahs.isNotEmpty()) {
            val currentIdx = ayahs.indexOfFirst { it.numberInSurah == playingAyah }
            QuranMiniAudioPlayerBar(
                surahNameBn = surahNameBn(surah.number),
                activeAyahNumber = playingAyah,
                totalAyahs = ayahs.size,
                reciterNameBn = selectedReciter.nameBn,
                isPaused = isPaused,
                isSpeakingBangla = isSpeakingBangla,
                isPreparing = isPreparingAudio,
                isFullSurahMode = isFullSurahMode,
                onPrevious = {
                    if (currentIdx > 0) playAyahRef.value(ayahs[currentIdx - 1], isFullSurahMode)
                },
                onTogglePause = { togglePauseOrResume() },
                onNext = {
                    if (currentIdx >= 0 && currentIdx + 1 < ayahs.size) {
                        playAyahRef.value(ayahs[currentIdx + 1], isFullSurahMode)
                    } else {
                        stopPlaybackRef.value()
                    }
                },
                onStop = { stopPlaybackRef.value() },
                onOpenReciterPicker = { showReciterSheet = true }
            )
        }
    }
}
