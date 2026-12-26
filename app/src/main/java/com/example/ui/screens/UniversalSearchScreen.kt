package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.daily.DailyWisdomRepository
import com.example.data.hadith.HadithBooksCatalog
import com.example.data.islamic.ArRaheeqBookCatalog
import com.example.data.islamic.DawahDatasets
import com.example.data.islamic.IslamicToolsDatasets
import com.example.data.quran.SURAH_NAMES_BN
import com.example.data.scriptures.ScriptureReferenceResolver
import com.example.data.scriptures.WorldScripturesCatalog
import com.example.data.search.BanglishSearchHelper
import com.example.data.search.NumberSearchHelper
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.QuranTopicItem
import com.example.data.topics.QuranTopicsCatalog
import com.example.ui.HubTool

private data class UniversalResult(
    val id: String,
    val typeTag: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val onOpen: () -> Unit
)

@Composable
fun UniversalSearchScreen(
    onBack: () -> Unit,
    onOpenQuranTopic: (QuranTopicItem) -> Unit,
    onOpenHubTool: (HubTool) -> Unit,
    onOpenHadithBooks: () -> Unit,
    onOpenTafsir: (QuranAyahEntry) -> Unit,
    onOpenAllReligionsSearch: (String) -> Unit,
    onAskAi: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("সব") }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                query = spoken
            }
        }
    }

    fun startVoiceSearch() {
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "বাংলা, আরবি বা ইংরেজিতে বলুন...")
            }
            voiceLauncher.launch(intent)
        }.onFailure {
            onToast("এই ডিভাইসে ভয়েস সার্চ উপলব্ধ নেই; লিখে অনুসন্ধান করুন")
        }
    }

    BackHandler { onBack() }

    val expandedTerms = remember(query) { BanglishSearchHelper.expandSearchTerms(query) }
    val allResults = remember(query, expandedTerms) {
        if (expandedTerms.isEmpty()) return@remember emptyList<UniversalResult>()
        val list = mutableListOf<UniversalResult>()

        val singleNum = NumberSearchHelper.extractSingleNumber(query)
        val (chNum, vNum) = NumberSearchHelper.extractChapterAndVerse(query)

        // Direct Hadith Number match
        if (singleNum != null) {
            list += UniversalResult(
                id = "direct_hadith_$singleNum", typeTag = "হাদীস",
                title = "সহীহ হাদীস নম্বর ${NumberSearchHelper.toBengali(singleNum)}",
                subtitle = "সিহাহ সিত্তাহ হাদীস লাইব্রেরিতে হাদীস নং $singleNum পড়তে খুলুন",
                accent = Color(0xFF34D399),
                onOpen = onOpenHadithBooks
            )
        }

        // Direct Surah & Ayah reference match
        if (chNum != null && vNum != null && chNum in 1..114) {
            val sName = SURAH_NAMES_BN.getOrNull(chNum - 1) ?: "সূরা $chNum"
            list += UniversalResult(
                id = "direct_ayah_${chNum}_$vNum", typeTag = "কুরআন",
                title = "সূরা $sName (আয়াত ${NumberSearchHelper.toBengali(vNum)})",
                subtitle = "কুরআন মাজীদে সূরা $chNum:$vNum এর মূল আরবি, অর্থ ও তাফসীর খুলুন",
                accent = Color(0xFFE5C158),
                onOpen = { onOpenHubTool(HubTool.QURAN) }
            )
        }

        // Direct World Scripture reference match (e.g., "exodus 22:25", "যাত্রাপুস্তক ২২:২৫", "gita 2:47")
        val resolvedScripture = ScriptureReferenceResolver.resolveFromQuery(query)
        if (resolvedScripture != null) {
            val refLabel = if (resolvedScripture.verse != null) {
                "${resolvedScripture.displayBookBn} ${resolvedScripture.chapter}:${resolvedScripture.verse}"
            } else {
                "${resolvedScripture.displayBookBn} অধ্যায় ${resolvedScripture.chapter}"
            }
            val preloadedHit = resolvedScripture.bookIds.firstNotNullOfOrNull { bid ->
                ScriptureReferenceResolver.findPreloadedVerse(bid, resolvedScripture.chapter, resolvedScripture.verse).firstOrNull()
            }
            list += UniversalResult(
                id = "direct_wscr_${resolvedScripture.chapter}_${resolvedScripture.verse ?: 0}",
                typeTag = resolvedScripture.religionBn,
                title = preloadedHit?.verseRefBn ?: refLabel,
                subtitle = preloadedHit?.banglaTranslation ?: "সরাসরি বিশ্বধর্ম রেফারেন্স ও ইসলামী তুলনা খুলুন",
                accent = Color(0xFFF59E0B),
                onOpen = { onOpenAllReligionsSearch(query) }
            )
        }

        // 1. Quran Surahs
        SURAH_NAMES_BN.forEachIndexed { idx, name ->
            if (BanglishSearchHelper.matches("$name ${idx + 1}", expandedTerms)) {
                list += UniversalResult(
                    id = "surah_${idx + 1}", typeTag = "কুরআন",
                    title = "সূরা $name (নং ${idx + 1})",
                    subtitle = "আরবি, বাংলা অনুবাদ, ৭ কারীর অডিও ও তাফসীর পড়তে খুলুন",
                    accent = Color(0xFFE5C158),
                    onOpen = { onOpenHubTool(HubTool.QURAN) }
                )
            }
        }

        // 2. Daily Ayahs
        DailyWisdomRepository.dailyAyahs.forEach { a ->
            if (BanglishSearchHelper.matches("${a.titleBn} ${a.banglaText} ${a.arabicText} ${a.reference}", expandedTerms)) {
                list += UniversalResult(
                    id = a.id, typeTag = "কুরআন",
                    title = "${a.titleBn} (${a.reference})",
                    subtitle = a.banglaText,
                    accent = Color(0xFFE5C158),
                    onOpen = {
                        onOpenTafsir(
                            QuranAyahEntry(a.surahNameBn, a.surahNumber, a.ayahNumber, a.arabicText, a.banglaText, a.reflectionBn)
                        )
                    }
                )
            }
        }

        // 3. 7 Hadith Books + Daily Hadiths
        HadithBooksCatalog.books.forEach { b ->
            if (BanglishSearchHelper.matches("${b.nameBn} ${b.compilerBn} ${b.nameAr} ${b.nameEn}", expandedTerms)) {
                list += UniversalResult(
                    id = "hbook_${b.id}", typeTag = "হাদীস",
                    title = b.nameBn,
                    subtitle = "${b.compilerBn} • ${b.totalHadithCountBn}",
                    accent = Color(0xFF34D399),
                    onOpen = onOpenHadithBooks
                )
            }
        }
        DailyWisdomRepository.dailyHadiths.forEach { h ->
            if (BanglishSearchHelper.matches("${h.titleBn} ${h.banglaText} ${h.arabicText} ${h.reference}", expandedTerms)) {
                list += UniversalResult(
                    id = h.id, typeTag = "হাদীস",
                    title = "${h.titleBn} (${h.reference})",
                    subtitle = h.banglaText,
                    accent = Color(0xFF34D399),
                    onOpen = { onAskAi("${h.reference} (${h.banglaText}) — বিস্তারিত ব্যাখ্যা দিন।") }
                )
            }
        }

        // 4. 500 Quranic Topics
        QuranTopicsCatalog.allTopics.forEach { t ->
            if (BanglishSearchHelper.matches("${t.titleBn} ${t.titleEn} ${t.category.labelBn} ${t.keyRef}", expandedTerms)) {
                list += UniversalResult(
                    id = t.id, typeTag = "৫০০ বিষয়",
                    title = "#${t.number} ${t.titleBn}",
                    subtitle = "${t.category.labelBn} • সূরা ${t.keyRef}",
                    accent = Color(0xFF60A5FA),
                    onOpen = { onOpenQuranTopic(t) }
                )
            }
        }

        // 5. Misconceptions
        DawahDatasets.misconceptions.forEach { m ->
            if (BanglishSearchHelper.matches("${m.questionBn} ${m.summaryAnswerBn} ${m.categoryBn}", expandedTerms)) {
                list += UniversalResult(
                    id = m.id, typeTag = "ভুল ধারণা",
                    title = m.questionBn,
                    subtitle = m.summaryAnswerBn,
                    accent = Color(0xFF2DD4BF),
                    onOpen = { onOpenHubTool(HubTool.MISCONCEPTIONS) }
                )
            }
        }

        // 6. Science
        DawahDatasets.scienceTopics.forEach { s ->
            if (BanglishSearchHelper.matches("${s.titleBn} ${s.banglaMeaning} ${s.scientificExplanationBn}", expandedTerms)) {
                list += UniversalResult(
                    id = s.id, typeTag = "বিজ্ঞান",
                    title = s.titleBn,
                    subtitle = "${s.surahAyahRef} • ${s.banglaMeaning}",
                    accent = Color(0xFF38BDF8),
                    onOpen = { onOpenHubTool(HubTool.SCIENCE) }
                )
            }
        }

        // 7. Prophecies / Comparative
        DawahDatasets.prophecies.forEach { p ->
            if (BanglishSearchHelper.matches("${p.themeBn} ${p.traditionBn} ${p.scriptureNameBn} ${p.passageSummaryBn}", expandedTerms)) {
                list += UniversalResult(
                    id = p.id, typeTag = "তুলনা",
                    title = p.themeBn,
                    subtitle = "${p.traditionBn} • ${p.reference}",
                    accent = Color(0xFFF59E0B),
                    onOpen = { onOpenHubTool(HubTool.PROPHECIES) }
                )
            }
        }

        // 7b. World Scripture Books (Hindu, Buddhist, Christian, Sikh)
        WorldScripturesCatalog.books.forEach { wb ->
            if (BanglishSearchHelper.matches("${wb.nameBn} ${wb.originalName} ${wb.searchKeywords} ${wb.religion.labelBn}", expandedTerms)) {
                list += UniversalResult(
                    id = "wscr_${wb.id}", typeTag = "তুলনা",
                    title = "${wb.nameBn} (${wb.religion.shortBn})",
                    subtitle = "${wb.originalName} • ${wb.totalStructureBn}",
                    accent = Color(wb.religion.accentHex),
                    onOpen = { onOpenHubTool(HubTool.WORLD_SCRIPTURES) }
                )
            }
        }

        // 8. Duas
        IslamicToolsDatasets.duas.forEach { d ->
            if (BanglishSearchHelper.matches("${d.titleBn} ${d.meaningBn} ${d.transliterationBn} ${d.categoryBn}", expandedTerms)) {
                list += UniversalResult(
                    id = d.id, typeTag = "দোয়া",
                    title = d.titleBn,
                    subtitle = d.meaningBn,
                    accent = Color(0xFFA78BFA),
                    onOpen = { onOpenHubTool(HubTool.DUA_TASBEEH) }
                )
            }
        }

        // 9. Seerah & Ar-Raheeq Al-Makhtum Full Book
        ArRaheeqBookCatalog.chapters.forEach { ch ->
            if (BanglishSearchHelper.matches("raheeq makhtum arrahikhul আর-রাহীকুল মাখতূম ${ch.titleBn} ${ch.overviewBn} ${ch.keyTopicsBn}", expandedTerms)) {
                list += UniversalResult(
                    id = "raheeq_${ch.id}", typeTag = "সীরাত",
                    title = "আর-রাহীকুল মাখতূম • অধ্যায় ${ch.number}: ${ch.titleBn}",
                    subtitle = "${ch.part.labelBn} • ${ch.overviewBn}",
                    accent = Color(0xFFE5C158),
                    onOpen = { onOpenHubTool(HubTool.AR_RAHEEQ) }
                )
            }
        }
        IslamicToolsDatasets.seerahMilestones.forEach { sr ->
            if (BanglishSearchHelper.matches("${sr.titleBn} ${sr.summaryBn} ${sr.eraBn}", expandedTerms)) {
                list += UniversalResult(
                    id = sr.id, typeTag = "সীরাত",
                    title = sr.titleBn,
                    subtitle = "${sr.yearLabel} • ${sr.summaryBn}",
                    accent = Color(0xFFFB923C),
                    onOpen = { onOpenHubTool(HubTool.SEERAH) }
                )
            }
        }

        list.take(60)
    }

    val filterChips = listOf("সব", "কুরআন", "হাদীস", "৫০০ বিষয়", "ভুল ধারণা", "বিজ্ঞান", "তুলনা", "দোয়া", "সীরাত")
    val shown = if (filterType == "সব") allResults else allResults.filter { it.typeTag == filterType }

    Column(modifier = modifier.fillMaxSize().widthIn(max = 780.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("universal_search_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("ইউনিভার্সাল ও ভয়েস সার্চ", style = MaterialTheme.typography.headlineSmall)
                Text("বাংলা • আরবি • ইংরেজি • অভ্র/বাংলিশ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("লিখুন: namaz, তাওহীদ, الصلاة, sabr, দোয়া...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                        }
                    }
                    IconButton(onClick = { startVoiceSearch() }, modifier = Modifier.testTag("universal_voice_button")) {
                        Icon(Icons.Rounded.Mic, contentDescription = "ভয়েস সার্চ", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).testTag("universal_search_input")
        )

        if (query.isNotBlank()) {
            val mappedTerm = BanglishSearchHelper.primaryDisplayTerm(query)
            if (mappedTerm.lowercase() != query.trim().lowercase()) {
                Text(
                    text = "অভ্র/বাংলিশ রূপান্তর: \"$mappedTerm\" সহ অনুসন্ধান করা হচ্ছে",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }

            Surface(
                onClick = { onOpenAllReligionsSearch(mappedTerm) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("universal_allrel_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "\"$mappedTerm\" — সব ধর্মে কতবার ও কোথায় →",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ইসলাম, খ্রিস্ট, ইহুদি, হিন্দু, বৌদ্ধ ও শিখ ধর্মে তুলনা, বাংলা অর্থ, ব্যাখ্যা ও অডিও (অফলাইনেও সেভ থাকবে)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterChips) { f ->
                    FilterChip(
                        selected = filterType == f,
                        onClick = { filterType = f },
                        label = { Text(f) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        if (query.isBlank()) {
            val suggestions = listOf("namaz", "tawhid", "doya", "sabr", "jihad", "nari", "biggan", "zakat", "pita mata", "khoma")
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("জনপ্রিয় অনুসন্ধান (অভ্র/বাংলিশসহ):", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { s ->
                        FilterChip(selected = false, onClick = { query = s }, label = { Text(s) })
                    }
                }
                Spacer(Modifier.size(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onOpenAllReligionsSearch("") }
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text("সর্বধর্মীয় স্পেশাল সার্চ", style = MaterialTheme.typography.titleMedium)
                            Text("যেকোনো ইসলামি বিষয় ইসলামসহ সব ধর্মগ্রন্থে কোথায় ও কতবার বলা আছে তা খুঁজুন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (shown.isEmpty()) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("তাৎক্ষণিক তালিকায় সরাসরি মিল পাওয়া যায়নি", style = MaterialTheme.typography.titleSmall)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onAskAi("$query — কুরআন, হাদীস ও তুলনামূলক ধর্মগ্রন্থের আলোকে বিস্তারিত উত্তর দিন।") }
                                ) {
                                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                        Text("AI প্রশ্নোত্তরে জিজ্ঞাসা করুন", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(shown, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, item.accent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { item.onOpen() }
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(shape = RoundedCornerShape(8.dp), color = item.accent.copy(alpha = 0.16f)) {
                                    Text(item.typeTag, style = MaterialTheme.typography.labelSmall, color = item.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                                Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
