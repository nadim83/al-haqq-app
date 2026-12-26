package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.StartupSyncUiState
import com.example.ui.theme.AmiriArabicFamily

private data class SyncMilestoneMeta(
    val index: Int,
    val titleBn: String,
    val subtitleBn: String,
    val icon: ImageVector
)

private val SYNC_MILESTONES = listOf(
    SyncMilestoneMeta(
        index = 0,
        titleBn = "মৌলিক জ্ঞান ও ক্লাউড ডেটাবেজ",
        subtitleBn = "৫০০+ কুরআন বিষয়, তুলনামূলক ধর্ম ও পূর্বের গবেষণা",
        icon = Icons.Rounded.CloudDownload
    ),
    SyncMilestoneMeta(
        index = 1,
        titleBn = "সম্পূর্ণ আল-কুরআনুল কারীম (১১৪ সূরা)",
        subtitleBn = "আরবি টেক্সট, বাংলা অনুবাদ ও তিলাওয়াত তথ্য",
        icon = Icons.Rounded.AutoStories
    ),
    SyncMilestoneMeta(
        index = 2,
        titleBn = "সিহাহ সিত্তাহ হাদীস ও বিশ্ব ধর্মগ্রন্থ",
        subtitleBn = "বুখারী-মুসলিমসহ ৬ গ্রন্থ ও প্রধান ধর্মগ্রন্থ অধ্যায়",
        icon = Icons.Rounded.Verified
    ),
    SyncMilestoneMeta(
        index = 3,
        titleBn = "স্পষ্ট মানবকণ্ঠ কার্টুন ভয়েস ও অডিও",
        subtitleBn = "অফলাইন মোডে স্পষ্ট উচ্চারণে কার্টুন অডিও ক্যাশ",
        icon = Icons.Rounded.GraphicEq
    )
)

@Composable
fun InitialOfflineSyncScreen(
    syncState: StartupSyncUiState,
    isOnline: Boolean,
    cachedCount: Int,
    onRetrySync: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLow

    val animatedProgress by animateFloatAsState(
        targetValue = syncState.progress.coerceIn(0.02f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "startup_sync_progress"
    )
    val percentDisplayed = toBengaliDigits((animatedProgress * 100f).toInt().coerceIn(1, 100))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.18f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.5f, size.height * 0.18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondaryColor.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.maxDimension * 0.45f
                    ),
                    radius = size.maxDimension * 0.45f,
                    center = Offset(size.width * 0.85f, size.height * 0.82f)
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top connection badge
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isOnline) Color(0xFF1B5E20).copy(alpha = 0.22f) else Color(0xFFE65100).copy(alpha = 0.20f),
                border = BorderStroke(
                    1.dp,
                    if (isOnline) Color(0xFF4CAF50).copy(alpha = 0.5f) else Color(0xFFFF9800).copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = if (isOnline) Color(0xFF4CAF50) else Color(0xFFFF9800),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isOnline) {
                            "স্বয়ংক্রিয় অফলাইন প্রস্তুতি চলছে"
                        } else {
                            "ইন্টারনেট সংযোগের অপেক্ষায়"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) Color(0xFF81C784) else Color(0xFFFFB74D)
                    )
                }
            }

            // Brand emblem + percentage ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(132.dp)
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = surfaceLow,
                    strokeWidth = 7.dp
                )
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("initial_sync_circular_progress"),
                    color = primaryColor,
                    strokeWidth = 7.dp,
                    strokeCap = StrokeCap.Round
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                    modifier = Modifier.size(104.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "الحق",
                            fontFamily = AmiriArabicFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                        Text(
                            text = "$percentDisplayed%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "আল-হাক্ক সম্পূর্ণ অফলাইন সেটআপ",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "প্রথমবার ইনস্টলের পর সব কুরআন, হাদীস, ধর্মগ্রন্থ ও কার্টুন ভয়েস স্বয়ংক্রিয়ভাবে সেভ হচ্ছে যাতে পরে নেট ছাড়াই অনলাইনের মতো ব্যবহার করতে পারেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Live status & linear progress card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = syncState.statusTextBn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${toBengaliDigits(cachedCount)} সেভ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("initial_sync_linear_progress")
                    )
                }
            }

            // 4-step milestone checklist
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SYNC_MILESTONES.forEach { step ->
                        val isDone = syncState.isCompleted || syncState.currentStepIndex > step.index
                        val isCurrent = !syncState.isCompleted && syncState.currentStepIndex == step.index
                        SyncMilestoneRow(
                            step = step,
                            isDone = isDone,
                            isCurrent = isCurrent,
                            isWaitingInternet = syncState.isWaitingForInternet && isCurrent
                        )
                    }
                }
            }

            if (syncState.isWaitingForInternet || !isOnline) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onRetrySync,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("initial_sync_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "নেট চালু হয়েছে — আবার লোড শুরু করুন",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    OutlinedButton(
                        onClick = onContinueOffline,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("initial_sync_bypass_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "আপাতত বিল্ট-ইন অফলাইনে প্রবেশ করুন",
                            color = primaryColor,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Text(
                    text = if (syncState.isCompleted) {
                        "সবকিছু সম্পন্ন হয়েছে! অ্যাপে প্রবেশ করা হচ্ছে..."
                    } else {
                        "দয়া করে কিছুক্ষণ অপেক্ষা করুন — সম্পন্ন হলেই স্বয়ংক্রিয়ভাবে অ্যাপ খুলে যাবে।"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Developer by MD. NADIM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun SyncMilestoneRow(
    step: SyncMilestoneMeta,
    isDone: Boolean,
    isCurrent: Boolean,
    isWaitingInternet: Boolean
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val doneColor = Color(0xFF4CAF50)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = when {
                isDone -> doneColor.copy(alpha = 0.18f)
                isCurrent -> activeColor.copy(alpha = 0.18f)
                else -> MaterialTheme.colorScheme.surfaceContainerHighest
            },
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    isDone -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "সম্পন্ন",
                        tint = doneColor,
                        modifier = Modifier.size(20.dp)
                    )
                    isCurrent && !isWaitingInternet -> CircularProgressIndicator(
                        strokeWidth = 2.4.dp,
                        color = activeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    else -> Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = if (isCurrent) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = step.titleBn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isDone || isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isDone -> doneColor
                    isCurrent -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = step.subtitleBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
