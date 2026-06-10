package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ArchiveBox
import com.example.ui.theme.*
import com.example.ui.viewmodel.SavingsViewModel

object SavingsTranslations {
    val en = mapOf(
        "brand" to "Sparbox",
        "saved" to "Saved",
        "goal" to "Goal",
        "next" to "Suggested random save",
        "saveThis" to "Save this ✓",
        "tag" to "Tap a square when you save",
        "random" to "Fill random",
        "bulk" to "Bulk deposit",
        "reset" to "Reset",
        "hint" to "Each square is an amount to set aside. The board never reshuffles — it's your box. Progress is saved on this device; use Backup to move it.",
        "setupTitle" to "Set up your savings",
        "setupLead" to "Choose goal, currency, language and how often you'll save.",
        "lang" to "Language",
        "cur" to "Currency",
        "freq" to "Saving frequency",
        "target" to "Target amount",
        "start" to "Start saving",
        "daily" to "Daily Capped (Max 100)",
        "weekly" to "Weekly",
        "monthly" to "Monthly",
        "done" to "🎉 Target reached!",
        "allSaved" to "All saved! 🎉",
        "resetC" to "Reset all progress on this box?",
        "reseted" to "Reset done",
        "arcTitle" to "Completed boxes",
        "arcLead" to "Finish a box and it lands here — your savings history.",
        "arcEmpty" to "No completed boxes yet. Keep saving!",
        "bkTitle" to "Backup & restore",
        "bkLead" to "Copy this code to save your progress, or paste one to restore it on another device.",
        "copy" to "Copy code",
        "copied" to "Copied!",
        "restore" to "Restore from pasted code",
        "restored" to "Restored!",
        "badCode" to "Invalid code",
        "close" to "Close",
        "archived" to "Box completed & archived 🏆",
        "finishFirst" to "Finish the box first to archive it.",
        "limitAlert" to "Daily deposits are limited to 100 max to keep your budget balanced!",
        "noValidDaily" to "No remaining squares ≤ 100. Swap interval to clear larger boxes!"
    )

    val de = mapOf(
        "brand" to "Sparbox",
        "saved" to "Gespart",
        "goal" to "Ziel",
        "next" to "Zufälliger Sparschritt",
        "saveThis" to "Sparen ✓",
        "tag" to "Tippe ein Feld, wenn du sparst",
        "random" to "Zufallsfeld",
        "bulk" to "Sammeleinzahlung",
        "reset" to "Zurücksetzen",
        "hint" to "Jedes Feld ist ein Sparbetrag. Das Board mischt sich nie neu — es ist deine Box. Fortschritt wird auf diesem Gerät gespeichert; nutze Backup zum Übertragen.",
        "setupTitle" to "Sparen einrichten",
        "setupLead" to "Wähle Ziel, Währung, Sprache und Spar-Rhythmus.",
        "lang" to "Sprache",
        "cur" to "Währung",
        "freq" to "Spar-Rhythmus",
        "target" to "Zielbetrag",
        "start" to "Los geht’s",
        "daily" to "Täglich begrenzt (Max 100)",
        "weekly" to "Wöchentlich",
        "monthly" to "Monatlich",
        "done" to "🎉 Ziel erreicht!",
        "allSaved" to "Alles gespart! 🎉",
        "resetC" to "Fortschritt dieser Box zurücksetzen?",
        "reseted" to "Zurückgesetzt",
        "arcTitle" to "Abgeschlossene Boxen",
        "arcLead" to "Schließe eine Box ab — sie landet hier in deinem Verlauf.",
        "arcEmpty" to "Noch keine abgeschlossenen Boxen. Weiter so!",
        "bkTitle" to "Backup & Wiederherstellung",
        "bkLead" to "Kopiere diesen Code, oder füge einen ein, um auf einem anderen Gerät wiederherzustellen.",
        "copy" to "Code kopieren",
        "copied" to "Kopiert!",
        "restore" to "Aus Code wiederherstellen",
        "restored" to "Wiederhergestellt!",
        "badCode" to "Ungültiger Code",
        "close" to "Schließen",
        "archived" to "Box abgeschlossen & archiviert 🏆",
        "finishFirst" to "Schließe die Box erst ab, um sie zu archivieren.",
        "limitAlert" to "Tägliche Einzahlungen sind auf maximal 100 begrenzt, um Ihr Budget zu schonen!",
        "noValidDaily" to "Keine Kästchen ≤ 100 mehr übrig. Intervall ändern für große Boxen!"
    )

    fun translate(key: String, lang: String): String {
        val bundle = if (lang == "de") de else en
        return bundle[key] ?: key
    }
}

@Composable
fun SetupDialog(
    lang: String,
    cur: String,
    target: Int,
    freq: String,
    viewModel: SavingsViewModel,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, String) -> Unit
) {
    var draftLang by remember { mutableStateOf(lang) }
    var draftCur by remember { mutableStateOf(cur) }
    var draftTargetStr by remember { mutableStateOf(target.toString()) }
    var draftFreq by remember { mutableStateOf(freq) }

    val t = { key: String -> SavingsTranslations.translate(key, draftLang) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("setup_dialog"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = t("setupTitle"),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t("setupLead"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Language
                item {
                    Text(
                        text = t("lang"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("en" to "English", "de" to "Deutsch").forEach { (code, name) ->
                            val active = draftLang == code
                            Button(
                                onClick = { draftLang = code },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) SparboxWoodMedium else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                Text(text = name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Currency
                item {
                    Text(
                        text = t("cur"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("EUR", "USD", "GBP", "KHR", "JPY").forEach { code ->
                            val sym = viewModel.currencies[code]?.symbol ?: ""
                            val active = draftCur == code
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                        .border(
                                            BorderStroke(
                                                1.5.dp,
                                                if (active) SparboxWoodMedium else MaterialTheme.colorScheme.outline
                                            ),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .background(
                                            if (active) SparboxWoodMedium else MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { draftCur = code }
                                        .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = sym,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = code,
                                        fontSize = 9.sp,
                                        color = if (active) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Frequency
                item {
                    Text(
                        text = t("freq"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("daily", "weekly", "monthly").forEach { key ->
                            val active = draftFreq == key
                            val label = when (key) {
                                "daily" -> t("daily")
                                "weekly" -> t("weekly")
                                else -> t("monthly")
                            }
                            Button(
                                onClick = { draftFreq = key },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) SparboxWoodMedium else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Target
                item {
                    Text(
                        text = t("target"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = draftTargetStr,
                        onValueChange = { draftTargetStr = it },
                        modifier = Modifier.fillMaxWidth().testTag("target_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SparboxGoldLight,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // Start/Save Button
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val parsed = draftTargetStr.toIntOrNull() ?: 10000
                            val targetVal = parsed.coerceAtLeast(5)
                            onConfirm(draftLang, draftCur, targetVal, draftFreq)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_setup_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SparboxWoodMedium,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = t("start"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryDialog(
    lang: String,
    archives: List<ArchiveBox>,
    viewModel: SavingsViewModel,
    onDismiss: () -> Unit
) {
    val t = { key: String -> SavingsTranslations.translate(key, lang) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("history_dialog"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = t("arcTitle"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = t("arcLead"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (archives.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t("arcEmpty"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(archives) { arc ->
                                val formattedTarget = viewModel.formatMoney(arc.target.toDouble())
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = formattedTarget,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${arc.squaresCount} squares • ${arc.archivedDate}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "🏆",
                                        fontSize = 24.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(text = t("close"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BackupRestoreDialog(
    lang: String,
    backupStr: String,
    onRestore: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val t = { key: String -> SavingsTranslations.translate(key, lang) }
    var inputCode by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("backup_dialog"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = t("bkTitle"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = t("bkLead"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Outlined Box to show/modify code
                OutlinedTextField(
                    value = if (inputCode.isEmpty()) backupStr else inputCode,
                    onValueChange = { inputCode = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("backup_code_input"),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SparboxGoldLight,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                // Copy Code Button
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(backupStr))
                    },
                    modifier = Modifier.fillMaxWidth().testTag("copy_backup_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SparboxWoodMedium,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(text = t("copy"), fontWeight = FontWeight.Bold)
                }

                // Restore Button
                Button(
                    onClick = {
                        if (inputCode.isNotBlank()) {
                            onRestore(inputCode.trim())
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("restore_backup_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(text = t("restore"), fontWeight = FontWeight.Bold)
                }

                // Close Button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(text = t("close"), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun BulkDepositDialog(
    lang: String,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val t = { key: String -> SavingsTranslations.translate(key, lang) }
    var amountStr by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("bulk_dialog"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = t("bulk"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (lang == "de") "Wie viel möchtest du einzahlen?" else "How much do you want to deposit?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    modifier = Modifier.fillMaxWidth().testTag("bulk_amount_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SparboxGoldLight,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(text = t("close"), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val amt = amountStr.toIntOrNull() ?: 0
                            if (amt > 0) {
                                onConfirm(amt)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("bulk_ok_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SparboxWoodMedium,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "OK", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    okLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("confirm_dialog"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(text = cancelLabel, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).testTag("confirm_ok_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SparboxWoodMedium,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = okLabel, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
