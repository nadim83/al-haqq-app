package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.R
import com.example.data.islamic.ArRaheeqBookCatalog
import com.example.data.islamic.ArRaheeqChapter
import com.example.data.islamic.ArRaheeqPart
import com.example.data.islamic.SeerahCartoonDataset
import com.example.data.islamic.toCartoonBnDigits
import com.example.ui.ArRaheeqUiState
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.ScriptureAudioSegment
import com.example.ui.components.ScriptureAudioToolbar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.rememberScriptureAudioController
import com.example.ui.components.shareDawahImageCard
import com.example.ui.theme.AmiriArabicFamily

private val GoldAccent = Color(0xFFE5C158)
private val EmeraldDeep = Color(0xFF0F3D2E)

@Composable
fun ArRaheeqBookScreen(
    selectedChapter: ArRaheeqChapter?,
    chapterState: ArRaheeqUiState,
    isLoadingMore: Boolean,
    onBack: () -> Unit,
    onSelectChapter: (ArRaheeqChapter) -> Unit,
    onCloseChapter: () -> Unit,
    onRefreshChapter: () -> Unit,
    onLoadMoreSections: () -> Unit,
    onSaveChapter: (ArRaheeqChapter, String) -> Unit,
    onWatchCartoon: (Int) -> Unit = {},
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioController = rememberScriptureAudioController()
    var selectedPart by remember { mutableStateOf(ArRaheeqPart.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler {
        audioController.stop()
        if (selectedChapter != null) onCloseChapter() else onBack()
    }

    val filteredChapters = remember(selectedPart, searchQuery) {
        ArRaheeqBookCatalog.filterChapters(selectedPart, searchQuery)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    audioController.stop()
                    if (selectedChapter != null) onCloseChapter() else onBack()
                },
                modifier = Modifier.testTag("ar_raheeq_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (selectedChapter != null) "অধ্যায় ${selectedChapter.number}: ${selectedChapter.titleBn}" else "আর-রাহীকুল মাখতূম",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (selectedChapter != null) {
                        "${selectedChapter.part.labelBn} • ${selectedChapter.periodLabel}"
                    } else {
                        "الرحيق المختوم • পূর্ণাঙ্গ সীরাত গ্রন্থ (৪২টি অধ্যায়)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectedChapter != null) {
                IconButton(
                    onClick = {
                        audioController.stop()
                        onWatchCartoon(selectedChapter.number)
                    },
                    modifier = Modifier.testTag("ar_raheeq_watch_chapter_video")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "কার্টুন ভিডিও দেখুন",
                        tint = GoldAccent
                    )
                }
                IconButton(
                    onClick = onRefreshChapter,
                    modifier = Modifier.testTag("ar_raheeq_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "পুনরায় লোড করুন",
                        tint = GoldAccent
                    )
                }
            }
        }

        if (selectedChapter == null) {
            // ==================== BOOK INDEX VIEW ====================
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "অধ্যায় বা ঘটনা খুঁজুন (বদর, হিজরত, হুদায়বিয়া, মক্কা বিজয়, বিদায় হজ)...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("ar_raheeq_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ArRaheeqPart.entries) { part ->
                    val selected = part == selectedPart
                    FilterChip(
                        selected = selected,
                        onClick = { selectedPart = part },
                        label = {
                            Text(
                                text = part.labelBn,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent.copy(alpha = 0.22f),
                            selectedLabelColor = GoldAccent
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            selectedBorderColor = GoldAccent
                        ),
                        modifier = Modifier.testTag("ar_raheeq_part_${part.number}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(EmeraldDeep, Color(0xFF0A241B))
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "الرحيق المختوم",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriArabicFamily),
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "আর-রাহীকুল মাখতূম (পূর্ণাঙ্গ সীরাত গ্রন্থ)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "রচনা: আল্লামা সফিউর রহমান মুবারকপুরী (রহ.) • মুসলিম ওয়ার্ল্ড লীগ কর্তৃক ১ম পুরস্কারপ্রাপ্ত বিশ্বসেরা সীরাত গ্রন্থ। প্রাক-ইসলামী আরব থেকে মহানবী (সা.)-এর পূর্ণাঙ্গ জীবনী, যুদ্ধসমূহ, চরিত্রমাধুরী ও বিদায় হজ পর্যন্ত ৪২টি অধ্যায় পড়ুন এবং অডিও শুনুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 19.sp
                            )
                            Button(
                                onClick = {
                                    audioController.stop()
                                    onWatchCartoon(1)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .testTag("ar_raheeq_full_video_banner_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = EmeraldDeep
                                )
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "পূর্ণ সীরাত ২ডি কার্টুন ভিডিও দেখুন (${SeerahCartoonDataset.scenes.size.toCartoonBnDigits()} পর্ব)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (filteredChapters.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(36.dp))
                            Text("কোনো অধ্যায় পাওয়া যায়নি", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                } else {
                    items(filteredChapters, key = { it.id }) { chapter ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ar_raheeq_chapter_${chapter.number}")
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectChapter(chapter) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(GoldAccent.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                        .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${chapter.number}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF34D399).copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = chapter.part.labelBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF34D399),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = chapter.periodLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent
                                        )
                                    }
                                    Text(
                                        text = chapter.titleBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = chapter.overviewBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = chapter.keyTopicsBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = GoldAccent
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // ==================== CHAPTER FULL READER VIEW ====================
            when (chapterState) {
                is ArRaheeqUiState.Idle,
                is ArRaheeqUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = GoldAccent)
                        Text(
                            text = "অধ্যায় ${selectedChapter.number}: '${selectedChapter.titleBn}' পূর্ণাঙ্গ পাঠ প্রস্তুত করা হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is ArRaheeqUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(text = chapterState.message, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = onRefreshChapter) {
                            Text("আবার চেষ্টা করুন")
                        }
                    }
                }

                is ArRaheeqUiState.Success -> {
                    val content = chapterState.content
                    val allSegments = remember(content) {
                        content.sections.mapIndexed { idx, s ->
                            ScriptureAudioSegment(
                                id = "rm_${selectedChapter.number}_$idx",
                                label = s.headingBn,
                                religionHint = "বাংলা",
                                originalText = "",
                                banglaText = "${s.headingBn}। ${s.bodyBn}",
                                explanationText = ""
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (chapterState.fromCache) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.OfflinePin,
                                                    contentDescription = null,
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "অফলাইন সংরক্ষিত পাঠ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFF34D399)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "সীরাতে রাসূল (সা.)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldAccent
                                            )
                                        }

                                        Row {
                                            IconButton(onClick = {
                                                val fullTxt = buildString {
                                                    appendLine("আর-রাহীকুল মাখতূম — অধ্যায় ${selectedChapter.number}: ${selectedChapter.titleBn}")
                                                    appendLine()
                                                    content.sections.forEach { sec ->
                                                        appendLine("## ${sec.headingBn}")
                                                        appendLine(sec.bodyBn)
                                                        if (sec.referenceBn.isNotBlank()) appendLine("সূত্র: ${sec.referenceBn}")
                                                        appendLine()
                                                    }
                                                }.trim()
                                                onSaveChapter(selectedChapter, fullTxt)
                                            }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.BookmarkAdd,
                                                    contentDescription = "সংরক্ষণ করুন",
                                                    tint = GoldAccent
                                                )
                                            }
                                            IconButton(onClick = {
                                                shareDawahImageCard(
                                                    context = context,
                                                    title = "আর-রাহীকুল মাখতূম: ${selectedChapter.titleBn}",
                                                    reference = "অধ্যায় ${selectedChapter.number} • ${selectedChapter.periodLabel}",
                                                    body = content.chapterSummaryBn.ifBlank { selectedChapter.overviewBn }
                                                )
                                            }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = stringResource(R.string.cd_share_text),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    if (content.chapterSummaryBn.isNotBlank()) {
                                        Text(
                                            text = content.chapterSummaryBn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (content.historicalNoteBn.isNotBlank()) {
                                        Text(
                                            text = content.historicalNoteBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            ScriptureAudioToolbar(
                                controller = audioController,
                                accent = GoldAccent,
                                allSegments = allSegments
                            )
                        }

                        itemsIndexed(
                            items = content.sections,
                            key = { idx, s -> "sec_${idx}_${s.headingBn.take(18)}" }
                        ) { idx, sec ->
                            val seg = ScriptureAudioSegment(
                                id = "rm_${selectedChapter.number}_$idx",
                                label = sec.headingBn,
                                religionHint = "বাংলা",
                                originalText = "",
                                banglaText = "${sec.headingBn}। ${sec.bodyBn}",
                                explanationText = ""
                            )
                            val isPlayingThis = audioController.isPlaying && audioController.activeSegmentId == seg.id

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = sec.headingBn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row {
                                            IconButton(onClick = { audioController.playSingle(seg) }) {
                                                Icon(
                                                    imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                    contentDescription = "অডিও শুনুন",
                                                    tint = if (isPlayingThis) MaterialTheme.colorScheme.error else GoldAccent
                                                )
                                            }
                                            IconButton(onClick = {
                                                copyToClipboard(
                                                    context,
                                                    sec.headingBn,
                                                    "${sec.headingBn}\n\n${sec.bodyBn}\n\nসূত্র: ${sec.referenceBn}"
                                                )
                                                onToast("কপি করা হয়েছে")
                                            }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "কপি করুন",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = sec.bodyBn,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    if (sec.referenceBn.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF34D399).copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "সূত্র: ${sec.referenceBn}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF34D399),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!content.isChapterEnd) {
                            item {
                                OutlinedButton(
                                    onClick = onLoadMoreSections,
                                    enabled = !isLoadingMore,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ar_raheeq_load_more")
                                ) {
                                    if (isLoadingMore) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = GoldAccent
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("অধ্যায়ের অবশিষ্ট অংশ লোড হচ্ছে...")
                                    } else {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("পরবর্তী পরিচ্ছেদসমূহ / বিস্তারিত পাঠ পড়ুন")
                                    }
                                }
                            }
                        }

                        if (content.keyTakeawaysBn.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GoldAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "অধ্যায়ের মূল শিক্ষা ও করণীয়",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = content.keyTakeawaysBn,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            IslamicOrnamentDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            val allChapters = ArRaheeqBookCatalog.chapters
                            val curIdx = allChapters.indexOfFirst { it.id == selectedChapter.id }
                            val prev = allChapters.getOrNull(curIdx - 1)
                            val next = allChapters.getOrNull(curIdx + 1)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (prev != null) {
                                    OutlinedButton(
                                        onClick = {
                                            audioController.stop()
                                            onSelectChapter(prev)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("অধ্যায় ${prev.number}", maxLines = 1)
                                    }
                                }
                                if (next != null) {
                                    Button(
                                        onClick = {
                                            audioController.stop()
                                            onSelectChapter(next)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("পরবর্তী: অধ্যায় ${next.number}", maxLines = 1)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
