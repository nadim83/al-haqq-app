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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.data.AlHaqqDatabase
import com.example.data.CachedResearchEntity
import com.example.data.islamic.IslamicToolsDatasets
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareDawahImageCard
import com.example.ui.theme.AmiriArabicFamily
import kotlinx.coroutines.launch
import org.json.JSONObject

private data class ZikrPreset(val id: String, val ar: String, val bn: String)

private val zikrPresets = listOf(
    ZikrPreset("subhanallah", "سُبْحَانَ اللَّهِ", "সুবহানাল্লাহ"),
    ZikrPreset("alhamdulillah", "الْحَمْدُ لِلَّهِ", "আলহামদুলিল্লাহ"),
    ZikrPreset("allahuakbar", "اللَّهُ أَكْبَرُ", "আল্লাহু আকবার"),
    ZikrPreset("istighfar", "أَسْتَغْفِرُ اللَّهَ", "আস্তাগফিরুল্লাহ"),
    ZikrPreset("tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ", "লা ইলাহা ইল্লাল্লাহ"),
    ZikrPreset("salawat", "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "দরূদ শরীফ")
)

@Composable
fun DuaTasbeehScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val allDuas = IslamicToolsDatasets.duas
    val categories = remember { listOf("সব") + allDuas.map { it.categoryBn }.distinct() }
    var selectedCat by remember { mutableStateOf("সব") }

    BackHandler { onBack() }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("dua_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("হিসনুল মুসলিম ও তাসবীহ", style = MaterialTheme.typography.headlineSmall)
                Text("মাসনুন দোয়া • উচ্চারণ • অর্থ • ডিজিটাল তাসবীহ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("মাসনুন দোয়া", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("ডিজিটাল তাসবীহ", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) })
        }

        if (selectedTab == 0) {
            val filtered = remember(selectedCat) {
                if (selectedCat == "সব") allDuas else allDuas.filter { it.categoryBn == selectedCat }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { dua ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                                    Text(dua.categoryBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                                Row {
                                    IconButton(onClick = {
                                        copyToClipboard(context, dua.titleBn, "${dua.arabicText}\n\nউচ্চারণ: ${dua.transliterationBn}\nঅর্থ: ${dua.meaningBn}\nসূত্র: ${dua.reference}")
                                        onToast("দোয়া কপি হয়েছে")
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        shareDawahImageCard(
                                            context = context,
                                            title = dua.titleBn,
                                            reference = dua.reference,
                                            arabicText = dua.arabicText,
                                            body = "উচ্চারণ: ${dua.transliterationBn}\n\nঅর্থ: ${dua.meaningBn}"
                                        )
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(dua.titleBn, style = MaterialTheme.typography.titleMedium)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dua.arabicText,
                                    fontFamily = AmiriArabicFamily,
                                    fontSize = 22.sp,
                                    lineHeight = 38.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text("উচ্চারণ: ${dua.transliterationBn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("অর্থ: ${dua.meaningBn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("সূত্র: ${dua.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        } else {
            DigitalTasbeehTab(onToast = onToast)
        }
    }
}

@Composable
private fun DigitalTasbeehTab(onToast: (String) -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dao = remember { AlHaqqDatabase.getInstance(context).alHaqqDao() }

    var activePreset by remember { mutableStateOf(zikrPresets.first()) }
    var count by remember { mutableIntStateOf(0) }
    var totalLifetime by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }

    fun persist(c: Int, total: Int, t: Int, presetId: String) {
        scope.launch {
            val json = JSONObject()
                .put("count", c)
                .put("total", total)
                .put("target", t)
                .put("presetId", presetId)
                .toString()
            dao.putCachedResearch(CachedResearchEntity("TASBEEH_STATE", json))
        }
    }

    LaunchedEffect(Unit) {
        val raw = dao.getCachedResearch("TASBEEH_STATE")
        if (!raw.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(raw)
                count = obj.optInt("count", 0)
                totalLifetime = obj.optInt("total", 0)
                target = obj.optInt("target", 33)
                val pid = obj.optString("presetId")
                zikrPresets.find { it.id == pid }?.let { activePreset = it }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(zikrPresets, key = { it.id }) { preset ->
                FilterChip(
                    selected = activePreset.id == preset.id,
                    onClick = {
                        activePreset = preset
                        count = 0
                        persist(count, totalLifetime, target, preset.id)
                    },
                    label = { Text(preset.bn) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("লক্ষ্যমাত্রা:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf(33, 100, 1000).forEach { t ->
                FilterChip(
                    selected = target == t,
                    onClick = {
                        target = t
                        persist(count, totalLifetime, target, activePreset.id)
                    },
                    label = { Text("$t") }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = activePreset.ar,
            fontFamily = AmiriArabicFamily,
            fontSize = 30.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(activePreset.bn, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Box(
            modifier = Modifier
                .size(210.dp)
                .testTag("tasbeeh_tap_circle")
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    count += 1
                    totalLifetime += 1
                    if (count == target) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToast("মাশাআল্লাহ! ${activePreset.bn} $target বার পূর্ণ হয়েছে")
                    }
                    persist(count, totalLifetime, target, activePreset.id)
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$count",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("/ $target", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("ট্যাপ করুন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text("মোট যিকর: $totalLifetime বার", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)

        OutlinedButton(
            onClick = {
                count = 0
                persist(0, totalLifetime, target, activePreset.id)
            },
            modifier = Modifier.testTag("tasbeeh_reset_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text("কাউন্টার রিসেট করুন")
        }
    }
}
