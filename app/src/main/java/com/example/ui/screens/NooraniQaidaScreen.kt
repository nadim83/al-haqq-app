package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.islamic.ArabicLetterItem
import com.example.data.islamic.MakhrajPointItem
import com.example.data.islamic.NooraniQaidaDataset
import com.example.data.islamic.TajweedRuleItem
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.EmeraldObsidian
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import java.util.Locale

private enum class QaidaTab(val labelBn: String, val icon: ImageVector) {
    LETTERS("হরফমালা (২৯)", Icons.Rounded.MenuBook),
    MAKHARIJ("১৭ মাখরাজ", Icons.Rounded.RecordVoiceOver),
    TAJWEED("তাজবীদ", Icons.Rounded.AutoAwesome),
    QUIZ("অনুশীলন কুইজ", Icons.Rounded.Quiz)
}

@Composable
fun NooraniQaidaScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(QaidaTab.LETTERS) }
    var selectedLetter by remember { mutableStateOf(NooraniQaidaDataset.letters.first()) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                instance?.setSpeechRate(0.85f)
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

    fun speakText(text: String, arabicPreferred: Boolean) {
        if (!ttsReady) {
            onToast("ভয়েস ইঞ্জিন প্রস্তুত হচ্ছে, একটু পর আবার চেষ্টা করুন")
            return
        }
        val ar = Locale.forLanguageTag("ar-SA")
        val bd = Locale.forLanguageTag("bn-BD")
        val target = when {
            arabicPreferred && tts.isLanguageAvailable(ar) >= TextToSpeech.LANG_AVAILABLE -> ar
            !arabicPreferred && tts.isLanguageAvailable(bd) >= TextToSpeech.LANG_AVAILABLE -> bd
            tts.isLanguageAvailable(ar) >= TextToSpeech.LANG_AVAILABLE -> ar
            tts.isLanguageAvailable(bd) >= TextToSpeech.LANG_AVAILABLE -> bd
            else -> Locale.getDefault()
        }
        tts.language = target
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qaida_tts_${System.nanoTime()}")
    }

    BackHandler {
        tts.stop()
        onBack()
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
                modifier = Modifier.testTag("qaida_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "নূরানী কায়দা ও তাজবীদ শিক্ষা",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "২৯ আরবি হরফ • ১৭ মাখরাজ • উচ্চারণ ও কুইজ",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Tab Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QaidaTab.entries) { tab ->
                val selected = tab == selectedTab
                FilterChip(
                    selected = selected,
                    onClick = { selectedTab = tab },
                    label = {
                        Text(
                            text = tab.labelBn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = EmeraldObsidian,
                        selectedLeadingIconColor = EmeraldObsidian
                    ),
                    modifier = Modifier.testTag("qaida_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (selectedTab) {
            QaidaTab.LETTERS -> LettersTabContent(
                selectedLetter = selectedLetter,
                onSelectLetter = { letter ->
                    selectedLetter = letter
                    speakText(letter.exampleArabic, arabicPreferred = true)
                },
                onSpeakArabic = { text -> speakText(text, arabicPreferred = true) },
                onSpeakBangla = { text -> speakText(text, arabicPreferred = false) }
            )

            QaidaTab.MAKHARIJ -> MakharijTabContent(
                items = NooraniQaidaDataset.makharijList,
                onSpeakArabic = { text -> speakText(text, arabicPreferred = true) }
            )

            QaidaTab.TAJWEED -> TajweedTabContent(
                rules = NooraniQaidaDataset.tajweedRules,
                onSpeakArabic = { text -> speakText(text, arabicPreferred = true) }
            )

            QaidaTab.QUIZ -> QaidaPracticeQuizContent(
                onSpeakArabic = { text -> speakText(text, arabicPreferred = true) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LettersTabContent(
    selectedLetter: ArabicLetterItem,
    onSelectLetter: (ArabicLetterItem) -> Unit,
    onSpeakArabic: (String) -> Unit,
    onSpeakBangla: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SelectedLetterHeroCard(
                letter = selectedLetter,
                onSpeakArabic = onSpeakArabic,
                onSpeakBangla = onSpeakBangla
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "যেকোনো হরফে ট্যাপ করুন (শব্দ ও মাখরাজ শুনতে)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NooraniQaidaDataset.letters.forEach { letter ->
                        val isSelected = letter.order == selectedLetter.order
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) GoldPrimary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) GoldBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .widthIn(min = 64.dp)
                                .heightIn(min = 72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectLetter(letter) }
                                .testTag("qaida_letter_${letter.order}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = letter.arabic,
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) EmeraldObsidian else GoldPrimary
                                )
                                Text(
                                    text = letter.nameBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) EmeraldObsidian else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun SelectedLetterHeroCard(
    letter: ArabicLetterItem,
    onSpeakArabic: (String) -> Unit,
    onSpeakBangla: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            GoldPrimary.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .background(EmeraldObsidian, RoundedCornerShape(20.dp))
                        .border(2.dp, GoldPrimary, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter.arabic,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldBright
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "হরফ ${letter.order} • ${letter.nameBn}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "উচ্চারণ: ${letter.pronunciationBn}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (letter.isHeavy) {
                            TraitPill("মোটা হরফ", Color(0xFFF59E0B))
                        }
                        if (letter.isQalqalah) {
                            TraitPill("কলকালাহ", Color(0xFF38BDF8))
                        }
                        if (letter.isThroat) {
                            TraitPill("গলার হরফ", Color(0xFF34D399))
                        }
                    }
                }

                IconButton(
                    onClick = { onSpeakArabic(letter.arabic) },
                    modifier = Modifier
                        .background(GoldPrimary, CircleShape)
                        .testTag("qaida_speak_letter")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "হরফ উচ্চারণ শুনুন",
                        tint = EmeraldObsidian
                    )
                }
            }

            // Makhraj box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "মাখরাজ #${letter.makhrajNumber}: ${letter.makhrajZoneBn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = letter.makhrajDetailBn,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 4 Connected shapes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShapeBox("একক", letter.formIsolated, Modifier.weight(1f))
                ShapeBox("শুরু", letter.formInitial, Modifier.weight(1f))
                ShapeBox("মাঝ", letter.formMedial, Modifier.weight(1f))
                ShapeBox("শেষ", letter.formFinal, Modifier.weight(1f))
            }

            // Example word + Audio
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldObsidian.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = letter.exampleArabic,
                            fontFamily = AmiriArabicFamily,
                            fontSize = 26.sp,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${letter.examplePronunciationBn} — ${letter.exampleMeaningBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { onSpeakArabic(letter.exampleArabic) },
                            modifier = Modifier.testTag("qaida_speak_example_ar")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "আরবি শব্দ শুনুন",
                                tint = GoldBright
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldPrimary.copy(alpha = 0.22f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSpeakBangla("${letter.nameBn}। উদাহরণ: ${letter.examplePronunciationBn}, অর্থ ${letter.exampleMeaningBn}। ${letter.tipBn}") }
                                .testTag("qaida_speak_tip_bn")
                        ) {
                            Text(
                                text = "বাংলায় শুনুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "টিপস: ${letter.tipBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TraitPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ShapeBox(label: String, glyph: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = glyph,
                fontFamily = AmiriArabicFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MakharijTabContent(
    items: List<MakhrajPointItem>,
    onSpeakArabic: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GoldPrimary.copy(alpha = 0.14f)),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "কুরআন শুদ্ধভাবে পড়ার ভিত্তি হলো ১৭টি মাখরাজ। প্রতিটি মাখরাজে ট্যাপ করে আরবি উদাহরণ শুনুন ও মুখে অনুশীলন করুন।",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        items(items, key = { it.number }) { item ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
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
                            text = item.zoneTitleBn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldObsidian,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = item.lettersArabic,
                                fontFamily = AmiriArabicFamily,
                                fontSize = 18.sp,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "হরফসমূহ: ${item.lettersNamesBn}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.articulationBn,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = item.practiceWordArabic,
                                fontFamily = AmiriArabicFamily,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "(${item.practicePronunciationBn})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onSpeakArabic(item.practiceWordArabic) },
                            modifier = Modifier.testTag("makhraj_speak_${item.number}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "উদাহরণ শুনুন",
                                tint = GoldPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedTabContent(
    rules: List<TajweedRuleItem>,
    onSpeakArabic: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(rules, key = { it.id }) { rule ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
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
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = rule.categoryBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldObsidian
                        ) {
                            Text(
                                text = rule.lettersBadge,
                                fontFamily = AmiriArabicFamily,
                                fontSize = 14.sp,
                                color = GoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = rule.titleBn,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = rule.ruleSummaryBn,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.exampleArabic,
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = 20.sp,
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = rule.examplePronunciationBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(
                                onClick = { onSpeakArabic(rule.exampleArabic.substringBefore(" •")) },
                                modifier = Modifier.testTag("tajweed_speak_${rule.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "তাজবীদ উদাহরণ শুনুন",
                                    tint = GoldPrimary
                                )
                            }
                        }
                    }
                    Text(
                        text = "মনে রাখুন: ${rule.exampleNoteBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QaidaPracticeQuizContent(
    onSpeakArabic: (String) -> Unit
) {
    val questions = NooraniQaidaDataset.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            if (finished) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "সম্পন্ন",
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "মাশাআল্লাহ! কুইজ সম্পন্ন হয়েছে",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "আপনার স্কোর: $score / ${questions.size}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Button(
                            onClick = {
                                currentIndex = 0
                                selectedOption = null
                                score = 0
                                finished = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = EmeraldObsidian
                            ),
                            modifier = Modifier.testTag("qaida_quiz_retry")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার অনুশীলন করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                val q = questions[currentIndex]
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "প্রশ্ন ${currentIndex + 1} / ${questions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "স্কোর: $score",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = q.promptBn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldObsidian,
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = q.arabicDisplay,
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = 30.sp,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onSpeakArabic(q.arabicDisplay) },
                                    modifier = Modifier.testTag("qaida_quiz_speak")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "আরবি শুনুন",
                                        tint = GoldBright
                                    )
                                }
                            }
                        }

                        q.optionsBn.forEachIndexed { idx, opt ->
                            val answered = selectedOption != null
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            val containerColor = when {
                                answered && isCorrect -> Color(0xFF064E3B)
                                answered && isSelected && !isCorrect -> Color(0xFF7F1D1D)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val borderColor = when {
                                answered && isCorrect -> Color(0xFF34D399)
                                answered && isSelected && !isCorrect -> Color(0xFFF87171)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = containerColor,
                                border = BorderStroke(1.2.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !answered) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) score++
                                    }
                                    .testTag("qaida_quiz_opt_$idx")
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected || (answered && isCorrect)) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = selectedOption != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldPrimary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "ব্যাখ্যা: ${q.explanationBn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (currentIndex < questions.lastIndex) {
                                            currentIndex++
                                            selectedOption = null
                                        } else {
                                            finished = true
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("qaida_quiz_next")
                                ) {
                                    Text(
                                        text = if (currentIndex < questions.lastIndex) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
