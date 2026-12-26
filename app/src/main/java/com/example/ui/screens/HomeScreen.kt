package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ComparativeTopic
import com.example.data.FaithCategory
import com.example.data.ScriptureTradition
import com.example.data.islamic.CartoonSeries
import com.example.data.islamic.KidsAdabCartoonDataset
import com.example.data.islamic.ProphetCartoonDataset
import com.example.data.islamic.SahabaCartoonDataset
import com.example.data.islamic.SeerahCartoonDataset
import com.example.data.islamic.toCartoonBnDigits
import com.example.data.topics.QuranAyahEntry
import com.example.ui.AppDestination
import com.example.ui.HubTool
import com.example.ui.components.DailyWisdomCard
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.TraditionBadge
import com.example.ui.components.cartoon.SeerahCartoonStageCanvas
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.EmeraldObsidian
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    featuredTopic: ComparativeTopic,
    isFeaturedBookmarked: Boolean,
    bookmarkCount: Int,
    savedQaCount: Int,
    onNavigate: (AppDestination) -> Unit,
    onOpenTopic: (ComparativeTopic) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenCategory: (FaithCategory) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenHadithBooks: () -> Unit,
    onOpenHubTool: (HubTool) -> Unit,
    onOpenDailyTafsir: (QuranAyahEntry) -> Unit,
    onAskDailyAi: (String) -> Unit,
    onOpenCartoon: (Int, CartoonSeries) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SeerahCinematicStoryReel(
                onOpenCartoon = onOpenCartoon,
                onOpenArRaheeq = { onOpenHubTool(HubTool.AR_RAHEEQ) }
            )
        }

        item {
            HeroSanctuaryBanner(
                onStartCompare = { onNavigate(AppDestination.COMPARE) },
                onStartQa = { onNavigate(AppDestination.QA) }
            )
        }

        item {
            UniversalSearchEntryBar(
                onOpenUniversalSearch = { onOpenHubTool(HubTool.UNIVERSAL_SEARCH) }
            )
        }

        item {
            QuickAccessFingertipRibbon(
                onOpenHubTool = onOpenHubTool,
                onOpenHadithBooks = onOpenHadithBooks
            )
        }

        item {
            DailyWisdomCard(
                onOpenTafsir = onOpenDailyTafsir,
                onAskAi = onAskDailyAi,
                onToast = onToast
            )
        }

        item {
            FiveHundredTopicsPromoCard(
                onClick = { onNavigate(AppDestination.TOPICS) }
            )
        }

        item {
            HadithBooksPromoCard(
                onClick = onOpenHadithBooks
            )
        }

        item {
            Text(
                text = "দাওয়াহ ও তুলনামূলক জ্ঞান",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.FactCheck,
                        title = "ভুল ধারণা ও জবাব",
                        subtitle = "১৬টি প্রামাণিক দাওয়াহ প্রশ্নোত্তর",
                        accent = Color(0xFF34D399),
                        testTag = "home_misconceptions_card",
                        onClick = { onOpenHubTool(HubTool.MISCONCEPTIONS) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Science,
                        title = "কুরআন ও বিজ্ঞান",
                        subtitle = "১২টি বৈজ্ঞানিক আয়াত ও বিশ্লেষণ",
                        accent = Color(0xFF38BDF8),
                        testTag = "home_science_card",
                        onClick = { onOpenHubTool(HubTool.SCIENCE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                QuickActionCard(
                    icon = Icons.Rounded.Public,
                    title = "সর্বধর্মীয় স্পেশাল সার্চ",
                    subtitle = "যেকোনো ইসলামি বিষয় সার্চ করে জানুন ইসলামসহ খ্রিস্ট, ইহুদি, হিন্দু, বৌদ্ধ ও শিখ ধর্মে কোথায় ও কতবার বলা আছে",
                    accent = Color(0xFF38BDF8),
                    testTag = "home_all_religions_search_card",
                    onClick = { onOpenHubTool(HubTool.ALL_RELIGIONS_SEARCH) },
                    modifier = Modifier.fillMaxWidth()
                )
                QuickActionCard(
                    icon = Icons.Rounded.AutoStories,
                    title = "সর্বধর্মীয় সম্পূর্ণ গ্রন্থ লাইব্রেরি",
                    subtitle = "হিন্দু (বেদ-গীতা-উপনিষদ-১৮ পুরাণ), বৌদ্ধ (ত্রিপিটক), খ্রিস্ট (৬৬ বাইবেল), শিখ (গুরু গ্রন্থ), ইহুদি (তানাখ) ও অন্যান্য — সব অধ্যায় ও শ্লোক",
                    accent = Color(0xFFFB923C),
                    testTag = "home_world_scriptures_card",
                    onClick = { onOpenHubTool(HubTool.WORLD_SCRIPTURES) },
                    modifier = Modifier.fillMaxWidth()
                )
                QuickActionCard(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "ধর্মগ্রন্থে শেষ নবী (সা.) ও তাওহীদ",
                    subtitle = "তাওরাত, বাইবেল, বেদ, উপনিষদ, বৌদ্ধ ও শিখ ধর্মগ্রন্থের সম্মানজনক তুলনামূলক সূচি",
                    accent = GoldPrimary,
                    testTag = "home_prophecies_card",
                    onClick = { onOpenHubTool(HubTool.PROPHECIES) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(
                text = "পূর্ণাঙ্গ ইসলামিক টুলস",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(
                    icon = Icons.Rounded.AutoStories,
                    title = "আর-রাহীকুল মাখতূম (পূর্ণ সীরাত গ্রন্থ)",
                    subtitle = "৭ খণ্ড • ৪২টি সম্পূর্ণ অধ্যায় — প্রাক-ইসলামী আরব থেকে মহানবী (সা.)-এর পূর্ণ জীবনী, বাংলা পাঠ ও অডিও",
                    accent = GoldPrimary,
                    testTag = "home_ar_raheeq_card",
                    onClick = { onOpenHubTool(HubTool.AR_RAHEEQ) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "১১৪ সূরার কুরআন",
                        subtitle = "আরবি • বাংলা • অডিও • তাফসীর",
                        accent = GoldPrimary,
                        testTag = "home_quran_reader_card",
                        onClick = { onOpenHubTool(HubTool.QURAN) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Explore,
                        title = "নামায ও কিবলা",
                        subtitle = "সময়সূচি • সেহরি-ইফতার • কম্পাস",
                        accent = Color(0xFF34D399),
                        testTag = "home_prayer_qibla_card",
                        onClick = { onOpenHubTool(HubTool.PRAYER_QIBLA) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.HistoryEdu,
                        title = "সীরাত ও ইতিহাস",
                        subtitle = "মক্কী, মাদানী ও স্বর্ণযুগ টাইমলাইন",
                        accent = Color(0xFFF59E0B),
                        testTag = "home_seerah_card",
                        onClick = { onOpenHubTool(HubTool.SEERAH) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.VolunteerActivism,
                        title = "দোয়া ও তাসবীহ",
                        subtitle = "হিসনুল মুসলিম ও ডিজিটাল কাউন্টার",
                        accent = Color(0xFFA78BFA),
                        testTag = "home_dua_tasbeeh_card",
                        onClick = { onOpenHubTool(HubTool.DUA_TASBEEH) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.Calculate,
                        title = "যাকাত ক্যালকুলেটর",
                        subtitle = "সোনা/রুপা নিসাব ও ২.৫% হিসাব",
                        accent = Color(0xFF2DD4BF),
                        testTag = "home_zakat_card",
                        onClick = { onOpenHubTool(HubTool.ZAKAT) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.School,
                        title = "ইসলামিক কুইজ",
                        subtitle = "৫টি ট্র্যাক • ৩০টি প্রামাণিক প্রশ্ন",
                        accent = Color(0xFF60A5FA),
                        testTag = "home_quiz_card",
                        onClick = { onOpenHubTool(HubTool.QUIZ) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.RecordVoiceOver,
                        title = "নূরানী কায়দা ও তাজবীদ",
                        subtitle = "২৯ হরফ • ১৭ মাখরাজ • উচ্চারণ ও কুইজ",
                        accent = Color(0xFFF59E0B),
                        testTag = "home_noorani_qaida_card",
                        onClick = { onOpenHubTool(HubTool.NOORANI_QAIDA) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Mosque,
                        title = "হজ্ব, উমরাহ ও জানাযা",
                        subtitle = "ধাপে ধাপে নিয়ম, চেকলিস্ট ও দোয়া",
                        accent = Color(0xFF34D399),
                        testTag = "home_hajj_umrah_janazah_card",
                        onClick = { onOpenHubTool(HubTool.HAJJ_UMRAH_JANAZAH) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            IslamicOrnamentDivider()
        }

        item {
            Text(
                text = "স্টুডিও টুলস",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "তুলনামূলক আয়াত",
                        subtitle = "কুরআন, বাইবেল, বেদ ও ত্রিপিটক",
                        accent = MaterialTheme.colorScheme.secondary,
                        testTag = "home_compare_card",
                        onClick = { onNavigate(AppDestination.COMPARE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Psychology,
                        title = "স্কলারলি প্রশ্নোত্তর",
                        subtitle = "যুক্তি ও রেফারেন্সসহ AI উত্তর",
                        accent = MaterialTheme.colorScheme.primary,
                        testTag = "home_qa_card",
                        onClick = { onNavigate(AppDestination.QA) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.Forum,
                        title = "ডায়ালগ স্টুডিও",
                        subtitle = "আন্তঃধর্মীয় সংলাপ প্রস্তুতি",
                        accent = Color(0xFF60A5FA),
                        testTag = "home_dialogue_card",
                        onClick = { onNavigate(AppDestination.DIALOGUE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Bookmark,
                        title = "সংরক্ষিত লাইব্রেরি",
                        subtitle = "$bookmarkCount বুকমার্ক • $savedQaCount নোট",
                        accent = Color(0xFFF59E0B),
                        testTag = "home_saved_card",
                        onClick = onOpenSaved,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "বিষয়ভিত্তিক অনুসন্ধান",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FaithCategory.entries.filter { it != FaithCategory.ALL }) { category ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .testTag("home_category_${category.name.lowercase()}")
                                .clickable { onOpenCategory(category) }
                        ) {
                            Text(
                                text = category.labelBn,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            FeaturedComparisonCard(
                topic = featuredTopic,
                isBookmarked = isFeaturedBookmarked,
                onOpen = { onOpenTopic(featuredTopic) },
                onToggleBookmark = { onToggleBookmark(featuredTopic.id) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSanctuaryBanner(
    onStartCompare: () -> Unit,
    onStartQa: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 216.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(
                1.dp,
                GoldPrimary.copy(alpha = 0.35f),
                RoundedCornerShape(24.dp)
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_sanctuary),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to EmeraldObsidian.copy(alpha = 0.94f),
                            0.6f to EmeraldObsidian.copy(alpha = 0.72f),
                            1.0f to EmeraldObsidian.copy(alpha = 0.38f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriArabicFamily,
                    fontSize = 18.sp,
                    color = GoldBright,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name_bn),
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "الحق",
                        fontFamily = AmiriArabicFamily,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }
                Text(
                    text = "কুরআন, বাইবেল, বেদ ও বৌদ্ধ ধর্মগ্রন্থের প্রামাণিক তুলনামূলক গবেষণা ও সংলাপ স্টুডিও",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD9EAE3),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldPrimary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hero_compare_button")
                        .clickable { onStartCompare() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = EmeraldObsidian,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "আয়াত তুলনা",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldObsidian,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        GoldPrimary.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hero_qa_button")
                        .clickable { onStartQa() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "প্রশ্ন করুন",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accent.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeaturedComparisonCard(
    topic: ComparativeTopic,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val quranVerse = topic.verses.firstOrNull { it.tradition == ScriptureTradition.QURAN }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("featured_topic_card")
            .clip(RoundedCornerShape(22.dp))
            .clickable { onOpen() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = "আজকের নির্বাচিত তুলনা",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("featured_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(
                            if (isBookmarked) R.string.cd_remove_bookmark else R.string.cd_save_bookmark
                        ),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = topic.titleBn,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (quranVerse?.originalText != null) {
                Text(
                    text = quranVerse.originalText,
                    fontFamily = AmiriArabicFamily,
                    fontSize = 20.sp,
                    lineHeight = 34.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = topic.summaryBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                topic.verses.take(4).forEach { v ->
                    TraditionBadge(tradition = v.tradition)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "সম্পূর্ণ তুলনা ও AI বিশ্লেষণ দেখুন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FiveHundredTopicsPromoCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_500_topics_card")
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(GoldPrimary.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = "৫০০টি কুরআনিক বিষয়",
                    tint = GoldBright,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "৫০০টি কুরআনিক বিষয়",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldPrimary
                    ) {
                        Text(
                            text = "নতুন",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldObsidian,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "আয়াত সংখ্যা ও তালিকা • পূর্ণ তাফসীর ইবনে কাসীর • অন্যান্য ধর্মের শ্লোক • আরবি ও বাংলা হাদীস",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HadithBooksPromoCard(onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.secondary
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hadith_books_card")
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryBooks,
                    contentDescription = "৭টি হাদীস গ্রন্থ",
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "সিহাহ সিত্তাহ ও মুসনাদ আহমদ",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent
                    ) {
                        Text(
                            text = "৭ গ্রন্থ",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldObsidian,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "বুখারী, মুসলিম, আবু দাউদ, তিরমিযী, নাসাঈ, ইবনে মাজাহ ও মুসনাদ আহমদ — আরবি, বাংলা অর্থ ও ব্যাখ্যাসহ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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

@Composable
private fun UniversalSearchEntryBar(onOpenUniversalSearch: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_universal_search_bar")
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenUniversalSearch() },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(
            1.2.dp,
            GoldPrimary.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "সার্চ",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ভয়েস ও ইউনিভার্সাল সার্চ",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "কুরআন, ৭ হাদীস, ৫০০ বিষয়, ভুল ধারণা ও দোয়া • বাংলা / অব্রো (namaz, doya)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(GoldPrimary.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "ভয়েস সার্চ",
                    tint = GoldBright,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


private data class RibbonItem(
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
private fun QuickAccessFingertipRibbon(
    onOpenHubTool: (HubTool) -> Unit,
    onOpenHadithBooks: () -> Unit
) {
    val items = listOf(
        RibbonItem("কুরআন", Icons.Rounded.MenuBook, GoldPrimary) { onOpenHubTool(HubTool.QURAN) },
        RibbonItem("হাদীস", Icons.Rounded.LibraryBooks, MaterialTheme.colorScheme.secondary) { onOpenHadithBooks() },
        RibbonItem("সীরাত", Icons.Rounded.AutoAwesome, Color(0xFFFB923C)) { onOpenHubTool(HubTool.AR_RAHEEQ) },
        RibbonItem("সর্বধর্মীয়", Icons.Rounded.Public, Color(0xFF38BDF8)) { onOpenHubTool(HubTool.WORLD_SCRIPTURES) },
        RibbonItem("নামায", Icons.Rounded.Explore, Color(0xFF34D399)) { onOpenHubTool(HubTool.PRAYER_QIBLA) },
        RibbonItem("কায়দা", Icons.Rounded.RecordVoiceOver, Color(0xFFF59E0B)) { onOpenHubTool(HubTool.NOORANI_QAIDA) },
        RibbonItem("হজ্ব-জানাযা", Icons.Rounded.Mosque, Color(0xFF2DD4BF)) { onOpenHubTool(HubTool.HAJJ_UMRAH_JANAZAH) },
        RibbonItem("দোয়া", Icons.Rounded.VolunteerActivism, Color(0xFFA78BFA)) { onOpenHubTool(HubTool.DUA_TASBEEH) }
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "হাতের কাছে সব ফিচার",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(items) { item ->
                val (label, icon, accent, onClick) = item
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .testTag("quick_ribbon_${label}")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(accent.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun SeerahCinematicStoryReel(
    onOpenCartoon: (Int, CartoonSeries) -> Unit,
    onOpenArRaheeq: () -> Unit
) {
    var activeSeries by remember { androidx.compose.runtime.mutableStateOf(CartoonSeries.AR_RAHEEQ_FULL) }
    val scenes = remember(activeSeries) {
        when (activeSeries) {
            CartoonSeries.AR_RAHEEQ_FULL -> SeerahCartoonDataset.scenes
            CartoonSeries.PROPHETS_STORIES -> ProphetCartoonDataset.scenes
            CartoonSeries.SAHABA_STORIES -> SahabaCartoonDataset.scenes
            CartoonSeries.KIDS_ADAB_SALAH -> KidsAdabCartoonDataset.scenes
        }
    }
    var theaterIndex by remember(activeSeries) { mutableIntStateOf(0) }
    var theaterTimeSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            theaterTimeSeconds += dt
        }
    }

    LaunchedEffect(activeSeries, scenes.size) {
        while (true) {
            delay(4600)
            theaterIndex = (theaterIndex + 1) % scenes.size
        }
    }

    val safeTheaterIndex = theaterIndex.coerceIn(0, scenes.lastIndex)
    val activeScene = scenes[safeTheaterIndex]
    val activeBeat = activeScene.beats.first()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(Color(0xFF4ADE80), CircleShape)
                )
                Text(
                    text = when (activeSeries) {
                        CartoonSeries.AR_RAHEEQ_FULL -> "আর-রাহীকুল মাখতূম (${SeerahCartoonDataset.scenes.size.toCartoonBnDigits()} পর্ব)"
                        CartoonSeries.PROPHETS_STORIES -> "নবীদের কাহিনী (${ProphetCartoonDataset.scenes.size.toCartoonBnDigits()} পর্ব)"
                        CartoonSeries.SAHABA_STORIES -> "খোলাফা ও সাহাবী (${SahabaCartoonDataset.scenes.size.toCartoonBnDigits()} পর্ব)"
                        CartoonSeries.KIDS_ADAB_SALAH -> "নামায, ওযু ও আদব (${KidsAdabCartoonDataset.scenes.size.toCartoonBnDigits()} পর্ব)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoldPrimary.copy(alpha = 0.16f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenArRaheeq() }
            ) {
                Text(
                    text = "বই ৪২ অধ্যায় ↗",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Series toggle pills (4 complete 2D cartoon series)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(CartoonSeries.entries) { series ->
                val selected = activeSeries == series
                val pillLabel = when (series) {
                    CartoonSeries.AR_RAHEEQ_FULL -> "পূর্ণ সীরাত (${SeerahCartoonDataset.scenes.size.toCartoonBnDigits()})"
                    CartoonSeries.PROPHETS_STORIES -> "নবীদের কাহিনী (${ProphetCartoonDataset.scenes.size.toCartoonBnDigits()})"
                    CartoonSeries.SAHABA_STORIES -> "খোলাফা ও সাহাবী (${SahabaCartoonDataset.scenes.size.toCartoonBnDigits()})"
                    CartoonSeries.KIDS_ADAB_SALAH -> "নামায-ওযু-আদব (${KidsAdabCartoonDataset.scenes.size.toCartoonBnDigits()})"
                }
                val pillIcon = when (series) {
                    CartoonSeries.AR_RAHEEQ_FULL -> Icons.Rounded.MenuBook
                    CartoonSeries.PROPHETS_STORIES -> Icons.Rounded.AutoAwesome
                    CartoonSeries.SAHABA_STORIES -> Icons.Rounded.Groups
                    CartoonSeries.KIDS_ADAB_SALAH -> Icons.Rounded.SelfImprovement
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) GoldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (selected) GoldBright else GoldPrimary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activeSeries = series }
                        .testTag("home_series_pill_${series.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = pillIcon,
                            contentDescription = null,
                            tint = if (selected) EmeraldObsidian else GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = pillLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) EmeraldObsidian else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Live 2D Animated Cartoon Theater Card sliding across full Seerah / Prophets!
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .testTag("home_live_cartoon_theater")
                .clip(RoundedCornerShape(22.dp))
                .clickable { onOpenCartoon(safeTheaterIndex, activeSeries) },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldObsidian),
            border = BorderStroke(1.8.dp, GoldPrimary.copy(alpha = 0.72f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = activeScene.id,
                    transitionSpec = {
                        (slideInHorizontally(tween(650)) { it / 2 } + fadeIn(tween(450))) togetherWith
                            (slideOutHorizontally(tween(650)) { -it / 2 } + fadeOut(tween(450)))
                    },
                    label = "home_cartoon_theater_slide",
                    modifier = Modifier.fillMaxSize()
                ) { sceneId ->
                    val slideScene = scenes.firstOrNull { it.id == sceneId } ?: scenes.first()
                    val previewBeat = slideScene.beats.lastOrNull { !it.isLibraryQa } ?: slideScene.beats.first()
                    SeerahCartoonStageCanvas(
                        visualScene = previewBeat.visualScene,
                        timeSeconds = theaterTimeSeconds,
                        beatProgress = ((theaterTimeSeconds % 4.6f) / 4.6f).coerceIn(0f, 1f),
                        isTalking = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "পর্ব ${activeScene.episodeNumber}/${scenes.size} • ${activeScene.formattedDurationBn} • ${activeScene.beats.size} দৃশ্য",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldObsidian,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "কার্টুন দেখুন",
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ফুল স্ক্রিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF22C55E).copy(alpha = 0.24f),
                            border = BorderStroke(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "পূর্ণ কাহিনী • এক্সপ্রেসিভ AI ভয়েস",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFF86EFAC),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = activeScene.episodeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeBeat.subtitleBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick episode selector strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            itemsIndexed(scenes) { index, scene ->
                Card(
                    modifier = Modifier
                        .width(156.dp)
                        .height(106.dp)
                        .testTag("seerah_story_card_${scene.id}")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenCartoon(index, activeSeries) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldObsidian),
                    border = BorderStroke(
                        if (index == safeTheaterIndex) 1.8.dp else 1.dp,
                        if (index == safeTheaterIndex) GoldBright else GoldPrimary.copy(alpha = 0.45f)
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SeerahCartoonStageCanvas(
                            visualScene = scene.previewScene,
                            timeSeconds = index * 0.8f,
                            beatProgress = 0.7f,
                            isTalking = false,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Black.copy(alpha = 0.25f),
                                            0.5f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.84f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = GoldPrimary,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(7.dp)
                        ) {
                            Text(
                                text = "পর্ব ${scene.episodeNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldObsidian,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.78f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(7.dp)
                        ) {
                            Text(
                                text = scene.formattedDurationBn,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = scene.shortTitleBn,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}
