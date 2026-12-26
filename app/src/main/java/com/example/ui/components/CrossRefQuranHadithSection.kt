package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.scriptures.CrossRefHadithItem
import com.example.data.scriptures.CrossRefQuranAyahItem
import com.example.data.topics.QuranAyahEntry
import com.example.ui.CrossRefUiState
import com.example.ui.theme.AmiriArabicFamily

private fun gradeColor(category: String): Color = when (category.uppercase()) {
    "SAHIH" -> Color(0xFF34D399)
    "HASAN" -> Color(0xFF38BDF8)
    "DAIF" -> Color(0xFFF59E0B)
    "MAWDU" -> Color(0xFFEF4444)
    else -> Color(0xFF34D399)
}

@Composable
fun CrossRefQuranTabContent(
    state: CrossRefUiState,
    onRetry: () -> Unit,
    onOpenFullTafsir: (QuranAyahEntry) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    when (state) {
        is CrossRefUiState.Idle,
        is CrossRefUiState.Loading -> CrossRefLoadingPlaceholder("এই বিষয়ের পাশে কুরআনের আয়াত, তাফসীর ও সংশ্লিষ্ট হাদীস খোঁজা হচ্ছে...")

        is CrossRefUiState.Error -> CrossRefErrorPlaceholder(state.message, onRetry)

        is CrossRefUiState.Success -> {
            val res = state.result
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (res.overviewBn.isNotBlank() || state.fromCache) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (state.fromCache) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                        Text("অফলাইন ক্যাশ থেকে প্রদর্শিত", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                                    }
                                }
                                if (res.overviewBn.isNotBlank()) {
                                    Text(res.overviewBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                if (res.quranAyahs.isEmpty()) {
                    item {
                        Text("এই বিষয়ে সরাসরি কুরআনের আয়াত তালিকা পাওয়া যায়নি।", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    items(res.quranAyahs) { a ->
                        CrossRefQuranAyahCard(
                            ayah = a,
                            onOpenTafsir = {
                                onOpenFullTafsir(
                                    QuranAyahEntry(
                                        surahNameBn = a.surahNameBn,
                                        surahNumber = a.surahNumber.coerceAtLeast(1),
                                        ayahNumber = a.ayahNumber.coerceAtLeast(1).toString(),
                                        arabicText = a.arabicText,
                                        banglaTranslation = a.banglaTranslation,
                                        relevanceNote = a.relationToPassageBn
                                    )
                                )
                            },
                            onCopy = {
                                val txt = "সূরা ${a.surahNameBn} (${a.surahNumber}:${a.ayahNumber})\n${a.arabicText}\n\nবাংলা অনুবাদ: ${a.banglaTranslation}\n\nতাফসীর: ${a.tafsirSummaryBn}"
                                copyToClipboard(context, "কুরআন ${a.surahNumber}:${a.ayahNumber}", txt)
                                onToast("আয়াত ও তাফসীর কপি হয়েছে")
                            },
                            onShare = {
                                val txt = "সূরা ${a.surahNameBn} (${a.surahNumber}:${a.ayahNumber})\n${a.arabicText}\n\nবাংলা অনুবাদ: ${a.banglaTranslation}\n\nতাফসীর: ${a.tafsirSummaryBn}\n\nসম্পর্ক: ${a.relationToPassageBn}"
                                shareText(context, "কুরআন ${a.surahNumber}:${a.ayahNumber}", txt)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrossRefQuranAyahCard(
    ayah: CrossRefQuranAyahItem,
    onOpenTafsir: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)) {
                    Text(
                        text = "সূরা ${ayah.surahNameBn} • ${ayah.surahNumber}:${ayah.ayahNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি করুন", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (ayah.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = ayah.arabicText,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 21.sp,
                        lineHeight = 36.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text(
                text = "বাংলা অর্থ: ${ayah.banglaTranslation}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            if (ayah.tafsirSummaryBn.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "সংক্ষিপ্ত তাফসীর ও ব্যাখ্যা",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ayah.tafsirSummaryBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (ayah.relationToPassageBn.isNotBlank()) {
                Text(
                    text = "তুলনামূলক সম্পর্ক: ${ayah.relationToPassageBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF34D399)
                )
            }

            OutlinedButton(
                onClick = onOpenTafsir,
                modifier = Modifier.fillMaxWidth().testTag("crossref_open_tafsir_${ayah.surahNumber}_${ayah.ayahNumber}")
            ) {
                Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("৫ ইমামের পূর্ণ তাফসীর ও সংশ্লিষ্ট হাদীস পড়ুন")
            }
        }
    }
}

@Composable
fun CrossRefHadithTabContent(
    state: CrossRefUiState,
    onRetry: () -> Unit,
    onSaveHadith: (CrossRefHadithItem) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    when (state) {
        is CrossRefUiState.Idle,
        is CrossRefUiState.Loading -> CrossRefLoadingPlaceholder("এই বিষয় সম্পর্কিত হাদীস (গ্রন্থ, অধ্যায়, নম্বর, মান ও ব্যাখ্যাসহ) খোঁজা হচ্ছে...")

        is CrossRefUiState.Error -> CrossRefErrorPlaceholder(state.message, onRetry)

        is CrossRefUiState.Success -> {
            val res = state.result
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (res.hasHadithNoteBn.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                                Text(res.hasHadithNoteBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (res.hadiths.isEmpty()) {
                    item {
                        Text(
                            text = "এই শ্লোকের ওপর সরাসরি কোনো প্রামাণিক হাদীস তালিকা পাওয়া যায়নি।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                } else {
                    items(res.hadiths) { h ->
                        CrossRefHadithCard(
                            hadith = h,
                            onSave = { onSaveHadith(h) },
                            onCopy = {
                                val txt = "${h.bookNameBn} • ${h.chapterBn} • হাদীস নং ${h.hadithNumber}\nমান: ${h.gradeBadgeBn}\nরাবী: ${h.narratorBn}\n\n${h.arabicText}\n\nবাংলা অর্থ: ${h.banglaTranslation}\n\nব্যাখ্যা: ${h.explanationBn}"
                                copyToClipboard(context, "${h.bookNameBn} ${h.hadithNumber}", txt)
                                onToast("হাদীস কপি হয়েছে")
                            },
                            onShare = {
                                val txt = "${h.bookNameBn} • ${h.chapterBn} • হাদীস নং ${h.hadithNumber}\nমান: ${h.gradeBadgeBn}\n\n${h.arabicText}\n\nবাংলা অর্থ: ${h.banglaTranslation}\n\nব্যাখ্যা: ${h.explanationBn}\n\nসম্পর্ক: ${h.relationToPassageBn}"
                                shareText(context, "${h.bookNameBn} ${h.hadithNumber}", txt)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrossRefHadithCard(
    hadith: CrossRefHadithItem,
    onSave: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val gColor = gradeColor(hadith.gradeCategory)
    val isWeakOrFake = hadith.gradeCategory == "DAIF" || hadith.gradeCategory == "MAWDU"
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, gColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "${hadith.bookNameBn} • হাদীস নং ${hadith.hadithNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    if (hadith.chapterBn.isNotBlank()) {
                        Text(
                            text = "অধ্যায়: ${hadith.chapterBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = gColor.copy(alpha = 0.18f)) {
                    Text(
                        text = hadith.gradeBadgeBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = gColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (isWeakOrFake) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = gColor.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = gColor, modifier = Modifier.size(18.dp))
                        Text(
                            text = "সতর্কতা: এটি ${hadith.gradeBadgeBn} বর্ণনা; কেবল সচেতনতা ও যাচাইয়ের জন্য উল্লেখ করা হলো, দলিল হিসেবে নয়।",
                            style = MaterialTheme.typography.labelSmall,
                            color = gColor
                        )
                    }
                }
            }

            if (hadith.narratorBn.isNotBlank()) {
                Text(
                    text = "রাবী: ${hadith.narratorBn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (hadith.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = hadith.arabicText,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 19.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text(
                text = "বাংলা অর্থ: ${hadith.banglaTranslation}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (hadith.explanationBn.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ব্যাখ্যা ও শরাহ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(hadith.explanationBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (hadith.relationToPassageBn.isNotBlank()) {
                Text(
                    text = "প্রসঙ্গের সাথে সম্পর্ক: ${hadith.relationToPassageBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF34D399)
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onSave) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = "সংরক্ষণ", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "শেয়ার", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CrossRefLoadingPlaceholder(message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CrossRefErrorPlaceholder(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        Button(onClick = onRetry) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("আবার চেষ্টা করুন")
        }
    }
}
