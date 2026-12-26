package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.example.data.scriptures.CrossRefHadithItem
import com.example.data.scriptures.ScriptureVerseFormatter
import com.example.data.topics.AllReligionMentionCount
import com.example.data.topics.AllReligionReferenceItem
import com.example.data.topics.AllReligionSearchResult
import com.example.data.topics.GradedHadithItem
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.TAFSIR_SCHOLARS
import com.example.data.topics.TafsirScholar
import com.example.ui.AllReligionsSearchUiState
import com.example.ui.CrossRefUiState
import com.example.ui.GradedHadithUiState
import com.example.ui.ReligionDeepDiveUiState
import com.example.ui.StreamUiState
import com.example.ui.components.FormattedScholarText
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.ScriptureAudioSegment
import com.example.ui.components.ScriptureAudioToolbar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.rememberScriptureAudioController
import com.example.ui.components.shareDawahImageCard
import com.example.ui.components.shareText
import com.example.ui.theme.AmiriArabicFamily

private fun gradeColor(category: String): Color = when (category) {
    "SAHIH" -> Color(0xFF34D399)
    "HASAN" -> Color(0xFF60A5FA)
    "DAIF" -> Color(0xFFF59E0B)
    "MAWDU" -> Color(0xFFEF4444)
    else -> Color(0xFF34D399)
}

@Composable
fun AyahTafsirScreen(
    topicTitle: String,
    ayah: QuranAyahEntry,
    selectedScholar: TafsirScholar,
    tafsirState: StreamUiState,
    tafsirFromCache: Boolean,
    gradedHadithState: GradedHadithUiState,
    otherReligionsState: AllReligionsSearchUiState = AllReligionsSearchUiState.Idle,
    deepDiveState: ReligionDeepDiveUiState = ReligionDeepDiveUiState.Idle,
    crossRefState: CrossRefUiState = CrossRefUiState.Idle,
    initialTab: Int = 0,
    onSelectScholar: (TafsirScholar) -> Unit,
    onLoadGradedHadiths: (Boolean) -> Unit,
    onLoadOtherReligions: (Boolean) -> Unit = {},
    onOpenReligionDetail: (String, AllReligionMentionCount, AllReligionSearchResult) -> Unit = { _, _, _ -> },
    onRefreshReligionDetail: () -> Unit = {},
    onCloseReligionDetail: () -> Unit = {},
    onLoadCrossRef: (AllReligionReferenceItem, Boolean) -> Unit = { _, _ -> },
    onResetCrossRef: () -> Unit = {},
    onOpenFullTafsir: (QuranAyahEntry) -> Unit = {},
    onSaveHadith: (CrossRefHadithItem, String) -> Unit = { _, _ -> },
    onAskAi: (String) -> Unit = {},
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSaveTafsir: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember(ayah.surahNumber, ayah.ayahNumber, initialTab) {
        mutableIntStateOf(initialTab.coerceIn(0, 2))
    }
    var gradeFilter by remember { mutableStateOf("ALL") }
    var selectedOtherReligionFilter by remember(ayah.surahNumber, ayah.ayahNumber) { mutableStateOf("সব") }
    var openedHadith by remember { mutableStateOf<GradedHadithItem?>(null) }
    var openedOtherRef by remember { mutableStateOf<AllReligionReferenceItem?>(null) }
    val audioController = rememberScriptureAudioController(defaultReadExplanation = true)

    val refHeader = "সূরা ${ayah.surahNameBn} • ${ayah.surahNumber}:${ayah.ayahNumber}"
    val currentText = when (tafsirState) {
        is StreamUiState.Streaming -> tafsirState.text
        is StreamUiState.Success -> tafsirState.text
        else -> ""
    }

    LaunchedEffect(selectedTab, ayah.surahNumber, ayah.ayahNumber) {
        if (selectedTab == 1 && gradedHadithState is GradedHadithUiState.Idle) {
            onLoadGradedHadiths(false)
        } else if (selectedTab == 2 && otherReligionsState is AllReligionsSearchUiState.Idle) {
            onLoadOtherReligions(false)
        }
    }

    val activeOtherRef = openedOtherRef
    if (activeOtherRef != null) {
        AllReligionReferenceDetailView(
            topicTitle = refHeader,
            ref = activeOtherRef,
            crossRefState = crossRefState,
            onLoadCrossRef = { force -> onLoadCrossRef(activeOtherRef, force) },
            onOpenFullTafsir = { targetAyah ->
                openedOtherRef = null
                onResetCrossRef()
                onOpenFullTafsir(targetAyah)
            },
            onSaveHadith = { h -> onSaveHadith(h, "${activeOtherRef.scriptureNameBn} • ${activeOtherRef.chapterVerseShloka}") },
            onBack = {
                openedOtherRef = null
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
            onOpenReferenceDetail = { ref -> openedOtherRef = ref },
            onAskAi = onAskAi,
            onToast = onToast,
            modifier = modifier
        )
        return
    }

    val activeHadith = openedHadith
    if (activeHadith != null) {
        GradedHadithDetailView(
            ayahRef = refHeader,
            hadith = activeHadith,
            onBack = { openedHadith = null },
            onSave = {
                onSaveTafsir(
                    buildString {
                        appendLine("${activeHadith.bookNameBn} • ${activeHadith.hadithNumber} (${activeHadith.gradeBadgeBn})")
                        if (activeHadith.chapterBn.isNotBlank()) appendLine("অধ্যায়: ${activeHadith.chapterBn}")
                        if (activeHadith.arabicText.isNotBlank()) appendLine("\n${activeHadith.arabicText}")
                        appendLine("\n${activeHadith.banglaTranslation}")
                        if (activeHadith.gradingReasonBn.isNotBlank()) appendLine("\nমানের কারণ: ${activeHadith.gradingReasonBn}")
                        if (activeHadith.explanationBn.isNotBlank()) appendLine("\nব্যাখ্যা: ${activeHadith.explanationBn}")
                    }
                )
            },
            onToast = onToast
        )
        return
    }

    BackHandler {
        audioController.stop()
        onBack()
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
            IconButton(onClick = onBack, modifier = Modifier.testTag("tafsir_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("তাফসীর ${selectedScholar.nameBn}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(refHeader, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(
                onClick = {
                    when (selectedTab) {
                        0 -> onRefresh()
                        1 -> onLoadGradedHadiths(true)
                        else -> onLoadOtherReligions(true)
                    }
                },
                modifier = Modifier.testTag("tafsir_refresh_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_refresh))
            }
            if (selectedTab == 0 && currentText.isNotBlank()) {
                IconButton(onClick = {
                    val payload = "${ayah.arabicText}\n\n${ayah.banglaTranslation}\n\n$currentText"
                    copyToClipboard(context, "$refHeader — তাফসীর ${selectedScholar.nameBn}", payload)
                    onToast("তাফসীর কপি করা হয়েছে")
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = {
                    val payload = "${ayah.arabicText}\n\n${ayah.banglaTranslation}\n\n$currentText"
                    shareText(context, "$refHeader — তাফসীর ${selectedScholar.nameBn}", payload)
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = { onSaveTafsir(currentText) }) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = stringResource(R.string.cd_save_bookmark), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    audioController.stop()
                    selectedTab = 0
                },
                text = { Text("তাফসীর", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    audioController.stop()
                    selectedTab = 1
                },
                text = { Text("হাদীস (মানসহ)", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.LibraryBooks, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = {
                    audioController.stop()
                    selectedTab = 2
                },
                text = { Text("অন্য ধর্মে", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tafsir_other_religions_tab")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)) {
                                Text(refHeader, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            if (selectedTab == 0 && tafsirFromCache && tafsirState is StreamUiState.Success) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.OfflinePin, contentDescription = "সংরক্ষিত", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                    Text("সংরক্ষিত", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                        if (ayah.arabicText.isNotBlank()) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = ayah.arabicText,
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 40.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        IslamicOrnamentDivider()
                        Text(ayah.banglaTranslation, style = MaterialTheme.typography.bodyLarge)
                        if (ayah.relevanceNote.isNotBlank()) {
                            Text("প্রসঙ্গ ($topicTitle): ${ayah.relevanceNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    val tafsirAudioSeg = remember(ayah, selectedScholar, currentText) {
                        listOf(
                            ScriptureAudioSegment(
                                id = "ayah_tafsir_${ayah.surahNumber}_${ayah.ayahNumber}_${selectedScholar.id}",
                                label = "$refHeader • তাফসীর ${selectedScholar.nameBn}",
                                religionHint = "ইসলাম",
                                originalText = ayah.arabicText,
                                banglaText = ayah.banglaTranslation,
                                explanationText = currentText.take(2800)
                            )
                        )
                    }
                    ScriptureAudioToolbar(
                        controller = audioController,
                        accent = MaterialTheme.colorScheme.primary,
                        allSegments = tafsirAudioSeg,
                        idleTitle = "আয়াত, বাংলা অর্থ ও তাফসীরের অডিও শুনুন",
                        showExplanationToggle = true,
                        modifier = Modifier.testTag("tafsir_audio_toolbar")
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("তাফসীরকার নির্বাচন করুন:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TAFSIR_SCHOLARS, key = { it.id }) { scholar ->
                                FilterChip(
                                    selected = scholar.id == selectedScholar.id,
                                    onClick = { onSelectScholar(scholar) },
                                    label = { Text(scholar.nameBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("tafsir_scholar_${scholar.id}")
                                )
                            }
                        }
                        Text(
                            text = "${selectedScholar.authorBn} — ${selectedScholar.styleBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("তাফসীর ${selectedScholar.nameBn}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            when (tafsirState) {
                                is StreamUiState.Idle, is StreamUiState.Loading -> {
                                    Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                        Text("তাফসীর ${selectedScholar.nameBn} তৈরি হচ্ছে...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                is StreamUiState.Streaming -> {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    FormattedScholarText(rawText = tafsirState.text)
                                }
                                is StreamUiState.Success -> FormattedScholarText(rawText = tafsirState.text)
                                is StreamUiState.Error -> {
                                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                        Text(tafsirState.message, textAlign = TextAlign.Center)
                                        Button(onClick = onRefresh) { Text("আবার চেষ্টা করুন") }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                when (gradedHadithState) {
                    is GradedHadithUiState.Idle, is GradedHadithUiState.Loading -> {
                        item {
                            Row(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Spacer(Modifier.size(12.dp))
                                Text("সংশ্লিষ্ট সহীহ, হাসান, যঈফ ও জাল হাদীস যাচাই হচ্ছে...")
                            }
                        }
                    }
                    is GradedHadithUiState.Error -> {
                        item {
                            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(gradedHadithState.message, textAlign = TextAlign.Center)
                                Button(onClick = { onLoadGradedHadiths(true) }) { Text("আবার চেষ্টা করুন") }
                            }
                        }
                    }
                    is GradedHadithUiState.Success -> {
                        val res = gradedHadithState.result
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF59E0B).copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                                    Text(res.cautionNoteBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                        if (res.summaryBn.isNotBlank()) {
                            item { Text(res.summaryBn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                        item {
                            val counts = res.hadiths.groupingBy { it.gradeCategory }.eachCount()
                            val filters = listOf(
                                "ALL" to "সব (${res.hadiths.size})",
                                "SAHIH" to "সহীহ (${counts["SAHIH"] ?: 0})",
                                "HASAN" to "হাসান (${counts["HASAN"] ?: 0})",
                                "DAIF" to "যঈফ (${counts["DAIF"] ?: 0})",
                                "MAWDU" to "জাল (${counts["MAWDU"] ?: 0})"
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filters) { (key, label) ->
                                    FilterChip(
                                        selected = gradeFilter == key,
                                        onClick = { gradeFilter = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = if (key == "ALL") MaterialTheme.colorScheme.primary else gradeColor(key),
                                            selectedLabelColor = Color(0xFF061310)
                                        )
                                    )
                                }
                            }
                        }
                        val shown = if (gradeFilter == "ALL") res.hadiths else res.hadiths.filter { it.gradeCategory == gradeFilter }
                        if (shown.isEmpty()) {
                            item {
                                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text("এই শ্রেণির কোনো প্রসিদ্ধ হাদীস এই আয়াতের সাথে পাওয়া যায়নি।", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        } else {
                            items(shown) { h ->
                                val badgeColor = gradeColor(h.gradeCategory)
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { openedHadith = h }
                                ) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "${h.bookNameBn} • ${h.hadithNumber}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Surface(shape = RoundedCornerShape(8.dp), color = badgeColor.copy(alpha = 0.2f)) {
                                                Text(h.gradeBadgeBn, style = MaterialTheme.typography.labelSmall, color = badgeColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                            }
                                        }
                                        if (h.chapterBn.isNotBlank()) {
                                            Text("অধ্যায়: ${h.chapterBn}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(h.banglaTranslation, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                        Text("বিস্তারিত আরবি, সনদ বিশ্লেষণ ও ব্যাখ্যা পড়তে ট্যাপ করুন →", style = MaterialTheme.typography.labelSmall, color = badgeColor)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Tab 2: Other religions comparison with mention counts, locations, reading, audio & offline persistence
                when (otherReligionsState) {
                    is AllReligionsSearchUiState.Idle, is AllReligionsSearchUiState.Loading -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 26.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Spacer(Modifier.size(12.dp))
                                Text("অন্যান্য ধর্মে কতবার ও কোথায় বলা হয়েছে তা যাচাই হচ্ছে...")
                            }
                        }
                    }
                    is AllReligionsSearchUiState.Error -> {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(otherReligionsState.message, textAlign = TextAlign.Center)
                                Button(onClick = { onLoadOtherReligions(true) }) { Text("আবার চেষ্টা করুন") }
                            }
                        }
                    }
                    is AllReligionsSearchUiState.Success -> {
                        val res = otherReligionsState.result
                        val religions = buildList {
                            add("সব")
                            res.mentionCounts.forEach { if (it.religionBn !in this) add(it.religionBn) }
                            res.references.forEach { if (it.religionBn !in this) add(it.religionBn) }
                        }
                        val shownRefs = if (selectedOtherReligionFilter == "সব") {
                            res.references
                        } else {
                            res.references.filter { it.religionBn == selectedOtherReligionFilter }
                        }
                        val audioQueue = buildList {
                            add(
                                ScriptureAudioSegment(
                                    id = "ayah_other_summary",
                                    label = "$refHeader — সব ধর্মের তুলনা",
                                    religionHint = "ইসলাম",
                                    originalText = "",
                                    banglaText = res.overviewBn,
                                    explanationText = res.mentionCounts.joinToString("। ") { mc ->
                                        "${mc.religionBn}-এ ${mc.mentionCountBn} (${mc.locationsSummaryBn})"
                                    }
                                )
                            )
                            shownRefs.forEachIndexed { idx, ref ->
                                add(
                                    ScriptureAudioSegment(
                                        id = "ayah_other_ref_${idx}_${ref.chapterVerseShloka}",
                                        label = "${ref.religionBn} • ${ref.scriptureNameBn} (${ref.chapterVerseShloka})",
                                        religionHint = ref.religionBn,
                                        originalText = ref.originalOrTranslit,
                                        banglaText = ref.banglaMeaning,
                                        explanationText = "${ref.detailedExplanationBn} ইসলামের সাথে তুলনা: ${ref.islamComparisonBn}"
                                    )
                                )
                            }
                        }

                        item {
                            ScriptureAudioToolbar(
                                controller = audioController,
                                accent = Color(0xFF38BDF8),
                                allSegments = audioQueue,
                                idleTitle = "সব ধর্মের গণনা, অর্থ ও বাংলা ব্যাখ্যার অডিও শুনুন",
                                showExplanationToggle = true,
                                modifier = Modifier.testTag("ayah_otherrel_audio_toolbar")
                            )
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(res.topicTitleBn.ifBlank { refHeader }, style = MaterialTheme.typography.titleMedium, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                                    Text(res.overviewBn, style = MaterialTheme.typography.bodyMedium)
                                    if (otherReligionsState.fromCache) {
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
                                }
                            }
                        }

                        if (res.mentionCounts.isNotEmpty()) {
                            item {
                                MentionCountsBreakdownCard(
                                    counts = res.mentionCounts,
                                    countNoteBn = res.countNoteBn,
                                    selectedReligion = selectedOtherReligionFilter,
                                    audioController = audioController,
                                    topicTitle = res.topicTitleBn.ifBlank { refHeader },
                                    onOpenReligionDetail = { clickedCount ->
                                        audioController.stop()
                                        onOpenReligionDetail(res.topicTitleBn.ifBlank { ayah.banglaTranslation.take(60) }, clickedCount, res)
                                    }
                                )
                            }
                        }

                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(religions) { rel ->
                                    val c = if (rel == "সব") res.references.size else res.references.count { it.religionBn == rel }
                                    FilterChip(
                                        selected = selectedOtherReligionFilter == rel,
                                        onClick = { selectedOtherReligionFilter = rel },
                                        label = { Text("$rel ($c)", maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF38BDF8),
                                            selectedLabelColor = Color(0xFF061310)
                                        )
                                    )
                                }
                            }
                        }

                        items(shownRefs) { ref ->
                            val segId = "ayah_card_${ref.religionBn}_${ref.chapterVerseShloka}"
                            val isPlayingCard = audioController.isPlaying && audioController.activeSegmentId == segId
                            Card(
                                onClick = {
                                    audioController.stop()
                                    openedOtherRef = ref
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(
                                    width = if (isPlayingCard) 1.5.dp else 1.dp,
                                    color = if (isPlayingCard) Color(0xFF38BDF8) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF38BDF8).copy(alpha = 0.16f)) {
                                            Text(ref.religionBn, style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(ref.chapterVerseShloka, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            IconButton(
                                                onClick = {
                                                    audioController.playSingle(
                                                        ScriptureAudioSegment(
                                                            id = segId,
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
                                                    tint = if (isPlayingCard) MaterialTheme.colorScheme.error else Color(0xFF38BDF8),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    onSaveTafsir("${ref.religionBn} — ${ref.scriptureNameBn} (${ref.chapterVerseShloka})\n\n${ref.banglaMeaning}\n\n${ref.detailedExplanationBn}\n\nতুলনা: ${ref.islamComparisonBn}")
                                                }
                                            ) {
                                                Icon(Icons.Rounded.BookmarkBorder, contentDescription = "সংরক্ষণ করুন", modifier = Modifier.size(19.dp))
                                            }
                                        }
                                    }
                                    Text(ref.scriptureNameBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (ref.originalOrTranslit.isNotBlank()) {
                                        val firstSection = remember(ref.religionBn, ref.originalOrTranslit, ref.banglaMeaning) {
                                            ScriptureVerseFormatter.parseOriginalSections(
                                                religion = worldReligionFromBn(ref.religionBn),
                                                rawText = ref.originalOrTranslit,
                                                hasBenglaTranslation = ref.banglaMeaning.isNotBlank()
                                            ).firstOrNull()
                                        }
                                        if (firstSection != null) {
                                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(firstSection.labelBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                                    Text(firstSection.content, style = MaterialTheme.typography.bodySmall, color = Color(0xFFF5DF90), maxLines = 3, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                    Text("“${ref.banglaMeaning}”", style = MaterialTheme.typography.bodyMedium)
                                    if (ref.detailedExplanationBn.isNotBlank()) {
                                        Text("ব্যাখ্যা: ${ref.detailedExplanationBn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("সম্পূর্ণ রেফারেন্স, ব্যাখ্যা, কুরআন-হাদীস দলিল ও অডিও খুলতে ট্যাপ করুন →", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradedHadithDetailView(
    ayahRef: String,
    hadith: GradedHadithItem,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val badgeColor = gradeColor(hadith.gradeCategory)

    Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("${hadith.bookNameBn} • ${hadith.hadithNumber}", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("আয়াত: $ayahRef", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onSave) {
                Icon(Icons.Rounded.BookmarkBorder, contentDescription = stringResource(R.string.cd_save_bookmark), tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = {
                shareDawahImageCard(
                    context = context,
                    title = "${hadith.bookNameBn} • ${hadith.hadithNumber} (${hadith.gradeBadgeBn})",
                    reference = ayahRef,
                    arabicText = hadith.arabicText,
                    body = "${hadith.banglaTranslation}\n\nমানের কারণ: ${hadith.gradingReasonBn}"
                )
            }) {
                Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text))
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(8.dp), color = badgeColor.copy(alpha = 0.2f)) {
                                Text("মান: ${hadith.gradeBadgeBn}", style = MaterialTheme.typography.labelLarge, color = badgeColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            IconButton(onClick = {
                                copyToClipboard(context, "${hadith.bookNameBn} ${hadith.hadithNumber}", "${hadith.arabicText}\n\n${hadith.banglaTranslation}\n\nমান: ${hadith.gradeBadgeBn} — ${hadith.gradingReasonBn}")
                                onToast("হাদীস কপি হয়েছে")
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(18.dp))
                            }
                        }
                        if (hadith.chapterBn.isNotBlank()) {
                            Text("অধ্যায়: ${hadith.chapterBn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (hadith.narratorBn.isNotBlank()) {
                            Text("রাবী: ${hadith.narratorBn}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                        if (hadith.arabicText.isNotBlank()) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(hadith.arabicText, fontFamily = AmiriArabicFamily, fontSize = 22.sp, lineHeight = 38.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        IslamicOrnamentDivider()
                        Text(hadith.banglaTranslation, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (hadith.gradingReasonBn.isNotBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = badgeColor.copy(alpha = 0.1f), border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("সনদ ও মান নির্ধারণের কারণ", style = MaterialTheme.typography.labelLarge, color = badgeColor, fontWeight = FontWeight.Bold)
                            Text(hadith.gradingReasonBn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (hadith.explanationBn.isNotBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("বিস্তারিত ব্যাখ্যা ও আয়াতের সাথে সম্পর্ক", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(hadith.explanationBn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
