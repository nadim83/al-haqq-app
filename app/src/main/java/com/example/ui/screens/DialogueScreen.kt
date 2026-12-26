package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DialogueAudience
import com.example.data.DialogueResponse
import com.example.data.DialogueTone
import com.example.ui.DialogueUiState
import com.example.ui.components.IslamicOrnamentDivider
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText

@Composable
fun DialogueScreen(
    selectedAudience: DialogueAudience,
    selectedTone: DialogueTone,
    statementInput: String,
    dialogueState: DialogueUiState,
    onSelectAudience: (DialogueAudience) -> Unit,
    onSelectTone: (DialogueTone) -> Unit,
    onInputChange: (String) -> Unit,
    onGenerate: (String?) -> Unit,
    onSaveDialogue: (question: String, answer: String, subtitle: String) -> Unit,
    onContinueInQa: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ইন্টারঅ্যাক্টিভ ডায়ালগ স্টুডিও",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "বিভিন্ন ধর্ম ও বিশ্বাসের বন্ধুদের সাথে প্রজ্ঞাপূর্ণ, শ্রদ্ধাশীল ও প্রমাণভিত্তিক সংলাপ অনুশীলন করুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "১. আলোচনার সঙ্গী নির্বাচন করুন",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DialogueAudience.entries) { audience ->
                        val selected = audience == selectedAudience
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectAudience(audience) },
                            label = { Text(audience.labelBn, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.testTag("audience_chip_${audience.name.lowercase()}")
                        )
                    }
                }
                Text(
                    text = selectedAudience.descriptionBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "২. কথোপকথনের টোন",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DialogueTone.entries) { tone ->
                        val selected = tone == selectedTone
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTone(tone) },
                            label = { Text(tone.labelBn, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.testTag("tone_chip_${tone.name.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "৩. প্রশ্ন বা আপত্তি লিখুন (অথবা নিচের উদাহরণ বেছে নিন)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = statementInput,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialogue_statement_input"),
                    placeholder = { Text("উদাহরণ: সব ধর্মই তো এক, তাহলে আলাদা কেন?") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    selectedAudience.samplePrompts.forEach { sample ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onGenerate(sample) }
                        ) {
                            Text(
                                text = "• $sample",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onGenerate(null) },
                enabled = statementInput.isNotBlank() && dialogueState !is DialogueUiState.Loading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("generate_dialogue_button")
            ) {
                if (dialogueState is DialogueUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text("সংলাপ প্রস্তুত হচ্ছে...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("প্রজ্ঞাপূর্ণ সংলাপ তৈরি করুন", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        when (dialogueState) {
            is DialogueUiState.Idle -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Forum,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "ফলাফলটি ৫টি কাঠামোবদ্ধ অংশে সাজানো থাকবে: সাধারণ মিল, ধর্মগ্রন্থের উদ্ধৃতি, যৌক্তিক উত্তর, চিন্তাশীল প্রশ্ন ও সংলাপের আদব।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is DialogueUiState.Loading -> Unit

            is DialogueUiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = dialogueState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            OutlinedButton(onClick = { onGenerate(null) }) {
                                Text("আবার চেষ্টা করুন")
                            }
                        }
                    }
                }
            }

            is DialogueUiState.Success -> {
                val res = dialogueState.response
                val fullFormatted = formatDialogueText(dialogueState.originalStatement, res)

                item { IslamicOrnamentDivider() }

                item {
                    DialogueResultSection(
                        icon = Icons.Rounded.Handshake,
                        title = "সম্মানজনক সূচনা (Common Ground)",
                        accent = MaterialTheme.colorScheme.secondary,
                        content = res.openingBridge
                    )
                }

                if (res.scripturalReferences.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
                                    Text(
                                        text = "ধর্মগ্রন্থের রেফারেন্সসমূহ",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF60A5FA),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                res.scripturalReferences.forEach { ref ->
                                    Text(
                                        text = "• $ref",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    DialogueResultSection(
                        icon = Icons.Rounded.Psychology,
                        title = "মূল যৌক্তিক উত্তর",
                        accent = MaterialTheme.colorScheme.primary,
                        content = res.logicalResponse
                    )
                }

                item {
                    DialogueResultSection(
                        icon = Icons.Rounded.QuestionAnswer,
                        title = "চিন্তাশীল পাল্টা প্রশ্ন (Follow-up)",
                        accent = Color(0xFFF59E0B),
                        content = res.followUpQuestion
                    )
                }

                item {
                    DialogueResultSection(
                        icon = Icons.Rounded.Lightbulb,
                        title = "সংলাপের আদব ও বিনম্রতা",
                        accent = Color(0xFFC084FC),
                        content = res.etiquetteTip
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onContinueInQa(res.followUpQuestion.ifBlank { dialogueState.originalStatement }) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dialogue_continue_qa_button")
                        ) {
                            Text("প্রশ্নোত্তরে এগিয়ে নিন")
                        }
                        IconButton(
                            onClick = {
                                onSaveDialogue(
                                    dialogueState.originalStatement,
                                    fullFormatted,
                                    "${selectedAudience.labelBn} • ${selectedTone.labelBn}"
                                )
                            },
                            modifier = Modifier.testTag("dialogue_save_button")
                        ) {
                            Icon(Icons.Rounded.BookmarkBorder, contentDescription = stringResource(R.string.cd_save_bookmark))
                        }
                        IconButton(
                            onClick = {
                                copyToClipboard(context, "আল-হাক্ক সংলাপ", fullFormatted)
                                onToast("সংলাপ কপি করা হয়েছে")
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text))
                        }
                        IconButton(
                            onClick = { shareText(context, dialogueState.originalStatement, fullFormatted) }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogueResultSection(
    icon: ImageVector,
    title: String,
    accent: Color,
    content: String
) {
    if (content.isBlank()) return
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatDialogueText(statement: String, res: DialogueResponse): String = buildString {
    appendLine("প্রশ্ন: $statement")
    appendLine()
    appendLine("সম্মানজনক সূচনা: ${res.openingBridge}")
    appendLine()
    if (res.scripturalReferences.isNotEmpty()) {
        appendLine("ধর্মগ্রন্থের রেফারেন্স:")
        res.scripturalReferences.forEach { appendLine("• $it") }
        appendLine()
    }
    appendLine("যৌক্তিক উত্তর: ${res.logicalResponse}")
    appendLine()
    appendLine("পাল্টা প্রশ্ন: ${res.followUpQuestion}")
    appendLine()
    appendLine("সংলাপের আদব: ${res.etiquetteTip}")
}
