package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.islamic.GuideCategory
import com.example.data.islamic.GuideDuaItem
import com.example.data.islamic.HajjUmrahJanazahDataset
import com.example.data.islamic.RitualStepItem
import com.example.data.islamic.RulingBadge
import com.example.ui.components.shareDawahImageCard
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.EmeraldObsidian
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import java.util.Locale

@Composable
fun HajjUmrahJanazahScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(GuideCategory.HAJJ) }
    var checkedStepIds by remember { mutableStateOf(setOf<String>()) }
    var expandedStepId by remember { mutableStateOf<String?>("h_1") }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                instance?.setSpeechRate(0.88f)
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakArabic(arabic: String) {
        if (!ttsReady) {
            onToast("ভয়েস ইঞ্জিন প্রস্তুত হচ্ছে")
            return
        }
        val ar = Locale.forLanguageTag("ar-SA")
        tts.language = if (tts.isLanguageAvailable(ar) >= TextToSpeech.LANG_AVAILABLE) ar else Locale.getDefault()
        tts.speak(arabic, TextToSpeech.QUEUE_FLUSH, null, "guide_tts_${System.nanoTime()}")
    }

    BackHandler {
        tts.stop()
        onBack()
    }

    val activeSteps = when (selectedCategory) {
        GuideCategory.HAJJ -> HajjUmrahJanazahDataset.hajjSteps
        GuideCategory.UMRAH -> HajjUmrahJanazahDataset.umrahSteps
        GuideCategory.JANAZAH -> HajjUmrahJanazahDataset.janazahSteps
        GuideCategory.DUAS -> emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    tts.stop()
                    onBack()
                },
                modifier = Modifier.testTag("guide_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "হজ্ব, উমরাহ ও জানাযা গাইড",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ধাপে ধাপে নিয়ম, চেকলিস্ট ও দোয়াসমূহ",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Category Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GuideCategory.entries) { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedCategory = cat
                        expandedStepId = when (cat) {
                            GuideCategory.HAJJ -> HajjUmrahJanazahDataset.hajjSteps.first().id
                            GuideCategory.UMRAH -> HajjUmrahJanazahDataset.umrahSteps.first().id
                            GuideCategory.JANAZAH -> HajjUmrahJanazahDataset.janazahSteps.first().id
                            GuideCategory.DUAS -> null
                        }
                    },
                    label = {
                        Text(
                            text = cat.labelBn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (cat == GuideCategory.DUAS) Icons.Rounded.VolunteerActivism else Icons.Rounded.Mosque,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = EmeraldObsidian,
                        selectedLeadingIconColor = EmeraldObsidian
                    ),
                    modifier = Modifier.testTag("guide_tab_${cat.name.lowercase()}")
                )
            }
        }

        if (selectedCategory == GuideCategory.DUAS) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(HajjUmrahJanazahDataset.essentialDuas, key = { it.id }) { dua ->
                    GuideDuaCard(
                        dua = dua,
                        onSpeak = { speakArabic(dua.arabic) },
                        onShare = {
                            shareDawahImageCard(
                                context = context,
                                title = dua.titleBn,
                                reference = dua.groupBn,
                                body = "${dua.arabic}\n\n${dua.pronunciationBn}\n\nঅর্থ: ${dua.meaningBn}"
                            )
                        }
                    )
                }
            }
        } else {
            val doneCount = activeSteps.count { it.id in checkedStepIds }
            val progress = if (activeSteps.isEmpty()) 0f else doneCount.toFloat() / activeSteps.size.toFloat()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SummaryProgressCard(
                        category = selectedCategory,
                        doneCount = doneCount,
                        totalCount = activeSteps.size,
                        progress = progress
                    )
                }

                items(activeSteps, key = { it.id }) { step ->
                    val isExpanded = expandedStepId == step.id
                    val isChecked = step.id in checkedStepIds
                    RitualStepCard(
                        step = step,
                        isExpanded = isExpanded,
                        isChecked = isChecked,
                        onToggleExpand = {
                            expandedStepId = if (isExpanded) null else step.id
                        },
                        onToggleCheck = {
                            checkedStepIds = if (isChecked) {
                                checkedStepIds - step.id
                            } else {
                                checkedStepIds + step.id
                            }
                        },
                        onSpeakDua = { speakArabic(step.arabicDua) },
                        onShare = {
                            shareDawahImageCard(
                                context = context,
                                title = "${selectedCategory.labelBn} • ধাপ ${step.stepNumber}: ${step.titleBn}",
                                reference = step.dayOrStageBn,
                                body = buildString {
                                    appendLine(step.summaryBn)
                                    step.detailsBn.forEach { appendLine("• $it") }
                                    if (step.arabicDua.isNotBlank()) {
                                        appendLine("\n${step.arabicDua}")
                                        appendLine(step.pronunciationBn)
                                    }
                                }.trim()
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryProgressCard(
    category: GuideCategory,
    doneCount: Int,
    totalCount: Int,
    progress: Float
) {
    val overviewText = when (category) {
        GuideCategory.HAJJ -> "হজ্বের ফরজ ৩টি: ইহরাম, উকূফে আরাফা ও তাওয়াফে যিয়ারাত। প্রতিটি ধাপ পড়ে টিক দিয়ে অনুশীলন করুন।"
        GuideCategory.UMRAH -> "উমরাহর সংক্ষিপ্ত ক্রম: ইহরাম ও তালবিয়াহ → কাবা তাওয়াফ (৭ চক্কর) → সাফা-মারওয়া সাঈ → চুল কাটা।"
        GuideCategory.JANAZAH -> "জানাযার নামায ফরজে কিফায়া। এতে ৪টি তাকবীর আছে — কোনো রুকু বা সিজদা নেই।"
        GuideCategory.DUAS -> ""
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = GoldPrimary.copy(alpha = 0.14f)),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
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
                Text(
                    text = category.labelBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "সম্পন্ন $doneCount / $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = overviewText,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { progress },
                color = GoldPrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun RitualStepCard(
    step: RitualStepItem,
    isExpanded: Boolean,
    isChecked: Boolean,
    onToggleExpand: () -> Unit,
    onToggleCheck: () -> Unit,
    onSpeakDua: () -> Unit,
    onShare: () -> Unit
) {
    val badgeColor = when (step.ruling) {
        RulingBadge.FARD -> Color(0xFFF59E0B)
        RulingBadge.WAJIB -> Color(0xFF38BDF8)
        RulingBadge.SUNNAH -> Color(0xFF34D399)
        RulingBadge.INFO -> Color(0xFFA78BFA)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(
            width = if (isChecked) 1.5.dp else 1.dp,
            color = if (isChecked) Color(0xFF34D399).copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleCheck,
                    modifier = Modifier.testTag("guide_check_${step.id}")
                ) {
                    Icon(
                        imageVector = if (isChecked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isChecked) "সম্পন্ন হয়েছে" else "সম্পন্ন চিহ্নিত করুন",
                        tint = if (isChecked) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = step.dayOrStageBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = step.ruling.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "ধাপ ${step.stepNumber}: ${step.titleBn}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = step.summaryBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        step.detailsBn.forEach { bullet ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .background(GoldPrimary, CircleShape)
                                )
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (step.arabicDua.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldObsidian,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = step.arabicDua,
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 32.sp,
                                    color = GoldBright
                                )
                                Text(
                                    text = "উচ্চারণ: ${step.pronunciationBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Text(
                                    text = "অর্থ: ${step.meaningBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    IconButton(
                                        onClick = onSpeakDua,
                                        modifier = Modifier.testTag("guide_speak_${step.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "দোয়া শুনুন",
                                            tint = GoldBright
                                        )
                                    }
                                    IconButton(
                                        onClick = onShare,
                                        modifier = Modifier.testTag("guide_share_${step.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "শেয়ার করুন",
                                            tint = GoldBright
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            IconButton(
                                onClick = onShare,
                                modifier = Modifier.testTag("guide_share_${step.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "শেয়ার করুন",
                                    tint = GoldPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideDuaCard(
    dua: GuideDuaItem,
    onSpeak: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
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
                Text(
                    text = dua.titleBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldPrimary.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = dua.groupBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = dua.arabic,
                fontFamily = AmiriArabicFamily,
                fontSize = 22.sp,
                lineHeight = 34.sp,
                color = GoldPrimary
            )
            Text(
                text = "উচ্চারণ: ${dua.pronunciationBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "অর্থ: ${dua.meaningBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "কখন পড়বেন: ${dua.whenToReadBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = onSpeak, modifier = Modifier.testTag("guide_dua_speak_${dua.id}")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "দোয়া শুনুন",
                            tint = GoldPrimary
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.testTag("guide_dua_share_${dua.id}")) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "শেয়ার করুন",
                            tint = GoldPrimary
                        )
                    }
                }
            }
        }
    }
}
