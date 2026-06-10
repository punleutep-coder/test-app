package com.example.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedSquare
import com.example.ui.theme.*
import com.example.ui.viewmodel.SavingsViewModel

@Composable
fun PlaqueBoard(
    lang: String,
    config: com.example.ui.viewmodel.UserConfig,
    squares: List<SavedSquare>,
    suggestedIndex: Int?,
    streakCount: Int,
    viewModel: SavingsViewModel,
    onSquareClick: (Int) -> Unit,
    onSaveSuggested: () -> Unit
) {
    val t = { key: String -> SavingsTranslations.translate(key, lang) }

    // Colors adjusted per current theme
    val paperColor = if (config.theme == "dark") SparboxPaperDark else SparboxPaperLight
    val paperDeep = if (config.theme == "dark") SparboxPaperDeepDark else SparboxPaperDeepLight
    val inkColor = if (config.theme == "dark") SparboxInkDark else SparboxInkLight
    val mutedColor = if (config.theme == "dark") SparboxMutedDark else SparboxMutedLight
    val goldColor = if (config.theme == "dark") SparboxGoldDark else SparboxGoldLight
    val lineCol = if (config.theme == "dark") Color(0xFF0C0C10) else Color(0xFF3A2C17)
    val successColor = if (config.theme == "dark") SparboxSuccessDark else SparboxSuccessLight
    val successBg = if (config.theme == "dark") SparboxSuccessBgDark else SparboxSuccessBgLight

    // Calculate sums
    val totalGoal = squares.sumOf { it.value }
    val totalSaved = squares.filter { it.isCompleted }.sumOf { it.value }
    val progressPct = if (totalGoal > 0) (totalSaved.toDouble() / totalGoal.toDouble()) else 0.0

    // Animating the progress bar filling for high-fidelity response
    val animatedProgress by animateFloatAsState(
        targetValue = progressPct.toFloat(),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progressBar"
    )

    // Compute Badge Level matching Translations index
    val rangePct = progressPct * 100.0
    val badgesList = listOf(
        Triple(0, "🌱", if (lang == "de") "Setzling" else "Seedling"),
        Triple(25, "🌿", if (lang == "de") "Spross" else "Sprout"),
        Triple(50, "💰", if (lang == "de") "Sparer" else "Saver"),
        Triple(75, "🚀", if (lang == "de") "Im Lauf" else "On a roll"),
        Triple(100, "👑", if (lang == "de") "Champion" else "Champion")
    )
    var activeBadge = badgesList.first()
    for (b in badgesList) {
        if (rangePct >= b.first) {
            activeBadge = b
        }
    }

    // Suggested amount computation
    val suggestedAmount = suggestedIndex?.let { idx -> squares.find { it.index == idx }?.value }

    // Plaque background gradient
    val plaqueGrad = Brush.verticalGradient(
        colors = listOf(paperColor, paperDeep)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(plaqueGrad)
            .border(BorderStroke(2.dp, lineCol), RoundedCornerShape(8.dp))
            .padding(14.dp)
            .testTag("plaque_card")
    ) {
        // Goal & Saved Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = t("saved").uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = mutedColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = viewModel.formatMoney(totalSaved.toDouble()),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = inkColor,
                    lineHeight = 32.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = t("goal"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = mutedColor
                )
                Text(
                    text = viewModel.formatMoney(totalGoal.toDouble()),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor
                )
                Text(
                    text = "left: ${viewModel.formatMoney((totalGoal - totalSaved).toDouble())}",
                    fontSize = 10.sp,
                    color = mutedColor,
                    fontWeight = FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Badges and Streaks Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Level Chip
            Row(
                modifier = Modifier
                    .border(BorderStroke(1.dp, lineCol), RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(text = activeBadge.second, fontSize = 14.sp)
                Text(
                    text = activeBadge.third,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor
                )
            }

            // Streak Chip
            Row(
                modifier = Modifier
                    .border(BorderStroke(1.dp, lineCol), RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(text = "🔥", fontSize = 14.sp)
                val streakLabel = if (lang == "de") {
                    "${streakCount} Tag" + (if (streakCount == 1) " Strähne" else "e Strähne")
                } else {
                    "${streakCount}" + (if (streakCount == 1) " day streak" else " day streak")
                }
                Text(
                    text = streakLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Custom M3 Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .border(BorderStroke(1.5.dp, lineCol), RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
        ) {
            // Striped / Animated progress fill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(successColor, successBg)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        val rawPctPercent = (progressPct * 100).toInt()
        val squaresCheckedCount = squares.count { it.isCompleted }
        Text(
            text = "$rawPctPercent% • $squaresCheckedCount / ${squares.size} ${if (lang == "de") "Felder" else "squares"}",
            fontSize = 11.sp,
            color = mutedColor,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Suggested Save Banner (with limit parameters / smart daily cap)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.5.dp, lineCol), RoundedCornerShape(8.dp))
                .background(goldColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t("next").uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = mutedColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (squaresCheckedCount == squares.size) {
                        Text(
                            text = "✓",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkColor
                        )
                        Text(
                            text = t("done"),
                            fontSize = 10.sp,
                            color = mutedColor
                        )
                    } else if (config.freq == "daily" && suggestedIndex == null) {
                        Text(
                            text = "—",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkColor
                        )
                        Text(
                            text = t("noValidDaily"),
                            fontSize = 9.sp,
                            color = mutedColor,
                            lineHeight = 11.sp
                        )
                    } else if (suggestedAmount != null) {
                        Text(
                            text = viewModel.formatMoney(suggestedAmount.toDouble()),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = inkColor,
                            lineHeight = 24.sp
                        )
                        
                        // ETA completed date projection
                        val remainingSquares = squares.size - squaresCheckedCount
                        val totalDaysMultiplier = remainingSquares * (viewModel.freqDays[config.freq] ?: 1)
                        val projectedCal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, totalDaysMultiplier)
                        }
                        val sdf = SimpleDateFormat(if (lang == "de") "d. MMM yyyy" else "MMM d, yyyy", Locale.getDefault())
                        val etaStr = sdf.format(projectedCal.time)
                        
                        Text(
                            text = "~ done $etaStr",
                            fontSize = 9.sp,
                            color = mutedColor
                        )
                    }
                }

                if (suggestedIndex != null && squaresCheckedCount < squares.size) {
                    Button(
                        onClick = onSaveSuggested,
                        modifier = Modifier.testTag("save_suggested_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SparboxWoodDark,
                            contentColor = SparboxPaperLight
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        shape = CircleShape
                    ) {
                        Text(
                            text = t("saveThis"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Fixed 16-Wide Matrix Grid wrapping
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.5.dp, lineCol))
                .background(lineCol)
        ) {
            val chunkedSquares = remember(squares) { squares.chunked(16) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("matrix_grid"),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                chunkedSquares.forEach { rowSquares ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        rowSquares.forEach { sq ->
                            val isSuggested = sq.index == suggestedIndex
                            Box(modifier = Modifier.weight(1f)) {
                                MatrixCell(
                                    square = sq,
                                    isSuggested = isSuggested,
                                    lineColor = lineCol,
                                    paperColor = paperColor,
                                    inkColor = inkColor,
                                    successColor = successColor,
                                    goldColor = goldColor,
                                    onCellClick = { onSquareClick(sq.index) }
                                )
                            }
                        }
                        if (rowSquares.size < 16) {
                            repeat(16 - rowSquares.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom tagline and target chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = t("tag"),
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                color = inkColor,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .border(BorderStroke(2.dp, lineCol), RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.06f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = viewModel.formatMoney(totalGoal.toDouble()),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = inkColor
                )
            }
        }
    }
}

@Composable
fun MatrixCell(
    square: SavedSquare,
    isSuggested: Boolean,
    lineColor: Color,
    paperColor: Color,
    inkColor: Color,
    successColor: Color,
    goldColor: Color,
    onCellClick: () -> Unit
) {
    // Pulsing outline animations for suggested indexes mirroring CSS pulse
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    
    val pulseSize by infiniteTransition.animateFloat(
        initialValue = 1.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseOutline"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(if (square.isCompleted) successColor else paperColor)
            .clickable(onClick = onCellClick)
            .then(
                if (isSuggested) {
                    Modifier.border(
                        BorderStroke(
                            pulseSize.dp,
                            goldColor.copy(alpha = pulseAlpha)
                        )
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!square.isCompleted) {
            // Render square value text natively
            Text(
                text = square.value.toString(),
                fontSize = if (square.value >= 100) 6.sp else 8.sp,
                fontWeight = FontWeight.Bold,
                color = inkColor,
                textAlign = TextAlign.Center
            )
        } else {
            // Render Completed Forest-Green Square with Cross-stitches
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = size.width * 0.15f
                val strokeW = size.width * 0.08f
                
                // Draw back stitches
                drawLine(
                    color = Color.White.copy(alpha = 0.6f),
                    start = Offset(pad, pad),
                    end = Offset(size.width - pad, size.height - pad),
                    strokeWidth = strokeW,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.6f),
                    start = Offset(size.width - pad, pad),
                    end = Offset(pad, size.height - pad),
                    strokeWidth = strokeW,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
            
            // Value is small, lets overlap value cleanly inside canvas under stitches
            Text(
                text = square.value.toString(),
                fontSize = if (square.value >= 100) 6.sp else 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
        }
    }
}
