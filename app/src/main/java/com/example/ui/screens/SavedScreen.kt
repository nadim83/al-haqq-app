package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ComparativeTopic
import com.example.data.SavedQaEntity
import com.example.data.topics.QuranTopicItem
import com.example.ui.components.FormattedScholarText
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText

@Composable
fun SavedScreen(
    bookmarkedTopics: List<ComparativeTopic>,
    bookmarkedQuranTopics: List<QuranTopicItem>,
    savedQaItems: List<SavedQaEntity>,
    onBack: () -> Unit,
    onOpenTopic: (ComparativeTopic) -> Unit,
    onOpenQuranTopic: (QuranTopicItem) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onDeleteSavedQa: (Long) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("saved_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "সংরক্ষিত লাইব্রেরি",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            val totalBookmarks = bookmarkedTopics.size + bookmarkedQuranTopics.size
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("বুকমার্ক ($totalBookmarks)", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("saved_tab_bookmarks")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("প্রশ্ন ও নোট (${savedQaItems.size})", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("saved_tab_qa")
            )
        }

        if (selectedTab == 0) {
            if (bookmarkedTopics.isEmpty() && bookmarkedQuranTopics.isEmpty()) {
                EmptyLibraryState(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = "এখনো কোনো বিষয় সংরক্ষণ করা হয়নি",
                    subtitle = "৫০০ বিষয় বা তুলনামূলক আয়াত ট্যাব থেকে যেকোনো বিষয়ের বুকমার্ক আইকনে ট্যাপ করে এখানে সংরক্ষণ করুন।"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (bookmarkedQuranTopics.isNotEmpty()) {
                        item {
                            Text(
                                text = "৫০০ কুরআনিক বিষয় (${bookmarkedQuranTopics.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(bookmarkedQuranTopics, key = { it.id }) { qTopic ->
                            QuranTopicCard(
                                topic = qTopic,
                                isBookmarked = true,
                                onClick = { onOpenQuranTopic(qTopic) },
                                onToggleBookmark = { onRemoveBookmark(qTopic.id) }
                            )
                        }
                    }
                    if (bookmarkedTopics.isNotEmpty()) {
                        item {
                            Text(
                                text = "তুলনামূলক আয়াত (${bookmarkedTopics.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = if (bookmarkedQuranTopics.isNotEmpty()) 8.dp else 0.dp)
                            )
                        }
                        items(bookmarkedTopics, key = { it.id }) { topic ->
                            TopicListCard(
                                topic = topic,
                                isBookmarked = true,
                                onClick = { onOpenTopic(topic) },
                                onToggleBookmark = { onRemoveBookmark(topic.id) }
                            )
                        }
                    }
                }
            }
        } else {
            if (savedQaItems.isEmpty()) {
                EmptyLibraryState(
                    icon = Icons.Rounded.History,
                    title = "এখনো কোনো প্রশ্নোত্তর বা সংলাপ সংরক্ষিত নেই",
                    subtitle = "স্কলারলি প্রশ্নোত্তর বা ডায়ালগ স্টুডিও থেকে দরকারি উত্তরগুলো সংরক্ষণ করলে এখানে পাবেন।"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedQaItems, key = { it.id }) { item ->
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
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = when (item.mode) {
                                                "DIALOGUE" -> "সংলাপ"
                                                "ANALYSIS" -> "বিশ্লেষণ"
                                                "TAFSIR" -> "তাফসীর"
                                                "HADITH" -> "হাদীস"
                                                else -> "প্রশ্নোত্তর"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            copyToClipboard(context, item.question, item.answer)
                                            onToast("কপি করা হয়েছে")
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { shareText(context, item.question, item.answer) }) {
                                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteSavedQa(item.id) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = stringResource(R.string.cd_delete_item),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = item.question,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FormattedScholarText(rawText = item.answer)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            modifier = Modifier.size(56.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
