package com.example.ui.components

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.daily.DailyWisdomRepository
import com.example.data.topics.QuranAyahEntry
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.EmeraldObsidian
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.widget.DailyWisdomWidgetProvider

private fun requestPinDailyWidget(context: Context, onToast: (String) -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(AppWidgetManager::class.java)
        val provider = ComponentName(context, DailyWisdomWidgetProvider::class.java)
        if (manager != null && manager.isRequestPinAppWidgetSupported) {
            val ok = manager.requestPinAppWidget(provider, null, null)
            if (ok) {
                onToast("হোম স্ক্রিনে উইজেট যুক্ত করার পপ-আপ খোলা হয়েছে")
                return
            }
        }
    }
    onToast("ফোনের হোম স্ক্রিনে খালি জায়গায় চেপে ধরে 'Widgets → Al-Haqq' যোগ করুন")
}

@Composable
fun DailyWisdomCard(
    onOpenTafsir: (QuranAyahEntry) -> Unit,
    onAskAi: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showHadith by remember { mutableStateOf(false) }
    var ayahOffset by remember { mutableIntStateOf(0) }
    var hadithOffset by remember { mutableIntStateOf(0) }

    val item = remember(showHadith, ayahOffset, hadithOffset) {
        if (showHadith) DailyWisdomRepository.getDailyHadith(hadithOffset)
        else DailyWisdomRepository.getDailyAyah(ayahOffset)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_daily_wisdom_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showHadith,
                        onClick = { showHadith = false },
                        label = { Text("আজকের আয়াত", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldObsidian
                        ),
                        modifier = Modifier.testTag("daily_tab_ayah")
                    )
                    FilterChip(
                        selected = showHadith,
                        onClick = { showHadith = true },
                        label = { Text("আজকের হাদীস", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldObsidian
                        ),
                        modifier = Modifier.testTag("daily_tab_hadith")
                    )
                }

                IconButton(
                    onClick = {
                        if (showHadith) hadithOffset += 1 else ayahOffset += 1
                    },
                    modifier = Modifier.testTag("daily_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "পরবর্তী বাণী দেখুন",
                        tint = GoldBright
                    )
                }
            }

            Text(
                text = item.titleBn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabicText,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 21.sp,
                        lineHeight = 36.sp,
                        color = GoldBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }

            Text(
                text = "“${item.banglaText}”",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GoldPrimary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ব্যাখ্যা: ${item.reflectionBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(
                text = "সূত্র: ${item.reference}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("daily_deep_dive_button")
                        .clickable {
                            if (item.isAyah && item.surahNumber > 0) {
                                onOpenTafsir(
                                    QuranAyahEntry(
                                        surahNameBn = item.surahNameBn,
                                        surahNumber = item.surahNumber,
                                        ayahNumber = item.ayahNumber,
                                        arabicText = item.arabicText,
                                        banglaTranslation = item.banglaText,
                                        relevanceNote = item.reflectionBn
                                    )
                                )
                            } else {
                                onAskAi("${item.reference} (${item.banglaText}) — এই হাদীসটির বিস্তারিত ব্যাখ্যা ও দৈনন্দিন জীবনের শিক্ষা বর্ণনা করুন।")
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isAyah) Icons.Rounded.MenuBook else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (item.isAyah) "তাফসীর" else "বিস্তারিত",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("daily_pin_widget_button")
                        .clickable { requestPinDailyWidget(context, onToast) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = "হোম উইজেট যোগ করুন",
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "উইজেট",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                IconButton(onClick = {
                    copyToClipboard(
                        context,
                        item.titleBn,
                        "${item.arabicText}\n\n“${item.banglaText}”\n\nব্যাখ্যা: ${item.reflectionBn}\nসূত্র: ${item.reference}"
                    )
                    onToast("কপি করা হয়েছে")
                }) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = {
                    shareDawahImageCard(
                        context = context,
                        title = if (item.isAyah) "আজকের আয়াত • ${item.titleBn}" else "আজকের হাদীস • ${item.titleBn}",
                        reference = item.reference,
                        arabicText = item.arabicText,
                        body = "“${item.banglaText}”\n\nব্যাখ্যা: ${item.reflectionBn}"
                    )
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_text),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
