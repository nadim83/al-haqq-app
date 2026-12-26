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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.scriptures.WorldReligion
import com.example.data.scriptures.WorldScriptureBook
import com.example.data.scriptures.WorldScripturesCatalog

@Composable
fun WorldScripturesScreen(
    books: List<WorldScriptureBook>,
    isDownloading: Boolean = false,
    downloadProgress: Float? = null,
    downloadStatus: String? = null,
    downloadedCount: Int = 0,
    religionStats: Map<WorldReligion, Pair<Int, Int>> = emptyMap(),
    bookDownloadedCounts: Map<String, Int> = emptyMap(),
    onBack: () -> Unit,
    onOpenBook: (WorldScriptureBook) -> Unit,
    onDownloadAllScriptures: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedReligion by remember { mutableStateOf(WorldReligion.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler { onBack() }

    val filteredBooks = remember(selectedReligion, searchQuery, books) {
        val byRel = if (selectedReligion == WorldReligion.ALL) books else books.filter { it.religion == selectedReligion }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byRel
        else byRel.filter { b ->
            val hay = "${b.nameBn} ${b.originalName} ${b.searchKeywords} ${b.religion.labelBn} ${b.categoryBn} ${b.summaryBn} ${b.chapters.joinToString(" ") { "${it.number} ${it.titleBn} ${it.refRangeNote}" }}".lowercase()
            q.split(Regex("\\s+")).all { term -> hay.contains(term) }
        }
    }

    val counts = remember(books) {
        WorldReligion.entries.associateWith { rel ->
            if (rel == WorldReligion.ALL) books.size else books.count { it.religion == rel }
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
                onClick = onBack,
                modifier = Modifier.testTag("world_scriptures_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "সর্বধর্মীয় গ্রন্থ লাইব্রেরি",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "হিন্দু • বৌদ্ধ • খ্রিস্ট • শিখ • ইহুদি ও অন্যান্য — ${books.size}টি গ্রন্থ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Search box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    "গ্রন্থের নাম লিখুন (বেদ, গীতা, পুরাণ, ধম্মপদ, বাইবেল, তানাখ, জপজী, আবেস্তা)...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null)
            },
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
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("world_scriptures_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Religion Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WorldReligion.entries) { rel ->
                val selected = rel == selectedReligion
                val accent = Color(rel.accentHex)
                val count = counts[rel] ?: 0
                FilterChip(
                    selected = selected,
                    onClick = { selectedReligion = rel },
                    label = {
                        Text(
                            text = "${rel.labelBn} ($count)",
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.22f),
                        selectedLabelColor = accent
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        selectedBorderColor = accent
                    ),
                    modifier = Modifier.testTag("world_religion_chip_${rel.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Respectful academic note
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ইসলাম ব্যতীত হিন্দু, বৌদ্ধ, খ্রিস্ট, শিখ, ইহুদি, জৈন, জরথুস্ত্র ও প্রাচ্য ধর্মের সম্পূর্ণ গ্রন্থসমূহ ও প্রতিটি অধ্যায়-শ্লোক কোনোটি বাদ না দিয়ে বাংলা অর্থ, ব্যাখ্যা, অডিও এবং কুরআন-হাদীসের তুলনাসহ সাজানো হয়েছে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                val allReligionsDone = religionStats.isEmpty() || religionStats.values.all { it.second == 0 || it.first >= it.second }
                val isDone = downloadedCount >= 1150 && allReligionsDone && !isDownloading
                val isPartial = downloadedCount > 0 && !isDone && !isDownloading
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDone) Color(0xFF1B5E20).copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isDone) Color(0xFF4CAF50).copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("download_all_scriptures_card")
                        .clickable(enabled = !isDownloading) { onDownloadAllScriptures() }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDone) Color(0xFF4CAF50).copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isDownloading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.5.dp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else if (isDone) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isDownloading -> "বিশ্ব ধর্মগ্রন্থ ডাউনলোড হচ্ছে..."
                                        isDone -> "সকল বিশ্ব ধর্মগ্রন্থ সংরক্ষিত ✓"
                                        isPartial -> "বাকি ধর্মগ্রন্থ ডাউনলোড সম্পূর্ণ করুন"
                                        else -> "১-ক্লিকে সকল বিশ্ব ধর্মগ্রন্থ ডাউনলোড করুন"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDone) Color(0xFF81C784) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = when {
                                        isDownloading -> downloadStatus ?: "বাইবেল, তাওরাত, বেদ, গীতা, উপনিষদ, ত্রিপিটক, শিখ ও তাও সেভ হচ্ছে..."
                                        isDone -> "${toBengaliDigits(downloadedCount)}টি অধ্যায় সম্পূর্ণ সংরক্ষিত • বাংলা ও মূল ভাষায় অফলাইনে সচল"
                                        isPartial -> "${toBengaliDigits(downloadedCount)}টি অধ্যায় সংরক্ষিত • বাকি মূল গ্রন্থ ডাউনলোড করতে ট্যাপ করুন"
                                        else -> "বাইবেল (৬৬), তানাখ (৩৯), বেদ, গীতা, ১১ উপনিষদ, ধম্মপদ-দীঘ-উদান-ইতিবুত্তক, শিখ ও তাও তে চিং সেভ করুন"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDone) Color(0xFFC8E6C9) else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        if (religionStats.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(religionStats.entries.toList(), key = { it.key.id }) { (rel, pair) ->
                                    val (doneCh, totalCh) = pair
                                    val relDone = totalCh > 0 && doneCh >= totalCh
                                    val badgeColor = if (relDone) Color(0xFF4CAF50) else Color(rel.accentHex)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = badgeColor.copy(alpha = 0.14f),
                                        border = BorderStroke(0.5.dp, badgeColor.copy(alpha = 0.45f)),
                                        onClick = { selectedReligion = rel }
                                    ) {
                                        Text(
                                            text = if (relDone) "${rel.shortBn} ✓" else "${rel.shortBn} ${toBengaliDigits(doneCh)}/${toBengaliDigits(totalCh)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isDownloading && downloadProgress != null) {
                            LinearProgressIndicator(
                                progress = { downloadProgress.coerceIn(0.02f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }

            if (filteredBooks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "এই অনুসন্ধানে কোনো গ্রন্থ পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else {
                items(filteredBooks, key = { it.id }) { book ->
                    WorldScriptureBookCard(
                        book = book,
                        savedChaptersCount = bookDownloadedCounts[book.id] ?: 0,
                        onClick = { onOpenBook(book) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldScriptureBookCard(
    book: WorldScriptureBook,
    savedChaptersCount: Int = 0,
    onClick: () -> Unit
) {
    val accent = Color(book.religion.accentHex)
    val totalChapters = book.chapters.size
    val isBookFullyOffline = totalChapters > 0 && savedChaptersCount >= totalChapters
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_book_card_${book.id}")
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(accent.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = book.nameBn,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = book.nameBn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = book.religion.shortBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = book.originalName,
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = accent
                )
            }

            Text(
                text = book.summaryBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = book.languageBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = "${book.chapters.size}টি প্রধান অধ্যায়/খণ্ড",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (savedChaptersCount > 0) {
                    val offlineTint = if (isBookFullyOffline) Color(0xFF4CAF50) else Color(0xFFF59E0B)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = offlineTint.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (isBookFullyOffline) "অফলাইনে ✓" else "${toBengaliDigits(savedChaptersCount)}/${toBengaliDigits(totalChapters)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = offlineTint,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Text(
                text = "${book.categoryBn} • ${book.totalStructureBn}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun toBengaliDigits(value: Int): String {
    val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return value.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
