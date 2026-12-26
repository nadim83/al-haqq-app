package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.ScriptureTradition
import com.example.ui.theme.BibleBadge
import com.example.ui.theme.BuddhismBadge
import com.example.ui.theme.QuranBadge
import com.example.ui.theme.VedasBadge

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun shareText(context: Context, title: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title\n\n$text\n\n— আল-হাক্ক (Al-Haqq)")
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, title))
}

fun traditionColor(tradition: ScriptureTradition): Color = when (tradition) {
    ScriptureTradition.QURAN -> QuranBadge
    ScriptureTradition.BIBLE -> BibleBadge
    ScriptureTradition.VEDAS -> VedasBadge
    ScriptureTradition.BUDDHISM -> BuddhismBadge
}

@Composable
fun TraditionBadge(
    tradition: ScriptureTradition,
    modifier: Modifier = Modifier
) {
    val color = traditionColor(tradition)
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = tradition.labelBn,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun IslamicOrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val midY = size.height / 2f
            val centerX = size.width / 2f
            val diamondHalf = 6.dp.toPx()
            val gap = 14.dp.toPx()

            drawLine(
                color = color.copy(alpha = 0.35f),
                start = Offset(0f, midY),
                end = Offset(centerX - gap, midY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = color.copy(alpha = 0.35f),
                start = Offset(centerX + gap, midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.dp.toPx()
            )

            val diamond = Path().apply {
                moveTo(centerX, midY - diamondHalf)
                lineTo(centerX + diamondHalf, midY)
                lineTo(centerX, midY + diamondHalf)
                lineTo(centerX - diamondHalf, midY)
                close()
            }
            drawPath(diamond, color = color, style = Stroke(width = 1.3.dp.toPx()))
            drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(centerX, midY))
        }
    }
}

@Composable
fun FormattedScholarText(
    rawText: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val lines = rawText.split("\n")
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEach

            val isHeading = trimmed.startsWith("#")
            val isBullet = trimmed.startsWith("•") || trimmed.startsWith("- ") || trimmed.startsWith("* ")
            val cleanLine = when {
                isHeading -> trimmed.trimStart('#').trim()
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> "• ${trimmed.substring(2).trim()}"
                else -> trimmed
            }

            if (isHeading) {
                Text(
                    text = parseInlineBold(cleanLine, accentColor),
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    text = parseInlineBold(cleanLine, accentColor),
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = if (isBullet) Modifier.padding(start = 4.dp) else Modifier
                )
            }
        }
    }
}

private fun parseInlineBold(input: String, boldColor: Color): AnnotatedString = buildAnnotatedString {
    val parts = input.split("**")
    parts.forEachIndexed { index, part ->
        if (index % 2 == 1) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = boldColor)) {
                append(part)
            }
        } else {
            append(part)
        }
    }
}
