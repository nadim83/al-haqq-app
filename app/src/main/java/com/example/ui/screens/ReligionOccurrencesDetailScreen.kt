package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.scriptures.ScriptureVerseFormatter
import com.example.data.topics.AllReligionReferenceItem
import com.example.ui.ReligionDeepDiveUiState
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.ScriptureAudioSegment
import com.example.ui.components.ScriptureAudioToolbar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.rememberScriptureAudioController
import com.example.ui.components.shareDawahImageCard

@Composable
fun ReligionOccurrencesDetailScreen(
    state: ReligionDeepDiveUiState.Active,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenReferenceDetail: (AllReligionReferenceItem) -> Unit,
    onAskAi: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val result = state.result
    val audioController = rememberScriptureAudioController(defaultReadExplanation = true)

    val accent = when {
        result.religionBn.contains("ইসলাম") -> MaterialTheme.colorScheme.primary
        result.religionBn.contains("খ্রিস্ট") -> Color(0xFF38BDF8)
        result.religionBn.contains("ইহুদি") -> Color(0xFF60A5FA)
        result.religionBn.contains("হিন্দু") -> Color(0xFFFB923C)
        result.religionBn.contains("বৌদ্ধ") -> Color(0xFFFACC15)
        result.religionBn.contains("শিখ") -> Color(0xFFA78BFA)
        else -> MaterialTheme.colorScheme.secondary
    }

    val allSegments = remember(result) {
        buildList {
            add(
                ScriptureAudioSegment(
                    id = "overview_${result.religionBn}",
                    label = "${result.religionBn} • সারসংক্ষেপ (${result.mentionCountBn})",
                    religionHint = result.religionBn,
                    originalText = "",
                    banglaText = "${result.topicTitleBn} বিষয়ে ${result.religionBn}-এ ${result.mentionCountBn}। ${result.scripturesOverviewBn}",
                    explanationText = result.chapterBreakdownSummaryBn
                )
            )
            result.occurrences.forEachIndexed { idx, occ ->
                val combinedExplanation = buildString {
                    if (occ.detailedExplanationBn.isNotBlank()) append(occ.detailedExplanationBn)
                    if (occ.islamComparisonBn.isNotBlank()) {
                        if (isNotEmpty()) append("। ")
                        append("ইসলামের শিক্ষার সাথে তুলনা: ")
                        append(occ.islamComparisonBn)
                    }
                }
                add(
                    ScriptureAudioSegment(
                        id = "occ_${idx}_${occ.chapterVerseShloka}",
                        label = "${idx + 1}. ${occ.scriptureNameBn} • ${occ.chapterVerseShloka}",
                        religionHint = occ.religionBn.ifBlank { result.religionBn },
                        originalText = occ.originalOrTranslit,
                        banglaText = occ.banglaMeaning,
                        explanationText = combinedExplanation
                    )
                )
            }
        }
    }

    val fullShareText = remember(result) {
        buildString {
            appendLine("${result.topicTitleBn} — ${result.religionBn} (${result.mentionCountBn})")
            appendLine(result.scripturesOverviewBn)
            if (result.chapterBreakdownSummaryBn.isNotBlank()) {
                appendLine("\nঅধ্যায়ভিত্তিক অবস্থান: ${result.chapterBreakdownSummaryBn}")
            }
            appendLine("\n--- উল্লেখিত স্থান ও ব্যাখ্যা ---")
            result.occurrences.forEachIndexed { i, o ->
                appendLine("\n${i + 1}) ${o.scriptureNameBn} • ${o.chapterVerseShloka}")
                if (o.originalOrTranslit.isNotBlank()) appendLine(o.originalOrTranslit)
                appendLine("অর্থ: ${o.banglaMeaning}")
                if (o.detailedExplanationBn.isNotBlank()) appendLine("ব্যাখ্যা: ${o.detailedExplanationBn}")
            }
        }.trim()
    }

    Column(modifier = modifier.fillMaxSize().widthIn(max = 780.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    audioController.stop()
                    onBack()
                },
                modifier = Modifier.testTag("religion_detail_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${result.religionBn} • ${result.mentionCountBn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = result.topicTitleBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = {
                    copyToClipboard(context, "${result.topicTitleBn} (${result.religionBn})", fullShareText)
                    onToast("সব রেফারেন্স ও ব্যাখ্যা কপি হয়েছে")
                },
                modifier = Modifier.testTag("religion_detail_copy_all")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "সব কপি করুন", modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = {
                    shareDawahImageCard(
                        context = context,
                        title = "${result.topicTitleBn} — ${result.religionBn}",
                        reference = result.mentionCountBn,
                        body = fullShareText.take(900)
                    )
                },
                modifier = Modifier.testTag("religion_detail_share")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("religion_detail_refresh")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "আরও রেফারেন্স রিফ্রেশ করুন", tint = accent)
            }
        }

        if (state.isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = accent
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScriptureAudioToolbar(
                    controller = audioController,
                    accent = accent,
                    allSegments = allSegments,
                    idleTitle = "${result.religionBn}-এর সম্পূর্ণ পাঠ ও ব্যাখ্যা শুনুন",
                    showExplanationToggle = true,
                    modifier = Modifier.testTag("religion_detail_audio_toolbar")
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = result.accuracyTypeBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = result.mentionCountBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (result.scripturesOverviewBn.isNotBlank()) {
                            Text(
                                text = result.scripturesOverviewBn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (result.chapterBreakdownSummaryBn.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "যেসব গ্রন্থ / সূরা / অধ্যায়ে বলা হয়েছে:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = result.chapterBreakdownSummaryBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (state.isRefreshing) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "এই ধর্মের আরও অধ্যায়ভিত্তিক রেফারেন্স ও বিস্তারিত ব্যাখ্যা লোড হচ্ছে...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        } else if (!state.statusBannerBn.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.fromCache) Icons.Rounded.OfflinePin else Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = if (state.fromCache) Color(0xFF34D399) else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = state.statusBannerBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.fromCache) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (state.fromCache) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "অফলাইনে সংরক্ষিত ✓ — যেকোনো সময় অডিও ও ব্যাখ্যাসহ পড়া যাবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF34D399),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "${result.religionBn}-এ বিস্তারিত উল্লেখসমূহ ও ব্যাখ্যা (${result.occurrences.size}টি):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }

            itemsIndexed(result.occurrences) { idx, occ ->
                val segId = "occ_${idx}_${occ.chapterVerseShloka}"
                val isPlayingThis = audioController.isPlaying && audioController.activeSegmentId == segId
                val seg = allSegments.getOrNull(idx + 1)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPlayingThis) accent.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(
                        width = if (isPlayingThis) 1.6.dp else 1.dp,
                        color = if (isPlayingThis) accent else accent.copy(alpha = 0.30f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("religion_occurrence_card_$idx")
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = occ.scriptureNameBn.ifBlank { result.religionBn },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = occ.chapterVerseShloka,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (seg != null) {
                                IconButton(
                                    onClick = { audioController.playSingle(seg) },
                                    modifier = Modifier.testTag("occ_audio_btn_$idx")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (isPlayingThis) "থামান" else "এই উদ্ধৃতি অডিও শুনুন",
                                        tint = if (isPlayingThis) MaterialTheme.colorScheme.error else accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    copyToClipboard(
                                        context,
                                        "${occ.scriptureNameBn} • ${occ.chapterVerseShloka}",
                                        buildString {
                                            if (occ.originalOrTranslit.isNotBlank()) appendLine(occ.originalOrTranslit)
                                            appendLine("অর্থ: ${occ.banglaMeaning}")
                                            if (occ.detailedExplanationBn.isNotBlank()) appendLine("ব্যাখ্যা: ${occ.detailedExplanationBn}")
                                            if (occ.islamComparisonBn.isNotBlank()) appendLine("তুলনা: ${occ.islamComparisonBn}")
                                        }.trim()
                                    )
                                    onToast("উদ্ধৃতি ও ব্যাখ্যা কপি হয়েছে")
                                },
                                modifier = Modifier.testTag("occ_copy_btn_$idx")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি করুন", modifier = Modifier.size(18.dp))
                            }
                        }

                        if (occ.editionPageNote.isNotBlank()) {
                            Text(
                                text = "প্রসঙ্গ/অধ্যায় নোট: ${occ.editionPageNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (occ.originalOrTranslit.isNotBlank()) {
                            val sections = remember(occ.religionBn, result.religionBn, occ.originalOrTranslit, occ.banglaMeaning) {
                                ScriptureVerseFormatter.parseOriginalSections(
                                    religion = worldReligionFromBn(occ.religionBn.ifBlank { result.religionBn }),
                                    rawText = occ.originalOrTranslit,
                                    hasBenglaTranslation = occ.banglaMeaning.isNotBlank()
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                sections.forEach { sec ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(sec.labelBn, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                                            Text(sec.content, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFF5DF90))
                                        }
                                    }
                                }
                            }
                        }

                        IslamicOrnamentDivider()

                        Text(
                            text = "বাংলা অর্থ / মূল পাঠ:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = occ.banglaMeaning,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        if (occ.detailedExplanationBn.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "বিস্তারিত ব্যাখ্যা ও প্রেক্ষাপট:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = occ.detailedExplanationBn,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        if (occ.islamComparisonBn.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "ইসলামের শিক্ষার সাথে তুলনা:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = occ.islamComparisonBn,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                audioController.stop()
                                onOpenReferenceDetail(occ)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("occ_open_crossref_$idx")
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("কুরআন-হাদীস ও পূর্ণ তাফসীরের দলিল দেখুন →")
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        audioController.stop()
                        onAskAi("'${result.topicTitleBn}' বিষয়ে ${result.religionBn}-এর (${result.mentionCountBn}) উল্লেখগুলো সম্পর্কে কুরআন ও হাদীসের আলোকে আরও বিস্তারিত ব্যাখ্যা দিন।")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("religion_detail_ask_ai")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("AI প্রশ্নোত্তরে এই ধর্ম সম্পর্কে আরও জানুন")
                }
            }
        }
    }
}
