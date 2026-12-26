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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.scriptures.BibleBooksCatalog
import com.example.data.scriptures.CrossRefHadithItem
import com.example.data.scriptures.OfflineCrossRefEngine
import com.example.data.scriptures.ScriptureChapter
import com.example.data.scriptures.ScriptureVerseFormatter
import com.example.data.scriptures.ScriptureVerseItem
import com.example.data.scriptures.WorldScriptureBook
import com.example.data.topics.QuranAyahEntry
import com.example.ui.CrossRefUiState
import com.example.ui.ScriptureBatchUiState
import com.example.ui.StreamUiState
import com.example.ui.components.CrossRefHadithTabContent
import com.example.ui.components.CrossRefQuranTabContent
import com.example.ui.components.FormattedScholarText
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.ScriptureAudioSegment
import com.example.ui.components.ScriptureAudioToolbar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.rememberScriptureAudioController
import com.example.ui.components.shareText

@Composable
fun WorldScriptureBookDetailScreen(
    book: WorldScriptureBook,
    selectedChapter: ScriptureChapter?,
    searchQuery: String,
    isSearchMode: Boolean,
    batchState: ScriptureBatchUiState,
    isLoadingMore: Boolean,
    isOnline: Boolean = true,
    downloadedChapters: Set<Int> = emptySet(),
    isBookDownloading: Boolean = false,
    bookDownloadProgress: Float? = null,
    bookDownloadStatus: String? = null,
    onDownloadEntireBook: () -> Unit = {},
    onBack: () -> Unit,
    onSelectChapter: (ScriptureChapter) -> Unit,
    onClearChapterOrSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRunSearch: () -> Unit,
    onRefreshCurrent: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenVerseDetail: (ScriptureVerseItem) -> Unit,
    onSaveVerse: (ScriptureVerseItem) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(book.religion.accentHex)
    val context = LocalContext.current
    val audioController = rememberScriptureAudioController()

    BackHandler {
        audioController.stop()
        if (selectedChapter != null || isSearchMode) {
            onClearChapterOrSearch()
        } else {
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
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
                    if (selectedChapter != null || isSearchMode) onClearChapterOrSearch() else onBack()
                },
                modifier = Modifier.testTag("world_book_detail_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.nameBn,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        selectedChapter != null -> selectedChapter.titleBn
                        isSearchMode -> "অনুসন্ধান: $searchQuery"
                        else -> "${book.religion.labelBn} • ${book.originalName}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectedChapter != null || isSearchMode) {
                IconButton(
                    onClick = onRefreshCurrent,
                    modifier = Modifier.testTag("world_book_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "পুনরায় লোড করুন",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // In-book search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        "অধ্যায়/শ্লোক বা বিষয় লিখুন (যেমন: এক ঈশ্বর, ক্ষমা)...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onRunSearch() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("world_book_search_input")
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent,
                modifier = Modifier
                    .testTag("world_book_search_button")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onRunSearch() }
            ) {
                Text(
                    text = "খুঁজুন",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0A1612),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedChapter == null && !isSearchMode) {
            // Chapters Index View
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${book.categoryBn} • ${book.languageBn} • ${book.totalStructureBn}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = book.summaryBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val savedInBook = book.chapters.count { it.number in downloadedChapters }
                            val full = savedInBook >= book.chapters.size && book.chapters.isNotEmpty()
                            if (savedInBook > 0) {
                                val badgeColor = if (full) Color(0xFF4CAF50) else accent
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (full) "সম্পূর্ণ গ্রন্থ অফলাইনে সাজানো ও প্রস্তুত ($savedInBook/${book.chapters.size}) ✓"
                                        else "অফলাইনে সংরক্ষিত: $savedInBook/${book.chapters.size} অধ্যায়",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (isBookDownloading) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LinearProgressIndicator(
                                        progress = { (bookDownloadProgress ?: 0.05f).coerceIn(0.02f, 1f) },
                                        color = accent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                    Text(
                                        text = bookDownloadStatus ?: "এই গ্রন্থের সব অধ্যায় ডাউনলোড হচ্ছে...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else if (!full) {
                                OutlinedButton(
                                    onClick = onDownloadEntireBook,
                                    border = BorderStroke(1.dp, accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("world_book_download_all_button")
                                ) {
                                    Text(
                                        text = if (savedInBook > 0) {
                                            "বাকি ${book.chapters.size - savedInBook}টি অধ্যায় সম্পূর্ণ ডাউনলোড করুন"
                                        } else {
                                            "সম্পূর্ণ গ্রন্থ অফলাইনে ডাউনলোড করুন (${book.chapters.size} অধ্যায়)"
                                        },
                                        color = accent,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "অধ্যায় / খণ্ড নির্বাচন করুন (বাংলা অর্থ ও তুলনাসহ)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )
                }
                items(book.chapters, key = { it.id }) { chapter ->
                    val isChSaved = chapter.number in downloadedChapters
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("world_chapter_card_${chapter.id}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectChapter(chapter) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(
                            1.dp,
                            if (isChSaved) Color(0xFF4CAF50).copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accent.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${chapter.number}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.titleBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = chapter.refRangeNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isChSaved) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "অফলাইনে সংরক্ষিত",
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = accent
                            )
                        }
                    }
                }
            }
        } else {
            // Verses Batch View
            when (batchState) {
                is ScriptureBatchUiState.Idle,
                is ScriptureBatchUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = accent)
                        Text(
                            text = "${book.nameBn} থেকে প্রামাণিক উদ্ধৃতি, বাংলা অর্থ ও ব্যাখ্যা সংগ্রহ করা হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is ScriptureBatchUiState.Error -> {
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
                        Text(
                            text = batchState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(onClick = onRefreshCurrent) {
                            Text("আবার চেষ্টা করুন")
                        }
                    }
                }

                is ScriptureBatchUiState.Success -> {
                    val result = batchState.result
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (result.summaryBn.isNotBlank() || batchState.fromCache) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (batchState.fromCache) {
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
                                                    text = "অফলাইন ক্যাশ থেকে প্রদর্শিত",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFF34D399)
                                                )
                                            }
                                        }
                                        if (result.summaryBn.isNotBlank()) {
                                            Text(
                                                text = result.summaryBn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (result.editionNoteBn.isNotBlank()) {
                                            Text(
                                                text = result.editionNoteBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            val allSegs = result.verses.mapIndexed { idx, v ->
                                ScriptureAudioSegment(
                                    id = "${v.verseRef}_$idx",
                                    label = v.verseRef,
                                    religionHint = book.religion.labelBn,
                                    originalText = v.originalOrTranslit,
                                    banglaText = v.banglaTranslation,
                                    explanationText = v.shortExplanationBn
                                )
                            }
                            ScriptureAudioToolbar(
                                controller = audioController,
                                accent = accent,
                                allSegments = allSegs
                            )
                        }

                        items(result.verses, key = { "${it.verseRef}_${it.banglaTranslation.take(18)}" }) { verse ->
                            val seg = ScriptureAudioSegment(
                                id = verse.verseRef,
                                label = verse.verseRef,
                                religionHint = book.religion.labelBn,
                                originalText = verse.originalOrTranslit,
                                banglaText = verse.banglaTranslation,
                                explanationText = verse.shortExplanationBn
                            )
                            val isThisPlaying = audioController.isPlaying && audioController.activeSegmentId == seg.id
                            ScriptureVerseCard(
                                book = book,
                                verse = verse,
                                accent = accent,
                                isOnline = isOnline,
                                isPlayingAudio = isThisPlaying,
                                onToggleAudio = { audioController.playSingle(seg) },
                                onOpenDetail = {
                                    audioController.stop()
                                    onOpenVerseDetail(verse)
                                },
                                onSave = { onSaveVerse(verse) },
                                onCopy = {
                                    val txt = "${book.nameBn} — ${verse.verseRef}\n${verse.originalOrTranslit}\n\nবাংলা অর্থ: ${verse.banglaTranslation}\n\nব্যাখ্যা: ${verse.shortExplanationBn}"
                                    copyToClipboard(context, book.nameBn, txt)
                                    onToast("কপি করা হয়েছে")
                                },
                                onShare = {
                                    val comp = verse.islamComparisonBn.ifBlank {
                                        OfflineCrossRefEngine.shortComparisonBn(
                                            book.religion.labelBn, book.nameBn, verse.verseRef,
                                            verse.banglaTranslation, verse.originalOrTranslit
                                        )
                                    }
                                    val txt = "${book.nameBn} — ${verse.verseRef}\n${verse.originalOrTranslit}\n\nবাংলা অর্থ: ${verse.banglaTranslation}\n\nব্যাখ্যা: ${verse.shortExplanationBn}\n\nকুরআন ও হাদীসের সাথে তুলনা: $comp"
                                    shareText(context, book.nameBn, txt)
                                }
                            )
                        }

                        val isBible = BibleBooksCatalog.isBibleBook(book.id)
                        val isDirectAll = isBible || result.editionNoteBn.contains("সংগৃহীত")
                        val translatedCount = result.verses.count { it.banglaTranslation.isNotBlank() }
                        if (translatedCount < result.verses.size) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = accent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (isOnline) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = accent
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.OfflinePin,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isOnline) {
                                                "মোট ${result.verses.size}টি শ্লোক লোড হয়েছে (বাংলা অনুবাদ: $translatedCount/${result.verses.size})..."
                                            } else {
                                                "মোট ${result.verses.size}টি মূল শ্লোক অফলাইনে সংরক্ষিত • প্রতিটি শ্লোকের পাশে কুরআন-হাদীস তুলনা দেখুন।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (!isSearchMode && selectedChapter != null && !isDirectAll) {
                            item {
                                OutlinedButton(
                                    onClick = onLoadMore,
                                    enabled = !isLoadingMore,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("world_book_load_more_button")
                                ) {
                                    if (isLoadingMore) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = accent
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("আরও উদ্ধৃতি লোড হচ্ছে...")
                                    } else {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("এই অধ্যায়ের আরও শ্লোক/বাণী দেখুন")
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

@Composable
private fun ScriptureVerseCard(
    book: WorldScriptureBook,
    verse: ScriptureVerseItem,
    accent: Color,
    isOnline: Boolean,
    isPlayingAudio: Boolean,
    onToggleAudio: () -> Unit,
    onOpenDetail: () -> Unit,
    onSave: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val originalSections = remember(book.religion, verse.originalOrTranslit, verse.banglaTranslation) {
        ScriptureVerseFormatter.parseOriginalSections(
            religion = book.religion,
            rawText = verse.originalOrTranslit,
            hasBenglaTranslation = verse.banglaTranslation.isNotBlank()
        )
    }
    val explanationText = remember(book.id, verse.verseRef, verse.shortExplanationBn) {
        ScriptureVerseFormatter.fallbackShortExplanationBn(book, verse)
    }
    val comparisonText = remember(book.id, verse.verseRef, verse.islamComparisonBn) {
        verse.islamComparisonBn.ifBlank {
            OfflineCrossRefEngine.shortComparisonBn(
                sourceReligionBn = book.religion.labelBn,
                sourceBookBn = book.nameBn,
                sourceRef = verse.verseRef,
                sourceMeaningBn = verse.banglaTranslation,
                sourceOriginalText = verse.originalOrTranslit
            )
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_verse_card_${verse.verseRef}")
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = verse.verseRef,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = verse.chapterTitleBn.ifBlank { book.religion.shortBn },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (originalSections.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    originalSections.forEachIndexed { idx, sec ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (idx == 0) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = sec.labelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx == 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = sec.content,
                                    style = if (idx == 0) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                                    color = if (idx == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            if (verse.banglaTranslation.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "বাংলা অর্থ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = verse.banglaTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else if (isOnline) {
                Text(
                    text = "বাংলা অনুবাদ যুক্ত হচ্ছে...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "সংক্ষিপ্ত ব্যাখ্যা",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = explanationText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF34D399).copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "কুরআন ও সহীহ হাদীসে যা বলা আছে",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6EE7B7),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = comparisonText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF34D399)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "বিস্তারিত ব্যাখ্যা পড়ুন →",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleAudio) {
                        Icon(
                            imageVector = if (isPlayingAudio) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlayingAudio) "অডিও থামান" else "অডিও শুনুন",
                            tint = if (isPlayingAudio) MaterialTheme.colorScheme.error else accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = onSave) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = "সংরক্ষণ করুন", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি করুন", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun WorldScriptureVerseDetailScreen(
    book: WorldScriptureBook,
    verse: ScriptureVerseItem,
    explanationState: StreamUiState,
    fromCache: Boolean,
    crossRefState: CrossRefUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadCrossRef: (forceRefresh: Boolean) -> Unit,
    onOpenFullTafsir: (QuranAyahEntry) -> Unit,
    onSaveHadith: (CrossRefHadithItem) -> Unit,
    onSaveVerse: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(book.religion.accentHex)
    val context = LocalContext.current
    var selectedTab by remember(verse.verseRef) { mutableIntStateOf(0) }
    val tabs = listOf("ব্যাখ্যা", "কুরআন ও তাফসীর", "সংশ্লিষ্ট হাদীস")

    LaunchedEffect(selectedTab, verse.verseRef) {
        if (selectedTab == 1 || selectedTab == 2) {
            onLoadCrossRef(false)
        }
    }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("world_verse_detail_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = verse.verseRef,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${book.nameBn} • ${book.religion.labelBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
            IconButton(onClick = {
                if (selectedTab == 0) onRefresh() else onLoadCrossRef(true)
            }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "পুনরায় লোড করুন", tint = MaterialTheme.colorScheme.primary)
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
                    },
                    modifier = Modifier.testTag("world_verse_tab_$idx")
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val detailAudio = rememberScriptureAudioController()
                val seg = ScriptureAudioSegment(
                    id = "detail_${verse.verseRef}",
                    label = verse.verseRef,
                    religionHint = book.religion.labelBn,
                    originalText = verse.originalOrTranslit,
                    banglaText = verse.banglaTranslation,
                    explanationText = verse.shortExplanationBn
                )
                ScriptureAudioToolbar(
                    controller = detailAudio,
                    accent = accent,
                    allSegments = listOf(seg)
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val detailSections = remember(book.religion, verse.originalOrTranslit, verse.banglaTranslation) {
                            ScriptureVerseFormatter.parseOriginalSections(
                                religion = book.religion,
                                rawText = verse.originalOrTranslit,
                                hasBenglaTranslation = verse.banglaTranslation.isNotBlank()
                            )
                        }
                        if (detailSections.isNotEmpty()) {
                            detailSections.forEachIndexed { idx, sec ->
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = sec.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = sec.content,
                                        style = if (idx == 0) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                                        color = if (idx == 0) accent else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            IslamicOrnamentDivider()
                        }
                        if (verse.banglaTranslation.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "বাংলা অর্থ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = verse.banglaTranslation,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        val detailComparison = remember(book.id, verse.verseRef, verse.islamComparisonBn) {
                            verse.islamComparisonBn.ifBlank {
                                OfflineCrossRefEngine.shortComparisonBn(
                                    sourceReligionBn = book.religion.labelBn,
                                    sourceBookBn = book.nameBn,
                                    sourceRef = verse.verseRef,
                                    sourceMeaningBn = verse.banglaTranslation,
                                    sourceOriginalText = verse.originalOrTranslit
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF34D399).copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.3f)),
                            onClick = { selectedTab = 1 }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "কুরআন ও সহীহ হাদীসে যা বলা আছে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6EE7B7),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = detailComparison,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF34D399)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f).testTag("world_jump_quran_tab")
                            ) {
                                Text("কুরআন ও তাফসীর", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { selectedTab = 2 },
                                modifier = Modifier.weight(1f).testTag("world_jump_hadith_tab")
                            ) {
                                Text("সংশ্লিষ্ট হাদীস", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Text(
                        text = "বিস্তারিত বাংলা ব্যাখ্যা ও তুলনামূলক বিশ্লেষণ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (fromCache) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "ক্যাশড",
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item {
                when (explanationState) {
                    is StreamUiState.Idle,
                    is StreamUiState.Loading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = accent)
                            Text(
                                text = "প্রামাণিক বাংলা ব্যাখ্যা তৈরি হচ্ছে...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    is StreamUiState.Streaming -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = accent)
                            FormattedScholarText(rawText = explanationState.text)
                        }
                    }

                    is StreamUiState.Success -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FormattedScholarText(rawText = explanationState.text)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onSaveVerse(explanationState.text) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("সংরক্ষণ")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val txt = "${book.nameBn} — ${verse.verseRef}\n${verse.originalOrTranslit}\n\n${verse.banglaTranslation}\n\n${explanationState.text}"
                                        copyToClipboard(context, verse.verseRef, txt)
                                        onToast("ব্যাখ্যা কপি হয়েছে")
                                    }
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি", modifier = Modifier.size(18.dp))
                                }
                                OutlinedButton(
                                    onClick = {
                                        val txt = "${book.nameBn} — ${verse.verseRef}\n${verse.originalOrTranslit}\n\n${verse.banglaTranslation}\n\n${explanationState.text}"
                                        shareText(context, verse.verseRef, txt)
                                    }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "শেয়ার", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    is StreamUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(explanationState.message, color = MaterialTheme.colorScheme.error)
                            Button(onClick = onRefresh) {
                                Text("আবার চেষ্টা করুন")
                            }
                        }
                    }
                }
            }
        }
    }
}
