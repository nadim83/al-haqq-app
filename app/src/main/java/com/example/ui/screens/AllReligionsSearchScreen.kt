package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.scriptures.CrossRefHadithItem
import com.example.data.scriptures.ScriptureVerseFormatter
import com.example.data.scriptures.WorldReligion
import com.example.data.search.BanglishSearchHelper
import com.example.data.topics.AllReligionMentionCount
import com.example.data.topics.AllReligionReferenceItem
import com.example.data.topics.AllReligionSearchResult
import com.example.data.topics.QuranAyahEntry
import com.example.ui.AllReligionsSearchUiState
import com.example.ui.CrossRefUiState
import com.example.ui.ReligionDeepDiveUiState
import com.example.ui.components.CrossRefHadithTabContent
import com.example.ui.components.CrossRefQuranTabContent
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.ScriptureAudioSegment
import com.example.ui.components.ScriptureAudioToolbar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.rememberScriptureAudioController
import com.example.ui.components.shareDawahImageCard

@Composable
fun AllReligionsSearchScreen(
    initialQuery: String,
    searchState: AllReligionsSearchUiState,
    deepDiveState: ReligionDeepDiveUiState = ReligionDeepDiveUiState.Idle,
    crossRefState: CrossRefUiState,
    onSearch: (String) -> Unit,
    onRefresh: (String) -> Unit = onSearch,
    onOpenReligionDetail: (String, AllReligionMentionCount, AllReligionSearchResult) -> Unit = { _, _, _ -> },
    onRefreshReligionDetail: () -> Unit = {},
    onCloseReligionDetail: () -> Unit = {},
    onLoadCrossRef: (AllReligionReferenceItem, Boolean) -> Unit,
    onResetCrossRef: () -> Unit,
    onOpenFullTafsir: (QuranAyahEntry) -> Unit,
    onSaveHadith: (CrossRefHadithItem, String) -> Unit,
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf(initialQuery) }
    var selectedReligion by remember { mutableStateOf("সব") }
    var selectedRef by remember { mutableStateOf<AllReligionReferenceItem?>(null) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                query = spoken
                onSearch(BanglishSearchHelper.primaryDisplayTerm(spoken))
            }
        }
    }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            query = initialQuery
            onSearch(BanglishSearchHelper.primaryDisplayTerm(initialQuery))
        }
    }

    val activeRef = selectedRef
    if (activeRef != null) {
        AllReligionReferenceDetailView(
            topicTitle = (searchState as? AllReligionsSearchUiState.Success)?.result?.topicTitleBn ?: query,
            ref = activeRef,
            crossRefState = crossRefState,
            onLoadCrossRef = { force -> onLoadCrossRef(activeRef, force) },
            onOpenFullTafsir = onOpenFullTafsir,
            onSaveHadith = { h -> onSaveHadith(h, "${activeRef.scriptureNameBn} • ${activeRef.chapterVerseShloka}") },
            onBack = {
                selectedRef = null
                onResetCrossRef()
            },
            onAskAi = onAskAi,
            onToast = onToast
        )
        return
    }

    if (deepDiveState is ReligionDeepDiveUiState.Active) {
        ReligionOccurrencesDetailScreen(
            state = deepDiveState,
            onBack = onCloseReligionDetail,
            onRefresh = onRefreshReligionDetail,
            onOpenReferenceDetail = { ref -> selectedRef = ref },
            onAskAi = onAskAi,
            onToast = onToast,
            modifier = modifier
        )
        return
    }

    BackHandler { onBack() }

    Column(modifier = modifier.fillMaxSize().widthIn(max = 780.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("allrel_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("সর্বধর্মীয় স্পেশাল সার্চ", style = MaterialTheme.typography.headlineSmall)
                Text("ইসলামসহ সব ধর্মগ্রন্থে কোথায় ও কতবার বলা আছে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (searchState is AllReligionsSearchUiState.Success) {
                IconButton(
                    onClick = {
                        val term = BanglishSearchHelper.primaryDisplayTerm(query)
                            .ifBlank { searchState.result.topicTitleBn }
                        if (term.isNotBlank()) onRefresh(term)
                    },
                    modifier = Modifier.testTag("allrel_refresh_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "পুনরায় গণনা আপডেট করুন", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("তাওহীদ, ক্ষমা, দান, নামায, পর্দা, prayer...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                            }
                        }
                        IconButton(onClick = {
                            runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "যেকোনো ধর্মতাত্ত্বিক বিষয় বলুন...")
                                }
                                voiceLauncher.launch(intent)
                            }.onFailure {
                                onToast("ভয়েস সার্চ উপলব্ধ নেই; লিখে অনুসন্ধান করুন")
                            }
                        }) {
                            Icon(Icons.Rounded.Mic, contentDescription = "ভয়েস সার্চ", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.weight(1f).testTag("allrel_search_input")
            )
            Button(
                onClick = {
                    val term = BanglishSearchHelper.primaryDisplayTerm(query)
                    if (term.isNotBlank()) {
                        selectedReligion = "সব"
                        onSearch(term)
                    }
                },
                modifier = Modifier.testTag("allrel_search_button")
            ) {
                Text("খুঁজুন")
            }
        }

        when (searchState) {
            is AllReligionsSearchUiState.Idle -> {
                val quickTopics = listOf(
                    "নামায (সালাত)",
                    "তাওহীদ (একত্ববাদ)",
                    "ঈসা (আ.) / যীশু",
                    "মূসা (আ.)",
                    "রোযা ও উপবাস",
                    "যাকাত ও দান",
                    "ক্ষমা ও দয়া",
                    "পিতা-মাতার সম্মান",
                    "পর্দা ও শালীনতা",
                    "জান্নাত ও পরকাল"
                )
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ইসলামসহ সব ধর্মে কোথায় ও কতবার বলা আছে দেখুন:", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickTopics) { qt ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    query = qt
                                    selectedReligion = "সব"
                                    onSearch(qt)
                                },
                                label = { Text(qt) }
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Text(
                                text = "যেকোনো ইসলামি বিষয় সার্চ করলে ইসলাম (কুরআন-হাদীস) সহ খ্রিস্ট, ইহুদি, হিন্দু, বৌদ্ধ ও শিখ ধর্মে মোট কতবার এবং কোন অধ্যায়ে/আয়াতে/শ্লোকে বলা আছে তা তুলনামূলক তালিকা ও রেফারেন্সসহ দেখাবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            is AllReligionsSearchUiState.Loading -> {
                Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(12.dp))
                    Text("ইসলাম, খ্রিস্ট, ইহুদি, হিন্দু, বৌদ্ধ ও শিখ ধর্মগ্রন্থ অনুসন্ধান করা হচ্ছে...", textAlign = TextAlign.Center)
                }
            }
            is AllReligionsSearchUiState.Error -> {
                Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(searchState.message, textAlign = TextAlign.Center)
                    Spacer(Modifier.size(12.dp))
                    Button(onClick = { onSearch(BanglishSearchHelper.primaryDisplayTerm(query)) }) { Text("আবার চেষ্টা করুন") }
                }
            }
            is AllReligionsSearchUiState.Success -> {
                val res = searchState.result
                val mainAudio = rememberScriptureAudioController(defaultReadExplanation = true)
                val religions = remember(res.references, res.mentionCounts) {
                    val ordered = buildList {
                        add("সব")
                        res.mentionCounts.forEach { if (it.religionBn !in this) add(it.religionBn) }
                        res.references.forEach { if (it.religionBn !in this) add(it.religionBn) }
                    }
                    ordered
                }
                val shown = if (selectedReligion == "সব") res.references else res.references.filter { it.religionBn == selectedReligion }
                val countsSummaryText = remember(res) {
                    buildString {
                        appendLine("${res.topicTitleBn.ifBlank { query }} — সব ধর্মে কোথায় ও কতবার উল্লেখ:")
                        res.mentionCounts.forEach { mc ->
                            appendLine("• ${mc.religionBn}: ${mc.mentionCountBn} (${mc.accuracyTypeBn}) — ${mc.locationsSummaryBn}")
                        }
                        appendLine()
                        append(res.overviewBn)
                    }.trim()
                }
                val mainAudioQueue = remember(res, shown) {
                    buildList {
                        add(
                            ScriptureAudioSegment(
                                id = "allrel_overview",
                                label = "${res.topicTitleBn.ifBlank { query }} — সব ধর্মের সারসংক্ষেপ",
                                religionHint = "ইসলাম",
                                originalText = "",
                                banglaText = res.overviewBn,
                                explanationText = res.mentionCounts.joinToString("। ") { mc ->
                                    "${mc.religionBn}-এ ${mc.mentionCountBn} (${mc.locationsSummaryBn})"
                                }
                            )
                        )
                        shown.forEachIndexed { idx, ref ->
                            val explainAll = buildString {
                                if (ref.detailedExplanationBn.isNotBlank()) append(ref.detailedExplanationBn)
                                if (ref.islamComparisonBn.isNotBlank()) {
                                    if (isNotEmpty()) append("। ")
                                    append("ইসলামের শিক্ষার সাথে তুলনা: ")
                                    append(ref.islamComparisonBn)
                                }
                            }
                            add(
                                ScriptureAudioSegment(
                                    id = "main_ref_${idx}_${ref.chapterVerseShloka}",
                                    label = "${ref.religionBn} • ${ref.scriptureNameBn} (${ref.chapterVerseShloka})",
                                    religionHint = ref.religionBn,
                                    originalText = ref.originalOrTranslit,
                                    banglaText = ref.banglaMeaning,
                                    explanationText = explainAll
                                )
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ScriptureAudioToolbar(
                            controller = mainAudio,
                            accent = MaterialTheme.colorScheme.primary,
                            allSegments = mainAudioQueue,
                            idleTitle = "সব ধর্মের গণনা ও ব্যাখ্যার অডিও শুনুন",
                            showExplanationToggle = true,
                            modifier = Modifier.testTag("allrel_main_audio_toolbar")
                        )
                    }

                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = res.topicTitleBn.ifBlank { query },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = {
                                            copyToClipboard(context, res.topicTitleBn.ifBlank { query }, countsSummaryText)
                                            onToast("গণনা ও সারসংক্ষেপ কপি হয়েছে")
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "গণনা কপি করুন", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = {
                                            shareDawahImageCard(
                                                context = context,
                                                title = "${res.topicTitleBn.ifBlank { query }} — সব ধর্মে কতবার?",
                                                reference = "তুলনামূলক ধর্মতত্ত্ব ও গণনা",
                                                body = countsSummaryText
                                            )
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = "গণনা শেয়ার করুন", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Text(res.overviewBn, style = MaterialTheme.typography.bodyMedium)
                                if (searchState.fromCache) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Rounded.OfflinePin, contentDescription = "অফলাইনে সংরক্ষিত", tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "অফলাইনে সংরক্ষিত ✓ — ইন্টারনেট ছাড়াই পড়া ও অডিও শোনা যাবে",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF34D399),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(15.dp))
                                    Text(res.pageNoteBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if (res.mentionCounts.isNotEmpty()) {
                        item {
                            MentionCountsBreakdownCard(
                                counts = res.mentionCounts,
                                countNoteBn = res.countNoteBn,
                                selectedReligion = selectedReligion,
                                audioController = mainAudio,
                                topicTitle = res.topicTitleBn.ifBlank { query },
                                onOpenReligionDetail = { clickedCount ->
                                    mainAudio.stop()
                                    val activeQuery = BanglishSearchHelper.primaryDisplayTerm(query)
                                        .ifBlank { res.topicTitleBn }
                                    onOpenReligionDetail(activeQuery, clickedCount, res)
                                }
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "প্রাথমিক রেফারেন্সসমূহ (${shown.size}টি) — দ্রুত ফিল্টার:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(religions) { rel ->
                                    val refCount = if (rel == "সব") res.references.size else res.references.count { it.religionBn == rel }
                                    FilterChip(
                                        selected = selectedReligion == rel,
                                        onClick = { selectedReligion = rel },
                                        label = { Text("$rel ($refCount)", maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    items(shown) { ref ->
                        val cardSegId = "card_ref_${ref.religionBn}_${ref.chapterVerseShloka}"
                        val isPlayingCard = mainAudio.isPlaying && mainAudio.activeSegmentId == cardSegId
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(
                                width = if (isPlayingCard) 1.5.dp else 1.dp,
                                color = if (isPlayingCard) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                                mainAudio.stop()
                                selectedRef = ref
                            }
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                                        Text(ref.religionBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(ref.chapterVerseShloka, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        IconButton(
                                            onClick = {
                                                mainAudio.playSingle(
                                                    ScriptureAudioSegment(
                                                        id = cardSegId,
                                                        label = "${ref.scriptureNameBn} • ${ref.chapterVerseShloka}",
                                                        religionHint = ref.religionBn,
                                                        originalText = ref.originalOrTranslit,
                                                        banglaText = ref.banglaMeaning,
                                                        explanationText = "${ref.detailedExplanationBn} ইসলামের শিক্ষার সাথে তুলনা: ${ref.islamComparisonBn}"
                                                    )
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingCard) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = if (isPlayingCard) "থামান" else "অডিও শুনুন",
                                                tint = if (isPlayingCard) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Text(ref.scriptureNameBn, style = MaterialTheme.typography.titleSmall)
                                Text("“${ref.banglaMeaning}”", style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Text("সম্পূর্ণ অর্থ, ব্যাখ্যা, অডিও ও তুলনা পড়তে ট্যাপ করুন →", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun worldReligionFromBn(labelBn: String): WorldReligion = when {
    labelBn.contains("হিন্দু") -> WorldReligion.HINDUISM
    labelBn.contains("বৌদ্ধ") -> WorldReligion.BUDDHISM
    labelBn.contains("খ্রিস্ট") -> WorldReligion.CHRISTIANITY
    labelBn.contains("শিখ") -> WorldReligion.SIKHISM
    labelBn.contains("ইহুদি") -> WorldReligion.JUDAISM
    else -> WorldReligion.OTHERS
}

@Composable
internal fun AllReligionReferenceDetailView(
    topicTitle: String,
    ref: AllReligionReferenceItem,
    crossRefState: CrossRefUiState,
    onLoadCrossRef: (Boolean) -> Unit,
    onOpenFullTafsir: (QuranAyahEntry) -> Unit,
    onSaveHadith: (CrossRefHadithItem) -> Unit,
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var selectedTab by remember(ref.chapterVerseShloka, ref.scriptureNameBn) { mutableIntStateOf(0) }
    val tabs = listOf("মূল তুলনা", "কুরআন ও তাফসীর", "সংশ্লিষ্ট হাদীস")

    LaunchedEffect(selectedTab, ref.chapterVerseShloka) {
        if (selectedTab == 1 || selectedTab == 2) {
            onLoadCrossRef(false)
        }
    }

    Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text(ref.religionBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("${ref.scriptureNameBn} • ${ref.chapterVerseShloka}", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = {
                copyToClipboard(context, "${ref.scriptureNameBn} (${ref.chapterVerseShloka})", "${ref.originalOrTranslit}\n\n${ref.banglaMeaning}\n\n${ref.detailedExplanationBn}\n\nতুলনা: ${ref.islamComparisonBn}")
                onToast("রেফারেন্স কপি হয়েছে")
            }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = {
                shareDawahImageCard(
                    context = context,
                    title = "$topicTitle — ${ref.religionBn}",
                    reference = "${ref.scriptureNameBn} • ${ref.chapterVerseShloka}",
                    body = "“${ref.banglaMeaning}”\n\n${ref.detailedExplanationBn}"
                )
            }) {
                Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(19.dp))
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }

        if (selectedTab == 1) {
            CrossRefQuranTabContent(
                state = crossRefState,
                onRetry = { onLoadCrossRef(true) },
                onOpenFullTafsir = onOpenFullTafsir,
                onToast = onToast
            )
            return@Column
        }

        if (selectedTab == 2) {
            CrossRefHadithTabContent(
                state = crossRefState,
                onRetry = { onLoadCrossRef(true) },
                onSaveHadith = onSaveHadith,
                onToast = onToast
            )
            return@Column
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                val refAudio = rememberScriptureAudioController(defaultReadExplanation = true)
                val explainFull = buildString {
                    if (ref.detailedExplanationBn.isNotBlank()) append(ref.detailedExplanationBn)
                    if (ref.islamComparisonBn.isNotBlank()) {
                        if (isNotEmpty()) append("। ")
                        append("ইসলামের শিক্ষার সাথে তুলনা: ")
                        append(ref.islamComparisonBn)
                    }
                }
                val seg = ScriptureAudioSegment(
                    id = "allrel_${ref.chapterVerseShloka}",
                    label = "${ref.scriptureNameBn} • ${ref.chapterVerseShloka}",
                    religionHint = ref.religionBn,
                    originalText = ref.originalOrTranslit,
                    banglaText = ref.banglaMeaning,
                    explanationText = explainFull
                )
                ScriptureAudioToolbar(
                    controller = refAudio,
                    accent = MaterialTheme.colorScheme.primary,
                    allSegments = listOf(seg),
                    idleTitle = "মূল পাঠ, অর্থ ও ব্যাখ্যার অডিও শুনুন",
                    showExplanationToggle = true
                )
            }
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(ref.chapterVerseShloka, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        if (ref.editionPageNote.isNotBlank()) {
                            Text("সংস্করণ/পৃষ্ঠা নোট: ${ref.editionPageNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (ref.originalOrTranslit.isNotBlank()) {
                            val sections = remember(ref.religionBn, ref.originalOrTranslit, ref.banglaMeaning) {
                                ScriptureVerseFormatter.parseOriginalSections(
                                    religion = worldReligionFromBn(ref.religionBn),
                                    rawText = ref.originalOrTranslit,
                                    hasBenglaTranslation = ref.banglaMeaning.isNotBlank()
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                sections.forEach { sec ->
                                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(sec.labelBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                            Text(sec.content, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFF5DF90))
                                        }
                                    }
                                }
                            }
                        }
                        IslamicOrnamentDivider()
                        Text("বাংলা অর্থ:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Text(ref.banglaMeaning, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            if (ref.detailedExplanationBn.isNotBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("বিস্তারিত ব্যাখ্যা", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(ref.detailedExplanationBn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            if (ref.islamComparisonBn.isNotBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ইসলামের শিক্ষার সাথে তুলনা", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            Text(ref.islamComparisonBn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { onAskAi("$topicTitle বিষয়ে ${ref.scriptureNameBn} (${ref.chapterVerseShloka}) এবং কুরআনের মধ্যে শ্রদ্ধাশীল ও বিস্তারিত তুলনামূলক আলোচনা দিন।") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("AI প্রশ্নোত্তরে আরও বিস্তারিত জানুন")
                }
            }
        }
    }
}

@Composable
internal fun MentionCountsBreakdownCard(
    counts: List<AllReligionMentionCount>,
    countNoteBn: String,
    selectedReligion: String,
    audioController: com.example.ui.components.ScriptureAudioController,
    topicTitle: String,
    onOpenReligionDetail: (AllReligionMentionCount) -> Unit
) {
    val maxNumeric = remember(counts) {
        counts.maxOfOrNull { it.mentionCountNumeric }?.coerceAtLeast(1) ?: 1
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("allrel_mention_counts_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "কোন ধর্মে কতবার ও কোথায় উল্লেখ আছে",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "যেকোনো ধর্মে ক্লিক করলে সব স্থান, বিস্তারিত ব্যাখ্যা ও অডিও খুলবে →",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            counts.forEach { item ->
                val isSelected = selectedReligion == item.religionBn
                val isIslam = item.religionBn.contains("ইসলাম")
                val accent = when {
                    isIslam -> MaterialTheme.colorScheme.primary
                    item.religionBn.contains("খ্রিস্ট") -> Color(0xFF38BDF8)
                    item.religionBn.contains("ইহুদি") -> Color(0xFF60A5FA)
                    item.religionBn.contains("হিন্দু") -> Color(0xFFFB923C)
                    item.religionBn.contains("বৌদ্ধ") -> Color(0xFFFACC15)
                    item.religionBn.contains("শিখ") -> Color(0xFFA78BFA)
                    else -> MaterialTheme.colorScheme.secondary
                }
                val rawFraction = if (item.mentionCountNumeric > 0) {
                    (item.mentionCountNumeric.toFloat() / maxNumeric.toFloat()).coerceIn(0.08f, 1f)
                } else 0f
                val animatedFraction by animateFloatAsState(
                    targetValue = rawFraction,
                    animationSpec = tween(durationMillis = 450),
                    label = "mention_bar_${item.religionBn}"
                )
                val rowSegId = "count_row_${item.religionBn}"
                val isPlayingRow = audioController.isPlaying && audioController.activeSegmentId == rowSegId

                Surface(
                    onClick = { onOpenReligionDetail(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected || isPlayingRow) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelected || isIslam || isPlayingRow) 1.4.dp else 1.dp,
                        color = if (isSelected || isPlayingRow) accent else if (isIslam) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("allrel_count_row_${item.religionBn}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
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
                                Text(
                                    text = item.religionBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIslam || isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = accent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = item.accuracyTypeBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.20f)
                                ) {
                                    Text(
                                        text = item.mentionCountBn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        audioController.playSingle(
                                            ScriptureAudioSegment(
                                                id = rowSegId,
                                                label = "${item.religionBn} (${item.mentionCountBn})",
                                                religionHint = item.religionBn,
                                                originalText = "",
                                                banglaText = "$topicTitle বিষয়ে ${item.religionBn}-এ ${item.mentionCountBn}। মূল ধর্মগ্রন্থ: ${item.primaryScripturesBn}",
                                                explanationText = "যেখানে উল্লেখ আছে: ${item.locationsSummaryBn}"
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("allrel_count_audio_${item.religionBn}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingRow) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (isPlayingRow) "থামান" else "${item.religionBn} অডিও শুনুন",
                                        tint = if (isPlayingRow) MaterialTheme.colorScheme.error else accent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        if (animatedFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedFraction)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accent)
                                )
                            }
                        }

                        if (item.primaryScripturesBn.isNotBlank()) {
                            Text(
                                text = "গ্রন্থ: ${item.primaryScripturesBn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (item.locationsSummaryBn.isNotBlank()) {
                            Text(
                                text = "কোথায় কোথায়: ${item.locationsSummaryBn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "এই ধর্মে সব উল্লেখ, বিস্তারিত ব্যাখ্যা ও অডিও খুলতে ক্লিক করুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (countNoteBn.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp).padding(top = 2.dp)
                    )
                    Text(
                        text = countNoteBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
