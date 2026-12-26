package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.shareDawahImageCard
import java.util.Locale

@Composable
fun ZakatCalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currency by remember { mutableStateOf("BDT") }
    var useSilverNisab by remember { mutableStateOf(true) }

    var metalRatePerGram by remember { mutableStateOf("180") } // Editable market rate per gram
    var cashAndBank by remember { mutableStateOf("") }
    var goldValue by remember { mutableStateOf("") }
    var silverValue by remember { mutableStateOf("") }
    var businessGoods by remember { mutableStateOf("") }
    var investments by remember { mutableStateOf("") }
    var receivables by remember { mutableStateOf("") }
    var liabilities by remember { mutableStateOf("") }

    BackHandler { onBack() }

    val symbol = if (currency == "BDT") "৳" else "$"
    val nisabGrams = if (useSilverNisab) 612.36 else 87.48
    val rate = metalRatePerGram.toDoubleOrNull() ?: 0.0
    val nisabAmount = nisabGrams * rate

    val totalAssets = listOf(cashAndBank, goldValue, silverValue, businessGoods, investments, receivables)
        .sumOf { it.toDoubleOrNull() ?: 0.0 }
    val debt = liabilities.toDoubleOrNull() ?: 0.0
    val netWealth = (totalAssets - debt).coerceAtLeast(0.0)
    val zakatDue = if (nisabAmount > 0 && netWealth >= nisabAmount) netWealth * 0.025 else 0.0
    val isEligible = nisabAmount > 0 && netWealth >= nisabAmount

    fun fmt(v: Double): String = String.format(Locale.US, "%,.0f", v)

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("zakat_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("যাকাত ক্যালকুলেটর", style = MaterialTheme.typography.headlineSmall)
                Text("নিসাব • ২.৫% হিসাব • শেয়ার রিপোর্ট", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("যাকাতের ফলাফল", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isEligible) "প্রদেয় যাকাত: $symbol${fmt(zakatDue)}" else "বর্তমানে যাকাত ফরয নয়",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (isEligible) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("নিট সম্পদ: $symbol${fmt(netWealth)}", style = MaterialTheme.typography.bodySmall)
                            Text("নিসাব: $symbol${fmt(nisabAmount)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = currency == "BDT",
                        onClick = { currency = "BDT" },
                        label = { Text("টাকা (৳)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
                    )
                    FilterChip(
                        selected = currency == "USD",
                        onClick = { currency = "USD" },
                        label = { Text("ডলার ($)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = useSilverNisab,
                        onClick = {
                            useSilverNisab = true
                            metalRatePerGram = if (currency == "BDT") "180" else "1"
                        },
                        label = { Text("রুপা ৬১২.৩৬ গ্রাম") }
                    )
                    FilterChip(
                        selected = !useSilverNisab,
                        onClick = {
                            useSilverNisab = false
                            metalRatePerGram = if (currency == "BDT") "12500" else "85"
                        },
                        label = { Text("সোনা ৮৭.৪৮ গ্রাম") }
                    )
                }
            }

            item {
                ZakatField(
                    label = if (useSilverNisab) "প্রতি গ্রাম রুপার বর্তমান বাজারদর ($symbol)" else "প্রতি গ্রাম সোনার বর্তমান বাজারদর ($symbol)",
                    value = metalRatePerGram,
                    onChange = { metalRatePerGram = it }
                )
            }
            item { ZakatField("নগদ টাকা ও ব্যাংক ব্যালেন্স ($symbol)", cashAndBank) { cashAndBank = it } }
            item { ZakatField("স্বর্ণালংকারের বাজারমূল্য ($symbol)", goldValue) { goldValue = it } }
            item { ZakatField("রৌপ্যালংকারের বাজারমূল্য ($symbol)", silverValue) { silverValue = it } }
            item { ZakatField("ব্যবসায়িক পণ্য / স্টক ($symbol)", businessGoods) { businessGoods = it } }
            item { ZakatField("শেয়ার / বিনিয়োগ ($symbol)", investments) { investments = it } }
            item { ZakatField("পাওনা টাকা (নিশ্চিত ফেরতযোগ্য) ($symbol)", receivables) { receivables = it } }
            item { ZakatField("বাদ যাবে: তাৎক্ষণিক ঋণ ও দায় ($symbol)", liabilities) { liabilities = it } }

            item {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        shareDawahImageCard(
                            context = context,
                            title = "যাকাত হিসাব রিপোর্ট",
                            reference = "সূরা বাকারা ২:১১০ • ২.৫%",
                            body = "মোট সম্পদ: $symbol${fmt(totalAssets)}\nদায়/ঋণ: $symbol${fmt(debt)}\nনিট সম্পদ: $symbol${fmt(netWealth)}\nনিসাব সীমা (${if (useSilverNisab) "রুপা" else "সোনা"}): $symbol${fmt(nisabAmount)}\nপ্রদেয় যাকাত (২.৫%): $symbol${fmt(zakatDue)}"
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("zakat_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("যাকাত রিপোর্ট শেয়ার করুন")
                }
            }
            item {
                Text(
                    text = "নোট: এটি সাধারণ হিসাব-সহায়ক টুল। জটিল ব্যবসায়িক বা যৌথ সম্পত্তির ক্ষেত্রে স্থানীয় অভিজ্ঞ মুফতির পরামর্শ নিন।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ZakatField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { txt -> onChange(txt.filter { it.isDigit() || it == '.' }) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
