package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AlHaqqDatabase
import com.example.data.CachedResearchEntity
import com.example.data.islamic.IslamicToolsDatasets
import com.example.data.islamic.QuizTrack
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun IslamicQuizScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AlHaqqDatabase.getInstance(context).alHaqqDao() }
    val tracks = IslamicToolsDatasets.quizTracks

    var bestScores by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var activeTrack by remember { mutableStateOf<QuizTrack?>(null) }
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val raw = dao.getCachedResearch("QUIZ_PROGRESS")
        if (!raw.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(raw)
                val map = mutableMapOf<String, Int>()
                obj.keys().forEach { k -> map[k] = obj.optInt(k, 0) }
                bestScores = map
            }
        }
    }

    fun saveScore(trackId: String, newScore: Int) {
        val prev = bestScores[trackId] ?: 0
        if (newScore >= prev) {
            val updated = bestScores.toMutableMap().apply { put(trackId, newScore) }
            bestScores = updated
            scope.launch {
                val obj = JSONObject()
                updated.forEach { (k, v) -> obj.put(k, v) }
                dao.putCachedResearch(CachedResearchEntity("QUIZ_PROGRESS", obj.toString()))
            }
        }
    }

    val currentTrack = activeTrack
    BackHandler {
        if (currentTrack != null) {
            activeTrack = null
        } else {
            onBack()
        }
    }

    val totalXp = bestScores.values.sum() * 10
    val emeraldGreen = Color(0xFF34D399)
    val errorRed = Color(0xFFEF4444)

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
            IconButton(
                onClick = { if (currentTrack != null) activeTrack = null else onBack() },
                modifier = Modifier.testTag("quiz_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text(currentTrack?.titleBn ?: "ইসলামিক কুইজ ও লার্নিং পাথ", style = MaterialTheme.typography.headlineSmall)
                Text("মোট অর্জিত XP: $totalXp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        if (currentTrack == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tracks, key = { it.id }) { track ->
                    val best = bestScores[track.id] ?: 0
                    val maxQ = track.questions.size
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_track_${track.id}")
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                activeTrack = track
                                qIndex = 0
                                selectedOption = -1
                                score = 0
                                finished = false
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(track.titleBn, style = MaterialTheme.typography.titleMedium)
                                    Text("${track.subtitleBn} • $maxQ টি প্রশ্ন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                                    Text("$best/$maxQ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                            LinearProgressIndicator(
                                progress = { if (maxQ > 0) best.toFloat() / maxQ else 0f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                        }
                    }
                }
            }
        } else if (finished) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(12.dp))
                Text("মাশাআল্লাহ! কুইজ সম্পন্ন", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "আপনার স্কোর: $score / ${currentTrack.questions.size} (+${score * 10} XP)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(24.dp))
                Button(onClick = { activeTrack = null }) {
                    Text("অন্যান্য ট্র্যাকে ফিরুন")
                }
            }
        } else {
            val q = currentTrack.questions[qIndex]
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("প্রশ্ন ${qIndex + 1} / ${currentTrack.questions.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text("স্কোর: $score", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (qIndex + 1).toFloat() / currentTrack.questions.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(q.questionBn, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(18.dp))
                    }
                }

                items(q.options.indices.toList()) { idx ->
                    val answered = selectedOption != -1
                    val isCorrect = idx == q.correctIndex
                    val isChosen = idx == selectedOption
                    val borderColor = when {
                        !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        isCorrect -> emeraldGreen
                        isChosen -> errorRed
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    }
                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surfaceVariant
                        isCorrect -> emeraldGreen.copy(alpha = 0.16f)
                        isChosen -> errorRed.copy(alpha = 0.16f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !answered) {
                                selectedOption = idx
                                if (idx == q.correctIndex) score += 1
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(q.options[idx], style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (answered && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "সঠিক", tint = emeraldGreen)
                            }
                        }
                    }
                }

                if (selectedOption != -1) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (selectedOption == q.correctIndex) "সঠিক উত্তর!" else "সঠিক উত্তর নয়",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selectedOption == q.correctIndex) emeraldGreen else errorRed,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(q.explanationBn, style = MaterialTheme.typography.bodyMedium)
                                Text("সূত্র: ${q.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                if (qIndex + 1 < currentTrack.questions.size) {
                                    qIndex += 1
                                    selectedOption = -1
                                } else {
                                    saveScore(currentTrack.id, score)
                                    finished = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("quiz_next_button")
                        ) {
                            Text(if (qIndex + 1 < currentTrack.questions.size) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন")
                        }
                    }
                }
            }
        }
    }
}
