package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.topics.HadithEntry
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.QuranTopicItem
import com.example.data.topics.ReligionReferenceEntry
import com.example.data.topics.ReligionStatEntry
import com.example.ui.AyahListUiState
import com.example.ui.HadithListUiState
import com.example.ui.OtherReligionsUiState
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.AmiriArabicFamily

@Composable
fun TopicResearchDetailScreen(
    topic: QuranTopicItem,
    isBookmarked: Boolean,
    ayahState: AyahListUiState,
    religionsState: OtherReligionsUiState,
    hadithState: HadithListUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onLoadTab: (tabIndex: Int, forceRefresh: Boolean) -> Unit,
    onOpenAyahTafsir: (QuranAyahEntry) -> Unit,
    onSaveHadith: (HadithEntry) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var selectedTab by rememberSaveable(topic.id) { mutableIntStateOf(0) }

    LaunchedEffect(topic.id, selectedTab) {
        onLoadTab(selectedTab, false)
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
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("research_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "বিষয় #${topic.number} • ${topic.category.labelBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = topic.titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = { onLoadTab(selectedTab, true) },
                modifier = Modifier.testTag("research_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = {
                    shareText(
                        context,
                        topic.titleBn,
                        "কুরআনিক বিষয় #${topic.number}: ${topic.titleBn} (${topic.titleEn})\nপ্রধান সূত্র: সূরা ${topic.keyRef}"
                    )
                },
                modifier = Modifier.testTag("research_share_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.cd_share_text),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("research_bookmark_button")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = stringResource(
                        if (isBookmarked) R.string.cd_remove_bookmark else R.string.cd_save_bookmark
                    ),
                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("আয়াতসমূহ", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("research_tab_ayahs")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("অন্যান্য ধর্ম", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("research_tab_religions")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("হাদীস", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("research_tab_hadiths")
            )
        }

        when (selectedTab) {
            0 -> AyahListTabContent(
                state = ayahState,
                onRetry = { onLoadTab(0, true) },
                onOpenTafsir = onOpenAyahTafsir
            )
            1 -> OtherReligionsTabContent(
                state = religionsState,
                onRetry = { onLoadTab(1, true) },
                onCopy = { title, body ->
                    copyToClipboard(context, title, body)
                    onToast("কপি করা হয়েছে")
                }
            )
            2 -> HadithListTabContent(
                state = hadithState,
                onRetry = { onLoadTab(2, true) },
                onCopy = { title, body ->
                    copyToClipboard(context, title, body)
                    onToast("হাদীস কপি করা হয়েছে")
                },
                onShare = { title, body -> shareText(context, title, body) },
                onSave = onSaveHadith
            )
        }
    }
}

@Composable
private fun AyahListTabContent(
    state: AyahListUiState,
    onRetry: () -> Unit,
    onOpenTafsir: (QuranAyahEntry) -> Unit
) {
    when (state) {
        is AyahListUiState.Idle, is AyahListUiState.Loading -> ResearchLoadingCard(
            title = "কুরআনের আয়াত ও উল্লেখের সংখ্যা সংগ্রহ হচ্ছে...",
            subtitle = "সংশ্লিষ্ট সূরা, আয়াত নম্বর, আরবি মূলপাঠ ও বাংলা অনুবাদ তৈরি হচ্ছে।"
        )
        is AyahListUiState.Error -> ResearchErrorCard(message = state.message, onRetry = onRetry)
        is AyahListUiState.Success -> {
            val result = state.result
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SummaryHighlightCard(
                        badge = "কুরআনে মোট উল্লেখ",
                        headline = result.mentionCountSummary,
                        body = result.overviewBn,
                        fromCache = state.fromCache
                    )
                }
                itemsIndexed(result.ayahs, key = { idx, a -> "${a.surahNumber}_${a.ayahNumber}_$idx" }) { idx, ayah ->
                    AyahItemCard(
                        index = idx + 1,
                        ayah = ayah,
                        onClick = { onOpenTafsir(ayah) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AyahItemCard(
    index: Int,
    ayah: QuranAyahEntry,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.surahNumber}_${ayah.ayahNumber}")
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "$index. সূরা ${ayah.surahNameBn} (${ayah.surahNumber}:${ayah.ayahNumber})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (ayah.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = ayah.arabicText,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 22.sp,
                        lineHeight = 38.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text(
                text = ayah.banglaTranslation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (ayah.relevanceNote.isNotBlank()) {
                Text(
                    text = "প্রাসঙ্গিকতা: ${ayah.relevanceNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "পূর্ণ তাফসীর ইবনে কাসীর পড়ুন",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OtherReligionsTabContent(
    state: OtherReligionsUiState,
    onRetry: () -> Unit,
    onCopy: (String, String) -> Unit
) {
    when (state) {
        is OtherReligionsUiState.Idle, is OtherReligionsUiState.Loading -> ResearchLoadingCard(
            title = "অন্যান্য ধর্মগ্রন্থের তথ্য বিশ্লেষণ হচ্ছে...",
            subtitle = "বাইবেল, বেদ, উপনিষদ, গীতা, পুরাণ, ত্রিপিটক, তওরাত ও গুরু গ্রন্থ সাহিবের রেফারেন্স খোঁজা হচ্ছে।"
        )
        is OtherReligionsUiState.Error -> ResearchErrorCard(message = state.message, onRetry = onRetry)
        is OtherReligionsUiState.Success -> {
            val result = state.result
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SummaryHighlightCard(
                        badge = "বিভিন্ন ধর্মে তুলনামূলক চিত্র",
                        headline = "অন্যান্য ধর্মে এই একই শিক্ষা",
                        body = result.crossReligionSummaryBn,
                        fromCache = state.fromCache
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = result.pageNoteBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (result.stats.isNotEmpty()) {
                    item {
                        Text(
                            text = "কোন ধর্মে আনুমানিক কতবার উল্লেখ আছে",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(result.stats) { stat ->
                                ReligionStatCard(stat = stat)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "বই, অধ্যায়, শ্লোক, অর্থ ও ব্যাখ্যা",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                itemsIndexed(result.references, key = { idx, r -> "${r.religionNameBn}_${r.chapterVerseShloka}_$idx" }) { _, ref ->
                    ReligionReferenceCard(ref = ref, onCopy = onCopy)
                }
            }
        }
    }
}

@Composable
private fun ReligionStatCard(stat: ReligionStatEntry) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.width(196.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stat.religionNameBn,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stat.mentionCountSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (stat.keyBooksBn.isNotBlank()) {
                Text(
                    text = "গ্রন্থ: ${stat.keyBooksBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun ReligionReferenceCard(
    ref: ReligionReferenceEntry,
    onCopy: (String, String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = ref.religionNameBn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = {
                        val text = buildString {
                            appendLine("${ref.religionNameBn} — ${ref.bookNameBn}")
                            appendLine("সূত্র: ${ref.chapterVerseShloka}")
                            if (ref.pageOrEditionNote.isNotBlank()) appendLine("সংস্করণ/পৃষ্ঠা: ${ref.pageOrEditionNote}")
                            if (ref.originalOrTranslit.isNotBlank()) appendLine(ref.originalOrTranslit)
                            appendLine("অর্থ: ${ref.banglaMeaning}")
                            appendLine("ব্যাখ্যা: ${ref.explanationBn}")
                        }
                        onCopy("${ref.bookNameBn} (${ref.chapterVerseShloka})", text)
                    },
                    modifier = Modifier.testTag("copy_religion_ref")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = ref.bookNameBn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "অধ্যায় / আয়াত / শ্লোক: ${ref.chapterVerseShloka}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (ref.pageOrEditionNote.isNotBlank()) {
                Text(
                    text = "খণ্ড / সংস্করণ / পৃষ্ঠা নোট: ${ref.pageOrEditionNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (ref.originalOrTranslit.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ref.originalOrTranslit,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Text(
                text = "অর্থ: ${ref.banglaMeaning}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (ref.explanationBn.isNotBlank()) {
                Text(
                    text = "ব্যাখ্যা: ${ref.explanationBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HadithListTabContent(
    state: HadithListUiState,
    onRetry: () -> Unit,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit,
    onSave: (HadithEntry) -> Unit
) {
    when (state) {
        is HadithListUiState.Idle, is HadithListUiState.Loading -> ResearchLoadingCard(
            title = "আরবি ও বাংলা হাদীসসমূহ সংগ্রহ হচ্ছে...",
            subtitle = "সহীহ বুখারী, মুসলিম ও অন্যান্য প্রামাণিক গ্রন্থ থেকে হাদীস সংকলন হচ্ছে।"
        )
        is HadithListUiState.Error -> ResearchErrorCard(message = state.message, onRetry = onRetry)
        is HadithListUiState.Success -> {
            val result = state.result
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SummaryHighlightCard(
                        badge = "হাদীস সংকলন",
                        headline = "প্রামাণিক আরবি ও বাংলা হাদীস (${result.hadiths.size}টি)",
                        body = result.totalSummaryBn,
                        fromCache = state.fromCache
                    )
                }
                itemsIndexed(result.hadiths, key = { idx, h -> "${h.bookNameBn}_${h.referenceNumber}_$idx" }) { _, hadith ->
                    HadithItemCard(
                        hadith = hadith,
                        onCopy = onCopy,
                        onShare = onShare,
                        onSave = onSave
                    )
                }
            }
        }
    }
}

@Composable
private fun HadithItemCard(
    hadith: HadithEntry,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit,
    onSave: (HadithEntry) -> Unit
) {
    val refTitle = "${hadith.bookNameBn} • ${hadith.referenceNumber}"
    val fullBody = buildString {
        if (hadith.arabicText.isNotBlank()) appendLine(hadith.arabicText)
        appendLine()
        if (hadith.narratorBn.isNotBlank()) appendLine("রাবী: ${hadith.narratorBn}")
        appendLine(hadith.banglaTranslation)
        if (hadith.gradingBn.isNotBlank()) appendLine("মান: ${hadith.gradingBn}")
        if (hadith.contextNote.isNotBlank()) appendLine("শিক্ষা: ${hadith.contextNote}")
    }.trim()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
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
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = refTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    if (hadith.gradingBn.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = hadith.gradingBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (hadith.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = hadith.arabicText,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 20.sp,
                        lineHeight = 36.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (hadith.narratorBn.isNotBlank()) {
                Text(
                    text = "বর্ণনাকারী: ${hadith.narratorBn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = hadith.banglaTranslation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (hadith.contextNote.isNotBlank()) {
                Text(
                    text = "শিক্ষা: ${hadith.contextNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { onCopy(refTitle, fullBody) }) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = { onShare(refTitle, fullBody) }) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_text),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = { onSave(hadith) }) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_save_bookmark),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryHighlightCard(
    badge: String,
    headline: String,
    body: String,
    fromCache: Boolean
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (fromCache) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "অফলাইন সংরক্ষিত",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "সংরক্ষিত",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            if (headline.isNotBlank()) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            if (body.isNotBlank()) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ResearchLoadingCard(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ResearchErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag("research_retry_button")
                ) {
                    Text("আবার চেষ্টা করুন")
                }
            }
        }
    }
}
