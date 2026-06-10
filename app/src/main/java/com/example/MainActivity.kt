package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.SavingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SavingsViewModel = viewModel()
            val config by viewModel.config.collectAsStateWithLifecycle()

            val isDark = config.theme == "dark"

            MyApplicationTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    SparboxApp(viewModel = viewModel, config = config)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SparboxApp(viewModel: SavingsViewModel, config: com.example.ui.viewmodel.UserConfig) {
    val context = LocalContext.current
    val lang = config.lang
    val t = { key: String -> SavingsTranslations.translate(key, lang) }

    // Collect DB states
    val squares by viewModel.squares.collectAsStateWithLifecycle()
    val archives by viewModel.archives.collectAsStateWithLifecycle()
    val streakDates by viewModel.streakDates.collectAsStateWithLifecycle()
    val suggestedIndex by viewModel.suggestedIndex.collectAsStateWithLifecycle()

    val currentStreak = remember(streakDates) {
        viewModel.computeStreak(streakDates)
    }

    // Modal state controllers
    var showSetup by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showBackup by remember { mutableStateOf(false) }
    var showBulk by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    // Establish backing radial stops
    val gradientStops = if (config.theme == "dark") {
        listOf(SparboxBg1Dark, SparboxBg2Dark, SparboxBg3Dark)
    } else {
        listOf(SparboxBg1Light, SparboxBg2Light, SparboxBg3Light)
    }

    val paperColor = if (config.theme == "dark") SparboxPaperDark else SparboxPaperLight
    val inkColor = if (config.theme == "dark") SparboxInkDark else SparboxInkLight
    val mutedColor = if (config.theme == "dark") SparboxMutedDark else SparboxMutedLight

    // Main Scaffold with proper edge-to-edge support
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(gradientStops))
            .safeDrawingPadding(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Toolbar row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("toolbar"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand label with pulsing gold glow dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                color = if (config.theme == "dark") SparboxGoldDark else SparboxGoldLight,
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = t("brand"),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = SparboxPaperLight
                    )
                }

                // Action Buttons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    maxItemsInEachRow = 4
                ) {
                    // Theme
                    ToolbarButton(
                        text = "◐ Theme",
                        onClick = {
                            viewModel.setTheme(if (config.theme == "dark") "light" else "dark")
                        },
                        tag = "theme_toggle"
                    )

                    // Archive
                    ToolbarButton(
                        text = "⛁ Archive",
                        onClick = {
                            val activeUncompleted = squares.count { !it.isCompleted }
                            if (squares.isNotEmpty() && activeUncompleted == 0) {
                                // Board is 100% completed, trigger successful archiving
                                viewModel.archiveBoard {
                                    Toast.makeText(context, t("archived"), Toast.LENGTH_LONG).show()
                                }
                            } else {
                                // Show past history, and print incomplete warning toast
                                Toast.makeText(context, t("finishFirst"), Toast.LENGTH_SHORT).show()
                                showHistory = true
                            }
                        },
                        tag = "archive_button"
                    )

                    // Backup
                    ToolbarButton(
                        text = "⤓ Backup",
                        onClick = { showBackup = true },
                        tag = "backup_button"
                    )

                    // Setup
                    ToolbarButton(
                        text = "⚙ Setup",
                        onClick = { showSetup = true },
                        tag = "setup_button"
                    )
                }
            }

            // Outer tactile frame simulating custom linear repeating-linear backgrounds
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        RoundedCornerShape(26.dp)
                    )
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(SparboxWoodLight, SparboxWoodMedium, SparboxWoodDark)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .padding(16.dp)
                    .testTag("frame")
            ) {
                // Plaque Core
                PlaqueBoard(
                    lang = lang,
                    config = config,
                    squares = squares,
                    suggestedIndex = suggestedIndex,
                    streakCount = currentStreak,
                    viewModel = viewModel,
                    onSquareClick = { index ->
                        viewModel.toggleSquare(
                            index = index,
                            blockIfInvalid = {
                                Toast.makeText(context, t("limitAlert"), Toast.LENGTH_LONG).show()
                            },
                            onSuccess = {
                                val item = squares.find { it.index == index }
                                if (item != null) {
                                    val nextStatusCompleted = !item.isCompleted
                                    if (nextStatusCompleted) {
                                        val formatted = viewModel.formatMoney(item.value.toDouble())
                                        Toast.makeText(context, t("plus").replace("%v", formatted), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    },
                    onSaveSuggested = {
                        viewModel.saveSuggestedSquare {
                            suggestedIndex?.let { idx ->
                                squares.find { it.index == idx }?.let { sq ->
                                    val formatted = viewModel.formatMoney(sq.value.toDouble())
                                    Toast.makeText(context, t("plus").replace("%v", formatted), Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Fill random
                Button(
                    onClick = {
                        viewModel.fillRandomSquare(
                            onNoAvailable = {
                                val msg = if (config.freq == "daily") t("noValidDaily") else t("allSaved")
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            },
                            onSuccess = { filledAmt ->
                                val formatted = viewModel.formatMoney(filledAmt.toDouble())
                                Toast.makeText(context, t("plus").replace("%v", formatted), Toast.LENGTH_SHORT).show()
                            }
                        )
                    },
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("random_deposit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = SparboxPaperLight
                    ),
                    border = BorderStroke(1.5.dp, SparboxPaperLight.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(30.dp),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Text(
                        text = t("random"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Bulk deposit
                Button(
                    onClick = { showBulk = true },
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("bulk_deposit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = SparboxPaperLight
                    ),
                    border = BorderStroke(1.5.dp, SparboxPaperLight.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(30.dp),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Text(
                        text = t("bulk"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Reset
                Button(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("reset_progress_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFFE7A487)
                    ),
                    border = BorderStroke(1.5.dp, Color(0xFFDC785A).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(30.dp),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Text(
                        text = t("reset"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Informational paragraph card
            Text(
                text = t("hint"),
                fontSize = 11.sp,
                color = SparboxPaperLight.copy(alpha = 0.55f),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Modal Preferences setup dialog
    if (showSetup) {
        SetupDialog(
            lang = config.lang,
            cur = config.cur,
            target = config.target,
            freq = config.freq,
            viewModel = viewModel,
            onDismiss = { showSetup = false },
            onConfirm = { slang, scur, starget, sfreq ->
                viewModel.updateSetup(slang, scur, starget, sfreq)
                showSetup = false
            }
        )
    }

    // Modal Archives completed listing dialog
    if (showHistory) {
        HistoryDialog(
            lang = lang,
            archives = archives,
            viewModel = viewModel,
            onDismiss = { showHistory = false }
        )
    }

    // Modal Backup & Restore base64 strings dialog
    if (showBackup) {
        val backupString = remember(squares, archives, streakDates) {
            viewModel.generateBackupString(squares, archives, streakDates)
        }
        BackupRestoreDialog(
            lang = lang,
            backupStr = backupString,
            onRestore = { pastedStr ->
                viewModel.restoreBackupString(
                    backupStr = pastedStr,
                    onSuccess = {
                        showBackup = false
                        Toast.makeText(context, t("restored"), Toast.LENGTH_SHORT).show()
                    },
                    onError = {
                        Toast.makeText(context, t("badCode"), Toast.LENGTH_SHORT).show()
                    }
                )
            },
            onDismiss = { showBackup = false }
        )
    }

    // Bulk Deposit input dialog
    if (showBulk) {
        BulkDepositDialog(
            lang = lang,
            onDismiss = { showBulk = false },
            onConfirm = { amount ->
                viewModel.bulkDeposit(
                    amount = amount,
                    onBlockInvalid = {
                        Toast.makeText(context, t("limitAlert"), Toast.LENGTH_LONG).show()
                    },
                    onSuccess = { totalFilled ->
                        showBulk = false
                        if (totalFilled > 0) {
                            val formatted = viewModel.formatMoney(totalFilled.toDouble())
                            Toast.makeText(context, t("plus").replace("%v", formatted), Toast.LENGTH_SHORT).show()
                        } else {
                            val msg = if (lang == "de") "Geringerer Sparbetrag erforderlich." else "No squares could fit that deposit."
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        )
    }

    // Confirm Box reset check dialog
    if (showResetConfirm) {
        ConfirmDialog(
            title = t("reset"),
            message = t("resetC"),
            okLabel = t("reset"),
            cancelLabel = t("close"),
            onConfirm = {
                viewModel.resetBoard()
                showResetConfirm = false
                Toast.makeText(context, t("reseted"), Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
fun ToolbarButton(text: String, onClick: () -> Unit, tag: String) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(vertical = 2.dp)
            .testTag(tag),
        colors = ButtonDefaults.buttonColors(
            containerColor = SparboxPaperLight.copy(alpha = 0.08f),
            contentColor = SparboxPaperLight
        ),
        border = BorderStroke(1.5.dp, SparboxPaperLight.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
    }
}
